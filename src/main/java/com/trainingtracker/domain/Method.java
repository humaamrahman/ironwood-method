package com.trainingtracker.domain;

/** A way of training within a modality, such as hinge within strength. The description says what belongs there. */
public record Method(String id, String name, String description, Modality modality) {
}
