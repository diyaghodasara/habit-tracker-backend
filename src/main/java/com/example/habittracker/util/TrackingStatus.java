package com.example.habittracker.util;

/**
 * Enum representing the status of habit tracking for a specific date.
 * Used in HabitTracking entity to track daily completion status.
 */
public enum TrackingStatus {
    
    /**
     * Habit was completed on this date
     */
    COMPLETED("COMPLETED"),
    
    /**
     * Habit was missed on this date
     */
    MISSED("MISSED");

    private final String value;

    TrackingStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Parse string value to TrackingStatus enum
     * @param value the string value to parse
     * @return the corresponding TrackingStatus
     * @throws IllegalArgumentException if value is not valid
     */
    public static TrackingStatus fromValue(String value) {
        for (TrackingStatus status : TrackingStatus.values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid tracking status: " + value);
    }

    @Override
    public String toString() {
        return value;
    }
}
