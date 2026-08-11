package com.amay.expenseflow.service;

import com.amay.expenseflow.dto.BudgetAnalysisDTO;
import com.amay.expenseflow.dto.BudgetRequestDTO;
import com.amay.expenseflow.dto.BudgetResponseDTO;
import com.amay.expenseflow.exception.BudgetAlreadyExistsException;
import com.amay.expenseflow.entity.Budget;
import com.amay.expenseflow.entity.User;
import com.amay.expenseflow.repository.BudgetRepository;
import com.amay.expenseflow.repository.ExpenseRepository;
import com.amay.expenseflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Month;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;

    // ================= CURRENT USER =================

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // ================= CREATE =================

    public BudgetResponseDTO createBudget(
            BudgetRequestDTO requestDTO) {

        User user = getCurrentUser();

        // Prevent duplicate budget for the same
        // user + category + month + year.
        boolean alreadyExists =
                budgetRepository.existsByUserAndCategoryAndMonthAndYear(
                        user,
                        requestDTO.getCategory(),
                        requestDTO.getMonth(),
                        requestDTO.getYear()
                );

        if (alreadyExists) {
            throw new BudgetAlreadyExistsException(
                    "Budget already exists for this category and month"
            );
        }

        Budget budget = Budget.builder()
                .category(requestDTO.getCategory())
                .amount(requestDTO.getAmount())
                .month(requestDTO.getMonth())
                .year(requestDTO.getYear())
                .user(user)
                .build();

        Budget savedBudget = budgetRepository.save(budget);

        log.info("Budget created for {}", user.getEmail());

        return mapToDTO(savedBudget);
    }

    // ================= GET ALL =================

    public List<BudgetResponseDTO> getAllBudgets() {

        User user = getCurrentUser();

        return budgetRepository.findByUser(user)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ================= GET BY ID =================

    public BudgetResponseDTO getBudgetById(Long id) {

        User user = getCurrentUser();

        Budget budget = budgetRepository
                .findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new RuntimeException("Budget not found"));

        return mapToDTO(budget);
    }

    // ================= UPDATE =================

    public BudgetResponseDTO updateBudget(
            Long id,
            BudgetRequestDTO requestDTO) {

        User user = getCurrentUser();

        Budget budget = budgetRepository
                .findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new RuntimeException("Budget not found"));

        budget.setCategory(requestDTO.getCategory());
        budget.setAmount(requestDTO.getAmount());
        budget.setMonth(requestDTO.getMonth());
        budget.setYear(requestDTO.getYear());

        Budget updatedBudget = budgetRepository.save(budget);

        log.info("Budget updated for {}", user.getEmail());

        return mapToDTO(updatedBudget);
    }

    // ================= DELETE =================

    public void deleteBudget(Long id) {

        User user = getCurrentUser();

        Budget budget = budgetRepository
                .findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new RuntimeException("Budget not found"));

        budgetRepository.delete(budget);

        log.info("Budget deleted for {}", user.getEmail());
    }

    // ================= MONTHLY BUDGET =================

    public Double getMonthlyBudget(
            String month,
            Integer year) {

        User user = getCurrentUser();

        return budgetRepository.getTotalBudgetForMonth(
                user,
                month,
                year
        );
    }

    // ================= BUDGET ANALYSIS =================

    public List<BudgetAnalysisDTO> getBudgetAnalysis(
            String month,
            Integer year) {

        User user = getCurrentUser();

        int monthNumber = Month
                .valueOf(month.toUpperCase())
                .getValue();

        List<Budget> budgets = budgetRepository.findByUser(user)
                .stream()
                .filter(budget ->
                        budget.getMonth().equalsIgnoreCase(month)
                                && budget.getYear() == year
                )
                .toList();

        return budgets.stream()
                .map(budget -> {

                    // Get actual spending for this category
                    // during the requested month and year.
                    Double spentAmount =
                            expenseRepository
                                    .getTotalExpenseForCategoryAndMonth(
                                            user,
                                            budget.getCategory(),
                                            monthNumber,
                                            year
                                    );

                    Double budgetAmount = budget.getAmount();

                    // Amount still available.
                    Double remainingAmount =
                            budgetAmount - spentAmount;

                    // Percentage of budget already used.
                    Double utilizationPercentage =
                            budgetAmount == 0
                                    ? 0.0
                                    : (spentAmount / budgetAmount) * 100;

                    // Determine financial status.
                    String status;

                    if (utilizationPercentage >= 100) {
                        status = "EXCEEDED";
                    } else if (utilizationPercentage >= 80) {
                        status = "WARNING";
                    } else {
                        status = "SAFE";
                    }

                    return new BudgetAnalysisDTO(
                            budget.getCategory(),
                            budgetAmount,
                            spentAmount,
                            remainingAmount,
                            utilizationPercentage,
                            status
                    );
                })
                .toList();
    }

    // ================= DTO MAPPING =================

    private BudgetResponseDTO mapToDTO(Budget budget) {

        return new BudgetResponseDTO(
                budget.getId(),
                budget.getCategory(),
                budget.getAmount(),
                budget.getMonth(),
                budget.getYear()
        );
    }
}