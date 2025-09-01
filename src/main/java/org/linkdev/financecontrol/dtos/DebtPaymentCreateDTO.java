package org.linkdev.financecontrol.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for creating new debt payment records.
 * Used to receive debt payment creation data from the client.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class DebtPaymentCreateDTO {

    /**
     * Amount of the debt payment.
     * Must be a positive value and cannot be null.
     */
    @NotNull(message = "{null.field.message}")
    @DecimalMin(value = "0.01", message = "{payment.amount.positive.message}")
    BigDecimal amount;

    /**
     * Date and time when the payment was made.
     * Cannot be null and should be in the past or present.
     */
    @NotNull(message = "{null.field.message}")
    @PastOrPresent(message = "{date.present.message}")
    LocalDateTime paymentDate;

    /**
     * Optional notes about the payment.
     * Can include additional details about the payment.
     */
    @Size(max = 255, message = "{description.size.message}")
    String notes;
}
