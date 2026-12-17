package com.max.gymlog.dto.exercise;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpdateExerciseRequest {
    @NotBlank(message = "Exercise name can't be blank")
    private final String name;
    private final String description;
}
