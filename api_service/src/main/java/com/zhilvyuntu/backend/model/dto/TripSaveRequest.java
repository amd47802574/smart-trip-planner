package com.zhilvyuntu.backend.model.dto;

import lombok.Data;

@Data
public class TripSaveRequest {
    private String tripId;
    private Itinerary itinerary;
    private String userId;
}
