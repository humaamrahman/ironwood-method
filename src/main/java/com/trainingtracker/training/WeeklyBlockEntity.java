package com.trainingtracker.training;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.trainingtracker.domain.Modality;
import com.trainingtracker.domain.Targets;
import com.trainingtracker.domain.Week;
import com.trainingtracker.domain.WeeklyBlock;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "weekly_block")
class WeeklyBlockEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private long userId;

	private LocalDate startDate;

	private String profileId;

	@ElementCollection
	@CollectionTable(name = "weekly_block_target", joinColumns = @JoinColumn(name = "block_id"))
	@MapKeyColumn(name = "modality_id")
	@Column(name = "target")
	private Map<String, BigDecimal> targets = new HashMap<>();

	protected WeeklyBlockEntity() {
	}

	WeeklyBlockEntity(long userId, WeeklyBlock block) {
		this.userId = userId;
		this.startDate = block.week().start();
		update(block);
	}

	void update(WeeklyBlock block) {
		this.profileId = block.profileId();
		this.targets.clear();
		block.targets().byModality().forEach((modality, target) -> this.targets.put(modality.id(), target));
	}

	WeeklyBlock toDomain(List<Modality> modalities) {
		return new WeeklyBlock(new Week(startDate), profileId,
				new Targets(modalities.stream()
					.filter(modality -> targets.containsKey(modality.id()))
					.collect(Collectors.toMap(modality -> modality, modality -> targets.get(modality.id())))));
	}

}
