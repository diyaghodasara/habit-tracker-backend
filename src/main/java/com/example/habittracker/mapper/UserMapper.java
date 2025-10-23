package com.example.habittracker.mapper;

import com.example.habittracker.dto.UserDto;
import com.example.habittracker.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

/**
 * MapStruct mapper for User entity and DTOs.
 * Handles conversion between User entity and UserDto.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    /**
     * Convert User entity to UserDto.
     * Maps the isOAuth2User field based on whether googleId is present.
     */
    @Mapping(target = "isOAuth2User", source = "user", qualifiedByName = "mapIsOAuth2User")
    UserDto toDto(User user);

    /**
     * Convert UserDto to User entity.
     * Note: This mapping excludes password hash and Google ID for security.
     */
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "googleId", ignore = true)
    @Mapping(target = "habits", ignore = true)
    @Mapping(target = "streaks", ignore = true)
    User toEntity(UserDto userDto);

    /**
     * Named method to determine if user is OAuth2 user based on googleId presence.
     */
    @Named("mapIsOAuth2User")
    default Boolean mapIsOAuth2User(User user) {
        return user != null && user.getGoogleId() != null && !user.getGoogleId().isEmpty();
    }
}
