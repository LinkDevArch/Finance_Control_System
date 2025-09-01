package org.linkdev.financecontrol.repositories;

import org.linkdev.financecontrol.domain.Debt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for Debt entity operations.
 * Provides data access methods for debt-related database operations,
 * including user-specific queries and authorization checks.
 * Extends JpaRepository to inherit common database operations.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface DebtRepository extends JpaRepository<Debt, Long> {

    /**
     * Finds all debts belonging to a specific user with pagination support.
     *
     * @param userId the ID of the user whose debts to retrieve
     * @param pageable pagination information
     * @return Page containing the user's debts
     */
    Page<Debt> findAllByUserId(Long userId, Pageable pageable);

    List<Debt> findAllByUserIdOrderByCreatedAtDesc(Long userId);


    /**
     * Finds a debt by its ID and user ID.
     * Used for authorization to ensure users can only access their own debts.
     *
     * @param debtId the ID of the debt to find
     * @param userId the ID of the user who owns the debt
     * @return Optional containing the debt if found and owned by the user, empty otherwise
     */
    @Query("SELECT d FROM Debt d WHERE d.id = :debtId AND d.user.id = :userId")
    Optional<Debt> findByIdAndUserId(@Param("debtId") Long debtId, @Param("userId") Long userId);

    /**
     * Checks if a debt exists and belongs to a specific user.
     * Used for authorization checks to ensure users can only access their own debts.
     *
     * @param debtId the ID of the debt to check
     * @param userId the ID of the user
     * @return true if the debt exists and belongs to the user, false otherwise
     */
    @Query("SELECT COUNT(d) > 0 FROM Debt d WHERE d.id = :debtId AND d.user.id = :userId")
    boolean existsByIdAndUserId(@Param("debtId") Long debtId, @Param("userId") Long userId);

    /**
     * Checks if a debt does not exist or does not belong to a specific user.
     * Used for authorization checks with inverse logic.
     *
     * @param debtId the ID of the debt to check
     * @param userId the ID of the user
     * @return true if the debt does not exist or does not belong to the user, false otherwise
     */
    @Query("SELECT COUNT(d) = 0 FROM Debt d WHERE d.id = :debtId AND d.user.id = :userId")
    boolean notExistsByIdAndUserId(@Param("debtId") Long debtId, @Param("userId") Long userId);
}
