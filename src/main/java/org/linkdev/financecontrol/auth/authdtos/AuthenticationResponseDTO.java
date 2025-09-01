package org.linkdev.financecontrol.auth.authdtos;

import java.util.UUID;

public record AuthenticationResponseDTO (String token, String refreshToken, String message) {
}
