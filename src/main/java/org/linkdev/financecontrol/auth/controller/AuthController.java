package org.linkdev.financecontrol.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.linkdev.financecontrol.auth.authdtos.AuthenticationResponseDTO;
import org.linkdev.financecontrol.auth.authdtos.UserLoginDTO;
import org.linkdev.financecontrol.auth.authdtos.UserRegisterDTO;
import org.linkdev.financecontrol.auth.authdtos.RefreshTokenRequestDTO;
import org.linkdev.financecontrol.auth.services.AuthService;
import org.linkdev.financecontrol.auth.services.RefreshTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controlador REST para autenticación de usuarios.
 * Expone endpoints para registro de usuarios.
 * El login se gestiona mediante el filtro JwtAuthenticationFilter.
 */
@RestController
@RequestMapping("/api/auth/users")
@Tag(name = "Autenticación", description = "Endpoints para autenticación de usuarios, registro, login, renovación de tokens y logout")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    public AuthController(AuthService authService, RefreshTokenService refreshTokenService) {
        this.authService = authService;
        this.refreshTokenService = refreshTokenService;
    }

    /**
     * Registra un nuevo usuario en el sistema.
     * @param user DTO con los datos de registro
     * @return Respuesta HTTP 200 si el registro es exitoso
     */
    @PostMapping("/register")
    @Operation(
            summary = "Registrar nuevo usuario",
            description = "Registra un nuevo usuario en el sistema Finance Control. " +
                         "Requiere email único, contraseña segura y datos personales básicos. " +
                         "Después del registro exitoso, el usuario puede proceder a iniciar sesión."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de registro inválidos o email ya existe"),
            @ApiResponse(responseCode = "409", description = "Email ya está registrado en el sistema")
    })
    public ResponseEntity<Void> register(
            @Parameter(description = "Datos de registro del nuevo usuario", required = true)
            @Valid @RequestBody UserRegisterDTO user) {
        authService.registerUser(user);
        return ResponseEntity.ok().build();
    }

    /**
     * Endpoint de documentación para el login.
     * NOTA: Este endpoint solo existe para documentación de Swagger.
     * El login real es procesado por JwtAuthenticationFilter en POST /api/auth/users/login
     */
    @PostMapping("/login")
    @Operation(
            summary = "Iniciar sesión de usuario",
            description = "Autentica un usuario registrado en el sistema usando email y contraseña. " +
                         "Retorna un token JWT de acceso y un refresh token para renovación. " +
                         "IMPORTANTE: Este endpoint es procesado por JwtAuthenticationFilter, no por este controlador."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Autenticación exitosa",
                    content = @Content(schema = @Schema(implementation = AuthenticationResponseDTO.class))
            ),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas"),
            @ApiResponse(responseCode = "400", description = "Formato de datos incorrecto")
    })
    public ResponseEntity<AuthenticationResponseDTO> login(
            @Parameter(description = "Credenciales de acceso del usuario", required = true)
            @Valid @RequestBody UserLoginDTO loginRequest) {
        // Este método solo existe para documentación de Swagger
        // El login real es manejado por JwtAuthenticationFilter
        throw new UnsupportedOperationException("Este endpoint es solo para documentación. El login real es procesado por JwtAuthenticationFilter.");
    }

    /**
     * Renueva el access token utilizando un refresh token válido.
     * Implementa rotación de refresh tokens para mayor seguridad.
     * @param request DTO con el refresh token ID
     * @return Nuevos access token y refresh token
     */
    @PostMapping("/refresh")
    @Operation(
            summary = "Renovar token de acceso",
            description = "Renueva el token JWT de acceso utilizando un refresh token válido. " +
                         "Implementa rotación de refresh tokens para mayor seguridad, " +
                         "invalidando el refresh token anterior y generando uno nuevo."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Token renovado exitosamente",
                    content = @Content(schema = @Schema(implementation = AuthenticationResponseDTO.class))
            ),
            @ApiResponse(responseCode = "401", description = "Refresh token inválido o expirado"),
            @ApiResponse(responseCode = "400", description = "Formato de solicitud incorrecto")
    })
    public ResponseEntity<AuthenticationResponseDTO> refreshToken(
            @Parameter(description = "Refresh token para renovar el acceso", required = true)
            @Valid @RequestBody RefreshTokenRequestDTO request) {
        AuthenticationResponseDTO response = refreshTokenService.refreshAccessToken(request.refreshToken());
        return ResponseEntity.ok(response);
    }

    /**
     * Revoca un refresh token específico (logout).
     * @param request DTO con el refresh token ID a revocar
     * @return Respuesta HTTP 200 si la revocación es exitosa
     */
    @PostMapping("/logout")
    @Operation(
            summary = "Cerrar sesión de usuario",
            description = "Revoca el refresh token del usuario, cerrando efectivamente la sesión. " +
                         "Después de este endpoint, el refresh token queda invalidado y no puede usarse " +
                         "para renovar tokens de acceso."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Sesión cerrada exitosamente",
                    content = @Content(schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "401", description = "Refresh token inválido"),
            @ApiResponse(responseCode = "400", description = "Formato de solicitud incorrecto")
    })
    public ResponseEntity<Map<String,String>> logout(
            @Parameter(description = "Refresh token a revocar para cerrar sesión", required = true)
            @Valid @RequestBody RefreshTokenRequestDTO request) {
        refreshTokenService.revokeRefreshToken(request.refreshToken());
        return ResponseEntity.ok(Map.of("message", "Logout exitoso"));
    }
}
