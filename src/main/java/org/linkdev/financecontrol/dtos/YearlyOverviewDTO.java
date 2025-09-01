package org.linkdev.financecontrol.dtos;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.Map;

@Value
@Builder
public class YearlyOverviewDTO {
    int year;
    BigDecimal totalAnnualIncome;
    BigDecimal totalAnnualExpenses;
    BigDecimal annualSavings;
    BigDecimal annualSavingsRate;
    Map<String, BigDecimal> quarterlyIncome;
    Map<String, BigDecimal> quarterlyExpenses;
    Map<String, BigDecimal> monthlySavingsRate;
}
