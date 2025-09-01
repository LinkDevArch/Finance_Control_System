package org.linkdev.financecontrol.services.expenses;

import org.linkdev.financecontrol.dtos.ExpensesCreateDTO;
import org.linkdev.financecontrol.dtos.ExpensesDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for expense-related business operations.
 * Defines the contract for expense management functionality including
 * creation, retrieval, updates, deletion, and filtering of user expenses.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
public interface ExpensesService {

    /**
     * Creates multiple new expenses for a specific user.
     *
     * @param userId the ID of the user who will own the expenses
     * @param dto list of expense creation data transfer objects
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if user or category not found
     */
    void createExpense(Long userId, ExpensesCreateDTO dto);

    /**
     * Updates an existing expense for a specific user.
     *
     * @param userId the ID of the user who owns the expense
     * @param expenseId the ID of the expense to update
     * @param dto the expense update data transfer object
     * @return ExpensesDTO containing the updated expense information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if expense not found
     */
    ExpensesDTO updateExpense(Long userId, Long expenseId, ExpensesCreateDTO dto);

    /**
     * Deletes an expense for a specific user.
     *
     * @param userId the ID of the user who owns the expense
     * @param expenseId the ID of the expense to delete
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if expense not found
     */
    void deleteExpense(Long userId, Long expenseId);

    /**
     * Finds expenses by various filter criteria with pagination support.
     *
     * @param userId the ID of the user whose expenses to retrieve
     * @param type the filter type (ALL, YEAR, MONTH, LAST30)
     * @param year the year to filter by
     * @param month the month to filter by (optional, can be null)
     * @param pageable pagination information
     * @return Page containing filtered expenses
     */
    Page<ExpensesDTO> findExpensesByFilter(Long userId, String type, int year, Integer month, Pageable pageable);
}
