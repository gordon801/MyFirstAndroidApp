package com.example.myfirstapplication.data;

import com.example.myfirstapplication.model.DailyForecast;
import com.example.myfirstapplication.model.WeatherResult;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WeatherRemoteDataSourceTest {

    // --- parseWeatherJson ---

    @Test
    public void parseWeatherJson_validJson_returnsCorrectValues() throws Exception {
        String json = "{\"name\":\"London\",\"main\":{\"temp\":15.5},\"weather\":[{\"description\":\"clear sky\"}]}";
        WeatherResult result = WeatherRemoteDataSource.parseWeatherJson(json, "Fallback");

        assertEquals("London", result.cityName);
        assertEquals(15.5, result.tempCelsius, 0.001);
        assertEquals("clear sky", result.description);
    }

    @Test
    public void parseWeatherJson_missingName_usesFallback() throws Exception {
        String json = "{\"main\":{\"temp\":10},\"weather\":[{\"description\":\"rain\"}]}";
        WeatherResult result = WeatherRemoteDataSource.parseWeatherJson(json, "Paris");

        assertEquals("Paris", result.cityName);
    }

    @Test(expected = Exception.class)
    public void parseWeatherJson_malformedJson_throws() throws Exception {
        WeatherRemoteDataSource.parseWeatherJson("not json", "X");
    }

    @Test(expected = Exception.class)
    public void parseWeatherJson_missingMain_throws() throws Exception {
        WeatherRemoteDataSource.parseWeatherJson(
                "{\"name\":\"London\",\"weather\":[{\"description\":\"clear\"}]}", "X");
    }

    @Test(expected = Exception.class)
    public void parseWeatherJson_missingWeather_throws() throws Exception {
        WeatherRemoteDataSource.parseWeatherJson(
                "{\"name\":\"London\",\"main\":{\"temp\":1}}", "X");
    }

    // --- parseForecastJson ---

    private static final String TWO_DAY_FORECAST = "{\"list\":["
            + "{\"dt_txt\":\"2026-04-04 09:00:00\",\"main\":{\"temp_min\":10,\"temp_max\":14},\"weather\":[{\"description\":\"clouds\"}]},"
            + "{\"dt_txt\":\"2026-04-04 12:00:00\",\"main\":{\"temp_min\":12,\"temp_max\":18},\"weather\":[{\"description\":\"clear sky\"}]},"
            + "{\"dt_txt\":\"2026-04-04 15:00:00\",\"main\":{\"temp_min\":11,\"temp_max\":16},\"weather\":[{\"description\":\"rain\"}]},"
            + "{\"dt_txt\":\"2026-04-05 09:00:00\",\"main\":{\"temp_min\":8,\"temp_max\":13},\"weather\":[{\"description\":\"fog\"}]},"
            + "{\"dt_txt\":\"2026-04-05 12:00:00\",\"main\":{\"temp_min\":9,\"temp_max\":15},\"weather\":[{\"description\":\"light rain\"}]}"
            + "]}";

    @Test
    public void parseForecastJson_multipleDays_groupsCorrectly() throws Exception {
        List<DailyForecast> days = WeatherRemoteDataSource.parseForecastJson(TWO_DAY_FORECAST);

        assertEquals(2, days.size());
        assertEquals("2026-04-04", days.get(0).date);
        assertEquals("2026-04-05", days.get(1).date);
    }

    @Test
    public void parseForecastJson_aggregatesMinMax_correctly() throws Exception {
        List<DailyForecast> days = WeatherRemoteDataSource.parseForecastJson(TWO_DAY_FORECAST);

        DailyForecast day1 = days.get(0);
        assertEquals(10, day1.tempMin, 0.001);
        assertEquals(18, day1.tempMax, 0.001);
    }

    @Test
    public void parseForecastJson_prefersNoonDescription() throws Exception {
        List<DailyForecast> days = WeatherRemoteDataSource.parseForecastJson(TWO_DAY_FORECAST);

        assertEquals("clear sky", days.get(0).description);
        assertEquals("light rain", days.get(1).description);
    }

    @Test
    public void parseForecastJson_noNoonEntry_usesFirstAvailable() throws Exception {
        String json = "{\"list\":["
                + "{\"dt_txt\":\"2026-04-04 06:00:00\",\"main\":{\"temp_min\":5,\"temp_max\":8},\"weather\":[{\"description\":\"mist\"}]},"
                + "{\"dt_txt\":\"2026-04-04 09:00:00\",\"main\":{\"temp_min\":7,\"temp_max\":10},\"weather\":[{\"description\":\"fog\"}]}"
                + "]}";
        List<DailyForecast> days = WeatherRemoteDataSource.parseForecastJson(json);

        assertEquals(1, days.size());
        assertEquals("mist", days.get(0).description);
    }

    @Test
    public void parseForecastJson_preservesChronologicalOrder() throws Exception {
        List<DailyForecast> days = WeatherRemoteDataSource.parseForecastJson(TWO_DAY_FORECAST);

        assertTrue(days.get(0).date.compareTo(days.get(1).date) < 0);
    }

    @Test
    public void parseForecastJson_emptyList_returnsEmpty() throws Exception {
        List<DailyForecast> days = WeatherRemoteDataSource.parseForecastJson("{\"list\":[]}");

        assertTrue(days.isEmpty());
    }

    @Test(expected = Exception.class)
    public void parseForecastJson_malformedJson_throws() throws Exception {
        WeatherRemoteDataSource.parseForecastJson("garbage");
    }
}
