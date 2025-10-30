package com.example.baithuchanh2.b2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.baithuchanh2.R;

public class FullScreenCardActivity extends AppCompatActivity {

    public static final String EXTRA_IMAGE_RES_ID = "image_res_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fullscreen_card);

        ImageView imageViewFullScreen = findViewById(R.id.imageViewFullScreen);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra(EXTRA_IMAGE_RES_ID)) {
            int imageResId = intent.getIntExtra(EXTRA_IMAGE_RES_ID, 0);
            if (imageResId != 0) {
                imageViewFullScreen.setImageResource(imageResId);
            }
        }
    }
}
