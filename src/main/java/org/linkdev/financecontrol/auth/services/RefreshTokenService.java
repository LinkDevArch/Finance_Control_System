package org.linkdev.financecontrol.auth.services;

import org.linkdev.financecontrol.auth.authdtos.AuthenticationResponseDTO;
import org.linkdev.financecontrol.domain.RefreshToken;
import org.linkdev.financecontrol.domain.User;

import java.security.NoSuchAlgorithmException;
import java.util.UUID;

public interface RefreshTokenService {

    /**
     * Crea un nuevo refresh token para el usuario especificado.
     */
    String createRefreshToken(User user);

    /**
     * Valida un refresh token y genera un nuevo access token junto con un nuevo refresh token.
     * Implementa la rotación de refresh tokens para mayor seguridad.
     */
    AuthenticationResponseDTO refreshAccessToken(String refreshTokenIncoming);

    /**
     * Revoca un refresh token específico.
     */
    void revokeRefreshToken(String refreshTokenId);

    /**
     * Valida si un refresh token es válido (existe, no está expirado, no está revocado).
     */
    boolean isValidRefreshToken(String refreshTokenId);
}
