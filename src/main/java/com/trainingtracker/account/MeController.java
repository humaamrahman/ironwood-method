package com.trainingtracker.account;

import java.time.DateTimeException;
import java.time.ZoneId;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** The signed-in person. */
@RestController
@RequestMapping("/api/me")
class MeController {

	record Me(String name, String timeZone) {
	}

	record TimeZoneChange(String timeZone) {
	}

	private final Accounts accounts;

	MeController(Accounts accounts) {
		this.accounts = accounts;
	}

	@GetMapping
	Me me(User user) {
		return new Me(user.name(), user.timeZone().getId());
	}

	@PutMapping("/time-zone")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void changeTimeZone(User user, @RequestBody TimeZoneChange change) {
		accounts.changeTimeZone(user, parse(change.timeZone()));
	}

	private static ZoneId parse(String timeZone) {
		if (timeZone == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "timeZone is missing");
		}
		try {
			return ZoneId.of(timeZone);
		}
		catch (DateTimeException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown time zone", ex);
		}
	}

}
