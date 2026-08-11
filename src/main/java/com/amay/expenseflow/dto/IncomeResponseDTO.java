package com.amay.expenseflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class IncomeResponseDTO {

    private Long id;

    private String source;

    private Double amount;

    private LocalDate incomeDate;
}