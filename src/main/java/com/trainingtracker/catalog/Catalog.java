package com.trainingtracker.catalog;

import java.util.List;

import com.trainingtracker.domain.Method;
import com.trainingtracker.domain.Modality;
import com.trainingtracker.domain.Practice;
import com.trainingtracker.domain.TargetProfile;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The starting data that every user shares, in display order. */
@Service
@Transactional(readOnly = true)
public class Catalog {

	private static final String DEFAULT_PROFILE = "balanced";

	private final ModalityRepository modalities;

	private final MethodRepository methods;

	private final PracticeRepository practices;

	private final TargetProfileRepository targetProfiles;

	Catalog(ModalityRepository modalities, MethodRepository methods, PracticeRepository practices,
			TargetProfileRepository targetProfiles) {
		this.modalities = modalities;
		this.methods = methods;
		this.practices = practices;
		this.targetProfiles = targetProfiles;
	}

	public List<Modality> modalities() {
		return modalities.findAllByOrderByDisplayOrder().stream().map(ModalityEntity::toDomain).toList();
	}

	public List<Method> methods() {
		return methods.findAllByOrderByModalityDisplayOrderAscDisplayOrderAsc()
			.stream()
			.map(MethodEntity::toDomain)
			.toList();
	}

	public List<Practice> practices() {
		return practices.findAllByOrderByDisplayOrder().stream().map(PracticeEntity::toDomain).toList();
	}

	public List<TargetProfile> targetProfiles() {
		return targetProfiles.findAllByOrderByDisplayOrder().stream().map(TargetProfileEntity::toDomain).toList();
	}

	/** The profile a user starts with. */
	public TargetProfile defaultProfile() {
		return targetProfiles().stream()
			.filter(profile -> profile.id().equals(DEFAULT_PROFILE))
			.findFirst()
			.orElseThrow();
	}

}
