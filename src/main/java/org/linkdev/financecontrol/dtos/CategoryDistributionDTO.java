package org.linkdev.financecontrol.dtos;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Data Transfer Object for category distribution statistics.
 * Used to return expense distribution data grouped by categories.
 * This DTO provides both absolute amounts and percentage distributions.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class CategoryDistributionDTO {

    /**
     * Map of expenses grouped by category name.
     * Key: Category name, Value: Total expense amount for that category.
     */
    Map<String, BigDecimal> expensesByCategory;

    /**
     * Map of expense percentages grouped by category name.
     * Key: Category name, Value: Percentage of total expenses for that category.
     */
    Map<String, BigDecimal> percentagesByCategory;
}
