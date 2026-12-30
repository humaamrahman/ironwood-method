package com.trainingtracker.catalog;

import java.util.List;

import com.trainingtracker.domain.Method;
import com.trainingtracker.domain.Practice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Everything the web app needs to fill in a review: the practices, and every method a credit can go to. */
@RestController
class CatalogController {

	record CatalogView(List<ModalityView> modalities, List<PracticeView> practices) {
	}

	record ModalityView(String id, String name, List<MethodView> methods) {
	}

	record MethodView(String id, String name, String description) {
	}

	/** Methods are listed main benefit first. The extra question is null for most practices. */
	record PracticeView(String id, String name, boolean skill, List<String> methodIds, ExtraQuestionView extraQuestion) {
	}

	record ExtraQuestionView(String text, String methodId) {
	}

	private final Catalog catalog;

	CatalogController(Catalog catalog) {
		this.catalog = catalog;
	}

	@GetMapping("/api/catalog")
	CatalogView catalog() {
		List<Method> methods = catalog.methods();
		List<ModalityView> modalities = catalog.modalities()
			.stream()
			.map(modality -> new ModalityView(modality.id(), modality.name(),
					methods.stream()
						.filter(method -> method.modality().equals(modality))
						.map(method -> new MethodView(method.id(), method.name(), method.description()))
						.toList()))
			.toList();
		return new CatalogView(modalities, catalog.practices().stream().map(CatalogController::view).toList());
	}

	private static PracticeView view(Practice practice) {
		return new PracticeView(practice.id(), practice.name(), practice.skill(),
				practice.methods().stream().map(Method::id).toList(),
				practice.extraQuestion()
					.map(question -> new ExtraQuestionView(question.text(), question.method().id()))
					.orElse(null));
	}

}
