package com.example.habittracker.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Configuration class for loading environment variables from .env file.
 * This is only active in development profile to avoid conflicts in production.
 */
@Configuration
@Profile("dev")
public class EnvironmentConfig {

    /**
     * Load environment variables from .env file.
     * This bean will be created only when 'dev' profile is active.
     */
    @Bean
    public Dotenv dotenv() {
        return Dotenv.configure()
                .directory("./")
                .ignoreIfMalformed()
                .ignoreIfMissing()
                .load();
    }
}
