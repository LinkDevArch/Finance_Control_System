package org.linkdev.financecontrol.services.financialgoal;

import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.domain.Goal;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.FinancialGoalCreateDTO;
import org.linkdev.financecontrol.dtos.FinancialGoalResponseDTO;
import org.linkdev.financecontrol.dtos.FinancialGoalUpdateDTO;
import org.linkdev.financecontrol.exceptions.ResourceNotFoundException;
import org.linkdev.financecontrol.mapper.FinancialGoalMapper;
import org.linkdev.financecontrol.repositories.FinancialGoalRepository;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of FinancialGoalService interface.
 * Provides comprehensive financial goal management functionality including
 * goal lifecycle management, progress tracking, and automatic goal status updates.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class FinancialGoalServiceImpl implements FinancialGoalService {

    /**
     * Repository for financial goal data access operations.
     */
    private final FinancialGoalRepository financialGoalRepository;

    /**
     * Repository for user data access operations.
     */
    private final UserRepository userRepository;

    /**
     * Mapper for converting between Goal entities and DTOs.
     */
    private final FinancialGoalMapper financialGoalMapper;

    /**
     * {@inheritDoc}
     *
     * Creates a new financial goal with user validation and entity mapping.
     */
    @Override
    @Transactional
    public FinancialGoalResponseDTO createFinancialGoal(Long userId, FinancialGoalCreateDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Goal goal = financialGoalMapper.toEntity(dto, user);
        goal = financialGoalRepository.save(goal);

        return financialGoalMapper.toDto(goal);
    }

    /**
     * {@inheritDoc}
     *
     * Retrieves financial goals with pagination support and converts to response DTOs.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<FinancialGoalResponseDTO> getAllGoalsByUserId(Long userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        return financialGoalRepository.findAllByUserId(userId, pageable)
                .map(financialGoalMapper::toDto);
    }

    /**
     * {@inheritDoc}
     *
     * Retrieves specific financial goal with ownership verification.
     */
    @Override
    @Transactional(readOnly = true)
    public FinancialGoalResponseDTO getGoalById(Long userId, Long goalId) {
        Goal goal = financialGoalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal", "id", goalId));

        return financialGoalMapper.toDto(goal);
    }

    /**
     * {@inheritDoc}
     *
     * Updates financial goal with automatic status management for completed goals.
     * Automatically marks goal as COMPLETED when current amount reaches or exceeds target.
     */
    @Override
    @Transactional
    public FinancialGoalResponseDTO updateGoal(Long userId, Long goalId, FinancialGoalUpdateDTO dto) {
        Goal goal = financialGoalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal", "id", goalId));

        financialGoalMapper.updateEntityFromDto(dto, goal);

        // Check if goal is completed
        if (goal.getCurrentAmount().compareTo(goal.getTargetAmount()) >= 0) {
            goal.setStatus(Goal.GoalStatus.COMPLETED);
        }

        goal = financialGoalRepository.save(goal);
        return financialGoalMapper.toDto(goal);
    }

    /**
     * {@inheritDoc}
     *
     * Deletes financial goal with ownership verification for security.
     */
    @Override
    @Transactional
    public void deleteGoal(Long userId, Long goalId) {
        if (!financialGoalRepository.existsByIdAndUserId(goalId, userId)) {
            throw new ResourceNotFoundException("Goal", "id", goalId);
        }

        financialGoalRepository.deleteById(goalId);
    }

    /**
     * {@inheritDoc}
     *
     * Retrieves detailed progress information including completion percentage.
     * Progress percentage is calculated automatically by the mapper.
     */
    @Override
    @Transactional(readOnly = true)
    public FinancialGoalResponseDTO getGoalProgress(Long userId, Long goalId) {
        Goal goal = financialGoalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Goal", "id", goalId));

        FinancialGoalResponseDTO response = financialGoalMapper.toDto(goal);

        // Progress percentage is already calculated in the mapper
        return response;
    }
}
