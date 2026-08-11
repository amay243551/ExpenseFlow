package com.amay.expenseflow.service;

import com.amay.expenseflow.dto.CategorySummaryDTO;
import com.amay.expenseflow.dto.DashboardSummaryDTO;
import com.amay.expenseflow.dto.ExpenseRequestDTO;
import com.amay.expenseflow.dto.ExpenseResponseDTO;
import com.amay.expenseflow.entity.Expense;
import com.amay.expenseflow.entity.User;
import com.amay.expenseflow.exception.ExpenseNotFoundException;
import com.amay.expenseflow.repository.ExpenseRepository;
import com.amay.expenseflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.amay.expenseflow.dto.MonthlyExpenseDTO;
import com.amay.expenseflow.dto.MonthlyGraphDTO;
import com.amay.expenseflow.dto.BalanceSummaryDTO;
import com.amay.expenseflow.repository.IncomeRepository;

import java.time.LocalDate;
import java.time.YearMonth;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final IncomeRepository incomeRepository;

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // ================= CREATE =================

    public ExpenseResponseDTO saveExpense(ExpenseRequestDTO requestDTO) {

        User user = getCurrentUser();

        Expense expense = Expense.builder()
                .title(requestDTO.getTitle())
                .amount(requestDTO.getAmount())
                .category(requestDTO.getCategory())
                .expenseDate(requestDTO.getExpenseDate())
                .user(user)
                .build();

        Expense savedExpense = expenseRepository.save(expense);

        log.info("Expense saved for {}", user.getEmail());

        return mapToDTO(savedExpense);
    }

    // ================= READ ALL =================

    public List<ExpenseResponseDTO> getAllExpenses() {

        User user = getCurrentUser();

        return expenseRepository.findByUser(user)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ================= READ ONE =================

    public ExpenseResponseDTO getExpenseById(Long id) {

        User user = getCurrentUser();

        Expense expense = expenseRepository
                .findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new ExpenseNotFoundException("Expense not found"));

        return mapToDTO(expense);
    }

    // ================= UPDATE =================

    public ExpenseResponseDTO updateExpense(Long id,
                                            ExpenseRequestDTO requestDTO) {

        User user = getCurrentUser();

        Expense expense = expenseRepository
                .findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new ExpenseNotFoundException("Expense not found"));

        expense.setTitle(requestDTO.getTitle());
        expense.setAmount(requestDTO.getAmount());
        expense.setCategory(requestDTO.getCategory());
        expense.setExpenseDate(requestDTO.getExpenseDate());

        Expense updatedExpense = expenseRepository.save(expense);

        log.info("Expense updated for {}", user.getEmail());

        return mapToDTO(updatedExpense);
    }

    // ================= DELETE =================

    public void deleteExpense(Long id) {

        User user = getCurrentUser();

        Expense expense = expenseRepository
                .findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new ExpenseNotFoundException("Expense not found"));

        expenseRepository.delete(expense);

        log.info("Expense deleted for {}", user.getEmail());
    }

    // ================= DASHBOARD SUMMARY =================

    public DashboardSummaryDTO getDashboardSummary() {

        User user = getCurrentUser();

        List<Expense> expenses = expenseRepository.findByUser(user);

        double totalExpense = expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();

        long totalTransactions = expenses.size();

        return new DashboardSummaryDTO(totalExpense, totalTransactions);
    }

    // ================= CATEGORY SUMMARY =================

    public List<CategorySummaryDTO> getCategorySummary() {

        User user = getCurrentUser();

        List<Expense> expenses = expenseRepository.findByUser(user);

        Map<String, Double> categoryTotals = expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));

        return categoryTotals.entrySet()
                .stream()
                .map(entry -> new CategorySummaryDTO(
                        entry.getKey(),
                        entry.getValue()
                ))
                .toList();
    }

    // ================= RECENT EXPENSES =================

    public List<ExpenseResponseDTO> getRecentExpenses() {

        User user = getCurrentUser();

        return expenseRepository
                .findTop5ByUserOrderByIdDesc(user)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    public MonthlyExpenseDTO getMonthlyExpense() {

        User user = getCurrentUser();

        YearMonth currentMonth = YearMonth.now();

        LocalDate startDate = currentMonth.atDay(1);
        LocalDate endDate = currentMonth.atEndOfMonth();

        List<Expense> expenses =
                expenseRepository.findByUserAndExpenseDateBetween(
                        user,
                        startDate,
                        endDate
                );

        double totalExpense = expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();

        return new MonthlyExpenseDTO(
                currentMonth.toString(),
                totalExpense
        );
    }

    public List<MonthlyGraphDTO> getMonthlyGraph() {

        User user = getCurrentUser();

        List<Expense> expenses = expenseRepository.findByUser(user);

        Map<String, Double> monthlyTotals = expenses.stream()
                .filter(expense -> expense.getExpenseDate() != null)
                .collect(Collectors.groupingBy(
                        expense -> expense.getExpenseDate().getYear() + "-"
                                + String.format("%02d",
                                expense.getExpenseDate().getMonthValue()),
                        Collectors.summingDouble(Expense::getAmount)
                ));

        return monthlyTotals.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new MonthlyGraphDTO(
                        entry.getKey(),
                        entry.getValue()
                ))
                .toList();
    }

    // ================= BALANCE SUMMARY =================

    public BalanceSummaryDTO getBalanceSummary() {

        User user = getCurrentUser();

        Double totalIncome = incomeRepository.getTotalIncome(user);
        Double totalExpense = expenseRepository.getTotalExpense(user);

        if (totalIncome == null) {
            totalIncome = 0.0;
        }

        if (totalExpense == null) {
            totalExpense = 0.0;
        }

        Double currentBalance = totalIncome - totalExpense;

        return new BalanceSummaryDTO(
                totalIncome,
                totalExpense,
                currentBalance
        );
    }
    // ================= DTO =================

    private ExpenseResponseDTO mapToDTO(Expense expense) {

        return new ExpenseResponseDTO(
                expense.getId(),
                expense.getTitle(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getExpenseDate()
        );
    }
}