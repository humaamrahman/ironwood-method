package com.trainingtracker.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import com.trainingtracker.ServerTest;
import com.trainingtracker.domain.Method;
import com.trainingtracker.domain.Modality;
import com.trainingtracker.domain.Practice;
import com.trainingtracker.domain.TargetProfile;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@ServerTest
class CatalogTests {

	@Autowired
	Catalog catalog;

	@Test
	void listsTheModalitiesInOrder() {
		assertThat(catalog.modalities()).extracting(Modality::name)
			.containsExactly("Conditioning", "Strength", "Power", "Joint health and mobility");
	}

	/** Keep this in step with docs/activities.md. */
	@Test
	void everyPracticeHasTheCreditsInTheActivityList() {
		assertThat(catalog.practices()).extracting(CatalogTests::describe)
			.containsExactly(
					"Kettlebell complexes (skill) = Power: Mixed, Conditioning: Tempo, Strength: Hinge",
					"Mace swings (skill) = Power: High neural, Strength: Rotational, Strength: Pull",
					"Sprints = Power: High neural, Conditioning: VO2max",
					"Light club work (skill) = Joint health and mobility: Shoulder",
					"Jump rope = Conditioning: Tempo",
					"Heavy snatches (skill) = Power: High neural, Strength: Hinge",
					"Burpees = Conditioning: VO2max",
					"Easy run = Conditioning: Zone 2",
					"Fast run = Conditioning: Tempo",
					"Squats and lunges = Strength: Knee-dominant",
					"Deadlifts = Strength: Hinge",
					"Push-ups and bench press = Strength: Push",
					"Pull-ups and rows = Strength: Pull",
					"Hanging leg raises = Strength: Core isolation",
					"Plyometrics and jumps = Power: High neural",
					"Agility work = Power: Mixed",
					"Landmine work (skill) = Power: Mixed, Strength: Rotational",
					"Banded pushdowns = Joint health and mobility: Elbow",
					"Inner and outer hip work = Joint health and mobility: Hip",
					"Back extensions = Joint health and mobility: Lower back",
					"Other Zone 2 = Conditioning: Zone 2",
					"Other tempo = Conditioning: Tempo",
					"Other VO2max = Conditioning: VO2max",
					"Other knee-dominant = Strength: Knee-dominant",
					"Other hinge = Strength: Hinge",
					"Other push = Strength: Push",
					"Other pull = Strength: Pull",
					"Other rotational = Strength: Rotational",
					"Other core isolation = Strength: Core isolation",
					"Other high neural = Power: High neural",
					"Other mixed = Power: Mixed",
					"Other elbow work = Joint health and mobility: Elbow",
					"Other shoulder work = Joint health and mobility: Shoulder",
					"Other hip work = Joint health and mobility: Hip",
					"Other lower back work = Joint health and mobility: Lower back",
					"Other joint or mobility work = Joint health and mobility: Other");
	}

	@Test
	void onlyKettlebellsAskAnExtraQuestion() {
		List<Practice> asking = catalog.practices().stream().filter(p -> p.extraQuestion().isPresent()).toList();

		assertThat(asking).extracting(Practice::id).containsExactly("kettlebell-complexes");
		Practice.ExtraQuestion question = asking.getFirst().extraQuestion().orElseThrow();
		assertThat(question.text()).isEqualTo("Any overhead pressing?");
		assertThat(question.method().id()).isEqualTo("push");
	}

	@Test
	void profilesHaveTheTargetsInTheSpec() {
		List<TargetProfile> profiles = catalog.targetProfiles();

		assertThat(profiles).extracting(TargetProfile::name).containsExactly("Balanced", "Rehab", "Warrior");
		assertThat(targets(profiles.get(0))).containsExactly(2, 2, 2, 2);
		assertThat(targets(profiles.get(1))).containsExactly(2, 1, 1, 4);
		assertThat(targets(profiles.get(2))).containsExactly(3, 3, 3, 2);
	}

	/** Targets in the order conditioning, strength, power, joint health. */
	private List<Integer> targets(TargetProfile profile) {
		return catalog.modalities()
			.stream()
			.map(modality -> profile.targets().target(modality))
			.map(BigDecimal::intValueExact)
			.toList();
	}

	private static String describe(Practice practice) {
		List<String> credits = practice.methods().stream().map(CatalogTests::describe).toList();
		return practice.name() + (practice.skill() ? " (skill)" : "") + " = " + String.join(", ", credits);
	}

	private static String describe(Method method) {
		return method.modality().name() + ": " + method.name();
	}

}
