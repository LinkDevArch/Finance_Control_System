package org.linkdev.financecontrol.repositories;

import org.linkdev.financecontrol.domain.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA Repository for Category entity operations.
 * Provides data access methods for category-related database operations,
 * including user-specific category queries and existence checks.
 * Extends JpaRepository to inherit common database operations.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Checks if a category with the specified name exists for a given user.
     * Used for validation to prevent duplicate category names per user.
     *
     * @param name the category name to check
     * @param userId the ID of the user
     * @return true if a category with this name exists for the user, false otherwise
     */
    boolean existsByNameAndUserId(String name, Long userId);

    /**
     * Finds a category by its name and user ID.
     * Useful for retrieving specific categories owned by a user.
     *
     * @param name the name of the category to find
     * @param userId the ID of the user who owns the category
     * @return Optional containing the category if found, empty otherwise
     */
    Optional<Category> findByNameAndUserId(String name, Long userId);

    /**
     * Finds all categories belonging to a specific user with pagination support.
     *
     * @param userId the ID of the user whose categories to retrieve
     * @param pageable pagination information
     * @return Page containing the user's categories
     */
    Page<Category> findAllByUserId(Long userId, Pageable pageable);
}
