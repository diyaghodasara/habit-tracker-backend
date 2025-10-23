package com.example.habittracker.mapper;

import com.example.habittracker.dto.StreakDto;
import com.example.habittracker.entity.Streak;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for Streak entity and DTOs.
 * Handles conversion between Streak entity and StreakDto.
 */
@Mapper(componentModel = "spring")
public interface StreakMapper {

    /**
     * Convert Streak entity to StreakDto.
     * Maps habitId from the nested habit entity.
     */
    @Mapping(target = "habitId", source = "habit.habitId")
    StreakDto toDto(Streak streak);

    /**
     * Convert StreakDto to Streak entity.
     * Note: This mapping excludes user and habit relationships for security.
     */
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "habit", ignore = true)
    @Mapping(target = "currentStreakValue", ignore = true)
    Streak toEntity(StreakDto streakDto);
}
