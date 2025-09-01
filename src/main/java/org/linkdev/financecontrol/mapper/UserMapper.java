package org.linkdev.financecontrol.mapper;

import org.linkdev.financecontrol.auth.authdtos.UserRegisterDTO;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.UserDTO;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = false))
public interface UserMapper {
    UserDTO toDTO(User entity);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "enabled", source = "enabled")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "password", ignore = true)  // Generalmente no queremos mapear la contraseña desde un DTO
    User toEntity(UserDTO userDTO);

    @Mapping(target = "password", source = "password")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "enabled", constant = "true")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    User userRegisterDTOToUser(UserRegisterDTO dto);
}