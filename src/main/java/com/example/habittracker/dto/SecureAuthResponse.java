package com.example.habittracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Secure DTO for authentication responses with PII protection.
 * Uses SecureUserDto instead of UserDto to protect sensitive information.
 */
@Schema(description = "Secure authentication response with PII protection")
public class SecureAuthResponse {

    @Schema(description = "JWT access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String accessToken;

    @Schema(description = "JWT refresh token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String refreshToken;

    @Schema(description = "Secure user information with masked PII")
    private SecureUserDto user;

    @Schema(description = "Token type", example = "Bearer")
    private String tokenType = "Bearer";

    // Default constructor
    public SecureAuthResponse() {}

    // Constructor with tokens and user
    public SecureAuthResponse(String accessToken, String refreshToken, SecureUserDto user) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.user = user;
    }

    // Constructor with all fields
    public SecureAuthResponse(String accessToken, String refreshToken, SecureUserDto user, String tokenType) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.user = user;
        this.tokenType = tokenType;
    }

    // Getters and Setters
    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public SecureUserDto getUser() {
        return user;
    }

    public void setUser(SecureUserDto user) {
        this.user = user;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    @Override
    public String toString() {
        return "SecureAuthResponse{" +
                "accessToken='[PROTECTED]'" +
                ", refreshToken='[PROTECTED]'" +
                ", user=" + user +
                ", tokenType='" + tokenType + '\'' +
                '}';
    }
}
