package com.example.baithuchanh2.b2;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.baithuchanh2.R;

import java.util.ArrayList;
import java.util.List;

public class CardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_card);

        RecyclerView recyclerViewCards = findViewById(R.id.recyclerViewCards);
        recyclerViewCards.setLayoutManager(new GridLayoutManager(this, 2));

        List<Integer> cardList = new ArrayList<>();
        cardList.add(android.R.drawable.ic_menu_gallery);
        cardList.add(android.R.drawable.ic_menu_camera);
        cardList.add(android.R.drawable.ic_menu_compass);
        cardList.add(android.R.drawable.ic_menu_directions);
        cardList.add(android.R.drawable.ic_menu_mapmode);
        cardList.add(android.R.drawable.ic_menu_month);


        CardAdapter adapter = new CardAdapter(this, cardList);
        recyclerViewCards.setAdapter(adapter);
    }
}
