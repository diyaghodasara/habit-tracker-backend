package com.example.habittracker.test;

import com.example.habittracker.HabitTrackerApplication;
import com.example.habittracker.dto.LoginRequest;
import com.example.habittracker.dto.SignupRequest;
import com.example.habittracker.entity.User;
import com.example.habittracker.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test for authentication endpoints.
 */
@SpringBootTest(classes = HabitTrackerApplication.class)
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void signup_Success() throws Exception {
        // Given
        SignupRequest signupRequest = new SignupRequest(
                "John Doe", 
                "john@example.com", 
                "SecurePassword123!"
        );

        // When & Then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.user.email").value("john@example.com"))
                .andExpect(jsonPath("$.user.name").value("John Doe"));

        // Verify user was created in database
        Optional<User> savedUser = userRepository.findByEmail("john@example.com");
        assertTrue(savedUser.isPresent());
        assertTrue(passwordEncoder.matches("SecurePassword123!", savedUser.get().getPasswordHash()));
    }

    @Test
    void signup_DuplicateEmail_BadRequest() throws Exception {
        // Given - Create existing user
        User existingUser = new User("Existing User", "john@example.com", 
                passwordEncoder.encode("Password123!"));
        userRepository.save(existingUser);

        SignupRequest signupRequest = new SignupRequest(
                "John Doe", 
                "john@example.com", 
                "SecurePassword123!"
        );

        // When & Then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    void signup_InvalidEmail_BadRequest() throws Exception {
        // Given
        SignupRequest signupRequest = new SignupRequest(
                "John Doe", 
                "invalid-email", 
                "SecurePassword123!"
        );

        // When & Then
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    void login_Success() throws Exception {
        // Given - Create user
        User user = new User("John Doe", "john@example.com", 
                passwordEncoder.encode("SecurePassword123!"));
        userRepository.save(user);

        LoginRequest loginRequest = new LoginRequest(
                "john@example.com", 
                "SecurePassword123!"
        );

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.user.email").value("john@example.com"));
    }

    @Test
    void login_InvalidCredentials_BadRequest() throws Exception {
        // Given
        LoginRequest loginRequest = new LoginRequest(
                "john@example.com", 
                "WrongPassword"
        );

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void login_NonExistentUser_BadRequest() throws Exception {
        // Given
        LoginRequest loginRequest = new LoginRequest(
                "nonexistent@example.com", 
                "SecurePassword123!"
        );

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }
}
