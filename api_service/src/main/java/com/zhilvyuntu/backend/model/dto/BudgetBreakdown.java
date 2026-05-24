package com.zhilvyuntu.backend.model.dto;

import lombok.Data;

@Data
public class BudgetBreakdown {
    private Double transport;
    private Double hotel;
    private Double meals;
    private Double tickets;
    private Double other;
    private Double total;
}
