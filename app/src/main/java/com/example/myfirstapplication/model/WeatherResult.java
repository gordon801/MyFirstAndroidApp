package com.example.myfirstapplication.model;

/** Result of parsing OpenWeatherMap current weather JSON. */
public final class WeatherResult {
    public final String cityName;
    public final double tempCelsius;
    public final String description;

    public WeatherResult(String cityName, double tempCelsius, String description) {
        this.cityName = cityName;
        this.tempCelsius = tempCelsius;
        this.description = description;
    }
}
