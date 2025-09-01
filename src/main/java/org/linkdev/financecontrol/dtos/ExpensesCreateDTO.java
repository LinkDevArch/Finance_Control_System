package org.linkdev.financecontrol.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for creating new expenses.
 * Used to receive expense creation data from the client.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class ExpensesCreateDTO {

    /**
     * Description of the expense.
     * Must be between 1 and 255 characters and cannot be blank.
     */
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    @Size(min = 1, max = 255, message = "{description.size.message}")
    String description;

    /**
     * Amount of the expense.
     * Must be a positive value and cannot be null.
     */
    @NotNull(message = "{null.field.message}")
    @DecimalMin(value = "0.01", message = "{expense.amount.positive.message}")
    BigDecimal amount;

    /**
     * Date and time when the expense was created.
     * Cannot be null. Use format: YYYY-MM-DDTHH:mm:ss
     */
    @NotNull(message = "{null.field.message}")
    @PastOrPresent(message = "{date.present.message}")
    @Schema(
            description = "Fecha y hora de creación del gasto en formato ISO 8601 (YYYY-MM-DDTHH:mm:ss)",
            example = "2025-09-01T14:30:00",
            type = "string",
            format = "date-time"
    )
    LocalDateTime creationDate;

    /**
     * Name of the category for this expense.
     * Cannot be null or blank.
     */
    @NotNull(message = "{null.field.message}")
    @NotBlank(message = "{blank.field.message}")
    String categoryName;

    @Schema(hidden = true)
    Long userId;
}