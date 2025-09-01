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
import org.linkdev.financecontrol.services.export.ExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth/exports")
@Tag(name = "Exportación de Datos", description = "Endpoints para la exportación de datos financieros a diferentes formatos")
@SecurityRequirement(name = "Bearer Authentication")
public class ExportDataController {

    private final ExportService exportService;

    @GetMapping("/calc-sheet")
    @Operation(
            summary = "Exportar datos financieros a hoja de cálculo",
            description = "Genera y descarga un archivo de hoja de cálculo (.ods) que contiene todos los datos financieros " +
                         "del usuario autenticado. Incluye gastos, ingresos, deudas, metas financieras y resúmenes organizados " +
                         "en múltiples hojas de trabajo para análisis detallado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Archivo de hoja de cálculo generado y descargado exitosamente",
                    content = @Content(
                            mediaType = "application/vnd.oasis.opendocument.spreadsheet",
                            schema = @Schema(type = "string", format = "binary")
                    )
            ),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor al generar el archivo")
    })
    public ResponseEntity<byte[]> exportMultiSheet(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId) {
        Long id = Long.parseLong(userId);
        String filename = "datos_usuario_" + userId + "_"+ Instant.now().toString() + ".ods";
        byte[] file = exportService.exportFinancialDataSheet(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.oasis.opendocument.spreadsheet"))
                .body(file);
    }
}
