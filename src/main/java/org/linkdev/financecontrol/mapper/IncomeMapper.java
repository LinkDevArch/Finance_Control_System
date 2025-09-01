package org.linkdev.financecontrol.mapper;

import org.linkdev.financecontrol.domain.Income;
import org.linkdev.financecontrol.dtos.IncomeCreateDTO;
import org.linkdev.financecontrol.dtos.IncomeResponseDTO;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = false))
public interface IncomeMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "account", ignore = true)  // Se manejará manualmente en el servicio
    @Mapping(target = "source", ignore = true)   // Se manejará manualmente en el servicio
    Income toEntity(IncomeCreateDTO income);

    @Mapping(target = "sourceName", source = "source.name")
    @Mapping(target = "accountName", source = "account.name")  // Mapear desde account.name
    IncomeResponseDTO toDTO(Income income);
}
