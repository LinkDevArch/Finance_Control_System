package org.linkdev.financecontrol.auth.authdtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;
import lombok.With;

/**
 * Data Transfer Object for user registration operations.
 * Used to receive user registration data from the client.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class UserRegisterDTO {

    /**
     * User's full name for registration.
     * Must be between 2 and 50 characters and cannot be null, empty, or blank.
     */
    @NotEmpty(message = "{empty.field.message}")
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    @Size(min = 2, max = 50, message = "{name.size.message}")
    String name;

    /**
     * User's email address for registration.
     * Must be a valid email format and cannot be null, empty, or blank.
     */
    @NotEmpty(message = "{empty.field.message}")
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    @Email(message = "{email.format.message}")
    String email;

    /**
     * User's password for registration.
     * Must be at least 8 characters and cannot be null, empty, or blank.
     */
    @NotEmpty(message = "{empty.field.message}")
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    @Size(min = 8, message = "{password.size.message}")
    @With // Allows creating a copy with a modified password
    String password;
}
