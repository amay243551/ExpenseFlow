package com.amay.expenseflow.dto;

public class BudgetResponseDTO {

    private Long id;
    private String category;
    private Double amount;
    private String month;
    private Integer year;

    public BudgetResponseDTO(
            Long id,
            String category,
            Double amount,
            String month,
            Integer year) {

        this.id = id;
        this.category = category;
        this.amount = amount;
        this.month = month;
        this.year = year;
    }

    public Long getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public Double getAmount() {
        return amount;
    }

    public String getMonth() {
        return month;
    }

    public Integer getYear() {
        return year;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public void setYear(Integer year) {
        this.year = year;
    }
}