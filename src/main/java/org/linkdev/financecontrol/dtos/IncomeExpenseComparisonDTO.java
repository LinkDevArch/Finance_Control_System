package org.linkdev.financecontrol.dtos;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

/**
 * Data Transfer Object for income vs expense comparison statistics.
 * Used to return comparative analysis between income and expenses over time.
 * This DTO provides financial overview and trends analysis.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class IncomeExpenseComparisonDTO {

    /**
     * The period (year and month) for which this comparison is generated.
     * This represents the main period being analyzed.
     */
    YearMonth period;

    /**
     * Total income for the specified period.
     * This represents the sum of all income received.
     */
    BigDecimal totalIncome;

    /**
     * Total expenses for the specified period.
     * This represents the sum of all expenses incurred.
     */
    BigDecimal totalExpenses;

    /**
     * Net balance (income minus expenses) for the period.
     * This shows whether there was a surplus or deficit.
     */
    BigDecimal netBalance;

    /**
     * Savings rate as a percentage of income.
     * This indicates what percentage of income was saved.
     */
    BigDecimal savingsRate;

    /**
     * Monthly comparison data for trend analysis.
     * Key: YearMonth, Value: Comparison data for that month.
     */
    Map<YearMonth, ComparisonDataPoint> monthlyComparison;

    /**
     * Data Transfer Object for individual comparison data points.
     * Represents financial data for a specific month in the comparison.
     */
    @Value
    @Builder
    public static class ComparisonDataPoint {

        /**
         * Total income for this specific month.
         */
        BigDecimal income;

        /**
         * Total expenses for this specific month.
         */
        BigDecimal expenses;

        /**
         * Net balance (income minus expenses) for this specific month.
         */
        BigDecimal balance;
    }
}
