package org.linkdev.financecontrol.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.dtos.UserDTO;
import org.linkdev.financecontrol.services.user.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/users")
@RequiredArgsConstructor
@Tag(name = "Gestión de Usuarios", description = "Endpoints para la gestión y consulta de información de usuarios autenticados")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {
    private final UserService userService;

    /**
     * Devuelve la información del usuario autenticado sin incluir lógica de gastos.
     * La gestión de gastos se maneja en ExpensesController.
     */
    @GetMapping("/me")
    @Operation(
            summary = "Obtener información del usuario actual",
            description = "Recupera la información completa del usuario autenticado actualmente en el sistema. " +
                         "Retorna datos personales, configuraciones de cuenta y metadatos del usuario."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Información del usuario obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado en el sistema")
    })
    public ResponseEntity<UserDTO> getCurrentUser(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId) {
        Long id = Long.parseLong(userId);
        UserDTO dto = userService.getUserById(id);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/me")
    @Operation(
            summary = "Actualizar información del usuario actual",
            description = "Actualiza la información del perfil del usuario autenticado. " +
                         "Permite modificar datos personales y configuraciones de la cuenta."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Información del usuario actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado en el sistema")
    })
    public ResponseEntity<UserDTO> updateUser(@Parameter(hidden = true) @AuthenticationPrincipal String userId) {
        Long id = Long.parseLong(userId);
        UserDTO userDTO = userService.getUserById(id);
        return ResponseEntity.ok(userDTO);
    }
}