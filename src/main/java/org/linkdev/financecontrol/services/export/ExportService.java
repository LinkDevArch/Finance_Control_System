package org.linkdev.financecontrol.services.export;

import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

public interface ExportService {
    byte[] exportFinancialDataSheet (Long userId);
}
