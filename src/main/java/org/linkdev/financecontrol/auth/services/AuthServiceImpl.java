package org.linkdev.financecontrol.auth.services;

import org.linkdev.financecontrol.auth.authdtos.UserLoginDTO;
import org.linkdev.financecontrol.auth.authdtos.UserRegisterDTO;
import org.linkdev.financecontrol.exceptions.UserAlreadyExistsException;
import org.linkdev.financecontrol.mapper.UserMapper;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Implementación de AuthService para la autenticación y registro de usuarios.
 * Encapsula la lógica de registro y validación de usuarios.
 */
@Service
public class AuthServiceImpl implements AuthService{

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registra un nuevo usuario, lanzando excepción si el email ya existe.
     * @param user DTO con los datos de registro
     * @throws UserAlreadyExistsException si el usuario ya existe
     */
    @Override
    public void registerUser(UserRegisterDTO user) throws UserAlreadyExistsException {
        if (userRepository.existsByEmail(user.getEmail())){
            throw new UserAlreadyExistsException("User already exists");
        }

        // Creamos una nueva instancia con la contraseña cifrada en lugar de modificar la original
        UserRegisterDTO userWithEncodedPassword = user.withPassword(passwordEncoder.encode(user.getPassword()));

        userRepository.save(userMapper.userRegisterDTOToUser(userWithEncodedPassword));
    }
}
