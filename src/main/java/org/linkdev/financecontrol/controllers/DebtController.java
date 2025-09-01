package org.linkdev.financecontrol.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.dtos.DebtCreateDTO;
import org.linkdev.financecontrol.dtos.DebtPaymentCreateDTO;
import org.linkdev.financecontrol.dtos.DebtPaymentResponseDTO;
import org.linkdev.financecontrol.dtos.DebtResponseDTO;
import org.linkdev.financecontrol.dtos.DebtUpdateDTO;
import org.linkdev.financecontrol.services.debt.DebtService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth/debts")
@Tag(name = "Gestión de Deudas", description = "Endpoints para la administración de deudas y pagos del usuario")
@SecurityRequirement(name = "Bearer Authentication")
public class DebtController {

    private final DebtService debtService;

    @PostMapping
    @Operation(
            summary = "Crear una nueva deuda",
            description = "Registra una nueva deuda en el sistema para el usuario autenticado. " +
                         "Permite especificar monto, descripción, fecha de vencimiento y tipo de deuda."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Deuda creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<DebtResponseDTO> createDebt(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Datos de la deuda a crear", required = true)
            @Valid @RequestBody DebtCreateDTO dto)
    {
        Long id = Long.parseLong(userId);
        DebtResponseDTO response = debtService.createDebt(id, dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(
            summary = "Obtener todas las deudas del usuario",
            description = "Recupera todas las deudas registradas para el usuario autenticado con paginación. " +
                         "Incluye información de estado, montos pendientes y fechas de vencimiento."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de deudas obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<Page<DebtResponseDTO>> getAllDebts(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Configuración de paginación y ordenamiento")
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable)
    {
        Long id = Long.parseLong(userId);
        Page<DebtResponseDTO> debts = debtService.getAllDebtsByUserId(id, pageable);
        return ResponseEntity.ok(debts);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener deuda específica",
            description = "Recupera los detalles de una deuda específica del usuario autenticado, " +
                         "incluyendo historial de pagos y estado actual."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Deuda encontrada exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Deuda no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<DebtResponseDTO> getDebtById(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la deuda", required = true)
            @PathVariable("id") Long debtId)
    {
        Long id = Long.parseLong(userId);
        DebtResponseDTO debt = debtService.getDebtById(id, debtId);
        return ResponseEntity.ok(debt);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar una deuda existente",
            description = "Modifica los datos de una deuda específica del usuario autenticado. " +
                         "Permite actualizar descripción, monto total y fecha de vencimiento."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Deuda actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Deuda no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<DebtResponseDTO> updateDebt(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la deuda a actualizar", required = true)
            @PathVariable("id") Long debtId,
            @Parameter(description = "Nuevos datos de la deuda", required = true)
            @Valid @RequestBody DebtUpdateDTO dto)
    {
        Long id = Long.parseLong(userId);
        DebtResponseDTO updated = debtService.updateDebt(id, debtId, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar una deuda",
            description = "Elimina permanentemente una deuda específica del usuario autenticado. " +
                         "Esta acción eliminará también todos los pagos asociados y no se puede deshacer."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Deuda eliminada exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Deuda no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<Void> deleteDebt(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la deuda a eliminar", required = true)
            @PathVariable("id") Long debtId)
    {
        Long id = Long.parseLong(userId);
        debtService.deleteDebt(id, debtId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/payment")
    @Operation(
            summary = "Registrar un pago de deuda",
            description = "Registra un nuevo pago realizado hacia una deuda específica. " +
                         "Actualiza automáticamente el saldo pendiente de la deuda."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Pago registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de pago inválidos o monto excede deuda pendiente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Deuda no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<DebtPaymentResponseDTO> registerPayment(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la deuda", required = true)
            @PathVariable("id") Long debtId,
            @Parameter(description = "Datos del pago a registrar", required = true)
            @Valid @RequestBody DebtPaymentCreateDTO dto)
    {
        Long id = Long.parseLong(userId);
        DebtPaymentResponseDTO payment = debtService.registerPayment(id, debtId, dto);
        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }

    @GetMapping("/{id}/payments")
    @Operation(
            summary = "Obtener historial de pagos de una deuda",
            description = "Recupera todos los pagos realizados hacia una deuda específica con paginación. " +
                         "Incluye fechas, montos y métodos de pago utilizados."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Historial de pagos obtenido exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Deuda no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<Page<DebtPaymentResponseDTO>> getDebtPayments(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la deuda", required = true)
            @PathVariable("id") Long debtId,
            @Parameter(description = "Configuración de paginación y ordenamiento")
            @PageableDefault(size = 10, sort = "paymentDate") Pageable pageable)
    {
        Long id = Long.parseLong(userId);
        Page<DebtPaymentResponseDTO> payments = debtService.getDebtPayments(id, debtId, pageable);
        return ResponseEntity.ok(payments);
    }
}
