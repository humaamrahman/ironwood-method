package com.trainingtracker.catalog;

import com.trainingtracker.domain.Method;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "method")
class MethodEntity {

	@Id
	private String id;

	private String name;

	private String description;

	private int displayOrder;

	@ManyToOne(fetch = FetchType.LAZY)
	private ModalityEntity modality;

	Method toDomain() {
		return new Method(id, name, description, modality.toDomain());
	}

}
