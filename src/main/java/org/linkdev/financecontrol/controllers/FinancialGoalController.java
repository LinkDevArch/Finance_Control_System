package org.linkdev.financecontrol.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.dtos.*;
import org.linkdev.financecontrol.services.financialgoal.FinancialGoalService;
import org.linkdev.financecontrol.services.goalDeposit.GoalDepositService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth/goals")
@Tag(name = "Metas Financieras", description = "Endpoints para la gestión de metas financieras y depósitos del usuario")
@SecurityRequirement(name = "Bearer Authentication")
public class FinancialGoalController {

    private final FinancialGoalService financialGoalService;
    private final GoalDepositService depositService;

    @PostMapping
    @Operation(
            summary = "Crear una nueva meta financiera",
            description = "Registra una nueva meta financiera en el sistema para el usuario autenticado. " +
                         "Permite establecer objetivos de ahorro con monto meta y fecha límite."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Meta financiera creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<FinancialGoalResponseDTO> createGoal(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Datos de la meta financiera a crear", required = true)
            @Valid @RequestBody FinancialGoalCreateDTO dto)
    {
        Long id = Long.parseLong(userId);
        FinancialGoalResponseDTO response = financialGoalService.createFinancialGoal(id, dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(
            summary = "Obtener todas las metas financieras del usuario",
            description = "Recupera todas las metas financieras del usuario autenticado con paginación. " +
                         "Incluye información de progreso, estado y fechas límite."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de metas financieras obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<Page<FinancialGoalResponseDTO>> getAllGoals(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Configuración de paginación y ordenamiento")
            @PageableDefault(size = 10, sort = "createdAt", page = 0, direction = Sort.Direction.DESC) Pageable pageable)
    {
        Long id = Long.parseLong(userId);
        Page<FinancialGoalResponseDTO> goals = financialGoalService.getAllGoalsByUserId(id, pageable);
        return ResponseEntity.ok(goals);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener meta financiera específica",
            description = "Recupera los detalles de una meta financiera específica del usuario autenticado, " +
                         "incluyendo progreso actual y historial de depósitos."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Meta financiera encontrada exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Meta financiera no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<FinancialGoalResponseDTO> getGoalById(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la meta financiera", required = true)
            @PathVariable("id") Long goalId)
    {
        Long id = Long.parseLong(userId);
        FinancialGoalResponseDTO goal = financialGoalService.getGoalById(id, goalId);
        return ResponseEntity.ok(goal);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar una meta financiera existente",
            description = "Modifica los datos de una meta financiera específica del usuario autenticado. " +
                         "Permite actualizar descripción, monto objetivo y fecha límite."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Meta financiera actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Meta financiera no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<FinancialGoalResponseDTO> updateGoal(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la meta financiera a actualizar", required = true)
            @PathVariable("id") Long goalId,
            @Parameter(description = "Nuevos datos de la meta financiera", required = true)
            @Valid @RequestBody FinancialGoalUpdateDTO dto)
    {
        Long id = Long.parseLong(userId);
        FinancialGoalResponseDTO updated = financialGoalService.updateGoal(id, goalId, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar una meta financiera",
            description = "Elimina permanentemente una meta financiera específica del usuario autenticado. " +
                         "Esta acción eliminará también todos los depósitos asociados y no se puede deshacer."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Meta financiera eliminada exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Meta financiera no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<Void> deleteGoal(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la meta financiera a eliminar", required = true)
            @PathVariable("id") Long goalId)
    {
        Long id = Long.parseLong(userId);
        financialGoalService.deleteGoal(id, goalId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/progress")
    @Operation(
            summary = "Obtener progreso de meta financiera",
            description = "Recupera información detallada del progreso actual de una meta financiera específica, " +
                         "incluyendo porcentaje de completitud y monto acumulado."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Progreso de meta obtenido exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Meta financiera no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<FinancialGoalResponseDTO> getGoalProgress(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la meta financiera", required = true)
            @PathVariable("id") Long goalId)
    {
        Long id = Long.parseLong(userId);
        FinancialGoalResponseDTO progress = financialGoalService.getGoalProgress(id, goalId);
        return ResponseEntity.ok(progress);
    }

    @PostMapping("/deposit/{id}")
    @Operation(
            summary = "Realizar depósito a meta financiera",
            description = "Registra un nuevo depósito hacia una meta financiera específica. " +
                         "Actualiza automáticamente el progreso y estado de la meta."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Depósito registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de depósito inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Meta financiera no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<FinancialGoalDepositResponseDTO> createDeposit(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la meta financiera", required = true)
            @PathVariable("id") Long goalId,
            @Parameter(description = "Datos del depósito a registrar", required = true)
            @RequestBody FinancialGoalDepositCreateDTO dto
    ){
        Long id = Long.parseLong(userId);
        FinancialGoalDepositResponseDTO response = depositService.createDeposit(dto, id, goalId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/deposit/{goalId}")
    @Operation(
            summary = "Obtener historial de depósitos de una meta",
            description = "Recupera todos los depósitos realizados hacia una meta financiera específica con paginación. " +
                         "Incluye fechas, montos y descripciones de cada depósito."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Historial de depósitos obtenido exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Meta financiera no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<Page<FinancialGoalDepositResponseDTO>> getDeposits (
        @Parameter(hidden = true) @AuthenticationPrincipal String userId,
        @Parameter(description = "ID único de la meta financiera", required = true)
        @PathVariable Long goalId,
        @Parameter(description = "Configuración de paginación y ordenamiento")
        @PageableDefault(size = 10, sort = "createdAt", page = 0, direction = Sort.Direction.DESC) Pageable pageable
    ){
        Long id = Long.parseLong(userId);
        Page<FinancialGoalDepositResponseDTO> deposits = depositService.getDeposits(id, goalId, pageable);
        return ResponseEntity.ok(deposits);
    }
}