package com.fieldapp;

import static com.fieldapp.FieldApp.sharedPreferences;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.controller.SharedPreferencesUtils;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.database.SurveyDataEntity;
import com.fieldapp.services.RetrofitClient;
import com.fieldapp.ui.DashboardActivity;
import com.fieldapp.ui.LoginActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LaunchActivity extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Functions.setLocale(LaunchActivity.this, FieldApp.getDefaultLanguage());
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_launch);

        sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(this);

        if (!TextUtils.isEmpty(FieldApp.getUserId())) {
            checkForUpdate();
        } else {
            setNext();
        }

        FieldApp.getMasterData();
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    JSONArray getSyncDataArray() {
        JSONArray jsonArray = new JSONArray();
        try {
            JSONObject obj = new JSONObject();
            obj.put("autosave", appDatabase.farmerDao().getFarmerAutoSaveData("0").size());
            obj.put("pending_sync", appDatabase.farmerDao().getFarmerUnSyncsData("0").size());
            obj.put("complete_sync", appDatabase.farmerDao().getFarmerUnSyncsData("1").size());
            jsonArray.put(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return jsonArray;
    }

    JSONArray geSurveyDataArray() {
        JSONArray jsonArray = new JSONArray();
        List<SurveyDataEntity> surveyData = appDatabase.surveyDataDao().getAllData();
        if (!surveyData.isEmpty()) {
            for (int i = 0; i < surveyData.size(); i++) {
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("gram_panchayat", surveyData.get(i).gpName);
                    obj.put("village", surveyData.get(i).village);
                    jsonArray.put(obj);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return jsonArray;
    }

    void checkForUpdate() {
        try {
            RetrofitClient.getInstance().getApi().checkForUpdate(FieldApp.getDefaultLanguage(), FieldApp.getAppVersion(),
                    Functions.getDeviceid(this), FieldApp.getUserId(), FieldApp.getLatitute(), FieldApp.getLongitude(),
                     geSurveyDataArray().toString(),  getSyncDataArray().toString()).enqueue(new Callback<ResponseBody>() {

                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response != null) {
                        try {
                            String responseString = response.body().string();
                            if (!TextUtils.isEmpty(responseString)) {
                                JSONObject jsonObject = new JSONObject(responseString);
                                if (jsonObject != null && jsonObject.length() > 0) {
                                    if (jsonObject.optString("status_code").equalsIgnoreCase("0")) {
                                        Functions.showSnackBar(findViewById(android.R.id.content), TextUtils.htmlEncode(jsonObject.optString("status_message")));
                                    } else {
                                        JSONObject data = jsonObject.optJSONObject("data");
                                        if (data != null) {
                                            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_CheckForUpdate, "" + data);

                                            String masterDataUpdate = data.optString("master_data_version");
                                            if (Functions.compareVersions(masterDataUpdate, sharedPreferences.getString(Constants.SharedPreference_Master_Data_Version, "0.0")) > 0) {
                                                FieldApp.getMasterData();
                                            }

                                            JSONObject appUpdate = data.optJSONObject("app_update");
                                            if (appUpdate != null) {
                                                int isUpdateAvailable = appUpdate.optInt("is_update_available");
                                                String appVersion = appUpdate.optString("app_version");
                                                String apkUrl = appUpdate.optString("apk_url");
                                            }

                                            JSONObject debug = data.optJSONObject("debug");
                                            Functions.updateFlag(LaunchActivity.this, debug);
                                        }
                                    }
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                }
            });

            setNext();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void setNext() {
        try {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (TextUtils.isEmpty(FieldApp.getUserId()) || sharedPreferences.getString(Constants.SharedPreference_VERIFY_OTP, "N").equalsIgnoreCase("N")) {
                        Intent i = new Intent(LaunchActivity.this, LoginActivity.class);
                        i.putExtra("fromLaunch", "Y");
                        startActivity(i);
                    } else {
                        startActivity(new Intent(LaunchActivity.this, DashboardActivity.class));
                    }
                    finish();
                }
            }, 444);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}