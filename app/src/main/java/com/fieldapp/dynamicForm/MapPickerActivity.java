package com.fieldapp.dynamicForm;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.fieldapp.R;
import com.fieldapp.ui.FieldMapDrawActivity;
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
import com.google.android.gms.maps.model.Polygon;
import com.google.android.gms.maps.model.PolygonOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MapPickerActivity extends FragmentActivity implements OnMapReadyCallback {

    GoogleMap mMap;
    FusedLocationProviderClient fused;
    Marker marker;

    double selectedLat = 0;
    double selectedLng = 0;

    Button btnToggleCadastral;
    boolean isCadastralVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_picker);

        fused = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        Button btnDone = findViewById(R.id.btnDone);
        btnDone.setOnClickListener(v -> {
            Intent data = new Intent();
            data.putExtra("lat", selectedLat);
            data.putExtra("lng", selectedLng);
            setResult(RESULT_OK, data);
            finish();
        });

        btnToggleCadastral = findViewById(R.id.btnToggleCadastral);
        btnToggleCadastral.setOnClickListener(v -> toggleCadastralLayer());
    }

    private void toggleCadastralLayer() {
        if (isCadastralVisible) {
            btnToggleCadastral.setText("Show Cadastral");
            isCadastralVisible = false;

            for (Polygon poly : loadedPolygons) {
                poly.setVisible(true);
            }
            for (Marker marker : surveyLabelMarkers) {
                marker.setVisible(true);
            }
        } else {
            btnToggleCadastral.setText("Hide Cadastral");
            isCadastralVisible = true;

            for (Polygon poly : loadedPolygons) {
                poly.setVisible(false);
            }
            for (Marker marker : surveyLabelMarkers) {
                marker.setVisible(false);
            }
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            return;
        }

        mMap.setMyLocationEnabled(true);

        // Load GPS location
        fused.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) moveMarker(location);
        });

        // Tap on map → move marker
        mMap.setOnMapClickListener(latLng -> {
            selectedLat = latLng.latitude;
            selectedLng = latLng.longitude;

            if (marker != null) marker.remove();

            marker = mMap.addMarker(new MarkerOptions()
                    .position(latLng)
                    .title("Selected Location")
                    .draggable(true));

            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 17));
        });

        // Load cadastral map polygons
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                loadCadastralPolygons();
            }
        }, 999); // 2000 milliseconds = 2 seconds
    }

    private void moveMarker(Location location) {
        LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
        selectedLat = latLng.latitude;
        selectedLng = latLng.longitude;

        if (marker != null) marker.remove();

        marker = mMap.addMarker(new MarkerOptions()
                .position(latLng)
                .title("Current Location")
                .draggable(true));

        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 17));
    }

    private void loadCadastralPolygons() {
        try {
            InputStream is = getAssets().open("geojson_map.geojson");
            byte[] buffer = new byte[is.available()];
            is.read(buffer);
            is.close();
            String jsonString = new String(buffer, "UTF-8");
            JSONObject json = new JSONObject(jsonString);
            setCadastralMap(json);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed loading cadastral map", Toast.LENGTH_SHORT).show();
        }
    }

    List<Polygon> loadedPolygons = new ArrayList<>();
    final List<Marker> surveyLabelMarkers = new ArrayList<>();

    void setCadastralMap(JSONObject geojson) {
        try {
            mMap.getUiSettings().setMyLocationButtonEnabled(true);
            if (geojson != null && geojson.length() > 0) {
                JSONArray features = geojson.getJSONArray("features");
                if (features != null && features.length() > 0) {
                    for (int i = 0; i < features.length(); i++) {
                        JSONObject feature = features.getJSONObject(i);
                        JSONObject geometry = feature.getJSONObject("geometry");
                        String type = geometry.getString("type");
                        if (type.equals("Polygon")) {
                            JSONArray coords = geometry.getJSONArray("coordinates").getJSONArray(0);
                            List<LatLng> polygonPoints = new ArrayList<>();
                            for (int j = 0; j < coords.length(); j++) {
                                JSONArray coord = coords.getJSONArray(j);
                                double lng = coord.getDouble(0);
                                double lat = coord.getDouble(1);
                                polygonPoints.add(new LatLng(lat, lng));
                            }

                            // Draw polygon
                            Polygon polygon = mMap.addPolygon(new PolygonOptions()
                                    .addAll(polygonPoints)
                                    .strokeColor(Color.parseColor("#EF6C00"))
                                    .strokeWidth(3f)
                                    .clickable(false) // disables polygon click
                            );

                            if (polygon != null) {
                                loadedPolygons.add(polygon);
                            }

                            // Add label
                            String hissaSurvey = feature.getJSONObject("properties").optString("HissaSurve", "");
                            if (!hissaSurvey.isEmpty()) {
                                LatLng labelPosition = getPolygonCenter(polygonPoints);
                                Bitmap labelBitmap = createTextLabelBitmap(hissaSurvey);

                                Marker labelMarker = mMap.addMarker(new MarkerOptions()
                                        .position(labelPosition)
                                        .icon(BitmapDescriptorFactory.fromBitmap(labelBitmap))
                                        .anchor(0.5f, 1.0f)
                                        .flat(true)
                                        .draggable(false)
                                );

                                if (labelMarker != null) {
                                    surveyLabelMarkers.add(labelMarker);
                                }
                            }

                        }
                    }
                }
            } else {
                Toast.makeText(this, "Cadastral json not found!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    Bitmap createTextLabelBitmap(String text) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setTextSize(12f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setTextColor(Color.parseColor("#FFFF00"));
//        textView.setBackgroundColor(Color.argb(160, 255, 255, 255)); // semi-transparent background
        textView.setPadding(10, 4, 10, 4);

        textView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        textView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        textView.layout(0, 0, textView.getMeasuredWidth(), textView.getMeasuredHeight());

        Bitmap bitmap = Bitmap.createBitmap(
                textView.getMeasuredWidth(),
                textView.getMeasuredHeight(),
                Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(bitmap);
        textView.draw(canvas);
        return bitmap;
    }

    LatLng getPolygonCenter(List<LatLng> points) {
        double latSum = 0.0, lngSum = 0.0;
        for (LatLng p : points) {
            latSum += p.latitude;
            lngSum += p.longitude;
        }
        int total = points.size();
        return new LatLng(latSum / total, lngSum / total);
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] per, @NonNull int[] results) {
        if (requestCode == 101 && results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
            recreate();
        }
    }
}
