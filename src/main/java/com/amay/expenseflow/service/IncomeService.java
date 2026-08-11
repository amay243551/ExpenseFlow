package com.amay.expenseflow.service;

import com.amay.expenseflow.dto.*;
import com.amay.expenseflow.entity.Income;
import com.amay.expenseflow.entity.User;
import com.amay.expenseflow.repository.IncomeRepository;
import com.amay.expenseflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;

    // ================= CURRENT USER =================

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ================= ADD INCOME =================

    public IncomeResponseDTO addIncome(IncomeRequestDTO requestDTO) {

        User user = getCurrentUser();

        Income income = Income.builder()
                .source(requestDTO.getSource())
                .amount(requestDTO.getAmount())
                .incomeDate(requestDTO.getIncomeDate())
                .user(user)
                .build();

        Income savedIncome = incomeRepository.save(income);

        log.info("Income saved for {}", user.getEmail());

        return mapToDTO(savedIncome);
    }

    // ================= GET ALL INCOME =================

    public List<IncomeResponseDTO> getAllIncome() {

        User user = getCurrentUser();

        return incomeRepository.findByUser(user)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ================= GET INCOME BY ID =================

    public IncomeResponseDTO getIncomeById(Long id) {

        User user = getCurrentUser();

        Income income = incomeRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Income not found"));

        return mapToDTO(income);
    }

    // ================= UPDATE INCOME =================

    public IncomeResponseDTO updateIncome(
            Long id,
            IncomeRequestDTO requestDTO) {

        User user = getCurrentUser();

        Income income = incomeRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Income not found"));

        income.setSource(requestDTO.getSource());
        income.setAmount(requestDTO.getAmount());
        income.setIncomeDate(requestDTO.getIncomeDate());

        Income updatedIncome = incomeRepository.save(income);

        log.info("Income updated for {}", user.getEmail());

        return mapToDTO(updatedIncome);
    }

    // ================= DELETE INCOME =================

    public void deleteIncome(Long id) {

        User user = getCurrentUser();

        Income income = incomeRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new RuntimeException("Income not found"));

        incomeRepository.delete(income);

        log.info("Income deleted for {}", user.getEmail());
    }

    // ================= MONTHLY INCOME =================

    public MonthlyIncomeDTO getMonthlyIncome() {

        User user = getCurrentUser();

        YearMonth currentMonth = YearMonth.now();

        LocalDate startDate = currentMonth.atDay(1);
        LocalDate endDate = currentMonth.atEndOfMonth();

        List<Income> incomes =
                incomeRepository.findByUserAndIncomeDateBetween(
                        user,
                        startDate,
                        endDate
                );

        double totalIncome = incomes.stream()
                .mapToDouble(Income::getAmount)
                .sum();

        return new MonthlyIncomeDTO(
                currentMonth.toString(),
                totalIncome
        );
    }

    // ================= INCOME SOURCE ANALYTICS =================

    public List<IncomeSourceSummaryDTO> getIncomeSourceSummary() {

        User user = getCurrentUser();

        return incomeRepository.getIncomeSourceSummary(user);
    }

    // ================= MONTHLY INCOME GRAPH =================

    public List<MonthlyIncomeGraphDTO> getMonthlyIncomeGraph() {

        User user = getCurrentUser();

        List<Object[]> results =
                incomeRepository.getMonthlyIncomeGraph(user);

        return results.stream()
                .map(row -> {

                    int year = ((Number) row[0]).intValue();
                    int month = ((Number) row[1]).intValue();
                    double totalIncome = ((Number) row[2]).doubleValue();

                    String monthLabel =
                            String.format("%d-%02d", year, month);

                    return new MonthlyIncomeGraphDTO(
                            monthLabel,
                            totalIncome
                    );
                })
                .toList();
    }

    // ================= DTO MAPPING =================

    private IncomeResponseDTO mapToDTO(Income income) {

        return new IncomeResponseDTO(
                income.getId(),
                income.getSource(),
                income.getAmount(),
                income.getIncomeDate()
        );
    }
}