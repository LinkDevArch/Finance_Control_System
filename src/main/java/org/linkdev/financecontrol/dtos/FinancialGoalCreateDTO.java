package org.linkdev.financecontrol.dtos;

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
 * Data Transfer Object for creating new financial goal records.
 * Used to receive financial goal creation data from the client.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class FinancialGoalCreateDTO {

    /**
     * Name of the financial goal.
     * Must be between 2 and 100 characters and cannot be blank.
     */
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    @Size(min = 2, max = 100, message = "{name.size.message}")
    String name;

    /**
     * Description of the financial goal.
     * Must be between 1 and 255 characters and cannot be blank.
     */
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    @Size(min = 1, max = 255, message = "{description.size.message}")
    String description;

    /**
     * Target amount to achieve for this goal.
     * Must be a positive value and cannot be null.
     */
    @NotNull(message = "{null.field.message}")
    @DecimalMin(value = "0.01", message = "{goal.amount.positive.message}")
    BigDecimal targetAmount;

    /**
     * Current amount saved towards this goal.
     * Defaults to zero if not provided.
     */
    @Builder.Default
    @DecimalMin(value = "0.00", message = "{amount.positive.message}")
    BigDecimal currentAmount = BigDecimal.ZERO;

    /**
     * Start date of the financial goal.
     * Cannot be null and should be in the past or present.
     */
    @NotNull(message = "{null.field.message}")
    @PastOrPresent(message = "{date.present.message}")
    LocalDate startDate;

    /**
     * Target date to achieve this goal.
     * Cannot be null and must be in the future.
     */
    @NotNull(message = "{null.field.message}")
    @Future(message = "{goal.deadline.future.message}")
    LocalDate targetDate;
}
