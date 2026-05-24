package com.zhilvyuntu.backend.model.dto;

import lombok.Data;

@Data
public class MealItem {
    private String name;
    private String mealType;
    private Double estimatedCost;
    private String notes;
}
