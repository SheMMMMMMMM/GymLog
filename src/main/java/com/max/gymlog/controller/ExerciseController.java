package com.max.gymlog.controller;

import com.max.gymlog.dto.exercise.CreateExerciseRequest;
import com.max.gymlog.dto.exercise.ExerciseResponse;
import com.max.gymlog.dto.exercise.UpdateExerciseRequest;
import com.max.gymlog.dto.exerciseSet.ExerciseSetResponse;
import com.max.gymlog.entity.Exercise;
import com.max.gymlog.entity.ExerciseSet;
import com.max.gymlog.repository.ExerciseRepository;
import com.max.gymlog.service.ExerciseService;
import com.max.gymlog.service.ExerciseSetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExerciseController {
    private final ExerciseService exerciseService;
    private final ExerciseSetService exerciseSetService;

    private ExerciseResponse toResponse(Exercise exercise) {
        return new ExerciseResponse(
                exercise.getId(),
                exercise.getName(),
                exercise.getDescription(),
                exercise.getWorkout().getId()
        );
    }

    private ExerciseSetResponse toExerciseSetResponse(ExerciseSet exerciseSet) {
        return new ExerciseSetResponse(
                exerciseSet.getId(),
                exerciseSet.getWeight(),
                exerciseSet.getRepetitions(),
                exerciseSet.getDescription(),
                exerciseSet.getExercise().getId()
        );
    }

//    POST
    @PostMapping("/exercises")
    @ResponseStatus(HttpStatus.CREATED)
    public ExerciseResponse create(@Valid @RequestBody CreateExerciseRequest request) {
        Exercise exercise = exerciseService.create(request);
        return toResponse(exercise);
    }

//    GET    /exercises/{id}
    @GetMapping("/exercises/{id}")
    public ExerciseResponse getExerciseById(@PathVariable Long id) {
        Exercise exercise = exerciseService.getById(id);
        return toResponse(exercise);
    }
    @GetMapping("/exercises/{exerciseId}/sets")
    public List<ExerciseSetResponse> getAllSetsByExercise(@PathVariable Long exerciseId) {
        List<ExerciseSet> exerciseSet = exerciseSetService.getAllExerciseSetsByExercise(exerciseId);
        List<ExerciseSetResponse> exerciseSetResponses = new ArrayList<>();
        for(ExerciseSet e : exerciseSet){
            exerciseSetResponses.add(toExerciseSetResponse(e));
        }
        return exerciseSetResponses;
    }

//    GET    /workouts/{workoutId}/exercises
    @GetMapping("/workouts/{workoutId}/exercises")
    public List<ExerciseResponse> getAllExercises(@PathVariable Long workoutId) {
        List<Exercise> exercise = exerciseService.getWorkoutExercises(workoutId);
        List<ExerciseResponse> exerciseResponses = new ArrayList<>();
        for(Exercise e : exercise) {
            exerciseResponses.add(toResponse(e));
        }
        return exerciseResponses;
    }
//    PUT    /exercises/{id}
    @PutMapping("/exercises/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ExerciseResponse updateExercise(@PathVariable Long id, @Valid @RequestBody UpdateExerciseRequest request) {
        Exercise exercise = exerciseService.updateById(id, request);
        return toResponse(exercise);
    }
//    DELETE /exercises/{id}
    @DeleteMapping("/exercises/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExercise(@PathVariable Long id) {
        exerciseService.deleteById(id);
    }
}
