package org.linkdev.financecontrol.services.financialgoal;

import org.linkdev.financecontrol.dtos.FinancialGoalCreateDTO;
import org.linkdev.financecontrol.dtos.FinancialGoalResponseDTO;
import org.linkdev.financecontrol.dtos.FinancialGoalUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for financial goal-related business operations.
 * Defines the contract for comprehensive financial goal management functionality
 * including goal lifecycle management (CRUD operations) and progress tracking.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
public interface FinancialGoalService {

    /**
     * Creates a new financial goal for a specific user.
     *
     * @param userId the ID of the user who will own the goal
     * @param dto the financial goal creation data transfer object
     * @return FinancialGoalResponseDTO containing the created goal information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if user not found
     */
    FinancialGoalResponseDTO createFinancialGoal(Long userId, FinancialGoalCreateDTO dto);

    /**
     * Retrieves all financial goals belonging to a specific user with pagination.
     *
     * @param userId the ID of the user whose goals to retrieve
     * @param pageable pagination information
     * @return Page containing the user's financial goals
     */
    Page<FinancialGoalResponseDTO> getAllGoalsByUserId(Long userId, Pageable pageable);

    /**
     * Retrieves a specific financial goal by ID for a given user.
     *
     * @param userId the ID of the user who owns the goal
     * @param goalId the ID of the goal to retrieve
     * @return FinancialGoalResponseDTO containing the goal information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if goal not found
     */
    FinancialGoalResponseDTO getGoalById(Long userId, Long goalId);

    /**
     * Updates an existing financial goal for a specific user.
     *
     * @param userId the ID of the user who owns the goal
     * @param goalId the ID of the goal to update
     * @param dto the financial goal update data transfer object
     * @return FinancialGoalResponseDTO containing the updated goal information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if goal not found
     */
    FinancialGoalResponseDTO updateGoal(Long userId, Long goalId, FinancialGoalUpdateDTO dto);

    /**
     * Deletes a financial goal for a specific user.
     *
     * @param userId the ID of the user who owns the goal
     * @param goalId the ID of the goal to delete
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if goal not found
     */
    void deleteGoal(Long userId, Long goalId);

    /**
     * Retrieves detailed progress information for a specific financial goal.
     * Includes current amount, target amount, completion percentage, and deposit history.
     *
     * @param userId the ID of the user who owns the goal
     * @param goalId the ID of the goal to get progress for
     * @return FinancialGoalResponseDTO containing detailed progress information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if goal not found
     */
    FinancialGoalResponseDTO getGoalProgress(Long userId, Long goalId);
}
