package com.trainingtracker.training;

import static com.trainingtracker.TestRequests.signedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.jayway.jsonpath.JsonPath;
import com.trainingtracker.ServerTest;
import com.trainingtracker.account.Accounts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

@ServerTest
@Transactional
class InsightsControllerTests {

	// New accounts use UTC until the web app sends a time zone.
	static final LocalDate TODAY = LocalDate.now(ZoneOffset.UTC);

	@Autowired
	MockMvc mvc;

	@Autowired
	Accounts accounts;

	@Autowired
	Sessions sessions;

	@Autowired
	EntityManager entityManager;

	@BeforeEach
	void createAccounts() {
		accounts.signIn("sam", "Sam");
		accounts.signIn("alex", "Alex");
	}

	@Test
	void showsWhenEachMethodLastEarnedACredit() throws Exception {
		log("sam", TODAY.minusDays(9), "deadlifts", "hinge", "pull");
		// Logged later but trained earlier, so it must not count as the latest.
		log("sam", TODAY.minusDays(40), "deadlifts", "hinge");
		// A usual credit that the user removed was not trained.
		log("sam", TODAY, "sprints", "vo2max");

		String body = insights("sam");
		assertThat(lastTrained(body, "hinge")).isEqualTo(TODAY.minusDays(9).toString());
		assertThat(lastTrained(body, "pull")).isEqualTo(TODAY.minusDays(9).toString());
		assertThat(lastTrained(body, "vo2max")).isEqualTo(TODAY.toString());
		assertThat(lastTrained(body, "high-neural")).isNull();
	}

	@Test
	void countsSkillSessionsOverallAndInTheLastFourWeeks() throws Exception {
		log("sam", TODAY, "mace-swings", "pull");
		log("sam", TODAY.minusDays(27), "mace-swings", "pull");
		log("sam", TODAY.minusDays(28), "mace-swings", "pull");
		log("sam", TODAY.minusDays(200), "mace-swings", "pull", "rotational");

		Map<String, Object> mace = skill(insights("sam"), "mace-swings");
		assertThat(mace).containsEntry("firstLogged", TODAY.minusDays(200).toString())
			.containsEntry("total", 4)
			.containsEntry("lastFourWeeks", 2);
	}

	@Test
	void listsOnlySkillPracticesEvenBeforeAnythingIsLogged() throws Exception {
		mvc.perform(get("/api/insights").with(signedInAs("sam")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.modalities[*].name",
					contains("Conditioning", "Strength", "Power", "Joint health and mobility")))
			.andExpect(jsonPath("$.skills[*].name", contains("Kettlebell complexes", "Mace swings", "Light club work",
					"Heavy snatches", "Landmine work")));

		assertThat(skill(insights("sam"), "mace-swings")).containsEntry("firstLogged", null)
			.containsEntry("total", 0)
			.containsEntry("lastFourWeeks", 0);
	}

	@Test
	void peopleSeeOnlyTheirOwnTraining() throws Exception {
		log("sam", TODAY, "mace-swings", "pull");

		String body = insights("alex");
		assertThat(lastTrained(body, "pull")).isNull();
		assertThat(skill(body, "mace-swings")).containsEntry("total", 0);
		mvc.perform(get("/api/insights")).andExpect(status().isUnauthorized());
	}

	private void log(String person, LocalDate date, String practiceId, String... methodIds) {
		Map<String, BigDecimal> credits = Stream.of(methodIds)
			.collect(Collectors.toMap(Function.identity(), id -> BigDecimal.ONE));
		sessions.log(accounts.find(person).orElseThrow(),
				new SessionDetails(UUID.randomUUID(), date, practiceId, BigDecimal.ONE, credits, null));
		entityManager.flush();
		entityManager.clear();
	}

	private String insights(String person) throws Exception {
		return mvc.perform(get("/api/insights").with(signedInAs(person)))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();
	}

	private static String lastTrained(String body, String methodId) {
		List<String> found = JsonPath.read(body, "$.modalities[*].methods[?(@.id == '" + methodId + "')].lastTrained");
		return found.getFirst();
	}

	private static Map<String, Object> skill(String body, String practiceId) {
		List<Map<String, Object>> found = JsonPath.read(body, "$.skills[?(@.id == '" + practiceId + "')]");
		return found.getFirst();
	}

}
