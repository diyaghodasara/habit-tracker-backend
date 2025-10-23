package com.example.habittracker.test;

import com.example.habittracker.dto.TrackHabitRequest;
import com.example.habittracker.entity.Habit;
import com.example.habittracker.entity.HabitTracking;
import com.example.habittracker.entity.Streak;
import com.example.habittracker.entity.User;
import com.example.habittracker.mapper.HabitTrackingMapper;
import com.example.habittracker.repository.HabitRepository;
import com.example.habittracker.repository.HabitTrackingRepository;
import com.example.habittracker.repository.StreakRepository;
import com.example.habittracker.service.HabitTrackingService;
import com.example.habittracker.util.TrackingStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for HabitTrackingService.
 */
@ExtendWith(MockitoExtension.class)
class HabitTrackingServiceTest {

    @Mock
    private HabitTrackingRepository habitTrackingRepository;

    @Mock
    private StreakRepository streakRepository;

    @Mock
    private HabitTrackingMapper habitTrackingMapper;

    @Mock
    private HabitRepository habitRepository;

    @InjectMocks
    private HabitTrackingService habitTrackingService;

    private User testUser;
    private Habit testHabit;
    private HabitTracking testTracking;
    private Streak testStreak;
    private UUID userId;
    private UUID habitId;
    private LocalDate testDate;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        habitId = UUID.randomUUID();
        testDate = LocalDate.now();

        testUser = new User("John Doe", "john@example.com", "hashedPassword");
        testUser.setUserId(userId);

        testHabit = new Habit(testUser, "Test Habit", "Test Description");
        testHabit.setHabitId(habitId);

        testTracking = new HabitTracking(testHabit, testDate, TrackingStatus.COMPLETED);
        testTracking.setTrackingId(UUID.randomUUID());

        testStreak = new Streak(testUser, testHabit);
        testStreak.setStreakId(UUID.randomUUID());
    }

    @Test
    void trackHabit_NewTracking_Success() {
        // Given
        TrackHabitRequest request = new TrackHabitRequest(testDate, TrackingStatus.COMPLETED);
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));
        when(habitTrackingRepository.findByHabitAndDate(testHabit, testDate)).thenReturn(Optional.empty());
        when(habitTrackingRepository.save(any(HabitTracking.class))).thenReturn(testTracking);
        when(streakRepository.findByUserAndHabit(testUser, testHabit)).thenReturn(Optional.empty());
        when(streakRepository.save(any(Streak.class))).thenReturn(testStreak);

        // When
        var result = habitTrackingService.trackHabit(testUser, habitId, request);

        // Then
        assertNotNull(result);
        verify(habitRepository).findByHabitIdAndUser(habitId, testUser);
        verify(habitTrackingRepository).findByHabitAndDate(testHabit, testDate);
        verify(habitTrackingRepository).save(any(HabitTracking.class));
        verify(streakRepository).save(any(Streak.class));
    }

    @Test
    void trackHabit_UpdateExistingTracking_Success() {
        // Given
        TrackHabitRequest request = new TrackHabitRequest(testDate, TrackingStatus.MISSED);
        HabitTracking existingTracking = new HabitTracking(testHabit, testDate, TrackingStatus.COMPLETED);
        
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));
        when(habitTrackingRepository.findByHabitAndDate(testHabit, testDate)).thenReturn(Optional.of(existingTracking));
        when(habitTrackingRepository.save(existingTracking)).thenReturn(existingTracking);
        when(streakRepository.findByUserAndHabit(testUser, testHabit)).thenReturn(Optional.of(testStreak));
        when(streakRepository.save(testStreak)).thenReturn(testStreak);

        // When
        var result = habitTrackingService.trackHabit(testUser, habitId, request);

        // Then
        assertNotNull(result);
        assertEquals(TrackingStatus.MISSED, existingTracking.getStatus());
        verify(habitTrackingRepository).save(existingTracking);
        verify(streakRepository).save(testStreak);
    }

    @Test
    void trackHabit_HabitNotFound_ThrowsException() {
        // Given
        TrackHabitRequest request = new TrackHabitRequest(testDate, TrackingStatus.COMPLETED);
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, 
                    () -> habitTrackingService.trackHabit(testUser, habitId, request));
        
        verify(habitRepository).findByHabitIdAndUser(habitId, testUser);
        verify(habitTrackingRepository, never()).save(any(HabitTracking.class));
    }

    @Test
    void getCurrentStreak_WithExistingStreak_ReturnsStreak() {
        // Given
        testStreak.setCurrentStreak(5);
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));
        when(streakRepository.findByUserAndHabit(testUser, testHabit)).thenReturn(Optional.of(testStreak));

        // When
        int result = habitTrackingService.getCurrentStreak(testUser, habitId);

        // Then
        assertEquals(5, result);
        verify(streakRepository).findByUserAndHabit(testUser, testHabit);
    }

    @Test
    void getCurrentStreak_WithoutExistingStreak_ReturnsZero() {
        // Given
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));
        when(streakRepository.findByUserAndHabit(testUser, testHabit)).thenReturn(Optional.empty());

        // When
        int result = habitTrackingService.getCurrentStreak(testUser, habitId);

        // Then
        assertEquals(0, result);
        verify(streakRepository).findByUserAndHabit(testUser, testHabit);
    }

    @Test
    void getLongestStreak_WithExistingStreak_ReturnsStreak() {
        // Given
        testStreak.setLongestStreak(10);
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));
        when(streakRepository.findByUserAndHabit(testUser, testHabit)).thenReturn(Optional.of(testStreak));

        // When
        int result = habitTrackingService.getLongestStreak(testUser, habitId);

        // Then
        assertEquals(10, result);
        verify(streakRepository).findByUserAndHabit(testUser, testHabit);
    }

    @Test
    void countMissedDays_ReturnsCorrectCount() {
        // Given
        LocalDate fromDate = testDate.minusDays(7);
        LocalDate toDate = testDate;
        
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));
        when(habitTrackingRepository.countByHabitAndStatusAndDateRange(
                eq(testHabit), eq(TrackingStatus.MISSED), eq(fromDate), eq(toDate))).thenReturn(3L);
        when(habitTrackingRepository.findByHabitAndDateRange(testHabit, fromDate, toDate))
                .thenReturn(java.util.List.of(testTracking));

        // When
        long result = habitTrackingService.countMissedDays(testUser, habitId, fromDate, toDate);

        // Then
        assertTrue(result >= 3); // At least 3 explicitly missed days
        verify(habitTrackingRepository).countByHabitAndStatusAndDateRange(
                eq(testHabit), eq(TrackingStatus.MISSED), eq(fromDate), eq(toDate));
    }
}
