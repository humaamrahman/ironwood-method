package com.trainingtracker.training;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * What a user enters for a session. The credits are the values they chose, by method ID. The entry ID is made by the web
 * app and stays the same if the entry is sent again. Changing a saved
 * session doesn't need one. The note is null if there isn't one.
 */
public record SessionDetails(UUID entryId, LocalDate date, String practiceId, BigDecimal effort, Map<String, BigDecimal> credits,
		String note) {

	public SessionDetails {
		note = note == null || note.isBlank() ? null : note.strip();
	}

}
