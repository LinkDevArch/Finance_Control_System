package org.linkdev.financecontrol.services.report;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.linkdev.financecontrol.domain.Expenses;
import org.linkdev.financecontrol.domain.Income;
import org.linkdev.financecontrol.dtos.*;
import org.linkdev.financecontrol.exceptions.ResourceNotFoundException;
import org.linkdev.financecontrol.repositories.ExpensesRepository;
import org.linkdev.financecontrol.repositories.IncomeRepository;
import org.linkdev.financecontrol.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ExpensesRepository expensesRepository;
    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;

    // Inner class to hold financial summary data
    @Getter
    private static class FinancialSummary {
        private final List<Expenses> expenses;
        private final List<Income> incomes;
        private final BigDecimal totalExpenses;
        private final BigDecimal totalIncome;
        private final BigDecimal balance;
        private final BigDecimal savingsRate;

        public FinancialSummary(List<Expenses> expenses, List<Income> incomes) {
            this.expenses = expenses;
            this.incomes = incomes;
            this.totalExpenses = expenses.stream()
                    .map(Expenses::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            this.totalIncome = incomes.stream()
                    .map(Income::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            this.balance = totalIncome.subtract(totalExpenses);
            this.savingsRate = totalIncome.compareTo(BigDecimal.ZERO) > 0
                    ? balance.divide(totalIncome, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;
        }

    }

    private FinancialSummary getFinancialSummary(Long userId, LocalDate startDate, LocalDate endDate) {
        // Convert LocalDate to LocalDateTime for repository queries
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        List<Expenses> expenses = expensesRepository.findByUserIdAndCreationDateBetween(userId, startDateTime, endDateTime);
        List<Income> incomes = incomeRepository.findByUserIdAndCreationDateBetween(userId, startDateTime, endDateTime);
        return new FinancialSummary(expenses, incomes);
    }

    private Map<String, BigDecimal> groupExpensesByCategory(List<Expenses> expenses) {
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        expense -> expense.getCategory().getName(),
                        Collectors.reducing(BigDecimal.ZERO, Expenses::getAmount, BigDecimal::add)
                ));
    }

    private Map<String, BigDecimal> groupIncomesBySource(List<Income> incomes) {
        return incomes.stream()
                .collect(Collectors.groupingBy(
                        income -> income.getSource() != null ? income.getSource().getName() : "Sin fuente",
                        Collectors.reducing(BigDecimal.ZERO, Income::getAmount, BigDecimal::add)
                ));
    }

    private List<CategorySummaryDTO> createCategorySummaryList(Map<String, BigDecimal> categoryAmounts,
                                                              BigDecimal total,
                                                              int limit) {
        return categoryAmounts.entrySet().stream()
                .map(entry -> CategorySummaryDTO.builder()
                        .category(entry.getKey())
                        .amount(entry.getValue())
                        .percentage(total.compareTo(BigDecimal.ZERO) > 0
                                ? entry.getValue().divide(total, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                                : BigDecimal.ZERO)
                        .build())
                .sorted(Comparator.comparing(CategorySummaryDTO::getAmount).reversed())
                .limit(limit)
                .toList();
    }

    /**
     * @param userId
     * @param period
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public List<RecentTransactionsDTO> getRecentTransactions(Long userId, YearMonth period, Pageable pageable) {
        Page<Expenses> recentExpense = expensesRepository.findByUserYearAndMonth(
                userId, period.getYear(), period.getMonthValue(), pageable);
        Page<Income> recentIncome = incomeRepository.findByUserYearAndMonth(
                userId, period.getYear(), period.getMonthValue(), pageable);

        List<Object> recentTransactions = new ArrayList<>();
        recentTransactions.addAll(recentExpense.getContent());
        recentTransactions.addAll(recentIncome.getContent());
        return recentTransactions.stream()
                .map(transaction -> {
                    if (transaction instanceof Expenses expense) {
                        return RecentTransactionsDTO.builder()
                                .transactionType(RecentTransactionsDTO.TransactionType.EXPENSE)
                                .description(expense.getDescription())
                                .amount(expense.getAmount())
                                .category(expense.getCategory().getName())
                                .date(expense.getCreationDate())
                                .build();
                    } else if (transaction instanceof Income income) {
                        return RecentTransactionsDTO.builder()
                                .transactionType(RecentTransactionsDTO.TransactionType.INCOME)
                                .description(income.getDescription())
                                .amount(income.getAmount())
                                .category(income.getSource() != null ? income.getSource().getName() : "Sin fuente")
                                .date(income.getCreationDate())
                                .build();
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(RecentTransactionsDTO::getDate).reversed())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MonthlySummaryDTO getMonthlySummary(Long userId, YearMonth period) {
        validateUserExists(userId);

        LocalDate startDate = period.atDay(1);
        LocalDate endDate = period.atEndOfMonth();

        FinancialSummary summary = getFinancialSummary(userId, startDate, endDate);

        // Top expense categories
        Map<String, BigDecimal> expenseByCategory = groupExpensesByCategory(summary.getExpenses());
        List<CategorySummaryDTO> topExpenseCategories = createCategorySummaryList(
                expenseByCategory, summary.getTotalExpenses(), 5);

        // Top income sources
        Map<String, BigDecimal> incomeBySource = groupIncomesBySource(summary.getIncomes());
        List<CategorySummaryDTO> topIncomeCategories = createCategorySummaryList(
                incomeBySource, summary.getTotalIncome(), 5);

        return MonthlySummaryDTO.builder()
                .period(period)
                .totalIncome(summary.getTotalIncome())
                .totalExpenses(summary.getTotalExpenses())
                .balance(summary.getBalance())
                .savingsRate(summary.getSavingsRate())
                .topExpenseCategories(topExpenseCategories)
                .topIncomeCategories(topIncomeCategories)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDistributionDTO getCategoryDistribution(Long userId, YearMonth period) {
        validateUserExists(userId);

        LocalDate startDate = period.atDay(1);
        LocalDate endDate = period.atEndOfMonth();

        FinancialSummary summary = getFinancialSummary(userId, startDate, endDate);

        Map<String, BigDecimal> expensesByCategory = groupExpensesByCategory(summary.getExpenses());

        Map<String, BigDecimal> percentagesByCategory = new HashMap<>();
        if (summary.getTotalExpenses().compareTo(BigDecimal.ZERO) > 0) {
            expensesByCategory.forEach((category, amount) -> percentagesByCategory.put(
                    category,
                    amount.divide(summary.getTotalExpenses(), 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
            ));
        }

        return CategoryDistributionDTO.builder()
                .expensesByCategory(expensesByCategory)
                .percentagesByCategory(percentagesByCategory)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public IncomeExpenseComparisonDTO getIncomeVsExpense(Long userId, YearMonth period, int months) {
        return calculateIncomeVsExpense(userId, period, months);
    }

    @Override
    public IncomeExpenseComparisonDTO getTrends(Long userId, YearMonth fromPeriod, YearMonth toPeriod) {
        int monthsDifference = (int) ChronoUnit.MONTHS.between(fromPeriod, toPeriod) + 1;
        return calculateIncomeVsExpense(userId, toPeriod, monthsDifference);
    }

    /**
     * Core calculation logic for income vs expense analysis.
     * This method contains the actual business logic without transactional annotations
     * to avoid issues with internal method calls.
     *
     * @param userId the user ID to analyze
     * @param period the end period for analysis
     * @param months number of months to include in analysis
     * @return IncomeExpenseComparisonDTO with comparison data
     */
    private IncomeExpenseComparisonDTO calculateIncomeVsExpense(Long userId, YearMonth period, int months) {
        validateUserExists(userId);

        YearMonth startPeriod = period.minusMonths((months - 1));
        LocalDate startDate = startPeriod.atDay(1);
        LocalDate endDate = period.atEndOfMonth();

        FinancialSummary summary = getFinancialSummary(userId, startDate, endDate);

        Map<YearMonth, BigDecimal> expensesByMonth = summary.getExpenses().stream()
                .collect(Collectors.groupingBy(
                        expense -> YearMonth.from(expense.getCreationDate()),
                        Collectors.reducing(BigDecimal.ZERO, Expenses::getAmount, BigDecimal::add)
                ));

        Map<YearMonth, BigDecimal> incomesByMonth = summary.getIncomes().stream()
                .collect(Collectors.groupingBy(
                        income -> YearMonth.from(income.getCreationDate()),
                        Collectors.reducing(BigDecimal.ZERO, Income::getAmount, BigDecimal::add)
                ));

        // Asegurarse de que todos los meses estén representados
        Map<YearMonth, IncomeExpenseComparisonDTO.ComparisonDataPoint> monthlyComparison = new HashMap<>();

        for (int i = 0; i < months; i++) {
            YearMonth currentPeriod = startPeriod.plusMonths(i);
            BigDecimal monthlyIncome = incomesByMonth.getOrDefault(currentPeriod, BigDecimal.ZERO);
            BigDecimal monthlyExpense = expensesByMonth.getOrDefault(currentPeriod, BigDecimal.ZERO);
            BigDecimal monthlyBalance = monthlyIncome.subtract(monthlyExpense);

            monthlyComparison.put(currentPeriod,
                    IncomeExpenseComparisonDTO.ComparisonDataPoint.builder()
                            .income(monthlyIncome)
                            .expenses(monthlyExpense)
                            .balance(monthlyBalance)
                            .build());
        }

        BigDecimal totalIncome = incomesByMonth.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpenses = expensesByMonth.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal netBalance = totalIncome.subtract(totalExpenses);

        BigDecimal savingsRate = totalIncome.compareTo(BigDecimal.ZERO) > 0
                ? netBalance.divide(totalIncome, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        return IncomeExpenseComparisonDTO.builder()
                .period(period)
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .savingsRate(savingsRate)
                .monthlyComparison(monthlyComparison)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public YearlyOverviewDTO getYearlyOverview(Long userId, Year year) {
        validateUserExists(userId);

        LocalDate startDate = LocalDate.of(year.getValue(), Month.JANUARY, 1);
        LocalDate endDate = LocalDate.of(year.getValue(), Month.DECEMBER, 31);

        FinancialSummary summary = getFinancialSummary(userId, startDate, endDate);

        // Quarterly data
        Map<String, BigDecimal> quarterlyIncome = new HashMap<>();
        Map<String, BigDecimal> quarterlyExpenses = new HashMap<>();

        // Initialize with zeros
        quarterlyIncome.put("Q1", BigDecimal.ZERO);
        quarterlyIncome.put("Q2", BigDecimal.ZERO);
        quarterlyIncome.put("Q3", BigDecimal.ZERO);
        quarterlyIncome.put("Q4", BigDecimal.ZERO);

        quarterlyExpenses.put("Q1", BigDecimal.ZERO);
        quarterlyExpenses.put("Q2", BigDecimal.ZERO);
        quarterlyExpenses.put("Q3", BigDecimal.ZERO);
        quarterlyExpenses.put("Q4", BigDecimal.ZERO);

        // Populate with actual data
        for (Income income : summary.getIncomes()) {
            Month month = income.getCreationDate().getMonth();
            String quarter = getQuarter(month);
            quarterlyIncome.computeIfPresent(quarter, (k, currentAmount) -> currentAmount.add(income.getAmount()));
        }

        for (Expenses expense : summary.getExpenses()) {
            Month month = expense.getCreationDate().getMonth();
            String quarter = getQuarter(month);
            quarterlyExpenses.computeIfPresent(quarter, (k, currentAmount) -> currentAmount.add(expense.getAmount()));
        }

        // Monthly savings rate
        Map<String, BigDecimal> monthlySavingsRate = new HashMap<>();

        // Group by month
        Map<Month, List<Income>> incomesByMonth = summary.getIncomes().stream()
                .collect(Collectors.groupingBy(income -> income.getCreationDate().getMonth()));

        Map<Month, List<Expenses>> expensesByMonth = summary.getExpenses().stream()
                .collect(Collectors.groupingBy(expense -> expense.getCreationDate().getMonth()));

        // Calculate monthly savings rate
        for (Month month : Month.values()) {
            BigDecimal monthlyIncome = incomesByMonth.getOrDefault(month, Collections.emptyList()).stream()
                    .map(Income::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal monthlyExpenses = expensesByMonth.getOrDefault(month, Collections.emptyList()).stream()
                    .map(Expenses::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal monthlySavings = monthlyIncome.subtract(monthlyExpenses);

            BigDecimal savingsRate = monthlyIncome.compareTo(BigDecimal.ZERO) > 0
                    ? monthlySavings.divide(monthlyIncome, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                    : BigDecimal.ZERO;

            monthlySavingsRate.put(month.toString(), savingsRate);
        }

        return YearlyOverviewDTO.builder()
                .year(year.getValue())
                .totalAnnualIncome(summary.getTotalIncome())
                .totalAnnualExpenses(summary.getTotalExpenses())
                .annualSavings(summary.getBalance())
                .annualSavingsRate(summary.getSavingsRate())
                .quarterlyIncome(quarterlyIncome)
                .quarterlyExpenses(quarterlyExpenses)
                .monthlySavingsRate(monthlySavingsRate)
                .build();
    }

    private void validateUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }
    }

    private String getQuarter(Month month) {
        int monthValue = month.getValue();
        if (monthValue <= 3) return "Q1";
        if (monthValue <= 6) return "Q2";
        if (monthValue <= 9) return "Q3";
        return "Q4";
    }
}
