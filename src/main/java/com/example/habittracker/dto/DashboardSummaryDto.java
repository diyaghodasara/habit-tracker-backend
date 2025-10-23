package com.example.habittracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * DTO for dashboard summary responses.
 */
@Schema(description = "Dashboard summary information")
public class DashboardSummaryDto {

    @Schema(description = "Total number of active habits", example = "5")
    private Integer totalActiveHabits;

    @Schema(description = "Total number of inactive habits", example = "2")
    private Integer totalInactiveHabits;

    @Schema(description = "List of habit summaries with streak information")
    private List<HabitSummaryDto> habits;

    // Default constructor
    public DashboardSummaryDto() {}

    // Constructor with all fields
    public DashboardSummaryDto(Integer totalActiveHabits, Integer totalInactiveHabits, List<HabitSummaryDto> habits) {
        this.totalActiveHabits = totalActiveHabits;
        this.totalInactiveHabits = totalInactiveHabits;
        this.habits = habits;
    }

    // Getters and Setters
    public Integer getTotalActiveHabits() {
        return totalActiveHabits;
    }

    public void setTotalActiveHabits(Integer totalActiveHabits) {
        this.totalActiveHabits = totalActiveHabits;
    }

    public Integer getTotalInactiveHabits() {
        return totalInactiveHabits;
    }

    public void setTotalInactiveHabits(Integer totalInactiveHabits) {
        this.totalInactiveHabits = totalInactiveHabits;
    }

    public List<HabitSummaryDto> getHabits() {
        return habits;
    }

    public void setHabits(List<HabitSummaryDto> habits) {
        this.habits = habits;
    }

    @Override
    public String toString() {
        return "DashboardSummaryDto{" +
                "totalActiveHabits=" + totalActiveHabits +
                ", totalInactiveHabits=" + totalInactiveHabits +
                ", habits=" + habits +
                '}';
    }
}
