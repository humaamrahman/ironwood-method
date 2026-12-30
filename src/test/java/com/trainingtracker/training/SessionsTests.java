package com.trainingtracker.training;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.trainingtracker.ServerTest;
import com.trainingtracker.account.Accounts;
import com.trainingtracker.account.User;
import com.trainingtracker.domain.Credit;
import com.trainingtracker.domain.Modality;
import com.trainingtracker.domain.Scorecard;
import com.trainingtracker.domain.Week;
import com.trainingtracker.domain.WeeklyBlock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

@ServerTest
@Transactional
class SessionsTests {

	static final LocalDate THURSDAY = LocalDate.of(2026, 12, 24);
	static final Week WEEK = Week.containing(THURSDAY);
	static final Week NEXT_WEEK = Week.containing(THURSDAY.plusWeeks(1));

	@Autowired
	Sessions sessions;

	@Autowired
	WeeklyBlocks blocks;

	@Autowired
	Accounts accounts;

	@Autowired
	EntityManager entityManager;

	@Autowired
	JdbcClient jdbc;

	@Test
	void savesTheCreditsExactlyAsChosen() {
		User sam = user("sam");
		// Not the usual credits for sprints, and far above any target.
		sessions.log(sam, session(THURSDAY, "sprints", "1", Map.of("high-neural", "7.5", "elbow", "0.5")));
		reload();

		LoggedSession saved = sessions.in(sam, WEEK).getFirst();
		assertThat(saved.practice().name()).isEqualTo("Sprints");
		assertThat(saved.effort()).isEqualByComparingTo("1");
		assertThat(saved.session().date()).isEqualTo(THURSDAY);
		assertThat(saved.session().credits()).extracting(SessionsTests::describe)
			.containsExactly("high-neural 7.5", "elbow 0.5");
	}

	@Test
	void savedSessionsAddUpOnTheScorecard() {
		User sam = user("sam");
		sessions.log(sam, session(THURSDAY, "kettlebell-complexes", "1",
				Map.of("mixed", "1", "tempo", "1", "hinge", "1", "push", "1")));
		sessions.log(sam, session(THURSDAY, "mace-swings", "0.5",
				Map.of("high-neural", "0.5", "rotational", "0.5", "pull", "0.5")));
		reload();

		Scorecard scorecard = Scorecard.of(WEEK, sessions.in(sam, WEEK).stream().map(LoggedSession::session).toList());

		assertThat(total(scorecard, "strength")).isEqualByComparingTo("3");
		assertThat(total(scorecard, "power")).isEqualByComparingTo("1.5");
		assertThat(total(scorecard, "conditioning")).isEqualByComparingTo("1");
	}

	@Test
	void aSessionCanHaveNoCredits() {
		User sam = user("sam");
		sessions.log(sam, session(THURSDAY, "sprints", "0.5", Map.of()));
		reload();

		assertThat(sessions.in(sam, WEEK)).hasSize(1);
	}

	@Test
	void peopleSeeOnlyTheirOwnSessions() {
		User sam = user("sam");
		User alex = user("alex");
		sessions.log(sam, session(THURSDAY, "sprints", "1", Map.of("vo2max", "1")));
		reload();

		assertThat(sessions.in(sam, WEEK)).hasSize(1);
		assertThat(sessions.in(alex, WEEK)).isEmpty();
	}

	@Test
	void refusesOnlyWhatCannotBeStored() {
		User sam = user("sam");

		assertMalformed(sam, session(THURSDAY, "no-such-practice", "1", Map.of()));
		assertMalformed(sam, session(THURSDAY, "sprints", "1", Map.of("no-such-method", "1")));
		assertMalformed(sam, session(THURSDAY, "sprints", "0.7", Map.of()));
		assertMalformed(sam, session(THURSDAY, "sprints", "1", Map.of("vo2max", "-1")));
		assertThat(sessions.in(sam, WEEK)).isEmpty();
	}

	@Test
	void loggingCreatesTheWeekWithBalancedTargets() {
		User sam = user("sam");
		sessions.log(sam, session(THURSDAY, "sprints", "1", Map.of("vo2max", "1")));
		reload();

		assertThat(blockCount(sam)).isEqualTo(1);
		WeeklyBlock block = blocks.look(sam, WEEK);
		assertThat(block.profileId()).isEqualTo("balanced");
		assertThat(block.targets().byModality()).hasSize(4)
			.allSatisfy((modality, target) -> assertThat(target).isEqualByComparingTo("2"));
	}

