package com.amay.expenseflow.dto;

public class MonthlyIncomeGraphDTO {

    private String month;
    private Double totalIncome;

    public MonthlyIncomeGraphDTO(String month, Double totalIncome) {
        this.month = month;
        this.totalIncome = totalIncome;
    }

    public String getMonth() {
        return month;
    }

    public Double getTotalIncome() {
        return totalIncome;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public void setTotalIncome(Double totalIncome) {
        this.totalIncome = totalIncome;
    }
}