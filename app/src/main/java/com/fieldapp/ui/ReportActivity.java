package com.fieldapp.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.FieldApp;
import com.fieldapp.LaunchActivity;
import com.fieldapp.R;
import com.fieldapp.adapter.ExpandableAdapter;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.controller.SharedPreferencesUtils;
import com.fieldapp.data.ChildItem;
import com.fieldapp.data.ParentItem;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.services.RetrofitClient;
import com.fieldapp.utilities.InternetConnection;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportActivity extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;
    TextView tvNoData;
    RecyclerView recyclerView;
    ProgressBar progressBar;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    protected void onCreate(Bundle savedInstanceState) {
        Functions.setLocale(ReportActivity.this, FieldApp.getDefaultLanguage());
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_report);

        sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(this);

        findViewById(R.id.imgBack).setOnClickListener(v -> {
            finish();
        });

        progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE);
        tvNoData = findViewById(R.id.tvNoData);
        tvNoData.setVisibility(View.GONE);

        recyclerView = findViewById(R.id.rcvReport);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
//        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(recyclerView.getContext(), DividerItemDecoration.VERTICAL);
//        recyclerView.addItemDecoration(dividerItemDecoration);

        if (InternetConnection.checkConnection(ReportActivity.this)) {
            getDataFromApi();
        } else {
            if (!TextUtils.isEmpty(sharedPreferences.getString(Constants.SharedPreference_Report_DATA, ""))) {
                setReportData(sharedPreferences.getString(Constants.SharedPreference_Report_DATA, ""));
            } else {
                progressBar.setVisibility(View.GONE);
                tvNoData.setVisibility(View.VISIBLE);
                tvNoData.setText(getResources().getText(R.string.no_connection));
            }
        }
    }

    void getDataFromApi() {
        try {
            if (InternetConnection.checkConnection(ReportActivity.this)) {
                RetrofitClient.getInstance().getApi().getData(FieldApp.getDefaultLanguage(), FieldApp.getAppVersion(), FieldApp.getUserId(), FieldApp.getFCMToken()).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        try {
                            if (!TextUtils.isEmpty(response.toString()) && response != null) {
                                String responseStr = response.body().string();
                                if (!TextUtils.isEmpty(responseStr)) {
                                    SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                                            Constants.SharedPreference_Report_DATA, "" + responseStr);
                                    setReportData(responseStr);
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            progressBar.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            tvNoData.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.GONE);
        }
    }

    void setReportData(String reportData) {
        List<ParentItem> parentItems = new ArrayList<>();
        try {
            JSONObject root = new JSONObject(reportData);
            JSONObject data = root.optJSONObject("data");
            if (data !=null && data.length()>0) {
                Iterator<String> monthKeys = data.keys();
                while (monthKeys.hasNext()) {
                    String monthKey = monthKeys.next();
//                                            System.out.println("\n📅 Month: " + monthKey);

                    List<ChildItem> child1 = new ArrayList<>();
                    JSONArray farmerArray = data.getJSONArray(monthKey);
                    for (int i = 0; i < farmerArray.length(); i++) {
                        JSONObject profile = farmerArray.getJSONObject(i);

                        // Personal Details
                        JSONObject personal = profile.getJSONObject("personal_detail");
                        String farmerName = personal.getString("farmer_name");
                        String phone = personal.getString("phone_number").trim();
                        String address = personal.getString("address");

                        // Location Details
                        JSONObject location = profile.getJSONObject("location_detail");
                        String state = location.getString("state");
                        String district = location.getString("district");
                        String taluka = location.getString("taluka");
                        String village = location.getString("village");

                        // Field Details
                        JSONArray fieldDetails = profile.getJSONArray("field_detail");
//                                                for (int j = 0; j < fieldDetails.length(); j++) {
//                                                    JSONObject field = fieldDetails.getJSONObject(j);
//                                                    String plotName = field.getString("plot_name");
//                                                    String crop = field.getString("crop_name");
//                                                    String duration = field.getString("variety_duration");
//                                                    String sowingDate = field.getString("sowing_date");
//
//                                                    System.out.println("🌾 Plot: " + plotName + " | Crop: " + crop + " | Type: " + duration + " | Sowing: " + sowingDate);
//                                                }

                        String childname = personal.optString("farmer_name");
                        if (TextUtils.isEmpty(childname)) {
                            childname = location.optString("village");
                        }

                        ChildItem childItem = new ChildItem();
                        childItem.setCreated(profile.optString("created_on"));
                        childItem.setName(childname + "  (" + fieldDetails.length() + " Fields)");
                        childItem.setFieldSize("");
                        child1.add(childItem);
                    }
                    parentItems.add(new ParentItem(monthKey + " (" + farmerArray.length() + " " + getString(R.string.str_records) + ")", child1));

                }
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (!parentItems.isEmpty()) {
                            tvNoData.setVisibility(View.GONE);
                            progressBar.setVisibility(View.GONE);

                            ExpandableAdapter adapter = new ExpandableAdapter(parentItems);
                            recyclerView.setAdapter(adapter);
                        } else {
                            progressBar.setVisibility(View.GONE);
                            tvNoData.setVisibility(View.VISIBLE);
                        }
                    }
                }, 555);
            } else {
                progressBar.setVisibility(View.GONE);
                tvNoData.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            progressBar.setVisibility(View.GONE);
            tvNoData.setVisibility(View.VISIBLE);
        }
    }

}