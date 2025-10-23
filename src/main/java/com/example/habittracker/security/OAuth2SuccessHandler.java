package com.example.habittracker.security;

import com.example.habittracker.dto.AuthResponse;
import com.example.habittracker.dto.UserDto;
import com.example.habittracker.entity.User;
import com.example.habittracker.mapper.UserMapper;
import com.example.habittracker.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * OAuth2 success handler for Google authentication.
 * Handles successful OAuth2 authentication and creates/links user accounts.
 */
@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2SuccessHandler.class);

    private final UserService userService;
    private final UserMapper userMapper;
    private final JwtProvider jwtProvider;
    private final ObjectMapper objectMapper;

    public OAuth2SuccessHandler(UserService userService, UserMapper userMapper, 
                               JwtProvider jwtProvider, ObjectMapper objectMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.jwtProvider = jwtProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) throws IOException, ServletException {
        try {
            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
            
            // Extract user information from OAuth2 user
            String googleId = oauth2User.getAttribute("sub");
            String email = oauth2User.getAttribute("email");
            String name = oauth2User.getAttribute("name");

            logger.info("OAuth2 authentication successful for user: {} ({})", email, googleId);

            // Find or create user
            User user = userService.findOrCreateOAuth2User(googleId, email, name);
            
            // Create authentication response
            UserDto userDto = userMapper.toDto(user);
            String accessToken = jwtProvider.generateAccessToken(authentication);
            String refreshToken = jwtProvider.generateRefreshToken(authentication);
            
            AuthResponse authResponse = new AuthResponse(accessToken, refreshToken, userDto);

            // Write response as JSON
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(response.getWriter(), authResponse);

            logger.info("OAuth2 user authenticated successfully: {}", email);

        } catch (Exception e) {
            logger.error("Error processing OAuth2 authentication success", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Authentication failed\"}");
        }
    }
}
