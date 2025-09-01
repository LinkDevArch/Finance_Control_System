package org.linkdev.financecontrol.auth.authdtos;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record RefreshTokenRequestDTO(
        @NotNull(message = "Refresh token ID cannot be null")
        String refreshToken
) {
}
