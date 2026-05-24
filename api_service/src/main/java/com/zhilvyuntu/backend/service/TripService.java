package com.zhilvyuntu.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhilvyuntu.backend.model.dto.Itinerary;
import com.zhilvyuntu.backend.model.dto.TripRequest;
import com.zhilvyuntu.backend.model.entity.TripEntity;
import com.zhilvyuntu.backend.mapper.TripMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TripService {

    private final TripMapper tripMapper;
    private final AiService aiService;
    private final ObjectMapper objectMapper;

    public Itinerary generateTrip(TripRequest request) {
        return aiService.generateTrip(request);
    }

    public Itinerary editTrip(com.zhilvyuntu.backend.model.dto.TripEditRequest request) {
        return aiService.editTrip(request);
    }

    public void saveTrip(Itinerary itinerary) throws JsonProcessingException {
        TripEntity entity = new TripEntity();
        entity.setTripId(itinerary.getTripId());
        entity.setDestination(itinerary.getDestination());
        entity.setSummary(itinerary.getSummary());
        entity.setItineraryData(objectMapper.writeValueAsString(itinerary));
        tripMapper.save(entity);
    }

    public List<TripEntity> listTrips() {
        return tripMapper.findAll();
    }

    public Optional<TripEntity> getTrip(String tripId) {
        return Optional.ofNullable(tripMapper.findById(tripId));
    }

    public Optional<com.zhilvyuntu.backend.model.dto.TripDetailResponse> getTripDetail(String tripId) {
        return Optional.ofNullable(tripMapper.findById(tripId)).map(entity -> {
            com.zhilvyuntu.backend.model.dto.TripDetailResponse response = new com.zhilvyuntu.backend.model.dto.TripDetailResponse();
            response.setTripId(entity.getTripId());
            response.setCreatedAt(entity.getCreatedAt());
            response.setUpdatedAt(entity.getUpdatedAt());
            try {
                response.setItinerary(objectMapper.readValue(entity.getItineraryData(), Itinerary.class));
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Failed to parse itinerary data", e);
            }
            return response;
        });
    }

    public void deleteTrip(String tripId) {
        tripMapper.deleteById(tripId);
    }
}
