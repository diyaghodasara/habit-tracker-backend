package com.example.habittracker.controller;

import com.example.habittracker.dto.HabitTrackingDto;
import com.example.habittracker.dto.StreakDto;
import com.example.habittracker.dto.TrackHabitRequest;
import com.example.habittracker.entity.User;
import com.example.habittracker.mapper.StreakMapper;
import com.example.habittracker.service.AuthService;
import com.example.habittracker.service.HabitTrackingService;
import com.example.habittracker.entity.Streak;
import com.example.habittracker.repository.StreakRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for habit tracking endpoints.
 */
@RestController
@RequestMapping("/api/habits/{habitId}")
@Tag(name = "Habit Tracking", description = "Habit tracking and streak management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class HabitTrackingController {

    private static final Logger logger = LoggerFactory.getLogger(HabitTrackingController.class);

    private final HabitTrackingService habitTrackingService;
    private final AuthService authService;
    private final StreakRepository streakRepository;
    private final StreakMapper streakMapper;

    public HabitTrackingController(HabitTrackingService habitTrackingService, 
                                  AuthService authService,
                                  StreakRepository streakRepository,
                                  StreakMapper streakMapper) {
        this.habitTrackingService = habitTrackingService;
        this.authService = authService;
        this.streakRepository = streakRepository;
        this.streakMapper = streakMapper;
    }

    @PostMapping("/track")
    @Operation(summary = "Track habit completion", description = "Record habit completion or missed status for a specific date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Habit tracked successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Habit not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<HabitTrackingDto> trackHabit(
            @Parameter(description = "Habit ID") @PathVariable UUID habitId,
            @Valid @RequestBody TrackHabitRequest request) {
        User currentUser = authService.getCurrentUser();
        logger.info("Tracking habit {} for user: {} on {} - {}", 
                   habitId, currentUser.getEmail(), request.getDate(), request.getStatus());
        
        HabitTrackingDto tracking = habitTrackingService.trackHabit(currentUser, habitId, request);
        return ResponseEntity.ok(tracking);
    }

    @GetMapping("/tracking")
    @Operation(summary = "Get tracking records", description = "Get habit tracking records within a date range")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tracking records retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Habit not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<HabitTrackingDto>> getTrackingRecords(
            @Parameter(description = "Habit ID") @PathVariable UUID habitId,
            @Parameter(description = "Start date (yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "End date (yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        User currentUser = authService.getCurrentUser();
        logger.info("Getting tracking records for habit {} from {} to {} for user: {}", 
                   habitId, from, to, currentUser.getEmail());
        
        List<HabitTrackingDto> trackingRecords = habitTrackingService
                .getTrackingRecords(currentUser, habitId, from, to);
        return ResponseEntity.ok(trackingRecords);
    }

    @GetMapping("/tracking/{date}")
    @Operation(summary = "Get tracking record for specific date", description = "Get habit tracking record for a specific date")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tracking record retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Habit not found or no tracking record for date"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<HabitTrackingDto> getTrackingRecord(
            @Parameter(description = "Habit ID") @PathVariable UUID habitId,
            @Parameter(description = "Date (yyyy-MM-dd)") 
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User currentUser = authService.getCurrentUser();
        logger.info("Getting tracking record for habit {} on {} for user: {}", 
                   habitId, date, currentUser.getEmail());
        
        Optional<HabitTrackingDto> trackingRecord = habitTrackingService
                .getTrackingRecord(currentUser, habitId, date);
        
        return trackingRecord.map(ResponseEntity::ok)
                           .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/streaks")
    @Operation(summary = "Get habit streaks", description = "Get current and longest streak information for a habit")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Streak information retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Habit not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<StreakDto> getStreaks(
            @Parameter(description = "Habit ID") @PathVariable UUID habitId) {
        User currentUser = authService.getCurrentUser();
        logger.info("Getting streak information for habit {} for user: {}", habitId, currentUser.getEmail());
        
        // Get or create streak record
        Optional<Streak> streakOpt = streakRepository.findByUserIdAndHabitId(
                currentUser.getUserId(), habitId);
        
        if (streakOpt.isPresent()) {
            StreakDto streak = streakMapper.toDto(streakOpt.get());
            return ResponseEntity.ok(streak);
        } else {
            // Return default streak values if no streak record exists
            StreakDto defaultStreak = new StreakDto(
                    null, habitId, 0, 0, null, null);
            return ResponseEntity.ok(defaultStreak);
        }
    }
}
