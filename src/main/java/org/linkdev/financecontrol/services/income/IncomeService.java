package org.linkdev.financecontrol.services.income;

import org.linkdev.financecontrol.dtos.IncomeCreateDTO;
import org.linkdev.financecontrol.dtos.IncomeResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IncomeService {
    /**
     * Encuentra ingresos filtrados por diferentes criterios
     */
    Page<IncomeResponseDTO> findIncomesByFilter(
            Long userId, String type, int year, Integer month, String sourceName, String accountName, Pageable pageable
    );

    /**
     * Crea nuevos ingresos para un usuario
     */
    void createIncome(Long userId, IncomeCreateDTO dto);

    /**
     * Actualiza un ingreso existente
     */
    IncomeResponseDTO updateIncome(Long userId, Long incomeId, IncomeCreateDTO dto);

    /**
     * Elimina un ingreso existente
     */
    void deleteIncome(Long userId, Long incomeId);
}