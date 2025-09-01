package org.linkdev.financecontrol.auth.services;

import org.linkdev.financecontrol.auth.authdtos.UserRegisterDTO;
import org.linkdev.financecontrol.exceptions.UserAlreadyExistsException;

/**
 * Servicio de autenticación para registro y login de usuarios.
 * Define las operaciones principales de autenticación.
 */
public interface AuthService {

    /**
     * Registra un nuevo usuario en el sistema.
     * @param user DTO con los datos de registro
     * @throws UserAlreadyExistsException si el usuario ya existe
     */
    void registerUser(UserRegisterDTO user) throws UserAlreadyExistsException;

//    boolean loginUser(UserLoginDTO user);

}
