package com.example.myfirstapplication.data;

import com.example.myfirstapplication.model.DailyForecast;
import com.example.myfirstapplication.model.WeatherResult;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Handles HTTP requests to OpenWeatherMap and parses JSON responses. */
public class WeatherRemoteDataSource {

    private final String apiKey;

    public WeatherRemoteDataSource(String apiKey) {
        this.apiKey = apiKey;
    }

    /** Blocking call — must be called off the main thread. */
    public WeatherResult fetchWeather(String city) throws Exception {
        String encoded = URLEncoder.encode(city, StandardCharsets.UTF_8.name());
        String urlStr = "https://api.openweathermap.org/data/2.5/weather?q="
                + encoded + "&units=metric&appid=" + apiKey;

        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10_000);
        conn.setReadTimeout(10_000);

        try {
            int code = conn.getResponseCode();
            if (code == 404) throw new Exception("City not found.");
            if (code != HttpURLConnection.HTTP_OK) throw new Exception("Server error: " + code);

            String body = readStream(conn.getInputStream());
            return parseWeatherJson(body, city);
        } finally {
            conn.disconnect();
        }
    }

    /** Blocking call — must be called off the main thread. */
    public List<DailyForecast> fetchForecast(String city) throws Exception {
        String encoded = URLEncoder.encode(city, StandardCharsets.UTF_8.name());
        String urlStr = "https://api.openweathermap.org/data/2.5/forecast?q="
                + encoded + "&units=metric&appid=" + apiKey;

        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10_000);
        conn.setReadTimeout(10_000);

        try {
            int code = conn.getResponseCode();
            if (code == 404) throw new Exception("City not found.");
            if (code != HttpURLConnection.HTTP_OK) throw new Exception("Server error: " + code);

            String body = readStream(conn.getInputStream());
            return parseForecastJson(body);
        } finally {
            conn.disconnect();
        }
    }

    static WeatherResult parseWeatherJson(String json, String fallbackCity) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONObject main = root.getJSONObject("main");
        double temp = main.getDouble("temp");
        String name = root.optString("name", fallbackCity);
        JSONArray weatherArr = root.getJSONArray("weather");
        String desc = weatherArr.getJSONObject(0).optString("description", "");
        return new WeatherResult(name, temp, desc);
    }

    /**
     * Groups the 3-hour entries by date, computing min/max temp and
     * picking the noon entry's description for each day.
     */
    static List<DailyForecast> parseForecastJson(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONArray list = root.getJSONArray("list");

        // LinkedHashMap preserves insertion order (chronological)
        Map<String, double[]> minMax = new LinkedHashMap<>();
        Map<String, String> noonDescription = new LinkedHashMap<>();

        for (int i = 0; i < list.length(); i++) {
            JSONObject entry = list.getJSONObject(i);
            String dtTxt = entry.getString("dt_txt");
            String date = dtTxt.substring(0, 10);
            String time = dtTxt.substring(11, 16);

            JSONObject main = entry.getJSONObject("main");
            double tMin = main.getDouble("temp_min");
            double tMax = main.getDouble("temp_max");

            double[] range = minMax.get(date);
            if (range == null) {
                minMax.put(date, new double[]{tMin, tMax});
            } else {
                if (tMin < range[0]) range[0] = tMin;
                if (tMax > range[1]) range[1] = tMax;
            }

            if ("12:00".equals(time) || !noonDescription.containsKey(date)) {
                JSONArray weatherArr = entry.getJSONArray("weather");
                String desc = weatherArr.getJSONObject(0).optString("description", "");
                noonDescription.put(date, desc);
            }
        }

        List<DailyForecast> days = new ArrayList<>();
        for (Map.Entry<String, double[]> e : minMax.entrySet()) {
            String date = e.getKey();
            double[] range = e.getValue();
            String desc = noonDescription.getOrDefault(date, "");
            days.add(new DailyForecast(date, range[0], range[1], desc));
        }
        return days;
    }

    private static String readStream(InputStream is) throws java.io.IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }
}
