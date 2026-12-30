package com.trainingtracker.domain;

/** A named set of targets, such as Balanced or Rehab. The profiles themselves are data, not code. */
public record TargetProfile(String id, String name, Targets targets) {
}
