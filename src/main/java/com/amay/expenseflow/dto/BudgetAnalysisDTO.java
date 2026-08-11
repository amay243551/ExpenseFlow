package com.amay.expenseflow.dto;

public class BudgetAnalysisDTO {

    private String category;
    private Double budgetAmount;
    private Double spentAmount;
    private Double remainingAmount;
    private Double utilizationPercentage;
    private String status;

    public BudgetAnalysisDTO(
            String category,
            Double budgetAmount,
            Double spentAmount,
            Double remainingAmount,
            Double utilizationPercentage,
            String status) {

        this.category = category;
        this.budgetAmount = budgetAmount;
        this.spentAmount = spentAmount;
        this.remainingAmount = remainingAmount;
        this.utilizationPercentage = utilizationPercentage;
        this.status = status;
    }

    public String getCategory() {
        return category;
    }

    public Double getBudgetAmount() {
        return budgetAmount;
    }

    public Double getSpentAmount() {
        return spentAmount;
    }

    public Double getRemainingAmount() {
        return remainingAmount;
    }

    public Double getUtilizationPercentage() {
        return utilizationPercentage;
    }

    public String getStatus() {
        return status;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setBudgetAmount(Double budgetAmount) {
        this.budgetAmount = budgetAmount;
    }

    public void setSpentAmount(Double spentAmount) {
        this.spentAmount = spentAmount;
    }

    public void setRemainingAmount(Double remainingAmount) {
        this.remainingAmount = remainingAmount;
    }

    public void setUtilizationPercentage(Double utilizationPercentage) {
        this.utilizationPercentage = utilizationPercentage;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}