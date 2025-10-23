package com.example.habittracker.dto;

import com.example.habittracker.util.TrackingStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for HabitTracking entity responses.
 */
@Schema(description = "Habit tracking record")
public class HabitTrackingDto {

    @Schema(description = "Unique tracking identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID trackingId;

    @Schema(description = "Associated habit ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID habitId;

    @Schema(description = "Tracking date", example = "2023-12-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @Schema(description = "Tracking status", example = "COMPLETED", allowableValues = {"COMPLETED", "MISSED"})
    private TrackingStatus status;

    @Schema(description = "Tracking creation timestamp", example = "2023-12-01T10:00:00Z")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime createdAt;

    @Schema(description = "Tracking last update timestamp", example = "2023-12-01T10:00:00Z")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime updatedAt;

    // Default constructor
    public HabitTrackingDto() {}

    // Constructor with all fields
    public HabitTrackingDto(UUID trackingId, UUID habitId, LocalDate date, TrackingStatus status,
                           OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.trackingId = trackingId;
        this.habitId = habitId;
        this.date = date;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public UUID getTrackingId() {
        return trackingId;
    }

    public void setTrackingId(UUID trackingId) {
        this.trackingId = trackingId;
    }

    public UUID getHabitId() {
        return habitId;
    }

    public void setHabitId(UUID habitId) {
        this.habitId = habitId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public TrackingStatus getStatus() {
        return status;
    }

    public void setStatus(TrackingStatus status) {
        this.status = status;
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
        return "HabitTrackingDto{" +
                "trackingId=" + trackingId +
                ", habitId=" + habitId +
                ", date=" + date +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}
