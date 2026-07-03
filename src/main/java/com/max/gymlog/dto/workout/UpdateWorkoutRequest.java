package com.max.gymlog.dto.workout;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
@Getter
@Setter
public class UpdateWorkoutRequest {
    @NotBlank(message =  "Workout type cannot be blank")
    private String workoutType;

    private String workoutDescription;
    @NotNull(message = "Workout date can't be null")
    private LocalDate workoutDate;

    @Positive(message = "Workout duration must be greater than 0")
    private int durationMinutes;

    public UpdateWorkoutRequest() {}

    public UpdateWorkoutRequest(String workoutType, String workoutDescription, LocalDate workoutDate, int durationMinutes) {
        this.workoutType = workoutType;
        this.workoutDescription = workoutDescription;
        this.workoutDate = workoutDate;
        this.durationMinutes = durationMinutes;
    }
}
