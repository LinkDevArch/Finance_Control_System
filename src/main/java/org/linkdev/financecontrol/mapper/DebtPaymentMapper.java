package org.linkdev.financecontrol.mapper;

import org.linkdev.financecontrol.domain.Debt;
import org.linkdev.financecontrol.domain.DebtPayment;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.DebtPaymentCreateDTO;
import org.linkdev.financecontrol.dtos.DebtPaymentResponseDTO;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface DebtPaymentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", source = "user")
    @Mapping(target = "debt", source = "debt")
    DebtPayment toEntity(DebtPaymentCreateDTO dto, Debt debt, User user);

    @Mapping(target = "debtId", source = "debt.id")
    DebtPaymentResponseDTO toDto(DebtPayment payment);

    List<DebtPaymentResponseDTO> toDtoList(List<DebtPayment> payments);
}
