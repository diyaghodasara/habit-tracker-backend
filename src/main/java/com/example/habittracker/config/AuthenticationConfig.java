package com.example.habittracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

/**
 * Authentication configuration for the Habit Tracker application.
 * Provides AuthenticationManager bean for service layer authentication.
 */
@Configuration
public class AuthenticationConfig {

    /**
     * Provides AuthenticationManager bean for authentication operations.
     * Required by AuthService for user login authentication.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
