package com.max.gymlog.controller;

import com.max.gymlog.dto.statistic.StatisticsResponse;
import com.max.gymlog.exception.AccessForbiddenException;
import com.max.gymlog.service.StatisticsService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    private final StatisticsService statisticsService;

    @GetMapping("/workouts/{workoutId}")
    public StatisticsResponse getWorkoutStatistics(@PathVariable Long workoutId, HttpServletRequest request) {
        Object id = request.getAttribute("authenticatedUserId");
        if (!(id instanceof Long userId)) throw new AccessForbiddenException("Access denied");
        return statisticsService.getStatistics(userId, workoutId);
    }
}
