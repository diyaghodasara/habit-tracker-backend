package com.example.habittracker.test;

import com.example.habittracker.dto.CreateHabitRequest;
import com.example.habittracker.dto.UpdateHabitRequest;
import com.example.habittracker.entity.Habit;
import com.example.habittracker.entity.User;
import com.example.habittracker.exception.ForbiddenOperationException;
import com.example.habittracker.exception.ResourceNotFoundException;
import com.example.habittracker.mapper.HabitMapper;
import com.example.habittracker.repository.HabitRepository;
import com.example.habittracker.service.HabitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for HabitService.
 */
@ExtendWith(MockitoExtension.class)
class HabitServiceTest {

    @Mock
    private HabitRepository habitRepository;

    @Mock
    private HabitMapper habitMapper;

    @InjectMocks
    private HabitService habitService;

    private User testUser;
    private Habit testHabit;
    private UUID habitId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        habitId = UUID.randomUUID();

        testUser = new User("John Doe", "john@example.com", "hashedPassword");
        testUser.setUserId(userId);

        testHabit = new Habit(testUser, "Test Habit", "Test Description");
        testHabit.setHabitId(habitId);
        testHabit.setCreatedAt(OffsetDateTime.now());

        // Set default configuration
        ReflectionTestUtils.setField(habitService, "enforceUniqueTitlePerUser", true);
    }

    @Test
    void createHabit_Success() {
        // Given
        CreateHabitRequest request = new CreateHabitRequest("New Habit", "New Description");
        when(habitRepository.existsByTitleAndUser(request.getTitle(), testUser)).thenReturn(false);
        when(habitRepository.save(any(Habit.class))).thenReturn(testHabit);

        // When
        var result = habitService.createHabit(testUser, request);

        // Then
        assertNotNull(result);
        verify(habitRepository).existsByTitleAndUser(request.getTitle(), testUser);
        verify(habitRepository).save(any(Habit.class));
        verify(habitMapper).toDto(testHabit);
    }

    @Test
    void createHabit_DuplicateTitle_ThrowsException() {
        // Given
        CreateHabitRequest request = new CreateHabitRequest("Existing Habit", "Description");
        when(habitRepository.existsByTitleAndUser(request.getTitle(), testUser)).thenReturn(true);

        // When & Then
        assertThrows(ResourceNotFoundException.class, 
                    () -> habitService.createHabit(testUser, request));
        
        verify(habitRepository).existsByTitleAndUser(request.getTitle(), testUser);
        verify(habitRepository, never()).save(any(Habit.class));
    }

    @Test
    void getHabit_Success() {
        // Given
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));

        // When
        var result = habitService.getHabit(testUser, habitId);

        // Then
        assertNotNull(result);
        verify(habitRepository).findByHabitIdAndUser(habitId, testUser);
        verify(habitMapper).toDto(testHabit);
    }

    @Test
    void getHabit_NotFound_ThrowsException() {
        // Given
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, 
                    () -> habitService.getHabit(testUser, habitId));
        
        verify(habitRepository).findByHabitIdAndUser(habitId, testUser);
    }

    @Test
    void updateHabit_Success() {
        // Given
        UpdateHabitRequest request = new UpdateHabitRequest("Updated Title", "Updated Description", true);
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));
        when(habitRepository.existsByTitleAndUser(request.getTitle(), testUser)).thenReturn(false);
        when(habitRepository.save(testHabit)).thenReturn(testHabit);

        // When
        var result = habitService.updateHabit(testUser, habitId, request);

        // Then
        assertNotNull(result);
        verify(habitRepository).findByHabitIdAndUser(habitId, testUser);
        verify(habitRepository).save(testHabit);
        verify(habitMapper).toDto(testHabit);
    }

    @Test
    void deleteHabit_Unlocked_Success() {
        // Given
        testHabit.setIsLocked(false);
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));

        // When
        habitService.deleteHabit(testUser, habitId);

        // Then
        verify(habitRepository).findByHabitIdAndUser(habitId, testUser);
        verify(habitRepository).delete(testHabit);
    }

    @Test
    void deleteHabit_LockedOnFirstDay_Success() {
        // Given
        testHabit.setIsLocked(true);
        testHabit.setCreatedAt(OffsetDateTime.now().minusDays(2)); // Created 2 days ago
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));

        // When
        habitService.deleteHabit(testUser, habitId);

        // Then
        verify(habitRepository).findByHabitIdAndUser(habitId, testUser);
        verify(habitRepository).delete(testHabit);
    }

    @Test
    void deleteHabit_LockedNotFirstDay_ThrowsException() {
        // Given
        testHabit.setIsLocked(true);
        testHabit.setCreatedAt(OffsetDateTime.now().minusDays(15)); // Created 15 days ago
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));

        // When & Then
        assertThrows(ForbiddenOperationException.class, 
                    () -> habitService.deleteHabit(testUser, habitId));
        
        verify(habitRepository).findByHabitIdAndUser(habitId, testUser);
        verify(habitRepository, never()).delete(any(Habit.class));
    }

    @Test
    void lockHabit_Success() {
        // Given
        testHabit.setIsLocked(false);
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));
        when(habitRepository.save(testHabit)).thenReturn(testHabit);

        // When
        habitService.lockHabit(testUser, habitId);

        // Then
        assertTrue(testHabit.getIsLocked());
        verify(habitRepository).findByHabitIdAndUser(habitId, testUser);
        verify(habitRepository).save(testHabit);
    }

    @Test
    void unlockHabit_Success() {
        // Given
        testHabit.setIsLocked(true);
        when(habitRepository.findByHabitIdAndUser(habitId, testUser)).thenReturn(Optional.of(testHabit));
        when(habitRepository.save(testHabit)).thenReturn(testHabit);

        // When
        habitService.unlockHabit(testUser, habitId);

        // Then
        assertFalse(testHabit.getIsLocked());
        verify(habitRepository).findByHabitIdAndUser(habitId, testUser);
        verify(habitRepository).save(testHabit);
    }
}
