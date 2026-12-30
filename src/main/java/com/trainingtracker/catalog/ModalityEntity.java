package com.trainingtracker.catalog;

import com.trainingtracker.domain.Modality;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "modality")
class ModalityEntity {

	@Id
	private String id;

	private String name;

	private int displayOrder;

	Modality toDomain() {
		return new Modality(id, name, displayOrder);
	}

}
