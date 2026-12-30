package com.trainingtracker.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

class WeekTests {

	// 21 December 2026 is a Monday.
	static final LocalDate MONDAY = LocalDate.of(2026, 12, 21);
	static final LocalDate SUNDAY = LocalDate.of(2026, 12, 27);

	@Test
	void runsFromMondayToSunday() {
		Week week = Week.containing(LocalDate.of(2026, 12, 24));

		assertThat(week.start()).isEqualTo(MONDAY);
		assertThat(week.end()).isEqualTo(SUNDAY);
	}

	@Test
	void mondayAndSundayBelongToTheSameWeek() {
		assertThat(Week.containing(MONDAY)).isEqualTo(Week.containing(SUNDAY));
	}

	@Test
	void theDayAfterSundayStartsANewWeek() {
		assertThat(Week.containing(SUNDAY.plusDays(1)).start()).isEqualTo(LocalDate.of(2026, 12, 28));
	}

	@Test
	void aWeekCanCrossTheYearEnd() {
		Week week = Week.containing(LocalDate.of(2027, 1, 1));

		assertThat(week.start()).isEqualTo(LocalDate.of(2026, 12, 28));
		assertThat(week.end()).isEqualTo(LocalDate.of(2027, 1, 3));
	}

	@Test
	void containsOnlyItsOwnDates() {
		Week week = new Week(MONDAY);

		assertThat(week.contains(MONDAY)).isTrue();
		assertThat(week.contains(SUNDAY)).isTrue();
		assertThat(week.contains(MONDAY.minusDays(1))).isFalse();
		assertThat(week.contains(SUNDAY.plusDays(1))).isFalse();
	}

	@Test
	void theCurrentWeekDependsOnTheTimeZone() {
		// Sunday evening in New York is already Monday in Tokyo.
		Instant now = Instant.parse("2026-12-28T01:00:00Z");

		assertThat(Week.at(now, ZoneId.of("America/New_York")).start()).isEqualTo(MONDAY);
		assertThat(Week.at(now, ZoneId.of("Asia/Tokyo")).start()).isEqualTo(LocalDate.of(2026, 12, 28));
	}

	@Test
	void cannotStartOnAnotherDay() {
		assertThatIllegalArgumentException().isThrownBy(() -> new Week(SUNDAY));
	}

}
