package org.linkdev.financecontrol.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.dtos.ExpensesCreateDTO;
import org.linkdev.financecontrol.dtos.ExpensesDTO;
import org.linkdev.financecontrol.services.expenses.ExpensesService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/expenses")
@RequiredArgsConstructor
@Validated
@Tag(name = "Gestión de Gastos", description = "Endpoints para la administración completa de gastos del usuario")
@SecurityRequirement(name = "Bearer Authentication")
public class ExpensesController {

    private final ExpensesService expensesService;

    /**
     * Crea un nuevo gasto para el usuario autenticado.
     */
    @PostMapping
    @Operation(
            summary = "Crear un nuevo gasto",
            description = "Registra un nuevo gasto en el sistema para el usuario autenticado. " +
                         "El gasto debe incluir descripción, monto, categoría y cuenta asociada."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Gasto creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o faltantes"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Categoría o cuenta especificada no encontrada")
    })
    public ResponseEntity<Void> createExpense(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Datos del gasto a crear", required = true)
            @Valid @RequestBody ExpensesCreateDTO dto) {
        Long id = Long.parseLong(userId);
        expensesService.createExpense(id ,dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * Obtiene gastos filtrados (mes, año o todos) del usuario autenticado.
     */
    @GetMapping("/filter")
    @Operation(
            summary = "Obtener gastos con filtros",
            description = "Recupera gastos del usuario aplicando filtros por período de tiempo (mes, año, últimos 30 días o todos). " +
                         "Incluye paginación y ordenamiento configurable de los resultados."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de gastos obtenida exitosamente"),
            @ApiResponse(responseCode = "400", description = "Parámetros de filtro inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<Page<ExpensesDTO>> getExpenses(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Tipo de filtro temporal", required = true, schema = @Schema(allowableValues = {"ALL", "YEAR", "MONTH", "LAST30"}))
            @RequestParam(required = true) FilterType type,
            @Parameter(description = "Año para filtrar (requerido si type=YEAR o MONTH)")
            @RequestParam(required = false) Integer year,
            @Parameter(description = "Mes para filtrar (requerido si type=MONTH, rango 1-12)")
            @RequestParam(required = false) Integer month,
            @Parameter(description = "Número de página (inicia en 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Campo para ordenar", schema = @Schema(allowableValues = {"creationDate", "amount", "description"}))
            @RequestParam(defaultValue = "creationDate") String sortBy,
            @Parameter(description = "Dirección del ordenamiento", schema = @Schema(allowableValues = {"asc", "desc"}))
            @RequestParam(defaultValue = "asc") String direction
    ) {
        if(type == null || !List.of(FilterType.ALL, FilterType.YEAR, FilterType.MONTH, FilterType.LAST30).contains(type)) {
            throw new IllegalArgumentException("Parameter 'type' is required and must be one of: ALL, YEAR, MONTH, LAST30");
        }

        Long id = Long.parseLong(userId);
        LocalDateTime now = LocalDateTime.now();

        if (type == FilterType.YEAR && year == null) {
            year = now.getYear(); // Valor por defecto: año actual
        } else if (type == FilterType.MONTH) {
            year = (year != null) ? year : now.getYear();
            month = (month != null) ? month : now.getMonthValue();
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.Direction.fromString(direction),
                sortBy
        );

        Page<ExpensesDTO> result = expensesService.findExpensesByFilter(
                id, type.name().toLowerCase(),
                year != null ? year : 0,
                month != null ? month : 0,
                pageable
        );

        return ResponseEntity.ok(result);
    }

    // Enumeración para tipos de filtro
    @Schema(description = "Tipos de filtro temporal para gastos")
    public enum FilterType {
        @Schema(description = "Todos los gastos sin filtro temporal")
        ALL,
        @Schema(description = "Gastos filtrados por año específico")
        YEAR,
        @Schema(description = "Gastos filtrados por mes y año específicos")
        MONTH,
        @Schema(description = "Gastos de los últimos 30 días")
        LAST30
    }

    @PutMapping("/{expenseId}")
    @Operation(
            summary = "Actualizar un gasto existente",
            description = "Modifica los datos de un gasto específico del usuario autenticado. " +
                         "Permite actualizar descripción, monto, categoría y cuenta asociada."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Gasto actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Gasto no encontrado o no pertenece al usuario")
    })
    public ResponseEntity<ExpensesDTO> updateExpense(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único del gasto a actualizar", required = true)
            @PathVariable Long expenseId,
            @Parameter(description = "Nuevos datos del gasto", required = true)
            @Valid @RequestBody ExpensesCreateDTO dto
    ){
        Long id = Long.parseLong(userId);
        ExpensesDTO updatedExpense = expensesService.updateExpense(id, expenseId, dto);
        return ResponseEntity.ok(updatedExpense);
    }

    @DeleteMapping("/{expenseId}")
    @Operation(
            summary = "Eliminar un gasto",
            description = "Elimina permanentemente un gasto específico del usuario autenticado. " +
                         "Esta acción no se puede deshacer."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Gasto eliminado exitosamente",
                    content = @Content(schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Gasto no encontrado o no pertenece al usuario")
    })
    public ResponseEntity<Map<String, String>> deleteExpense(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único del gasto a eliminar", required = true)
            @PathVariable Long expenseId
    ){
        Long id = Long.parseLong(userId);
        expensesService.deleteExpense(id, expenseId);
        return ResponseEntity.ok(Map.of("message", "Expense deleted successfully"));
    }
}