package com.example.habittracker.controller;

import com.example.habittracker.dto.DashboardSummaryDto;
import com.example.habittracker.entity.User;
import com.example.habittracker.service.AuthService;
import com.example.habittracker.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * REST controller for dashboard endpoints.
 */
@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Dashboard and summary statistics endpoints")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    private final DashboardService dashboardService;
    private final AuthService authService;

    public DashboardController(DashboardService dashboardService, AuthService authService) {
        this.dashboardService = dashboardService;
        this.authService = authService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get dashboard summary", description = "Get dashboard summary with habit statistics and streak information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dashboard summary retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<DashboardSummaryDto> getDashboardSummary(
            @Parameter(description = "Start date (yyyy-MM-dd) - defaults to 30 days ago") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "End date (yyyy-MM-dd) - defaults to today") 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        
        User currentUser = authService.getCurrentUser();
        logger.info("Getting dashboard summary for user: {} (from: {}, to: {})", 
                   currentUser.getEmail(), from, to);
        
        DashboardSummaryDto summary;
        if (from != null && to != null) {
            summary = dashboardService.getDashboardSummary(currentUser, from, to);
        } else {
            summary = dashboardService.getDashboardSummary(currentUser);
        }
        
        return ResponseEntity.ok(summary);
    }
}
