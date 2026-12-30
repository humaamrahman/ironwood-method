package com.trainingtracker.account;

import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface UserRepository extends Repository<UserEntity, Long> {

	Optional<UserEntity> findByGoogleSubject(String googleSubject);

	@Query(nativeQuery = true, value = "select id from app_user where id = :id for update")
	Long lock(long id);

	// One statement, so two sign-ins at the same moment can't create two accounts.
	@Modifying(clearAutomatically = true)
	@Query(nativeQuery = true, value = """
			insert into app_user (google_subject, name) values (:googleSubject, :name)
			on conflict (google_subject) do update set name = excluded.name
			""")
	void createOrRename(String googleSubject, String name);

	@Modifying(clearAutomatically = true)
	@Query("update UserEntity u set u.timeZone = :timeZone where u.id = :id")
	void updateTimeZone(long id, String timeZone);

}
