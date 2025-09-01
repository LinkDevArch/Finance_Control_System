package org.linkdev.financecontrol.services.expenses;

import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.domain.*;
import org.linkdev.financecontrol.dtos.*;
import org.linkdev.financecontrol.exceptions.ResourceNotFoundException;
import org.linkdev.financecontrol.mapper.*;
import org.linkdev.financecontrol.repositories.*;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Implementation of ExpensesService interface.
 * Provides concrete implementation for expense-related business operations,
 * including expense management, validation, authorization checks, and advanced filtering.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class ExpensesServiceImpl implements ExpensesService {

    /**
     * Repository for expense data access operations.
     */
    private final ExpensesRepository expensesRepo;

    /**
     * Repository for user data access operations.
     */
    private final UserRepository userRepo;

    /**
     * Repository for category data access operations.
     */
    private final CategoryRepository categoryRepo;

    /**
     * Mapper for converting between Expenses entities and DTOs.
     */
    private final ExpensesMapper mapper;

    /**
     * {@inheritDoc}
     *
     * Creates multiple expenses with validation and category resolution.
     */
    @Transactional
    @Override
    public void createExpense(Long userId, ExpensesCreateDTO dto) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));


        Category category = categoryRepo.findByNameAndUserId(dto.getCategoryName(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "name", dto.getCategoryName()));

        ExpensesCreateDTO dtoWithUserId = ExpensesCreateDTO.builder()
            .description(dto.getDescription())
            .amount(dto.getAmount())
            .creationDate(dto.getCreationDate())
            .categoryName(dto.getCategoryName())
            .userId(userId)
            .build();

        Expenses expense = mapper.toEntity(dtoWithUserId);
        expense.setUser(user);
        expense.setCategory(category);

        expensesRepo.save(expense);

    }

    /**
     * {@inheritDoc}
     *
     * Updates expense with ownership verification and amount validation.
     */
    @Transactional
    @Override
    public ExpensesDTO updateExpense(Long userId, Long expenseId, ExpensesCreateDTO dto) {
        if (dto.getAmount() != null && dto.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }

        Expenses expense = expensesRepo.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Verify that the expense belongs to the user
        if (!expense.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You don't have permission to update this expense");
        }

        // Update fields if provided
        if (dto.getDescription() != null && !dto.getDescription().trim().isEmpty()) {
            expense.setDescription(dto.getDescription());
        }
        if (dto.getAmount() != null) {
            expense.setAmount(dto.getAmount());
        }
        if (dto.getCreationDate() != null) {
            expense.setCreationDate(dto.getCreationDate());
        }
        if (dto.getCategoryName() != null && !dto.getCategoryName().trim().isEmpty()) {
            Category category = categoryRepo.findByNameAndUserId(dto.getCategoryName(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "name", dto.getCategoryName()));
            expense.setCategory(category);
        }
        return mapper.toDTO(expensesRepo.save(expense));
    }

    /**
     * {@inheritDoc}
     *
     * Deletes expense with ownership verification for security.
     */
    @Override
    public void deleteExpense(Long userId, Long expenseId) {
        Expenses expense = expensesRepo.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", expenseId));

        // Verify that the expense belongs to the user
        if (!expense.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You don't have permission to delete this expense");
        }
        expensesRepo.delete(expense);
    }

    /**
     * {@inheritDoc}
     *
     * Provides advanced filtering capabilities with switch expression for different filter types.
     * Supports filtering by last 30 days, specific month/year, year only, or all expenses.
     */
    @Transactional
    @Override
    public Page<ExpensesDTO> findExpensesByFilter(
            Long userId, String type, int year, Integer month, Pageable pageable
    )
    {
        Page<Expenses> page = switch (type.toLowerCase()) {
            case "last30" -> {
                LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
                yield expensesRepo.findByUserIdAndCreationDateAfter(userId, thirtyDaysAgo, pageable);
            }
            case "month" -> {
                if (month <= 0 || year <= 0) {
                    throw new IllegalArgumentException("Valid year and month are required for month filtering");
                }
                yield expensesRepo.findByUserYearAndMonth(userId, year, month, pageable);
            }
            case "year" -> {
                if (year <= 0) {
                    throw new IllegalArgumentException("Valid year is required for year filtering");
                }
                yield expensesRepo.findByUserYear(userId, year, pageable);
            }
            default -> expensesRepo.findAllByUserId(userId, pageable);
        };

        return page.map(mapper::toDTO);
    }
}