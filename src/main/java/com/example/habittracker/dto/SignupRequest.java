package com.example.habittracker.dto;

import com.example.habittracker.annotation.Encrypted;
import com.example.habittracker.serializer.EncryptedStringDeserializer;
import com.example.habittracker.serializer.EncryptedStringSerializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for user signup requests.
 */
@Schema(description = "User signup request")
public class SignupRequest {

    @Schema(description = "User's full name (encrypted)", example = "encrypted_name_data", required = true)
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 255, message = "Name must be between 2 and 255 characters")
    @Encrypted
    @JsonSerialize(using = EncryptedStringSerializer.class)
    @JsonDeserialize(using = EncryptedStringDeserializer.class)
    private String name;

    @Schema(description = "User's email address (encrypted)", example = "encrypted_email_data", required = true)
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 320, message = "Email must not exceed 320 characters")
    @Encrypted
    @JsonSerialize(using = EncryptedStringSerializer.class)
    @JsonDeserialize(using = EncryptedStringDeserializer.class)
    private String email;

    @Schema(description = "User's password (encrypted)", example = "encrypted_password_data", required = true)
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    @Encrypted
    @JsonSerialize(using = EncryptedStringSerializer.class)
    @JsonDeserialize(using = EncryptedStringDeserializer.class)
    private String password;

    // Default constructor
    public SignupRequest() {}

    // Constructor with all fields
    public SignupRequest(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Getters and Setters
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "SignupRequest{" +
                "name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", password='[PROTECTED]'" +
                '}';
    }
}
