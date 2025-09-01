package org.linkdev.financecontrol.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ResourceAlreadyExistsException extends RuntimeException {
    /**
     * Crea una excepción con un mensaje personalizado.
     * @param message Mensaje de error
     */
    public ResourceAlreadyExistsException(String message) {
        super(message);
    }

    /**
     * Crea una excepción con un mensaje y una causa.
     * @param message Mensaje de error
     * @param cause Causa de la excepción
     */
    public ResourceAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Crea una excepción indicando el recurso, el campo y el valor que no se encontró.
     * @param resourceName Nombre del recurso
     * @param fieldName Nombre del campo
     * @param fieldValue Valor del campo
     */
    public ResourceAlreadyExistsException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s El recurso ya existe %s : '%s'", resourceName, fieldName, fieldValue));
    }
}
