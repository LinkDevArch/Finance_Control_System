package org.linkdev.financecontrol.services.incomeSource;

import org.linkdev.financecontrol.dtos.IncomeSourceDTO;
import org.linkdev.financecontrol.dtos.IncomeSourceResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service interface for income source-related business operations.
 * Defines the contract for income source management functionality including
 * creation, retrieval, updates, and deletion of user income sources.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
public interface IncomeSourceService {
    /**
     * Creates a new income source for a specific user.
     *
     * @param userId the ID of the user who will own the income source
     * @param incomeSource the income source data transfer object
     * @throws org.linkdev.financecontrol.exceptions.ResourceAlreadyExistsException if income source name already exists for user
     */
    void createIncomeSources(Long userId, IncomeSourceDTO incomeSource);

    /**
     * Retrieves all income sources belonging to a specific user with pagination.
     *
     * @param userId the ID of the user whose income sources to retrieve
     * @param pageable pagination information
     * @return Page containing the user's income sources
     */
    Page<IncomeSourceResponseDTO> getIncomeSourcesByUser(Long userId, Pageable pageable);

    /**
     * Updates an existing income source for a specific user.
     *
     * @param userId the ID of the user who owns the income source
     * @param incomeSourceId the ID of the income source to update
     * @param incomeSourceDTO the income source update data transfer object
     * @return IncomeSourceResponseDTO containing the updated income source information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if income source not found
     * @throws org.linkdev.financecontrol.exceptions.ResourceAlreadyExistsException if new income source name already exists
     */
    IncomeSourceResponseDTO updateIncomeSource(Long userId, Long incomeSourceId, IncomeSourceDTO incomeSourceDTO);

    /**
     * Deletes an income source for a specific user.
     *
     * @param userId the ID of the user who owns the income source
     * @param incomeSourceId the ID of the income source to delete
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if income source not found
     */
    void deleteIncomeSource(Long userId, Long incomeSourceId);
}
