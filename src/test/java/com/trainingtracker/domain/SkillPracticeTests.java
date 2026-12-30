package com.trainingtracker.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class SkillPracticeTests {

	static final Practice CLUBS = new Practice("light-club-work", "Light club work", true, List.of(), Optional.empty());
	static final Practice MACE = new Practice("mace-swings", "Mace swings", true, List.of(), Optional.empty());
	static final Practice DEADLIFTS = new Practice("deadlifts", "Deadlifts", false, List.of(), Optional.empty());

	@Test
	void countsEachSkillInTheWeekAndTheFourWeeksMostPractisedFirst() {
		List<SkillPractice> skills = SkillPractice.of(List.of(CLUBS, DEADLIFTS, CLUBS),
				List.of(MACE, DEADLIFTS, CLUBS, CLUBS, DEADLIFTS, CLUBS));

		assertThat(skills).containsExactly(new SkillPractice(CLUBS, 2, 3), new SkillPractice(MACE, 0, 1));
	}

	@Test
	void thereCanBeNone() {
		assertThat(SkillPractice.of(List.of(DEADLIFTS), List.of(DEADLIFTS))).isEmpty();
	}

}
