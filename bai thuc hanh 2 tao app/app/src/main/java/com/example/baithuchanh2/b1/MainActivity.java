package com.example.baithuchanh2.b1;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.baithuchanh2.R;

import java.util.ArrayList;
import java.util.Arrays;

public class MainActivity extends AppCompatActivity {

    private static final String HISTORY_PREFS_NAME = "CalculatorHistory";
    private static final String HISTORY_KEY = "history";
    private static final String HISTORY_SEPARATOR = "__HIST_SEP__";

    EditText editTextNumber1, editTextNumber2;
    Button buttonAdd, buttonSubtract, buttonMultiply, buttonDivide;
    TextView textViewResult, textViewHistory;
    ArrayList<String> historyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editTextNumber1 = findViewById(R.id.editTextNumber1);
        editTextNumber2 = findViewById(R.id.editTextNumber2);
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonSubtract = findViewById(R.id.buttonSubtract);
        buttonMultiply = findViewById(R.id.buttonMultiply);
        buttonDivide = findViewById(R.id.buttonDivide);
        textViewResult = findViewById(R.id.textViewResult);
        textViewHistory = findViewById(R.id.textViewHistory);

        loadHistory();
        updateHistory();

        buttonAdd.setOnClickListener(v -> calculate('+'));
        buttonSubtract.setOnClickListener(v -> calculate('-'));
        buttonMultiply.setOnClickListener(v -> calculate('*'));
        buttonDivide.setOnClickListener(v -> calculate('/'));
    }

    private void calculate(char operator) {
        String num1Str = editTextNumber1.getText().toString();
        String num2Str = editTextNumber2.getText().toString();

        if (num1Str.isEmpty() || num2Str.isEmpty()) {
            Toast.makeText(MainActivity.this, "Vui lòng nhập đủ hai số", Toast.LENGTH_SHORT).show();
            return;
        }

        double num1 = Double.parseDouble(num1Str);
        double num2 = Double.parseDouble(num2Str);
        double result = 0;

        switch (operator) {
            case '+':
                result = num1 + num2;
                break;
            case '-':
                result = num1 - num2;
                break;
            case '*':
                result = num1 * num2;
                break;
            case '/':
                if (num2 == 0) {
                    Toast.makeText(MainActivity.this, "Không thể chia cho 0", Toast.LENGTH_SHORT).show();
                    return;
                }
                result = num1 / num2;
                break;
        }
        String calculation = num1 + " " + operator + " " + num2 + " = " + result;
        historyList.add(calculation);
        updateHistory();
        saveHistory();
        textViewResult.setText("Kết quả: " + result);
    }

    private void updateHistory() {
        StringBuilder historyText = new StringBuilder();
        for (String calculation : historyList) {
            historyText.append(calculation).append("\n");
        }
        textViewHistory.setText(historyText.toString());
    }

    private void saveHistory() {
        SharedPreferences prefs = getSharedPreferences(HISTORY_PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        String historyString = TextUtils.join(HISTORY_SEPARATOR, historyList);
        editor.putString(HISTORY_KEY, historyString);
        editor.apply();
    }

    private void loadHistory() {
        SharedPreferences prefs = getSharedPreferences(HISTORY_PREFS_NAME, MODE_PRIVATE);
        String historyString = prefs.getString(HISTORY_KEY, "");
        if (!historyString.isEmpty()) {
            historyList = new ArrayList<>(Arrays.asList(historyString.split(HISTORY_SEPARATOR)));
        }
    }
}
