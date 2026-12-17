package com.max.gymlog.dto.exercise;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ExerciseResponse {
    private final Long id;
    private final String name;
    private final String description;
    private final Long workoutId;
}
