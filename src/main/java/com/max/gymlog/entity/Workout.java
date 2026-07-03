package com.max.gymlog.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


import java.time.LocalDate;

@Entity
@Getter
@Setter
public class Workout {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String workoutType;
    @Column(nullable = false)
    private int durationMinutes;
    @Column(nullable = false)
    private LocalDate workoutDate;
    private String workoutDescription;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Workout(String workoutType, int durationMinutes, LocalDate workoutDate, String workoutDescription, User user) {
        this.workoutType = workoutType;
        this.durationMinutes = durationMinutes;
        this.workoutDate = workoutDate;
        this.workoutDescription = workoutDescription;
        this.user = user;
    }

    protected Workout() {
    }
}
