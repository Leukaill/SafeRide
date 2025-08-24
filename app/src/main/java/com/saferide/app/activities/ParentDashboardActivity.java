package com.saferide.app.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import com.saferide.app.R;
import com.saferide.app.databinding.ActivityParentDashboardBinding;
import com.saferide.app.models.Student;
import com.saferide.app.models.Trip;
import com.saferide.app.models.Bus;
import com.saferide.app.models.Location;
import com.saferide.app.utils.AuthManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Parent Dashboard Activity
 * Shows real-time location of child's bus, trip status, and notifications
 */
public class ParentDashboardActivity extends AppCompatActivity implements OnMapReadyCallback {
    
    private static final String TAG = "ParentDashboard";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    
    private ActivityParentDashboardBinding binding;
    private FirebaseFirestore db;
    private GoogleMap mMap;
    
    private List<Student> myChildren = new ArrayList<>();
    private Trip currentTrip;
    private Bus currentBus;
    private Marker busMarker;
    
    private ListenerRegistration childrenListener;
    private ListenerRegistration tripListener;
    private ListenerRegistration busLocationListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityParentDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setTitle("SafeRide - Parent");

        db = FirebaseFirestore.getInstance();

        setupUI();
        loadChildren();
        setupMapFragment();
    }

    private void setupUI() {
        // Setup refresh functionality
        binding.swipeRefresh.setOnRefreshListener(() -> {
            loadChildren();
            updateTripInformation();
        });

        // Setup children RecyclerView (will be implemented with adapter)
        binding.childrenRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Setup click listeners
        binding.emergencyButton.setOnClickListener(v -> showEmergencyDialog());
        binding.contactDriverButton.setOnClickListener(v -> contactDriver());
        binding.viewHistoryButton.setOnClickListener(v -> viewTripHistory());
    }

    private void setupMapFragment() {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);

        // Check location permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        } else {
            requestLocationPermission();
        }

        // Set initial camera position (can be updated when we have child/bus location)
        LatLng defaultLocation = new LatLng(-1.286389, 36.817223); // Nairobi coordinates
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
    }

    private void requestLocationPermission() {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, 
                Manifest.permission.ACCESS_FINE_LOCATION)) {
            new AlertDialog.Builder(this)
                    .setTitle("Location Permission")
                    .setMessage("This app needs location permission to show your child's bus location on the map.")
                    .setPositiveButton("OK", (dialog, which) -> {
                        ActivityCompat.requestPermissions(this,
                                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                                LOCATION_PERMISSION_REQUEST_CODE);
                    })
                    .show();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                        == PackageManager.PERMISSION_GRANTED) {
                    mMap.setMyLocationEnabled(true);
                }
            } else {
                Toast.makeText(this, "Location permission is required to show bus location", 
                             Toast.LENGTH_LONG).show();
            }
        }
    }

    private void loadChildren() {
        String currentUserId = AuthManager.getCurrentUserId();
        if (currentUserId == null) return;

        binding.swipeRefresh.setRefreshing(true);

        // Query students where parent ID matches current user
        childrenListener = db.collection("students")
                .whereEqualTo("parentId", currentUserId)
                .whereEqualTo("isActive", true)
                .addSnapshotListener((querySnapshot, error) -> {
                    binding.swipeRefresh.setRefreshing(false);
                    
                    if (error != null) {
                        Log.e(TAG, "Error loading children", error);
                        showError("Failed to load children information");
                        return;
                    }

                    if (querySnapshot != null) {
                        myChildren.clear();
                        for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                            Student student = Student.fromMap(document.getData());
                            if (student != null) {
                                myChildren.add(student);
                            }
                        }
                        
                        updateChildrenDisplay();
                        
                        // Load trip information for the first child (can be enhanced for multiple children)
                        if (!myChildren.isEmpty()) {
                            loadTripInformation(myChildren.get(0));
                        }
                    }
                });
    }

    private void updateChildrenDisplay() {
        if (myChildren.isEmpty()) {
            binding.noChildrenText.setVisibility(View.VISIBLE);
            binding.childrenRecyclerView.setVisibility(View.GONE);
            binding.tripInfoCard.setVisibility(View.GONE);
        } else {
            binding.noChildrenText.setVisibility(View.GONE);
            binding.childrenRecyclerView.setVisibility(View.VISIBLE);
            binding.tripInfoCard.setVisibility(View.VISIBLE);
            
            // Update children list (adapter implementation would go here)
            updateChildrenAdapter();
        }
    }

    private void updateChildrenAdapter() {
        // TODO: Implement RecyclerView adapter for children list
        // This would show each child's name, status, and current location
    }

    private void loadTripInformation(Student student) {
        if (student.getBusId() == null || student.getRouteId() == null) {
            binding.tripStatus.setText("No active trip");
            binding.busInfo.setText("Not assigned to bus");
            return;
        }

        // Load current trip for this student's bus
        tripListener = db.collection("trips")
                .whereEqualTo("busId", student.getBusId())
                .whereEqualTo("status", Trip.TripStatus.IN_PROGRESS.name())
                .limit(1)
                .addSnapshotListener((querySnapshot, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Error loading trip information", error);
                        return;
                    }

                    if (querySnapshot != null && !querySnapshot.isEmpty()) {
                        DocumentSnapshot tripDoc = querySnapshot.getDocuments().get(0);
                        currentTrip = Trip.fromMap(tripDoc.getData());
                        updateTripDisplay();
                        loadBusLocation(student.getBusId());
                    } else {
                        binding.tripStatus.setText("No active trip");
                        currentTrip = null;
                    }
                });
    }

    private void loadBusLocation(String busId) {
        // Listen for real-time bus location updates
        busLocationListener = db.collection("buses").document(busId)
                .addSnapshotListener((documentSnapshot, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Error loading bus location", error);
                        return;
                    }

                    if (documentSnapshot != null && documentSnapshot.exists()) {
                        currentBus = Bus.fromMap(documentSnapshot.getData());
                        updateBusLocationOnMap();
                    }
                });
    }

    private void updateTripDisplay() {
        if (currentTrip == null) return;

        binding.tripStatus.setText(currentTrip.getStatus().getDisplayName());
        binding.tripType.setText(currentTrip.getType().getDisplayName());
        
        if (currentTrip.getScheduledStartTime() != null) {
            // Format and display scheduled time
            binding.scheduledTime.setText("Scheduled: " + 
                formatTime(currentTrip.getScheduledStartTime().toDate().toString()));
        }

        if (currentTrip.isDelayed()) {
            binding.delayInfo.setVisibility(View.VISIBLE);
            binding.delayInfo.setText("Delayed by " + currentTrip.getDelayInMinutes() + " minutes");
        } else {
            binding.delayInfo.setVisibility(View.GONE);
        }
    }

    private void updateBusLocationOnMap() {
        if (mMap == null || currentBus == null || currentBus.getCurrentLocation() == null) {
            return;
        }

        Location busLocation = currentBus.getCurrentLocation();
        LatLng busLatLng = new LatLng(busLocation.getLatitude(), busLocation.getLongitude());

        // Remove previous marker
        if (busMarker != null) {
            busMarker.remove();
        }

        // Add new marker
        busMarker = mMap.addMarker(new MarkerOptions()
                .position(busLatLng)
                .title("School Bus - " + currentBus.getLicensePlate())
                .snippet("Status: " + currentBus.getStatus().getDisplayName()));

        // Move camera to bus location
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(busLatLng, 15));

        // Update bus info display
        binding.busInfo.setText("Bus: " + currentBus.getLicensePlate() + 
                              " (" + currentBus.getModel() + ")");
    }

    private void updateTripInformation() {
        if (!myChildren.isEmpty()) {
            loadTripInformation(myChildren.get(0));
        }
    }

    private void showEmergencyDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Emergency Contact")
                .setMessage("Do you want to contact emergency services or the school?")
                .setPositiveButton("Emergency Services", (dialog, which) -> {
                    // Call emergency services
                    Intent callIntent = new Intent(Intent.ACTION_CALL);
                    callIntent.setData(android.net.Uri.parse("tel:911"));
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) 
                            == PackageManager.PERMISSION_GRANTED) {
                        startActivity(callIntent);
                    }
                })
                .setNegativeButton("School", (dialog, which) -> {
                    // Contact school
                    contactSchool();
                })
                .setNeutralButton("Cancel", null)
                .show();
    }

    private void contactDriver() {
        if (currentTrip != null && currentTrip.getDriverId() != null) {
            // Load driver information and show contact options
            db.collection("users").document(currentTrip.getDriverId())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String driverName = documentSnapshot.getString("fullName");
                            String driverPhone = documentSnapshot.getString("phoneNumber");
                            
                            showContactDriverDialog(driverName, driverPhone);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error loading driver information", e);
                        Toast.makeText(this, "Unable to load driver contact", Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(this, "No active trip or driver information available", 
                         Toast.LENGTH_SHORT).show();
        }
    }

    private void showContactDriverDialog(String driverName, String driverPhone) {
        new AlertDialog.Builder(this)
                .setTitle("Contact Driver")
                .setMessage("Driver: " + driverName + "\nPhone: " + driverPhone)
                .setPositiveButton("Call", (dialog, which) -> {
                    Intent callIntent = new Intent(Intent.ACTION_CALL);
                    callIntent.setData(android.net.Uri.parse("tel:" + driverPhone));
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) 
                            == PackageManager.PERMISSION_GRANTED) {
                        startActivity(callIntent);
                    }
                })
                .setNegativeButton("SMS", (dialog, which) -> {
                    Intent smsIntent = new Intent(Intent.ACTION_VIEW);
                    smsIntent.setData(android.net.Uri.parse("sms:" + driverPhone));
                    startActivity(smsIntent);
                })
                .setNeutralButton("Cancel", null)
                .show();
    }

    private void contactSchool() {
        // Implement school contact functionality
        Toast.makeText(this, "School contact feature coming soon", Toast.LENGTH_SHORT).show();
    }

    private void viewTripHistory() {
        // Implement trip history view
        Toast.makeText(this, "Trip history feature coming soon", Toast.LENGTH_SHORT).show();
    }

    private String formatTime(String timestamp) {
        // TODO: Implement proper time formatting
        return timestamp.substring(11, 16); // Simple time extraction
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.parent_dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        
        if (itemId == R.id.action_refresh) {
            loadChildren();
            updateTripInformation();
            return true;
        } else if (itemId == R.id.action_notifications) {
            // Open notifications
            return true;
        } else if (itemId == R.id.action_settings) {
            // Open settings
            return true;
        } else if (itemId == R.id.action_logout) {
            logout();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        AuthManager.signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        
        // Remove listeners to prevent memory leaks
        if (childrenListener != null) {
            childrenListener.remove();
        }
        if (tripListener != null) {
            tripListener.remove();
        }
        if (busLocationListener != null) {
            busLocationListener.remove();
        }
        
        binding = null;
    }
}
