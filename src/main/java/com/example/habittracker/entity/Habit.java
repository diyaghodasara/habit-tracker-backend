package com.example.habittracker.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Habit entity representing a user's habit with optional locking mechanism.
 * Locked habits can only be deleted on the first day of the month.
 */
@Entity
@Table(name = "habits")
public class Habit {

    @Id
    @Column(name = "habit_id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID habitId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @CreationTimestamp
    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_locked", nullable = false)
    private Boolean isLocked = false;

    @OneToMany(mappedBy = "habit", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<HabitTracking> trackingRecords = new ArrayList<>();

    @OneToMany(mappedBy = "habit", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Streak> streaks = new ArrayList<>();

    // Default constructor for JPA
    protected Habit() {}

    // Constructor for creating new habits
    public Habit(User user, String title, String description) {
        this.user = user;
        this.title = title;
        this.description = description;
    }

    // Getters and Setters
    public UUID getHabitId() {
        return habitId;
    }

    public void setHabitId(UUID habitId) {
        this.habitId = habitId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public List<HabitTracking> getTrackingRecords() {
        return trackingRecords;
    }

    public void setTrackingRecords(List<HabitTracking> trackingRecords) {
        this.trackingRecords = trackingRecords;
    }

    public List<Streak> getStreaks() {
        return streaks;
    }

    public void setStreaks(List<Streak> streaks) {
        this.streaks = streaks;
    }

    /**
     * Check if habit can be deleted based on locking rules.
     * Locked habits can only be deleted on the first day of the month.
     */
    public boolean canBeDeleted() {
        if (!isLocked) {
            return true;
        }
        
        // For locked habits, check if it's the first day of the month
        OffsetDateTime now = OffsetDateTime.now();
        return now.getDayOfMonth() == 1;
    }

    /**
     * Activate the habit
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * Deactivate the habit
     */
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * Lock the habit (prevents deletion except on 1st of month)
     */
    public void lock() {
        this.isLocked = true;
    }

    /**
     * Unlock the habit (allows deletion anytime)
     */
    public void unlock() {
        this.isLocked = false;
    }

    @Override
    public String toString() {
        return "Habit{" +
                "habitId=" + habitId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", isActive=" + isActive +
                ", isLocked=" + isLocked +
                ", createdAt=" + createdAt +
                '}';
    }
}
