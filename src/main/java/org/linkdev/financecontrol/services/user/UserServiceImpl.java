package org.linkdev.financecontrol.services.user;

import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.UserDTO;
import org.linkdev.financecontrol.exceptions.ResourceNotFoundException;
import org.linkdev.financecontrol.mapper.UserMapper;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Implementation of UserService interface.
 * Provides concrete implementation for user-related business operations,
 * including user retrieval and profile management functionality.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    /**
     * Repository for user data access operations.
     */
    private final UserRepository userRepo;

    /**
     * Mapper for converting between User entities and UserDTO objects.
     */
    private final UserMapper mapper;

    /**
     * {@inheritDoc}
     *
     * Retrieves a user from the database by ID and converts it to a DTO.
     */
    @Override
    public UserDTO getUserById(Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User","id", id));
        return mapper.toDTO(user);
    }

    /**
     * {@inheritDoc}
     *
     * Updates user information in the database. Currently only supports
     * updating the user's name field.
     */
    @Override
    public UserDTO updateUserInfo(UserDTO userDTO) {
        User user = userRepo.findById(userDTO.getId())
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userDTO.getId()));
        user.setName(userDTO.getName());
        return mapper.toDTO(user);
    }
}