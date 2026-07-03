package com.max.gymlog.service;

import com.max.gymlog.dto.workout.CreateWorkoutRequest;
import com.max.gymlog.dto.workout.UpdateWorkoutRequest;
import com.max.gymlog.entity.User;
import com.max.gymlog.entity.Workout;
import com.max.gymlog.exception.UserNotFoundException;
import com.max.gymlog.exception.WorkoutNotFoundException;
import com.max.gymlog.repository.UserRepository;
import com.max.gymlog.repository.WorkoutRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class WorkoutService {
    private WorkoutRepository workoutRepository;
    private UserRepository userRepository;

    @Autowired
    public WorkoutService(WorkoutRepository workoutRepository, UserRepository userRepository) {
        this.workoutRepository = workoutRepository;
        this.userRepository = userRepository;
    }
    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));
    }
    private Workout getWorkout(Long workoutId) {
        return workoutRepository.findById(workoutId)
                .orElseThrow(() -> new WorkoutNotFoundException("Workout not found"));
    }
//    create
    public Workout create(CreateWorkoutRequest request) {
        User user = getUser(request.getUserId());
        Workout workout = new Workout(request.getWorkoutType(),
                                      request.getDurationMinutes(),
                                      request.getWorkoutDate(),
                                      request.getWorkoutDescription(),
                                      user);
        return workoutRepository.save(workout);
    }

//    getById
    public Workout getById(Long workoutId) {
        return getWorkout(workoutId);
    }
//    getAllById
    public List<Workout> getUserWorkouts(Long userId) {
        User user = getUser(userId);
        return workoutRepository.findAllByUser(user);
    }
//    getUserWorkoutsByDay
    public List<Workout> getUserWorkoutsByDay(Long userId, LocalDate workoutDate) {
        User user = getUser(userId);
        return workoutRepository.findByUserAndWorkoutDate(user, workoutDate);
    }
//    updateWorkoutById
    public Workout updateById(Long workoutId, UpdateWorkoutRequest request) {
        Workout workout = getWorkout(workoutId);
        workout.setWorkoutType(request.getWorkoutType());
        workout.setDurationMinutes(request.getDurationMinutes());
        workout.setWorkoutDate(request.getWorkoutDate());
        workout.setWorkoutDescription(request.getWorkoutDescription());
        return workoutRepository.save(workout);
    }
//    deleteWorkout
    public void deleteById(Long workoutId){
        Workout workout = getWorkout(workoutId);
        workoutRepository.delete(workout);
    }
}
