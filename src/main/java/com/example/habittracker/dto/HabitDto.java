package com.example.habittracker.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for Habit entity responses.
 */
@Schema(description = "Habit information")
public class HabitDto {

    @Schema(description = "Unique habit identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID habitId;

    @Schema(description = "Habit title", example = "Daily Exercise")
    private String title;

    @Schema(description = "Habit description", example = "30 minutes of cardio exercise")
    private String description;

    @Schema(description = "Whether habit is currently active", example = "true")
    private Boolean isActive;

    @Schema(description = "Whether habit is locked (prevents deletion)", example = "false")
    private Boolean isLocked;

    @Schema(description = "Habit creation timestamp", example = "2023-12-01T10:00:00Z")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime createdAt;

    @Schema(description = "Habit last update timestamp", example = "2023-12-01T10:00:00Z")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime updatedAt;

    // Default constructor
    public HabitDto() {}

    // Constructor with all fields
    public HabitDto(UUID habitId, String title, String description, Boolean isActive, 
                    Boolean isLocked, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.habitId = habitId;
        this.title = title;
        this.description = description;
        this.isActive = isActive;
        this.isLocked = isLocked;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsLocked() {
        return isLocked;
    }

    public void setIsLocked(Boolean isLocked) {
        this.isLocked = isLocked;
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
        return "HabitDto{" +
                "habitId=" + habitId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", isActive=" + isActive +
                ", isLocked=" + isLocked +
                ", createdAt=" + createdAt +
                '}';
    }
}
