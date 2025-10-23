package com.example.habittracker.mapper;

import com.example.habittracker.dto.HabitTrackingDto;
import com.example.habittracker.entity.HabitTracking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for HabitTracking entity and DTOs.
 * Handles conversion between HabitTracking entity and HabitTrackingDto.
 */
@Mapper(componentModel = "spring")
public interface HabitTrackingMapper {

    /**
     * Convert HabitTracking entity to HabitTrackingDto.
     * Maps habitId from the nested habit entity.
     */
    @Mapping(target = "habitId", source = "habit.habitId")
    HabitTrackingDto toDto(HabitTracking habitTracking);

    /**
     * Convert HabitTrackingDto to HabitTracking entity.
     * Note: This mapping excludes habit relationship for security.
     */
    @Mapping(target = "habit", ignore = true)
    HabitTracking toEntity(HabitTrackingDto habitTrackingDto);
}
