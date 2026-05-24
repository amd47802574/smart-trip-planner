package com.zhilvyuntu.backend.model.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TripEntity {
    private String tripId;
    private String destination;
    private String summary;
    private String itineraryData; // JSON string of the Itinerary object
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
