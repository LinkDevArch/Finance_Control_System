package org.linkdev.financecontrol.auth.security;

import org.linkdev.financecontrol.auth.security.filter.JwtAuthenticationFilter;
import org.linkdev.financecontrol.auth.security.filter.JwtValidationFilter;
import org.linkdev.financecontrol.auth.services.RefreshTokenService;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuración principal de seguridad para la aplicación.
 * Define los filtros, políticas de sesión, CORS y codificación de contraseñas.
 */
@Configuration
@EnableWebSecurity
public class SpringSecurityConfig {

    private final TokenJwtConfig TOKEN_JWT_CONFIG;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;

    public SpringSecurityConfig(TokenJwtConfig tokenJwtConfig, UserRepository userRepository, RefreshTokenService refreshTokenService) {
        TOKEN_JWT_CONFIG = tokenJwtConfig;
        this.userRepository = userRepository;
        this.refreshTokenService = refreshTokenService;
    }

    /**
     * Configura el AuthenticationManager para la autenticación.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Configura la cadena de filtros de seguridad, rutas públicas y protegidas, y políticas de sesión.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, AuthenticationManager authenticationManager) throws Exception {
        JwtAuthenticationFilter jwtAuthenticationFilter = new JwtAuthenticationFilter(
                authenticationManager, TOKEN_JWT_CONFIG, userRepository, refreshTokenService);
        jwtAuthenticationFilter.setFilterProcessesUrl("/api/auth/users/login"); // Establece la URL de login

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth.requestMatchers(
                        "/api/auth/users/login",
                        "/api/auth/users/register",
                        "/api/auth/users/refresh",
                        "/api/auth/users/logout",
                        "/actuator/health",
                        "/error",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/api-docs",
                        "/api-docs/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**").permitAll()
                        .requestMatchers("/api/auth/exports/**").authenticated()
                        .requestMatchers("/api/auth/**").authenticated()
                        .anyRequest().authenticated())
                .addFilter(new JwtValidationFilter(authenticationManager, TOKEN_JWT_CONFIG))
                .addFilter(jwtAuthenticationFilter)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }

    /**
     * Configuración de CORS para permitir solicitudes desde orígenes específicos.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOriginPatterns(List.of("http://localhost:8081"));
        config.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Set-Cookie"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * Codificador de contraseñas usando BCrypt.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
