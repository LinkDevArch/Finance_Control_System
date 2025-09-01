package org.linkdev.financecontrol.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

/**
 * Data Transfer Object for creating new bank accounts.
 * Used to receive account creation data from the client.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class AccountCreateDTO {

    /**
     * Name of the bank account to be created.
     * Must be between 2 and 100 characters and cannot be null or blank.
     */
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    @Size(min = 2, max = 100, message = "{account.name.size.message}")
    String name;
}
