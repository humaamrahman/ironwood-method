package com.trainingtracker.domain;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** How often a skill was practised. Information only: skill earns no credit of its own. */
public record SkillPractice(Practice practice, int thisWeek, int lastFourWeeks) {

	/**
	 * Each skill practised in four weeks, most practised first. Takes the practice of every session in the week, and in the
	 * four weeks that include it.
	 */
	public static List<SkillPractice> of(List<Practice> week, List<Practice> fourWeeks) {
		return fourWeeks.stream()
			.filter(Practice::skill)
			.distinct()
			.map(practice -> new SkillPractice(practice, Collections.frequency(week, practice),
					Collections.frequency(fourWeeks, practice)))
			.sorted(Comparator.comparingInt(SkillPractice::lastFourWeeks).reversed())
			.toList();
	}

}
