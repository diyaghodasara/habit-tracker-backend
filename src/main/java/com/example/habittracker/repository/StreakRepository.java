package com.example.habittracker.repository;

import com.example.habittracker.entity.Habit;
import com.example.habittracker.entity.Streak;
import com.example.habittracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA repository for Streak entity operations.
 * Provides methods for finding streaks by user, habit, and other criteria.
 */
@Repository
public interface StreakRepository extends JpaRepository<Streak, UUID> {

    /**
     * Find streak by user and habit
     * @param user the user to find streak for
     * @param habit the habit to find streak for
     * @return Optional containing the streak if found
     */
    Optional<Streak> findByUserAndHabit(User user, Habit habit);

    /**
     * Find streak by user ID and habit ID
     * @param userId the user ID
     * @param habitId the habit ID
     * @return Optional containing the streak if found
     */
    @Query("SELECT s FROM Streak s WHERE s.user.userId = :userId AND s.habit.habitId = :habitId")
    Optional<Streak> findByUserIdAndHabitId(@Param("userId") UUID userId, @Param("habitId") UUID habitId);

    /**
     * Find all streaks for a user
     * @param user the user to find streaks for
     * @return List of streaks for the user
     */
    List<Streak> findByUser(User user);

    /**
     * Find all streaks for a user by user ID
     * @param userId the user ID
     * @return List of streaks for the user
     */
    @Query("SELECT s FROM Streak s WHERE s.user.userId = :userId ORDER BY s.currentStreak DESC")
    List<Streak> findByUserId(@Param("userId") UUID userId);

    /**
     * Find streaks with active current streaks (currentStreak > 0)
     * @param user the user to find active streaks for
     * @return List of streaks with active current streaks
     */
    @Query("SELECT s FROM Streak s WHERE s.user = :user AND s.currentStreak > 0 ORDER BY s.currentStreak DESC")
    List<Streak> findActiveStreaksByUser(@Param("user") User user);

    /**
     * Find streaks with active current streaks by user ID
     * @param userId the user ID
     * @return List of streaks with active current streaks
     */
    @Query("SELECT s FROM Streak s WHERE s.user.userId = :userId AND s.currentStreak > 0 ORDER BY s.currentStreak DESC")
    List<Streak> findActiveStreaksByUserId(@Param("userId") UUID userId);

    /**
     * Find top N streaks by longest streak for a user
     * @param user the user to find top streaks for
     * @param limit the maximum number of streaks to return
     * @return List of top streaks by longest streak
     */
    @Query("SELECT s FROM Streak s WHERE s.user = :user ORDER BY s.longestStreak DESC")
    List<Streak> findTopStreaksByUser(@Param("user") User user, org.springframework.data.domain.Pageable pageable);

    /**
     * Find top N streaks by longest streak for a user by user ID
     * @param userId the user ID
     * @param limit the maximum number of streaks to return
     * @return List of top streaks by longest streak
     */
    @Query("SELECT s FROM Streak s WHERE s.user.userId = :userId ORDER BY s.longestStreak DESC")
    List<Streak> findTopStreaksByUserId(@Param("userId") UUID userId, org.springframework.data.domain.Pageable pageable);

    /**
     * Count total streaks for a user
     * @param user the user to count streaks for
     * @return total streak count for the user
     */
    long countByUser(User user);

    /**
     * Count active streaks (currentStreak > 0) for a user
     * @param user the user to count active streaks for
     * @return count of active streaks for the user
     */
    @Query("SELECT COUNT(s) FROM Streak s WHERE s.user = :user AND s.currentStreak > 0")
    long countActiveStreaksByUser(@Param("user") User user);

    /**
     * Find the longest streak ever achieved by a user
     * @param user the user to find the longest streak for
     * @return Optional containing the streak with the longest streak value
     */
    @Query("SELECT s FROM Streak s WHERE s.user = :user ORDER BY s.longestStreak DESC LIMIT 1")
    Optional<Streak> findLongestStreakByUser(@Param("user") User user);

    /**
     * Find the longest streak ever achieved by a user by user ID
     * @param userId the user ID
     * @return Optional containing the streak with the longest streak value
     */
    @Query("SELECT s FROM Streak s WHERE s.user.userId = :userId ORDER BY s.longestStreak DESC LIMIT 1")
    Optional<Streak> findLongestStreakByUserId(@Param("userId") UUID userId);

    /**
     * Delete all streaks for a user (for cleanup operations)
     * @param user the user whose streaks should be deleted
     */
    void deleteByUser(User user);

    /**
     * Delete streak for a specific habit (for cleanup operations)
     * @param habit the habit whose streak should be deleted
     */
    void deleteByHabit(Habit habit);
}
