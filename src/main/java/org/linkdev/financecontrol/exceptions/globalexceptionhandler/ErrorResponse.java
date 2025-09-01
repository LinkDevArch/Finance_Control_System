package org.linkdev.financecontrol.exceptions.globalexceptionhandler;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Clase para estructurar la respuesta de error en la API.
 * Incluye un mensaje general, un código de error específico y una lista de errores detallados.
 */
@Value
@Builder
public class ErrorResponse {
    @Builder.Default
    String errorId = UUID.randomUUID().toString();

    String errorCode;
    String message;
    List<String> errors;

    @Builder.Default
    LocalDateTime timestamp = LocalDateTime.now();
}
