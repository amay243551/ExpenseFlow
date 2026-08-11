package com.amay.expenseflow.dto;

public class IncomeSourceSummaryDTO {

    private String source;
    private Double totalIncome;

    public IncomeSourceSummaryDTO(String source, Double totalIncome) {
        this.source = source;
        this.totalIncome = totalIncome;
    }

    public String getSource() {
        return source;
    }

    public Double getTotalIncome() {
        return totalIncome;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public void setTotalIncome(Double totalIncome) {
        this.totalIncome = totalIncome;
    }
}