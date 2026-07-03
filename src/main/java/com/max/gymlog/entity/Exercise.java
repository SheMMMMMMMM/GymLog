package com.max.gymlog.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Exercise {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column
    private String description;

    @ManyToOne
    @JoinColumn(name = "workout_id", nullable = false)
    private Workout workout;

    public Exercise(String name, String description, Workout workout) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.workout = workout;
    }

    protected Exercise() {}
}
