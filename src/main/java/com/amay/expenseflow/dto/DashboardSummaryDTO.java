package com.amay.expenseflow.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class DashboardSummaryDTO {

    private double totalExpense;
    private long totalTransactions;
}