package com.max.gymlog.service;

import com.max.gymlog.dto.exerciseSet.ExerciseSetResponse;
import com.max.gymlog.entity.Exercise;
import com.max.gymlog.entity.ExerciseSet;
import com.max.gymlog.exception.ExerciseNotFoundException;
import com.max.gymlog.exception.ExerciseSetNotFoundException;
import com.max.gymlog.exception.WorkoutNotFoundException;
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

    //public List<ExerciseSetResponse> getAllExerciseSet() {}

    // TODO ExerciseSet CRUD
//
// 1. Реалізувати getAllExerciseSet()
//    - отримати всі сети з БД
//    - замапити в ExerciseSetResponse
//
// 2. Реалізувати getExerciseSetById(Long id)
//
// 3. Реалізувати createExerciseSet(CreateExerciseSetRequest request)
//    - знайти Exercise по exerciseId
//    - створити ExerciseSet
//    - встановити weight
//    - встановити repetitions
//    - встановити description
//    - встановити exercise
//    - зберегти в БД
//
// 4. Реалізувати updateExerciseSet(Long id, UpdateExerciseSetRequest request)
//    - знайти сет
//    - оновити поля
//    - зберегти
//
// 5. Реалізувати deleteExerciseSet(Long id)
//
// 6. Створити ExerciseSetController
//    POST   /api/exercise-sets
//    GET    /api/exercise-sets
//    GET    /api/exercise-sets/{id}
//    PUT    /api/exercise-sets/{id}
//    DELETE /api/exercise-sets/{id}
//
// 7. Додати мапінг ExerciseSet -> ExerciseSetResponse
//
// 8. Перевірити через Postman всі CRUD операції
}
