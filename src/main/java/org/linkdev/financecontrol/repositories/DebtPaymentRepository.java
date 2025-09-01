package org.linkdev.financecontrol.repositories;

import org.linkdev.financecontrol.domain.DebtPayment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for DebtPayment entity operations.
 * Provides data access methods for debt payment-related database operations,
 * including debt-specific queries and payment tracking functionality.
 * Extends JpaRepository to inherit common database operations.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface DebtPaymentRepository extends JpaRepository<DebtPayment, Long> {

    /**
     * Finds all payments made towards a specific debt with pagination support.
     * Used to retrieve payment history for a particular debt.
     *
     * @param debtId the ID of the debt whose payments to retrieve
     * @param pageable pagination information
     * @return Page containing payments for the specified debt
     */
    Page<DebtPayment> findAllByDebtId(Long debtId, Pageable pageable);
}
