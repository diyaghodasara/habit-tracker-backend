package com.example.habittracker.service;

import com.example.habittracker.dto.SignupRequest;
import com.example.habittracker.dto.UserDto;
import com.example.habittracker.entity.User;
import com.example.habittracker.exception.DuplicateResourceException;
import com.example.habittracker.exception.ResourceNotFoundException;
import com.example.habittracker.mapper.UserMapper;
import com.example.habittracker.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Service for user-related operations including authentication and OAuth2 linking.
 */
@Service
@Transactional
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserMapper userMapper, 
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Create a new user with email and password
     */
    public UserDto createUser(SignupRequest signupRequest) {
        String email = signupRequest.getEmail().toLowerCase();
        
        // Check if user already exists
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("User", "email", email);
        }

        // Create new user
        String hashedPassword = passwordEncoder.encode(signupRequest.getPassword());
        User user = new User(signupRequest.getName(), email, hashedPassword);
        
        User savedUser = userRepository.save(user);
        logger.info("Created new user with email: {}", email);

        return userMapper.toDto(savedUser);
    }

    /**
     * Find user by email
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase());
    }

    /**
     * Find user by ID
     */
    @Transactional(readOnly = true)
    public User findById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    /**
     * Find or create OAuth2 user
     * Links Google account by googleId, falls back to email matching if user exists
     */
    public User findOrCreateOAuth2User(String googleId, String email, String name) {
        String normalizedEmail = email.toLowerCase();
        
        // First, try to find by Google ID
        Optional<User> existingUser = userRepository.findByGoogleId(googleId);
        if (existingUser.isPresent()) {
            logger.info("Found existing OAuth2 user by Google ID: {}", email);
            return existingUser.get();
        }

        // If not found by Google ID, try to find by email and link the Google account
        Optional<User> userByEmail = userRepository.findByEmail(normalizedEmail);
        if (userByEmail.isPresent()) {
            User user = userByEmail.get();
            // Link Google account to existing user
            user.setGoogleId(googleId);
            if (user.getName() == null || user.getName().isEmpty()) {
                user.setName(name);
            }
            User savedUser = userRepository.save(user);
            logger.info("Linked Google account to existing user: {}", email);
            return savedUser;
        }

        // Create new OAuth2 user
        User newUser = new User(name, normalizedEmail, googleId, null); // No password for OAuth2 users
        User savedUser = userRepository.save(newUser);
        logger.info("Created new OAuth2 user: {}", email);
        return savedUser;
    }

    /**
     * Update user information
     */
    public UserDto updateUser(UUID userId, String name, String email) {
        User user = findById(userId);
        
        if (name != null && !name.trim().isEmpty()) {
            user.setName(name.trim());
        }
        
        if (email != null && !email.trim().isEmpty()) {
            String normalizedEmail = email.toLowerCase().trim();
            if (!normalizedEmail.equals(user.getEmail())) {
                // Check if new email is already taken
                if (userRepository.existsByEmail(normalizedEmail)) {
                    throw new DuplicateResourceException("User", "email", normalizedEmail);
                }
                user.setEmail(normalizedEmail);
            }
        }
        
        User savedUser = userRepository.save(user);
        logger.info("Updated user: {}", userId);
        
        return userMapper.toDto(savedUser);
    }

    /**
     * Delete user account
     */
    public void deleteUser(UUID userId) {
        User user = findById(userId);
        userRepository.delete(user);
        logger.info("Deleted user: {}", userId);
    }

    /**
     * Check if user exists by email
     */
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email.toLowerCase());
    }

    /**
     * Get user DTO by ID
     */
    @Transactional(readOnly = true)
    public UserDto getUserDto(UUID userId) {
        User user = findById(userId);
        return userMapper.toDto(user);
    }
}
