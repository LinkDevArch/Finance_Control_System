package org.linkdev.financecontrol.services.income;

import org.linkdev.financecontrol.domain.Account;
import org.linkdev.financecontrol.domain.Income;
import org.linkdev.financecontrol.domain.IncomeSource;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.IncomeCreateDTO;
import org.linkdev.financecontrol.dtos.IncomeResponseDTO;
import org.linkdev.financecontrol.exceptions.ResourceNotFoundException;
import org.linkdev.financecontrol.mapper.IncomeMapper;
import org.linkdev.financecontrol.repositories.AccountRepository;
import org.linkdev.financecontrol.repositories.IncomeRepository;
import org.linkdev.financecontrol.repositories.IncomeSourceRepository;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementation of IncomeService interface.
 * Provides concrete implementation for income-related business operations,
 * including income management, validation, authorization checks, and advanced filtering.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Service
public class IncomeServiceImpl implements IncomeService{

    /**
     * Repository for income data access operations.
     */
    private final IncomeRepository incomeRepo;

    /**
     * Repository for user data access operations.
     */
    private final UserRepository userRepo;

    /**
     * Repository for income source data access operations.
     */
    private final IncomeSourceRepository incomeSourceRepo;

    /**
     * Repository for account data access operations.
     */
    private final AccountRepository accountRepository;

    /**
     * Mapper for converting between Income entities and DTOs.
     */
    private final IncomeMapper mapper;

    /**
     * Constructor for dependency injection.
     *
     * @param incomeRepo repository for income operations
     * @param userRepo repository for user operations
     * @param incomeSourceRepo repository for income source operations
     * @param accountRepository repository for account operations
     * @param mapper mapper for entity-DTO conversions
     */
    public IncomeServiceImpl(IncomeRepository incomeRepo, UserRepository userRepo,
                           IncomeSourceRepository incomeSourceRepo, AccountRepository accountRepository,
                           IncomeMapper mapper) {
        this.incomeRepo = incomeRepo;
        this.userRepo = userRepo;
        this.incomeSourceRepo = incomeSourceRepo;
        this.accountRepository = accountRepository;
        this.mapper = mapper;
    }

    /**
     * {@inheritDoc}
     *
     * Provides advanced filtering capabilities with switch expression for different filter types.
     * Supports filtering by last 30 days, specific month/year, year only, or all income records.
     */
    @Transactional(readOnly = true)
    @Override
    public Page<IncomeResponseDTO> findIncomesByFilter(
            Long userId, String type, int year, Integer month, String sourceName, String accountName, Pageable pageable
    )
    {
        Page<Income> page = switch (type.toLowerCase()) {
            case "last30" -> {
                LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
                yield incomeRepo.findByUserIdAndCreationDateAfter(userId, thirtyDaysAgo, pageable);
            }
            case "month" -> {
                if (month <= 0 || year <= 0) {
                    throw new IllegalArgumentException("Valid year and month are required for monthly filtering");
                }
                yield incomeRepo.findByUserYearAndMonth(userId, year, month, pageable);
            }
            case "year" -> {
                if (year <= 0) {
                    throw new IllegalArgumentException("Valid year is required for yearly filtering");
                }
                yield incomeRepo.findByUserYear(userId, year, pageable);
            }
            default -> incomeRepo.findByUserId(userId, pageable);
        };
        return page.map(mapper::toDTO);
    }

    /**
     * {@inheritDoc}
     *
     * Updates income with ownership verification, amount validation, and optional field updates.
     */
    @Transactional
    @Override
    public IncomeResponseDTO updateIncome(Long userId, Long incomeId, IncomeCreateDTO dto) {
        // Verify that the income exists and belongs to the user
        Income income = incomeRepo.findById(incomeId)
                .orElseThrow(() -> new ResourceNotFoundException("Income", "id", incomeId));

        if (!income.getUser().getId().equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException("You don't have permission to update this income");
        }

        // Verify that the amount is not negative
        if (dto.getAmount() != null && dto.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }

        // Update basic fields
        if (dto.getDescription() != null && !dto.getDescription().trim().isEmpty()) {
            income.setDescription(dto.getDescription());
        }

        if (dto.getAmount() != null) {
            income.setAmount(dto.getAmount());
        }

        if (dto.getCreationDate() != null) {
            income.setCreationDate(dto.getCreationDate());
        }

        // Update Account if provided
        if (dto.getAccountName() != null && !dto.getAccountName().trim().isEmpty()) {
            Account account = accountRepository.findByNameAndUserId(dto.getAccountName(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account", "name", dto.getAccountName()));
            income.setAccount(account);
        }

        // Update IncomeSource if provided
        if (dto.getSourceName() != null && !dto.getSourceName().trim().isEmpty()) {
            IncomeSource source = incomeSourceRepo.findByNameAndUserId(dto.getSourceName(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("IncomeSource", "name", dto.getSourceName()));
            income.setSource(source);
        }

        // Save and return the response
        Income updatedIncome = incomeRepo.save(income);
        return mapper.toDTO(updatedIncome);
    }

    /**
     * {@inheritDoc}
     *
     * Deletes income with ownership verification for security.
     */
    @Transactional
    @Override
    public void deleteIncome(Long userId, Long incomeId) {
        // Verify that the income exists and belongs to the user
        Income income = incomeRepo.findById(incomeId)
                .orElseThrow(() -> new ResourceNotFoundException("Income", "id", incomeId));

        if (!income.getUser().getId().equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException("You don't have permission to delete this income");
        }

        // Delete the income
        incomeRepo.delete(income);
    }

    /**
     * {@inheritDoc}
     *
     * Creates multiple income records with validation and entity resolution.
     */
    @Transactional
    @Override
    public void createIncome(Long userId, IncomeCreateDTO dto) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be null or negative");
        }

        // Find existing income source
        IncomeSource source = incomeSourceRepo.findByNameAndUserId(dto.getSourceName(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("IncomeSource", "name", dto.getSourceName()));

        // Find an existing account
        Account account = accountRepository.findByNameAndUserId(dto.getAccountName(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "name", dto.getAccountName()));

        // Create the income
        Income income = mapper.toEntity(dto);
        income.setUser(user);
        income.setSource(source);
        income.setAccount(account);

        incomeRepo.save(income);

    }
}
