package com.trainingtracker.domain;

import java.util.Comparator;
import java.util.List;

/** A user's week, with the profile they chose and its own copy of the targets. */
public record WeeklyBlock(Week week, String profileId, Targets targets) {

	/**
	 * Starts a block with the profile and targets of the latest earlier block, or the default profile if there is none.
	 * Later blocks are ignored, because a user can log into an old week.
	 */
	public static WeeklyBlock start(Week week, List<WeeklyBlock> existing, TargetProfile defaultProfile) {
		return existing.stream()
			.filter(block -> block.week().start().isBefore(week.start()))
			.max(Comparator.comparing(block -> block.week().start()))
			.map(latest -> new WeeklyBlock(week, latest.profileId(), latest.targets()))
			.orElseGet(() -> new WeeklyBlock(week, defaultProfile.id(), defaultProfile.targets()));
	}

	/** The same week with another profile. This block, and every other week's, stays as it was. */
	public WeeklyBlock switchTo(TargetProfile profile) {
		return new WeeklyBlock(week, profile.id(), profile.targets());
	}

}
