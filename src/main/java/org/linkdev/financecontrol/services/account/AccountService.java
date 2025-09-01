package org.linkdev.financecontrol.services.account;

import org.linkdev.financecontrol.dtos.AccountCreateDTO;
import org.linkdev.financecontrol.dtos.AccountDTO;
import org.linkdev.financecontrol.dtos.AccountUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for account-related business operations.
 * Defines the contract for bank account management functionality including
 * creation, retrieval, updates, and deletion of user accounts.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
public interface AccountService {

    /**
     * Creates a new bank account for a specific user.
     *
     * @param userId the ID of the user who will own the account
     * @param dto the account creation data transfer object
     * @throws org.linkdev.financecontrol.exceptions.ResourceAlreadyExistsException if account name already exists for user
     */
    void createAccounts(Long userId, AccountCreateDTO dto);

    /**
     * Retrieves all bank accounts belonging to a specific user with pagination.
     *
     * @param userId the ID of the user whose accounts to retrieve
     * @param pageable pagination information
     * @return Page containing the user's accounts
     */
    Page<AccountDTO> getAccountsByUser(Long userId, Pageable pageable);

    /**
     * Updates an existing bank account for a specific user.
     *
     * @param userId the ID of the user who owns the account
     * @param accountId the ID of the account to update
     * @param dto the account update data transfer object
     * @return AccountDTO containing the updated account information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if account not found
     * @throws org.linkdev.financecontrol.exceptions.ResourceAlreadyExistsException if new account name already exists
     */
    AccountDTO updateAccount(Long userId, Long accountId, AccountUpdateDTO dto);

    /**
     * Deletes a bank account for a specific user.
     *
     * @param userId the ID of the user who owns the account
     * @param accountId the ID of the account to delete
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if account not found
     */
    void deleteAccount(Long userId, Long accountId);
}
