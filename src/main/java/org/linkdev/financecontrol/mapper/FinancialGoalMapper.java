package org.linkdev.financecontrol.mapper;

import org.linkdev.financecontrol.domain.Goal;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.FinancialGoalCreateDTO;
import org.linkdev.financecontrol.dtos.FinancialGoalResponseDTO;
import org.linkdev.financecontrol.dtos.FinancialGoalUpdateDTO;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface FinancialGoalMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "status", constant = "IN_PROGRESS")
    @Mapping(target = "name", source = "dto.name") // Resolución explícita de
    Goal toEntity(FinancialGoalCreateDTO dto, User user);

    @Mapping(target = "status", source = "status", qualifiedByName = "mapStatus")
    @Mapping(target = "progressPercentage", expression = "java(calculateProgressPercentage(entity))")
    FinancialGoalResponseDTO toDto(Goal entity);

    @Named("calculateProgressPercentage")
    default BigDecimal calculateProgressPercentage(Goal goal) {
        if (goal.getTargetAmount().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return goal.getCurrentAmount()
                .multiply(BigDecimal.valueOf(100))
                .divide(goal.getTargetAmount(), 2, RoundingMode.HALF_UP);
    }

    @Named("mapStatus")
    default String mapStatus(Goal.GoalStatus status) {
        return status.name();
    }

    @Mapping(target = "id", ignore = true) // Ignorar ID durante actualización
    @Mapping(target = "user", ignore = true) // Ignorar usuario durante actualización
    @Mapping(target = "createdAt", ignore = true) // Ignorar fecha de creación durante actualización
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(FinancialGoalUpdateDTO dto, @MappingTarget Goal entity);
}
