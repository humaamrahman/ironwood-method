package com.trainingtracker.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** The 28 days up to and including a day. Unlike a {@link Week}, it can start on any day. */
public record LastFourWeeks(LocalDate end) {

	private static final int DAYS = 28;

	/** The last four weeks at this moment for someone in the given time zone. */
	public static LastFourWeeks at(Instant now, ZoneId zone) {
		return new LastFourWeeks(LocalDate.ofInstant(now, zone));
	}

	/** The last four weeks as seen from a week: up to its end, or up to today if it isn't over. */
	public static LastFourWeeks upTo(Week week, LocalDate today) {
		return new LastFourWeeks(today.isBefore(week.end()) ? today : week.end());
	}

	/** The first of the 28 days. */
	public LocalDate start() {
		return end.minusDays(DAYS - 1);
	}

}
