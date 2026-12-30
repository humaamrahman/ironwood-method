package com.trainingtracker.training;

/** The request doesn't describe a session. This is never about whether a score is right. */
public class MalformedSessionException extends RuntimeException {

	MalformedSessionException(String message) {
		super(message);
	}

}
