package com.example.habittracker.repository;

import com.example.habittracker.entity.Habit;
import com.example.habittracker.entity.HabitTracking;
import com.example.habittracker.util.TrackingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA repository for HabitTracking entity operations.
 * Provides methods for finding tracking records by habit, date, and status.
 */
@Repository
public interface HabitTrackingRepository extends JpaRepository<HabitTracking, UUID> {

    /**
     * Find tracking record by habit and date
     * @param habit the habit to find tracking for
     * @param date the specific date
     * @return Optional containing the tracking record if found
     */
    Optional<HabitTracking> findByHabitAndDate(Habit habit, LocalDate date);

    /**
     * Find tracking record by habit ID and date
     * @param habitId the habit ID
     * @param date the specific date
     * @return Optional containing the tracking record if found
     */
    @Query("SELECT ht FROM HabitTracking ht WHERE ht.habit.habitId = :habitId AND ht.date = :date")
    Optional<HabitTracking> findByHabitIdAndDate(@Param("habitId") UUID habitId, @Param("date") LocalDate date);

    /**
     * Find all tracking records for a habit within a date range
     * @param habit the habit to find tracking for
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return List of tracking records in the date range
     */
    @Query("SELECT ht FROM HabitTracking ht WHERE ht.habit = :habit AND ht.date BETWEEN :startDate AND :endDate ORDER BY ht.date ASC")
    List<HabitTracking> findByHabitAndDateRange(@Param("habit") Habit habit, 
                                               @Param("startDate") LocalDate startDate, 
                                               @Param("endDate") LocalDate endDate);

    /**
     * Find all tracking records for a habit ID within a date range
     * @param habitId the habit ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return List of tracking records in the date range
     */
    @Query("SELECT ht FROM HabitTracking ht WHERE ht.habit.habitId = :habitId AND ht.date BETWEEN :startDate AND :endDate ORDER BY ht.date ASC")
    List<HabitTracking> findByHabitIdAndDateRange(@Param("habitId") UUID habitId, 
                                                 @Param("startDate") LocalDate startDate, 
                                                 @Param("endDate") LocalDate endDate);

    /**
     * Find tracking records by status within a date range
     * @param habit the habit to find tracking for
     * @param status the tracking status to filter by
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return List of tracking records with the specified status
     */
    @Query("SELECT ht FROM HabitTracking ht WHERE ht.habit = :habit AND ht.status = :status AND ht.date BETWEEN :startDate AND :endDate ORDER BY ht.date ASC")
    List<HabitTracking> findByHabitAndStatusAndDateRange(@Param("habit") Habit habit,
                                                        @Param("status") TrackingStatus status,
                                                        @Param("startDate") LocalDate startDate,
                                                        @Param("endDate") LocalDate endDate);

    /**
     * Count tracking records by status for a habit within a date range
     * @param habit the habit to count tracking for
     * @param status the tracking status to count
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return count of tracking records with the specified status
     */
    @Query("SELECT COUNT(ht) FROM HabitTracking ht WHERE ht.habit = :habit AND ht.status = :status AND ht.date BETWEEN :startDate AND :endDate")
    long countByHabitAndStatusAndDateRange(@Param("habit") Habit habit,
                                          @Param("status") TrackingStatus status,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);

    /**
     * Find the most recent tracking record for a habit
     * @param habit the habit to find the most recent tracking for
     * @return Optional containing the most recent tracking record
     */
    @Query("SELECT ht FROM HabitTracking ht WHERE ht.habit = :habit ORDER BY ht.date DESC LIMIT 1")
    Optional<HabitTracking> findMostRecentByHabit(@Param("habit") Habit habit);

    /**
     * Find the most recent tracking record for a habit by ID
     * @param habitId the habit ID
     * @return Optional containing the most recent tracking record
     */
    @Query("SELECT ht FROM HabitTracking ht WHERE ht.habit.habitId = :habitId ORDER BY ht.date DESC LIMIT 1")
    Optional<HabitTracking> findMostRecentByHabitId(@Param("habitId") UUID habitId);

    /**
     * Find the most recent completed tracking record for a habit
     * @param habit the habit to find the most recent completed tracking for
     * @return Optional containing the most recent completed tracking record
     */
    @Query("SELECT ht FROM HabitTracking ht WHERE ht.habit = :habit AND ht.status = 'COMPLETED' ORDER BY ht.date DESC LIMIT 1")
    Optional<HabitTracking> findMostRecentCompletedByHabit(@Param("habit") Habit habit);

    /**
     * Delete all tracking records for a habit (for cleanup operations)
     * @param habit the habit whose tracking records should be deleted
     */
    void deleteByHabit(Habit habit);

    /**
     * Check if a tracking record exists for a habit on a specific date
     * @param habit the habit to check
     * @param date the date to check
     * @return true if tracking record exists, false otherwise
     */
    boolean existsByHabitAndDate(Habit habit, LocalDate date);
}
