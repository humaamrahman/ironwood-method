package com.trainingtracker;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Upgrades a V1 database that already has training in it, in a schema of its own, to check that nothing saved changes. */
@ServerTest
class TaxonomyMigrationTests {

	private static final String SCHEMA = "taxonomy_migration_test";

	@Autowired
	DataSource dataSource;

	@Autowired
	JdbcClient jdbc;

	@BeforeEach
	void startWithTheV1Taxonomy() {
		flyway("7").migrate();
	}

	@AfterEach
	void removeTheSchema() {
		jdbc.sql("drop schema " + SCHEMA + " cascade").update();
	}

	@Test
	void savedSessionsKeepTheirCreditsAndShowTheNewNames() {
		jdbc.sql("insert into %s.app_user (google_subject, name) values ('sam', 'Sam')".formatted(SCHEMA)).update();
		log("light-club-work", "zone-2", "shoulder", "elbow");
		log("elbow-work", "elbow");
		List<String> before = credits();

		flyway("8").migrate();

		assertThat(before).hasSize(4);
		assertThat(credits()).isEqualTo(before);
		assertThat(jdbc.sql("""
				select p.name from %1$s.training_session s join %1$s.practice p on p.id = s.practice_id order by s.id
				""".formatted(SCHEMA)).query(String.class).list()).containsExactly("Light club work", "Other elbow work");
	}

	@Test
	void savedWeeksKeepTheirTargets() {
		jdbc.sql("insert into %s.app_user (google_subject, name) values ('sam', 'Sam')".formatted(SCHEMA)).update();
		jdbc.sql("""
				insert into %1$s.weekly_block (user_id, start_date, profile_id)
				select id, date '2026-12-21', 'rehab' from %1$s.app_user
				""".formatted(SCHEMA)).update();
		jdbc.sql("""
				insert into %1$s.weekly_block_target (block_id, modality_id, target)
				select id, 'joint-health', 4 from %1$s.weekly_block
				""".formatted(SCHEMA)).update();

		flyway("8").migrate();

		assertThat(jdbc.sql("""
				select m.name || ' ' || t.target from %1$s.weekly_block_target t
				join %1$s.modality m on m.id = t.modality_id
				""".formatted(SCHEMA)).query(String.class).list()).containsExactly("Joint health and mobility 4");
	}

	private Flyway flyway(String version) {
		return Flyway.configure().dataSource(dataSource).schemas(SCHEMA).target(version).load();
	}

	private void log(String practiceId, String... methodIds) {
		long session = jdbc.sql("""
				insert into %1$s.training_session (user_id, session_date, practice_id, effort, entry_id)
				select id, date '2026-12-24', ?, 1, gen_random_uuid() from %1$s.app_user returning id
				""".formatted(SCHEMA)).param(practiceId).query(Long.class).single();
		for (String methodId : methodIds) {
			jdbc.sql("insert into %s.credit (session_id, method_id, value) values (?, ?, 1)".formatted(SCHEMA))
				.params(session, methodId)
				.update();
		}
	}

	private List<String> credits() {
		return jdbc.sql("""
				select session_id || ' ' || method_id || ' ' || value from %s.credit order by session_id, method_id
				""".formatted(SCHEMA)).query(String.class).list();
	}

}
