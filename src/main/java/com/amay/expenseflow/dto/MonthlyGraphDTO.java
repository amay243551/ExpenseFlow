package com.amay.expenseflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MonthlyGraphDTO {

    private String month;
    private Double total;

}