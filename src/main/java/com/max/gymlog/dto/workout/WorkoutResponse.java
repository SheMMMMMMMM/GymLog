package com.max.gymlog.dto.workout;

import lombok.Getter;

import java.time.LocalDate;

@Getter
public class WorkoutResponse {
    private Long id;
    private String workoutType;
    private String workoutDescription;
    private LocalDate workoutDate;
    private int durationMinutes;
    private Long userId;

    public WorkoutResponse(Long  id, String workoutType, String workoutDescription, LocalDate workoutDate, int durationMinutes, Long userId) {
        this.id = id;
        this.workoutType = workoutType;
        this.workoutDescription = workoutDescription;
        this.workoutDate = workoutDate;
        this.durationMinutes = durationMinutes;
        this.userId = userId;
    }

    public WorkoutResponse() {}
}
