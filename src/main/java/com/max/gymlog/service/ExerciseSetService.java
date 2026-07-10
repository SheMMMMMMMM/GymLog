package com.max.gymlog.service;

import com.max.gymlog.dto.exerciseSet.CreateExerciseSetRequest;
import com.max.gymlog.dto.exerciseSet.UpdateExerciseSetRequest;
import com.max.gymlog.entity.Exercise;
import com.max.gymlog.entity.ExerciseSet;
import com.max.gymlog.exception.ExerciseNotFoundException;
import com.max.gymlog.exception.ExerciseSetNotFoundException;
import com.max.gymlog.repository.ExerciseRepository;
import com.max.gymlog.repository.ExerciseSetRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ExerciseSetService {
    private final ExerciseSetRepository exerciseSetRepository;
    private final ExerciseRepository exerciseRepository;

    private ExerciseSet getExerciseSet(Long id) {
        return exerciseSetRepository.findById(id)
                .orElseThrow(() ->
                        new ExerciseSetNotFoundException("Exercise set not found"));
    }

    private Exercise getExercise(Long id) {
        return exerciseRepository.findById(id)
                .orElseThrow(() ->
                        new ExerciseNotFoundException("Exercise not found"));
    }

    public ExerciseSet create(CreateExerciseSetRequest request) {
        Exercise exercise = getExercise(request.getExerciseId());
        ExerciseSet exerciseSet = new ExerciseSet(request.getWeight(), request.getRepetitions(), request.getDescription(), exercise);
        return exerciseSetRepository.save(exerciseSet);
    }

    public List<ExerciseSet> getAllExerciseSetsByExercise(Long exerciseId) {
        getExercise(exerciseId);
        return exerciseSetRepository.findAllByExerciseId(exerciseId);
    }

    public ExerciseSet updateExerciseSet(Long id, UpdateExerciseSetRequest request){
        ExerciseSet exerciseSet = getExerciseSet(id);
        exerciseSet.setWeight(request.getWeight());
        exerciseSet.setRepetitions(request.getRepetitions());
        exerciseSet.setDescription(request.getDescription());
        return exerciseSetRepository.save(exerciseSet);
    }

    public void deleteExerciseSet(Long id){
        ExerciseSet exerciseSet = getExerciseSet(id);
        exerciseSetRepository.delete(exerciseSet);
    }
}
