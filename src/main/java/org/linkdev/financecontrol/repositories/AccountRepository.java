package org.linkdev.financecontrol.repositories;

import org.linkdev.financecontrol.domain.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for Account entity operations.
 * Provides data access methods for account-related database operations,
 * including user-specific account queries and existence checks.
 * Extends JpaRepository to inherit common database operations.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * Finds all accounts belonging to a specific user with pagination support.
     *
     * @param userId the ID of the user whose accounts to retrieve
     * @param pageable pagination information
     * @return Page containing the user's accounts
     */
    Page<Account> findByUserId(Long userId, Pageable pageable);

    /**
     * Finds an account by its name and user ID.
     * Useful for retrieving specific accounts owned by a user.
     *
     * @param name the name of the account to find
     * @param userId the ID of the user who owns the account
     * @return Optional containing the account if found, empty otherwise
     */
    Optional<Account> findByNameAndUserId(String name, Long userId);

    /**
     * Checks if an account with the specified name exists for a given user.
     * Used for validation to prevent duplicate account names per user.
     *
     * @param name the account name to check
     * @param userId the ID of the user
     * @return true if an account with this name exists for the user, false otherwise
     */
    boolean existsByNameAndUserId(String name, Long userId);

    /**
     * Checks if an account exists and belongs to a specific user.
     * Used for authorization checks to ensure users can only access their own accounts.
     *
     * @param id the ID of the account to check
     * @param userId the ID of the user
     * @return true if the account exists and belongs to the user, false otherwise
     */
    boolean existsByIdAndUserId(Long id, Long userId);
}
