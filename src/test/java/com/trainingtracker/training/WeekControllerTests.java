package com.trainingtracker.training;

import static com.trainingtracker.TestRequests.csrfToken;
import static com.trainingtracker.TestRequests.signedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import com.jayway.jsonpath.JsonPath;
import com.trainingtracker.ServerTest;
import com.trainingtracker.account.Accounts;
import com.trainingtracker.account.User;
import com.trainingtracker.domain.Week;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

@ServerTest
@Transactional
class WeekControllerTests {

	// New accounts use UTC until the web app sends a time zone.
	static final LocalDate TODAY = LocalDate.ofInstant(Instant.now(), ZoneOffset.UTC);
	static final LocalDate MONDAY = Week.containing(TODAY).start();
	static final LocalDate LAST_WEEK = MONDAY.minusDays(1);

	@Autowired
	MockMvc mvc;

	@Autowired
	Accounts accounts;

	@Autowired
	Sessions sessions;

	@Autowired
	EntityManager entityManager;

	@Autowired
	JdbcClient jdbc;

	User sam;

	@BeforeEach
	void createAccounts() {
		accounts.signIn("sam", "Sam");
		accounts.signIn("alex", "Alex");
		sam = accounts.find("sam").orElseThrow();
	}

	@Test
	void showsTotalsAgainstTargetsWithNoCap() throws Exception {
		log(MONDAY, "mace-swings", Map.of("high-neural", "0.5", "rotational", "3", "pull", "1"));
		log(MONDAY, "deadlifts", Map.of("hinge", "1"));

		String body = week("sam", MONDAY).andExpect(status().isOk())
			.andExpect(jsonPath("$.start").value(MONDAY.toString()))
			.andExpect(jsonPath("$.end").value(MONDAY.plusDays(6).toString()))
			.andExpect(jsonPath("$.current").value(true))
			.andExpect(jsonPath("$.profileId").value("balanced"))
			.andExpect(jsonPath("$.profiles[*].name", contains("Balanced", "Rehab", "Warrior")))
			.andExpect(jsonPath("$.modalities[*].name",
					contains("Conditioning", "Strength", "Power", "Joint health and mobility")))
			.andReturn()
			.getResponse()
			.getContentAsString();

		assertThat(numbers(body, "$.modalities[*].total")).containsExactly(0.0, 5.0, 0.5, 0.0);
		assertThat(numbers(body, "$.modalities[*].target")).containsExactly(2.0, 2.0, 2.0, 2.0);
		// Knee-dominant, hinge, push, pull, rotational, core isolation.
		assertThat(numbers(body, "$.modalities[1].methods[*].total")).containsExactly(0.0, 1.0, 0.0, 1.0, 3.0, 0.0);
	}

	@Test
	void listsTheWeeksSessionsNewestFirst() throws Exception {
		log(LAST_WEEK, "burpees", Map.of("vo2max", "1"));
		log(MONDAY, "sprints", Map.of("vo2max", "1"));
		log(MONDAY, "deadlifts", Map.of("hinge", "1"));

		week("sam", MONDAY).andExpect(jsonPath("$.sessions[*].practiceName", contains("Deadlifts", "Sprints")));
		week("sam", LAST_WEEK).andExpect(jsonPath("$.sessions[*].practiceName", contains("Burpees")))
			.andExpect(jsonPath("$.current").value(false));
	}

	@Test
	void countsSkillPracticeWithoutAnyExtraCredit() throws Exception {
		log(LAST_WEEK, "heavy-snatches", Map.of("hinge", "1"));
		log(LAST_WEEK, "light-club-work", Map.of("shoulder", "1"));
		log(MONDAY, "light-club-work", Map.of("shoulder", "1"));
		log(MONDAY, "deadlifts", Map.of("hinge", "1"));
		log(MONDAY, "light-club-work", Map.of("shoulder", "1"));

		String body = week("sam", MONDAY)
			.andExpect(jsonPath("$.skillPractice[*].name", contains("Light club work", "Heavy snatches")))
			.andExpect(jsonPath("$.skillPractice[*].thisWeek", contains(2, 0)))
			.andExpect(jsonPath("$.skillPractice[*].lastFourWeeks", contains(3, 1)))
			.andReturn()
			.getResponse()
			.getContentAsString();
		assertThat(numbers(body, "$.modalities[*].total")).containsExactly(0.0, 1.0, 0.0, 2.0);
		week("alex", MONDAY).andExpect(jsonPath("$.skillPractice", hasSize(0)));
	}

