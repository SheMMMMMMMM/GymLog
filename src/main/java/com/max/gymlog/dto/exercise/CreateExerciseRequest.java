package com.max.gymlog.dto.exercise;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateExerciseRequest {
    @NotBlank(message = "Exercise name can't be blank")
    private String name;

    private String description;

    @NotNull(message = "workout id can't be null")
    private Long workoutId;
}