	@Test
	void aNewWeekCopiesTheTargetsOfTheWeekBefore() {
		User sam = user("sam");
		blocks.keep(sam, WEEK);
		entityManager.flush();
		jdbc.sql("""
				update weekly_block_target set target = 3
				where block_id in (select id from weekly_block where user_id = ?)
				""").param(sam.id()).update();
		reload();

		assertThat(blocks.look(sam, NEXT_WEEK).targets().byModality())
			.allSatisfy((modality, target) -> assertThat(target).isEqualByComparingTo("3"));
	}

	// Runs outside the usual test transaction, because two requests need to see each other's saved data.
	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void twoSavesAtOnceShareOneBlock() throws Exception {
		User sam = user("two-at-once");
		Callable<LoggedSession> save = () -> sessions.log(sam,
				session(THURSDAY, "sprints", "1", Map.of("vo2max", "1")));

		try (var threads = Executors.newFixedThreadPool(4)) {
			for (Future<LoggedSession> result : threads.invokeAll(List.of(save, save, save, save))) {
				result.get();
			}
		}

		assertThat(sessions.in(sam, WEEK)).hasSize(4);
		assertThat(blockCount(sam)).isEqualTo(1);
	}

	@Test
	void savingAnEntryAgainKeepsOneCopyWithTheLatestChoices() {
		User sam = user("sam");
		SessionDetails first = session(THURSDAY, "sprints", "1", Map.of("vo2max", "1", "high-neural", "1"));
		SessionDetails retry = new SessionDetails(first.entryId(), THURSDAY.minusDays(1), "sprints", first.effort(),
				Map.of("vo2max", new BigDecimal("1.5")), "Uphill");

		long firstId = sessions.log(sam, first).id();
		reload();
		long retryId = sessions.log(sam, retry).id();
		reload();

		assertThat(retryId).isEqualTo(firstId);
		assertThat(sessions.in(sam, WEEK)).singleElement().satisfies(saved -> {
			assertThat(saved.session().date()).isEqualTo(THURSDAY.minusDays(1));
			assertThat(saved.session().credits()).extracting(SessionsTests::describe).containsExactly("vo2max 1.5");
			assertThat(saved.note()).isEqualTo("Uphill");
		});
	}

	@Test
	void theSameEntryIdFromTwoPeopleIsTwoSessions() {
		User sam = user("sam");
		User alex = user("alex");
		SessionDetails details = session(THURSDAY, "sprints", "1", Map.of("vo2max", "1"));

		sessions.log(sam, details);
		sessions.log(alex, details);
		reload();

		assertThat(sessions.in(sam, WEEK)).hasSize(1);
		assertThat(sessions.in(alex, WEEK)).hasSize(1);
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void theSameEntrySentTwiceAtOnceIsSavedOnce() throws Exception {
		User sam = user("same-entry-at-once");
		SessionDetails details = session(THURSDAY, "sprints", "1", Map.of("vo2max", "1"));
		Callable<LoggedSession> save = () -> sessions.log(sam, details);

		try (var threads = Executors.newFixedThreadPool(4)) {
			for (Future<LoggedSession> result : threads.invokeAll(List.of(save, save, save, save))) {
				result.get();
			}
		}

		assertThat(sessions.in(sam, WEEK)).hasSize(1);
	}

	private User user(String googleSubject) {
		accounts.signIn(googleSubject, googleSubject);
		return accounts.find(googleSubject).orElseThrow();
	}

	/** Sends everything to Postgres and forgets it, so the next read really comes from the database. */
	private void reload() {
		entityManager.flush();
		entityManager.clear();
	}

	private int blockCount(User user) {
		return jdbc.sql("select count(*) from weekly_block where user_id = ?")
			.param(user.id())
			.query(Integer.class)
			.single();
	}

	private void assertMalformed(User user, SessionDetails details) {
		assertThatExceptionOfType(MalformedSessionException.class).isThrownBy(() -> sessions.log(user, details));
	}

	private static SessionDetails session(LocalDate date, String practiceId, String effort,
			Map<String, String> credits) {
		Map<String, BigDecimal> values = new HashMap<>();
		credits.forEach((method, value) -> values.put(method, new BigDecimal(value)));
		return new SessionDetails(UUID.randomUUID(), date, practiceId, new BigDecimal(effort), values, null);
	}

	private static BigDecimal total(Scorecard scorecard, String modalityId) {
		Modality modality = scorecard.credits()
			.stream()
			.map(credit -> credit.method().modality())
			.filter(candidate -> candidate.id().equals(modalityId))
			.findFirst()
			.orElseThrow();
		return scorecard.total(modality);
	}

	private static String describe(Credit credit) {
		return credit.method().id() + " " + credit.value().stripTrailingZeros().toPlainString();
	}

}
