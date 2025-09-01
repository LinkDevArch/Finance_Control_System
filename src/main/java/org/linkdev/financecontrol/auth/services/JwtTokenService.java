package org.linkdev.financecontrol.auth.services;

import io.jsonwebtoken.Jwts;
import org.linkdev.financecontrol.auth.security.TokenJwtConfig;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Servicio utilitario para la generación de tokens JWT.
 * Centraliza la lógica de creación de access tokens.
 */
@Service
public class JwtTokenService {

    private final TokenJwtConfig tokenJwtConfig;

    public JwtTokenService(TokenJwtConfig tokenJwtConfig) {
        this.tokenJwtConfig = tokenJwtConfig;
    }

    /**
     * Genera un nuevo access token JWT para el usuario especificado.
     * @param userId ID del usuario para quien se genera el token
     * @return Token JWT firmado
     */
    public String generateAccessToken(String userId) {
        return Jwts.builder()
                .subject(userId)
                .issuer(tokenJwtConfig.getIssuer())
                .audience().add(tokenJwtConfig.getAudience()).and()
                .expiration(new Date(System.currentTimeMillis() + tokenJwtConfig.getTokenExpirationTime()))
                .issuedAt(new Date())
                .signWith(tokenJwtConfig.getSecretKey())
                .compact();
    }
}
