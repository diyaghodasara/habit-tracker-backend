package com.example.habittracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * DTO for habit summary information in dashboard responses.
 */
@Schema(description = "Habit summary information")
public class HabitSummaryDto {

    @Schema(description = "Habit ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID habitId;

    @Schema(description = "Habit title", example = "Daily Exercise")
    private String title;

    @Schema(description = "Current streak", example = "7")
    private Integer currentStreak;

    @Schema(description = "Longest streak", example = "30")
    private Integer longestStreak;

    @Schema(description = "Number of missed days in the period", example = "3")
    private Integer missedDaysCount;

    @Schema(description = "Whether habit is active", example = "true")
    private Boolean isActive;

    // Default constructor
    public HabitSummaryDto() {}

    // Constructor with all fields
    public HabitSummaryDto(UUID habitId, String title, Integer currentStreak, 
                          Integer longestStreak, Integer missedDaysCount, Boolean isActive) {
        this.habitId = habitId;
        this.title = title;
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
        this.missedDaysCount = missedDaysCount;
        this.isActive = isActive;
    }

    // Getters and Setters
    public UUID getHabitId() {
        return habitId;
    }

    public void setHabitId(UUID habitId) {
        this.habitId = habitId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public Integer getMissedDaysCount() {
        return missedDaysCount;
    }

    public void setMissedDaysCount(Integer missedDaysCount) {
        this.missedDaysCount = missedDaysCount;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    @Override
    public String toString() {
        return "HabitSummaryDto{" +
                "habitId=" + habitId +
                ", title='" + title + '\'' +
                ", currentStreak=" + currentStreak +
                ", longestStreak=" + longestStreak +
                ", missedDaysCount=" + missedDaysCount +
                ", isActive=" + isActive +
                '}';
    }
}
