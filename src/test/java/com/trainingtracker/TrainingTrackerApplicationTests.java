package com.trainingtracker;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

@ServerTest
class TrainingTrackerApplicationTests {

	@Autowired
	JdbcClient jdbc;

	@Test
	void startsAndConnectsToPostgres() {
		String version = jdbc.sql("select version()").query(String.class).single();

		assertThat(version).startsWith("PostgreSQL 18");
	}

}
