package com.trainingtracker.training;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.trainingtracker.account.User;
import com.trainingtracker.catalog.Catalog;
import com.trainingtracker.domain.Method;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** When each method was last trained, and the history of each skill practice. */
@RestController
@RequestMapping("/api/insights")
class InsightsController {

	record InsightsView(List<ModalityView> modalities, List<SkillView> skills) {
	}

	record ModalityView(String id, String name, List<MethodView> methods) {
	}

	/** Last trained is null if the method has never earned a credit. */
	record MethodView(String id, String name, LocalDate lastTrained) {
	}

	/** First logged is null if the practice has never been logged. */
	record SkillView(String id, String name, LocalDate firstLogged, long total, long lastFourWeeks) {
	}

	private final Insights insights;

	private final Catalog catalog;

	InsightsController(Insights insights, Catalog catalog) {
		this.insights = insights;
		this.catalog = catalog;
	}

	@GetMapping
	InsightsView insights(User user) {
		return new InsightsView(modalities(insights.lastTrained(user)),
				insights.skills(user).stream().map(InsightsController::view).toList());
	}

	private List<ModalityView> modalities(Map<String, LocalDate> lastTrained) {
		List<Method> methods = catalog.methods();
		return catalog.modalities()
			.stream()
			.map(modality -> new ModalityView(modality.id(), modality.name(),
					methods.stream()
						.filter(method -> method.modality().equals(modality))
						.map(method -> new MethodView(method.id(), method.name(), lastTrained.get(method.id())))
						.toList()))
			.toList();
	}

	private static SkillView view(SkillHistory skill) {
		return new SkillView(skill.practice().id(), skill.practice().name(), skill.firstLogged(), skill.total(),
				skill.lastFourWeeks());
	}

}
