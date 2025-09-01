package org.linkdev.financecontrol.mapper;

import org.linkdev.financecontrol.domain.Account;
import org.linkdev.financecontrol.dtos.AccountCreateDTO;
import org.linkdev.financecontrol.dtos.AccountDTO;
import org.linkdev.financecontrol.dtos.AccountUpdateDTO;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = false))
public interface AccountMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    Account toEntity(AccountCreateDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    Account toEntity(AccountUpdateDTO dto);

    AccountDTO toDTO(Account entity);
}
