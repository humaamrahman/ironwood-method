package com.trainingtracker.training;

import com.trainingtracker.account.User;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sessions")
class SessionController {

	private final Sessions sessions;

	SessionController(Sessions sessions) {
		this.sessions = sessions;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	SessionView log(User user, @RequestBody SessionDetails details) {
		return SessionView.of(sessions.log(user, details));
	}

	@PutMapping("/{id}")
	SessionView change(User user, @PathVariable long id, @RequestBody SessionDetails details) {
		return SessionView.of(sessions.change(user, id, details));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void delete(User user, @PathVariable long id) {
		sessions.delete(user, id);
	}

	@ExceptionHandler
	ProblemDetail unknown(UnknownSessionException problem) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, problem.getMessage());
	}

	@ExceptionHandler
	ProblemDetail malformed(MalformedSessionException problem) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, problem.getMessage());
	}

}
