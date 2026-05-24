package com.zhilvyuntu.backend.model.dto;

import lombok.Data;

@Data
public class HotelItem {
    private String name;
    private String level;
    private Double estimatedCost;
    private String location;
    private String address;
    private Double latitude;
    private Double longitude;
}
