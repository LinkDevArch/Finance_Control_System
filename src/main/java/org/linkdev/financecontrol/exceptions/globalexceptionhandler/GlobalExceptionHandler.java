package org.linkdev.financecontrol.exceptions.globalexceptionhandler;

import jakarta.validation.ConstraintViolationException;
import org.linkdev.financecontrol.exceptions.ResourceNotFoundException;
import org.linkdev.financecontrol.exceptions.UserAlreadyExistsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Global exception handler for the API.
 * Captures and responds with clear messages for validation errors and other common errors.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles validation errors in the controllers.
     * @param ex Validation exception
     * @return Response with error details and status 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<String> errors = new ArrayList<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            String errorMessage = error.getDefaultMessage();
            errors.add(errorMessage);
        });

        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(ErrorCode.VALIDATION_ERROR.getCode())
                .message("Validation error")
                .errors(errors)
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles Jakarta validation constraint violations (method-level validation).
     * @param ex Constraint violation exception
     * @return Response with error details and status 400
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleJakartaValidationErrors(ConstraintViolationException ex) {
        List<String> errors = new ArrayList<>();

        // Extract clean error messages from constraint violations
        ex.getConstraintViolations().forEach(violation -> {
            String fieldName = violation.getPropertyPath().toString();
            // Clean up the field name to remove method prefixes like "createExpense.dto[0]."
            if (fieldName.contains(".")) {
                String[] parts = fieldName.split("\\.");
                if (parts.length > 0) {
                    fieldName = parts[parts.length - 1]; // Take the last part (actual field name)
                }
            }
            String message = violation.getMessage();
            errors.add(fieldName + ": " + message);
        });

        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(ErrorCode.VALIDATION_ERROR.getCode())
                .message("Validation Error")
                .errors(errors)
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        logger.error("Resource Not Found: {}", ex.getMessage());

        // Determinar el código de error específico basado en el tipo de recurso
        ErrorCode errorCode = determineResourceNotFoundErrorCode(ex.getResourceName());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(errorCode.getCode())
                .message(errorCode.getDefaultMessage())
                .errors(Collections.singletonList(ex.getMessage()))
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Determina el código de error específico basado en el nombre del recurso
     */
    private ErrorCode determineResourceNotFoundErrorCode(String resourceName) {
        return switch (resourceName.toLowerCase()) {
            case "category" -> ErrorCode.CATEGORY_NOT_FOUND;
            case "account" -> ErrorCode.ACCOUNT_NOT_FOUND;
            case "incomesource" -> ErrorCode.INCOME_SOURCE_NOT_FOUND;
            case "user" -> ErrorCode.USER_NOT_FOUND;
            case "expense", "expenses", "gasto" -> ErrorCode.EXPENSE_NOT_FOUND;
            case "income" -> ErrorCode.INCOME_NOT_FOUND;
            case "debt" -> ErrorCode.DEBT_NOT_FOUND;
            case "financialgoal" -> ErrorCode.FINANCIAL_GOAL_NOT_FOUND;
            default -> ErrorCode.RESOURCE_NOT_FOUND;
        };
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        // Log exception with contextual details
        logger.error("Unhandled error: {} - URI: {}", ex.getMessage(),
                request.getDescription(false), ex);

        // Return generic response (without exposing technical details)
        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(ErrorCode.GENERAL_ERROR.getCode())
                .message("Internal server error")
                .errors(Collections.singletonList("Please contact support if the problem persists"))
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorResponse> handleNoHandlerFound(NoHandlerFoundException ex) {
        logger.warn("Endpoint not found: {} {}", ex.getHttpMethod(), ex.getRequestURL());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(ErrorCode.ENDPOINT_NOT_FOUND.getCode())
                .message("Endpoint not found")
                .errors(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public ResponseEntity<ErrorResponse> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        logger.warn("Method not allowed: {}", ex.getMessage());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(ErrorCode.METHOD_NOT_ALLOWED.getCode())
                .message("HTTP method not allowed")
                .errors(Collections.emptyList())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleUserExists(UserAlreadyExistsException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .errorCode(ErrorCode.USER_ALREADY_EXISTS.getCode())
                .message(ex.getMessage())
                .errors(Collections.emptyList())
                .build();
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        ErrorResponse error = ErrorResponse.builder()
                .errorCode(ErrorCode.INVALID_OPERATION.getCode())
                .message(ex.getMessage())
                .errors(Collections.emptyList())
                .build();
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles referential integrity violation errors (foreign key)
     * @param ex Constraint violation exception
     * @return Response with error message and status 409 (Conflict)
     */
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            org.springframework.dao.DataIntegrityViolationException ex) {

        logger.error("Data integrity error: {}", ex.getMessage());

        String message;
        String errorCode = ErrorCode.INTEGRITY_VIOLATION.getCode();

        if (ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException &&
                ex.getMessage().contains("violates foreign key constraint")) {

            message = "Unable to delete: record is referenced by other data";
            errorCode = ErrorCode.FOREIGN_KEY_VIOLATION.getCode();

            // Get more specific details if possible
            if (ex.getMessage().contains("category") && ex.getMessage().contains("expenses")) {
                message = "Unable to delete category: it has associated expenses";
                errorCode = ErrorCode.CATEGORY_HAS_EXPENSES.getCode();
            } else if (ex.getMessage().contains("income_source") && ex.getMessage().contains("income")) {
                message = "Unable to delete income source: it has associated incomes";
                errorCode = ErrorCode.INCOME_SOURCE_HAS_INCOMES.getCode();
            }
        } else {
            message = "Data integrity error";
        }

        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(errorCode)
                .message(message)
                .errors(Collections.singletonList("Please delete associated records first"))
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex) {
        logger.warn("Access denied: {}", ex.getMessage());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(ErrorCode.UNAUTHORIZED_ACCESS.getCode())
                .message(ErrorCode.UNAUTHORIZED_ACCESS.getDefaultMessage())
                .errors(Collections.singletonList(ex.getMessage()))
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }
}
