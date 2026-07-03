package com.max.gymlog.dto.exerciseSet;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateExerciseSetRequest {
    @NotNull
    @Positive
    private Double weight;

    @NotNull
    @Positive
    private Integer repetitions;

    private String description;

    @NotNull(message = "exercise can't be null")
    private Long exerciseId;

}
