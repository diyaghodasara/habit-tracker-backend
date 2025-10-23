package com.example.habittracker.service;

import com.example.habittracker.dto.HabitTrackingDto;
import com.example.habittracker.dto.TrackHabitRequest;
import com.example.habittracker.entity.Habit;
import com.example.habittracker.entity.HabitTracking;
import com.example.habittracker.entity.Streak;
import com.example.habittracker.entity.User;
import com.example.habittracker.repository.HabitRepository;
import com.example.habittracker.exception.DuplicateResourceException;
import com.example.habittracker.exception.ResourceNotFoundException;
import com.example.habittracker.mapper.HabitTrackingMapper;
import com.example.habittracker.repository.HabitTrackingRepository;
import com.example.habittracker.repository.StreakRepository;
import com.example.habittracker.util.TrackingStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for habit tracking operations including streak calculations and business logic.
 */
@Service
@Transactional
public class HabitTrackingService {

    private static final Logger logger = LoggerFactory.getLogger(HabitTrackingService.class);

    private final HabitTrackingRepository habitTrackingRepository;
    private final StreakRepository streakRepository;
    private final HabitTrackingMapper habitTrackingMapper;
    private final HabitRepository habitRepository;

    public HabitTrackingService(HabitTrackingRepository habitTrackingRepository,
                               StreakRepository streakRepository,
                               HabitTrackingMapper habitTrackingMapper,
                               HabitRepository habitRepository) {
        this.habitTrackingRepository = habitTrackingRepository;
        this.streakRepository = streakRepository;
        this.habitTrackingMapper = habitTrackingMapper;
        this.habitRepository = habitRepository;
    }

    /**
     * Track habit completion for a specific date
     */
    public HabitTrackingDto trackHabit(User user, UUID habitId, TrackHabitRequest request) {
        // Get habit with ownership check
        Habit habit = getHabitForUser(user, habitId);
        
        // Check if tracking already exists for this date
        Optional<HabitTracking> existingTracking = habitTrackingRepository.findByHabitAndDate(habit, request.getDate());
        
        HabitTracking tracking;
        if (existingTracking.isPresent()) {
            // Update existing tracking
            tracking = existingTracking.get();
            TrackingStatus previousStatus = tracking.getStatus();
            tracking.updateStatus(request.getStatus());
            
            // Update streaks based on status change
            updateStreaksForStatusChange(habit, tracking.getDate(), previousStatus, request.getStatus());
            
            tracking = habitTrackingRepository.save(tracking);
            logger.info("Updated habit tracking for habit '{}' on {}: {} -> {}", 
                       habit.getTitle(), request.getDate(), previousStatus, request.getStatus());
        } else {
            // Create new tracking
            tracking = new HabitTracking(habit, request.getDate(), request.getStatus());
            tracking = habitTrackingRepository.save(tracking);
            
            // Update streaks for new tracking
            updateStreaksForNewTracking(habit, request.getDate(), request.getStatus());
            
            logger.info("Created habit tracking for habit '{}' on {}: {}", 
                       habit.getTitle(), request.getDate(), request.getStatus());
        }
        
        return habitTrackingMapper.toDto(tracking);
    }

    /**
     * Get tracking records for a habit within a date range
     */
    @Transactional(readOnly = true)
    public List<HabitTrackingDto> getTrackingRecords(User user, UUID habitId, 
                                                   LocalDate fromDate, LocalDate toDate) {
        Habit habit = getHabitForUser(user, habitId);
        
        List<HabitTracking> trackingRecords = habitTrackingRepository
                .findByHabitAndDateRange(habit, fromDate, toDate);
        
        return trackingRecords.stream()
                .map(habitTrackingMapper::toDto)
                .toList();
    }

    /**
     * Get tracking record for a specific date
     */
    @Transactional(readOnly = true)
    public Optional<HabitTrackingDto> getTrackingRecord(User user, UUID habitId, LocalDate date) {
        Habit habit = getHabitForUser(user, habitId);
        
        return habitTrackingRepository.findByHabitAndDate(habit, date)
                .map(habitTrackingMapper::toDto);
    }

