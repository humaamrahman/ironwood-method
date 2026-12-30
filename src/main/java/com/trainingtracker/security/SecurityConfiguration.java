package com.trainingtracker.security;

import com.trainingtracker.account.Accounts;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

@Configuration(proxyBeanMethods = false)
class SecurityConfiguration {

	@Bean
	SecurityFilterChain security(HttpSecurity http) throws Exception {
		return http
			// Anything else outside /api, such as the steps of signing in, is public. All data is under /api and needs a sign-in.
			.authorizeHttpRequests(requests -> requests.requestMatchers("/api/health")
				.permitAll()
				.requestMatchers("/api/**")
				.authenticated()
				.anyRequest()
				.permitAll())
			.oauth2Login(login -> login.defaultSuccessUrl("/", true).failureUrl("/?sign-in=failed"))
			// The web app decides when to show the sign-in button, so the API answers 401 and never redirects.
			.exceptionHandling(errors -> errors
				.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
			// Otherwise every refused request would store a session.
			.requestCache(RequestCacheConfigurer::disable)
			.logout(logout -> logout.logoutUrl("/api/logout")
				.logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
			// Changes need a token that other websites can't read. The web app copies it from a cookie to a header.
			.csrf(CsrfConfigurer::spa)
			.build();
	}

	/** Runs after Google confirms who someone is. */
	@Bean
	OAuth2UserService<OidcUserRequest, OidcUser> googleUsers(Accounts accounts) {
		OidcUserService google = new OidcUserService();
		return request -> {
			OidcUser user = google.loadUser(request);
			accounts.signIn(user.getSubject(), user.getFullName());
			return user;
		};
	}

}
