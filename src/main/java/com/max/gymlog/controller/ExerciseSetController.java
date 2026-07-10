package com.max.gymlog.controller;

import com.max.gymlog.dto.exerciseSet.CreateExerciseSetRequest;
import com.max.gymlog.dto.exerciseSet.ExerciseSetResponse;
import com.max.gymlog.dto.exerciseSet.UpdateExerciseSetRequest;
import com.max.gymlog.entity.ExerciseSet;
import com.max.gymlog.service.ExerciseSetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/exercise-sets")
@RequiredArgsConstructor
public class ExerciseSetController {
    private final ExerciseSetService exerciseSetService;

    private ExerciseSetResponse toResponse(ExerciseSet exerciseSet) {
        return new ExerciseSetResponse(
                exerciseSet.getId(),
                exerciseSet.getWeight(),
                exerciseSet.getRepetitions(),
                exerciseSet.getDescription(),
                exerciseSet.getExercise().getId());
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExerciseSetResponse create(@Valid @RequestBody CreateExerciseSetRequest request) {
        ExerciseSet exerciseSet = exerciseSetService.create(request);
        return toResponse(exerciseSet);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ExerciseSetResponse update(@PathVariable Long id,
                                      @Valid @RequestBody UpdateExerciseSetRequest request) {
        ExerciseSet exerciseSet = exerciseSetService.updateExerciseSet(id, request);
        return toResponse(exerciseSet);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        exerciseSetService.deleteExerciseSet(id);
    }
}
