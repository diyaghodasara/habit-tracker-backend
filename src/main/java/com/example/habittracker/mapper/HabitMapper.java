package com.example.habittracker.mapper;

import com.example.habittracker.dto.HabitDto;
import com.example.habittracker.entity.Habit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for Habit entity and DTOs.
 * Handles conversion between Habit entity and HabitDto.
 */
@Mapper(componentModel = "spring")
public interface HabitMapper {

    /**
     * Convert Habit entity to HabitDto.
     */
    HabitDto toDto(Habit habit);

    /**
     * Convert HabitDto to Habit entity.
     * Note: This mapping excludes user and relationships for security.
     */
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "trackingRecords", ignore = true)
    @Mapping(target = "streaks", ignore = true)
    Habit toEntity(HabitDto habitDto);
}
