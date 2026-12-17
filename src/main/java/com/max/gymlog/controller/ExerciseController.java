package com.max.gymlog.controller;

import com.max.gymlog.dto.exercise.CreateExerciseRequest;
import com.max.gymlog.dto.exercise.ExerciseResponse;
import com.max.gymlog.dto.exercise.UpdateExerciseRequest;
import com.max.gymlog.dto.exerciseSet.ExerciseSetResponse;
import com.max.gymlog.entity.Exercise;
import com.max.gymlog.entity.ExerciseSet;
import com.max.gymlog.exception.AccessForbiddenException;
import com.max.gymlog.service.ExerciseService;
import com.max.gymlog.service.ExerciseSetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExerciseController {
    private final ExerciseService exerciseService;
    private final ExerciseSetService exerciseSetService;

    private Long currentUserId(HttpServletRequest request) {
        Object id = request.getAttribute("authenticatedUserId");
        if (id instanceof Long userId) return userId;
        throw new AccessForbiddenException("Access denied");
    }

    private ExerciseResponse toResponse(Exercise exercise) {
        return new ExerciseResponse(exercise.getId(), exercise.getName(), exercise.getDescription(), exercise.getWorkout().getId());
    }

    private ExerciseSetResponse toSetResponse(ExerciseSet set) {
        return new ExerciseSetResponse(set.getId(), set.getWeight(), set.getRepetitions(), set.getDescription(), set.getExercise().getId());
    }

    @PostMapping("/exercises")
    @ResponseStatus(HttpStatus.CREATED)
    public ExerciseResponse create(@Valid @RequestBody CreateExerciseRequest request, HttpServletRequest httpRequest) {
        return toResponse(exerciseService.create(request, currentUserId(httpRequest)));
    }

    @GetMapping("/exercises/{id}")
    public ExerciseResponse getById(@PathVariable Long id, HttpServletRequest request) {
        return toResponse(exerciseService.getById(id, currentUserId(request)));
    }

    @GetMapping("/exercises/{exerciseId}/sets")
    public List<ExerciseSetResponse> getSets(@PathVariable Long exerciseId, HttpServletRequest request) {
        return exerciseSetService.getAllExerciseSetsByExercise(exerciseId, currentUserId(request))
                .stream().map(this::toSetResponse).toList();
    }

    @GetMapping("/workouts/{workoutId}/exercises")
    public List<ExerciseResponse> getAll(@PathVariable Long workoutId, HttpServletRequest request) {
        return exerciseService.getWorkoutExercises(workoutId, currentUserId(request))
                .stream().map(this::toResponse).toList();
    }

    @PutMapping("/exercises/{id}")
    public ExerciseResponse update(@PathVariable Long id, @Valid @RequestBody UpdateExerciseRequest request, HttpServletRequest httpRequest) {
        return toResponse(exerciseService.updateById(id, request, currentUserId(httpRequest)));
    }

    @DeleteMapping("/exercises/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, HttpServletRequest request) {
        exerciseService.deleteById(id, currentUserId(request));
    }
}
