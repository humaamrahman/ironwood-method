package com.trainingtracker.catalog;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;

interface PracticeRepository extends Repository<PracticeEntity, String> {

	// Loads everything in one query, instead of more queries for each practice.
	@EntityGraph(attributePaths = { "methods.modality", "extraMethod.modality" })
	List<PracticeEntity> findAllByOrderByDisplayOrder();

}
