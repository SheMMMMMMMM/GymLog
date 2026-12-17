package com.max.gymlog.service;

import com.max.gymlog.dto.statistic.StatisticsResponse;
import com.max.gymlog.entity.Workout;
import com.max.gymlog.exception.AccessForbiddenException;
import com.max.gymlog.exception.WorkoutNotFoundException;
import com.max.gymlog.repository.ExerciseRepository;
import com.max.gymlog.repository.ExerciseSetRepository;
import com.max.gymlog.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;
    private final ExerciseSetRepository exerciseSetRepository;

    public StatisticsResponse getStatistics(Long userId, Long workoutId) {
        Workout workout = workoutRepository.findById(workoutId)
                .orElseThrow(() -> new WorkoutNotFoundException("Workout not found"));
        if (!workout.getUser().getId().equals(userId)) {
            throw new AccessForbiddenException("You can access only your workout statistics");
        }
        return new StatisticsResponse(workoutRepository.countByUserId(userId),
                exerciseRepository.countAllByWorkoutId(workoutId),
                exerciseSetRepository.countByExercise_WorkoutId(workoutId));
    }
}
