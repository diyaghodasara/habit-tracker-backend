package com.example.habittracker.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Secure DTO for User entity responses with PII protection.
 * Masks sensitive information like names and emails.
 */
@Schema(description = "Secure user information with PII protection")
public class SecureUserDto {

    @Schema(description = "Unique user identifier", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID userId;

    @Schema(description = "User's masked name", example = "J*** D***")
    private String maskedName;

    @Schema(description = "User's masked email", example = "j***@example.com")
    private String maskedEmail;

    @Schema(description = "Whether user has OAuth2 authentication", example = "false")
    private Boolean isOAuth2User;

    @Schema(description = "User creation timestamp", example = "2023-12-01T10:00:00Z")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime createdAt;

    @Schema(description = "User last update timestamp", example = "2023-12-01T10:00:00Z")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime updatedAt;

    // Default constructor
    public SecureUserDto() {}

    // Constructor with all fields
    public SecureUserDto(UUID userId, String maskedName, String maskedEmail, Boolean isOAuth2User, 
                        OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.userId = userId;
        this.maskedName = maskedName;
        this.maskedEmail = maskedEmail;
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

    public String getMaskedName() {
        return maskedName;
    }

    public void setMaskedName(String maskedName) {
        this.maskedName = maskedName;
    }

    public String getMaskedEmail() {
        return maskedEmail;
    }

    public void setMaskedEmail(String maskedEmail) {
        this.maskedEmail = maskedEmail;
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
        return "SecureUserDto{" +
                "userId=" + userId +
                ", maskedName='" + maskedName + '\'' +
                ", maskedEmail='" + maskedEmail + '\'' +
                ", isOAuth2User=" + isOAuth2User +
                ", createdAt=" + createdAt +
                '}';
    }
}
