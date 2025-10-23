package com.example.habittracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application class for Habit Tracker backend service.
 * 
 * Features enabled:
 * - Scheduling support for automated tasks (e.g., habit locking)
 * - Auto-configuration of Spring Boot components
 * - JPA repository scanning
 * - Component scanning for all packages under com.example.habittracker
 */
@SpringBootApplication
@EnableScheduling
public class HabitTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(HabitTrackerApplication.class, args);
    }
}
