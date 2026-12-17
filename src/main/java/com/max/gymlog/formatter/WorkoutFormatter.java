package com.max.gymlog.formatter;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class WorkoutFormatter {
    public String format(String workoutType) {
        return "Workout: " + workoutType;
    }
}
