package org.linkdev.financecontrol.services.debt;

import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.domain.Debt;
import org.linkdev.financecontrol.domain.DebtPayment;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.*;
import org.linkdev.financecontrol.exceptions.ResourceNotFoundException;
import org.linkdev.financecontrol.mapper.DebtMapper;
import org.linkdev.financecontrol.mapper.DebtPaymentMapper;
import org.linkdev.financecontrol.repositories.DebtPaymentRepository;
import org.linkdev.financecontrol.repositories.DebtRepository;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of DebtService interface.
 * Provides comprehensive debt management functionality including debt lifecycle
 * management, payment processing, and automatic debt status updates.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class DebtServiceImpl implements DebtService {

    /**
     * Repository for debt data access operations.
     */
    private final DebtRepository debtRepository;

    /**
     * Repository for debt payment data access operations.
     */
    private final DebtPaymentRepository paymentRepository;

    /**
     * Repository for user data access operations.
     */
    private final UserRepository userRepository;

    /**
     * Mapper for converting between Debt entities and DTOs.
     */
    private final DebtMapper debtMapper;

    /**
     * Mapper for converting between DebtPayment entities and DTOs.
     */
    private final DebtPaymentMapper paymentMapper;

    /**
     * {@inheritDoc}
     *
     * Creates a new debt with user validation and entity mapping.
     */
    @Override
    @Transactional
    public DebtResponseDTO createDebt(Long userId, DebtCreateDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Debt debt = debtMapper.toEntity(dto, user);
        debt = debtRepository.save(debt);

        return debtMapper.toDto(debt);
    }

    /**
     * {@inheritDoc}
     *
     * Retrieves debts with pagination support and converts to response DTOs.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<DebtResponseDTO> getAllDebtsByUserId(Long userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        return debtRepository.findAllByUserId(userId, pageable)
                .map(debtMapper::toDto);
    }

    /**
     * {@inheritDoc}
     *
     * Retrieves specific debt with ownership verification.
     */
    @Override
    @Transactional(readOnly = true)
    public DebtResponseDTO getDebtById(Long userId, Long debtId) {
        Debt debt = debtRepository.findByIdAndUserId(debtId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Debt", "id", debtId));

        return debtMapper.toDto(debt);
    }

    /**
     * {@inheritDoc}
     *
     * Updates debt with automatic status management for paid-off debts.
     */
    @Override
    @Transactional
    public DebtResponseDTO updateDebt(Long userId, Long debtId, DebtUpdateDTO dto) {
        Debt debt = debtRepository.findByIdAndUserId(debtId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Debt", "id", debtId));

        debtMapper.updateEntityFromDto(dto, debt);

        // Check if debt is fully paid
        if (debt.getCurrentAmount().signum() == 0) {
            debt.setStatus(Debt.DebtStatus.PAID_OFF);
        }

        debt = debtRepository.save(debt);
        return debtMapper.toDto(debt);
    }

    /**
     * {@inheritDoc}
     *
     * Deletes debt with ownership verification for security.
     */
    @Override
    @Transactional
    public void deleteDebt(Long userId, Long debtId) {
        if (debtRepository.notExistsByIdAndUserId(debtId, userId)) {
            throw new ResourceNotFoundException("Debt", "id", debtId);
        }

        debtRepository.deleteById(debtId);
    }

    /**
     * {@inheritDoc}
     *
     * Registers payment with automatic debt amount reduction and status updates.
     * Automatically marks debt as PAID_OFF when current amount reaches zero.
     */
    @Override
    @Transactional
    public DebtPaymentResponseDTO registerPayment(Long userId, Long debtId, DebtPaymentCreateDTO dto) {
        Debt debt = debtRepository.findByIdAndUserId(debtId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Debt", "id", debtId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Create the payment
        DebtPayment payment = paymentMapper.toEntity(dto, debt, user);
        payment = paymentRepository.save(payment);

        // Update debt current amount
        debt.setCurrentAmount(debt.getCurrentAmount().subtract(dto.getAmount()));

        // Check if debt is fully paid
        if (debt.getCurrentAmount().signum() <= 0) {
            debt.setCurrentAmount(debt.getCurrentAmount().max(java.math.BigDecimal.ZERO));
            debt.setStatus(Debt.DebtStatus.PAID_OFF);
        }

        debtRepository.save(debt);

        return paymentMapper.toDto(payment);
    }

    /**
     * {@inheritDoc}
     *
     * Retrieves payment history with pagination and ownership verification.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<DebtPaymentResponseDTO> getDebtPayments(Long userId, Long debtId, Pageable pageable) {
        if (debtRepository.notExistsByIdAndUserId(debtId, userId)) {
            throw new ResourceNotFoundException("Debt", "id", debtId);
        }

        return paymentRepository.findAllByDebtId(debtId, pageable)
                .map(paymentMapper::toDto);
    }
}
