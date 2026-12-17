package com.max.gymlog.service;

import com.max.gymlog.dto.exerciseSet.CreateExerciseSetRequest;
import com.max.gymlog.dto.exerciseSet.UpdateExerciseSetRequest;
import com.max.gymlog.entity.Exercise;
import com.max.gymlog.entity.ExerciseSet;
import com.max.gymlog.exception.AccessForbiddenException;
import com.max.gymlog.exception.ExerciseNotFoundException;
import com.max.gymlog.exception.ExerciseSetNotFoundException;
import com.max.gymlog.repository.ExerciseRepository;
import com.max.gymlog.repository.ExerciseSetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExerciseSetService {
    private final ExerciseSetRepository exerciseSetRepository;
    private final ExerciseRepository exerciseRepository;

    private Exercise getOwnedExercise(Long id, Long currentUserId) {
        Exercise exercise = exerciseRepository.findById(id)
                .orElseThrow(() -> new ExerciseNotFoundException("Exercise not found"));
        ensureOwner(exercise, currentUserId);
        return exercise;
    }

    private ExerciseSet getOwnedSet(Long id, Long currentUserId) {
        ExerciseSet set = exerciseSetRepository.findById(id)
                .orElseThrow(() -> new ExerciseSetNotFoundException("Exercise set not found"));
        ensureOwner(set.getExercise(), currentUserId);
        return set;
    }

    private void ensureOwner(Exercise exercise, Long currentUserId) {
        if (!exercise.getWorkout().getUser().getId().equals(currentUserId)) {
            throw new AccessForbiddenException("You do not have permission to access this resource");
        }
    }

    public ExerciseSet getById(Long id, Long currentUserId) {
        return getOwnedSet(id, currentUserId);
    }

    @Transactional
    public ExerciseSet create(CreateExerciseSetRequest request, Long currentUserId) {
        Exercise exercise = getOwnedExercise(request.getExerciseId(), currentUserId);
        return exerciseSetRepository.save(new ExerciseSet(request.getWeight(), request.getRepetitions(), request.getDescription(), exercise));
    }

    public List<ExerciseSet> getAllExerciseSetsByExercise(Long exerciseId, Long currentUserId) {
        getOwnedExercise(exerciseId, currentUserId);
        return exerciseSetRepository.findAllByExerciseId(exerciseId);
    }

    @Transactional
    public ExerciseSet updateExerciseSet(Long id, UpdateExerciseSetRequest request, Long currentUserId) {
        ExerciseSet set = getOwnedSet(id, currentUserId);
        set.setWeight(request.getWeight());
        set.setRepetitions(request.getRepetitions());
        set.setDescription(request.getDescription());
        return exerciseSetRepository.save(set);
    }

    @Transactional
    public void deleteExerciseSet(Long id, Long currentUserId) {
        exerciseSetRepository.delete(getOwnedSet(id, currentUserId));
    }
}
