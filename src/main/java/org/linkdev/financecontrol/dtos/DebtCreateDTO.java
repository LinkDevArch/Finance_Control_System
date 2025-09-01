package org.linkdev.financecontrol.dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data Transfer Object for creating new debt records.
 * Used to receive debt creation data from the client.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class DebtCreateDTO {

    /**
     * Description of the debt.
     * Must be between 1 and 255 characters and cannot be blank.
     */
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    @Size(min = 1, max = 255, message = "{description.size.message}")
    String description;

    /**
     * Initial amount of the debt.
     * Must be a positive value and cannot be null.
     */
    @NotNull(message = "{null.field.message}")
    @DecimalMin(value = "0.01", message = "{debt.amount.positive.message}")
    BigDecimal initialAmount;

    /**
     * Interest rate of the debt (as percentage).
     * Must be between 0 and 100 if provided.
     */
    @DecimalMin(value = "0.00", message = "{debt.interest.range.message}")
    @DecimalMax(value = "100.00", message = "{debt.interest.range.message}")
    BigDecimal interestRate;

    /**
     * Type of the debt (e.g., LOAN, CREDIT_CARD, MORTGAGE).
     * Cannot be null or blank.
     */
    @NotNull(message = "{null.field.message}")
    @NotBlank(message = "{blank.field.message}")
    String type;

    /**
     * Name of the creditor or institution.
     * Optional field for additional information.
     */
    String creditorName;

    /**
     * Start date of the debt.
     * Cannot be null and should be in the past or present.
     */
    @NotNull(message = "{null.field.message}")
    @PastOrPresent(message = "{date.present.message}")
    LocalDate startDate;

    /**
     * Due date for the debt repayment.
     * Optional field, should be in the future if provided.
     */
    @Future(message = "{date.future.message}")
    LocalDate dueDate;
}
