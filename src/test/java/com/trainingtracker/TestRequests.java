package com.trainingtracker;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;

import org.springframework.test.web.servlet.request.RequestPostProcessor;

import jakarta.servlet.http.Cookie;

/** Things a browser adds to its requests. */
public final class TestRequests {

	private TestRequests() {
	}

	public static RequestPostProcessor signedInAs(String googleSubject) {
		return oidcLogin().idToken(token -> token.subject(googleSubject));
	}

	/**
	 * The CSRF token as the web app sends it, in a cookie and a header. Use this and not Spring's csrf(), which changes
	 * how the shared server stores tokens and so affects other tests.
	 */
	public static RequestPostProcessor csrfToken() {
		return request -> {
			request.setCookies(new Cookie("XSRF-TOKEN", "test-token"));
			request.addHeader("X-XSRF-TOKEN", "test-token");
			return request;
		};
	}

}
