package com.example.habittracker.dto;

import com.example.habittracker.annotation.Encrypted;
import com.example.habittracker.serializer.EncryptedStringDeserializer;
import com.example.habittracker.serializer.EncryptedStringSerializer;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * DTO for User entity responses.
 * Excludes sensitive information like password hash.
 */
@Schema(description = "User information")
public class UserDto {

    @Schema(description = "Unique user identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID userId;

    @Schema(description = "User's full name (encrypted)", example = "encrypted_name_data")
    @Encrypted
    @JsonSerialize(using = EncryptedStringSerializer.class)
    @JsonDeserialize(using = EncryptedStringDeserializer.class)
    private String name;

    @Schema(description = "User's email address (encrypted)", example = "encrypted_email_data")
    @Encrypted
    @JsonSerialize(using = EncryptedStringSerializer.class)
    @JsonDeserialize(using = EncryptedStringDeserializer.class)
    private String email;

    @Schema(description = "Whether user has OAuth2 authentication", example = "false")
    private Boolean isOAuth2User;

    @Schema(description = "User creation timestamp", example = "2023-12-01T10:00:00Z")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime createdAt;

    @Schema(description = "User last update timestamp", example = "2023-12-01T10:00:00Z")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime updatedAt;

    // Default constructor
    public UserDto() {}

    // Constructor with all fields
    public UserDto(UUID userId, String name, String email, Boolean isOAuth2User, 
                   OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.isOAuth2User = isOAuth2User;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Boolean getIsOAuth2User() {
        return isOAuth2User;
    }

    public void setIsOAuth2User(Boolean isOAuth2User) {
        this.isOAuth2User = isOAuth2User;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "UserDto{" +
                "userId=" + userId +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", isOAuth2User=" + isOAuth2User +
                ", createdAt=" + createdAt +
                '}';
    }
}
