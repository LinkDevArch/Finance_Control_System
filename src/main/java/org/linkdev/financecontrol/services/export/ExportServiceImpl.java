package org.linkdev.financecontrol.services.export;

import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.dtos.DebtExportDTO;
import org.linkdev.financecontrol.dtos.ExpenseExportDTO;
import org.linkdev.financecontrol.dtos.IncomeExportDTO;
import org.linkdev.financecontrol.repositories.DebtRepository;
import org.linkdev.financecontrol.repositories.ExpensesRepository;
import org.linkdev.financecontrol.repositories.IncomeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportServiceImpl implements ExportService{

    private final ExpensesRepository expensesRepository;
    private final IncomeRepository incomesRepository;
    private final DebtRepository debtsRepository;
    private final OdsExportService calcSheetService;

    @Override
    @Transactional(readOnly = true)
    public byte[] exportFinancialDataSheet(Long userId) {
        return calcSheetService.buildDebtsWithPaymentsWorkbook(
                getIncomes(userId),
                getExpenses(userId),
                getDebts(userId)
        );
    }

    private List<IncomeExportDTO> getIncomes(Long userId) {
        return incomesRepository.findAllByUserIdOrderByCreationDateDesc(userId).stream().map(exp ->
            new IncomeExportDTO(
                    exp.getDescription(),
                    exp.getAmount(),
                    exp.getSource().getName(),
                    exp.getAccount().getName(),
                    exp.getCreationDate()
            )
            ).toList();
    }

    private List<ExpenseExportDTO> getExpenses(Long userId) {
        return expensesRepository.findAllByUserIdOrderByCreationDateDesc(userId).stream().map(exp ->
            new ExpenseExportDTO(
                exp.getDescription(),
                exp.getAmount(),
                exp.getCategory().getName(),
                exp.getCreationDate()
            )
            ).toList();
    }

    private List<DebtExportDTO> getDebts(Long userId) {
        return debtsRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream().map(exp ->
                new DebtExportDTO(
                        exp.getDescription(),
                        exp.getInitialAmount(),
                        exp.getCurrentAmount(),
                        exp.getInterestRate(),
                        exp.getType().name(),
                        exp.getCreditorName(),
                        exp.getStartDate(),
                        exp.getDueDate(),
                        exp.getStatus().name()
                )
        ).toList();
    }

}