	@Test
	void anEarlierWeekCountsTheFourWeeksUpToItsEnd() throws Exception {
		log(MONDAY, "mace-swings", Map.of("pull", "1"));
		log(LAST_WEEK, "mace-swings", Map.of("pull", "1"));
		log(LAST_WEEK.minusDays(27), "mace-swings", Map.of("pull", "1"));
		log(LAST_WEEK.minusDays(28), "mace-swings", Map.of("pull", "1"));

		week("sam", LAST_WEEK).andExpect(jsonPath("$.skillPractice[*].thisWeek", contains(1)))
			.andExpect(jsonPath("$.skillPractice[*].lastFourWeeks", contains(2)));
	}

	@Test
	void peopleSeeOnlyTheirOwnWeek() throws Exception {
		log(MONDAY, "sprints", Map.of("vo2max", "1"));

		String body = week("alex", MONDAY).andExpect(jsonPath("$.sessions", hasSize(0)))
			.andReturn()
			.getResponse()
			.getContentAsString();
		assertThat(numbers(body, "$.modalities[*].total")).containsOnly(0.0);
	}

	@Test
	void lookingAtAWeekStoresNothing() throws Exception {
		week("sam", MONDAY).andExpect(status().isOk());
		week("sam", MONDAY.minusYears(1)).andExpect(status().isOk());

		assertThat(storedBlocks()).isZero();
	}

	@Test
	void switchingToRehabChangesThisWeekAndNoEarlierOne() throws Exception {
		log(LAST_WEEK, "burpees", Map.of("vo2max", "1"));
		log(MONDAY, "sprints", Map.of("vo2max", "1"));

		String switched = switchTo("rehab").andExpect(status().isOk())
			.andExpect(jsonPath("$.profileId").value("rehab"))
			.andReturn()
			.getResponse()
			.getContentAsString();
		assertThat(numbers(switched, "$.modalities[*].target")).containsExactly(2.0, 1.0, 1.0, 4.0);
		reload();

		assertThat(targets(MONDAY)).containsExactly(2.0, 1.0, 1.0, 4.0);
		assertThat(targets(LAST_WEEK)).containsExactly(2.0, 2.0, 2.0, 2.0);
		assertThat(targets(MONDAY.plusWeeks(1))).containsExactly(2.0, 1.0, 1.0, 4.0);
	}

	@Test
	void theProfileCanBeSwitchedBackAndBeforeAnythingIsLogged() throws Exception {
		switchTo("rehab").andExpect(status().isOk());
		switchTo("balanced").andExpect(status().isOk());
		reload();

		assertThat(targets(MONDAY)).containsExactly(2.0, 2.0, 2.0, 2.0);
		assertThat(storedBlocks()).isEqualTo(1);
	}

	@Test
	void refusesWhatItCannotUnderstand() throws Exception {
		switchTo("no-such-profile").andExpect(status().isBadRequest());
		mvc.perform(get("/api/weeks/someday").with(signedInAs("sam"))).andExpect(status().isBadRequest());
		mvc.perform(get("/api/weeks/" + MONDAY)).andExpect(status().isUnauthorized());
	}

	private void log(LocalDate date, String practiceId, Map<String, String> credits) {
		Map<String, BigDecimal> values = credits.entrySet()
			.stream()
			.collect(Collectors.toMap(Map.Entry::getKey, entry -> new BigDecimal(entry.getValue())));
		sessions.log(sam, new SessionDetails(UUID.randomUUID(), date, practiceId, BigDecimal.ONE, values, null));
		reload();
	}

	private ResultActions week(String person, LocalDate date) throws Exception {
		return mvc.perform(get("/api/weeks/" + date).with(signedInAs(person)));
	}

	private ResultActions switchTo(String profileId) throws Exception {
		return mvc.perform(put("/api/weeks/current/profile").with(signedInAs("sam"))
			.with(csrfToken())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"profileId\": \"" + profileId + "\"}"));
	}

	private List<Double> targets(LocalDate date) throws Exception {
		return numbers(week("sam", date).andReturn().getResponse().getContentAsString(), "$.modalities[*].target");
	}

	private int storedBlocks() {
		entityManager.flush();
		return jdbc.sql("select count(*) from weekly_block where user_id = ?")
			.param(sam.id())
			.query(Integer.class)
			.single();
	}

	private void reload() {
		entityManager.flush();
		entityManager.clear();
	}

	private static List<Double> numbers(String json, String path) {
		List<Number> values = JsonPath.read(json, path);
		return values.stream().map(Number::doubleValue).toList();
	}

}
