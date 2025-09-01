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
import org.linkdev.financecontrol.dtos.IncomeSourceDTO;
import org.linkdev.financecontrol.dtos.IncomeSourceResponseDTO;
import org.linkdev.financecontrol.services.incomeSource.IncomeSourceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la gestión de fuentes de ingreso por usuario
 */
@RestController
@RequestMapping("/api/auth/income-sources")
@RequiredArgsConstructor
@Validated
@Tag(name = "Fuentes de Ingreso", description = "Endpoints para la administración de fuentes de ingreso del usuario")
@SecurityRequirement(name = "Bearer Authentication")
public class IncomeSourceController {

    private static final Logger logger = LoggerFactory.getLogger(IncomeSourceController.class);

    private final IncomeSourceService incomeSourceService;

    /**
     * Obtiene las fuentes de ingreso del usuario autenticado con paginación
     * @param userId ID del usuario autenticado (inyectado automáticamente)
     * @param page Número de página (0-indexed)
     * @param size Tamaño de la página
     * @param sortBy Campo por el cual ordenar
     * @param direction Dirección del ordenamiento (asc/desc)
     * @return Página de fuentes de ingreso del usuario
     */
    @GetMapping()
    @Operation(
            summary = "Obtener fuentes de ingreso del usuario",
            description = "Recupera todas las fuentes de ingreso creadas por el usuario autenticado con paginación y ordenamiento. " +
                         "Las fuentes de ingreso representan los orígenes de los ingresos como empleos, negocios, inversiones, etc."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de fuentes de ingreso obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<Page<IncomeSourceResponseDTO>> getIncomeSources(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Número de página (inicia en 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Campo para ordenar", schema = @Schema(allowableValues = {"name", "creationDate"}))
            @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "Dirección del ordenamiento", schema = @Schema(allowableValues = {"asc", "desc"}))
            @RequestParam(defaultValue = "asc") String direction) {

        Long id = Long.parseLong(userId);
        logger.info("Obteniendo fuentes de ingreso paginadas para el usuario: {}, página: {}, tamaño: {}",
                id, page, size);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.Direction.fromString(direction),
                sortBy
        );

        return ResponseEntity.ok(incomeSourceService.getIncomeSourcesByUser(id, pageable));
    }

    /**
     * Crea múltiples fuentes de ingreso para el usuario autenticado
     * @param userId ID del usuario autenticado (inyectado automáticamente)
     * @param source DTO con los datos de la fuente de ingreso a crear
     * @return Respuesta con estado 201 Created
     */
    @PostMapping()
    @Operation(
            summary = "Crear una nueva fuente de ingreso",
            description = "Registra una nueva fuente de ingreso en el sistema para el usuario autenticado. " +
                         "Las fuentes de ingreso permiten categorizar y organizar los diferentes orígenes de ingresos."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Fuente de ingreso creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o nombre de fuente duplicado"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<Void> createIncomeSources(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Datos de la fuente de ingreso a crear", required = true)
            @Valid @RequestBody IncomeSourceDTO source) {

        Long id = Long.parseLong(userId);
        logger.info("Creando fuente de ingreso {} para el usuario: {}", source.getName(), id);
        incomeSourceService.createIncomeSources(id, source);
        return ResponseEntity.ok().build();
    }

    /**
     * Actualiza una fuente de ingreso existente
     * @param userId ID del usuario autenticado
     * @param sourceId ID de la fuente de ingreso a actualizar
     * @param dto Datos actualizados de la fuente de ingreso
     * @return DTO con los datos actualizados
     */
    @PutMapping("/{sourceId}")
    @Operation(
            summary = "Actualizar una fuente de ingreso existente",
            description = "Modifica los datos de una fuente de ingreso específica del usuario autenticado. " +
                         "Permite actualizar nombre y descripción de la fuente de ingreso."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Fuente de ingreso actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Fuente de ingreso no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<IncomeSourceResponseDTO> updateIncomeSource(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la fuente de ingreso a actualizar", required = true)
            @PathVariable Long sourceId,
            @Parameter(description = "Nuevos datos de la fuente de ingreso", required = true)
            @Valid @RequestBody IncomeSourceDTO dto) {

        Long id = Long.parseLong(userId);
        logger.info("Actualizando fuente de ingreso {} para el usuario: {}", sourceId, id);
        IncomeSourceResponseDTO updated = incomeSourceService.updateIncomeSource(id, sourceId, dto);
        return ResponseEntity.ok(updated);
    }

    /**
     * Elimina una fuente de ingreso existente
     * @param userId ID del usuario autenticado
     * @param sourceId ID de la fuente de ingreso a eliminar
     * @return Mensaje de confirmación
     */
    @DeleteMapping("/{sourceId}")
    @Operation(
            summary = "Eliminar una fuente de ingreso",
            description = "Elimina permanentemente una fuente de ingreso específica del usuario autenticado. " +
                         "Esta acción puede afectar ingresos asociados y no se puede deshacer."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Fuente de ingreso eliminada exitosamente",
                    content = @Content(schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Fuente de ingreso no encontrada o no pertenece al usuario"),
            @ApiResponse(responseCode = "409", description = "Fuente de ingreso en uso, no se puede eliminar")
    })
    public ResponseEntity<Map<String, String>> deleteIncomeSource(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la fuente de ingreso a eliminar", required = true)
            @PathVariable Long sourceId) {

        Long id = Long.parseLong(userId);
        logger.info("Eliminando fuente de ingreso {} para el usuario: {}", sourceId, id);
        incomeSourceService.deleteIncomeSource(id, sourceId);
        return ResponseEntity.ok(Map.of("message", "Income source deleted successfully"));
    }
}
