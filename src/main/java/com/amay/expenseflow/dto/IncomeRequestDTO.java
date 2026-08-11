package com.amay.expenseflow.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class IncomeRequestDTO {

    private String source;

    private Double amount;

    private LocalDate incomeDate;
}