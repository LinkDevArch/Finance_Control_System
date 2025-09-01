package org.linkdev.financecontrol.auth.authdtos;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;

/**
 * Data Transfer Object for user login operations.
 * Used to receive user credentials from the client during authentication.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class UserLoginDTO {

    /**
     * User's email address used for authentication.
     * Must be a valid email format and cannot be null, empty, or blank.
     */
    @NotEmpty(message = "{empty.field.message}")
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    @Email(message = "{email.format.message}")
    String email;

    /**
     * User's password for authentication.
     * Cannot be null, empty, or blank.
     */
    @NotEmpty(message = "{empty.field.message}")
    @NotBlank(message = "{blank.field.message}")
    @NotNull(message = "{null.field.message}")
    String password;

    /**
     * Creates a UserLoginDTO instance using JSON deserialization.
     *
     * @param email the user's email address
     * @param password the user's password
     * @return a new UserLoginDTO instance
     */
    @JsonCreator
    public static UserLoginDTO of(
        @JsonProperty("email") String email,
        @JsonProperty("password") String password
    ) {
        return UserLoginDTO.builder()
                .email(email)
                .password(password)
                .build();
    }
}
