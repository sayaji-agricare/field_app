package com.fieldapp.ui;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.fieldapp.FieldApp;
import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.ImageZoomDialog;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.controller.SharedPreferencesUtils;
import com.fieldapp.database.AppDatabase;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.SettingsClient;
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
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.maps.android.SphericalUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class FieldMapDrawActivity extends AppCompatActivity implements OnMapReadyCallback {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;
    double latitude = 13.2152335, longitude = 77.1193281;
    final float landZoom = 17.0f;
    String boundaryJson = "", plot_id, crop_id, geoJsonFileName;

    FusedLocationProviderClient fusedLocationClient;
    GoogleMap mMap;
    Polyline polyline;
    List<LatLng> drawnPoints = new ArrayList<>();
    List<Polygon> loadedPolygons = new ArrayList<>();
    Polygon drawnPolygon;
    private boolean geoJsonVisible = true;
    private final List<Marker> surveyLabelMarkers = new ArrayList<>();
    List<Marker> fieldMarkers = new ArrayList<>();

    LinearLayout llProgressView;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    protected void onCreate(Bundle savedInstanceState) {
        Functions.setLocale(FieldMapDrawActivity.this, FieldApp.getDefaultLanguage());
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_field_map_draw);

        sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(this);

        try {
            Bundle b = getIntent().getExtras();
            if (b != null) {
                if (b.containsKey("boundaryJson")) {
                    boundaryJson = b.getString("boundaryJson");
                }
                if (b.containsKey("plot_id")) {
                    plot_id = b.getString("plot_id");
                }
                if (b.containsKey("crop_id")) {
                    crop_id = b.getString("crop_id");
                }
                if (b.containsKey("geoJsonFileName")) {
                    geoJsonFileName = b.getString("geoJsonFileName");
                }
            }

            llProgressView = findViewById(R.id.llProgressView);
            llProgressView.setVisibility(View.VISIBLE);

            findViewById(R.id.ivClose).setOnClickListener(v -> {
                storeMapBountryData("0");
            });

            findViewById(R.id.llFarmImage).setOnClickListener(v -> {
                ImageZoomDialog.openImages(this, "", sharedPreferences);
            });

            findViewById(R.id.llClear).setOnClickListener(v -> {
                // Clear only drawn polygon and its associated data
                drawnPoints = new ArrayList<>();

                if (drawnPolygon != null) {
                    drawnPolygon.remove();
                    drawnPolygon = null;
                }

                if (polyline != null) {
                    polyline.remove();
                    polyline = null;
                }

                if (fieldMarkers != null) {
                    for (Marker m : fieldMarkers) {
                        m.remove();
                    }
                    fieldMarkers.clear();
                }
            });


            findViewById(R.id.submit_polygon).setOnClickListener(v -> {
                storeMapBountryData("1");
            });

            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    storeMapBountryData("0");
                }
            });

            TextView toggleBtn = findViewById(R.id.toggleGeoJsonBtn);
            toggleBtn.setOnClickListener(v -> {
                geoJsonVisible = !geoJsonVisible;
                if (geoJsonVisible) {
                    for (Polygon poly : loadedPolygons) {
                        poly.setVisible(true);
                    }
                    for (Marker marker : surveyLabelMarkers) {
                        marker.setVisible(true);
                    }
                    toggleBtn.setTextColor(getResources().getColor(R.color.grayIconTint));
                    toggleBtn.setCompoundDrawablesWithIntrinsicBounds(R.mipmap.hide_eye, 0, 0, 0);
                } else {
                    for (Polygon poly : loadedPolygons) {
                        poly.setVisible(false);
                    }
                    for (Marker marker : surveyLabelMarkers) {
                        marker.setVisible(false);
                    }
                    toggleBtn.setTextColor(getResources().getColor(R.color.blue_soft));
                    toggleBtn.setCompoundDrawablesWithIntrinsicBounds(R.mipmap.eye, 0, 0, 0);
                }
            });

            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
            latitude = Double.parseDouble(sharedPreferences.getString(Constants.SharedPreferences_Latitude, "0.0"));
            longitude = Double.parseDouble(sharedPreferences.getString(Constants.SharedPreferences_Longitude, "0.0"));

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            } else {
                getLocation();
            }

            SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
            if (mapFragment != null) mapFragment.getMapAsync(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        System.gc();       // Request GC (not guaranteed, but helps in some cases)
    }

    @Override
    public void onBackPressed() {
//        storeMapBountryData();
//        super.onBackPressed();
    }

    void storeMapBountryData(String status) {
        try {
            if (!drawnPoints.isEmpty()) {
                JSONArray arr = new JSONArray();
                for (LatLng point : drawnPoints) {
                    JSONObject obj = new JSONObject();
                    try {
                        obj.put("lng", point.longitude);
                        obj.put("lat", point.latitude);
                        arr.put(obj);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
//                Log.e("DrawnGeoJSON", "" + arr);

                double areaInSquareMeters = SphericalUtil.computeArea(drawnPoints);
                double areaInAcres = areaInSquareMeters * 0.000247105; // 1 sq meter = 0.000247105 acres
                String formattedArea = String.format("%.2f", areaInAcres);

                Intent result = new Intent();
                result.putExtra("boundary_json", arr.toString());
                result.putExtra("field_geo_latitude", "" + latitude);
                result.putExtra("field_geo_longitude", "" + longitude);
                result.putExtra("field_size", formattedArea);
                result.putExtra("plot_id", plot_id);
                result.putExtra("crop_id", crop_id);
                result.putExtra("field_created", "" + Functions.getCurrentDateTime());
                setResult(RESULT_OK, result);
                finish();
            } else {
                if (status.equalsIgnoreCase("1")) {
                    Toast.makeText(FieldMapDrawActivity.this, R.string.str_select_your_boundaries, Toast.LENGTH_SHORT).show();
                } else {
                    finish();
                }
            }
            drawnPoints.clear();
//            Log.e("boundaryJson: ", "" + boundaryJson + "==\n" + drawnPoints);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void moveToCurrentLocation() {
        try {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            }
            fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    latitude = location.getLatitude();
                    longitude = location.getLongitude();

                    SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                            Constants.SharedPreferences_Latitude, "" + latitude);
                    SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                            Constants.SharedPreferences_Longitude, "" + longitude);

                    LatLng current = new LatLng(location.getLatitude(), location.getLongitude());
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(current, landZoom));

                    mMap.addMarker(new MarkerOptions().position(current));

                    PolylineOptions opts = new PolylineOptions()
                            .color(Color.LTGRAY)
                            .width(9f)
                            .clickable(false);
                    polyline = mMap.addPolyline(opts);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        this.mMap = googleMap;
        try {
            mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
            mMap.setMyLocationEnabled(true);
            mMap.getUiSettings().setMyLocationButtonEnabled(true);

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1001);
            } else {
                enableMyLocation();
                LatLng defaultLocation = new LatLng(latitude, longitude);
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, landZoom));
                PolylineOptions opts = new PolylineOptions()
                        .color(Color.LTGRAY)
                        .width(9f)
                        .clickable(false);
                polyline = mMap.addPolyline(opts);
            }

            mMap.setOnMyLocationButtonClickListener(() -> {
                moveToCurrentLocation();
                return false;
            });

            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!TextUtils.isEmpty(geoJsonFileName)) {
                        setCadastralMap(googleMap);
                    } else {
                        llProgressView.setVisibility(View.GONE);
                        Toast.makeText(FieldMapDrawActivity.this, "Cadastral map not found!", Toast.LENGTH_SHORT).show();
                    }
                }
            }, 999); // 2000 milliseconds = 2 seconds

            mMap.setOnMapClickListener(point -> {
                drawnPoints.add(point);
                if (drawnPolygon != null) drawnPolygon.remove();
                drawnPolygon = mMap.addPolygon(new PolygonOptions()
                        .addAll(drawnPoints)
                        .strokeColor(Color.BLUE)
                        .fillColor(0x550000FF)
                        .strokeWidth(2f));

                Marker marker = googleMap.addMarker(new MarkerOptions()
                        .position(point)
                        .icon(BitmapDescriptorFactory.fromResource(R.mipmap.uria_selected))
                        .anchor(0.5f, 0.5f)
                        .draggable(false));

                fieldMarkers.add(marker);
            });

            if (!TextUtils.isEmpty(boundaryJson)) {
                JSONArray array = new JSONArray(boundaryJson);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject point = array.getJSONObject(i);
                    double lat = point.getDouble("lat");
                    double lng = point.getDouble("lng");
                    drawnPoints.add(new LatLng(lat, lng));
                }

                if (drawnPolygon != null) drawnPolygon.remove();

                PolygonOptions polygonOptions = new PolygonOptions()
                        .addAll(drawnPoints)
                        .strokeColor(Color.BLUE)
                        .fillColor(0x550000FF)
                        .strokeWidth(9f);
                drawnPolygon = mMap.addPolygon(polygonOptions);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void setCadastralMap(GoogleMap googleMap) {
        try {
            llProgressView.setVisibility(View.GONE);

            mMap.getUiSettings().setMyLocationButtonEnabled(true);
            googleMap.getUiSettings().setMapToolbarEnabled(false);
            googleMap.getUiSettings().setCompassEnabled(false);
            googleMap.getUiSettings().setTiltGesturesEnabled(false);
            googleMap.getUiSettings().setRotateGesturesEnabled(false);
            googleMap.getUiSettings().setZoomControlsEnabled(true);

            File hiddenDir = new File(getExternalFilesDir(null), Constants.HiddenFolderName);
            File file = new File(hiddenDir, geoJsonFileName);
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                StringBuilder builder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
                reader.close();

                JSONObject geojson = new JSONObject(builder.toString());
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

//                                    if (j == 0) {
//                                        LatLng defaultLocation = new LatLng(lat, lng);
//                                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, landZoom));
//                                        PolylineOptions opts = new PolylineOptions()
//                                                .color(Color.LTGRAY)
//                                                .width(9f)
//                                                .clickable(true);
//                                        polyline = mMap.addPolyline(opts);
//                                    }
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

            } else {
                Toast.makeText(this, "Cadastral map not found!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            llProgressView.setVisibility(View.GONE);
            Toast.makeText(this, "Cadastral map error!", Toast.LENGTH_SHORT).show();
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

    void getLocation() {
        try {
            LocationRequest locationRequest = LocationRequest.create()
                    .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                    .setInterval(10000)
                    .setFastestInterval(5000);

            LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                    .addLocationRequest(locationRequest);

            SettingsClient client = LocationServices.getSettingsClient(this);
            client.checkLocationSettings(builder.build())
                    .addOnSuccessListener(locationSettingsResponse -> {
                        enableMyLocation(); // ✅ Start getting location
                    })
                    .addOnFailureListener(e -> {
                        if (e instanceof ResolvableApiException) {
                            try {
                                ((ResolvableApiException) e).startResolutionForResult(this, 102);
                            } catch (IntentSender.SendIntentException ex) {
                                ex.printStackTrace();
                            }
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void enableMyLocation() {
        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1001);
            } else {
                fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                    if (location != null) {
                        latitude = location.getLatitude();
                        longitude = location.getLongitude();

                        SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                                Constants.SharedPreferences_Latitude, "" + latitude);
                        SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                                Constants.SharedPreferences_Longitude, "" + longitude);

                        LatLng current = new LatLng(location.getLatitude(), location.getLongitude());
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(current, landZoom));

                        PolylineOptions opts = new PolylineOptions()
                                .color(Color.LTGRAY)
                                .width(9f)
                                .clickable(false);
                        polyline = mMap.addPolyline(opts);
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 102 && resultCode == RESULT_OK) {
            enableMyLocation(); // Retry after enabling
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1001 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        }
    }

}