package org.linkdev.financecontrol.services.report;

import org.linkdev.financecontrol.dtos.*;
import org.springframework.data.domain.Pageable;

import java.time.Month;
import java.time.Year;
import java.time.YearMonth;
import java.util.List;

/**
 * Service interface for financial reporting and analytics operations.
 * Defines the contract for comprehensive financial analysis functionality including
 * transaction summaries, category distributions, income vs expense comparisons,
 * and trend analysis across different time periods.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
public interface ReportService {

    /**
     * Retrieves recent transactions for a specific user and period.
     * Combines both income and expense transactions into a unified view.
     *
     * @param userId the ID of the user whose transactions to retrieve
     * @param period the year-month period to analyze
     * @param pageable pagination information
     * @return List of recent transactions with unified transaction data
     */
    List<RecentTransactionsDTO> getRecentTransactions(Long userId, YearMonth period, Pageable pageable);

    /**
     * Generates a comprehensive monthly financial summary.
     * Includes total income, expenses, net balance, and key financial metrics.
     *
     * @param userId the ID of the user to generate summary for
     * @param period the year-month period to analyze
     * @return MonthlySummaryDTO containing complete monthly financial overview
     */
    MonthlySummaryDTO getMonthlySummary(Long userId, YearMonth period);
    
    /**
     * Analyzes expense distribution across different categories.
     * Provides both absolute amounts and percentage breakdowns by category.
     *
     * @param userId the ID of the user to analyze
     * @param period the year-month period to analyze
     * @return CategoryDistributionDTO containing category-wise expense analysis
     */
    CategoryDistributionDTO getCategoryDistribution(Long userId, YearMonth period);
    
    /**
     * Compares income versus expenses over a specified period.
     * Includes historical data for trend analysis and savings rate calculations.
     *
     * @param userId the ID of the user to analyze
     * @param period the main year-month period to focus on
     * @param months the number of months to include in historical comparison
     * @return IncomeExpenseComparisonDTO containing income vs expense analysis
     */
    IncomeExpenseComparisonDTO getIncomeVsExpense(Long userId, YearMonth period, int months);
    
    /**
     * Generates a comprehensive yearly financial overview.
     * Includes year-over-year comparisons and annual financial metrics.
     *
     * @param userId the ID of the user to analyze
     * @param year the year to generate overview for
     * @return YearlyOverviewDTO containing complete yearly financial analysis
     */
    YearlyOverviewDTO getYearlyOverview(Long userId, Year year);
    
    /**
     * Analyzes financial trends over a custom date range.
     * Provides detailed trend analysis between two specific periods.
     *
     * @param userId the ID of the user to analyze
     * @param fromPeriod the starting year-month period
     * @param toPeriod the ending year-month period
     * @return IncomeExpenseComparisonDTO containing trend analysis data
     */
    IncomeExpenseComparisonDTO getTrends(Long userId, YearMonth fromPeriod, YearMonth toPeriod);
}
