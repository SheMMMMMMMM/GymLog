package com.max.gymlog.dto.exerciseSet;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ExerciseSetResponse {
    private final Long id;
    private final Double weight;
    private final Integer repetitions;
    private final String description;
    private final Long exerciseId;
}
