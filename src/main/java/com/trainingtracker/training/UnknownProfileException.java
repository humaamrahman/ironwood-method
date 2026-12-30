package com.trainingtracker.training;

public class UnknownProfileException extends RuntimeException {

	UnknownProfileException() {
		super("Unknown target profile");
	}

}
