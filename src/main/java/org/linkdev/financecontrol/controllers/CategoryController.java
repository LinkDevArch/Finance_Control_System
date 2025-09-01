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
import org.linkdev.financecontrol.dtos.CategoryCreateDTO;
import org.linkdev.financecontrol.dtos.CategoryResponseDTO;
import org.linkdev.financecontrol.dtos.CategoryUpdateDTO;
import org.linkdev.financecontrol.services.category.CategoryService;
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

@RestController
@RequestMapping("/api/auth/categories")
@RequiredArgsConstructor
@Validated
@Tag(name = "Gestión de Categorías", description = "Endpoints para la administración de categorías de gastos e ingresos")
@SecurityRequirement(name = "Bearer Authentication")
public class CategoryController {

    private static final Logger logger = LoggerFactory.getLogger(CategoryController.class);

    private final CategoryService categoryService;

    @GetMapping()
    @Operation(
            summary = "Obtener categorías del usuario",
            description = "Recupera todas las categorías creadas por el usuario autenticado con paginación y ordenamiento. " +
                         "Las categorías se utilizan para clasificar gastos e ingresos."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de categorías obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<Page<CategoryResponseDTO>> getCategories(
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
        logger.info("Fetching categories with pagination: page {}, size {}", page, size);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.Direction.fromString(direction),
                sortBy
        );

        return ResponseEntity.ok(categoryService.getCategoriesByUser(id, pageable));
    }

    @PostMapping()
    @Operation(
            summary = "Crear una nueva categoría",
            description = "Registra una nueva categoría en el sistema para el usuario autenticado. " +
                         "Las categorías permiten organizar y clasificar gastos e ingresos."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoría creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o nombre de categoría duplicado"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<Void> createCategory(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Datos de la categoría a crear", required = true)
            @Valid @RequestBody CategoryCreateDTO category) {
        Long id = Long.parseLong(userId);
        categoryService.createCategory(id, category);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar una categoría existente",
            description = "Modifica los datos de una categoría específica del usuario autenticado. " +
                         "Permite cambiar el nombre y descripción de la categoría."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoría actualizada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada o no pertenece al usuario")
    })
    public ResponseEntity<CategoryResponseDTO> updateCategory(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la categoría a actualizar", required = true)
            @PathVariable Long id,
            @Parameter(description = "Nuevos datos de la categoría", required = true)
            @Valid @RequestBody CategoryUpdateDTO categoryDTO) {
        Long userIdLong = Long.parseLong(userId);
        CategoryResponseDTO updatedCategory = categoryService.updateCategory(id, userIdLong, categoryDTO);
        return ResponseEntity.ok(updatedCategory);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar una categoría",
            description = "Elimina permanentemente una categoría específica del usuario autenticado. " +
                         "Esta acción no se puede deshacer y puede afectar gastos e ingresos asociados."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Categoría eliminada exitosamente",
                    content = @Content(schema = @Schema(implementation = Map.class))
            ),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada o no pertenece al usuario"),
            @ApiResponse(responseCode = "409", description = "Categoría en uso, no se puede eliminar")
    })
    public ResponseEntity<Map<String, String>> deleteCategory(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "ID único de la categoría a eliminar", required = true)
            @PathVariable Long id
    ) {
        Long userIdLong = Long.parseLong(userId);
        categoryService.deleteCategory(id, userIdLong);
        return ResponseEntity.ok(Map.of("message", "Category deleted successfully"));
    }
}
