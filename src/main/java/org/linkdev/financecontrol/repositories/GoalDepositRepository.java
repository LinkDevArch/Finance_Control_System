package org.linkdev.financecontrol.repositories;

import org.linkdev.financecontrol.domain.GoalDeposit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA Repository for GoalDeposit entity operations.
 * Provides data access methods for goal deposit-related database operations,
 * including goal-specific queries and deposit tracking functionality.
 * Extends JpaRepository to inherit common database operations.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface GoalDepositRepository extends JpaRepository<GoalDeposit, Long> {

    /**
     * Finds all deposits made towards a specific financial goal with pagination support.
     * Used to retrieve deposit history for a particular goal.
     *
     * @param goalId the ID of the goal whose deposits to retrieve
     * @param pageable pagination information
     * @return Page containing deposits for the specified goal
     */
    Page<GoalDeposit> findAllByGoalId(Long goalId, Pageable pageable);
}
