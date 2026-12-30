package com.trainingtracker.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

class LastFourWeeksTests {

	@Test
	void coversTwentyEightDaysIncludingTheLast() {
		LastFourWeeks weeks = new LastFourWeeks(LocalDate.of(2026, 12, 28));

		assertThat(weeks.start()).isEqualTo(LocalDate.of(2026, 12, 1));
		assertThat(weeks.start().datesUntil(weeks.end().plusDays(1))).hasSize(28);
	}

	@Test
	void todayDependsOnTheTimeZone() {
		// Sunday evening in New York is already Monday in Tokyo.
		Instant now = Instant.parse("2026-12-28T01:00:00Z");

		assertThat(LastFourWeeks.at(now, ZoneId.of("America/New_York")).end()).isEqualTo(LocalDate.of(2026, 12, 27));
		assertThat(LastFourWeeks.at(now, ZoneId.of("Asia/Tokyo")).end()).isEqualTo(LocalDate.of(2026, 12, 28));
	}

	@Test
	void seenFromAWeekTheyEndTodayOrWhenTheWeekDid() {
		LocalDate today = LocalDate.of(2026, 12, 29);

		assertThat(LastFourWeeks.upTo(Week.containing(today), today).end()).isEqualTo(today);
		assertThat(LastFourWeeks.upTo(Week.containing(LocalDate.of(2026, 12, 22)), today).end())
			.isEqualTo(LocalDate.of(2026, 12, 27));
	}

}
