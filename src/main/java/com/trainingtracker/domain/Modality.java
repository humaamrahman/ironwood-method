package com.trainingtracker.domain;

/** A broad kind of training, such as strength. The modalities themselves are data, not code. */
public record Modality(String id, String name, int displayOrder) {
}
