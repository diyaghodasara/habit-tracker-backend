package com.example.habittracker.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Streak entity tracking current and longest streaks for each habit.
 * Maintains streak statistics per user per habit with automatic updates.
 */
@Entity
@Table(name = "streaks", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "habit_id"}))
public class Streak {

    @Id
    @Column(name = "streak_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID streakId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "habit_id", nullable = false)
    private Habit habit;

    @Column(name = "current_streak", nullable = false)
    private Integer currentStreak = 0;

    @Column(name = "longest_streak", nullable = false)
    private Integer longestStreak = 0;

    @CreationTimestamp
    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    // Default constructor for JPA
    protected Streak() {}

    // Constructor for creating new streaks
    public Streak(User user, Habit habit) {
        this.user = user;
        this.habit = habit;
        this.currentStreak = 0;
        this.longestStreak = 0;
    }

    // Getters and Setters
    public UUID getStreakId() {
        return streakId;
    }

    public void setStreakId(UUID streakId) {
        this.streakId = streakId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Habit getHabit() {
        return habit;
    }

    public void setHabit(Habit habit) {
        this.habit = habit;
    }

    public Integer getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(Integer currentStreak) {
        this.currentStreak = currentStreak;
    }

    public Integer getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(Integer longestStreak) {
        this.longestStreak = longestStreak;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Increment the current streak and update longest streak if necessary
     */
    public void incrementStreak() {
        this.currentStreak++;
        if (this.currentStreak > this.longestStreak) {
            this.longestStreak = this.currentStreak;
        }
    }

    /**
     * Reset the current streak to zero (when habit is missed)
     */
    public void resetStreak() {
        this.currentStreak = 0;
    }

    /**
     * Set the current streak to a specific value
     */
    public void setCurrentStreakValue(int value) {
        this.currentStreak = Math.max(0, value);
        if (this.currentStreak > this.longestStreak) {
            this.longestStreak = this.currentStreak;
        }
    }

    /**
     * Check if the current streak is active (greater than 0)
     */
    public boolean hasActiveStreak() {
        return currentStreak > 0;
    }

    /**
     * Get the streak display string
     */
    public String getStreakDisplay() {
        if (currentStreak == 0) {
            return "No current streak";
        } else if (currentStreak == 1) {
            return "1 day streak";
        } else {
            return currentStreak + " day streak";
        }
    }

    @Override
    public String toString() {
        return "Streak{" +
                "streakId=" + streakId +
                ", userId=" + (user != null ? user.getUserId() : null) +
                ", habitId=" + (habit != null ? habit.getHabitId() : null) +
                ", currentStreak=" + currentStreak +
                ", longestStreak=" + longestStreak +
                ", createdAt=" + createdAt +
                '}';
    }
}
