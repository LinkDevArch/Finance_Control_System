package org.linkdev.financecontrol.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ExpenseExportDTO(
        String description,
        BigDecimal amount,
        String categoryName,
        LocalDateTime creationDate
        )
{ }