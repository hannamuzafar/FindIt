package com.example.findit;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Geocoder;
import android.location.Address;
import android.location.Location;
import android.os.Bundle;
import android.widget.Toast;
import android.widget.SearchView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class LocationPickerActivity extends FragmentActivity
        implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private SearchView searchView;
    private static final int LOCATION_PERMISSION = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_picker);

        searchView = findViewById(R.id.searchView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {

            @Override
            public boolean onQueryTextSubmit(String query) {

                Geocoder geocoder = new Geocoder(
                        LocationPickerActivity.this,
                        Locale.getDefault());

                try {

                    List<Address> addressList =
                            geocoder.getFromLocationName(query, 1);

                    if (addressList != null && !addressList.isEmpty()) {

                        Address address = addressList.get(0);

                        LatLng latLng = new LatLng(
                                address.getLatitude(),
                                address.getLongitude());

                        mMap.clear();

                        mMap.addMarker(new MarkerOptions()
                                .position(latLng)
                                .title(address.getAddressLine(0)));

                        Intent data = new Intent();

                        data.putExtra("locationName", address.getAddressLine(0));
                        data.putExtra("latitude", address.getLatitude());
                        data.putExtra("longitude", address.getLongitude());

                        setResult(RESULT_OK, data);

                        finish();

                        mMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(latLng, 16));

                    } else {

                        Toast.makeText(
                                LocationPickerActivity.this,
                                "Location not found",
                                Toast.LENGTH_SHORT).show();

                    }

                } catch (IOException e) {

                    e.printStackTrace();

                }

                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }

        });

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION);

            return;
        }

        mMap.setMyLocationEnabled(true);

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {

                    if (location != null) {

                        LatLng current = new LatLng(
                                location.getLatitude(),
                                location.getLongitude());

                        mMap.moveCamera(
                                CameraUpdateFactory.newLatLngZoom(current,16));

                    }

                });

        mMap.setOnMapClickListener(latLng -> {

            mMap.clear();

            mMap.addMarker(new MarkerOptions().position(latLng));

            Geocoder geocoder =
                    new Geocoder(this, Locale.getDefault());

            String placeName = "Selected Location";

            try {

                List<Address> addresses =
                        geocoder.getFromLocation(
                                latLng.latitude,
                                latLng.longitude,
                                1);

                if (addresses != null && !addresses.isEmpty()) {

                    placeName = addresses.get(0).getAddressLine(0);

                }

            } catch (IOException e) {
                e.printStackTrace();
            }

            Intent data = new Intent();

            data.putExtra("locationName", placeName);
            data.putExtra("latitude", latLng.latitude);
            data.putExtra("longitude", latLng.longitude);

            setResult(RESULT_OK, data);

            finish();

        });

    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults);

        if (requestCode == LOCATION_PERMISSION &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            onMapReady(mMap);

        }

    }

}