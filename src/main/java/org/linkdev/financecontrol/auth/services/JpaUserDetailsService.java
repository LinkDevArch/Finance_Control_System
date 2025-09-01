package org.linkdev.financecontrol.auth.services;

import org.linkdev.financecontrol.auth.services.custom.CustomUserDetails;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio personalizado de UserDetailsService para autenticación con Spring Security.
 * Permite cargar usuarios desde la base de datos usando su email.
 */
@Service
public class JpaUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public JpaUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Carga un usuario por su email para autenticación.
     * @param email Email del usuario
     * @return UserDetails con los datos mínimos para autenticación
     * @throws UsernameNotFoundException si el usuario no existe
     */
    @Transactional(readOnly = true)
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        return new CustomUserDetails(
                user.getId(),
                user.getEmail(),
                user.getPassword()
        );
    }
}
