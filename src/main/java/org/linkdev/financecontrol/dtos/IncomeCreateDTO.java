package org.linkdev.financecontrol.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for creating new income records.
 * Used to receive income creation data from the client.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class IncomeCreateDTO {

    /**
     * Description of the income.
     * Must be between 1 and 255 characters and cannot be blank.
     */
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    @Size(min = 1, max = 255, message = "{description.size.message}")
    String description;

    /**
     * Amount of the income.
     * Must be a positive value and cannot be null.
     */
    @NotNull(message = "{null.field.message}")
    @DecimalMin(value = "0.01", message = "{income.amount.positive.message}")
    BigDecimal amount;

    /**
     * Date and time when the income was created.
     * Cannot be null. Use format: YYYY-MM-DDTHH:mm:ss
     */
    @NotNull(message = "{null.field.message}")
    @Schema(
            description = "Fecha y hora de creación del ingreso en formato ISO 8601 (YYYY-MM-DDTHH:mm:ss)",
            example = "2025-09-01T14:30:00",
            type = "string",
            format = "date-time"
    )
    LocalDateTime creationDate;

    /**
     * Name of the income source.
     * Cannot be null or blank.
     */
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    String sourceName;

    /**
     * Name of the account where the income is deposited.
     * Cannot be null or blank.
     */
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    String accountName;
}
