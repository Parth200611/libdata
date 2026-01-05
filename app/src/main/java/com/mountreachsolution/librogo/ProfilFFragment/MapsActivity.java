package com.mountreachsolution.librogo.ProfilFFragment;

import androidx.fragment.app.FragmentActivity;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.PopupMenu;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.mountreachsolution.librogo.R;
import com.mountreachsolution.librogo.databinding.ActivityMapsBinding;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;

    double lat, lng;
    ImageView btnMapType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get coordinates
        lat = Double.parseDouble(getIntent().getStringExtra("latitude"));
        lng = Double.parseDouble(getIntent().getStringExtra("longitude"));

        // Map fragment
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // Floating Button
        btnMapType = findViewById(R.id.btn_map_type);

        btnMapType.setOnClickListener(v -> showMapTypeMenu());
    }

    private void showMapTypeMenu() {
        PopupMenu popupMenu = new PopupMenu(this, btnMapType);
        popupMenu.getMenu().add("Normal");
        popupMenu.getMenu().add("Satellite");
        popupMenu.getMenu().add("Terrain");
        popupMenu.getMenu().add("Hybrid");

        popupMenu.setOnMenuItemClickListener(item -> {
            switch (item.getTitle().toString()) {
                case "Normal":
                    mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
                    break;
                case "Satellite":
                    mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
                    break;
                case "Terrain":
                    mMap.setMapType(GoogleMap.MAP_TYPE_TERRAIN);
                    break;
                case "Hybrid":
                    mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
                    break;
            }
            return true;
        });

        popupMenu.show();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        LatLng location = new LatLng(lat, lng);

        mMap.addMarker(new MarkerOptions()
                .position(location)
                .title("Library Location"));

        mMap.animateCamera(
                CameraUpdateFactory.newLatLngZoom(location, 16f),
                1500,
                null
        );
    }
}
