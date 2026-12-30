package com.trainingtracker.catalog;

import java.util.List;
import java.util.Optional;

import com.trainingtracker.domain.Practice;

import org.hibernate.annotations.ListIndexBase;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "practice")
class PracticeEntity {

	@Id
	private String id;

	private String name;

	private boolean skill;

	private int displayOrder;

	// Positions start at 1 in the table.
	@ManyToMany
	@JoinTable(name = "practice_method", joinColumns = @JoinColumn(name = "practice_id"),
			inverseJoinColumns = @JoinColumn(name = "method_id"))
	@OrderColumn(name = "position")
	@ListIndexBase(1)
	private List<MethodEntity> methods;

	private String extraQuestion;

	@ManyToOne(fetch = FetchType.LAZY)
	private MethodEntity extraMethod;

	Practice toDomain() {
		return new Practice(id, name, skill, methods.stream().map(MethodEntity::toDomain).toList(),
				Optional.ofNullable(extraQuestion)
					.map(text -> new Practice.ExtraQuestion(text, extraMethod.toDomain())));
	}

}
