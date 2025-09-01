package org.linkdev.financecontrol.mapper;

import org.linkdev.financecontrol.domain.Debt;
import org.linkdev.financecontrol.domain.DebtPayment;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.DebtCreateDTO;
import org.linkdev.financecontrol.dtos.DebtPaymentResponseDTO;
import org.linkdev.financecontrol.dtos.DebtResponseDTO;
import org.linkdev.financecontrol.dtos.DebtUpdateDTO;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface DebtMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", source = "user")
    @Mapping(target = "payments", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "status", constant = "ACTIVE")
    @Mapping(target = "type", source = "dto.type")
    @Mapping(target = "currentAmount", source = "dto.initialAmount")
    Debt toEntity(DebtCreateDTO dto, User user);

    @Mapping(target = "paymentProgress", expression = "java(calculatePaymentProgress(entity))")
    DebtResponseDTO toDto(Debt entity);

    @Mapping(target = "debtId", source = "debt.id") // Agregando el mapeo de debtId
    DebtPaymentResponseDTO paymentToDto(DebtPayment payment);

    @Named("calculatePaymentProgress")
    default BigDecimal calculatePaymentProgress(Debt debt) {
        if (debt.getInitialAmount().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal paid = debt.getInitialAmount().subtract(debt.getCurrentAmount());
        return paid.multiply(BigDecimal.valueOf(100))
                .divide(debt.getInitialAmount(), 2, RoundingMode.HALF_UP);
    }

    List<DebtResponseDTO> toDtoList(List<Debt> entities);

    @Mapping(target = "id", ignore = true) // Ignorar ID durante actualización
    @Mapping(target = "initialAmount", ignore = true) // Ignorar monto inicial durante actualización
    @Mapping(target = "startDate", ignore = true) // Ignorar fecha de inicio durante actualización
    @Mapping(target = "user", ignore = true) // Ignorar usuario durante actualización
    @Mapping(target = "payments", ignore = true) // Ignorar pagos durante actualización
    @Mapping(target = "createdAt", ignore = true) // Ignorar fecha de creación durante actualización
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(DebtUpdateDTO dto, @MappingTarget Debt entity);
}
