package com.example.myfirstapplication.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class DailyForecastTest {

    @Test
    public void constructor_computesMeanCorrectly() {
        DailyForecast day = new DailyForecast("2026-04-04", 10.0, 20.0, "clear");

        assertEquals(15.0, day.tempMean, 0.001);
    }

    @Test
    public void constructor_sameMinMax_meanEqualsBoth() {
        DailyForecast day = new DailyForecast("2026-04-04", 12.5, 12.5, "clouds");

        assertEquals(12.5, day.tempMean, 0.001);
    }
}
