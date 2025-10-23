package com.example.habittracker.dto;

import com.example.habittracker.util.TrackingStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * DTO for tracking habit completion.
 */
@Schema(description = "Track habit request")
public class TrackHabitRequest {

    @Schema(description = "Tracking date", example = "2023-12-01", required = true)
    @NotNull(message = "Date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @Schema(description = "Tracking status", example = "COMPLETED", allowableValues = {"COMPLETED", "MISSED"}, required = true)
    @NotNull(message = "Status is required")
    private TrackingStatus status;

    // Default constructor
    public TrackHabitRequest() {}

    // Constructor with all fields
    public TrackHabitRequest(LocalDate date, TrackingStatus status) {
        this.date = date;
        this.status = status;
    }

    // Getters and Setters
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

    @Override
    public String toString() {
        return "TrackHabitRequest{" +
                "date=" + date +
                ", status=" + status +
                '}';
    }
}
