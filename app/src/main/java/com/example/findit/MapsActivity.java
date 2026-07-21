package com.example.findit;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;

import android.location.Location;
import android.location.Address;
import android.location.Geocoder;
import android.widget.SearchView;
import android.widget.Toast;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.example.findit.databinding.ActivityMapsBinding;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MapsActivity extends FragmentActivity
        implements OnMapReadyCallback {

    private GoogleMap mMap;
    private SearchView searchView;
    private ActivityMapsBinding binding;
    private DatabaseReference lostRef;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        searchView = findViewById(R.id.searchView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {

            @Override
            public boolean onQueryTextSubmit(String query) {

                Geocoder geocoder =
                        new Geocoder(MapsActivity.this,
                                Locale.getDefault());

                try {

                    List<Address> addresses =
                            geocoder.getFromLocationName(query,1);

                    if(addresses != null && !addresses.isEmpty()){

                        Address address = addresses.get(0);

                        LatLng latLng = new LatLng(
                                address.getLatitude(),
                                address.getLongitude());

                        mMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                        latLng,
                                        15));

                    }else{

                        Toast.makeText(
                                MapsActivity.this,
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

        lostRef = FirebaseDatabase.getInstance()
                .getReference("LostItems");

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
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION
                    },
                    LOCATION_PERMISSION);

            return;

        }

        mMap.setMyLocationEnabled(true);

        showCurrentLocation();

        loadLostItems();

        mMap.setOnMarkerClickListener(marker -> {

            Object tag = marker.getTag();

            if (tag != null) {

                Intent intent =
                        new Intent(MapsActivity.this,
                                ItemDetailsActivity.class);

                intent.putExtra("itemId",
                        tag.toString());

                startActivity(intent);

            }

            return false;

        });

    }

    private void loadLostItems() {

        lostRef.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                mMap.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {

                    LostItem item = ds.getValue(LostItem.class);

                    if (item != null) {

                        LatLng position = new LatLng(
                                item.getLatitude(),
                                item.getLongitude());

                        float color = BitmapDescriptorFactory.HUE_RED;
                        String snippet = "LOST";

                        if ("FOUND".equals(item.getStatus())) {

                            color = BitmapDescriptorFactory.HUE_YELLOW;
                            snippet = "FOUND";

                        }

                        else if ("RETURNED".equals(item.getStatus())) {

                            color = BitmapDescriptorFactory.HUE_GREEN;
                            snippet = "RETURNED";

                        }

                        Marker marker = mMap.addMarker(
                                new MarkerOptions()
                                        .position(position)
                                        .title(item.getItemName())
                                        .snippet(snippet)
                                        .icon(BitmapDescriptorFactory.defaultMarker(color)));

                        if (marker != null) {

                            marker.setTag(item.getItemId());

                        }

                    }

                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }

        });

    }

    private void showCurrentLocation() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            return;

        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {

                    if (location != null) {

                        LatLng myLocation = new LatLng(
                                location.getLatitude(),
                                location.getLongitude());

                        mMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                        myLocation,
                                        16));

                    }

                });

    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults);

        if (requestCode == LOCATION_PERMISSION) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                if (ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {

                    mMap.setMyLocationEnabled(true);

                    showCurrentLocation();

                    loadLostItems();

                }

            }

        }

    }
}