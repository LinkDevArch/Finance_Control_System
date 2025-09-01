package org.linkdev.financecontrol.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.dtos.*;
import org.linkdev.financecontrol.services.report.ReportService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Year;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth/reports")
@Tag(name = "Reportes Financieros", description = "Endpoints para la generación de reportes y análisis financieros del usuario")
@SecurityRequirement(name = "Bearer Authentication")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/recent-transactions")
    @Operation(
            summary = "Obtener transacciones recientes",
            description = "Recupera las transacciones financieras más recientes del usuario con paginación. " +
                         "Incluye tanto gastos como ingresos organizados cronológicamente para un período específico."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de transacciones recientes obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<List<RecentTransactionsDTO>> getRecentTransactions(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Período para filtrar transacciones (formato: YYYY-MM, por defecto mes actual)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") YearMonth period,
            @Parameter(description = "Número de página (inicia en 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Campo para ordenar")
            @RequestParam(defaultValue = "creationDate") String sortBy,
            @Parameter(description = "Dirección del ordenamiento")
            @RequestParam(defaultValue = "asc") String direction) {

        // Si no se proporciona un período, usar el mes actual
        if (period == null) {
            period = YearMonth.now();
        }
        Long id = Long.parseLong(userId); // Convertir el userId a

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.Direction.fromString(direction),
                sortBy
        );

        List<RecentTransactionsDTO> transactions = reportService.getRecentTransactions(id, period, pageable);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/monthly-summary")
    @Operation(
            summary = "Obtener resumen mensual",
            description = "Genera un resumen financiero completo para un mes específico, incluyendo " +
                         "totales de ingresos, gastos, balance neto y comparaciones con períodos anteriores."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Resumen mensual generado exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<MonthlySummaryDTO> getMonthlySummary(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Período del resumen (formato: YYYY-MM, por defecto mes actual)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth period) {

        // Si no se proporciona un período, usar el mes actual
        if (period == null) {
            period = YearMonth.now();
        }
        Long id = Long.parseLong(userId); // Convertir el userId a Long
        MonthlySummaryDTO summary = reportService.getMonthlySummary(id, period);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/category-distribution")
    @Operation(
            summary = "Obtener distribución por categorías",
            description = "Analiza la distribución de gastos por categorías para un período específico, " +
                         "proporcionando porcentajes y montos totales por cada categoría utilizada."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Distribución por categorías calculada exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<CategoryDistributionDTO> getCategoryDistribution(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Período para el análisis (formato: YYYY-MM, por defecto mes actual)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth period) {

        Long id = Long.parseLong(userId);
        // Si no se proporciona un período, usar el mes actual
        if (period == null) {
            period = YearMonth.now();
        }

        CategoryDistributionDTO distribution = reportService.getCategoryDistribution(id, period);
        return ResponseEntity.ok(distribution);
    }

    @GetMapping("/income-vs-expense")
    @Operation(
            summary = "Comparación ingresos vs gastos",
            description = "Genera un análisis comparativo entre ingresos y gastos para múltiples meses, " +
                         "mostrando tendencias y balances netos período por período."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Comparación generada exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<IncomeExpenseComparisonDTO> getIncomeVsExpense(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Período de inicio para la comparación (formato: YYYY-MM, por defecto mes actual)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth period,
            @Parameter(description = "Número de meses a incluir en la comparación")
            @RequestParam(defaultValue = "6") int months) {
        Long id = Long.parseLong(userId);
        // Si no se proporciona un período, usar el mes actual
        if (period == null) {
            period = YearMonth.now();
        }

        IncomeExpenseComparisonDTO comparison = reportService.getIncomeVsExpense(id, period, months);
        return ResponseEntity.ok(comparison);
    }

    @GetMapping("/trends")
    @Operation(
            summary = "Análisis de tendencias financieras",
            description = "Analiza las tendencias financieras del usuario en un rango de fechas específico, " +
                         "identificando patrones de crecimiento, estacionalidad y comportamientos financieros."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Análisis de tendencias generado exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<IncomeExpenseComparisonDTO> getTrends(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Período de inicio del análisis (formato: YYYY-MM, por defecto 11 meses atrás)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth fromPeriod,
            @Parameter(description = "Período final del análisis (formato: YYYY-MM, por defecto mes actual)")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth toPeriod) {

        Long id = Long.parseLong(userId);
        // Si no se proporcionan períodos, usar los últimos 12 meses
        if (fromPeriod == null) {
            fromPeriod = YearMonth.now().minusMonths(11); // 12 meses atrás
        }

        if (toPeriod == null) {
            toPeriod = YearMonth.now();
        }

        IncomeExpenseComparisonDTO trends = reportService.getTrends(id, fromPeriod, toPeriod);
        return ResponseEntity.ok(trends);
    }

    @GetMapping("/yearly-overview")
    @Operation(
            summary = "Resumen anual completo",
            description = "Genera un resumen financiero integral para un año completo, incluyendo " +
                         "totales anuales, promedios mensuales, metas alcanzadas y análisis de rendimiento financiero."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Resumen anual generado exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token de autenticación inválido o expirado")
    })
    public ResponseEntity<YearlyOverviewDTO> getYearlyOverview(
            @Parameter(hidden = true) @AuthenticationPrincipal String userId,
            @Parameter(description = "Año para el resumen (por defecto año actual)")
            @RequestParam(required = false) Integer year) {

        Long id = Long.parseLong(userId);
        // Si no se proporciona un año, usar el año actual
        Year selectedYear = (year != null) ? Year.of(year) : Year.now();

        YearlyOverviewDTO overview = reportService.getYearlyOverview(id, selectedYear);
        return ResponseEntity.ok(overview);
    }
}
