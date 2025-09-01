package org.linkdev.financecontrol.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record IncomeExportDTO(
        String description,
        BigDecimal amount,
        String incomeSourceName,
        String accountName,
        LocalDateTime creationDate) {
}
