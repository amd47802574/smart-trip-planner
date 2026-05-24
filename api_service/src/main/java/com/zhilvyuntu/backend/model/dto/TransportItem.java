package com.zhilvyuntu.backend.model.dto;

import lombok.Data;

@Data
public class TransportItem {
    private String mode;
    private String fromPlace;
    private String toPlace;
    private Double estimatedCost;
    private String duration;
    private Double distanceKm;
    private Integer estimatedMinutes;
}
