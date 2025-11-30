package com.example.miniproject;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class TrackEmployeeActivity extends AppCompatActivity {

    private MapView map;
    private FirebaseFirestore db;
    private ListenerRegistration locationListener;
    private Marker employeeMarker;
    private String employeeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(getApplicationContext(),
                getSharedPreferences("osmdroid", MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue(getApplicationContext().getPackageName());

        setContentView(R.layout.activity_track_employee);

        db = FirebaseFirestore.getInstance();
        map = findViewById(R.id.map_track_employee);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.getController().setZoom(15.0);

        employeeId = getIntent().getStringExtra("employeeId");
        if (employeeId != null) {
            listenForLocationUpdates();
        }
    }

    private void listenForLocationUpdates() {
        DocumentReference locationRef = db.collection("EmployeeLocations").document(employeeId);
        locationListener = locationRef.addSnapshotListener((snapshot, e) -> {
            if (e != null) {
                return;
            }

            if (snapshot != null && snapshot.exists()) {
                com.google.firebase.firestore.GeoPoint geoPoint = snapshot.getGeoPoint("location");
                if (geoPoint != null) {
                    updateMapLocation(geoPoint);
                }
            }
        });
    }

    private void updateMapLocation(com.google.firebase.firestore.GeoPoint geoPoint) {
        GeoPoint osmGeoPoint = new GeoPoint(geoPoint.getLatitude(), geoPoint.getLongitude());
        if (employeeMarker == null) {
            employeeMarker = new Marker(map);
            employeeMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            map.getOverlays().add(employeeMarker);
        }
        employeeMarker.setPosition(osmGeoPoint);
        map.getController().setCenter(osmGeoPoint);
        map.invalidate();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationListener != null) {
            locationListener.remove();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        map.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        map.onPause();
    }
}
