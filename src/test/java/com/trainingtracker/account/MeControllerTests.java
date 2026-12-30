package com.trainingtracker.account;

import static com.trainingtracker.TestRequests.csrfToken;
import static com.trainingtracker.TestRequests.signedInAs;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.trainingtracker.ServerTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@ServerTest
@Transactional
class MeControllerTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	Accounts accounts;

	@BeforeEach
	void createAccounts() {
		accounts.signIn("google-sam", "Sam");
		accounts.signIn("google-alex", "Alex");
	}

	@Test
	void saysWhoIsSignedIn() throws Exception {
		mvc.perform(get("/api/me").with(signedInAs("google-sam")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("Sam"))
			.andExpect(jsonPath("$.timeZone").value("UTC"));
	}

	@Test
	void needsASignIn() throws Exception {
		mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
	}

	@Test
	void aSignInWithoutAnAccountHasToSignInAgain() throws Exception {
		mvc.perform(get("/api/me").with(signedInAs("google-unknown"))).andExpect(status().isUnauthorized());
	}

	@Test
	void savesTheTimeZoneForThatPersonOnly() throws Exception {
		changeTimeZone("google-sam", """
				{"timeZone": "America/New_York"}""").andExpect(status().isNoContent());

		mvc.perform(get("/api/me").with(signedInAs("google-sam")))
			.andExpect(jsonPath("$.timeZone").value("America/New_York"));
		mvc.perform(get("/api/me").with(signedInAs("google-alex"))).andExpect(jsonPath("$.timeZone").value("UTC"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "{\"timeZone\": \"Mars/Olympus\"}", "{\"timeZone\": \"\"}", "{}", "" })
	void refusesATimeZoneThatDoesNotExist(String body) throws Exception {
		changeTimeZone("google-sam", body).andExpect(status().isBadRequest());
	}

	private ResultActions changeTimeZone(String googleSubject, String body) throws Exception {
		return mvc.perform(put("/api/me/time-zone").with(signedInAs(googleSubject))
			.with(csrfToken())
			.contentType(MediaType.APPLICATION_JSON)
			.content(body));
	}

}
