package org.linkdev.financecontrol.dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data Transfer Object for updating existing debt records.
 * Used to receive debt update data from the client.
 * All fields are optional for partial updates.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class DebtUpdateDTO {

    /**
     * Updated description of the debt.
     * Must be between 1 and 255 characters if provided.
     */
    @Size(min = 1, max = 255, message = "{description.size.message}")
    String description;

    /**
     * Current amount of the debt.
     * Must be positive if provided.
     */
    @DecimalMin(value = "0.00", message = "{debt.amount.positive.message}")
    BigDecimal currentAmount;

    /**
     * Updated interest rate of the debt (as percentage).
     * Must be between 0 and 100 if provided.
     */
    @DecimalMin(value = "0.00", message = "{debt.interest.range.message}")
    @DecimalMax(value = "100.00", message = "{debt.interest.range.message}")
    BigDecimal interestRate;

    /**
     * Updated type of the debt.
     * Optional field for debt type changes.
     */
    String type;

    /**
     * Updated name of the creditor or institution.
     * Optional field for creditor information.
     */
    String creditorName;

    /**
     * Updated due date for the debt repayment.
     * Should be in the future if provided.
     */
    @Future(message = "{date.future.message}")
    LocalDate dueDate;

    /**
     * Updated status of the debt.
     * Optional field for status changes.
     */
    String status;
}
