package com.zhilvyuntu.backend.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.zhilvyuntu.backend.model.dto.Itinerary;
import com.zhilvyuntu.backend.model.dto.TripRequest;
import com.zhilvyuntu.backend.model.entity.TripEntity;
import com.zhilvyuntu.backend.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
import com.zhilvyuntu.backend.model.dto.TripSummaryItem;
import com.zhilvyuntu.backend.model.dto.TripListResponse;

@RestController
@RequestMapping("/api/trip")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // For development convenience
public class TripController {

    private final TripService tripService;

    @PostMapping("/generate")
    public ResponseEntity<Itinerary> generateTrip(@RequestBody TripRequest request) {
        return ResponseEntity.ok(tripService.generateTrip(request));
    }

    @PostMapping("/edit")
    public ResponseEntity<Itinerary> editTrip(@RequestBody com.zhilvyuntu.backend.model.dto.TripEditRequest request) {
        return ResponseEntity.ok(tripService.editTrip(request));
    }

    @PostMapping("/save")
    public ResponseEntity<String> saveTrip(@RequestBody com.zhilvyuntu.backend.model.dto.TripSaveRequest request) throws JsonProcessingException {
        tripService.saveTrip(request.getItinerary());
        return ResponseEntity.ok("Trip saved successfully");
    }

    @GetMapping("")
    public ResponseEntity<TripListResponse> listTrips() {
        List<TripEntity> trips = tripService.listTrips();
        List<TripSummaryItem> items = trips.stream().map(entity -> {
            TripSummaryItem item = new TripSummaryItem();
            item.setTripId(entity.getTripId());
            item.setDestination(entity.getDestination());
            item.setSummary(entity.getSummary());
            item.setCreatedAt(entity.getCreatedAt());
            item.setUpdatedAt(entity.getUpdatedAt());
            return item;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(new TripListResponse(items.size(), items));
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<com.zhilvyuntu.backend.model.dto.TripDetailResponse> getTrip(@PathVariable String tripId) {
        return tripService.getTripDetail(tripId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{tripId}")
    public ResponseEntity<Void> deleteTrip(@PathVariable String tripId) {
        tripService.deleteTrip(tripId);
        return ResponseEntity.noContent().build();
    }
}
