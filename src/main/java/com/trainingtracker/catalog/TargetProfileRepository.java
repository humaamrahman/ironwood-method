package com.trainingtracker.catalog;

import java.util.List;

import org.springframework.data.repository.Repository;

interface TargetProfileRepository extends Repository<TargetProfileEntity, String> {

	List<TargetProfileEntity> findAllByOrderByDisplayOrder();

}
