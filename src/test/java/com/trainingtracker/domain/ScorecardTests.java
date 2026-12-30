package com.trainingtracker.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class ScorecardTests {

	static final Modality CONDITIONING = new Modality("conditioning", "Conditioning", 1);
	static final Modality STRENGTH = new Modality("strength", "Strength", 2);
	static final Modality POWER = new Modality("power", "Power", 3);
	static final Modality JOINT_HEALTH = new Modality("joint-health", "Joint health", 4);

	static final Method TEMPO = new Method("tempo", "Tempo", "", CONDITIONING);
	static final Method VO2MAX = new Method("vo2max", "VO2max", "", CONDITIONING);
	static final Method HINGE = new Method("hinge", "Hinge", "", STRENGTH);
	static final Method PUSH = new Method("push", "Push", "", STRENGTH);
	static final Method PULL = new Method("pull", "Pull", "", STRENGTH);
	static final Method ROTATIONAL = new Method("rotational", "Rotational", "", STRENGTH);
	static final Method HIGH_NEURAL = new Method("high-neural", "High neural", "", POWER);
	static final Method MIXED = new Method("mixed", "Mixed", "", POWER);

	static final LocalDate THURSDAY = LocalDate.of(2026, 12, 24);
	static final Week WEEK = Week.containing(THURSDAY);

	@Test
	void fullSprintsCountForPowerAndConditioning() {
		Scorecard scorecard = Scorecard.of(WEEK, List.of(session(THURSDAY, "1", HIGH_NEURAL, VO2MAX)));

		assertThat(scorecard.total(POWER)).isEqualByComparingTo("1");
		assertThat(scorecard.total(CONDITIONING)).isEqualByComparingTo("1");
	}

	@Test
	void fullKettlebellsWithPressingCountTwiceForStrength() {
		Scorecard scorecard = Scorecard.of(WEEK, List.of(session(THURSDAY, "1", MIXED, TEMPO, HINGE, PUSH)));

		assertThat(scorecard.total(POWER)).isEqualByComparingTo("1");
		assertThat(scorecard.total(CONDITIONING)).isEqualByComparingTo("1");
		assertThat(scorecard.total(STRENGTH)).isEqualByComparingTo("2");
	}

	@Test
	void partialMaceShowsEachStrengthMethod() {
		Scorecard scorecard = Scorecard.of(WEEK, List.of(session(THURSDAY, "0.5", HIGH_NEURAL, ROTATIONAL, PULL)));

		assertThat(scorecard.total(POWER)).isEqualByComparingTo("0.5");
		assertThat(scorecard.total(STRENGTH)).isEqualByComparingTo("1");
		assertThat(scorecard.total(ROTATIONAL)).isEqualByComparingTo("0.5");
		assertThat(scorecard.total(PULL)).isEqualByComparingTo("0.5");
	}

	@Test
	void totalsHaveNoCap() {
		Session session = session(THURSDAY, "1", HINGE);

		Scorecard scorecard = Scorecard.of(WEEK, List.of(session, session, session, session, session));

		assertThat(scorecard.total(STRENGTH)).isEqualByComparingTo("5");
	}

	@Test
	void untrainedModalitiesAndMethodsTotalZero() {
		Scorecard scorecard = Scorecard.of(WEEK, List.of(session(THURSDAY, "1", HINGE)));

		assertThat(scorecard.total(JOINT_HEALTH)).isEqualByComparingTo("0");
		assertThat(scorecard.total(PUSH)).isEqualByComparingTo("0");
	}

	@Test
	void movingASessionToAnotherWeekMovesItsCredits() {
		Week lastWeek = Week.containing(THURSDAY.minusWeeks(1));
		Session original = session(THURSDAY, "1", HINGE);
		Session moved = new Session(THURSDAY.minusWeeks(1), original.credits());

		assertThat(Scorecard.of(WEEK, List.of(original)).total(STRENGTH)).isEqualByComparingTo("1");
		assertThat(Scorecard.of(WEEK, List.of(moved)).total(STRENGTH)).isEqualByComparingTo("0");
		assertThat(Scorecard.of(lastWeek, List.of(moved)).total(STRENGTH)).isEqualByComparingTo("1");
	}

	private static Session session(LocalDate date, String value, Method... methods) {
		return new Session(date,
				Arrays.stream(methods).map(method -> new Credit(method, new BigDecimal(value))).toList());
	}

}
