package com.zhilvyuntu.backend.model.dto;

import lombok.Data;
import java.util.List;

@Data
public class WeatherForecastResponse {
    private String city;
    private String province;
    private String adcode;
    private String reportTime;
    private List<WeatherForecastDay> days;
}

@Data
class WeatherForecastDay {
    private String date;
    private String week;
    private String dayWeather;
    private String nightWeather;
    private String dayTemp;
    private String nightTemp;
    private String dayWind;
    private String nightWind;
}
