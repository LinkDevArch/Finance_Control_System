package org.linkdev.financecontrol.services.incomeSource;

import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.domain.IncomeSource;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.IncomeSourceDTO;
import org.linkdev.financecontrol.dtos.IncomeSourceResponseDTO;
import org.linkdev.financecontrol.exceptions.ResourceNotFoundException;
import org.linkdev.financecontrol.mapper.IncomeSourceMapper;
import org.linkdev.financecontrol.repositories.IncomeSourceRepository;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of IncomeSourceService interface.
 * Provides concrete implementation for income source-related business operations,
 * including income source management, validation, and authorization checks.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
public class IncomeSourceServiceImpl implements IncomeSourceService {

    /**
     * Repository for income source data access operations.
     */
    private final IncomeSourceRepository incomeSourceRepository;

    /**
     * Repository for user data access operations.
     */
    private final UserRepository userRepository;

    /**
     * Mapper for converting between IncomeSource entities and DTOs.
     */
    private final IncomeSourceMapper incomeSourceMapper;

    /**
     * {@inheritDoc}
     *
     * Creates income source with validation to prevent duplicates and null values.
     */
    @Override
    @Transactional
    public void createIncomeSources(Long userId, IncomeSourceDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Source name cannot be null or blank");
        }

        if (incomeSourceRepository.existsByNameAndUserId(dto.getName(), userId)) {
            throw new IllegalArgumentException("Source '" + dto.getName() + "' already exists");
        }

        IncomeSource source = incomeSourceMapper.toEntity(dto);
        source.setUser(user);
        incomeSourceRepository.save(source);
    }

    /**
     * {@inheritDoc}
     *
     * Retrieves income sources with pagination support and converts to response DTOs.
     */
    @Override
    @Transactional(readOnly = true)
    public Page<IncomeSourceResponseDTO> getIncomeSourcesByUser(Long userId, Pageable pageable) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        Page<IncomeSource> incomeSources = incomeSourceRepository.findByUserId(userId, pageable);
        return incomeSources.map(incomeSourceMapper::toResponseDTO);
    }

    /**
     * {@inheritDoc}
     *
     * Updates income source with ownership verification and name validation.
     */
    @Override
    @Transactional
    public IncomeSourceResponseDTO updateIncomeSource(Long userId, Long incomeSourceId, IncomeSourceDTO incomeSourceDTO) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        IncomeSource incomeSource = incomeSourceRepository.findById(incomeSourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Income source", "id", incomeSourceId));

        // Verify that the income source belongs to the user
        if (!incomeSource.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You don't have permission to update this income source");
        }

        // Update name if provided and not empty
        if (incomeSourceDTO.getName() != null && !incomeSourceDTO.getName().trim().isEmpty()) {
            incomeSource.setName(incomeSourceDTO.getName());
        }

        IncomeSource updatedIncomeSource = incomeSourceRepository.save(incomeSource);
        return incomeSourceMapper.toResponseDTO(updatedIncomeSource);
    }

    /**
     * {@inheritDoc}
     *
     * Deletes income source with ownership verification for security.
     */
    @Override
    @Transactional
    public void deleteIncomeSource(Long userId, Long incomeSourceId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }

        IncomeSource incomeSource = incomeSourceRepository.findById(incomeSourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Income source", "id", incomeSourceId));

        // Verify that the income source belongs to the user
        if (!incomeSource.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You don't have permission to delete this income source");
        }
        incomeSourceRepository.delete(incomeSource);
    }
}
