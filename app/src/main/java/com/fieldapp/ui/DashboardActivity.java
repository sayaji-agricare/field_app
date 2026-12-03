package com.fieldapp.ui;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.FieldApp;
import com.fieldapp.R;
import com.fieldapp.adapter.FarmerAdapter;
import com.fieldapp.adapter.TutorialAdapter;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.controller.SharedPreferencesUtils;
import com.fieldapp.data.TutorialItem;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.database.FarmerEntity;
import com.fieldapp.services.RetrofitClient;
import com.fieldapp.training.TrainingActivity;
import com.fieldapp.utilities.InternetConnection;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.SettingsClient;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;
    RecyclerView recyclerView;
    TextView tvDataSync, tvNoData, sync_btn, tvName;

    BroadcastReceiver UPDATE_DATA = new BroadcastReceiver() {
        @Override
        public void onReceive(final Context context, final Intent intent) {
            try {
                setFarmerData();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    protected void onCreate(Bundle savedInstanceState) {
        ContextCompat.registerReceiver(this, UPDATE_DATA, new IntentFilter(Constants.BROADCAST_RECEIVER.UPDATE_DATA), ContextCompat.RECEIVER_NOT_EXPORTED);
        Functions.setLocale(DashboardActivity.this, FieldApp.getDefaultLanguage());
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_dashboard);

        sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(this);

        checkAllDataFromServer();

        String masterData = sharedPreferences.getString(Constants.SharedPreference_Master_DATA, "");
        if (TextUtils.isEmpty(masterData)) {
            FieldApp.getMasterData();
        }

        tvName = findViewById(R.id.tvName);
        tvName.setText(getString(R.string.str_welcome) + FieldApp.getUserFullName());

        findViewById(R.id.ivSetting).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
            }
        });

        findViewById(R.id.tvViewMap).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(DashboardActivity.this, SurveyDataActivity.class));
            }
        });

        findViewById(R.id.llTraining).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTraningStartPopup();
            }
        });

        findViewById(R.id.add_farmer_btn).setOnClickListener(v -> startActivity(new Intent(this, AddFarmerActivity.class)));

        findViewById(R.id.report_btn).setOnClickListener(v -> startActivity(new Intent(this, ReportActivity.class)));

        tvNoData = findViewById(R.id.tvNoData);
        tvNoData.setVisibility(View.GONE);
        tvDataSync = findViewById(R.id.tvDataSync);
        tvDataSync.setVisibility(View.GONE);

        sync_btn = findViewById(R.id.sync_btn);
        sync_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                syncFarmerData();
            }
        });

        recyclerView = findViewById(R.id.rcvHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(recyclerView.getContext(), DividerItemDecoration.VERTICAL));

        setFarmerData();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
        } else {
            getLocation();
        }

//        setUpVideo();
        LinearLayout howToUseBtn = findViewById(R.id.layout_how_to_use);
        howToUseBtn.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, TutorialVideoListActivity.class));
        });
    }

    void setUpVideo() {
        try {
            List<TutorialItem> tutorialList = new ArrayList<>();

            RecyclerView recyclerView = findViewById(R.id.rvTutorial);

            LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
            recyclerView.setLayoutManager(layoutManager);

            String json = sharedPreferences.getString(Constants.SharedPreferences_videoList, "");
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);

                tutorialList.add(new TutorialItem(
                        item.getString("title"),
                        item.getString("url"),
                        item.getString("description")
                ));
            }
            Log.e("RV_SIZE", "Size = " + tutorialList.size());

            TutorialAdapter adapter = new TutorialAdapter(this, tutorialList,
                    item -> Functions.showVideoDialog(DashboardActivity.this, item.getDescription(), item.getUrl()) // 🔥 full-screen dialog
            );

            recyclerView.setAdapter(adapter);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void openTraningStartPopup() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.bottom_start_traning_dialog, null);
        bottomSheetDialog.setContentView(sheetView);

        View bottomSheet = bottomSheetDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
            behavior.setHideable(true);
            behavior.setPeekHeight(0); // Disable the peek height
            bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT; // Full height
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED); // Start in expanded state
            bottomSheet.requestLayout();
            behavior.setBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
                @Override
                public void onStateChanged(@NonNull View bottomSheet, int newState) {
                    try {
                        bottomSheetDialog.dismiss();
                        if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                            bottomSheetDialog.dismiss();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                }
            });
        } else {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from((View) sheetView.getParent());
            behavior.setHideable(true); // Allows dismissing when sliding down
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            behavior.setBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
                @Override
                public void onStateChanged(@NonNull View bottomSheet, int newState) {
                    try {
                        bottomSheetDialog.dismiss();
                        if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                            bottomSheetDialog.dismiss();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                }
            });
        }

        ImageView imgClose = sheetView.findViewById(R.id.imgClose);
        imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomSheetDialog.dismiss();
            }
        });

        EditText editTextDescription = sheetView.findViewById(R.id.editTextDescription);

        TextView txtDarjKare = sheetView.findViewById(R.id.txtDarjKare);
        txtDarjKare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();
