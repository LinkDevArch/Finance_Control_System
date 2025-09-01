package org.linkdev.financecontrol.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Value;

/**
 * Data Transfer Object for updating existing categories.
 * Used to receive category update data from the client.
 * Only includes fields that can be updated.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Getter
@Builder
@Value
@AllArgsConstructor
public class CategoryUpdateDTO {

    /**
     * Updated name for the category.
     * Must be between 2 and 50 characters and cannot be null or blank.
     */
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    @Size(min = 2, max = 50, message = "{category.name.size.message}")
    String name;
}
