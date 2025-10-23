package com.example.habittracker.entity;

import com.example.habittracker.util.TrackingStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * HabitTracking entity representing daily completion status for habits.
 * Supports tracking completion (COMPLETED) or missed days (MISSED).
 * Enforces unique constraint on (habit_id, date) combination.
 */
@Entity
@Table(name = "habit_tracking", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"habit_id", "date"}))
public class HabitTracking {

    @Id
    @Column(name = "tracking_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID trackingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "habit_id", nullable = false)
    private Habit habit;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TrackingStatus status;

    @CreationTimestamp
    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    // Default constructor for JPA
    protected HabitTracking() {}

    // Constructor for creating new tracking records
    public HabitTracking(Habit habit, LocalDate date, TrackingStatus status) {
        this.habit = habit;
        this.date = date;
        this.status = status;
    }

    // Getters and Setters
    public UUID getTrackingId() {
        return trackingId;
    }

    public void setTrackingId(UUID trackingId) {
        this.trackingId = trackingId;
    }

    public Habit getHabit() {
        return habit;
    }

    public void setHabit(Habit habit) {
        this.habit = habit;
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

    /**
     * Check if this tracking record represents a completed habit
     */
    public boolean isCompleted() {
        return TrackingStatus.COMPLETED.equals(status);
    }

    /**
     * Check if this tracking record represents a missed habit
     */
    public boolean isMissed() {
        return TrackingStatus.MISSED.equals(status);
    }

    /**
     * Update the status of this tracking record
     */
    public void updateStatus(TrackingStatus newStatus) {
        this.status = newStatus;
    }

    @Override
    public String toString() {
        return "HabitTracking{" +
                "trackingId=" + trackingId +
                ", habitId=" + (habit != null ? habit.getHabitId() : null) +
                ", date=" + date +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}
