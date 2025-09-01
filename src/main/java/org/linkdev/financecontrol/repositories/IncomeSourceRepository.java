package org.linkdev.financecontrol.repositories;

import org.linkdev.financecontrol.domain.IncomeSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA Repository for IncomeSource entity operations.
 * Provides data access methods for income source-related database operations,
 * including user-specific queries and existence checks.
 * Extends JpaRepository to inherit common database operations.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface IncomeSourceRepository extends JpaRepository<IncomeSource, Long> {

    /**
     * Finds all income sources belonging to a specific user with pagination support.
     *
     * @param userId the ID of the user whose income sources to retrieve
     * @param pageable pagination information
     * @return Page containing the user's income sources
     */
    Page<IncomeSource> findByUserId(Long userId, Pageable pageable);

    /**
     * Finds an income source by its name and user ID.
     * Useful for retrieving specific income sources owned by a user.
     *
     * @param name the name of the income source to find
     * @param userId the ID of the user who owns the income source
     * @return Optional containing the income source if found, empty otherwise
     */
    Optional<IncomeSource> findByNameAndUserId(String name, Long userId);

    /**
     * Checks if an income source with the specified name exists for a given user.
     * Used for validation to prevent duplicate income source names per user.
     *
     * @param name the income source name to check
     * @param userId the ID of the user
     * @return true if an income source with this name exists for the user, false otherwise
     */
    boolean existsByNameAndUserId(String name, Long userId);

    /**
     * Checks if an income source exists and belongs to a specific user.
     * Used for authorization checks to ensure users can only access their own income sources.
     *
     * @param id the ID of the income source to check
     * @param userId the ID of the user
     * @return true if the income source exists and belongs to the user, false otherwise
     */
    boolean existsByIdAndUserId(Long id, Long userId);
}
