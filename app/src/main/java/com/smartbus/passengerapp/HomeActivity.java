package com.smartbus.passengerapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private Button btnSearchBus, btnTimetable, btnBusStand;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            getWindow().setStatusBarColor(android.graphics.Color.WHITE);
        }
        setContentView(R.layout.activity_home);

        btnSearchBus = findViewById(R.id.btnSearchBus);
        btnTimetable = findViewById(R.id.btnTimetable);
        btnBusStand = findViewById(R.id.btnBusStand);

        // 1. Click "Search Bus" -> Go to Search Screen
        btnSearchBus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // We will create SearchBusActivity in the next step!
                Intent intent = new Intent(HomeActivity.this, SearchBusActivity.class);
                startActivity(intent);
            }
        });

        // 2. Timetable (Placeholder)
        btnTimetable.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(HomeActivity.this, "Timetable Coming Soon!", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. Bus Stand (Placeholder)
        btnBusStand.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(HomeActivity.this, "Finding Nearest Stand...", Toast.LENGTH_SHORT).show();
            }
        });
    }
}