package org.linkdev.financecontrol.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Excepción personalizada para recursos no encontrados en la aplicación.
 * Lanza un error 404 (NOT_FOUND) cuando un recurso solicitado no existe.
 */
@Getter
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;

    /**
     * Constructor para crear una excepción de recurso no encontrado
     *
     * @param resourceName Nombre del recurso (ej: "Category", "User", "Account")
     * @param fieldName Nombre del campo por el que se buscó (ej: "id", "name")
     * @param fieldValue Valor del campo que se buscó
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s with %s '%s' not found", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    /**
     * Constructor alternativo con mensaje personalizado
     */
    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = "Resource";
        this.fieldName = "unknown";
        this.fieldValue = "unknown";
    }

}