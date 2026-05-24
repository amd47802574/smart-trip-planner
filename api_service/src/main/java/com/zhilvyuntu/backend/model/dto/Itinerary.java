package com.zhilvyuntu.backend.model.dto;

import lombok.Data;
import java.util.List;

@Data
public class Itinerary {
    private String tripId;
    private String destination;
    private String summary;
    private List<DayPlan> days;
    private Double estimatedBudget;
    private BudgetBreakdown budgetBreakdown;
    private List<String> tips;
    private List<String> sourceNotes;
}
