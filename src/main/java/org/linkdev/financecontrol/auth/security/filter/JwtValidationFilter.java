package org.linkdev.financecontrol.auth.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.linkdev.financecontrol.auth.security.TokenJwtConfig;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.Set;

/**
 * Filtro de validación JWT para proteger rutas y validar tokens en cada petición.
 * Verifica la validez, emisor, audiencia y expiración del token JWT.
 */
public class JwtValidationFilter extends BasicAuthenticationFilter {

    private final TokenJwtConfig TOKEN_JWT_CONFIG;

    public JwtValidationFilter(AuthenticationManager authenticationManager, TokenJwtConfig tokenJwtConfig) {
        super(authenticationManager);
        TOKEN_JWT_CONFIG = tokenJwtConfig;
    }

    /**
     * Valida el token JWT presente en la cabecera Authorization de la petición.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        String header = request.getHeader(TOKEN_JWT_CONFIG.getAuthorizationHeader());

        if (header == null || !header.startsWith(TOKEN_JWT_CONFIG.getTokenPrefix())) {
            chain.doFilter(request, response);
            return;
        }
        String token = header.replace(TOKEN_JWT_CONFIG.getTokenPrefix(), "");

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(TOKEN_JWT_CONFIG.getSecretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            UsernamePasswordAuthenticationToken authenticationToken = getUsernamePasswordAuthenticationToken(claims);

            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            chain.doFilter(request, response);

        } catch (JwtException e) {
            Map<String, String> body = Map.of("error", e.getMessage());
            response.getWriter().write(new ObjectMapper().writeValueAsString(body));
            response.setContentType(TOKEN_JWT_CONFIG.getContentType());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        }
    }

    /**
     * Extrae y valida los claims del token JWT.
     */
    private UsernamePasswordAuthenticationToken getUsernamePasswordAuthenticationToken(Claims claims) {
        String issuer = claims.getIssuer();
        if (issuer == null || !issuer.equals(TOKEN_JWT_CONFIG.getIssuer())) {
            throw new JwtException("Issuer invalid");
        }
        if (claims.getExpiration().before(new Date())) {
            throw new JwtException("Token Expired");
        }
        Set<String> audience = claims.getAudience();
        for (String aud : audience) {
            if (!aud.equals(TOKEN_JWT_CONFIG.getAudience())) {
                throw new JwtException("Audience Invalid");
            }
        }

        String id = claims.getSubject();

        return new UsernamePasswordAuthenticationToken(id, null, Collections.emptyList());
    }
}
