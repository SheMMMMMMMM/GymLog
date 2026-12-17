package com.max.gymlog.service;

import com.max.gymlog.dto.workout.CreateWorkoutRequest;
import com.max.gymlog.dto.workout.UpdateWorkoutRequest;
import com.max.gymlog.entity.User;
import com.max.gymlog.entity.Workout;
import com.max.gymlog.exception.AccessForbiddenException;
import com.max.gymlog.exception.UserNotFoundException;
import com.max.gymlog.exception.WorkoutNotFoundException;
import com.max.gymlog.repository.UserRepository;
import com.max.gymlog.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WorkoutService {
    private final WorkoutRepository workoutRepository;
    private final UserRepository userRepository;

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private Workout getOwnedWorkout(Long workoutId, Long currentUserId) {
        Workout workout = workoutRepository.findById(workoutId)
                .orElseThrow(() -> new WorkoutNotFoundException("Workout not found"));
        if (!workout.getUser().getId().equals(currentUserId)) {
            throw new AccessForbiddenException("You can access only your workouts");
        }
        return workout;
    }

    @Transactional
    public Workout create(CreateWorkoutRequest request) {
        User user = getUser(request.getUserId());
        Workout workout = new Workout(request.getWorkoutType(), request.getDurationMinutes(),
                request.getWorkoutDate(), request.getWorkoutDescription(), user);
        return workoutRepository.save(workout);
    }

    public Workout getById(Long workoutId, Long currentUserId) {
        return getOwnedWorkout(workoutId, currentUserId);
    }

    public List<Workout> getUserWorkouts(Long userId, Long currentUserId) {
        ensureSameUser(userId, currentUserId);
        return workoutRepository.findAllByUserId(userId);
    }

    public List<Workout> getUserWorkoutsByDay(Long userId, LocalDate workoutDate, Long currentUserId) {
        ensureSameUser(userId, currentUserId);
        User user = getUser(userId);
        return workoutRepository.findByUserAndWorkoutDate(user, workoutDate);
    }

    private void ensureSameUser(Long requestedUserId, Long currentUserId) {
        if (!requestedUserId.equals(currentUserId)) {
            throw new AccessForbiddenException("You can access only your workouts");
        }
    }

    @Transactional
    public Workout updateById(Long workoutId, UpdateWorkoutRequest request, Long currentUserId) {
        Workout workout = getOwnedWorkout(workoutId, currentUserId);
        workout.setWorkoutType(request.getWorkoutType());
        workout.setDurationMinutes(request.getDurationMinutes());
        workout.setWorkoutDate(request.getWorkoutDate());
        workout.setWorkoutDescription(request.getWorkoutDescription());
        return workoutRepository.save(workout);
    }

    @Transactional
    public void deleteById(Long workoutId, Long currentUserId) {
        workoutRepository.delete(getOwnedWorkout(workoutId, currentUserId));
    }
}
