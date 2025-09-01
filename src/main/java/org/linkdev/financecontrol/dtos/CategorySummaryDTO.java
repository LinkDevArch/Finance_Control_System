package org.linkdev.financecontrol.dtos;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

/**
 * Data Transfer Object for category summary statistics.
 * Used to return summarized expense data for individual categories.
 * This DTO provides expense amount and percentage for a specific category.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Value
@Builder
public class CategorySummaryDTO {

    /**
     * Name of the category.
     * This represents the category being summarized.
     */
    String category;

    /**
     * Total amount spent in this category.
     * This represents the sum of all expenses in this category.
     */
    BigDecimal amount;

    /**
     * Percentage of total expenses that this category represents.
     * This shows the relative weight of this category in overall expenses.
     */
    BigDecimal percentage;
}
