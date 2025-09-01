package org.linkdev.financecontrol.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for creating new financial goal deposit records.
 * Used to receive financial goal deposit creation data from the client.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder(toBuilder = true)
public class FinancialGoalDepositCreateDTO {

    /**
     * Amount of the deposit towards the financial goal.
     * Must be a positive value and cannot be null.
     */
    @NotNull(message = "{null.field.message}")
    @DecimalMin(value = "0.01", message = "{payment.amount.positive.message}")
    BigDecimal amount;

    /**
     * Date and time when the deposit was created.
     * Cannot be null and should be in the past or present.
     */
    @NotNull(message = "{null.field.message}")
    @PastOrPresent(message = "{date.present.message}")
    LocalDateTime createdAt;
}