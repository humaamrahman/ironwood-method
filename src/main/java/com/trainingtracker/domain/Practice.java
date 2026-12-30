package com.trainingtracker.domain;

import java.util.List;
import java.util.Optional;

/** Something a user can log, with the methods it credits by default, main benefit first. */
public record Practice(String id, String name, boolean skill, List<Method> methods,
		Optional<ExtraQuestion> extraQuestion) {

	public Practice {
		methods = List.copyOf(methods);
	}

	/** A yes or no question asked when logging. Yes adds a credit for the method. */
	public record ExtraQuestion(String text, Method method) {
	}

}
