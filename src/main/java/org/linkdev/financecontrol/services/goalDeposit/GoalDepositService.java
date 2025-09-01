package org.linkdev.financecontrol.services.goalDeposit;

import org.linkdev.financecontrol.dtos.FinancialGoalDepositCreateDTO;
import org.linkdev.financecontrol.dtos.FinancialGoalDepositResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for goal deposit-related business operations.
 * Defines the contract for managing deposits made towards financial goals,
 * including deposit creation and retrieval functionality.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
public interface GoalDepositService {

    /**
     * Creates a new deposit towards a specific financial goal.
     * Updates the goal's current amount and tracks the deposit history.
     *
     * @param dto the goal deposit creation data transfer object
     * @param userId the ID of the user who owns the goal
     * @param goalId the ID of the goal to make deposit towards
     * @return FinancialGoalDepositResponseDTO containing the deposit information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if user or goal not found
     */
    FinancialGoalDepositResponseDTO createDeposit(FinancialGoalDepositCreateDTO dto, Long userId, Long goalId);

    /**
     * Retrieves all deposits made towards a specific financial goal with pagination.
     *
     * @param userId the ID of the user who owns the goal
     * @param goalId the ID of the goal whose deposits to retrieve
     * @param pageable pagination information
     * @return Page containing the goal's deposit history
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if user or goal not found
     */
    Page<FinancialGoalDepositResponseDTO> getDeposits(Long userId, Long goalId, Pageable pageable);
}
