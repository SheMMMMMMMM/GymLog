package com.max.gymlog.dto.statistic;

public record StatisticsResponse(
        long totalWorkout,
        long totalWorkoutExercises,
        long totalWorkoutSets) { }
