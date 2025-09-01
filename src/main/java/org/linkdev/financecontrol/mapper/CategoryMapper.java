package org.linkdev.financecontrol.mapper;

import org.linkdev.financecontrol.domain.Category;
import org.linkdev.financecontrol.dtos.*;
import org.mapstruct.*;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = false))
public interface CategoryMapper {
    // Método legacy para mantener compatibilidad
    @Mapping(target = "name", source = "name")
    @Mapping(target = "userId", source = "user.id")
    CategoryDTO toDTO(Category entity);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    CategoryResponseDTO toResponseDTO(Category entity);

    // Nuevos métodos para los DTOs específicos
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true) // Se asignará en el servicio
    Category toEntity(CategoryCreateDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true) // Se asignará en el servicio
    Category toEntity(CategoryUpdateDTO dto);

    // Método legacy para mantener compatibilidad
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true) // Se asignará en el servicio
    Category toEntity(CategoryDTO categoryDTO);
}