package com.trainingtracker.catalog;

import java.util.List;

import org.springframework.data.repository.Repository;

interface ModalityRepository extends Repository<ModalityEntity, String> {

	List<ModalityEntity> findAllByOrderByDisplayOrder();

}
