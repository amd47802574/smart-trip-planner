package com.zhilvyuntu.backend.model.dto;

import lombok.Data;
import java.util.List;

@Data
public class TripEditRequest {
    private String tripId;
    private Itinerary currentItinerary;
    private String userInstruction;
    private String editScope;
    private List<String> preserveConstraints;
}
