package com.trainingtracker.catalog;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;

interface MethodRepository extends Repository<MethodEntity, String> {

	@EntityGraph(attributePaths = "modality")
	List<MethodEntity> findAllByOrderByModalityDisplayOrderAscDisplayOrderAsc();

}
