package org.linkdev.financecontrol.auth.security;

import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.temporal.TemporalAmount;

/**
 * Configuración y utilidades para la gestión de tokens JWT en la aplicación.
 * Proporciona claves, tiempos de expiración y parámetros de seguridad.
 */
@Component
public class TokenJwtConfig {

    @Value("${application.security.jwt.secret-key}")
    private String secret;

    @Getter
    private SecretKey secretKey;

    @Value("${application.security.jwt.expiration-time}")
    private long TOKEN_EXPIRATION_TIME;

    @Value("${application.security.jwt.refresh.token.expiration-time}")
    private Duration REFRESH_TOKEN_EXPIRATION_TIME;

    /**
     * Inicializa la clave secreta para la firma de tokens JWT.
     */
    @PostConstruct
    protected void init() {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Obtiene el nombre de la cabecera de autorización.
     */
    public String getAuthorizationHeader() {
        return "Authorization";
    }

    /**
     * Obtiene el prefijo del token JWT.
     */
    public String getTokenPrefix() {
        return "Bearer ";
    }

    /**
     * Obtiene el tipo de contenido de las respuestas JWT.
     */
    public String getContentType() {
        return "application/json";
    }

    /**
     * Obtiene el tiempo de expiración del token JWT.
     */
    public long getTokenExpirationTime() {return TOKEN_EXPIRATION_TIME;}

    public TemporalAmount getRefreshTokenExpirationTime() {return REFRESH_TOKEN_EXPIRATION_TIME;}

    /**
     * Obtiene el issuer (emisor) del token JWT.
     */
    public String getIssuer() {return "financecontrol";}

    /**
     * Obtiene la audiencia del token JWT.
     */
    public String getAudience() {return "financecontrol-client";}
}
