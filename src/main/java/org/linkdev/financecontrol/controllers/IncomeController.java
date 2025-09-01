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
import org.linkdev.financecontrol.dtos.IncomeCreateDTO;
import org.linkdev.financecontrol.dtos.IncomeResponseDTO;
import org.linkdev.financecontrol.services.income.IncomeServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/incomes")
@RequiredArgsConstructor
@Validated
@Tag(name = "Gestión de Ingresos", description = "Endpoints para la administración completa de ingresos del usuario")
@SecurityRequirement(name = "Bearer Authentication")
public class IncomeController {

    private static final Logger logger = LoggerFactory.getLogger(IncomeController.class);
    private final IncomeServiceImpl incomeService;

    @GetMapping("/filter")
    @Operation(
            summary = "Obtener ingresos con filtros",
            description = "Recupera ingresos del usuario aplicando filtros por período de tiempo, fuente de ingreso y cuenta. " +
                         "Incluye paginación y ordenamiento configurable de los resultados."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de ingresos obtenida exitosamente"),
            @ApiResponse(responseCode = "400", description = "Parámetros de filtro inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<Page<IncomeResponseDTO>> getIncomes(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Tipo de filtro temporal", required = true, schema = @Schema(allowableValues = {"ALL", "YEAR", "MONTH", "LAST30"}))
            @RequestParam(required = true) FilterType type,
            @Parameter(description = "Año para filtrar (requerido si type=YEAR o MONTH)")
            @RequestParam(required = false) Integer year,
            @Parameter(description = "Mes para filtrar (requerido si type=MONTH, rango 1-12)")
            @RequestParam(required = false) Integer month,
            @Parameter(description = "Nombre de la fuente de ingreso para filtrar")
            @RequestParam(required = false) String sourceName,
            @Parameter(description = "Nombre de la cuenta para filtrar")
            @RequestParam(required = false) String accountName,
            @Parameter(description = "Número de página (inicia en 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Campo para ordenar", schema = @Schema(allowableValues = {"creationDate", "amount", "description"}))
            @RequestParam(defaultValue = "creationDate") String sortBy,
            @Parameter(description = "Dirección del ordenamiento", schema = @Schema(allowableValues = {"asc", "desc"}))
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Long id = Long.parseLong(userId);
        LocalDate now = LocalDate.now();

        // Validaciones explícitas según el tipo de filtro
        if (type == IncomeController.FilterType.YEAR && year == null) {
            year = now.getYear(); // Valor por defecto: año actual
        } else if (type == IncomeController.FilterType.MONTH) {
            year = (year != null) ? year : now.getYear();
            month = (month != null) ? month : now.getMonthValue();
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.Direction.fromString(direction),
                sortBy
        );

        Page<IncomeResponseDTO> result = incomeService.findIncomesByFilter(
                id,
                type.name().toLowerCase(),
                year != null ? year : 0,
                month != null ? month : 0,
                sourceName,
                accountName, // Cambio de accountType a accountName
                pageable
        );

        return ResponseEntity.ok(result);
    }

    @Schema(description = "Tipos de filtro temporal para ingresos")
    public enum FilterType {
        @Schema(description = "Todos los ingresos sin filtro temporal")
        ALL,
        @Schema(description = "Ingresos filtrados por año específico")
        YEAR,
        @Schema(description = "Ingresos filtrados por mes y año específicos")
        MONTH,
        @Schema(description = "Ingresos de los últimos 30 días")
        LAST30
    }

    @PostMapping
    @Operation(
            summary = "Crear un nuevo ingreso",
            description = "Registra un nuevo ingreso en el sistema para el usuario autenticado. " +
                         "El ingreso debe incluir descripción, monto, fuente de ingreso y cuenta asociada."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ingreso creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o faltantes"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Fuente de ingreso o cuenta especificada no encontrada")
    })
    public ResponseEntity<Void> createIncome(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Datos del ingreso a crear", required = true)
            @Valid @RequestBody IncomeCreateDTO dto)
    {
        Long id = Long.parseLong(userId);
        logger.info("Creating {} income entries for user {}", 1, id);
        incomeService.createIncome(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * Actualiza un ingreso existente
     *
     * @param userId ID del usuario autenticado
     * @param incomeId ID del ingreso a actualizar
     * @param dto Datos actualizados del ingreso
     * @return Ingreso actualizado
     */
    @PutMapping("/{incomeId}")
    @Operation(
            summary = "Actualizar un ingreso existente",
            description = "Modifica los datos de un ingreso específico del usuario autenticado. " +
                         "Permite actualizar descripción, monto, fuente de ingreso y cuenta asociada."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ingreso actualizado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Ingreso no encontrado o no pertenece al usuario")
    })
    public ResponseEntity<IncomeResponseDTO> updateIncome(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único del ingreso a actualizar", required = true)
            @PathVariable Long incomeId,
            @Parameter(description = "Nuevos datos del ingreso", required = true)
            @Valid @RequestBody IncomeCreateDTO dto
    ) {
        Long id = Long.parseLong(userId);
        logger.info("Updating income {} for user {}", incomeId, id);
        IncomeResponseDTO updatedIncome = incomeService.updateIncome(id, incomeId, dto);
        return ResponseEntity.ok(updatedIncome);
    }

    /**
     * Elimina un ingreso existente
     *
     * @param userId ID del usuario autenticado
     * @param incomeId ID del ingreso a eliminar
     * @return Mensaje de confirmación
     */
    @DeleteMapping("/{incomeId}")
    @Operation(
            summary = "Eliminar un ingreso",
            description = "Elimina permanentemente un ingreso específico del usuario autenticado. " +
                         "Esta acción no se puede deshacer."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Ingreso eliminado exitosamente",
                    content = @Content(schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Ingreso no encontrado o no pertenece al usuario")
    })
    public ResponseEntity<Map<String, String>> deleteIncome(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único del ingreso a eliminar", required = true)
            @PathVariable Long incomeId)
    {
        Long id = Long.parseLong(userId);
        logger.info("Deleting income {} for user {}", incomeId, id);
        incomeService.deleteIncome(id, incomeId);
        return ResponseEntity.ok(Map.of("message", "Income deleted successfully"));
    }
}
