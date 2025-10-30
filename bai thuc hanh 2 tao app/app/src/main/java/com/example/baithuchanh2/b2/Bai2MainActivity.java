package com.example.baithuchanh2.b2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.baithuchanh2.R;

public class Bai2MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bai2_main);

        Button buttonSendGreeting = findViewById(R.id.buttonSendGreeting);
        Button buttonViewCards = findViewById(R.id.buttonViewCards);

        buttonSendGreeting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Bai2MainActivity.this, GreetingActivity.class);
                startActivity(intent);
            }
        });

        buttonViewCards.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Bai2MainActivity.this, CardActivity.class);
                startActivity(intent);
            }
        });
    }
}
