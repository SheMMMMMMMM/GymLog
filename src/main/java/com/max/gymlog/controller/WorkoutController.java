package com.max.gymlog.controller;

import com.max.gymlog.dto.workout.CreateWorkoutRequest;
import com.max.gymlog.dto.workout.UpdateWorkoutRequest;
import com.max.gymlog.dto.workout.WorkoutResponse;
import com.max.gymlog.entity.Workout;
import com.max.gymlog.service.WorkoutService;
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
    public WorkoutResponse createWorkout(@Valid @RequestBody CreateWorkoutRequest createWorkoutRequest) {
        Workout workout = workoutService.create(createWorkoutRequest);
        return toResponse(workout);
    }

    @GetMapping("/workouts/{id}") //@PathVariable - достає з {id} переміну id
    public WorkoutResponse getWorkoutById(@PathVariable Long id) {
        Workout workout = workoutService.getById(id);
        return toResponse(workout);
    }

    @GetMapping("/users/{userId}/workouts")
    public List<WorkoutResponse> getAllUserWorkouts(@PathVariable Long userId) {
        List<Workout> workouts = workoutService.getUserWorkouts(userId);
        List<WorkoutResponse> list = new ArrayList<>();
        for(Workout workout : workouts) {
            list.add(toResponse(workout));
        }
        return list;
    }

    //    getUserWorkoutsByDay
    @GetMapping("/users/{userId}/workouts/day")
    public List<WorkoutResponse> getUserWorkoutsByDay(@PathVariable Long userId, @RequestParam LocalDate workoutDate) {
        List<Workout> workouts = workoutService.getUserWorkoutsByDay(userId, workoutDate);
        List<WorkoutResponse> list = new ArrayList<>();
        for(Workout workout : workouts) {
            list.add(toResponse(workout));
        }
        return list;
    }
    //    updateWorkoutById
    @PutMapping("/workouts/{id}")
    @ResponseStatus(HttpStatus.OK)
    public WorkoutResponse updateWorkout(@PathVariable Long id, @Valid @RequestBody UpdateWorkoutRequest updateWorkoutRequest) {
        Workout workout = workoutService.updateById(id, updateWorkoutRequest);
        return toResponse(workout);
    }
    //    deleteWorkout
    @DeleteMapping("/workouts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        workoutService.deleteById(id);
    }
}
