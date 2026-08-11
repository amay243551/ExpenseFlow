package com.amay.expenseflow.controller;

import com.amay.expenseflow.dto.*;
import com.amay.expenseflow.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/income")
@RequiredArgsConstructor
public class IncomeController {

    private final IncomeService incomeService;

    @PostMapping
    public ResponseEntity<IncomeResponseDTO> addIncome(
            @RequestBody IncomeRequestDTO requestDTO) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(incomeService.addIncome(requestDTO));
    }

    @GetMapping
    public ResponseEntity<List<IncomeResponseDTO>> getAllIncome() {

        return ResponseEntity.ok(incomeService.getAllIncome());
    }

    @GetMapping("/monthly")
    public ResponseEntity<MonthlyIncomeDTO> getMonthlyIncome() {

        return ResponseEntity.ok(
                incomeService.getMonthlyIncome()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncomeResponseDTO> getIncomeById(
            @PathVariable Long id) {

        return ResponseEntity.ok(incomeService.getIncomeById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncomeResponseDTO> updateIncome(
            @PathVariable Long id,
            @RequestBody IncomeRequestDTO requestDTO) {

        return ResponseEntity.ok(
                incomeService.updateIncome(id, requestDTO)
        );
    }

    // ================= INCOME SOURCE ANALYTICS =================

    @GetMapping("/source-summary")
    public ResponseEntity<List<IncomeSourceSummaryDTO>> getIncomeSourceSummary() {

        return ResponseEntity.ok(
                incomeService.getIncomeSourceSummary()
        );
    }

    @GetMapping("/monthly-graph")
    public ResponseEntity<List<MonthlyIncomeGraphDTO>> getMonthlyIncomeGraph() {

        return ResponseEntity.ok(
                incomeService.getMonthlyIncomeGraph()
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteIncome(
            @PathVariable Long id) {

        incomeService.deleteIncome(id);

        return ResponseEntity.ok("Income deleted successfully");
    }
}