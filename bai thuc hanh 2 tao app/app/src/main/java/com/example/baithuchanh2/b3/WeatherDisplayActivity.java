package com.example.baithuchanh2.b3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.baithuchanh2.R;

import java.util.HashMap;
import java.util.Locale;
import java.util.Random;

public class WeatherDisplayActivity extends AppCompatActivity {

    // Simple mock data
    private final HashMap<String, String[]> weatherData = new HashMap<String, String[]>() {{
        put("hanoi", new String[]{"32°C", "65%", "Nắng đẹp", String.valueOf(android.R.drawable.star_on)});
        put("danang", new String[]{"28°C", "70%", "Có mây", String.valueOf(android.R.drawable.ic_menu_compass)});
        put("saigon", new String[]{"26°C", "80%", "Mưa rào", String.valueOf(android.R.drawable.ic_dialog_email)});
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_display);

        TextView textViewCityName = findViewById(R.id.textViewCityName);
        ImageView imageViewWeatherIcon = findViewById(R.id.imageViewWeatherIcon);
        TextView textViewTemperature = findViewById(R.id.textViewTemperature);
        TextView textViewHumidity = findViewById(R.id.textViewHumidity);
        TextView textViewWeatherStatus = findViewById(R.id.textViewWeatherStatus);

        Intent intent = getIntent();
        String cityName = intent.getStringExtra(Bai3Activity.EXTRA_CITY_NAME);

        textViewCityName.setText(cityName);

        String[] data = getWeatherData(cityName);

        textViewTemperature.setText("Nhiệt độ: " + data[0]);
        textViewHumidity.setText("Độ ẩm: " + data[1]);
        textViewWeatherStatus.setText("Trạng thái: " + data[2]);
        imageViewWeatherIcon.setImageResource(Integer.parseInt(data[3]));
    }

    private String[] getWeatherData(String city) {
        String normalizedCity = city.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
        if (weatherData.containsKey(normalizedCity)) {
            return weatherData.get(normalizedCity);
        }
        // Return random data for other cities
        return new String[]{
                (new Random().nextInt(15) + 20) + "°C",
                (new Random().nextInt(40) + 50) + "%",
                "Thời tiết ngẫu nhiên",
                String.valueOf(android.R.drawable.ic_menu_help)
        };
    }
}
