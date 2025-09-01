package org.linkdev.financecontrol.services.account;

import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.domain.Account;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.AccountCreateDTO;
import org.linkdev.financecontrol.dtos.AccountDTO;
import org.linkdev.financecontrol.dtos.AccountUpdateDTO;
import org.linkdev.financecontrol.exceptions.ResourceAlreadyExistsException;
import org.linkdev.financecontrol.exceptions.ResourceNotFoundException;
import org.linkdev.financecontrol.mapper.AccountMapper;
import org.linkdev.financecontrol.repositories.AccountRepository;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of AccountService interface.
 * Provides concrete implementation for account-related business operations,
 * including account management, validation, and authorization checks.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    /**
     * Repository for account data access operations.
     */
    private final AccountRepository accountRepository;

    /**
     * Repository for user data access operations.
     */
    private final UserRepository userRepository;

    /**
     * Mapper for converting between Account entities and DTOs.
     */
    private final AccountMapper accountMapper;

    /**
     * {@inheritDoc}
     *
     * Creates a new account with validation to prevent duplicate names per user.
     */
    @Override
    @Transactional
    public void createAccounts(Long userId, AccountCreateDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Check if an account with this name already exists for the user
        if (accountRepository.existsByNameAndUserId(dto.getName(), userId)) {
            throw new ResourceAlreadyExistsException("Account with name '" + dto.getName() + "' already exists for this user");
        }

        Account account = accountMapper.toEntity(dto);
        account.setUser(user);
        accountRepository.save(account);
    }

    /**
     * {@inheritDoc}
     *
     * Retrieves accounts with pagination support and converts to DTOs.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<AccountDTO> getAccountsByUser(Long userId, Pageable pageable) {
        Page<Account> accounts = accountRepository.findByUserId(userId, pageable);
        return accounts.map(accountMapper::toDTO);
    }

    /**
     * {@inheritDoc}
     *
     * Updates account with ownership verification and duplicate name checking.
     */
    @Override
    @Transactional
    public AccountDTO updateAccount(Long userId, Long accountId, AccountUpdateDTO dto) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "id", accountId));

        // Verify that the account belongs to the user
        if (!account.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You don't have permission to update this account");
        }

        // Verify that no other account exists with the same name for this user
        if (!account.getName().equals(dto.getName()) &&
            accountRepository.existsByNameAndUserId(dto.getName(), userId)) {
            throw new ResourceAlreadyExistsException("Account with name '" + dto.getName() + "' already exists for this user");
        }

        account.setName(dto.getName());
        Account updatedAccount = accountRepository.save(account);
        return accountMapper.toDTO(updatedAccount);
    }

    /**
     * {@inheritDoc}
     *
     * Deletes account with ownership verification for security.
     */
    @Override
    @Transactional
    public void deleteAccount(Long userId, Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "id", accountId));

        // Verify that the account belongs to the user
        if (!account.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You don't have permission to delete this account");
        }

        accountRepository.delete(account);
    }
}
