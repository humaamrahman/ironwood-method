package com.trainingtracker.training;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.trainingtracker.account.Accounts;
import com.trainingtracker.account.User;
import com.trainingtracker.catalog.Catalog;
import com.trainingtracker.domain.LastFourWeeks;
import com.trainingtracker.domain.Method;
import com.trainingtracker.domain.Practice;
import com.trainingtracker.domain.SkillPractice;
import com.trainingtracker.domain.Week;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The training each user has logged. */
@Service
public class Sessions {

	private static final List<BigDecimal> EFFORTS = List.of(new BigDecimal("0.5"), BigDecimal.ONE);

	private final TrainingSessionRepository sessions;

	private final WeeklyBlocks blocks;

	private final Accounts accounts;

	private final Catalog catalog;

	Sessions(TrainingSessionRepository sessions, WeeklyBlocks blocks, Accounts accounts, Catalog catalog) {
		this.sessions = sessions;
		this.blocks = blocks;
		this.accounts = accounts;
		this.catalog = catalog;
	}

	/**
	 * Saves a session with the credits exactly as the user chose them, and makes sure its week has a block. Saving the same
	 * entry again updates it, so a retry after a lost reply never logs it twice.
	 */
	@Transactional
	public LoggedSession log(User user, SessionDetails details) {
		Map<String, Practice> practices = practicesById();
		List<Method> methods = catalog.methods();
		if (details.entryId() == null) {
			throw new MalformedSessionException("A new session needs an entry ID");
		}
		check(details, practices, methods);
		accounts.takeTurn(user);
		blocks.keep(user, Week.containing(details.date()));
		TrainingSessionEntity session = sessions.findByUserIdAndEntryId(user.id(), details.entryId())
			.map(existing -> {
				existing.update(details);
				return existing;
			})
			.orElseGet(() -> sessions.save(new TrainingSessionEntity(user.id(), details)));
		return session.toLoggedSession(practices, methods);
	}

	/**
	 * Replaces what a saved session says, exactly as the user chose it, and makes sure the week it is now in has a block.
	 * Weekly totals follow, because they are always added up from the credits.
	 */
	@Transactional
	public LoggedSession change(User user, long id, SessionDetails details) {
		Map<String, Practice> practices = practicesById();
		List<Method> methods = catalog.methods();
		check(details, practices, methods);
		accounts.takeTurn(user);
		TrainingSessionEntity session = find(user, id);
		blocks.keep(user, Week.containing(details.date()));
		session.update(details);
		return session.toLoggedSession(practices, methods);
	}

	/** Its week keeps its block, and so its targets. */
	@Transactional
	public void delete(User user, long id) {
		accounts.takeTurn(user);
		sessions.delete(find(user, id));
	}

	private TrainingSessionEntity find(User user, long id) {
		return sessions.findByUserIdAndId(user.id(), id).orElseThrow(UnknownSessionException::new);
	}

	/** The user's sessions dated in a week, oldest first. */
	@Transactional(readOnly = true)
	public List<LoggedSession> in(User user, Week week) {
		return between(user, week.start(), week.end());
	}

	/** How often the user practised each skill in a week, and in the four weeks up to it. */
	@Transactional(readOnly = true)
	public List<SkillPractice> skillPractice(User user, Week week) {
		LocalDate today = LocalDate.ofInstant(Instant.now(), user.timeZone());
		List<LoggedSession> fourWeeks = between(user, LastFourWeeks.upTo(week, today).start(), week.end());
		return SkillPractice.of(
				practices(fourWeeks.stream().filter(logged -> !logged.session().date().isBefore(week.start())).toList()),
				practices(fourWeeks));
	}

	private static List<Practice> practices(List<LoggedSession> logged) {
		return logged.stream().map(LoggedSession::practice).toList();
	}

	private List<LoggedSession> between(User user, LocalDate start, LocalDate end) {
		Map<String, Practice> practices = practicesById();
		List<Method> methods = catalog.methods();
		return sessions
			.findByUserIdAndSessionDateBetweenOrderBySessionDateAscIdAsc(user.id(), start, end)
			.stream()
			.map(session -> session.toLoggedSession(practices, methods))
			.toList();
	}

	private Map<String, Practice> practicesById() {
		return catalog.practices().stream().collect(Collectors.toMap(Practice::id, Function.identity()));
	}

	/** Refuses only what can't be stored. It never questions a score. */
	private static void check(SessionDetails details, Map<String, Practice> practices, List<Method> methods) {
		if (details.date() == null || details.effort() == null || details.credits() == null
				|| details.credits().values().stream().anyMatch(Objects::isNull)) {
			throw new MalformedSessionException("A session needs a date, a practice, an effort and credits");
		}
		if (!practices.containsKey(details.practiceId())) {
			throw new MalformedSessionException("Unknown practice");
		}
		if (EFFORTS.stream().noneMatch(effort -> effort.compareTo(details.effort()) == 0)) {
			throw new MalformedSessionException("Effort is 0.5 or 1");
		}
		if (!methods.stream().map(Method::id).toList().containsAll(details.credits().keySet())) {
			throw new MalformedSessionException("Unknown method");
		}
		if (details.credits().values().stream().anyMatch(value -> value.signum() <= 0)) {
			throw new MalformedSessionException("A credit is more than 0. Leave it out to remove it");
		}
	}

}
