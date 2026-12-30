package com.trainingtracker.domain;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;

/** A seven-day block, Monday to Sunday, identified by its Monday. */
public record Week(LocalDate start) {

	public Week {
		if (start.getDayOfWeek() != DayOfWeek.MONDAY) {
			throw new IllegalArgumentException("A week starts on a Monday, but " + start + " is a " + start.getDayOfWeek());
		}
	}

	/** The week that a date falls in. */
	public static Week containing(LocalDate date) {
		return new Week(date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
	}

	/** The week it is at this moment for someone in the given time zone. */
	public static Week at(Instant now, ZoneId zone) {
		return containing(LocalDate.ofInstant(now, zone));
	}

	/** The Sunday that ends the week. */
	public LocalDate end() {
		return start.plusDays(6);
	}

	public boolean contains(LocalDate date) {
		return !date.isBefore(start) && !date.isAfter(end());
	}

}
