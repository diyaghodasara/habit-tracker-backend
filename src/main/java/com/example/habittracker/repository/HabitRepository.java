package com.example.habittracker.repository;

import com.example.habittracker.entity.Habit;
import com.example.habittracker.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA repository for Habit entity operations.
 * Provides methods for finding habits by user, title, and other criteria.
 */
@Repository
public interface HabitRepository extends JpaRepository<Habit, UUID> {

    /**
     * Find all habits for a specific user with pagination
     * @param user the user to find habits for
     * @param pageable pagination parameters
     * @return Page of habits for the user
     */
    Page<Habit> findByUser(User user, Pageable pageable);

    /**
     * Find all active habits for a specific user
     * @param user the user to find active habits for
     * @return List of active habits
     */
    List<Habit> findByUserAndIsActiveTrue(User user);

    /**
     * Find all inactive habits for a specific user
     * @param user the user to find inactive habits for
     * @return List of inactive habits
     */
    List<Habit> findByUserAndIsActiveFalse(User user);

    /**
     * Find a specific habit by ID and user (for authorization)
     * @param habitId the habit ID
     * @param user the user who owns the habit
     * @return Optional containing the habit if found and owned by user
     */
    Optional<Habit> findByHabitIdAndUser(UUID habitId, User user);

    /**
     * Find a habit by title and user (for uniqueness check)
     * @param title the habit title
     * @param user the user who owns the habit
     * @return Optional containing the habit if found
     */
    Optional<Habit> findByTitleAndUser(String title, User user);

    /**
     * Check if a habit with the given title exists for the user
     * @param title the habit title
     * @param user the user to check for
     * @return true if habit exists, false otherwise
     */
    boolean existsByTitleAndUser(String title, User user);

    /**
     * Find habits by user ID with pagination
     * @param userId the user ID
     * @param pageable pagination parameters
     * @return Page of habits for the user
     */
    @Query("SELECT h FROM Habit h WHERE h.user.userId = :userId")
    Page<Habit> findByUserId(@Param("userId") UUID userId, Pageable pageable);

    /**
     * Find active habits by user ID
     * @param userId the user ID
     * @return List of active habits for the user
     */
    @Query("SELECT h FROM Habit h WHERE h.user.userId = :userId AND h.isActive = true")
    List<Habit> findActiveHabitsByUserId(@Param("userId") UUID userId);

    /**
     * Count total habits for a user
     * @param user the user to count habits for
     * @return total habit count for the user
     */
    long countByUser(User user);

    /**
     * Count active habits for a user
     * @param user the user to count active habits for
     * @return count of active habits for the user
     */
    long countByUserAndIsActiveTrue(User user);

    /**
     * Find locked habits that can be unlocked (not on first day of month)
     * This is used by scheduled tasks to manage habit locking
     * @return List of locked habits
     */
    @Query("SELECT h FROM Habit h WHERE h.isLocked = true")
    List<Habit> findLockedHabits();

    /**
     * Delete habits by user (for cleanup operations)
     * @param user the user whose habits should be deleted
     */
    void deleteByUser(User user);
}