//                startActivity(new Intent(DashboardActivity.this, TrainingSliderActivity.class));
                startActivity(new Intent(DashboardActivity.this, TrainingActivity.class));
            }
        });

        CoordinatorLayout.LayoutParams params = (CoordinatorLayout.LayoutParams) ((View) sheetView.getParent()).getLayoutParams();
        ((View) sheetView.getParent()).setBackgroundColor(getResources().getColor(android.R.color.transparent));
        bottomSheetDialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        System.gc();
        unregisterReceiver(UPDATE_DATA);
    }

    @Override
    protected void onStart() {
        super.onStart();
        setFarmerData();
    }

    void setSyncView() {
        try {
            Drawable drawable = ContextCompat.getDrawable(getApplicationContext(), R.mipmap.sync);
            FarmerEntity farmers = FieldApp.appDatabase.farmerDao().getFarmerSyncData("0");
            if (farmers != null && !farmers.equals("")) {
                if (drawable != null) {
                    drawable.setColorFilter(getResources().getColor(R.color.bunai_yes), PorterDuff.Mode.SRC_IN);
                    sync_btn.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null);
                }
                sync_btn.setTextColor(getResources().getColor(R.color.bunai_yes));
                sync_btn.setEnabled(true);
            } else {
                if (drawable != null) {
                    drawable.setColorFilter(getResources().getColor(R.color.grayIconTint), PorterDuff.Mode.SRC_IN);
                    sync_btn.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null);
                }
                sync_btn.setTextColor(getResources().getColor(R.color.grayIconTint));
                sync_btn.setEnabled(false);
            }

            tvName.setText(getString(R.string.str_welcome) + FieldApp.getUserFullName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void setFarmerData() {
        try {
            setSyncView();
            List<FarmerEntity> farmers = FieldApp.appDatabase.farmerDao().getAllFarmers();
//            List<FarmerEntity> farmers = FieldApp.appDatabase.farmerDao().getTodayPendingData(Functions.getCurrentDateTime());
            if (!farmers.isEmpty()) {
                tvNoData.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                recyclerView.setAdapter(new FarmerAdapter(farmers));
            } else {
                recyclerView.setVisibility(View.GONE);
                tvNoData.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void syncFarmerData() {
        try {
            if (InternetConnection.checkConnection(DashboardActivity.this)) {
                tvDataSync.setVisibility(View.VISIBLE);
                tvDataSync.setAlpha(0.4f);
                sync_btn.setEnabled(false);

                FarmerEntity farmers = FieldApp.appDatabase.farmerDao().getFarmerSyncData("0");
                if (farmers != null && !farmers.equals("")) {
                    if (InternetConnection.checkConnection(DashboardActivity.this)) {
                        RetrofitClient.getInstance().getApi().syncData(FieldApp.getDefaultLanguage(), Functions.getDeviceid(this),
                                FieldApp.getAppVersion(), FieldApp.getFCMToken(), FieldApp.getUserId(), "" + farmers.field_id,
                                "" + farmers.metadata,
                                "" + Functions.getLocationJsonObject(farmers),
                                "" + Functions.getPersonalJsonObject(farmers),
                                "" + Functions.getPlotJsonArray(farmers)).enqueue(new Callback<ResponseBody>() {
                            @Override
                            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                try {
                                    String r = response.body().string();
                                    if (!TextUtils.isEmpty(r)) {
                                        JSONObject jsonObject = new JSONObject(r);
                                        if (jsonObject != null && jsonObject.length() > 0) {
                                            String status_code = jsonObject.optString("status_code");
                                            if (status_code.equalsIgnoreCase("1")) {
                                                FieldApp.appDatabase.farmerDao().updateSyncStatusByField("1", farmers.field_id);
                                                FieldApp.appDatabase.plotDao().updateSyncStatusByField("1", farmers.field_id);
                                                syncFarmerData();
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }

                            @Override
                            public void onFailure(Call<ResponseBody> call, Throwable t) {
                            }
                        });
                    }
                } else {
                    setFarmerData();
                    tvDataSync.setAlpha(1f);
                    tvDataSync.setVisibility(View.GONE);
                    sync_btn.setEnabled(true);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            sync_btn.setEnabled(true);
        }
    }

    /*
     * @TODO Check Local Server Flag Condition
     * */
    void checkAllDataFromServer() {
        try {
            String checkForUpdate = sharedPreferences.getString(Constants.SharedPreference_CheckForUpdate, "");
            if (!TextUtils.isEmpty(checkForUpdate)) {
                JSONObject data = new JSONObject(checkForUpdate);

                Functions.updateFlag(DashboardActivity.this, data.optJSONObject("debug"));

                if (Functions.compareVersions(data.optString("master_data_version"), sharedPreferences.getString(Constants.SharedPreference_Master_Data_Version, "0.0")) > 0) {
                    FieldApp.getMasterData();
                }

//                    JSONObject appUpdate = data.optJSONObject("app_update");
//                    if (appUpdate != null) {
//                        if (appUpdate.optInt("is_update_available") == 1) {
//                            if (Functions.isUpdateAvailable(appUpdate.optString("app_version"))) {
//                                Functions.showUpdateDialog(DashboardActivity.this, appUpdate.optString("apk_url"));
//                            }
//                        }
//                    }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    void getLocation() {
        try {
            LocationRequest locationRequest = LocationRequest.create().setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY).setInterval(10000).setFastestInterval(5000);
            LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);
            SettingsClient client = LocationServices.getSettingsClient(this);
            client.checkLocationSettings(builder.build()).addOnSuccessListener(locationSettingsResponse -> {
                getLastLocation(); // ✅ Start getting location
            }).addOnFailureListener(e -> {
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

    void getLastLocation() {
        FusedLocationProviderClient fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                double latitude = location.getLatitude();
                double longitude = location.getLongitude();
//                Log.d("LOCATION", "Lat: " + latitude + ", Lng: " + longitude);
                SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreferences_Latitude, "" + latitude);
                SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreferences_Longitude, "" + longitude);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 102 && resultCode == RESULT_OK) {
            getLastLocation();
        }
    }

}