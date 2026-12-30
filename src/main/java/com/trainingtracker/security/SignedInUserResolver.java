package com.trainingtracker.security;

import java.util.List;

import com.trainingtracker.account.Accounts;
import com.trainingtracker.account.User;

import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Gives a controller method the signed-in person when it has a User parameter. The user always comes from the sign-in,
 * never from anything in the request, so nobody can ask for someone else's data by changing an ID.
 */
@Component
class SignedInUserResolver implements HandlerMethodArgumentResolver, WebMvcConfigurer {

	private final Accounts accounts;

	SignedInUserResolver(Accounts accounts) {
		this.accounts = accounts;
	}

	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
		resolvers.add(this);
	}

	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return parameter.getParameterType().equals(User.class);
	}

	@Override
	public User resolveArgument(MethodParameter parameter, ModelAndViewContainer container, NativeWebRequest request,
			WebDataBinderFactory binderFactory) {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.getPrincipal() instanceof OidcUser google) {
			return accounts.find(google.getSubject()).orElseThrow(SignedInUserResolver::notSignedIn);
		}
		throw notSignedIn();
	}

	private static ResponseStatusException notSignedIn() {
		return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
	}

}
