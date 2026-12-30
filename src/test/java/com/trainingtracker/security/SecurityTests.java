package com.trainingtracker.security;

import static com.trainingtracker.TestRequests.csrfToken;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import com.trainingtracker.ServerTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.session.SessionRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@ServerTest
@Transactional
class SecurityTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	JdbcClient jdbc;

	@Autowired
	SessionRepository<?> sessions;

	@Autowired
	ClientRegistrationRepository registrations;

	@Autowired
	OAuth2UserService<OidcUserRequest, OidcUser> googleUsers;

	@Test
	void theHealthCheckIsPublic() throws Exception {
		mvc.perform(get("/api/health")).andExpect(status().isOk());
	}

	@Test
	void dataNeedsASignInAndARefusalStoresNoSession() throws Exception {
		int before = count("spring_session");

		mvc.perform(get("/api/anything")).andExpect(status().isUnauthorized());

		assertThat(count("spring_session")).isEqualTo(before);
	}

	@Test
	void aSignedInUserGetsPastTheSignInCheck() throws Exception {
		// Nothing lives at this address, so getting through means "not found".
		mvc.perform(get("/api/anything").with(oidcLogin())).andExpect(status().isNotFound());
	}

	@Test
	void signingInGoesToGoogleWithoutAskingForEmail() throws Exception {
		MockHttpServletResponse response = mvc.perform(get("/oauth2/authorization/google"))
			.andExpect(status().is3xxRedirection())
			.andReturn()
			.getResponse();

		assertThat(response.getRedirectedUrl()).startsWith("https://accounts.google.com/")
			.contains("scope=openid%20profile&");
		assertThat(response.getHeaders("Set-Cookie")).anySatisfy(cookie -> assertThat(cookie).startsWith("SESSION=")
			.contains("Max-Age=" + Duration.ofDays(400).toSeconds(), "HttpOnly", "SameSite=Lax"));
	}

	@Test
	void theSignInAddressFollowsTheHostTheBrowserUsed() throws Exception {
		String url = mvc
			.perform(get("/oauth2/authorization/google").header("X-Forwarded-Proto", "https")
				.header("X-Forwarded-Host", "ironwood.example"))
			.andReturn()
			.getResponse()
			.getRedirectedUrl();

		assertThat(url).contains("redirect_uri=https://ironwood.example/login/oauth2/code/google");
	}

	@Test
	void sessionsLastThirtyDaysFromTheLastVisit() {
		assertThat(sessions.createSession().getMaxInactiveInterval()).isEqualTo(Duration.ofDays(30));
	}

	@Test
	void signingInWithGoogleCreatesTheAccount() {
		Instant now = Instant.now();
		// Without a user info address, Spring uses the ID token alone and doesn't call Google.
		ClientRegistration google = ClientRegistration
			.withClientRegistration(registrations.findByRegistrationId("google"))
			.userInfoUri(null)
			.build();
		OidcIdToken idToken = new OidcIdToken("token", now, now.plusSeconds(60), Map.of("sub", "google-9", "name", "Sam"));
		OAuth2AccessToken accessToken = new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, "token", now,
				now.plusSeconds(60));

		googleUsers.loadUser(new OidcUserRequest(google, accessToken, idToken));

		assertThat(jdbc.sql("select name from app_user where google_subject = 'google-9'").query(String.class).single())
			.isEqualTo("Sam");
	}

	@Test
	void signingOutNeedsTheCsrfToken() throws Exception {
		mvc.perform(post("/api/logout").with(oidcLogin())).andExpect(status().isForbidden());
		mvc.perform(post("/api/logout").with(oidcLogin()).with(csrfToken())).andExpect(status().isNoContent());
	}

	/** A client's host may keep copies of what it passes on, so every answer has to refuse. */
	@ParameterizedTest
	@ValueSource(strings = { "/api/me", "/api/catalog", "/api/health", "/oauth2/authorization/google" })
	void dataAndSigningInAreNeverKept(String path) throws Exception {
		MockHttpServletResponse response = mvc.perform(get(path)).andReturn().getResponse();

		assertThat(response.getHeader("Cache-Control")).contains("no-store");
		assertThat(response.getHeader("CDN-Cache-Control")).isNull();
	}

	/** A client needs it before its first change. */
	@Test
	void askingWhoIsSignedInSetsTheCsrfCookie() throws Exception {
		MockHttpServletResponse response = mvc.perform(get("/api/me")).andReturn().getResponse();

		assertThat(response.getHeaders("Set-Cookie")).anySatisfy(cookie -> assertThat(cookie).startsWith("XSRF-TOKEN="));
	}

	private int count(String table) {
		return jdbc.sql("select count(*) from " + table).query(Integer.class).single();
	}

}
