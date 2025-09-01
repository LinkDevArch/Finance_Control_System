package org.linkdev.financecontrol.dtos;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

@Value
@Builder
public class MonthlySummaryDTO {
    YearMonth period;
    BigDecimal totalIncome;
    BigDecimal totalExpenses;
    BigDecimal balance;
    BigDecimal savingsRate;
    List<CategorySummaryDTO> topExpenseCategories;
    List<CategorySummaryDTO> topIncomeCategories;
}
