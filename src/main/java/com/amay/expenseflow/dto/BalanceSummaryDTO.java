package com.amay.expenseflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BalanceSummaryDTO {

    private double totalIncome;
    private double totalExpense;
    private double currentBalance;

}