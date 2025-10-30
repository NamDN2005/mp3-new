package com.example.baithuchanh2.b2;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.baithuchanh2.R;

public class GreetingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_greeting);

        EditText editTextRecipientName = findViewById(R.id.editTextRecipientName);
        EditText editTextGreeting = findViewById(R.id.editTextGreeting);
        Button buttonSend = findViewById(R.id.buttonSend);

        buttonSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String recipientName = editTextRecipientName.getText().toString();
                String greeting = editTextGreeting.getText().toString();

                if (recipientName.isEmpty() || greeting.isEmpty()) {
                    Toast.makeText(GreetingActivity.this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                    return;
                }

                String message = "Gửi đến " + recipientName + ":\n" + greeting;
                Toast.makeText(GreetingActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
