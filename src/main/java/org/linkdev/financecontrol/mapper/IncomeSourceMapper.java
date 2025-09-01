package org.linkdev.financecontrol.mapper;

import org.linkdev.financecontrol.domain.IncomeSource;
import org.linkdev.financecontrol.dtos.IncomeSourceDTO;
import org.linkdev.financecontrol.dtos.IncomeSourceResponseDTO;
import org.mapstruct.*;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = false))
public interface IncomeSourceMapper {
    @Mapping(target = "name", source = "name")
    @Mapping(target = "userId", source = "user.id")
    IncomeSourceDTO toDTO(IncomeSource entity);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    IncomeSourceResponseDTO toResponseDTO(IncomeSource entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true) // Se asignará en el servicio
    IncomeSource toEntity(IncomeSourceDTO dto);
}
