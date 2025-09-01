package org.linkdev.financecontrol.exceptions.globalexceptionhandler;

/**
 * Error codes for the application.
 * Each code has a domain prefix and a unique numeric value.
 */
public enum ErrorCode {

    // General errors (prefix: GENERAL)
    GENERAL_ERROR("GENERAL-001", "Internal server error"),
    VALIDATION_ERROR("GENERAL-002", "Validation error"),
    ACCESS_DENIED("GENERAL-003", "Access denied"),
    ENDPOINT_NOT_FOUND("GENERAL-004", "Endpoint not found"),

    // Authentication errors (prefix: AUTH)
    INVALID_CREDENTIALS("AUTH-001", "Invalid credentials"),
    UNAUTHORIZED_ACCESS("AUTH-002", "Unauthorized access"),
    USER_ALREADY_EXISTS("AUTH-003", "User already exists"),

    // Resource errors (prefix: RESOURCE)
    RESOURCE_NOT_FOUND("RESOURCE-001", "Resource not found"),
    CATEGORY_NOT_FOUND("RESOURCE-002", "Category not found"),
    ACCOUNT_NOT_FOUND("RESOURCE-003", "Account not found"),
    INCOME_SOURCE_NOT_FOUND("RESOURCE-004", "Income source not found"),
    USER_NOT_FOUND("RESOURCE-005", "User not found"),
    EXPENSE_NOT_FOUND("RESOURCE-006", "Expense not found"),
    INCOME_NOT_FOUND("RESOURCE-007", "Income not found"),
    DEBT_NOT_FOUND("RESOURCE-008", "Debt not found"),
    FINANCIAL_GOAL_NOT_FOUND("RESOURCE-009", "Financial goal not found"),

    // Data integrity errors (prefix: DATA)
    INTEGRITY_VIOLATION("DATA-001", "Data integrity error"),
    FOREIGN_KEY_VIOLATION("DATA-002", "Referenced record cannot be deleted"),
    CATEGORY_HAS_EXPENSES("DATA-003", "Category has associated expenses"),
    INCOME_SOURCE_HAS_INCOMES("DATA-004", "Income source has associated incomes"),
    CONSTRAINT_VIOLATION("DATA-005", "Constraint violation"),
    FOREIGN_KEY_CONSTRAINT("DATA-006", "Foreign key constraint violation"),

    // API errors (prefix: API)
    METHOD_NOT_ALLOWED("API-001", "HTTP method not allowed"),

    // Business operation errors (prefix: BIZ)
    INSUFFICIENT_FUNDS("BIZ-001", "Insufficient funds"),
    INVALID_OPERATION("BIZ-002", "Invalid operation");

    private final String code;
    private final String defaultMessage;

    ErrorCode(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
