package com.hingoli.governmentapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LocationSelectionActivity extends AppCompatActivity {

    private static final String TAG = "LocationSelection";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final int LOCATION_SETTINGS_REQUEST_CODE = 1002;

    // UI Elements
    private TextView userNameText;
    private RecyclerView locationRecyclerView;
    private LinearLayout loadingLayout;
    private LinearLayout emptyStateLayout;
    private Button logoutButton;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;
    private String userId;

    // Location
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private Location currentLocation;
    private LocationRequest locationRequest;
    private boolean isLocationUpdatesStarted = false;

    // Data
    private List<LocationModel> userLocations = new ArrayList<>();
    private LocationAdapter locationAdapter;
    private Map<String, LocationModel> locationCache = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_selection);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = mAuth.getCurrentUser();

        // Check if user is logged in
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        userId = currentUser.getUid();

        // Initialize location services
        initializeLocationServices();

        // Initialize UI
        initializeUI();

        // Set up location adapter
        setupRecyclerView();

        // Load user data
        loadUserData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (checkLocationPermission()) {
            startLocationUpdates();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopLocationUpdates();
    }

    private void initializeLocationServices() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        
        // Create location request
        locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
                .setMinUpdateIntervalMillis(5000)
                .build();

        // Initialize location callback
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult.getLastLocation() != null) {
                    currentLocation = locationResult.getLastLocation();
                    updateLocationsWithDistance();
                }
            }
        };
    }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)
                .addOnSuccessListener(unused -> {
                    isLocationUpdatesStarted = true;
                    Log.d(TAG, "Location updates started");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to start location updates", e);
                    checkLocationSettings();
                });
    }

    private void stopLocationUpdates() {
        if (isLocationUpdatesStarted) {
            fusedLocationClient.removeLocationUpdates(locationCallback)
                    .addOnCompleteListener(task -> {
                        isLocationUpdatesStarted = false;
                        Log.d(TAG, "Location updates stopped");
                    });
        }
    }

    private void checkLocationSettings() {
        // Check if location is enabled
        android.location.LocationManager locationManager = 
                (android.location.LocationManager) getSystemService(LOCATION_SERVICE);
        
        if (!locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)) {
            // Show dialog to enable location
            new AlertDialog.Builder(this)
                    .setTitle("Enable Location")
                    .setMessage("Location services are disabled. Please enable them to use this app.")
                    .setPositiveButton("Settings", (dialog, which) -> {
                        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        startActivityForResult(intent, LOCATION_SETTINGS_REQUEST_CODE);
                    })
                    .setNegativeButton("Cancel", (dialog, which) -> 
                            Toast.makeText(this, "Location is required to check attendance", 
                                    Toast.LENGTH_LONG).show())
                    .show();
        }
    }

    private void initializeUI() {
        userNameText = findViewById(R.id.userNameText);
        locationRecyclerView = findViewById(R.id.locationRecyclerView);
        loadingLayout = findViewById(R.id.loadingLayout);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        logoutButton = findViewById(R.id.logoutButton);

        // Set welcome text with user email
        String email = currentUser.getEmail();
        if (email != null) {
            userNameText.setText("Welcome, " + email);
        }

        // Set up logout button
        logoutButton.setOnClickListener(v -> logout());

        // Initially show loading state
        showLoadingState();
    }

    private void setupRecyclerView() {
        locationAdapter = new LocationAdapter();
        locationRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        locationRecyclerView.setAdapter(locationAdapter);
    }

    private void loadUserData() {
        db.collection("users").document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Get user name for welcome message
                        String name = documentSnapshot.getString("name");
                        if (name != null && !name.isEmpty()) {
                            userNameText.setText("Welcome, " + name);
                        }

                        // Get user's assigned locations
                        loadUserLocations(documentSnapshot);
                    } else {
                        showEmptyState();
                        Log.w(TAG, "User document not found");
                    }
                })
                .addOnFailureListener(e -> {
                    showEmptyState();
                    Log.e(TAG, "Error loading user data", e);
                    Toast.makeText(this, "Error loading user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadUserLocations(DocumentSnapshot userDocument) {
        // Get location IDs from user document
        List<String> locationIds = new ArrayList<>();
        Object locationIdsObj = userDocument.get("locationIds");
        
        if (locationIdsObj instanceof List) {
            List<?> tempList = (List<?>) locationIdsObj;
            for (Object obj : tempList) {
                if (obj != null && !obj.toString().isEmpty()) {
                    locationIds.add(obj.toString());
                }
            }
        }

        if (locationIds.isEmpty()) {
            showEmptyState();
            return;
        }

        // Create a map to store location details
        Map<String, LocationModel> locationsMap = new HashMap<>();

        // Batch get all locations at once
        db.collection("locations")
                .whereIn("__name__", locationIds)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    for (DocumentSnapshot locationDoc : querySnapshot.getDocuments()) {
                        String locationId = locationDoc.getId();
                        
                        // Check cache first
                        if (locationCache.containsKey(locationId)) {
                            locationsMap.put(locationId, locationCache.get(locationId));
                            continue;
                        }

                        String officeName = locationDoc.getString("officeName");
                        String taluka = locationDoc.getString("taluka");
                        Double latitude = locationDoc.getDouble("latitude");
                        Double longitude = locationDoc.getDouble("longitude");
                        
                        int radius = getLocationRadius(locationDoc);

                        if (officeName != null && latitude != null && longitude != null) {
                            LocationModel location = new LocationModel(
                                    locationId,
                                    officeName,
                                    taluka != null ? taluka : "",
                                    latitude,
                                    longitude,
                                    radius
                            );
                            
                            locationsMap.put(locationId, location);
                            locationCache.put(locationId, location); // Cache the location
                        }
                    }

                    if (!locationsMap.isEmpty()) {
                        userLocations = new ArrayList<>(locationsMap.values());
                        locationAdapter.updateLocations(userLocations);
                        
                        if (currentLocation != null) {
                            updateLocationsWithDistance();
                        }
                        
                        showLocationList();
                    } else {
                        showEmptyState();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading locations", e);
                    showEmptyState();
                });
    }

    private int getLocationRadius(DocumentSnapshot locationDoc) {
        int radius = 100; // Default
        Object radiusObj = locationDoc.get("radius");
        if (radiusObj instanceof Long) {
            radius = ((Long) radiusObj).intValue();
        } else if (radiusObj instanceof Integer) {
            radius = (Integer) radiusObj;
        } else if (radiusObj instanceof Double) {
            radius = ((Double) radiusObj).intValue();
        }
        return radius;
    }

    private boolean checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return false;
        }
        return true;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == LOCATION_SETTINGS_REQUEST_CODE) {
            // Check if location is now enabled
            android.location.LocationManager locationManager = 
                    (android.location.LocationManager) getSystemService(LOCATION_SERVICE);
            if (locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)) {
                startLocationUpdates();
            } else {
                Toast.makeText(this, "Location is required to check attendance", 
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void updateLocationsWithDistance() {
        if (currentLocation == null || userLocations.isEmpty()) {
            return;
        }

        for (LocationModel location : userLocations) {
            Location officeLoc = new Location("office");
            officeLoc.setLatitude(location.getLatitude());
            officeLoc.setLongitude(location.getLongitude());
            
            // Calculate distance
            float distanceInMeters = currentLocation.distanceTo(officeLoc);
            location.setDistanceFromUser(distanceInMeters);
            
            // Update in-range status
            location.setInRange(distanceInMeters <= location.getRadius());
        }
        
        // Update the adapter
        locationAdapter.notifyDataSetChanged();
    }

    private void showLocationList() {
        loadingLayout.setVisibility(View.GONE);
        emptyStateLayout.setVisibility(View.GONE);
        locationRecyclerView.setVisibility(View.VISIBLE);
    }

    private void showEmptyState() {
        loadingLayout.setVisibility(View.GONE);
        locationRecyclerView.setVisibility(View.GONE);
        emptyStateLayout.setVisibility(View.VISIBLE);
    }

    private void showLoadingState() {
        emptyStateLayout.setVisibility(View.GONE);
        locationRecyclerView.setVisibility(View.GONE);
        loadingLayout.setVisibility(View.VISIBLE);
    }

    private void logout() {
        mAuth.signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    // Location Model class
    private static class LocationModel {
        private String id;
        private String name;
        private String address;
        private double latitude;
        private double longitude;
        private int radius;
        private float distanceFromUser;
        private boolean inRange;

        public LocationModel(String id, String name, String address, double latitude, double longitude, int radius) {
            this.id = id;
            this.name = name;
            this.address = address;
            this.latitude = latitude;
            this.longitude = longitude;
            this.radius = radius;
            this.distanceFromUser = -1; // Unknown initially
            this.inRange = false;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getAddress() { return address; }
        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }
        public int getRadius() { return radius; }
        public float getDistanceFromUser() { return distanceFromUser; }
        public boolean isInRange() { return inRange; }

        public void setDistanceFromUser(float distanceFromUser) {
            this.distanceFromUser = distanceFromUser;
        }

        public void setInRange(boolean inRange) {
            this.inRange = inRange;
        }
    }

    // Adapter for the RecyclerView
    private class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.LocationViewHolder> {
        
        private List<LocationModel> locations = new ArrayList<>();

        @NonNull
        @Override
        public LocationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_location, parent, false);
            return new LocationViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull LocationViewHolder holder, int position) {
            LocationModel location = locations.get(position);
            holder.bind(location);
        }

        @Override
        public int getItemCount() {
            return locations.size();
        }

        public void updateLocations(List<LocationModel> newLocations) {
            this.locations = newLocations;
            notifyDataSetChanged();
        }

        class LocationViewHolder extends RecyclerView.ViewHolder {
            private TextView locationNameText;
            private TextView locationAddressText;
            private TextView locationStatusText;
            private Button selectLocationButton;

            public LocationViewHolder(@NonNull View itemView) {
                super(itemView);
                locationNameText = itemView.findViewById(R.id.locationNameText);
                locationAddressText = itemView.findViewById(R.id.locationAddressText);
                locationStatusText = itemView.findViewById(R.id.locationStatusText);
                selectLocationButton = itemView.findViewById(R.id.selectLocationButton);
            }

            public void bind(LocationModel location) {
                // Set basic location info
                locationNameText.setText(location.getName());
                
                if (location.getAddress().isEmpty()) {
                    locationAddressText.setVisibility(View.GONE);
                } else {
                    locationAddressText.setText(location.getAddress());
                    locationAddressText.setVisibility(View.VISIBLE);
                }

                // Set status based on distance
                if (location.getDistanceFromUser() < 0) {
                    // Distance not calculated yet
                    locationStatusText.setText("Checking location...");
                    locationStatusText.setTextColor(getResources().getColor(android.R.color.darker_gray));
                    locationStatusText.setCompoundDrawablesWithIntrinsicBounds(
                            android.R.drawable.ic_menu_mylocation, 0, 0, 0);
                    locationStatusText.getCompoundDrawables()[0].setTint(getResources().getColor(android.R.color.darker_gray));
                } else if (location.isInRange()) {
                    // In range
                    locationStatusText.setText(String.format("In range (%.0fm away)", location.getDistanceFromUser()));
                    locationStatusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    locationStatusText.setCompoundDrawablesWithIntrinsicBounds(
                            android.R.drawable.ic_menu_mylocation, 0, 0, 0);
                    locationStatusText.getCompoundDrawables()[0].setTint(getResources().getColor(android.R.color.holo_green_dark));
                    
                    // Enable select button
                    selectLocationButton.setEnabled(true);
                    selectLocationButton.setAlpha(1.0f);
                } else {
                    // Out of range
                    locationStatusText.setText(String.format("Out of range (%.0fm away)", location.getDistanceFromUser()));
                    locationStatusText.setTextColor(getResources().getColor(android.R.color.holo_red_light));
                    locationStatusText.setCompoundDrawablesWithIntrinsicBounds(
                            android.R.drawable.ic_menu_mylocation, 0, 0, 0);
                    locationStatusText.getCompoundDrawables()[0].setTint(getResources().getColor(android.R.color.holo_red_light));
                    
                    // Disable select button
                    selectLocationButton.setEnabled(false);
                    selectLocationButton.setAlpha(0.5f);
                }

                // Set button click listener
                selectLocationButton.setOnClickListener(v -> {
                    if (location.isInRange()) {
                        // Start attendance activity with the selected location
                        Intent intent = new Intent(LocationSelectionActivity.this, AttendanceActivity.class);
                        intent.putExtra("location_id", location.getId());
                        intent.putExtra("location_name", location.getName());
                        intent.putExtra("location_latitude", location.getLatitude());
                        intent.putExtra("location_longitude", location.getLongitude());
                        intent.putExtra("location_radius", location.getRadius());
                        startActivity(intent);
                    } else {
                        Toast.makeText(LocationSelectionActivity.this, 
                                "You must be within range of this location to check in", 
                                Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
    }
} 
