package org.linkdev.financecontrol.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.dtos.AccountCreateDTO;
import org.linkdev.financecontrol.dtos.AccountDTO;
import org.linkdev.financecontrol.dtos.AccountUpdateDTO;
import org.linkdev.financecontrol.services.account.AccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth/accounts")
@RequiredArgsConstructor
@Validated
@Tag(name = "Gestión de Cuentas", description = "Endpoints para la administración de cuentas bancarias y financieras del usuario")
@SecurityRequirement(name = "Bearer Authentication")
public class AccountController {

    private final AccountService accountService;

    /**
     * Crea nuevas cuentas para el usuario autenticado
     */
    @PostMapping
    @Operation(
            summary = "Crear nuevas cuentas",
            description = "Registra una o más cuentas bancarias o financieras en el sistema para el usuario autenticado. " +
                         "Las cuentas se utilizan para asociar gastos e ingresos a entidades financieras específicas."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Cuentas creadas exitosamente",
                    content = @Content(schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o nombre de cuenta duplicado"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<Map<String, String>> createAccounts(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Datos de las cuentas a crear", required = true)
            @Valid @RequestBody AccountCreateDTO dto) {

        Long id = Long.parseLong(userId);
        accountService.createAccounts(id, dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Accounts created successfully"));
    }

    /**
     * Obtiene todas las cuentas del usuario autenticado
     */
    @GetMapping
    @Operation(
            summary = "Obtener cuentas del usuario",
            description = "Recupera todas las cuentas bancarias y financieras del usuario autenticado con paginación y ordenamiento. " +
                         "Incluye información de saldo y tipo de cuenta."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de cuentas obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<Page<AccountDTO>> getAccounts(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Número de página (inicia en 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Campo para ordenar", schema = @Schema(allowableValues = {"name", "balance", "creationDate"}))
            @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "Dirección del ordenamiento", schema = @Schema(allowableValues = {"asc", "desc"}))
            @RequestParam(defaultValue = "asc") String direction) {

        Long id = Long.parseLong(userId);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.Direction.fromString(direction),
                sortBy
        );
        Page<AccountDTO> accounts = accountService.getAccountsByUser(id, pageable);

        return ResponseEntity.ok(accounts);
    }

    /**
     * Actualiza una cuenta existente
     */
    @PutMapping("/{accountId}")
    @Operation(
            summary = "Actualizar una cuenta existente",
            description = "Modifica los datos de una cuenta específica del usuario autenticado. " +
                         "Permite actualizar nombre, tipo de cuenta y saldo inicial."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cuenta actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<AccountDTO> updateAccount(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la cuenta a actualizar", required = true)
            @PathVariable Long accountId,
            @Parameter(description = "Nuevos datos de la cuenta", required = true)
            @Valid @RequestBody AccountUpdateDTO dto) {

        Long id = Long.parseLong(userId);
        AccountDTO updatedAccount = accountService.updateAccount(id, accountId, dto);

        return ResponseEntity.ok(updatedAccount);
    }

    /**
     * Elimina una cuenta
     */
    @DeleteMapping("/{accountId}")
    @Operation(
            summary = "Eliminar una cuenta",
            description = "Elimina permanentemente una cuenta específica del usuario autenticado. " +
                         "Esta acción no se puede deshacer y puede afectar gastos e ingresos asociados."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Cuenta eliminada exitosamente",
                    content = @Content(schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada o no pertenece al usuario"),
            @ApiResponse(responseCode = "409", description = "Cuenta en uso, no se puede eliminar")
    })
    public ResponseEntity<Map<String, String>> deleteAccount(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la cuenta a eliminar", required = true)
            @PathVariable Long accountId) {

        Long id = Long.parseLong(userId);
        accountService.deleteAccount(id, accountId);

        return ResponseEntity.ok(Map.of("message", "Account deleted successfully"));
    }
}
