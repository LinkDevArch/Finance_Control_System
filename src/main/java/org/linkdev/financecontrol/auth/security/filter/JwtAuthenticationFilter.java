package org.linkdev.financecontrol.auth.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.linkdev.financecontrol.auth.authdtos.AuthenticationResponseDTO;
import org.linkdev.financecontrol.auth.authdtos.UserLoginDTO;
import org.linkdev.financecontrol.auth.services.custom.CustomUserDetails;
import org.linkdev.financecontrol.auth.security.TokenJwtConfig;
import org.linkdev.financecontrol.domain.RefreshToken;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.linkdev.financecontrol.auth.services.RefreshTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

/**
 * Filtro de autenticación JWT para el login de usuarios.
 * Procesa las credenciales, genera el token JWT y lo retorna en la respuesta.
 */
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final AuthenticationManager authenticationManager;
    private final TokenJwtConfig TOKEN_JWT_CONFIG;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;

    public JwtAuthenticationFilter(AuthenticationManager authenticationManager, TokenJwtConfig tokenJwtConfig, UserRepository userRepository, RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        TOKEN_JWT_CONFIG = tokenJwtConfig;
        this.userRepository = userRepository;
        this.refreshTokenService = refreshTokenService;
    }

    /**
     * Procesa la autenticación del usuario a partir de las credenciales recibidas.
     */
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        UserLoginDTO loginRequest;
        try {
            loginRequest = new ObjectMapper().readValue(request.getInputStream(), UserLoginDTO.class);
        } catch (IOException e) {
            logger.error("Error reading login request", e);
            throw new AuthenticationServiceException("Error reading credentials", e);
        }

        if (loginRequest.getEmail() == null || loginRequest.getPassword() == null) {
            throw new AuthenticationServiceException("Email and password must not be null");
        }

        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail().toLowerCase(), loginRequest.getPassword());

        return authenticationManager.authenticate(authenticationToken);
    }

    /**
     * Genera el token JWT y lo retorna en la cabecera y cuerpo de la respuesta si la autenticación es exitosa.
     */
    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException, ServletException {
        String id = String.valueOf(((CustomUserDetails) authResult.getPrincipal()).getId());

        String token = Jwts
                .builder()
                .subject(id)
                .issuer(TOKEN_JWT_CONFIG.getIssuer())
                .audience().add(TOKEN_JWT_CONFIG.getAudience()).and()
                .expiration(new Date(System.currentTimeMillis()+TOKEN_JWT_CONFIG.getTokenExpirationTime()))
                .issuedAt(new Date())
                .signWith(TOKEN_JWT_CONFIG.getSecretKey())
                .compact();

        response.addHeader(TOKEN_JWT_CONFIG.getAuthorizationHeader(), TOKEN_JWT_CONFIG.getTokenPrefix() + token);

        User user = userRepository.findByEmail(((CustomUserDetails) authResult.getPrincipal()).getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        String refreshToken = refreshTokenService.createRefreshToken(user);


        AuthenticationResponseDTO responseBody = new
                AuthenticationResponseDTO(token, refreshToken, "User logged in successfully");

        response.getWriter().write(new ObjectMapper().writeValueAsString(responseBody));
        response.setContentType(TOKEN_JWT_CONFIG.getContentType());
        response.setStatus(HttpServletResponse.SC_OK);
    }

    /**
     * Maneja la respuesta en caso de autenticación fallida.
     */
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, AuthenticationException failed) throws IOException, ServletException {
        Map<String, String> responseBody = Map.of(
                "message", "email or password incorrect", "error", failed.getMessage());

        response.getWriter().write(new ObjectMapper().writeValueAsString(responseBody));
        response.setContentType(TOKEN_JWT_CONFIG.getContentType());
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }
}
