package com.example.myfirstapplication.model;

/** Aggregated weather summary for a single day. */
public final class DailyForecast {
    public final String date;
    public final double tempMin;
    public final double tempMax;
    public final double tempMean;
    public final String description;

    public DailyForecast(String date, double tempMin, double tempMax, String description) {
        this.date = date;
        this.tempMin = tempMin;
        this.tempMax = tempMax;
        this.tempMean = (tempMin + tempMax) / 2.0;
        this.description = description;
    }
}
