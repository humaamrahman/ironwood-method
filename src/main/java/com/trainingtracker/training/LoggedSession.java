package com.trainingtracker.training;

import java.math.BigDecimal;

import com.trainingtracker.domain.Practice;
import com.trainingtracker.domain.Session;

/** A saved session. The note is null if there isn't one. */
public record LoggedSession(long id, Practice practice, BigDecimal effort, Session session, String note) {
}
