package com.example.baithuchanh2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.baithuchanh2.b1.MainActivity;
import com.example.baithuchanh2.b2.Bai2MainActivity;
import com.example.baithuchanh2.b3.Bai3Activity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Button buttonBai1 = findViewById(R.id.buttonBai1);
        Button buttonBai2 = findViewById(R.id.buttonBai2);
        Button buttonBai3 = findViewById(R.id.buttonBai3);

        buttonBai1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        buttonBai2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, Bai2MainActivity.class);
                startActivity(intent);
            }
        });

        buttonBai3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, Bai3Activity.class);
                startActivity(intent);
            }
        });
    }
}
