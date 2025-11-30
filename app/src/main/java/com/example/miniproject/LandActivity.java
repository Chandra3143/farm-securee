package com.example.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapEventsReceiver;
import com.example.miniproject.SerializableGeoPoint;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polygon;
import android.location.Address;
import android.location.Geocoder;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LandActivity extends AppCompatActivity {

    private MapView map;
    private DrawerLayout drawerLayout;
    private MaterialButton btnStartDrawing, btnSaveDrawing;
    private boolean isDrawing = false;
    private List<GeoPoint> geoPoints = new ArrayList<>();
    private Polygon currentDrawingPolygon;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize OSMDroid configuration
        Configuration.getInstance().load(getApplicationContext(),
                getSharedPreferences("osmdroid", MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_land);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        MaterialToolbar toolbar = findViewById(R.id.toolbar_land);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout_land);
        toolbar.setNavigationOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        NavigationView navigationView = findViewById(R.id.nav_view_land);
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull android.view.MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_dashboard) {
                    startActivity(new Intent(LandActivity.this, OwnerDashboardActivity.class));
                    finish();
                } else if (id == R.id.nav_employees) {
                    startActivity(new Intent(LandActivity.this, EmployeeManagementActivity.class));
                    finish();
                } else if (id == R.id.nav_land) {
                    // Already on this activity
                }
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
        });

        map = findViewById(R.id.map);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.getController().setZoom(15.0);
        map.getController().setCenter(new GeoPoint(28.6139, 77.2090)); // Default to Delhi

        // Enable zoom controls
        map.setBuiltInZoomControls(true);
        map.setMultiTouchControls(true);

        btnStartDrawing = findViewById(R.id.btn_start_drawing);
        btnSaveDrawing = findViewById(R.id.btn_save_drawing);
        EditText etSearchLocation = findViewById(R.id.et_search_location);
        ImageButton btnSearchLocation = findViewById(R.id.btn_search_location);

        btnStartDrawing.setOnClickListener(v -> toggleDrawingMode());
        btnSaveDrawing.setOnClickListener(v -> showAddLandDetailsDialog(null)); // Pass null for new land
        btnSearchLocation.setOnClickListener(v -> {
            String locationName = etSearchLocation.getText().toString();
            if (!locationName.isEmpty()) {
                searchLocation(locationName);
            }
        });

        setupMapEvents();
        loadLandsFromFirestore(); // Load existing lands when activity starts
    }

    private void searchLocation(String locationName) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocationName(locationName, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                GeoPoint location = new GeoPoint(address.getLatitude(), address.getLongitude());
                map.getController().setCenter(location);
                map.getController().setZoom(15.0);
            } else {
                Toast.makeText(this, "Location not found", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error searching for location", Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleDrawingMode() {
        isDrawing = !isDrawing;
        if (isDrawing) {
            btnStartDrawing.setText("Stop Drawing");
            btnSaveDrawing.setVisibility(View.VISIBLE);
            geoPoints.clear();
            // Clear only temporary drawing overlays, keep existing land polygons
            clearDrawingOverlays();
            map.invalidate(); // Redraw map
        } else {
            btnStartDrawing.setText("Start Drawing");
            btnSaveDrawing.setVisibility(View.GONE);
            clearDrawingOverlays(); // Clear any partial drawing
            map.invalidate();
            loadLandsFromFirestore(); // Reload lands to show previous ones if any were cleared
        }
    }

    private void clearDrawingOverlays() {
        List<org.osmdroid.views.overlay.Overlay> overlaysToRemove = new ArrayList<>();
        for (org.osmdroid.views.overlay.Overlay overlay : map.getOverlays()) {
            // Remove markers (used for drawing points) and the current drawing polygon
            if (overlay instanceof Marker || (overlay instanceof Polygon && overlay == currentDrawingPolygon)) {
                overlaysToRemove.add(overlay);
            }
        }
        map.getOverlays().removeAll(overlaysToRemove);
    }

    private void setupMapEvents() {
        MapEventsReceiver mapEventsReceiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                if (isDrawing) {
                    addDrawingMarker(p);
                    geoPoints.add(p);
                    drawCurrentPolygon();
                    return true; // Consume event when drawing
                }
                // When not drawing, don't consume the event so polygon click listeners can be triggered.
                return false;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                return false;
            }
        };
        MapEventsOverlay mapEventsOverlay = new MapEventsOverlay(mapEventsReceiver);
        map.getOverlays().add(0, mapEventsOverlay);
    }

    private void addDrawingMarker(GeoPoint p) {
        Marker marker = new Marker(map);
        marker.setPosition(p);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        map.getOverlays().add(marker);
        map.invalidate();
    }

    private void drawCurrentPolygon() {
        if (currentDrawingPolygon != null) {
            map.getOverlays().remove(currentDrawingPolygon);
        }
        if (geoPoints.size() >= 3) {
            currentDrawingPolygon = new Polygon();
            currentDrawingPolygon.setPoints(geoPoints);
            currentDrawingPolygon.getFillPaint().setColor(0x33FF0000); // Semi-transparent red fill
            currentDrawingPolygon.getOutlinePaint().setColor(0xFFFF0000); // Red outline
            map.getOverlays().add(currentDrawingPolygon);
            map.invalidate();
        }
    }

    private void showAddLandDetailsDialog(Land landToEdit) {
        if (landToEdit == null && geoPoints.size() < 3) { // Only check for new land
            Toast.makeText(this, "Please draw a valid boundary (at least 3 points).", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_land_details, null);
        builder.setView(dialogView);

        final EditText etLandName = dialogView.findViewById(R.id.et_land_name);
        final EditText etLandArea = dialogView.findViewById(R.id.et_land_area);
        final EditText etCowsMale = dialogView.findViewById(R.id.et_cows_male);
        final EditText etCowsFemale = dialogView.findViewById(R.id.et_cows_female);
        final EditText etSheepMale = dialogView.findViewById(R.id.et_sheep_male);
        final EditText etSheepFemale = dialogView.findViewById(R.id.et_sheep_female);
        final EditText etChickensMale = dialogView.findViewById(R.id.et_chickens_male);
        final EditText etChickensFemale = dialogView.findViewById(R.id.et_chickens_female);

        if (landToEdit != null) {
            etLandName.setText(landToEdit.name);
            etLandArea.setText(landToEdit.area);
            Map<String, Map<String, Long>> animalsMap = landToEdit.getAnimalsMap();
            if (animalsMap != null) {
                Map<String, Long> cows = animalsMap.get("Cows");
                if (cows != null) {
                    etCowsMale.setText(String.valueOf(cows.getOrDefault("male", 0L)));
                    etCowsFemale.setText(String.valueOf(cows.getOrDefault("female", 0L)));
                }
                Map<String, Long> sheep = animalsMap.get("Sheep");
                if (sheep != null) {
                    etSheepMale.setText(String.valueOf(sheep.getOrDefault("male", 0L)));
                    etSheepFemale.setText(String.valueOf(sheep.getOrDefault("female", 0L)));
                }
                Map<String, Long> chickens = animalsMap.get("Chickens");
                if (chickens != null) {
                    etChickensMale.setText(String.valueOf(chickens.getOrDefault("male", 0L)));
                    etChickensFemale.setText(String.valueOf(chickens.getOrDefault("female", 0L)));
                }
            }
            builder.setTitle("Edit Land Details");
        } else {
            builder.setTitle("Add Land Details");
        }


        builder.setPositiveButton("Save", (dialog, which) -> {
            String landName = etLandName.getText().toString().trim();
            String landArea = etLandArea.getText().toString().trim();

            if (landName.isEmpty()) {
                Toast.makeText(LandActivity.this, "Please enter a land name.", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Map<String, Long>> animals = new HashMap<>();
            addAnimalCount(animals, "Cows", etCowsMale.getText().toString(), etCowsFemale.getText().toString());
            addAnimalCount(animals, "Sheep", etSheepMale.getText().toString(), etSheepFemale.getText().toString());
            addAnimalCount(animals, "Chickens", etChickensMale.getText().toString(), etChickensFemale.getText().toString());

            if (landToEdit == null) {
                // New land
                saveLandToFirestore(landName, landArea, animals, geoPoints);
            } else {
                // Update existing land
                updateLandInFirestore(landToEdit.documentId, landName, landArea, animals);
            }
        });
        builder.setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void addAnimalCount(Map<String, Map<String, Long>> animals, String animalName, String maleCountStr, String femaleCountStr) {
        long maleCount = 0;
        long femaleCount = 0;
        try {
            maleCount = Long.parseLong(maleCountStr);
        } catch (NumberFormatException e) {
            // ignore
        }
        try {
            femaleCount = Long.parseLong(femaleCountStr);
        } catch (NumberFormatException e) {
            // ignore
        }

        if (maleCount > 0 || femaleCount > 0) {
            Map<String, Long> counts = new HashMap<>();
            counts.put("male", maleCount);
            counts.put("female", femaleCount);
            animals.put(animalName, counts);
        }
    }

    private void saveLandToFirestore(String landName, String landArea, Map<String, Map<String, Long>> animals, List<GeoPoint> boundary) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to save land.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> land = new HashMap<>();
        land.put("name", landName);
        land.put("area", landArea);
        land.put("animals", animals);

        // Convert GeoPoint to a Firestore-compatible format (e.g., list of maps)
        List<Map<String, Double>> boundaryData = new ArrayList<>();
        for (GeoPoint gp : boundary) {
            Map<String, Double> point = new HashMap<>();
            point.put("latitude", gp.getLatitude());
            point.put("longitude", gp.getLongitude());
            boundaryData.add(point);
        }
        land.put("boundary", boundaryData);
        land.put("userId", currentUser.getUid());

        db.collection("Lands")
                .add(land)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(LandActivity.this, "Land saved successfully!", Toast.LENGTH_SHORT).show();
                    toggleDrawingMode(); // Exit drawing mode and clears current drawing
                    loadLandsFromFirestore(); // Reload all lands including the new one
                })
                .addOnFailureListener(e -> Toast.makeText(LandActivity.this, "Error saving land: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void updateLandInFirestore(String documentId, String landName, String landArea, Map<String, Map<String, Long>> animals) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to update land.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", landName);
        updates.put("area", landArea);
        updates.put("animals", animals);

        db.collection("Lands").document(documentId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(LandActivity.this, "Land updated successfully!", Toast.LENGTH_SHORT).show();
                    loadLandsFromFirestore(); // Reload lands to reflect changes
                })
                .addOnFailureListener(e -> Toast.makeText(LandActivity.this, "Error updating land: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadLandsFromFirestore() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            // Clear map if no user is logged in
            map.getOverlays().clear();
            map.invalidate();
            return;
        }

        // Clear existing land polygons first, but not the MapEventsOverlay or drawing markers
        List<org.osmdroid.views.overlay.Overlay> overlaysToRemove = new ArrayList<>();
        for (org.osmdroid.views.overlay.Overlay overlay : map.getOverlays()) {
            if (overlay instanceof Polygon) { // Remove all existing polygons
                overlaysToRemove.add(overlay);
            }
        }
        map.getOverlays().removeAll(overlaysToRemove);


        db.collection("Lands")
                .whereEqualTo("userId", currentUser.getUid())
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Land land = document.toObject(Land.class);
                            land.documentId = document.getId();


                            // Draw the loaded polygon on the map
                            if (land.boundary != null && land.boundary.size() >= 3) {
                                Polygon loadedPolygon = new Polygon();
                                loadedPolygon.setPoints(land.getBoundaryAsGeoPoints());
                                loadedPolygon.getFillPaint().setColor(0x3300FF00); // Semi-transparent green fill
                                loadedPolygon.getOutlinePaint().setColor(0xFF00FF00); // Green outline
                                loadedPolygon.setTitle(land.name); // Set title for info window
                                loadedPolygon.setRelatedObject(land); // Attach the Land object
                                loadedPolygon.setOnClickListener(new Polygon.OnClickListener() {
                                    @Override
                                    public boolean onClick(Polygon polygon, MapView mapView, GeoPoint eventPos) {
                                        Land clickedLand = (Land) polygon.getRelatedObject();
                                        if (clickedLand != null) {
                                            showAddLandDetailsDialog(clickedLand); // Show edit dialog
                                            return true; // Consume event
                                        }
                                        return false;
                                    }
                                });
                                map.getOverlays().add(loadedPolygon);
                            }
                        }
                        map.invalidate(); // Redraw map to show loaded lands
                    } else {
                        Toast.makeText(LandActivity.this, "Error loading lands: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
    


    @Override
    public void onResume() {
        super.onResume();
        map.onResume();
        loadLandsFromFirestore(); // Reload lands on resume to ensure latest data
    }

    @Override
    public void onPause() {
        super.onPause();
        map.onPause();
    }
}