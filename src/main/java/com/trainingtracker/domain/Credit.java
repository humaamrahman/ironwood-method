package com.trainingtracker.domain;

import java.math.BigDecimal;

/** What a session earned for one method. The value is the user's judgment and is never questioned here. */
public record Credit(Method method, BigDecimal value) {
}
