package com.example.habittracker.service;

import com.example.habittracker.dto.AuthResponse;
import com.example.habittracker.dto.LoginRequest;
import com.example.habittracker.dto.SignupRequest;
import com.example.habittracker.dto.UserDto;
import com.example.habittracker.entity.User;
import com.example.habittracker.exception.BadRequestException;
import com.example.habittracker.exception.ResourceNotFoundException;
import com.example.habittracker.mapper.UserMapper;
import com.example.habittracker.security.JwtProvider;
import com.example.habittracker.security.RefreshTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for authentication operations including login, signup, and token management.
 */
@Service
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserService userService;
    private final UserMapper userMapper;
    private final JwtProvider jwtProvider;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserService userService, UserMapper userMapper, JwtProvider jwtProvider,
                      RefreshTokenService refreshTokenService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.jwtProvider = jwtProvider;
        this.refreshTokenService = refreshTokenService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Register a new user and return authentication response
     */
    public AuthResponse signup(SignupRequest signupRequest) {
        // Create user
        UserDto userDto = userService.createUser(signupRequest);
        
        // Authenticate the new user
        Authentication authentication = authenticateUser(signupRequest.getEmail(), signupRequest.getPassword());
        
        // Generate tokens
        String accessToken = jwtProvider.generateAccessToken(authentication);
        String refreshToken = jwtProvider.generateRefreshToken(authentication);
        
        logger.info("User signed up successfully: {}", signupRequest.getEmail());
        
        return new AuthResponse(accessToken, refreshToken, userDto);
    }

    /**
     * Authenticate user and return authentication response
     */
    public AuthResponse login(LoginRequest loginRequest) {
        // Authenticate user
        Authentication authentication = authenticateUser(loginRequest.getEmail(), loginRequest.getPassword());
        
        // Get user details
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userDetails.getUsername()));
        
        UserDto userDto = userMapper.toDto(user);
        
        // Generate tokens
        String accessToken = jwtProvider.generateAccessToken(authentication);
        String refreshToken = jwtProvider.generateRefreshToken(authentication);
        
        logger.info("User logged in successfully: {}", loginRequest.getEmail());
        
        return new AuthResponse(accessToken, refreshToken, userDto);
    }

    /**
     * Refresh access token using refresh token
     */
    public AuthResponse refreshToken(String refreshToken) {
        // Validate refresh token
        if (!jwtProvider.validateToken(refreshToken) || !jwtProvider.isRefreshToken(refreshToken)) {
            throw new BadRequestException("Invalid refresh token");
        }

        // Check if token is revoked
        String jti = jwtProvider.getJtiFromToken(refreshToken);
        if (refreshTokenService.isTokenRevoked(jti)) {
            throw new BadRequestException("Refresh token has been revoked");
        }

        // Get user from token
        String email = jwtProvider.getUsernameFromToken(refreshToken);
        User user = userService.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        UserDto userDto = userMapper.toDto(user);

        // Create new authentication
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getEmail(), null, null);

        // Generate new access token
        String newAccessToken = jwtProvider.generateAccessToken(authentication);

        logger.info("Access token refreshed for user: {}", email);

        return new AuthResponse(newAccessToken, refreshToken, userDto);
    }

    /**
     * Logout user by revoking refresh token
     */
    public void logout(String refreshToken) {
        if (refreshToken != null && jwtProvider.validateToken(refreshToken)) {
            String jti = jwtProvider.getJtiFromToken(refreshToken);
            if (jti != null) {
                refreshTokenService.revokeToken(jti);
                logger.info("User logged out successfully");
            }
        }
    }

    /**
     * Get current authenticated user
     */
    @Transactional(readOnly = true)
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadRequestException("No authenticated user found");
        }

        String email = authentication.getName();
        return userService.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    /**
     * Authenticate user with email and password
     */
    private Authentication authenticateUser(String email, String password) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password));
            return authentication;
        } catch (AuthenticationException e) {
            logger.warn("Authentication failed for user: {}", email);
            throw new BadRequestException("Invalid email or password");
        }
    }
}
