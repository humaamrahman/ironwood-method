package com.trainingtracker.catalog;

import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;

import com.trainingtracker.domain.TargetProfile;
import com.trainingtracker.domain.Targets;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "target_profile")
class TargetProfileEntity {

	@Id
	private String id;

	private String name;

	private int displayOrder;

	@ElementCollection
	@CollectionTable(name = "profile_target", joinColumns = @JoinColumn(name = "profile_id"))
	@MapKeyJoinColumn(name = "modality_id")
	@Column(name = "target")
	private Map<ModalityEntity, BigDecimal> targets;

	TargetProfile toDomain() {
		return new TargetProfile(id, name, new Targets(targets.entrySet()
			.stream()
			.collect(Collectors.toMap(entry -> entry.getKey().toDomain(), Map.Entry::getValue))));
	}

}
