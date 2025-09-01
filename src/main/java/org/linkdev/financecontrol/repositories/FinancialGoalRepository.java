package org.linkdev.financecontrol.repositories;

import org.linkdev.financecontrol.domain.Goal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA Repository for Goal (Financial Goal) entity operations.
 * Provides data access methods for financial goal-related database operations,
 * including user-specific queries and authorization checks.
 * Extends JpaRepository to inherit common database operations.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface FinancialGoalRepository extends JpaRepository<Goal, Long> {

    /**
     * Finds all financial goals belonging to a specific user with pagination support.
     *
     * @param userId the ID of the user whose goals to retrieve
     * @param pageable pagination information
     * @return Page containing the user's financial goals
     */
    Page<Goal> findAllByUserId(Long userId, Pageable pageable);

    /**
     * Finds a financial goal by its ID and user ID.
     * Used for authorization to ensure users can only access their own goals.
     *
     * @param goalId the ID of the goal to find
     * @param userId the ID of the user who owns the goal
     * @return Optional containing the goal if found and owned by the user, empty otherwise
     */
    @Query("SELECT g FROM Goal g WHERE g.id = :goalId AND g.user.id = :userId")
    Optional<Goal> findByIdAndUserId(@Param("goalId") Long goalId, @Param("userId") Long userId);

    /**
     * Checks if a financial goal exists and belongs to a specific user.
     * Used for authorization checks to ensure users can only access their own goals.
     *
     * @param goalId the ID of the goal to check
     * @param userId the ID of the user
     * @return true if the goal exists and belongs to the user, false otherwise
     */
    @Query("SELECT COUNT(g) > 0 FROM Goal g WHERE g.id = :goalId AND g.user.id = :userId")
    boolean existsByIdAndUserId(@Param("goalId") Long goalId, @Param("userId") Long userId);
}
