package com.example.habittracker.service;

import com.example.habittracker.dto.CreateHabitRequest;
import com.example.habittracker.dto.HabitDto;
import com.example.habittracker.dto.UpdateHabitRequest;
import com.example.habittracker.entity.Habit;
import com.example.habittracker.entity.User;
import com.example.habittracker.exception.ForbiddenOperationException;
import com.example.habittracker.exception.ResourceNotFoundException;
import com.example.habittracker.mapper.HabitMapper;
import com.example.habittracker.repository.HabitRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for habit-related operations including CRUD operations and business rules.
 */
@Service
@Transactional
public class HabitService {

    private static final Logger logger = LoggerFactory.getLogger(HabitService.class);

    private final HabitRepository habitRepository;
    private final HabitMapper habitMapper;

    @Value("${app.habit.unique-title-per-user:true}")
    private boolean enforceUniqueTitlePerUser;

    public HabitService(HabitRepository habitRepository, HabitMapper habitMapper) {
        this.habitRepository = habitRepository;
        this.habitMapper = habitMapper;
    }

    /**
     * Create a new habit for the current user
     */
    public HabitDto createHabit(User user, CreateHabitRequest request) {
        // Check for unique title constraint if enabled
        if (enforceUniqueTitlePerUser && habitRepository.existsByTitleAndUser(request.getTitle(), user)) {
            throw new ResourceNotFoundException("Habit with title '" + request.getTitle() + "' already exists");
        }

        // Create new habit
        Habit habit = new Habit(user, request.getTitle(), request.getDescription());
        Habit savedHabit = habitRepository.save(habit);

        logger.info("Created habit '{}' for user: {}", request.getTitle(), user.getEmail());
        return habitMapper.toDto(savedHabit);
    }

    /**
     * Get all habits for a user with pagination
     */
    @Transactional(readOnly = true)
    public Page<HabitDto> getUserHabits(User user, Pageable pageable) {
        Page<Habit> habits = habitRepository.findByUser(user, pageable);
        return habits.map(habitMapper::toDto);
    }

    /**
     * Get active habits for a user
     */
    @Transactional(readOnly = true)
    public List<HabitDto> getActiveUserHabits(User user) {
        List<Habit> habits = habitRepository.findByUserAndIsActiveTrue(user);
        return habits.stream()
                .map(habitMapper::toDto)
                .toList();
    }

    /**
     * Get habit by ID (with ownership check)
     */
    @Transactional(readOnly = true)
    public HabitDto getHabit(User user, UUID habitId) {
        Habit habit = habitRepository.findByHabitIdAndUser(habitId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Habit", "id", habitId));
        
        return habitMapper.toDto(habit);
    }

    /**
     * Update habit (with ownership check)
     */
    public HabitDto updateHabit(User user, UUID habitId, UpdateHabitRequest request) {
        Habit habit = habitRepository.findByHabitIdAndUser(habitId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Habit", "id", habitId));

        // Update fields if provided
        if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
            // Check for unique title constraint if enabled
            if (enforceUniqueTitlePerUser && !request.getTitle().equals(habit.getTitle()) 
                && habitRepository.existsByTitleAndUser(request.getTitle(), user)) {
                throw new ResourceNotFoundException("Habit with title '" + request.getTitle() + "' already exists");
            }
            habit.setTitle(request.getTitle().trim());
        }

        if (request.getDescription() != null) {
            habit.setDescription(request.getDescription());
        }

        if (request.getIsActive() != null) {
            habit.setIsActive(request.getIsActive());
        }

        Habit savedHabit = habitRepository.save(habit);
        logger.info("Updated habit '{}' for user: {}", habit.getTitle(), user.getEmail());
        
        return habitMapper.toDto(savedHabit);
    }

    /**
     * Delete habit (with ownership and deletion rules check)
     */
    public void deleteHabit(User user, UUID habitId) {
        Habit habit = habitRepository.findByHabitIdAndUser(habitId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Habit", "id", habitId));

        // Check if habit can be deleted based on locking rules
        if (!habit.canBeDeleted()) {
            throw new ForbiddenOperationException(
                "Habit cannot be deleted. Locked habits can only be deleted on the first day of the month.");
        }

        habitRepository.delete(habit);
        logger.info("Deleted habit '{}' for user: {}", habit.getTitle(), user.getEmail());
    }

    /**
     * Get habit entity by ID (for internal use)
     */
    @Transactional(readOnly = true)
    public Habit getHabitEntity(UUID habitId) {
        return habitRepository.findById(habitId)
                .orElseThrow(() -> new ResourceNotFoundException("Habit", "id", habitId));
    }

    /**
     * Get habit entity by ID with user check (for internal use)
     */
    @Transactional(readOnly = true)
    public Habit getHabitEntity(User user, UUID habitId) {
        return habitRepository.findByHabitIdAndUser(habitId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Habit", "id", habitId));
    }

    /**
     * Lock habit (prevents deletion except on 1st of month)
     */
    public void lockHabit(User user, UUID habitId) {
        Habit habit = habitRepository.findByHabitIdAndUser(habitId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Habit", "id", habitId));
        
        habit.lock();
        habitRepository.save(habit);
        logger.info("Locked habit '{}' for user: {}", habit.getTitle(), user.getEmail());
    }

    /**
     * Unlock habit (allows deletion anytime)
     */
    public void unlockHabit(User user, UUID habitId) {
        Habit habit = habitRepository.findByHabitIdAndUser(habitId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Habit", "id", habitId));
        
        habit.unlock();
        habitRepository.save(habit);
        logger.info("Unlocked habit '{}' for user: {}", habit.getTitle(), user.getEmail());
    }

    /**
     * Get total habit count for user
     */
    @Transactional(readOnly = true)
    public long getTotalHabitCount(User user) {
        return habitRepository.countByUser(user);
    }

    /**
     * Get active habit count for user
     */
    @Transactional(readOnly = true)
    public long getActiveHabitCount(User user) {
        return habitRepository.countByUserAndIsActiveTrue(user);
    }

    /**
     * Scheduled task to lock habits after allowed deletion window
     * Runs daily at midnight to lock habits that were created more than 24 hours ago
     * 
     * PRODUCTION NOTE: Enable this scheduled task in production by adding:
     * @EnableScheduling to the main application class
     */
    @Scheduled(cron = "0 0 0 * * *") // Run daily at midnight
    public void lockHabitsScheduled() {
        try {
            List<Habit> unlockedHabits = habitRepository.findAll().stream()
                    .filter(habit -> !habit.getIsLocked())
                    .filter(habit -> habit.getCreatedAt().isBefore(OffsetDateTime.now().minusHours(24)))
                    .toList();

            for (Habit habit : unlockedHabits) {
                habit.lock();
                habitRepository.save(habit);
                logger.info("Auto-locked habit '{}' for user: {}", 
                           habit.getTitle(), habit.getUser().getEmail());
            }

            if (!unlockedHabits.isEmpty()) {
                logger.info("Auto-locked {} habits", unlockedHabits.size());
            }
        } catch (Exception e) {
            logger.error("Error in scheduled habit locking task", e);
        }
    }
}
