package com.amay.expenseflow.controller;

import com.amay.expenseflow.dto.BudgetAnalysisDTO;
import com.amay.expenseflow.dto.BudgetRequestDTO;
import com.amay.expenseflow.dto.BudgetResponseDTO;
import com.amay.expenseflow.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    // CREATE
    @PostMapping
    public ResponseEntity<BudgetResponseDTO> createBudget(
            @RequestBody BudgetRequestDTO requestDTO) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(budgetService.createBudget(requestDTO));
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<List<BudgetResponseDTO>> getAllBudgets() {

        return ResponseEntity.ok(
                budgetService.getAllBudgets()
        );
    }

    // ================= MONTHLY BUDGET =================

    @GetMapping("/monthly")
    public ResponseEntity<Double> getMonthlyBudget(
            @RequestParam String month,
            @RequestParam Integer year) {

        return ResponseEntity.ok(
                budgetService.getMonthlyBudget(month, year)
        );
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<BudgetResponseDTO> getBudgetById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                budgetService.getBudgetById(id)
        );
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<BudgetResponseDTO> updateBudget(
            @PathVariable Long id,
            @RequestBody BudgetRequestDTO requestDTO) {

        return ResponseEntity.ok(
                budgetService.updateBudget(id, requestDTO)
        );
    }
    // ================= BUDGET ANALYSIS =================

    @GetMapping("/analysis")
    public ResponseEntity<List<BudgetAnalysisDTO>> getBudgetAnalysis(
            @RequestParam String month,
            @RequestParam Integer year) {

        return ResponseEntity.ok(
                budgetService.getBudgetAnalysis(month, year)
        );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBudget(
            @PathVariable Long id) {

        budgetService.deleteBudget(id);

        return ResponseEntity.noContent().build();
    }
}