package com.smartbus.passengerapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SearchBusActivity extends AppCompatActivity {

    // CHANGED: From Spinner to AutoCompleteTextView
    private AutoCompleteTextView autoFrom, autoTo;
    private Button btnSearch;
    private RecyclerView recyclerView;
    private BusAdapter adapter;
    private ArrayList<BusModel> busList;
    private DatabaseReference busesRef;

    // Global variable to keep track of the listener
    private ValueEventListener activeListener;

    // Cache to hold all route data
    private Map<String, ArrayList<String>> allRoutesMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            getWindow().setStatusBarColor(android.graphics.Color.WHITE);
        }
        setContentView(R.layout.activity_search_bus);

        // Bind Views (Ensure XML IDs match these)
        autoFrom = findViewById(R.id.autoCompleteFrom);
        autoTo = findViewById(R.id.autoCompleteTo);
        btnSearch = findViewById(R.id.btnSearch);
        recyclerView = findViewById(R.id.recyclerViewBuses);

        // 1. GET ALL STOPS FROM ROUTE DATA
        // This combines stops from ALL routes (Pune-Mumbai, Pune-Sangamner, etc.) into one list
        allRoutesMap = RouteData.getRoutes();
        List<String> allUniqueStops = getAllUniqueStops();

        // 2. SETUP AUTOCOMPLETE ADAPTER
        ArrayAdapter<String> adapterStops = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, allUniqueStops);
        autoFrom.setAdapter(adapterStops);
        autoTo.setAdapter(adapterStops);

        busList = new ArrayList<>();
        adapter = new BusAdapter(this, busList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        busesRef = FirebaseDatabase.getInstance().getReference("buses");

        btnSearch.setOnClickListener(v -> searchBuses());
    }

    // Helper to merge all stops into one list for the dropdown
    private List<String> getAllUniqueStops() {
        Set<String> uniqueStops = new HashSet<>();
        if (allRoutesMap != null) {
            for (ArrayList<String> routeStops : allRoutesMap.values()) {
                uniqueStops.addAll(routeStops);
            }
        }
        List<String> sortedStops = new ArrayList<>(uniqueStops);
        Collections.sort(sortedStops); // Sort Alphabetically
        return sortedStops;
    }

    private void searchBuses() {
        String sFrom = autoFrom.getText().toString().trim();
        String sTo = autoTo.getText().toString().trim();

        if (sFrom.isEmpty() || sTo.isEmpty()) {
            Toast.makeText(this, "Please select stops", Toast.LENGTH_SHORT).show();
            return;
        }

        if (sFrom.equals(sTo)) {
            Toast.makeText(this, "Source and Destination cannot be same", Toast.LENGTH_SHORT).show();
            return;
        }

        // Pass route names to adapter for later use (Booking)
        adapter.setUserRoute(sFrom, sTo);

        // --- STEP 1: REMOVE OLD LISTENER ---
        if (activeListener != null) {
            busesRef.removeEventListener(activeListener);
        }

        // --- STEP 2: CREATE NEW REAL-TIME LISTENER ---
        activeListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                busList.clear();

                for (DataSnapshot busSnap : snapshot.getChildren()) {
                    String busNo = busSnap.getKey();
                    String routeName = busSnap.child("route").getValue(String.class);

                    // --- SMART CHECK: Does this bus go to the requested stops? ---
                    // Retrieve the specific stop list for THIS bus's route
                    ArrayList<String> thisRouteStops = allRoutesMap.get(routeName);

                    if (thisRouteStops == null) continue; // Route not found in local data

                    // Find indices based on THIS specific route list
                    int startIdx = thisRouteStops.indexOf(sFrom);
                    int endIdx = thisRouteStops.indexOf(sTo);

                    // If stops are not in this route, or direction is wrong (e.g. going backward), skip bus
                    if (startIdx == -1 || endIdx == -1 || startIdx >= endIdx) {
                        continue;
                    }

                    // --- CALCULATION ---
                    int totalCapacity = 40;
                    int bookedCount = 0;
                    DataSnapshot ticketsSnap = busSnap.child("active_tickets");

                    for (DataSnapshot ticket : ticketsSnap.getChildren()) {
                        Integer tStart = ticket.child("startIdx").getValue(Integer.class);
                        Integer tEnd = ticket.child("endIdx").getValue(Integer.class);

                        if (tStart != null && tEnd != null) {
                            // Check overlap using indices specific to THIS route
                            if (isOverlapping(startIdx, endIdx, tStart, tEnd)) {
                                bookedCount++;
                            }
                        }
                    }

                    int availableSeats = totalCapacity - bookedCount;
                    if (availableSeats < 0) availableSeats = 0;

                    busList.add(new BusModel(busNo, routeName, availableSeats));
                }

                adapter.notifyDataSetChanged();

                if (busList.isEmpty()) {
                    Toast.makeText(SearchBusActivity.this, "No direct bus found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        // --- STEP 3: ATTACH THE LISTENER ---
        busesRef.addValueEventListener(activeListener);
    }

    private boolean isOverlapping(int uStart, int uEnd, int tStart, int tEnd) {
        // Logic: Max(Start1, Start2) < Min(End1, End2)
        return Math.max(uStart, tStart) < Math.min(uEnd, tEnd);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (activeListener != null) {
            busesRef.removeEventListener(activeListener);
        }
    }
}