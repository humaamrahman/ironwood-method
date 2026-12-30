package com.trainingtracker.catalog;

import static com.trainingtracker.TestRequests.signedInAs;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;

import com.trainingtracker.ServerTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@ServerTest
class CatalogControllerTests {

	@Autowired
	MockMvc mvc;

	@Test
	void listsPracticesWithTheirMethodsAndExtraQuestion() throws Exception {
		mvc.perform(get("/api/catalog").with(signedInAs("sam")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.practices", hasSize(36)))
			.andExpect(jsonPath("$.practices[0].id").value("kettlebell-complexes"))
			.andExpect(jsonPath("$.practices[0].skill").value(true))
			.andExpect(jsonPath("$.practices[0].methodIds", contains("mixed", "tempo", "hinge")))
			.andExpect(jsonPath("$.practices[0].extraQuestion.text").value("Any overhead pressing?"))
			.andExpect(jsonPath("$.practices[0].extraQuestion.methodId").value("push"))
			.andExpect(jsonPath("$.practices[1].extraQuestion", nullValue()));
	}

	@Test
	void listsEveryMethodUnderItsModality() throws Exception {
		mvc.perform(get("/api/catalog").with(signedInAs("sam")))
			.andExpect(jsonPath("$.modalities[*].name",
					contains("Conditioning", "Strength", "Power", "Joint health and mobility")))
			.andExpect(jsonPath("$.modalities[0].methods[*].name", contains("Zone 2", "Tempo", "VO2max")))
			.andExpect(jsonPath("$.modalities[*].methods[*]", hasSize(16)))
			.andExpect(jsonPath("$.modalities[1].methods[0].description").value("All kinds of squat and lunge variations"));
	}

	/**
	 * Clients test with a copy of this response. If the starting data changes on purpose, copy target/catalog.json over
	 * src/test/resources/catalog.json, and update each client's copy.
	 */
	@Test
	void matchesTheCopyClientsAreTestedWith() throws Exception {
		var response = mvc.perform(get("/api/catalog").with(signedInAs("sam")));
		Files.write(Path.of("target/catalog.json"), response.andReturn().getResponse().getContentAsByteArray());

		String copy = Files.readString(Path.of("src/test/resources/catalog.json"));
		response.andExpect(content().json(copy, JsonCompareMode.STRICT));
	}

	@Test
	void needsASignIn() throws Exception {
		mvc.perform(get("/api/catalog")).andExpect(status().isUnauthorized());
	}

}
