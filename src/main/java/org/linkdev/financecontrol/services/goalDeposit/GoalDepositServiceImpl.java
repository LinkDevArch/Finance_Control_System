package org.linkdev.financecontrol.services.goalDeposit;

import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.domain.Goal;
import org.linkdev.financecontrol.domain.GoalDeposit;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.FinancialGoalDepositCreateDTO;
import org.linkdev.financecontrol.dtos.FinancialGoalDepositResponseDTO;
import org.linkdev.financecontrol.exceptions.ResourceNotFoundException;
import org.linkdev.financecontrol.mapper.GoalDepositMapper;
import org.linkdev.financecontrol.repositories.FinancialGoalRepository;
import org.linkdev.financecontrol.repositories.GoalDepositRepository;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implementation of GoalDepositService interface.
 * Provides functionality for managing deposits towards financial goals,
 * including automatic goal amount updates and status management.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class GoalDepositServiceImpl implements GoalDepositService{

    /**
     * Repository for financial goal data access operations.
     */
    private final FinancialGoalRepository goalRepository;

    /**
     * Repository for goal deposit data access operations.
     */
    private final GoalDepositRepository depositRepository;

    /**
     * Repository for user data access operations.
     */
    private final UserRepository userRepository;

    /**
     * Mapper for converting between GoalDeposit entities and DTOs.
     */
    private final GoalDepositMapper depositMapper;

    /**
     * {@inheritDoc}
     *
     * Creates deposit with automatic goal amount updates and status management.
     * Automatically marks goal as COMPLETED when target amount is reached.
     */
    @Override
    public FinancialGoalDepositResponseDTO createDeposit(FinancialGoalDepositCreateDTO dto, Long userId, Long goalId) {
        Goal goal = goalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal", "id", goalId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Use provided date or default to current time
        LocalDateTime createdDate = dto.getCreatedAt() != null ?
                dto.getCreatedAt() :
                LocalDateTime.now();

        GoalDeposit deposit = depositMapper.toEntity(dto, user, goal);
        deposit.setCreatedAt(createdDate);
        deposit.setGoal(goal);

        deposit = depositRepository.save(deposit);

        // Update goal's current amount
        goal.setCurrentAmount(goal.getCurrentAmount().add(dto.getAmount()));

        // Check if goal is completed
        if (goal.getCurrentAmount().compareTo(goal.getTargetAmount()) >= 0) {
            goal.setStatus(Goal.GoalStatus.COMPLETED);
        }
        goalRepository.save(goal);

        return depositMapper.toResponseDTO(deposit);
    }

    /**
     * {@inheritDoc}
     *
     * Retrieves deposit history with pagination and ownership verification.
     */
    @Override
    public Page<FinancialGoalDepositResponseDTO> getDeposits(Long userId, Long goalId, Pageable pageable) {
        boolean exists = goalRepository.existsByIdAndUserId(goalId, userId);
        if (!exists) {
            throw new ResourceNotFoundException("Goal", "id", goalId);
        }
        return depositRepository.findAllByGoalId(goalId, pageable)
                .map(depositMapper::toResponseDTO);
    }
}
