package com.example.habittracker.controller;

import com.example.habittracker.dto.CreateHabitRequest;
import com.example.habittracker.dto.HabitDto;
import com.example.habittracker.dto.UpdateHabitRequest;
import com.example.habittracker.entity.User;
import com.example.habittracker.service.AuthService;
import com.example.habittracker.service.HabitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for habit management endpoints.
 */
@RestController
@RequestMapping("/api/habits")
@Tag(name = "Habits", description = "Habit management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class HabitController {

    private static final Logger logger = LoggerFactory.getLogger(HabitController.class);

    private final HabitService habitService;
    private final AuthService authService;

    public HabitController(HabitService habitService, AuthService authService) {
        this.habitService = habitService;
        this.authService = authService;
    }

    @PostMapping
    @Operation(summary = "Create a new habit", description = "Create a new habit for the authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Habit created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<HabitDto> createHabit(@Valid @RequestBody CreateHabitRequest request) {
        User currentUser = authService.getCurrentUser();
        logger.info("Creating habit '{}' for user: {}", request.getTitle(), currentUser.getEmail());
        
        HabitDto habit = habitService.createHabit(currentUser, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(habit);
    }

    @GetMapping
    @Operation(summary = "Get user's habits", description = "Get paginated list of habits for the authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Habits retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Page<HabitDto>> getHabits(
            @PageableDefault(size = 20) Pageable pageable) {
        User currentUser = authService.getCurrentUser();
        logger.info("Getting habits for user: {} (page: {})", currentUser.getEmail(), pageable.getPageNumber());
        
        Page<HabitDto> habits = habitService.getUserHabits(currentUser, pageable);
        return ResponseEntity.ok(habits);
    }

    @GetMapping("/active")
    @Operation(summary = "Get active habits", description = "Get list of active habits for the authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Active habits retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<HabitDto>> getActiveHabits() {
        User currentUser = authService.getCurrentUser();
        logger.info("Getting active habits for user: {}", currentUser.getEmail());
        
        List<HabitDto> habits = habitService.getActiveUserHabits(currentUser);
        return ResponseEntity.ok(habits);
    }

    @GetMapping("/{habitId}")
    @Operation(summary = "Get habit by ID", description = "Get specific habit details by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Habit retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Habit not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<HabitDto> getHabit(
            @Parameter(description = "Habit ID") @PathVariable UUID habitId) {
        User currentUser = authService.getCurrentUser();
        logger.info("Getting habit {} for user: {}", habitId, currentUser.getEmail());
        
        HabitDto habit = habitService.getHabit(currentUser, habitId);
        return ResponseEntity.ok(habit);
    }

    @PutMapping("/{habitId}")
    @Operation(summary = "Update habit", description = "Update habit details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Habit updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Habit not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<HabitDto> updateHabit(
            @Parameter(description = "Habit ID") @PathVariable UUID habitId,
            @Valid @RequestBody UpdateHabitRequest request) {
        User currentUser = authService.getCurrentUser();
        logger.info("Updating habit {} for user: {}", habitId, currentUser.getEmail());
        
        HabitDto habit = habitService.updateHabit(currentUser, habitId, request);
        return ResponseEntity.ok(habit);
    }

    @DeleteMapping("/{habitId}")
    @Operation(summary = "Delete habit", description = "Delete habit (subject to locking rules)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Habit deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Habit cannot be deleted (locked)"),
            @ApiResponse(responseCode = "404", description = "Habit not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Void> deleteHabit(
            @Parameter(description = "Habit ID") @PathVariable UUID habitId) {
        User currentUser = authService.getCurrentUser();
        logger.info("Deleting habit {} for user: {}", habitId, currentUser.getEmail());
        
        habitService.deleteHabit(currentUser, habitId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{habitId}/lock")
    @Operation(summary = "Lock habit", description = "Lock habit to prevent deletion (except on 1st of month)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Habit locked successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Habit not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Void> lockHabit(
            @Parameter(description = "Habit ID") @PathVariable UUID habitId) {
        User currentUser = authService.getCurrentUser();
        logger.info("Locking habit {} for user: {}", habitId, currentUser.getEmail());
        
        habitService.lockHabit(currentUser, habitId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{habitId}/unlock")
    @Operation(summary = "Unlock habit", description = "Unlock habit to allow deletion anytime")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Habit unlocked successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Habit not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Void> unlockHabit(
            @Parameter(description = "Habit ID") @PathVariable UUID habitId) {
        User currentUser = authService.getCurrentUser();
        logger.info("Unlocking habit {} for user: {}", habitId, currentUser.getEmail());
        
        habitService.unlockHabit(currentUser, habitId);
        return ResponseEntity.ok().build();
    }
}
