package com.max.gymlog.dto.exerciseSet;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ExerciseSetResponse {
    private final Long id;
    private final Double weight;
    private final Integer repetitions;
    private final String description;
    private final Long exerciseId;
}
