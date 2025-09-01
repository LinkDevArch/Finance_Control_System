package org.linkdev.financecontrol.services.category;

import org.linkdev.financecontrol.dtos.CategoryCreateDTO;
import org.linkdev.financecontrol.dtos.CategoryDTO;
import org.linkdev.financecontrol.dtos.CategoryResponseDTO;
import org.linkdev.financecontrol.dtos.CategoryUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for category-related business operations.
 * Defines the contract for expense category management functionality including
 * creation, retrieval, updates, and deletion of user categories.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
public interface CategoryService {

    /**
     * Creates a new expense category for a specific user.
     *
     * @param userId   the ID of the user who will own the category
     * @param category the category creation data transfer object
     * @throws org.linkdev.financecontrol.exceptions.ResourceAlreadyExistsException if category name already exists for user
     */
    void createCategory(Long userId, CategoryCreateDTO category);

    /**
     * Retrieves all expense categories belonging to a specific user with pagination.
     *
     * @param userId  the ID of the user whose categories to retrieve
     * @param pageable pagination information
     * @return Page containing the user's categories
     */
    Page<CategoryResponseDTO> getCategoriesByUser(Long userId, Pageable pageable);

    /**
     * Updates an existing expense category for a specific user.
     *
     * @param categoryId the ID of the category to update
     * @param userId     the ID of the user who owns the category
     * @param categoryDTO the category update data transfer object
     * @return CategoryResponseDTO containing the updated category information
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if category not found
     * @throws org.linkdev.financecontrol.exceptions.ResourceAlreadyExistsException if new category name already exists
     */
    CategoryResponseDTO updateCategory(Long categoryId, Long userId, CategoryUpdateDTO categoryDTO);

    /**
     * Deletes an expense category for a specific user.
     *
     * @param categoryId the ID of the category to delete
     * @param userId     the ID of the user who owns the category
     * @throws org.linkdev.financecontrol.exceptions.ResourceNotFoundException if category not found
     */
    void deleteCategory(Long categoryId, Long userId);
}
