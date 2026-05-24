package com.zhilvyuntu.backend.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class TripRequest {
    private String destination;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    private Integer travelers;
    private Double budget;
    private List<String> preferences = new java.util.ArrayList<>();
    private String pace;
    private List<String> dietaryPreferences = new java.util.ArrayList<>();
    private String hotelLevel;
    private String specialNotes;
}
