package com.example.myfirstapplication.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myfirstapplication.BuildConfig;
import com.example.myfirstapplication.R;
import com.example.myfirstapplication.data.WeatherRemoteDataSource;
import com.example.myfirstapplication.data.WeatherRepository;
import com.example.myfirstapplication.model.DailyForecast;
import com.example.myfirstapplication.model.WeatherResult;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editCity;
    private Button buttonGetWeather;
    private TextView textCityName;
    private TextView textTemperature;
    private TextView textDescription;
    private TextView textStatus;
    private TextView textForecastHeader;
    private LinearLayout forecastContainer;

    private WeatherRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editCity = findViewById(R.id.edit_city);
        buttonGetWeather = findViewById(R.id.button_get_weather);
        textCityName = findViewById(R.id.text_city_name);
        textTemperature = findViewById(R.id.text_temperature);
        textDescription = findViewById(R.id.text_description);
        textStatus = findViewById(R.id.text_status);
        textForecastHeader = findViewById(R.id.text_forecast_header);
        forecastContainer = findViewById(R.id.forecast_container);

        String apiKey = BuildConfig.OPENWEATHER_API_KEY;
        WeatherRemoteDataSource remoteDataSource = new WeatherRemoteDataSource(apiKey);
        repository = new WeatherRepository(remoteDataSource);

        buttonGetWeather.setOnClickListener(v -> onGetWeatherClick());
    }

    private void onGetWeatherClick() {
        String city = editCity.getText().toString().trim();
        if (city.isEmpty()) {
            showError("Please enter a city name.");
            return;
        }
        fetchWeather(city);
    }

    private void fetchWeather(String city) {
        new Thread(() -> {
            try {
                WeatherResult current = repository.getWeather(city);
                List<DailyForecast> forecast = repository.getForecast(city);
                runOnUiThread(() -> {
                    updateWeatherUI(current);
                    updateForecastUI(forecast);
                });
            } catch (Exception e) {
                Log.e("MainActivity", "Fetch failed", e);
                String msg = (e.getMessage() != null) ? e.getMessage() : "Network or parse error.";
                runOnUiThread(() -> showError(msg));
            }
        }).start();
    }

    private void updateWeatherUI(WeatherResult result) {
        textStatus.setText("");
        textStatus.setVisibility(View.GONE);
        textCityName.setText(result.cityName);
        textCityName.setVisibility(View.VISIBLE);
        textTemperature.setText(getString(R.string.format_temperature, result.tempCelsius));
        textTemperature.setVisibility(View.VISIBLE);
        textDescription.setText(result.description);
        textDescription.setVisibility(View.VISIBLE);
    }

    private void updateForecastUI(List<DailyForecast> forecast) {
        forecastContainer.removeAllViews();
        textForecastHeader.setVisibility(View.VISIBLE);
        forecastContainer.setVisibility(View.VISIBLE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (DailyForecast day : forecast) {
            View row = inflater.inflate(R.layout.item_daily_forecast, forecastContainer, false);

            TextView dateView = row.findViewById(R.id.text_forecast_date);
            TextView tempsView = row.findViewById(R.id.text_forecast_temps);
            TextView descView = row.findViewById(R.id.text_forecast_desc);

            dateView.setText(formatDate(day.date));
            tempsView.setText(getString(R.string.format_forecast_temps,
                    day.tempMin, day.tempMax, day.tempMean));
            descView.setText(day.description);

            forecastContainer.addView(row);
        }
    }

    private void showError(String message) {
        textCityName.setVisibility(View.GONE);
        textTemperature.setVisibility(View.GONE);
        textDescription.setVisibility(View.GONE);
        textForecastHeader.setVisibility(View.GONE);
        forecastContainer.setVisibility(View.GONE);
        textStatus.setText(message);
        textStatus.setVisibility(View.VISIBLE);
    }

    /** Converts "2026-04-04" to "Sat 04 Apr". */
    private static String formatDate(String isoDate) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            SimpleDateFormat output = new SimpleDateFormat("EEE dd MMM", Locale.getDefault());
            Date date = input.parse(isoDate);
            return date != null ? output.format(date) : isoDate;
        } catch (ParseException e) {
            return isoDate;
        }
    }
}
