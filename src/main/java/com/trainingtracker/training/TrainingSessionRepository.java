package com.trainingtracker.training;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

/** Every query asks for the user, so one person's sessions never reach another. */
interface TrainingSessionRepository extends Repository<TrainingSessionEntity, Long> {

	TrainingSessionEntity save(TrainingSessionEntity session);

	void delete(TrainingSessionEntity session);

	Optional<TrainingSessionEntity> findByUserIdAndId(long userId, long id);

	Optional<TrainingSessionEntity> findByUserIdAndEntryId(long userId, UUID entryId);

	@EntityGraph(attributePaths = "credits")
	List<TrainingSessionEntity> findByUserIdAndSessionDateBetweenOrderBySessionDateAscIdAsc(long userId, LocalDate from,
			LocalDate to);

	/** The latest date each method earned a credit. Methods with no credits are left out. */
	@Query("""
			select key(c) as methodId, max(s.sessionDate) as lastTrained
			from TrainingSessionEntity s join s.credits c
			where s.userId = :userId
			group by key(c)
			""")
	List<MethodHistory> methodHistory(long userId);

	/** Each practice's sessions. Recent ones are dated on or after a day. Practices never logged are left out. */
	@Query("""
			select s.practiceId as practiceId, min(s.sessionDate) as firstLogged, count(s) as total,
				sum(case when s.sessionDate >= :since then 1 else 0 end) as recent
			from TrainingSessionEntity s
			where s.userId = :userId
			group by s.practiceId
			""")
	List<PracticeHistory> practiceHistory(long userId, LocalDate since);

	interface MethodHistory {

		String getMethodId();

		LocalDate getLastTrained();

	}

	interface PracticeHistory {

		String getPracticeId();

		LocalDate getFirstLogged();

		long getTotal();

		long getRecent();

	}

}
