package org.linkdev.financecontrol.services.debt;

import org.linkdev.financecontrol.dtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for debt-related business operations.
 * Defines the contract for comprehensive debt management functionality including
 * debt lifecycle management (CRUD operations) and payment tracking.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
public interface DebtService {

    /**
     * Creates a new debt record for a specific user.
     *
     * @param userId the ID of the user who will own the debt
     * @param dto the debt creation data transfer object
     * @return DebtResponseDTO containing the created debt information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if user not found
     */
    DebtResponseDTO createDebt(Long userId, DebtCreateDTO dto);

    /**
     * Retrieves all debts belonging to a specific user with pagination.
     *
     * @param userId the ID of the user whose debts to retrieve
     * @param pageable pagination information
     * @return Page containing the user's debts
     */
    Page<DebtResponseDTO> getAllDebtsByUserId(Long userId, Pageable pageable);

    /**
     * Retrieves a specific debt by ID for a given user.
     *
     * @param userId the ID of the user who owns the debt
     * @param debtId the ID of the debt to retrieve
     * @return DebtResponseDTO containing the debt information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if debt not found
     */
    DebtResponseDTO getDebtById(Long userId, Long debtId);

    /**
     * Updates an existing debt record for a specific user.
     *
     * @param userId the ID of the user who owns the debt
     * @param debtId the ID of the debt to update
     * @param dto the debt update data transfer object
     * @return DebtResponseDTO containing the updated debt information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if debt not found
     */
    DebtResponseDTO updateDebt(Long userId, Long debtId, DebtUpdateDTO dto);

    /**
     * Deletes a debt record for a specific user.
     *
     * @param userId the ID of the user who owns the debt
     * @param debtId the ID of the debt to delete
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if debt not found
     */
    void deleteDebt(Long userId, Long debtId);

    /**
     * Registers a payment against a specific debt.
     * Updates the debt's current amount and creates a payment record.
     *
     * @param userId the ID of the user who owns the debt
     * @param debtId the ID of the debt to make payment against
     * @param dto the payment creation data transfer object
     * @return DebtPaymentResponseDTO containing the payment information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if debt not found
     */
    DebtPaymentResponseDTO registerPayment(Long userId, Long debtId, DebtPaymentCreateDTO dto);

    /**
     * Retrieves all payments made against a specific debt with pagination.
     *
     * @param userId the ID of the user who owns the debt
     * @param debtId the ID of the debt whose payments to retrieve
     * @param pageable pagination information
     * @return Page containing the debt's payment history
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if debt not found
     */
    Page<DebtPaymentResponseDTO> getDebtPayments(Long userId, Long debtId, Pageable pageable);
}
