package com.smartbus.passengerapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

// --- OLA IMPORTS ---
import com.ola.mapsdk.camera.MapControlSettings;
import com.ola.mapsdk.view.OlaMap;
import com.ola.mapsdk.view.OlaMapView;
import com.ola.mapsdk.interfaces.OlaMapCallback;
import com.ola.mapsdk.view.Marker;
import com.ola.mapsdk.model.OlaLatLng;
import com.ola.mapsdk.model.OlaMarkerOptions;

// --- FIREBASE IMPORTS ---
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

// --- GPS IMPORTS ---
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

public class TrackBusActivity extends AppCompatActivity {

    private OlaMapView mapView;
    private OlaMap olaMap;
    private String vehicleId;
    private DatabaseReference locationRef;
    private FusedLocationProviderClient fusedLocationClient;

    private Marker busMarker;
    private Marker myMarker;

    private boolean isFirstZoom = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            getWindow().setStatusBarColor(android.graphics.Color.WHITE);
        }
        setContentView(R.layout.activity_track_bus);

        vehicleId = getIntent().getStringExtra("VEHICLE_ID");
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        mapView = findViewById(R.id.olaMapView);
        String apiKey = "MiAE94glZESbnCTF0WV7yT9kyIUOmuLbRIJbx2YH";

        mapView.getMap(apiKey,
                new OlaMapCallback() {
                    @Override
                    public void onMapReady(OlaMap map) {
                        olaMap = map;
                        Toast.makeText(TrackBusActivity.this, "Map Ready!", Toast.LENGTH_SHORT).show();
                        showMyLocation();
                        if (vehicleId != null) subscribeToBusLocation();
                    }

                    @Override
                    public void onMapError(String error) {
                        Toast.makeText(TrackBusActivity.this, "Map Error: " + error, Toast.LENGTH_LONG).show();
                    }
                },
                new MapControlSettings.Builder().build()
        );
    }

    // --- 1. SHOW MY LOCATION (Blue Dot) ---
    private void showMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, new OnSuccessListener<Location>() {
            @Override
            public void onSuccess(Location location) {
                if (location != null && olaMap != null) {
                    try {
                        OlaLatLng myLatLng = new OlaLatLng(location.getLatitude(), location.getLongitude(), 0);

                        if (myMarker == null) {
                            // 1. Create Marker (Default Red)
                            OlaMarkerOptions options = new OlaMarkerOptions.Builder()
                                    .setMarkerId("me")
                                    .setPosition(myLatLng)
                                    .setIsIconClickable(true)
                                    .setIsAnimationEnable(true)
                                    .build();

                            myMarker = olaMap.addMarker(options);

                            // 2. CHANGE TO BLUE DOT IMMEDIATELY
                            // Using the official method you found!
                            if (myMarker != null) {
                                myMarker.updateIconIntRes(R.drawable.blue_dot);
                            }

                            olaMap.zoomToLocation(myLatLng, 15.0);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    // --- 2. SHOW BUS LOCATION (Red Pin) ---
    private void subscribeToBusLocation() {
        locationRef = FirebaseDatabase.getInstance().getReference("buses")
                .child(vehicleId).child("location");

        locationRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists() && olaMap != null) {
                    Double lat = snapshot.child("latitude").getValue(Double.class);
                    Double lng = snapshot.child("longitude").getValue(Double.class);

                    if (lat != null && lng != null) {
                        try {
                            OlaLatLng busLatLng = new OlaLatLng(lat, lng, 0);

                            if (busMarker == null) {
                                // Bus remains Default Red
                                OlaMarkerOptions options = new OlaMarkerOptions.Builder()
                                        .setMarkerId("bus_" + vehicleId)
                                        .setPosition(busLatLng)
                                        .setIsIconClickable(true)
                                        .setIsAnimationEnable(true)
                                        .build();

                                busMarker = olaMap.addMarker(options);
                            } else {
                                busMarker.setPosition(busLatLng);
                            }

                            if (isFirstZoom) {
                                olaMap.zoomToLocation(busLatLng, 16.0);
                                isFirstZoom = false;
                            }
                        } catch (Exception e) {
                            System.out.println("Tracking Error: " + e.getMessage());
                        }
                    }
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {}
        });
    }

    @Override protected void onStart() { super.onStart(); if(mapView!=null) mapView.onStart(); }
    @Override protected void onStop() { super.onStop(); if(mapView!=null) mapView.onStop(); }
    @Override protected void onDestroy() { super.onDestroy(); if(mapView!=null) mapView.onDestroy(); }
}