package com.trainingtracker.training;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** A saved session as the web app receives it. */
record SessionView(long id, LocalDate date, String practiceId, String practiceName, BigDecimal effort,
		List<CreditView> credits, String note) {

	record CreditView(String methodId, BigDecimal value) {
	}

	static SessionView of(LoggedSession logged) {
		return new SessionView(logged.id(), logged.session().date(), logged.practice().id(), logged.practice().name(),
				logged.effort(),
				logged.session()
					.credits()
					.stream()
					.map(credit -> new CreditView(credit.method().id(), credit.value()))
					.toList(),
				logged.note());
	}

}
