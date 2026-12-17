package com.max.gymlog.repository;

import com.max.gymlog.entity.ExerciseSet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExerciseSetRepository extends JpaRepository<ExerciseSet, Long> {
    List<ExerciseSet> findAllByExerciseId(Long id);
    long countByExercise_WorkoutId(Long workoutId);
}
