package com.example.baithuchanh2.b3;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.baithuchanh2.R;

public class Bai3Activity extends AppCompatActivity {

    public static final String EXTRA_CITY_NAME = "city_name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bai3);

        EditText editTextCity = findViewById(R.id.editTextCity);
        Button buttonShowWeather = findViewById(R.id.buttonShowWeather);

        buttonShowWeather.setOnClickListener(v -> {
            String cityName = editTextCity.getText().toString();
            if (cityName.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên thành phố", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, WeatherDisplayActivity.class);
            intent.putExtra(EXTRA_CITY_NAME, cityName);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_weather, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_about) {
            new AlertDialog.Builder(this)
                    .setTitle("Giới thiệu ứng dụng")
                    .setMessage("Ứng dụng Thời tiết của tôi (My Weather) - Phiên bản 1.0")
                    .setPositiveButton("Đóng", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
