package com.zhilvyuntu.backend.model.dto;

import lombok.Data;
import java.util.List;

@Data
public class DayPlan {
    private Integer dayIndex;
    private String date;
    private String theme;
    private List<SpotItem> spots;
    private List<MealItem> meals;
    private HotelItem hotel;
    private List<TransportItem> transport;
    private List<String> notes;
}
