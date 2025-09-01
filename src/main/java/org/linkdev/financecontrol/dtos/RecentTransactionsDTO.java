package org.linkdev.financecontrol.dtos;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for recent transactions overview.
 * Used to return recent financial transaction data to the client.
 * This DTO provides a unified view of both income and expense transactions.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class RecentTransactionsDTO {

    /**
     * Enumeration for transaction types.
     * Defines whether a transaction is income or expense.
     */
    public enum TransactionType {
        /** Income transaction type */
        INCOME,
        /** Expense transaction type */
        EXPENSE
    }

    /**
     * Type of the transaction (income or expense).
     * This categorizes the transaction for display purposes.
     */
    TransactionType transactionType;

    /**
     * Description of the transaction.
     * This provides details about what the transaction was for.
     */
    String description;

    /**
     * Amount of the transaction.
     * This represents the monetary value of the transaction.
     */
    BigDecimal amount;

    /**
     * Category name associated with the transaction.
     * This provides categorization for the transaction.
     */
    String category;

    /**
     * Date and time when the transaction occurred.
     * This represents when the transaction was recorded.
     */
    LocalDateTime date;
}
