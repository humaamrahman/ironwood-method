package com.trainingtracker.training;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.repository.Repository;

interface WeeklyBlockRepository extends Repository<WeeklyBlockEntity, Long> {

	WeeklyBlockEntity save(WeeklyBlockEntity block);

	Optional<WeeklyBlockEntity> findByUserIdAndStartDate(long userId, LocalDate startDate);

	Optional<WeeklyBlockEntity> findFirstByUserIdAndStartDateBeforeOrderByStartDateDesc(long userId,
			LocalDate startDate);

}
