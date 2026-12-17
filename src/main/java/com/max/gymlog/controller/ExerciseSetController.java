package com.max.gymlog.controller;

import com.max.gymlog.dto.exerciseSet.CreateExerciseSetRequest;
import com.max.gymlog.dto.exerciseSet.ExerciseSetResponse;
import com.max.gymlog.dto.exerciseSet.UpdateExerciseSetRequest;
import com.max.gymlog.entity.ExerciseSet;
import com.max.gymlog.exception.AccessForbiddenException;
import com.max.gymlog.service.ExerciseSetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exercise-sets")
@RequiredArgsConstructor
public class ExerciseSetController {
    private final ExerciseSetService exerciseSetService;

    private Long currentUserId(HttpServletRequest request) {
        Object id = request.getAttribute("authenticatedUserId");
        if (id instanceof Long userId) return userId;
        throw new AccessForbiddenException("Access denied");
    }

    private ExerciseSetResponse toResponse(ExerciseSet set) {
        return new ExerciseSetResponse(set.getId(), set.getWeight(), set.getRepetitions(), set.getDescription(), set.getExercise().getId());
    }

    @GetMapping("/{id}")
    public ExerciseSetResponse getById(@PathVariable Long id, HttpServletRequest request) {
        return toResponse(exerciseSetService.getById(id, currentUserId(request)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExerciseSetResponse create(@Valid @RequestBody CreateExerciseSetRequest request, HttpServletRequest httpRequest) {
        return toResponse(exerciseSetService.create(request, currentUserId(httpRequest)));
    }

    @PutMapping("/{id}")
    public ExerciseSetResponse update(@PathVariable Long id, @Valid @RequestBody UpdateExerciseSetRequest request, HttpServletRequest httpRequest) {
        return toResponse(exerciseSetService.updateExerciseSet(id, request, currentUserId(httpRequest)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, HttpServletRequest request) {
        exerciseSetService.deleteExerciseSet(id, currentUserId(request));
    }
}
