package com.trainingtracker.training;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.trainingtracker.account.User;
import com.trainingtracker.catalog.Catalog;
import com.trainingtracker.domain.LastFourWeeks;
import com.trainingtracker.domain.Practice;
import com.trainingtracker.training.TrainingSessionRepository.MethodHistory;
import com.trainingtracker.training.TrainingSessionRepository.PracticeHistory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Patterns across everything a user has logged. Information only: nothing here affects a score. */
@Service
@Transactional(readOnly = true)
public class Insights {

	private final TrainingSessionRepository sessions;

	private final Catalog catalog;

	Insights(TrainingSessionRepository sessions, Catalog catalog) {
		this.sessions = sessions;
		this.catalog = catalog;
	}

	/** The latest date each method earned a credit, by method ID. Methods with no credits are left out. */
	public Map<String, LocalDate> lastTrained(User user) {
		return sessions.methodHistory(user.id())
			.stream()
			.collect(Collectors.toMap(MethodHistory::getMethodId, MethodHistory::getLastTrained));
	}

	/** Every skill practice in display order, including any the user has never logged. */
	public List<SkillHistory> skills(User user) {
		LastFourWeeks recent = LastFourWeeks.at(Instant.now(), user.timeZone());
		Map<String, PracticeHistory> histories = sessions.practiceHistory(user.id(), recent.start())
			.stream()
			.collect(Collectors.toMap(PracticeHistory::getPracticeId, Function.identity()));
		return catalog.practices()
			.stream()
			.filter(Practice::skill)
			.map(practice -> history(practice, histories.get(practice.id())))
			.toList();
	}

	private static SkillHistory history(Practice practice, PracticeHistory logged) {
		if (logged == null) {
			return new SkillHistory(practice, null, 0, 0);
		}
		return new SkillHistory(practice, logged.getFirstLogged(), logged.getTotal(), logged.getRecent());
	}

}
