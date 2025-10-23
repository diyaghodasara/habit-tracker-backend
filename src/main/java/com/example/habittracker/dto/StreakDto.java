package com.example.habittracker.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for Streak entity responses.
 */
@Schema(description = "Habit streak information")
public class StreakDto {

    @Schema(description = "Unique streak identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID streakId;

    @Schema(description = "Associated habit ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID habitId;

    @Schema(description = "Current consecutive streak", example = "7")
    private Integer currentStreak;

    @Schema(description = "Longest streak ever achieved", example = "30")
    private Integer longestStreak;

    @Schema(description = "Streak creation timestamp", example = "2023-12-01T10:00:00Z")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime createdAt;

    @Schema(description = "Streak last update timestamp", example = "2023-12-01T10:00:00Z")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime updatedAt;

    // Default constructor
    public StreakDto() {}

    // Constructor with all fields
    public StreakDto(UUID streakId, UUID habitId, Integer currentStreak, Integer longestStreak,
                    OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.streakId = streakId;
        this.habitId = habitId;
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public UUID getStreakId() {
        return streakId;
    }

    public void setStreakId(UUID streakId) {
        this.streakId = streakId;
    }

    public UUID getHabitId() {
        return habitId;
    }

    public void setHabitId(UUID habitId) {
        this.habitId = habitId;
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

    @Override
    public String toString() {
        return "StreakDto{" +
                "streakId=" + streakId +
                ", habitId=" + habitId +
                ", currentStreak=" + currentStreak +
                ", longestStreak=" + longestStreak +
                ", createdAt=" + createdAt +
                '}';
    }
}
