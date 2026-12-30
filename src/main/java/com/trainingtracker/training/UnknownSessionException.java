package com.trainingtracker.training;

/** The user has no such session. Someone else's session looks exactly the same as one that doesn't exist. */
public class UnknownSessionException extends RuntimeException {

	UnknownSessionException() {
		super("Unknown session");
	}

}
