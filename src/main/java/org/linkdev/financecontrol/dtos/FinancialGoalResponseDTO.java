package org.linkdev.financecontrol.dtos;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Value
@Builder
public class FinancialGoalResponseDTO {
    Long id;
    String name;
    String description;
    BigDecimal targetAmount;
    BigDecimal currentAmount;
    LocalDate startDate;
    LocalDate targetDate;
    String status;
    LocalDateTime createdAt;

    @Builder.Default
    BigDecimal progressPercentage = BigDecimal.ZERO;
}
