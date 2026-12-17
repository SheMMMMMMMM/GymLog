package com.max.gymlog.service;

import com.max.gymlog.dto.exercise.CreateExerciseRequest;
import com.max.gymlog.dto.exercise.UpdateExerciseRequest;
import com.max.gymlog.entity.Exercise;
import com.max.gymlog.entity.Workout;
import com.max.gymlog.exception.AccessForbiddenException;
import com.max.gymlog.exception.ExerciseNotFoundException;
import com.max.gymlog.exception.WorkoutNotFoundException;
import com.max.gymlog.repository.ExerciseRepository;
import com.max.gymlog.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExerciseService {
    private final ExerciseRepository exerciseRepository;
    private final WorkoutRepository workoutRepository;

    private Workout getOwnedWorkout(Long id, Long currentUserId) {
        Workout workout = workoutRepository.findById(id)
                .orElseThrow(() -> new WorkoutNotFoundException("Workout not found"));
        ensureOwner(workout, currentUserId);
        return workout;
    }

    private Exercise getOwnedExercise(Long id, Long currentUserId) {
        Exercise exercise = exerciseRepository.findById(id)
                .orElseThrow(() -> new ExerciseNotFoundException("Exercise not found"));
        ensureOwner(exercise.getWorkout(), currentUserId);
        return exercise;
    }

    private void ensureOwner(Workout workout, Long currentUserId) {
        if (!workout.getUser().getId().equals(currentUserId)) {
            throw new AccessForbiddenException("You do not have permission to access this resource");
        }
    }

    @Transactional
    public Exercise create(CreateExerciseRequest request, Long currentUserId) {
        Workout workout = getOwnedWorkout(request.getWorkoutId(), currentUserId);
        return exerciseRepository.save(new Exercise(request.getName(), request.getDescription(), workout));
    }

    public Exercise getById(Long id, Long currentUserId) {
        return getOwnedExercise(id, currentUserId);
    }

    public List<Exercise> getWorkoutExercises(Long workoutId, Long currentUserId) {
        getOwnedWorkout(workoutId, currentUserId);
        return exerciseRepository.findAllByWorkoutId(workoutId);
    }

    @Transactional
    public Exercise updateById(Long id, UpdateExerciseRequest request, Long currentUserId) {
        Exercise exercise = getOwnedExercise(id, currentUserId);
        exercise.setName(request.getName());
        exercise.setDescription(request.getDescription());
        return exerciseRepository.save(exercise);
    }

    @Transactional
    public void deleteById(Long id, Long currentUserId) {
        exerciseRepository.delete(getOwnedExercise(id, currentUserId));
    }
}
