package com.max.gymlog.controller;

import com.max.gymlog.dto.workout.CreateWorkoutRequest;
import com.max.gymlog.dto.workout.UpdateWorkoutRequest;
import com.max.gymlog.dto.workout.WorkoutResponse;
import com.max.gymlog.entity.Workout;
import com.max.gymlog.exception.AccessForbiddenException;
import com.max.gymlog.service.WorkoutService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class WorkoutController {
    private final WorkoutService workoutService;

    public WorkoutController(WorkoutService workoutService) { this.workoutService = workoutService; }

    private Long getCurrentUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("authenticatedUserId");
        if (userId instanceof Long longUserId) {
            return longUserId;
        }
        throw new AccessForbiddenException("Access denied");
    }

    private void ensureOwnWorkout(Long workoutUserId, HttpServletRequest request) {
        if (!getCurrentUserId(request).equals(workoutUserId)) {
            throw new AccessForbiddenException("You can access only your workouts");
        }
    }

    private void ensureOwnWorkout(Workout workout, HttpServletRequest request) {
        ensureOwnWorkout(workout.getUser().getId(), request);
    }

    private WorkoutResponse toResponse(Workout workout) {
        return new WorkoutResponse(
                workout.getId(),
                workout.getWorkoutType(),
                workout.getWorkoutDescription(),
                workout.getWorkoutDate(),
                workout.getDurationMinutes(),
                workout.getUser().getId()
        );
    }

    @PostMapping("/workouts")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutResponse createWorkout(@Valid @RequestBody CreateWorkoutRequest createWorkoutRequest, HttpServletRequest request) {
        createWorkoutRequest.setUserId(getCurrentUserId(request));
        Workout workout = workoutService.create(createWorkoutRequest);
        return toResponse(workout);
    }

    @PostMapping("/users/me/workouts")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutResponse createMyWorkout(@Valid @RequestBody CreateWorkoutRequest createWorkoutRequest, HttpServletRequest request) {
        return createWorkout(createWorkoutRequest, request);
    }

    @GetMapping("/workouts/{id}") //@PathVariable - достає з {id} переміну id
    public WorkoutResponse getWorkoutById(@PathVariable Long id, HttpServletRequest request) {
        Workout workout = workoutService.getById(id, getCurrentUserId(request));
        ensureOwnWorkout(workout, request);
        return toResponse(workout);
    }

    @GetMapping("/users/{userId}/workouts")
    public List<WorkoutResponse> getAllUserWorkouts(@PathVariable Long userId, HttpServletRequest request) {
        ensureOwnWorkout(userId, request);
        List<Workout> workouts = workoutService.getUserWorkouts(userId, getCurrentUserId(request));
        List<WorkoutResponse> list = new ArrayList<>();
        for(Workout workout : workouts) {
            list.add(toResponse(workout));
        }
        return list;
    }

    @GetMapping("/users/me/workouts")
    public List<WorkoutResponse> getMyWorkouts(HttpServletRequest request) {
        return getAllUserWorkouts(getCurrentUserId(request), request);
    }

    //    getUserWorkoutsByDay
    @GetMapping("/users/{userId}/workouts/day")
    public List<WorkoutResponse> getUserWorkoutsByDay(@PathVariable Long userId, @RequestParam LocalDate workoutDate, HttpServletRequest request) {
        ensureOwnWorkout(userId, request);
        List<Workout> workouts = workoutService.getUserWorkoutsByDay(userId, workoutDate, getCurrentUserId(request));
        List<WorkoutResponse> list = new ArrayList<>();
        for(Workout workout : workouts) {
            list.add(toResponse(workout));
        }
        return list;
    }

    @GetMapping("/users/me/workouts/day")
    public List<WorkoutResponse> getMyWorkoutsByDay(@RequestParam LocalDate workoutDate, HttpServletRequest request) {
        return getUserWorkoutsByDay(getCurrentUserId(request), workoutDate, request);
    }
    //    updateWorkoutById
    @PutMapping("/workouts/{id}")
    @ResponseStatus(HttpStatus.OK)
    public WorkoutResponse updateWorkout(@PathVariable Long id, @Valid @RequestBody UpdateWorkoutRequest updateWorkoutRequest, HttpServletRequest request) {
        Workout existingWorkout = workoutService.getById(id, getCurrentUserId(request));
        ensureOwnWorkout(existingWorkout, request);
        Workout updatedWorkout = workoutService.updateById(id, updateWorkoutRequest, getCurrentUserId(request));
        return toResponse(updatedWorkout);
    }
    //    deleteWorkout
    @DeleteMapping("/workouts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id, HttpServletRequest request) {
        Workout workout = workoutService.getById(id, getCurrentUserId(request));
        ensureOwnWorkout(workout, request);
        workoutService.deleteById(id, getCurrentUserId(request));
    }
}
