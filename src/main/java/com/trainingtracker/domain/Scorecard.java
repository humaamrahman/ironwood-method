package com.trainingtracker.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Predicate;

/** One week's credits, added up when asked for. Totals have no cap. */
public record Scorecard(Week week, List<Credit> credits) {

	public Scorecard {
		credits = List.copyOf(credits);
	}

	/** Keeps the credits of the sessions dated in the week, and ignores other sessions. */
	public static Scorecard of(Week week, List<Session> sessions) {
		List<Credit> credits = sessions.stream()
			.filter(session -> week.contains(session.date()))
			.flatMap(session -> session.credits().stream())
			.toList();
		return new Scorecard(week, credits);
	}

	public BigDecimal total(Modality modality) {
		return sum(credit -> credit.method().modality().equals(modality));
	}

	public BigDecimal total(Method method) {
		return sum(credit -> credit.method().equals(method));
	}

	private BigDecimal sum(Predicate<Credit> wanted) {
		return credits.stream().filter(wanted).map(Credit::value).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

}
