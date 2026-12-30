package com.trainingtracker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Checks the tables and starting data that Flyway creates. */
@ServerTest
class ReferenceDataTests {

	@Autowired
	JdbcClient jdbc;

	@ParameterizedTest
	@CsvSource({ "modality, 4", "method, 16", "practice, 36", "target_profile, 3" })
	void loadsEveryRow(String table, int expected) {
		assertThat(count("select count(*) from " + table)).isEqualTo(expected);
	}

	@Test
	void everyPracticeCreditsAtLeastOneMethod() {
		assertThat(count("""
				select count(*) from practice p
				where not exists (select 1 from practice_method pm where pm.practice_id = p.id)
				""")).isZero();
	}

	@Test
	void everyProfileHasATargetForEveryModality() {
		assertThat(count("""
				select count(*) from target_profile p cross join modality m
				where not exists (
					select 1 from profile_target t where t.profile_id = p.id and t.modality_id = m.id)
				""")).isZero();
	}

	@Test
	void refusesAMethodWithAnUnknownModality() {
		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.sql("""
				insert into method (id, modality_id, name, examples, display_order)
				values ('test', 'no-such-modality', 'Test', 'Test', 1)
				""").update());
	}

	private int count(String sql) {
		return jdbc.sql(sql).query(Integer.class).single();
	}

}
