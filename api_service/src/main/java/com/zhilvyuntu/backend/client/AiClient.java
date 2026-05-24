package com.zhilvyuntu.backend.client;

import com.zhilvyuntu.backend.model.dto.Itinerary;
import com.zhilvyuntu.backend.model.dto.TripDetailResponse;
import com.zhilvyuntu.backend.model.dto.TripEditRequest;
import com.zhilvyuntu.backend.model.dto.TripRequest;
import com.zhilvyuntu.backend.config.FeignConfig;
import com.zhilvyuntu.backend.model.dto.WeatherForecastResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ai-service", url = "${ai-service.base-url}", configuration = FeignConfig.class)
public interface AiClient {

    @PostMapping("/trip/generate")
    Itinerary generateTrip(@RequestBody TripRequest request);

    @PostMapping("/trip/edit")
    Itinerary editTrip(@RequestBody TripEditRequest request);

    @GetMapping("/weather/forecast")
    WeatherForecastResponse getWeather(@RequestParam("city") String city);

    @PostMapping("/export/markdown")
    String exportMarkdown(@RequestBody TripDetailResponse detail);

    @PostMapping("/export/pdf")
    byte[] exportPdf(@RequestBody TripDetailResponse detail);
}
