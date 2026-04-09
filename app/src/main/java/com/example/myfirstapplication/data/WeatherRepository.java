package com.example.myfirstapplication.data;

import com.example.myfirstapplication.model.DailyForecast;
import com.example.myfirstapplication.model.WeatherResult;

import java.util.List;

/**
 * Single entry point for weather data.
 * Currently delegates to the remote data source; add caching or
 * offline fallback here in the future.
 */
public class WeatherRepository {

    private final WeatherRemoteDataSource remoteDataSource;

    public WeatherRepository(WeatherRemoteDataSource remoteDataSource) {
        this.remoteDataSource = remoteDataSource;
    }

    /** Blocking — call from a background thread. */
    public WeatherResult getWeather(String city) throws Exception {
        return remoteDataSource.fetchWeather(city);
    }

    /** Blocking — call from a background thread. */
    public List<DailyForecast> getForecast(String city) throws Exception {
        return remoteDataSource.fetchForecast(city);
    }
}
