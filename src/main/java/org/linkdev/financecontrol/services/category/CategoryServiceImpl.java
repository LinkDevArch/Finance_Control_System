package org.linkdev.financecontrol.services.category;

import jakarta.persistence.EntityNotFoundException;
import org.linkdev.financecontrol.domain.Category;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.*;
import org.linkdev.financecontrol.exceptions.ResourceNotFoundException;
import org.linkdev.financecontrol.mapper.CategoryMapper;
import org.linkdev.financecontrol.repositories.CategoryRepository;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of CategoryService interface.
 * Provides concrete implementation for category-related business operations,
 * including category management, validation, and authorization checks.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Service
public class CategoryServiceImpl implements CategoryService{

    /**
     * Repository for category data access operations.
     */
    private final CategoryRepository categoryRepo;

    /**
     * Repository for user data access operations.
     */
    private final UserRepository userRepo;

    /**
     * Mapper for converting between Category entities and DTOs.
     */
    private final CategoryMapper categoryMapper;

    /**
     * Constructor for dependency injection.
     *
     * @param categoryRepository repository for category operations
     * @param userRepo repository for user operations
     * @param categoryMapper mapper for entity-DTO conversions
     */
    public CategoryServiceImpl(CategoryRepository categoryRepository, UserRepository userRepo, CategoryMapper categoryMapper) {
        this.categoryRepo = categoryRepository;
        this.userRepo = userRepo;
        this.categoryMapper = categoryMapper;
    }

    /**
     * {@inheritDoc}
     *
     * Retrieves categories with pagination support and converts to response DTOs.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<CategoryResponseDTO> getCategoriesByUser(Long userId, Pageable pageable) {
        // Get user categories with pagination
        Page<Category> categories = categoryRepo.findAllByUserId(userId, pageable);

        // Map to DTOs maintaining Page structure
        return categories.map(categoryMapper::toResponseDTO);
    }

    /**
     * {@inheritDoc}
     *
     * Creates a new category with validation to prevent duplicates and null values.
     */
    @Override
    @Transactional
    public void createCategory(Long id, CategoryCreateDTO dto) {
        // Get the user once
        User user = userRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Validate category data
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("category name cannot be null or blank");
        }

        if (categoryRepo.existsByNameAndUserId(dto.getName(), id)) {
            throw new IllegalArgumentException("category '" + dto.getName() + "' already exists");
        }

        // Create and save the category
        Category category = categoryMapper.toEntity(dto);
        category.setUser(user);
        categoryRepo.save(category);
    }

    /**
     * {@inheritDoc}
     *
     * Updates category with ownership verification and name validation.
     */
    @Override
    @Transactional
    public CategoryResponseDTO updateCategory(Long categoryId, Long userId, CategoryUpdateDTO dto) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));

        // Verify that the category belongs to the user
        if (!category.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You don't have permission to update this category");
        }

        // Update name if provided and not empty
        if (dto.getName() != null && !dto.getName().trim().isEmpty()) {
            category.setName(dto.getName());
        }

        return categoryMapper.toResponseDTO(categoryRepo.save(category));
    }

    /**
     * {@inheritDoc}
     *
     * Deletes category with ownership verification for security.
     */
    @Override
    public void deleteCategory(Long categoryId, Long userId) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));

        // Verify that the category belongs to the user
        if (!category.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You don't have permission to delete this category");
        }

        // Delete the category
        categoryRepo.delete(category);
    }
}
