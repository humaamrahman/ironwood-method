package com.trainingtracker.domain;

import java.math.BigDecimal;
import java.util.Map;

/** Suggested weekly credits for each modality. A target is a floor to aim for, never a limit. */
public record Targets(Map<Modality, BigDecimal> byModality) {

	public Targets {
		byModality = Map.copyOf(byModality);
	}

	/** The target for a modality, or zero if none is suggested. */
	public BigDecimal target(Modality modality) {
		return byModality.getOrDefault(modality, BigDecimal.ZERO);
	}

}
