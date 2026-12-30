package com.trainingtracker.training;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.trainingtracker.account.User;
import com.trainingtracker.catalog.Catalog;
import com.trainingtracker.domain.Method;
import com.trainingtracker.domain.Practice;
import com.trainingtracker.domain.Scorecard;
import com.trainingtracker.domain.SkillPractice;
import com.trainingtracker.domain.TargetProfile;
import com.trainingtracker.domain.Week;
import com.trainingtracker.domain.WeeklyBlock;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The weekly scorecard. */
@RestController
@RequestMapping("/api/weeks")
class WeekController {

	/** Current is true for the week it is now, where the user is. */
	record WeekView(LocalDate start, LocalDate end, boolean current, String profileId, List<ProfileView> profiles,
			List<ModalityView> modalities, List<SkillPracticeView> skillPractice, List<SessionView> sessions) {
	}

	record ProfileView(String id, String name) {
	}

	record ModalityView(String id, String name, BigDecimal total, BigDecimal target, List<MethodView> methods) {
	}

	record MethodView(String id, String name, BigDecimal total) {
	}

	/** The sessions of one skill in the week, and in the 28 days up to its end, or up to today if it isn't over. */
	record SkillPracticeView(String id, String name, int thisWeek, int lastFourWeeks) {
	}

	record ProfileChoice(String profileId) {
	}

	private final Sessions sessions;

	private final WeeklyBlocks blocks;

	private final Catalog catalog;

	WeekController(Sessions sessions, WeeklyBlocks blocks, Catalog catalog) {
		this.sessions = sessions;
		this.blocks = blocks;
		this.catalog = catalog;
	}

	/** The week that contains a date. */
	@GetMapping("/{date}")
	WeekView week(User user, @PathVariable LocalDate date) {
		return view(user, Week.containing(date));
	}

	@PutMapping("/current/profile")
	WeekView switchProfile(User user, @RequestBody ProfileChoice choice) {
		Week current = currentWeek(user);
		blocks.switchProfile(user, current, choice.profileId());
		return view(user, current);
	}

	@ExceptionHandler
	ProblemDetail unknownProfile(UnknownProfileException problem) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, problem.getMessage());
	}

	private WeekView view(User user, Week week) {
		WeeklyBlock block = blocks.look(user, week);
		List<LoggedSession> logged = sessions.in(user, week).reversed();
		Scorecard scorecard = Scorecard.of(week, logged.stream().map(LoggedSession::session).toList());
		List<Method> methods = catalog.methods();
		List<ModalityView> modalities = catalog.modalities()
			.stream()
			.map(modality -> new ModalityView(modality.id(), modality.name(), scorecard.total(modality),
					block.targets().target(modality),
					methods.stream()
						.filter(method -> method.modality().equals(modality))
						.map(method -> new MethodView(method.id(), method.name(), scorecard.total(method)))
						.toList()))
			.toList();
		return new WeekView(week.start(), week.end(), week.equals(currentWeek(user)), block.profileId(), profiles(),
				modalities, sessions.skillPractice(user, week).stream().map(WeekController::view).toList(),
				logged.stream().map(SessionView::of).toList());
	}

	private List<ProfileView> profiles() {
		return catalog.targetProfiles().stream().map(WeekController::view).toList();
	}

	private static ProfileView view(TargetProfile profile) {
		return new ProfileView(profile.id(), profile.name());
	}

	private static SkillPracticeView view(SkillPractice skill) {
		Practice practice = skill.practice();
		return new SkillPracticeView(practice.id(), practice.name(), skill.thisWeek(), skill.lastFourWeeks());
	}

	private static Week currentWeek(User user) {
		return Week.at(Instant.now(), user.timeZone());
	}

}
