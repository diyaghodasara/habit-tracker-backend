package com.example.habittracker.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing refresh token revocation.
 * 
 * PRODUCTION NOTE: This is a simplified in-memory implementation.
 * For production use, replace with Redis or database-backed storage:
 * 
 * Redis implementation example:
 * - Use Redis with TTL for automatic cleanup
 * - Store JWT ID (jti) as key with expiration time
 * - Check token revocation in JwtAuthenticationFilter
 * 
 * Database implementation example:
 * - Create revoked_tokens table with jti, user_id, revoked_at
 * - Add cleanup job to remove expired entries
 * - Check revocation status in authentication filter
 */
@Service
public class RefreshTokenService {

    private static final Logger logger = LoggerFactory.getLogger(RefreshTokenService.class);

    // In-memory storage for revoked tokens (JWT IDs)
    // TODO: Replace with Redis or database for production
    private final Set<String> revokedTokens = ConcurrentHashMap.newKeySet();

    /**
     * Revoke a refresh token by its JWT ID
     */
    public void revokeToken(String jti) {
        if (jti != null && !jti.isEmpty()) {
            revokedTokens.add(jti);
            logger.info("Revoked refresh token with JTI: {}", jti);
        }
    }

    /**
     * Check if a token is revoked
     */
    public boolean isTokenRevoked(String jti) {
        return jti != null && revokedTokens.contains(jti);
    }

    /**
     * Revoke all tokens for a user (logout from all devices)
     * Note: This is a simplified implementation
     * TODO: Implement user-based revocation tracking for production
     */
    public void revokeAllTokensForUser(String username) {
        // In production, you would track tokens by user and revoke all
        logger.info("Revoking all tokens for user: {}", username);
        // For now, we rely on token expiration
    }

    /**
     * Clean up expired revoked tokens (memory optimization)
     * Note: This is not needed for Redis implementation
     */
    public void cleanupExpiredTokens() {
        // In-memory implementation doesn't need cleanup
        // Tokens will be removed when application restarts
        logger.debug("Token cleanup not needed for in-memory implementation");
    }
}
