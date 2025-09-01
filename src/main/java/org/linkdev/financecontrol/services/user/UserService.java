package org.linkdev.financecontrol.services.user;

import org.linkdev.financecontrol.dtos.UserDTO;

/**
 * Service interface for user-related business operations.
 * Defines the contract for user management functionality including
 * user retrieval and profile updates.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
public interface UserService {

    /**
     * Retrieves a user by their unique identifier.
     *
     * @param id the unique identifier of the user
     * @return UserDTO containing user information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if user not found
     */
    UserDTO getUserById(Long id);

    /**
     * Updates user information with the provided data.
     *
     * @param userDTO the user data transfer object containing updated information
     * @return UserDTO containing the updated user information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if user not found
     */
    UserDTO updateUserInfo(UserDTO userDTO);
}
