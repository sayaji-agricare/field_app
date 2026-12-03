package com.fieldapp.fragment;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.utilities.InternetConnection;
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

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MapDialog extends DialogFragment implements OnMapReadyCallback {

    GoogleMap mMap;
    double latitude = 13.2152335, longitude = 77.1193281;
    final float landZoom = 15.0f;
    TextView tvNoInternet;
    Polyline polyline;
    List<Polygon> loadedPolygons = new ArrayList<>();
    List<Marker> surveyLabelMarkers = new ArrayList<>();
    String geo_file = "";
    LinearLayout llProgressView;

    public static MapDialog newInstance(String villageName) {
        MapDialog fragment = new MapDialog();
        Bundle args = new Bundle();
        args.putString("geo_file", villageName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NORMAL, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        if (getArguments() != null) {
            geo_file = getArguments().getString("geo_file");
        }
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.map_dialog, container, false);

        tvNoInternet = view.findViewById(R.id.tvNoInternet);
        if (InternetConnection.checkConnection(getActivity())) {
            tvNoInternet.setVisibility(View.GONE);
        } else {
            tvNoInternet.setVisibility(View.VISIBLE);
        }

        ImageView ivClose = view.findViewById(R.id.ivClose);
        ivClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        llProgressView = view.findViewById(R.id.llProgressView);
        llProgressView.setVisibility(View.VISIBLE);

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        try {
            this.mMap = googleMap;
            mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
            googleMap.getUiSettings().setMapToolbarEnabled(false);
            googleMap.getUiSettings().setCompassEnabled(false);
            googleMap.getUiSettings().setTiltGesturesEnabled(false);
            googleMap.getUiSettings().setRotateGesturesEnabled(false);
            googleMap.getUiSettings().setZoomControlsEnabled(true);

            LatLng center = new LatLng(latitude, longitude);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(center, landZoom));

            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    setCadastralMap(googleMap);
                }
            }, 22);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void setCadastralMap(GoogleMap googleMap) {
        try {
            googleMap.getUiSettings().setMapToolbarEnabled(false);
            googleMap.getUiSettings().setCompassEnabled(false);
            googleMap.getUiSettings().setTiltGesturesEnabled(false);
            googleMap.getUiSettings().setRotateGesturesEnabled(false);
            googleMap.getUiSettings().setZoomControlsEnabled(true);

            File hiddenDir = new File(Objects.requireNonNull(getActivity()).getExternalFilesDir(null), Constants.HiddenFolderName);
            File file = new File(hiddenDir, geo_file);
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                StringBuilder builder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
                reader.close();
                JSONObject geojson = new JSONObject(builder.toString());
                JSONArray features = geojson.getJSONArray("features");
                if (features != null && features.length() > 0) {
                    for (int i = 0; i < features.length(); i++) {
                        JSONObject feature = features.getJSONObject(i);
                        JSONObject geometry = feature.getJSONObject("geometry");
                        String type = geometry.getString("type");
                        if (type.equals("Polygon")) {

                            JSONArray coordinates = geometry.optJSONArray("coordinates");
                            if (coordinates == null || coordinates.length() == 0) {
//                                Log.e("features: ", " features= " + coordinates);
                                continue;
                            }

                            JSONArray coords = coordinates.optJSONArray(0);
                            if (coords == null || coords.length() == 0) {
//                                Log.e("features: ", " features1= " + coords);
                                continue;
                            }

//                            JSONArray coords = geometry.getJSONArray("coordinates").getJSONArray(0);
                            List<LatLng> polygonPoints = new ArrayList<>();
                            for (int j = 0; j < coords.length(); j++) {
                                JSONArray coord = coords.getJSONArray(j);
                                double lng = coord.getDouble(0);
                                double lat = coord.getDouble(1);
                                polygonPoints.add(new LatLng(lat, lng));

                                if (j == 0) {
                                    LatLng defaultLocation = new LatLng(lat, lng);
                                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, landZoom));
                                    PolylineOptions opts = new PolylineOptions()
                                            .color(Color.LTGRAY)
                                            .width(9f)
                                            .clickable(true);
                                    polyline = mMap.addPolyline(opts);
                                }
                            }

                            // Draw polygon
                            Polygon polygon = googleMap.addPolygon(new PolygonOptions()
                                    .addAll(polygonPoints)
                                    .strokeColor(Color.parseColor("#EF6C00"))
                                    .fillColor(Color.argb(80, 255, 236, 179))
                                    .strokeWidth(3f)
                            );
                            loadedPolygons.add(polygon);

                            String hissaSurvey = feature.getJSONObject("properties").optString("HissaSurve", "");
                            if (!hissaSurvey.isEmpty()) {
                                if (polygonPoints != null && !polygonPoints.isEmpty()) {
                                    LatLng labelPosition = getPolygonCenter(polygonPoints);
                                    if (labelPosition != null) {
                                        try {
                                            Bitmap labelBitmap = createTextLabelBitmap(hissaSurvey);
                                            if (labelBitmap != null && !labelBitmap.isRecycled()) {

                                                Marker labelMarker = googleMap.addMarker(new MarkerOptions()
                                                        .position(labelPosition)
                                                        .icon(BitmapDescriptorFactory.fromBitmap(labelBitmap))
                                                        .anchor(0.5f, 1.0f)
                                                        .flat(true));

                                                if (labelMarker != null) {
                                                    surveyLabelMarkers.add(labelMarker);
                                                }
                                            } else {
                                                Log.e("LabelBitmap", "Bitmap is null or recycled for: " + hissaSurvey);
                                            }
                                        } catch (Exception e) {
                                            Log.e("LabelMarkerError", "Failed to add marker for: " + hissaSurvey, e);
                                        }
                                    } else {
                                        Log.e("PolygonCenter", "Label position is null for: " + hissaSurvey);
                                    }
                                } else {
                                    Log.e("GeoJSON", "Empty polygonPoints for: " + hissaSurvey);
                                }

                            }

                        }
                    }
                }
            } else {
                Toast.makeText(getActivity(), "Cadastral map not found!", Toast.LENGTH_SHORT).show();
            }
            llProgressView.setVisibility(View.GONE);
        } catch (Exception e) {
            e.printStackTrace();
            llProgressView.setVisibility(View.GONE);
            Toast.makeText(getActivity(), "Cadastral map not found!" + e, Toast.LENGTH_SHORT).show();
        }
    }

    Bitmap createTextLabelBitmap(String text) {
        try {
            if (TextUtils.isEmpty(text)) {
                text = "-";
            }

            // Optionally limit text length
            if (text.length() > 20) {
                text = text.substring(0, 20) + "...";
            }

            Context context = getActivity(); // If in Activity use: FieldMapDrawActivity.this
            if (context == null) {
                Log.e("LabelBitmap", "Context is null");
                return null;
            }

            TextView textView = new TextView(context);
            textView.setText(text);
            textView.setTextSize(12f);
            textView.setTypeface(Typeface.DEFAULT_BOLD);
            textView.setTextColor(Color.parseColor("#FFFF00"));
            textView.setPadding(10, 4, 10, 4);

            textView.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            textView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            textView.layout(0, 0, textView.getMeasuredWidth(), textView.getMeasuredHeight());

            int width = textView.getMeasuredWidth();
            int height = textView.getMeasuredHeight();

            // Avoid zero-size bitmaps (which crash Bitmap.createBitmap)
            if (width <= 0 || height <= 0) {
                Log.e("LabelBitmap", "Invalid text size: width=" + width + ", height=" + height);
                return null;
            }

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            textView.draw(canvas);
            return bitmap;

        } catch (Exception e) {
            Log.e("LabelBitmap", "Error creating label bitmap", e);
            return null;
        }
    }

    LatLng getPolygonCenter(List<LatLng> polygonPoints) {
        try {
            double lat = 0.0;
            double lng = 0.0;
            int total = polygonPoints.size();

            for (LatLng point : polygonPoints) {
                lat += point.latitude;
                lng += point.longitude;
            }

            return new LatLng(lat / total, lng / total);
        } catch (Exception e) {
            Log.e("PolygonCenterCalc", "Error calculating polygon center", e);
            return null;
        }
    }

}
