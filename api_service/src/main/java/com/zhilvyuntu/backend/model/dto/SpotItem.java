package com.zhilvyuntu.backend.model.dto;

import lombok.Data;

@Data
public class SpotItem {
    private String name;
    private String startTime;
    private String endTime;
    private String description;
    private Double estimatedCost;
    private String location;
    private String imageUrl;
    private String address;
    private Double latitude;
    private Double longitude;
}
