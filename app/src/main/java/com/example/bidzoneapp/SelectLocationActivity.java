package com.example.bidzoneapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.bidzoneapp.util.Constants;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class SelectLocationActivity extends AppCompatActivity {

    TextView tv_submit_place, tv_show_selected_place;
    ImageView map_marker_pin_img;
    MapView mMapView;
    String SelectedAddress;
    double selectedLat, selectedLng;
    LatLng latLng, markerLatlng;
    Marker currentLocationMarker, newMarker;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;
    private FusedLocationProviderClient fusedLocationProviderClient;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_location);
        MapsInitializer.initialize(SelectLocationActivity.this);
        tv_submit_place = findViewById(R.id.tv_submit_place);
        tv_show_selected_place = findViewById(R.id.tv_show_selected_place);
        map_marker_pin_img = findViewById(R.id.map_marker_pin_img);
        map_marker_pin_img.setVisibility(View.INVISIBLE);
        mMapView = (MapView) findViewById(R.id.mapView);
        mMapView.onCreate(savedInstanceState);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
//        LoadAddLayout();
        mMapView.onResume();// needed to get the map to display immediately
        // Create a new Places client instance.


        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Request location permissions
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            // Permissions granted, fetch location
            getLastLocation();
        }

        tv_submit_place.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Constants.selectedAddress = SelectedAddress;
                Constants.selectedLat = selectedLat;
                Constants.selectedLng = selectedLng;
                finish();
            }
        });


    }

    public String getStringAddress(Double lat, Double lng) {
        String add = "";
        String city = "";
        Geocoder geocoder;
        List<Address> addresses;
        geocoder = new Geocoder(SelectLocationActivity.this, Locale.getDefault());
        try {
            addresses = geocoder.getFromLocation(lat, lng, 1);
            add = addresses.get(0).getAddressLine(0);
            city = addresses.get(0).getLocality();
        } catch (IOException e) {
            e.printStackTrace();
        }
//        return add + " " + city;
        return add;

    }

    private void getLastLocation() {

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        fusedLocationProviderClient.getLastLocation()
                .addOnSuccessListener(new OnSuccessListener<Location>() {
                    @Override
                    public void onSuccess(Location location) {
                        if (location != null) {
                            double latitude = location.getLatitude();
                            double longitude = location.getLongitude();

                            latLng = new LatLng(latitude, longitude);

                            mMapView.getMapAsync(new OnMapReadyCallback() {
                                @Override
                                public void onMapReady(final GoogleMap googleMap) {
                                    MarkerOptions markerOptions = new MarkerOptions();
                                    markerOptions.position(latLng);
                                    markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));
                                    currentLocationMarker = googleMap.addMarker(markerOptions);
                                    currentLocationMarker.setVisible(false);
                                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16));

                                    googleMap.setOnCameraIdleListener(new GoogleMap.OnCameraIdleListener() {
                                        @Override
                                        public void onCameraIdle() {
                                            if (googleMap != null) {
                                                googleMap.clear();
                                            }
                                            if (currentLocationMarker != null) {
                                                currentLocationMarker.remove();
                                            }
                                            map_marker_pin_img.setVisibility(View.VISIBLE);
                                            LatLng center = googleMap.getCameraPosition().target;
                                            newMarker = googleMap.addMarker(new MarkerOptions().position(center).title("New pos"));
                                            newMarker.setVisible(false);
                                            markerLatlng = newMarker.getPosition();
                                            selectedLat = markerLatlng.latitude;
                                            selectedLng = markerLatlng.longitude;
                                            SelectedAddress = getStringAddress(markerLatlng.latitude, markerLatlng.longitude);
                                            tv_show_selected_place.setText(SelectedAddress);
                                        }
                                    });
                                }
                            });

                            // Use the location data
                            Toast.makeText(SelectLocationActivity.this,
                                    "Latitude: " + latitude + ", Longitude: " + longitude,
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(SelectLocationActivity.this, "Unable to get location.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    // Handle permissions result
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted
                getLastLocation();
            } else {
                // Permission denied
                Toast.makeText(this, "Location permission denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }


}