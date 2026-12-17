package com.max.gymlog.dto.exerciseSet;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpdateExerciseSetRequest {
    @NotNull
    @Positive
    private Double weight;

    @NotNull
    @Positive
    private Integer repetitions;

    private String description;
}
