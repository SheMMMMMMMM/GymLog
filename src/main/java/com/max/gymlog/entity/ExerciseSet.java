package com.max.gymlog.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter

public class ExerciseSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Double weight;

    @Column
    private int repetitions;

    @Column
    private String description;
    @ManyToOne
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    public ExerciseSet(Double weight, int repetitions, String description, Exercise exercise) {
        this.weight = weight;
        this.repetitions = repetitions;
        this.description = description;
        this.exercise = exercise;
    }
    protected ExerciseSet() {}
}
