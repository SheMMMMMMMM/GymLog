package com.max.gymlog.repository;

import com.max.gymlog.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    List<Exercise> findAllByWorkoutId(Long workoutId);
    long countAllByWorkoutId(Long workoutId);
}
