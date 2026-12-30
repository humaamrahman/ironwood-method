package com.trainingtracker.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class WeeklyBlockTests {

	static final Modality STRENGTH = new Modality("strength", "Strength", 1);
	static final Modality JOINT_HEALTH = new Modality("joint-health", "Joint health", 2);

	static final TargetProfile BALANCED = profile("balanced", "2", "2");
	static final TargetProfile REHAB = profile("rehab", "1", "4");

	static final Week WEEK_1 = new Week(LocalDate.of(2026, 12, 7));
	static final Week WEEK_2 = new Week(LocalDate.of(2026, 12, 14));
	static final Week WEEK_3 = new Week(LocalDate.of(2026, 12, 21));

	@Test
	void theFirstBlockUsesTheDefaultProfile() {
		WeeklyBlock block = WeeklyBlock.start(WEEK_1, List.of(), BALANCED);

		assertThat(block).isEqualTo(new WeeklyBlock(WEEK_1, "balanced", BALANCED.targets()));
	}

	@Test
	void aNewBlockCarriesOnFromTheLatestEarlierOne() {
		WeeklyBlock first = block(WEEK_1, BALANCED);
		WeeklyBlock second = block(WEEK_2, REHAB);

		// The order of the list doesn't matter.
		assertThat(WeeklyBlock.start(WEEK_3, List.of(first, second), BALANCED)).isEqualTo(block(WEEK_3, REHAB));
		assertThat(WeeklyBlock.start(WEEK_3, List.of(second, first), BALANCED)).isEqualTo(block(WEEK_3, REHAB));
	}

	@Test
	void aBlockForAnOldWeekIgnoresLaterOnes() {
		WeeklyBlock later = block(WEEK_3, REHAB);

		assertThat(WeeklyBlock.start(WEEK_2, List.of(later), BALANCED)).isEqualTo(block(WEEK_2, BALANCED));
	}

	@Test
	void aNewBlockKeepsTheEarlierTargetsEvenIfTheProfileHasChanged() {
		Targets oldTargets = profile("rehab", "0.5", "3").targets();
		WeeklyBlock earlier = new WeeklyBlock(WEEK_1, "rehab", oldTargets);

		assertThat(WeeklyBlock.start(WEEK_2, List.of(earlier), BALANCED).targets()).isEqualTo(oldTargets);
	}

	@Test
	void switchingProfileChangesOnlyThatBlock() {
		WeeklyBlock lastWeek = block(WEEK_2, BALANCED);
		WeeklyBlock thisWeek = WeeklyBlock.start(WEEK_3, List.of(lastWeek), BALANCED);

		WeeklyBlock switched = thisWeek.switchTo(REHAB);

		assertThat(switched.week()).isEqualTo(WEEK_3);
		assertThat(switched.targets().target(STRENGTH)).isEqualByComparingTo("1");
		assertThat(switched.targets().target(JOINT_HEALTH)).isEqualByComparingTo("4");
		assertThat(lastWeek.targets().target(STRENGTH)).isEqualByComparingTo("2");
		assertThat(lastWeek.targets().target(JOINT_HEALTH)).isEqualByComparingTo("2");
	}

	@Test
	void aModalityWithoutATargetHasATargetOfZero() {
		Modality added = new Modality("added-later", "Added later", 3);

		assertThat(BALANCED.targets().target(added)).isEqualByComparingTo("0");
	}

	private static WeeklyBlock block(Week week, TargetProfile profile) {
		return new WeeklyBlock(week, profile.id(), profile.targets());
	}

	private static TargetProfile profile(String id, String strength, String jointHealth) {
		return new TargetProfile(id, id,
				new Targets(Map.of(STRENGTH, new BigDecimal(strength), JOINT_HEALTH, new BigDecimal(jointHealth))));
	}

}
