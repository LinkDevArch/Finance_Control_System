package org.linkdev.financecontrol.mapper;

import org.linkdev.financecontrol.domain.Goal;
import org.linkdev.financecontrol.domain.GoalDeposit;
import org.linkdev.financecontrol.domain.User;
import org.linkdev.financecontrol.dtos.FinancialGoalDepositCreateDTO;
import org.linkdev.financecontrol.dtos.FinancialGoalDepositResponseDTO;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface GoalDepositMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", source = "dto.createdAt")
    @Mapping(target = "user", source = "user")
    @Mapping(target = "goal", source = "goal")
    GoalDeposit toEntity (FinancialGoalDepositCreateDTO dto, User user, Goal goal);

    @Mapping(target = "createdAt", source = "createdAt")
    FinancialGoalDepositCreateDTO toCreateDTO (GoalDeposit deposit);

    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "goalId", source = "goal.id")
    FinancialGoalDepositResponseDTO toResponseDTO (GoalDeposit deposit);
}
