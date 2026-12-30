package com.trainingtracker.training;

import static com.trainingtracker.TestRequests.csrfToken;
import static com.trainingtracker.TestRequests.signedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import com.trainingtracker.ServerTest;
import com.trainingtracker.account.Accounts;
import com.trainingtracker.domain.Week;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

@ServerTest
@Transactional
class SessionControllerTests {

	static final String MACE = """
			{"entryId": "7d1f2c0e-55a1-4f0b-9a35-0c8b1c1f6a01", "date": "2026-12-24",
			 "practiceId": "mace-swings", "effort": 0.5,
			 "credits": {"high-neural": 0.5, "rotational": 3.5}}""";

	static final String SPRINTS = """
			{"date": "2026-12-15", "practiceId": "sprints", "effort": 1,
			 "credits": {"vo2max": 4.5, "hip": 0.5}, "note": "Uphill"}""";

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
	void savesASessionAndReturnsIt() throws Exception {
		save("sam", MACE).andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.date").value("2026-12-24"))
			.andExpect(jsonPath("$.practiceId").value("mace-swings"))
			.andExpect(jsonPath("$.effort").value(0.5))
			.andExpect(jsonPath("$.credits[*].methodId", contains("rotational", "high-neural")))
			.andExpect(jsonPath("$.credits[*].value", contains(3.5, 0.5)));

		assertThat(savedFor("sam")).hasSize(1);
	}

	@Test
	void savesAGeneralEntryWithItsNote() throws Exception {
		save("sam", """
				{"entryId": "7d1f2c0e-55a1-4f0b-9a35-0c8b1c1f6a02", "date": "2026-12-24",
				 "practiceId": "other-core-isolation", "effort": 1, "credits": {"core-isolation": 1},
				 "note": " Ab wheel "}""").andExpect(status().isCreated())
			.andExpect(jsonPath("$.credits[*].methodId", contains("core-isolation")))
			.andExpect(jsonPath("$.note").value("Ab wheel"));
	}

	@Test
	void aNoteIsOptional() throws Exception {
		save("sam", MACE).andExpect(status().isCreated()).andExpect(jsonPath("$.note").isEmpty());
		save("sam", MACE.replaceFirst("\\{", "{\"note\": \"  \", ")).andExpect(status().isCreated())
			.andExpect(jsonPath("$.note").isEmpty());
	}

	@Test
	void aSessionAlwaysBelongsToTheSignedInPerson() throws Exception {
		long alex = accounts.find("alex").orElseThrow().id();

		save("sam", MACE.replaceFirst("\\{", "{\"userId\": " + alex + ", ")).andExpect(status().isCreated());

		assertThat(savedFor("sam")).hasSize(1);
		assertThat(savedFor("alex")).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = { "{}", "", "not json",
			"""
			{"date": "2026-12-24", "practiceId": "sprints", "effort": 1, "credits": {}}""",
			"""
			{"entryId": "7d1f2c0e-55a1-4f0b-9a35-0c8b1c1f6a01", "date": "2026-12-24", "practiceId": "unknown", "effort": 1, "credits": {}}""",
			"""
			{"entryId": "7d1f2c0e-55a1-4f0b-9a35-0c8b1c1f6a01", "date": "2026-12-24", "practiceId": "sprints", "effort": 1, "credits": {"unknown": 1}}""",
			"""
			{"entryId": "7d1f2c0e-55a1-4f0b-9a35-0c8b1c1f6a01", "date": "2026-12-24", "practiceId": "sprints", "effort": 1, "credits": {"vo2max": null}}""",
			"""
			{"entryId": "7d1f2c0e-55a1-4f0b-9a35-0c8b1c1f6a01", "date": "2026-12-24", "practiceId": "sprints", "effort": 1}""",
			"""
			{"entryId": "7d1f2c0e-55a1-4f0b-9a35-0c8b1c1f6a01", "date": "someday", "practiceId": "sprints", "effort": 1, "credits": {}}""" })
	void refusesAMalformedRequest(String body) throws Exception {
		save("sam", body).andExpect(status().isBadRequest());

		assertThat(savedFor("sam")).isEmpty();
	}

