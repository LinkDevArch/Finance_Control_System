package org.linkdev.financecontrol.dtos;


import java.math.BigDecimal;
import java.time.LocalDate;

public record DebtExportDTO(
        String description,
        BigDecimal initialAmount,
        BigDecimal currentAmount,
        BigDecimal interestRate,
        String typeName,
        String creditorName,
        LocalDate startDate,
        LocalDate dueDate,
        String status
) {
}
