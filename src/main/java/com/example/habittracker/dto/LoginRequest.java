package com.example.habittracker.dto;

import com.example.habittracker.annotation.Encrypted;
import com.example.habittracker.serializer.EncryptedStringDeserializer;
import com.example.habittracker.serializer.EncryptedStringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO for user login requests.
 */
@Schema(description = "User login request")
public class LoginRequest {

    @Schema(description = "User's email address (encrypted)", example = "encrypted_email_data", required = true)
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Encrypted
    @JsonSerialize(using = EncryptedStringSerializer.class)
    @JsonDeserialize(using = EncryptedStringDeserializer.class)
    private String email;

    @Schema(description = "User's password (encrypted)", example = "encrypted_password_data", required = true)
    @NotBlank(message = "Password is required")
    @Encrypted
    @JsonSerialize(using = EncryptedStringSerializer.class)
    @JsonDeserialize(using = EncryptedStringDeserializer.class)
    private String password;

    // Default constructor
    public LoginRequest() {}

    // Constructor with all fields
    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "LoginRequest{" +
                "email='" + email + '\'' +
                ", password='[PROTECTED]'" +
                '}';
    }
}