	@Test
	void needsASignInAndACsrfToken() throws Exception {
		mvc.perform(post("/api/sessions").with(csrfToken()).contentType(MediaType.APPLICATION_JSON).content(MACE))
			.andExpect(status().isUnauthorized());
		mvc.perform(post("/api/sessions").with(signedInAs("sam")).contentType(MediaType.APPLICATION_JSON).content(MACE))
			.andExpect(status().isForbidden());
	}

	@Test
	void changesEverythingAboutASession() throws Exception {
		long id = savedMace();

		change("sam", id, SPRINTS).andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(id))
			.andExpect(jsonPath("$.date").value("2026-12-15"))
			.andExpect(jsonPath("$.practiceName").value("Sprints"))
			.andExpect(jsonPath("$.effort").value(1))
			.andExpect(jsonPath("$.note").value("Uphill"));
		reload();

		// It has moved to the week of its new date, and the old credits are gone.
		assertThat(savedFor("sam")).isEmpty();
		LoggedSession moved = savedFor("sam", LocalDate.of(2026, 12, 15)).getFirst();
		assertThat(moved.session().credits()).extracting(credit -> credit.method().id()).containsExactly("vo2max", "hip");
		assertThat(moved.session().credits().getFirst().value()).isEqualByComparingTo("4.5");
	}

	@Test
	void deletesOnlyTheSessionAskedFor() throws Exception {
		long id = savedMace();
		save("sam", MACE.replace("6a01", "6a03")).andExpect(status().isCreated());

		remove("sam", id).andExpect(status().isNoContent());
		reload();

		assertThat(savedFor("sam")).hasSize(1).noneMatch(session -> session.id() == id);
		remove("sam", id).andExpect(status().isNotFound());
		change("sam", id, SPRINTS).andExpect(status().isNotFound());
	}

	@Test
	void nobodyCanChangeOrDeleteSomeoneElsesSession() throws Exception {
		long id = savedMace();

		change("alex", id, SPRINTS).andExpect(status().isNotFound());
		remove("alex", id).andExpect(status().isNotFound());
		reload();

		assertThat(savedFor("sam")).extracting(session -> session.practice().id()).containsExactly("mace-swings");
		assertThat(savedFor("alex", LocalDate.of(2026, 12, 15))).isEmpty();
	}

	@Test
	void aMalformedChangeLeavesTheSessionAsItWas() throws Exception {
		long id = savedMace();

		change("sam", id, "{}").andExpect(status().isBadRequest());
		change("sam", id, SPRINTS.replace("sprints", "unknown")).andExpect(status().isBadRequest());
		reload();

		assertThat(savedFor("sam")).extracting(session -> session.practice().id()).containsExactly("mace-swings");
	}

	private long savedMace() throws Exception {
		save("sam", MACE).andExpect(status().isCreated());
		reload();
		return savedFor("sam").getFirst().id();
	}

	private ResultActions change(String person, long id, String body) throws Exception {
		return mvc.perform(put("/api/sessions/" + id).with(signedInAs(person))
			.with(csrfToken())
			.contentType(MediaType.APPLICATION_JSON)
			.content(body));
	}

	private ResultActions remove(String person, long id) throws Exception {
		return mvc.perform(delete("/api/sessions/" + id).with(signedInAs(person)).with(csrfToken()));
	}

	private void reload() {
		entityManager.flush();
		entityManager.clear();
	}

	private ResultActions save(String person, String body) throws Exception {
		return mvc.perform(post("/api/sessions").with(signedInAs(person))
			.with(csrfToken())
			.contentType(MediaType.APPLICATION_JSON)
			.content(body));
	}

	private List<LoggedSession> savedFor(String person) {
		return savedFor(person, LocalDate.of(2026, 12, 24));
	}

	private List<LoggedSession> savedFor(String person, LocalDate date) {
		return sessions.in(accounts.find(person).orElseThrow(), Week.containing(date));
	}

}
