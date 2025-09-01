package org.linkdev.financecontrol.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data Transfer Object for updating existing financial goal records.
 * Used to receive financial goal update data from the client.
 * All fields are optional for partial updates.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class FinancialGoalUpdateDTO {

    /**
     * Updated name of the financial goal.
     * Must be between 2 and 100 characters if provided.
     */
    @Size(min = 2, max = 100, message = "{name.size.message}")
    String name;

    /**
     * Updated description of the financial goal.
     * Must be between 1 and 255 characters if provided.
     */
    @Size(min = 1, max = 255, message = "{description.size.message}")
    String description;

    /**
     * Updated target amount to achieve for this goal.
     * Must be a positive value if provided.
     */
    @DecimalMin(value = "0.01", message = "{goal.amount.positive.message}")
    BigDecimal targetAmount;

    /**
     * Updated current amount saved towards this goal.
     * Must not be negative if provided.
     */
    @DecimalMin(value = "0.00", message = "{amount.positive.message}")
    BigDecimal currentAmount;

    /**
     * Updated start date of the financial goal.
     * Optional field for date adjustments.
     */
    LocalDate startDate;

    /**
     * Updated target date to achieve this goal.
     * Must be in the future if provided.
     */
    @Future(message = "{goal.deadline.future.message}")
    LocalDate targetDate;

    /**
     * Updated status of the financial goal.
     * Optional field for status changes.
     */
    String status;
}
