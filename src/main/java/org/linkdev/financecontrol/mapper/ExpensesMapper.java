package org.linkdev.financecontrol.mapper;

import org.linkdev.financecontrol.domain.Expenses;
import org.linkdev.financecontrol.dtos.ExpensesCreateDTO;
import org.linkdev.financecontrol.dtos.ExpensesDTO;
import org.mapstruct.*;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = false))
public interface ExpensesMapper {
    // Solo mapea los campos PRIMITIVOS / directos
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "category", ignore = true)
    Expenses toEntity(ExpensesCreateDTO dto);

    // Mapea de entidad a DTO incluyendo nombre e id de categoría
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    ExpensesDTO toDTO(Expenses entity);
}