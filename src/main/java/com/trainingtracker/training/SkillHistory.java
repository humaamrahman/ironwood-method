package com.trainingtracker.training;

import java.time.LocalDate;

import com.trainingtracker.domain.Practice;

/** How often a user has logged a skill practice. First logged is null if they never have. */
public record SkillHistory(Practice practice, LocalDate firstLogged, long total, long lastFourWeeks) {
}
