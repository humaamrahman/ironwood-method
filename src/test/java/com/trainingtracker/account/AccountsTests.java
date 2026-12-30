package com.trainingtracker.account;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.trainingtracker.ServerTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@ServerTest
@Transactional
class AccountsTests {

	@Autowired
	Accounts accounts;

	@Autowired
	JdbcClient jdbc;

	@Test
	void theFirstSignInCreatesAnAccount() {
		accounts.signIn("google-1", "Sam");

		assertThat(namesFor("google-1")).containsExactly("Sam");
	}

	@Test
	void signingInAgainKeepsOneAccountAndUpdatesTheName() {
		accounts.signIn("google-1", "Sam");
		accounts.signIn("google-1", "Samantha");

		assertThat(namesFor("google-1")).containsExactly("Samantha");
	}

	@Test
	void differentPeopleGetDifferentAccounts() {
		accounts.signIn("google-1", "Sam");
		accounts.signIn("google-2", "Sam");

		assertThat(namesFor("google-1")).hasSize(1);
		assertThat(namesFor("google-2")).hasSize(1);
	}

	@Test
	void aMissingNameDoesNotStopTheSignIn() {
		accounts.signIn("google-1", null);

		assertThat(namesFor("google-1")).hasSize(1);
	}

	private List<String> namesFor(String googleSubject) {
		return jdbc.sql("select name from app_user where google_subject = ?")
			.param(googleSubject)
			.query(String.class)
			.list();
	}

}