    /**
     * Count missed days for a habit within a date range
     */
    @Transactional(readOnly = true)
    public long countMissedDays(User user, UUID habitId, LocalDate fromDate, LocalDate toDate) {
        Habit habit = getHabitForUser(user, habitId);
        
        // Count explicitly missed days
        long explicitMissedDays = habitTrackingRepository
                .countByHabitAndStatusAndDateRange(habit, TrackingStatus.MISSED, fromDate, toDate);
        
        // Count absent days (no tracking record) - this is a simplified approach
        // In a more sophisticated implementation, you might want to track all expected days
        long totalDays = fromDate.until(toDate).getDays() + 1;
        long trackingRecordsCount = habitTrackingRepository
                .findByHabitAndDateRange(habit, fromDate, toDate).size();
        long absentDays = Math.max(0, totalDays - trackingRecordsCount);
        
        return explicitMissedDays + absentDays;
    }

    /**
     * Get current streak for a habit
     */
    @Transactional(readOnly = true)
    public int getCurrentStreak(User user, UUID habitId) {
        Habit habit = getHabitForUser(user, habitId);
        
        Streak streak = streakRepository.findByUserAndHabit(user, habit)
                .orElse(new Streak(user, habit));
        
        return streak.getCurrentStreak();
    }

    /**
     * Get longest streak for a habit
     */
    @Transactional(readOnly = true)
    public int getLongestStreak(User user, UUID habitId) {
        Habit habit = getHabitForUser(user, habitId);
        
        Streak streak = streakRepository.findByUserAndHabit(user, habit)
                .orElse(new Streak(user, habit));
        
        return streak.getLongestStreak();
    }

    /**
     * Get habit entity with ownership check
     */
    @Transactional(readOnly = true)
    private Habit getHabitForUser(User user, UUID habitId) {
        // This would typically be injected from HabitService
        // For now, we'll use a simple approach
        return habitRepository.findByHabitIdAndUser(habitId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Habit", "id", habitId));
    }

    /**
     * Update streaks when a new tracking record is created
     */
    private void updateStreaksForNewTracking(Habit habit, LocalDate date, TrackingStatus status) {
        Streak streak = getOrCreateStreak(habit.getUser(), habit);
        
        if (status == TrackingStatus.COMPLETED) {
            // Check if previous day was also completed
            LocalDate previousDay = date.minusDays(1);
            Optional<HabitTracking> previousTracking = habitTrackingRepository
                    .findByHabitAndDate(habit, previousDay);
            
            if (previousTracking.isPresent() && previousTracking.get().isCompleted()) {
                // Continue streak
                streak.incrementStreak();
            } else {
                // Start new streak
                streak.setCurrentStreakValue(1);
            }
        } else if (status == TrackingStatus.MISSED) {
            // Reset streak
            streak.resetStreak();
        }
        
        streakRepository.save(streak);
    }

    /**
     * Update streaks when tracking status changes
     */
    private void updateStreaksForStatusChange(Habit habit, LocalDate date, 
                                            TrackingStatus previousStatus, TrackingStatus newStatus) {
        Streak streak = getOrCreateStreak(habit.getUser(), habit);
        
        // Handle different status change scenarios
        if (previousStatus == TrackingStatus.MISSED && newStatus == TrackingStatus.COMPLETED) {
            // Changing from missed to completed
            // Check if previous day was completed
            LocalDate previousDay = date.minusDays(1);
            Optional<HabitTracking> previousTracking = habitTrackingRepository
                    .findByHabitAndDate(habit, previousDay);
            
            if (previousTracking.isPresent() && previousTracking.get().isCompleted()) {
                // Continue streak
                streak.incrementStreak();
            } else {
                // Start new streak
                streak.setCurrentStreakValue(1);
            }
        } else if (previousStatus == TrackingStatus.COMPLETED && newStatus == TrackingStatus.MISSED) {
            // Changing from completed to missed
            streak.resetStreak();
        }
        // If both previous and new are the same, no change needed
        
        streakRepository.save(streak);
    }

    /**
     * Get or create streak record for user and habit
     */
    private Streak getOrCreateStreak(User user, Habit habit) {
        return streakRepository.findByUserAndHabit(user, habit)
                .orElseGet(() -> {
                    Streak newStreak = new Streak(user, habit);
                    return streakRepository.save(newStreak);
                });
    }
}
