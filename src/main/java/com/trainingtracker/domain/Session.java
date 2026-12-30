package com.trainingtracker.domain;

import java.time.LocalDate;
import java.util.List;

/** Training done on a date, with the credits the user chose for it. */
public record Session(LocalDate date, List<Credit> credits) {

	public Session {
		credits = List.copyOf(credits);
	}

}
