package com.trainingtracker.account;

import java.time.ZoneId;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** The people who use the app. */
@Service
public class Accounts {

	private final UserRepository users;

	Accounts(UserRepository users) {
		this.users = users;
	}

	/** Creates the account the first time someone signs in, and keeps their name up to date after that. */
	@Transactional
	public void signIn(String googleSubject, String name) {
		users.createOrRename(googleSubject, name == null ? "Trainee" : name);
	}

	@Transactional(readOnly = true)
	public Optional<User> find(String googleSubject) {
		return users.findByGoogleSubject(googleSubject).map(UserEntity::toUser);
	}

	/** Makes other changes by the same user wait until the current one has finished. */
	@Transactional(propagation = Propagation.MANDATORY)
	public void takeTurn(User user) {
		users.lock(user.id());
	}

	@Transactional
	public void changeTimeZone(User user, ZoneId timeZone) {
		users.updateTimeZone(user.id(), timeZone.getId());
	}

}
