package org.linkdev.financecontrol.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Excepción personalizada para indicar que un usuario ya existe en el sistema.
 * Lanza un error 400 (BAD_REQUEST) cuando se intenta registrar un usuario duplicado.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class UserAlreadyExistsException extends RuntimeException {
    /**
     * Crea una excepción con un mensaje personalizado.
     * @param message Mensaje de error
     */
    public UserAlreadyExistsException(String message) {
        super(message);
    }

    /**
     * Crea una excepción con un mensaje y una causa.
     * @param message Mensaje de error
     * @param cause Causa de la excepción
     */
    public UserAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Crea una excepción indicando el recurso, el campo y el valor duplicado.
     * @param resourceName Nombre del recurso
     * @param fieldName Nombre del campo
     * @param fieldValue Valor duplicado
     */
    public UserAlreadyExistsException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s ya existe con %s : '%s'", resourceName, fieldName, fieldValue));
    }
}
