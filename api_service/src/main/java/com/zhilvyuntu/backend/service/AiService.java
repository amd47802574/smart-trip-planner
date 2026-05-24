package com.zhilvyuntu.backend.service;

import com.zhilvyuntu.backend.client.AiClient;
import com.zhilvyuntu.backend.model.dto.Itinerary;
import com.zhilvyuntu.backend.model.dto.TripDetailResponse;
import com.zhilvyuntu.backend.model.dto.TripEditRequest;
import com.zhilvyuntu.backend.model.dto.TripRequest;
import com.zhilvyuntu.backend.model.dto.WeatherForecastResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiService {

    private final AiClient aiClient;

    public Itinerary generateTrip(TripRequest request) {
        return aiClient.generateTrip(request);
    }

    public Itinerary editTrip(TripEditRequest request) {
        return aiClient.editTrip(request);
    }

    public WeatherForecastResponse getWeather(String city) {
        return aiClient.getWeather(city);
    }

    public String exportMarkdown(TripDetailResponse detail) {
        return aiClient.exportMarkdown(detail);
    }

    public byte[] exportPdf(TripDetailResponse detail) {
        return aiClient.exportPdf(detail);
    }
}
