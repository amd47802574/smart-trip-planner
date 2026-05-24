package com.zhilvyuntu.backend.model.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TripDetailResponse {
    private String tripId;
    private Itinerary itinerary;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
