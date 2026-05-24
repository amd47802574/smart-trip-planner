package com.zhilvyuntu.backend.controller;

import com.zhilvyuntu.backend.model.dto.WeatherForecastResponse;
import com.zhilvyuntu.backend.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class WeatherController {

    private final AiService aiService;

    @GetMapping("/forecast")
    public ResponseEntity<WeatherForecastResponse> getForecast(@RequestParam String city) {
        return ResponseEntity.ok(aiService.getWeather(city));
    }
}
