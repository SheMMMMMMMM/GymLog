package com.max.gymlog.service;

import com.max.gymlog.dto.exercise.CreateExerciseRequest;
import com.max.gymlog.dto.exercise.UpdateExerciseRequest;
import com.max.gymlog.entity.Exercise;
import com.max.gymlog.entity.Workout;
import com.max.gymlog.exception.ExerciseNotFoundException;
import com.max.gymlog.exception.WorkoutNotFoundException;
import com.max.gymlog.repository.ExerciseRepository;
import com.max.gymlog.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExerciseService {
    private final ExerciseRepository exerciseRepository;
    private final WorkoutRepository workoutRepository;

    public Workout getWorkout(Long id) {
        return workoutRepository.findById(id)
                .orElseThrow(() -> new WorkoutNotFoundException("Workout not found"));
    }
    public Exercise getExercise(Long id) {
        return exerciseRepository.findById(id)
                .orElseThrow(() -> new ExerciseNotFoundException("Exercise not found"));
    }
//    create
    public Exercise create(CreateExerciseRequest request) {
        Workout workout = getWorkout(request.getWorkoutId());
        Exercise exercise = new Exercise(request.getName(), request.getDescription(), workout);
        return exerciseRepository.save(exercise);
    }

//    getById
    public Exercise getById(Long id) {
        return getExercise(id);
    }
//    getWorkoutExercises
    public List<Exercise> getWorkoutExercises(Long workoutId) {
        getWorkout(workoutId);
        return exerciseRepository.findAllByWorkoutId(workoutId);
    }
//    update
    public Exercise updateById(Long id,UpdateExerciseRequest request) {
        Exercise exercise = getExercise(id);
        exercise.setName(request.getName());
        exercise.setDescription(request.getDescription());
        return exerciseRepository.save(exercise);
    }
//    delete
    public void deleteById(Long id) {
        Exercise exercise = getExercise(id);
        exerciseRepository.delete(exercise);
    }
}
