package com.example.habittracker.service;

import com.example.habittracker.dto.DashboardSummaryDto;
import com.example.habittracker.dto.HabitDto;
import com.example.habittracker.dto.HabitSummaryDto;
import com.example.habittracker.entity.Habit;
import com.example.habittracker.entity.User;
import com.example.habittracker.util.TrackingStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service for dashboard operations including summary statistics and habit overviews.
 */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final Logger logger = LoggerFactory.getLogger(DashboardService.class);

    private final HabitService habitService;
    private final HabitTrackingService habitTrackingService;

    public DashboardService(HabitService habitService, HabitTrackingService habitTrackingService) {
        this.habitService = habitService;
        this.habitTrackingService = habitTrackingService;
    }

    /**
     * Get dashboard summary for a user with default 30-day range
     */
    public DashboardSummaryDto getDashboardSummary(User user) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);
        return getDashboardSummary(user, startDate, endDate);
    }

    /**
     * Get dashboard summary for a user with custom date range
     */
    public DashboardSummaryDto getDashboardSummary(User user, LocalDate fromDate, LocalDate toDate) {
        // Get total habit counts
        long totalActiveHabits = habitService.getActiveHabitCount(user);
        long totalInactiveHabits = habitService.getTotalHabitCount(user) - totalActiveHabits;

        // Get habit summaries with streak information
        List<HabitSummaryDto> habitSummaries = getHabitSummaries(user, fromDate, toDate);

        logger.info("Generated dashboard summary for user: {} with {} active habits", 
                   user.getEmail(), totalActiveHabits);

        return new DashboardSummaryDto(
                (int) totalActiveHabits,
                (int) totalInactiveHabits,
                habitSummaries
        );
    }

    /**
     * Get habit summaries with streak information for the date range
     */
    private List<HabitSummaryDto> getHabitSummaries(User user, LocalDate fromDate, LocalDate toDate) {
        List<HabitDto> habits = habitService.getActiveUserHabits(user);
        
        return habits.stream()
                .map(habit -> createHabitSummary(user, habit, fromDate, toDate))
                .toList();
    }

    /**
     * Create habit summary with streak and missed days information
     */
    private HabitSummaryDto createHabitSummary(User user, HabitDto habit, LocalDate fromDate, LocalDate toDate) {
        try {
            UUID habitId = habit.getHabitId();
            
            // Get streak information
            int currentStreak = habitTrackingService.getCurrentStreak(user, habitId);
            int longestStreak = habitTrackingService.getLongestStreak(user, habitId);
            
            // Count missed days in the period
            int missedDaysCount = (int) habitTrackingService.countMissedDays(user, habitId, fromDate, toDate);
            
            return new HabitSummaryDto(
                    habitId,
                    habit.getTitle(),
                    currentStreak,
                    longestStreak,
                    missedDaysCount,
                    habit.getIsActive()
            );
        } catch (Exception e) {
            logger.warn("Error creating habit summary for habit {}: {}", habit.getHabitId(), e.getMessage());
            
            // Return summary with default values if there's an error
            return new HabitSummaryDto(
                    habit.getHabitId(),
                    habit.getTitle(),
                    0,
                    0,
                    0,
                    habit.getIsActive()
            );
        }
    }
}
