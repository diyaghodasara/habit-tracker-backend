package com.example.habittracker.repository;

import com.example.habittracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * JPA repository for User entity operations.
 * Provides methods for finding users by email, Google ID, and other criteria.
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Find user by email address
     * @param email the email address to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by Google OAuth2 ID
     * @param googleId the Google OAuth2 subject ID
     * @return Optional containing the user if found
     */
    Optional<User> findByGoogleId(String googleId);

    /**
     * Check if a user exists with the given email
     * @param email the email address to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Check if a user exists with the given Google ID
     * @param googleId the Google OAuth2 subject ID to check
     * @return true if user exists, false otherwise
     */
    boolean existsByGoogleId(String googleId);

    /**
     * Find user by email or Google ID (for OAuth2 linking scenarios)
     * @param email the email address
     * @param googleId the Google OAuth2 subject ID
     * @return Optional containing the user if found by either criteria
     */
    @Query("SELECT u FROM User u WHERE u.email = :email OR u.googleId = :googleId")
    Optional<User> findByEmailOrGoogleId(@Param("email") String email, @Param("googleId") String googleId);

    /**
     * Count total number of users in the system
     * @return total user count
     */
    @Query("SELECT COUNT(u) FROM User u")
    long countTotalUsers();
}
