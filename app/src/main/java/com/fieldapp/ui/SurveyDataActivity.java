package com.fieldapp.ui;

import android.Manifest;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.FieldApp;
import com.fieldapp.R;
import com.fieldapp.adapter.SurveyDataAdapter;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.controller.SharedPreferencesUtils;
import com.fieldapp.data.LocationDetail;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.database.SurveyDataEntity;
import com.fieldapp.services.RetrofitClient;
import com.fieldapp.utilities.InternetConnection;
import com.google.gson.Gson;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.multi.MultiplePermissionsListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SurveyDataActivity extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;

    Spinner districtSpinner, talukaSpinner, gpSpinner, villageSpinner;
    Button submit_btn;
    LinearLayout llDownloadView;
    TextView tvNoDataAvailable;
    RecyclerView recyclerView;
    SurveyDataAdapter surveyDataAdapter;

    BroadcastReceiver UPDATE_UI = new BroadcastReceiver() {
        @Override
        public void onReceive(final Context context, final Intent intent) {
            try {
                checkLocalData();
            } catch (final Exception e) {
                e.printStackTrace();
            }
        }
    };

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    protected void onCreate(Bundle savedInstanceState) {
        Functions.setLocale(SurveyDataActivity.this, FieldApp.getDefaultLanguage());
        ContextCompat.registerReceiver(this, UPDATE_UI, new IntentFilter(Constants.BROADCAST_RECEIVER.UPDATE_UI), ContextCompat.RECEIVER_NOT_EXPORTED);
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_survey_data);

        sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(this);

        findViewById(R.id.imgBack).setOnClickListener(v -> {
            finish();
        });

        tvNoDataAvailable = findViewById(R.id.tvNoDataAvailable);
        tvNoDataAvailable.setVisibility(View.VISIBLE);

        llDownloadView = findViewById(R.id.llDownloadView);
        llDownloadView.setVisibility(View.GONE);

        recyclerView = findViewById(R.id.rcvHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        districtSpinner = findViewById(R.id.district_spinner);
        talukaSpinner = findViewById(R.id.taluka_spinner);
        gpSpinner = findViewById(R.id.gp_spinner);
        villageSpinner = findViewById(R.id.village_spinner);

        setSpinnerMaster();

        submit_btn = findViewById(R.id.submit_btn);
        submit_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (InternetConnection.checkConnection(SurveyDataActivity.this)) {
                    districtSpinner.setEnabled(false);
                    talukaSpinner.setEnabled(false);
                    gpSpinner.setEnabled(false);
                    villageSpinner.setEnabled(false);

                    submit_btn.setEnabled(false);
                    submit_btn.setAlpha(0.4f);
                    tvNoDataAvailable.setVisibility(View.GONE);

                    if (locationDataValidation()) {
                        getSurveyMasterData();
                    }
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        System.gc();
        unregisterReceiver(UPDATE_UI);
    }

    void checkLocalData() {
        Executors.newSingleThreadExecutor().execute(() -> {
            runOnUiThread(() -> {
                try {
                    List<SurveyDataEntity> allData = FieldApp.appDatabase.surveyDataDao().getAllData();
                    if (!allData.isEmpty()) {
                        recyclerView.setVisibility(View.VISIBLE);
                        tvNoDataAvailable.setVisibility(View.GONE);
                        surveyDataAdapter = new SurveyDataAdapter(this, allData);
                        recyclerView.setAdapter(surveyDataAdapter);
                    } else {
                        recyclerView.setVisibility(View.GONE);
                        tvNoDataAvailable.setVisibility(View.VISIBLE);
                    }

                    submit_btn.setEnabled(true);
                    submit_btn.setAlpha(1f);

                    districtSpinner.setEnabled(true);
                    talukaSpinner.setEnabled(true);
                    gpSpinner.setEnabled(true);
                    villageSpinner.setEnabled(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        });
    }

    boolean locationDataValidation() {
        if (districtSpinner.getSelectedItem() == null || TextUtils.isEmpty(districtSpinner.getSelectedItem().toString()) || districtSpinner.getSelectedItem().toString().equalsIgnoreCase(getString(R.string.str_select_district))) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_district));
            return false;
        }
        if (talukaSpinner.getSelectedItem() == null || TextUtils.isEmpty(talukaSpinner.getSelectedItem().toString()) || talukaSpinner.getSelectedItem().toString().equalsIgnoreCase(getString(R.string.str_select_taluka))) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_taluka));
            return false;
        }
        if (gpSpinner.getSelectedItem() == null || TextUtils.isEmpty(gpSpinner.getSelectedItem().toString()) || gpSpinner.getSelectedItem().toString().equalsIgnoreCase(getString(R.string.str_select_gram_panchayat))) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_gram_panchayat));
            return false;
        }
        if (villageSpinner.getSelectedItem() == null || TextUtils.isEmpty(villageSpinner.getSelectedItem().toString()) || villageSpinner.getSelectedItem().toString().equalsIgnoreCase(getString(R.string.str_select_village))) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_village));
            return false;
        }
        return true;
    }

    void getSurveyMasterData() {
        try {
            llDownloadView.setVisibility(View.VISIBLE);
            if (InternetConnection.checkConnection(SurveyDataActivity.this)) {
                RetrofitClient.getInstance().getApi().getSurveyMasterData(FieldApp.getDefaultLanguage(), FieldApp.getAppVersion(), FieldApp.getUserId(), FieldApp.getUserNumber(), "", districtSpinner.getSelectedItem().toString(), talukaSpinner.getSelectedItem().toString(), gpSpinner.getSelectedItem().toString(), villageSpinner.getSelectedItem().toString()).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        try {
                            if (!TextUtils.isEmpty(response.toString()) && response != null) {
                                String responseStr = response.body().string();
                                if (!TextUtils.isEmpty(responseStr)) {
                                    JSONObject root = new JSONObject(responseStr);
                                    JSONObject data = root.optJSONObject("data");
                                    if (data != null && data.length() > 0) {
                                        SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Survey_Geo_Json, "" + data.optString("survey_geojson"));
                                        SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Survey_land_record_Excel, "" + data.optString("land_record"));
                                        SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Survey_Data_Excel, "" + data.optString("survey_data"));
//                                        SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreferences_SurveyMasterData, "" + data.optString("farmer_data"));
//                                        SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Survey_land_record_data, "" + data.optString("land_record_data"));

                                        String FileName = gpSpinner.getSelectedItem().toString().trim().toLowerCase() + "_" + villageSpinner.getSelectedItem().toString().trim().toLowerCase();
                                        SharedPreferencesUtils.storeStateOfString(sharedPreferences, FileName, "" + data.optString("land_record_data"));

                                        checkPermission();
                                        setDatainDatabase();
                                    }
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            setNoData();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        setNoData();
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            setNoData();
        }
    }


    void setNoData() {
        llDownloadView.setVisibility(View.GONE);
        tvNoDataAvailable.setVisibility(View.GONE);
        Toast.makeText(SurveyDataActivity.this, "" + getResources().getString(R.string.str_no_data_available), Toast.LENGTH_SHORT).show();
    }


    void setDatainDatabase() {
        try {
            Executors.newSingleThreadExecutor().execute(() -> {
                SurveyDataEntity surveyDataEntity = new SurveyDataEntity();
                surveyDataEntity.state = "Karnataka";
                surveyDataEntity.district = districtSpinner.getSelectedItem().toString();
                surveyDataEntity.taluka = talukaSpinner.getSelectedItem().toString();
                surveyDataEntity.gpName = gpSpinner.getSelectedItem().toString();
                surveyDataEntity.village = villageSpinner.getSelectedItem().toString();
                surveyDataEntity.land_recordData = "";
//                surveyDataEntity.land_recordData = "" + sharedPreferences.getString(Constants.SharedPreference_Survey_land_record_data, "");
                surveyDataEntity.survey_geojson = "0";
                surveyDataEntity.survey_geojson_status = "0";
                surveyDataEntity.land_record_status = "0";
                surveyDataEntity.survey_data_status = "0";
                surveyDataEntity.survey_map_status = "0";
                surveyDataEntity.captured_on = Functions.getCurrentDateTime();
                surveyDataEntity.status = "0";

                SurveyDataEntity surveyData = FieldApp.appDatabase.surveyDataDao().getDataByGV(gpSpinner.getSelectedItem().toString().trim(), villageSpinner.getSelectedItem().toString().trim());
                if (surveyData != null) {
                    deleteDatainLocal(surveyData);
                }
                FieldApp.appDatabase.surveyDataDao().insert(surveyDataEntity);
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void deleteDatainLocal(SurveyDataEntity surveyData) {
        try {
            if (surveyData != null && surveyData.land_record != null) {
                File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), surveyData.land_record);
                if (file.exists()) {
                    file.delete();
                }
            }
            if (surveyData != null && surveyData.survey_data != null) {
                File fileData = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), surveyData.survey_data);
                if (fileData.exists()) {
                    fileData.delete();
                }
            }
            if (surveyData != null && surveyData.survey_geojson != null) {
                File hiddenDir = new File(getExternalFilesDir(null), Constants.HiddenFolderName);
                File fileGeo = new File(hiddenDir, surveyData.survey_geojson);
                if (fileGeo.exists()) {
                    fileGeo.delete();
                }
            }

            FieldApp.appDatabase.surveyDataDao().deleteByGpAndVillage(gpSpinner.getSelectedItem().toString(), villageSpinner.getSelectedItem().toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void updateDatainDatabase(String type, String fileName) {
        try {
            Executors.newSingleThreadExecutor().execute(() -> {
                SurveyDataEntity surveyData = FieldApp.appDatabase.surveyDataDao().getDataByGV(gpSpinner.getSelectedItem().toString().trim(), villageSpinner.getSelectedItem().toString().trim());
                if (surveyData != null) {
                    if (type.equalsIgnoreCase("Land")) {
                        FieldApp.appDatabase.surveyDataDao().updateLandRecordBySurveyId(surveyData.surveyId, "1", fileName);
                    } else if (type.equalsIgnoreCase("Data")) {
                        FieldApp.appDatabase.surveyDataDao().updateSurveyDataBySurveyId(surveyData.surveyId, "1", fileName);
                    } else if (type.equalsIgnoreCase("Geo")) {
                        FieldApp.appDatabase.surveyDataDao().updateSurveyGeoJsonByGpAndVillage(surveyData.surveyId, "1", fileName);
                    }
                    checkLocalData();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    void checkPermission() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Dexter.withContext(SurveyDataActivity.this).withPermissions(Manifest.permission.MANAGE_EXTERNAL_STORAGE).withListener(new MultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        proceedWithStorageTask();
                        if (report.areAllPermissionsGranted()) {
                        }
                    }

                    @Override
                    public void onPermissionRationaleShouldBeShown(List<PermissionRequest> permissions, PermissionToken token) {
                        token.continuePermissionRequest();
                    }
                }).check();
            } else {
                Dexter.withContext(SurveyDataActivity.this).withPermissions(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE).withListener(new MultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        proceedWithStorageTask();
                    }

                    @Override
                    public void onPermissionRationaleShouldBeShown(List<PermissionRequest> permissions, PermissionToken token) {
                        token.continuePermissionRequest();
                    }
                }).check();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void proceedWithStorageTask() {
        tvNoDataAvailable.setVisibility(View.GONE);
        String FileName = gpSpinner.getSelectedItem().toString().trim().toLowerCase() + "_" + villageSpinner.getSelectedItem().toString().trim().toLowerCase() + "_" + System.currentTimeMillis();
        String downloadImageName = "CM_" + FileName + ".jpg";
        String downloadXlsxName = "LR_" + FileName + ".xlsx";
        String downloadDataXlsxName = "SD_" + FileName + ".xlsx";
        String downloadJsonName = "GEO_" + FileName + ".geojson";

        String dExcel = sharedPreferences.getString(Constants.SharedPreference_Survey_land_record_Excel, "");
        if (!TextUtils.isEmpty(dExcel)) {
            downloadXlsx(dExcel, downloadXlsxName);
        }

        String dataExcel = sharedPreferences.getString(Constants.SharedPreference_Survey_Data_Excel, "");
        if (!TextUtils.isEmpty(dataExcel)) {
            downloadDataXlsx(dataExcel, downloadDataXlsxName);
        }

        if (!TextUtils.isEmpty(sharedPreferences.getString(Constants.SharedPreference_Survey_Geo_Json, ""))) {
            downloadAndSaveGeoJson(downloadJsonName);
        }
    }

    void downloadXlsxs(String fileUrl, String fileName) {
        DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        DownloadManager.Request req = new DownloadManager.Request(Uri.parse(fileUrl))
                .setTitle("Downloading Excel")
                .setDescription(fileName)
                .setMimeType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true);
        // Store under /Android/data/<pkg>/files/Download (no storage permission needed)
        req.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, fileName);
        long id = dm.enqueue(req);
        // Register a BroadcastReceiver for ACTION_DOWNLOAD_COMPLETE to post-process
        updateDatainDatabase("Land", fileName);
        checkLocalData();
    }

    void downloadXlsx(String fileUrl, String fileName) {
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
        if (file.exists()) {
            file.delete();
        }
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(fileUrl));
        request.setTitle(getString(R.string.str_downloading_excel_file));
        request.setDescription(fileName);
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setMimeType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
        DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        manager.enqueue(request);
        updateDatainDatabase("Land", fileName);
        checkLocalData();
    }

    void downloadDataXlsx(String fileUrl, String fileName) {
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
        if (file.exists()) {
            file.delete();
        }
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(fileUrl));
        request.setTitle(getString(R.string.str_downloading_excel_file));
        request.setDescription(fileName);
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setMimeType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
        DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        manager.enqueue(request);
        updateDatainDatabase("Data", fileName);
        checkLocalData();
        llDownloadView.setVisibility(View.GONE);
    }

    void downloadAndSaveGeoJson(String fileName) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                URL url = new URL(sharedPreferences.getString(Constants.SharedPreference_Survey_Geo_Json, ""));
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();
                if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                    Log.e("GeoJSON", "Connection failed with response code: " + connection.getResponseCode());
                    checkLocalData();
                    return;
                }

                // Prepare hidden directory
                File hiddenDir = new File(getExternalFilesDir(null), Constants.HiddenFolderName);
                if (!hiddenDir.exists()) hiddenDir.mkdirs();

                // Prevent media scanning
                File nomedia = new File(hiddenDir, ".nomedias");
                if (!nomedia.exists()) nomedia.createNewFile();

                // Create GeoJSON file
                File geojsonFile = new File(hiddenDir, fileName);
                InputStream inputStream = connection.getInputStream();
                FileOutputStream outputStream = new FileOutputStream(geojsonFile);

                byte[] buffer = new byte[4096];
                int len;
                while ((len = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, len);
                }

                outputStream.flush();
                outputStream.close();
                inputStream.close();
                connection.disconnect();
                runOnUiThread(() -> {
//                    Log.e("GeoJSON", "Saved at: " + geojsonFile.getAbsolutePath());
                    llDownloadView.setVisibility(View.GONE);
                    updateDatainDatabase("Geo", fileName);
                });
            } catch (Exception e) {
                e.printStackTrace();
                llDownloadView.setVisibility(View.GONE);
                checkLocalData();
            }
        });
    }

    List<String> jsonArrayToList(JSONArray array) throws JSONException {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            list.add(array.getString(i));
        }
        return list;
    }

    Map<String, JSONObject> districtMap = new HashMap<>();
    Map<String, JSONObject> talukaMap = new HashMap<>();
    Map<String, JSONArray> gpMap = new HashMap<>();

    void setLocationData(String districtValue, String talukaValue, String gramPValue, String villageValue) {
        try {
            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_District, "" + districtValue);
            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Taluka, "" + talukaValue);
            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_GramP, "" + gramPValue);
            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Village, "" + villageValue);


            List<String> allowedDistricts = null, allowedTalukas = null, allowedGPs = null, allowedVillages = null;
            String masterData = sharedPreferences.getString(Constants.SharedPreference_Master_DATA, "");
            if (!TextUtils.isEmpty(masterData)) {
                JSONObject allowed = new JSONObject(masterData).getJSONObject("allowed_location");
                if (!TextUtils.isEmpty(allowed.toString())) {
                    allowedDistricts = jsonArrayToList(allowed.getJSONArray("district"));
                    allowedTalukas = jsonArrayToList(allowed.getJSONArray("taluka"));
                    allowedGPs = jsonArrayToList(allowed.getJSONArray("gram_panchayat"));
                    allowedVillages = jsonArrayToList(allowed.getJSONArray("village"));
                }
            }

//            String jsonStr = Functions.loadJSONFromAsset(this, Constants.ASSETS_PARTNER_MASTER_LOCATION);

            JSONObject jsonObject = new JSONObject(sharedPreferences.getString(Constants.SharedPreference_Master_DATA, ""));
            JSONObject masterLocation = jsonObject.getJSONObject("master_location");
//            JSONObject karnatakaJson = new JSONObject(masterLocation.toString()).getJSONObject(Constants.Karnataka);
            JSONObject karnatakaJson = masterLocation.getJSONObject(Constants.Karnataka);

            List<String> districtList = new ArrayList<>();
            districtList.add(getString(R.string.str_select_district));
            Iterator<String> districtKeys = karnatakaJson.keys();

            while (districtKeys.hasNext()) {
                String district = districtKeys.next();

                if (allowedDistricts != null && !allowedDistricts.isEmpty()) {
                    if (allowedDistricts.contains(district)) {
                        districtList.add(district);
                        districtMap.put(district, karnatakaJson.getJSONObject(district));
                    }
                } else {
                    districtList.add(district);
                    districtMap.put(district, karnatakaJson.getJSONObject(district));
                }
            }
            setCustomSpinnerData(districtSpinner, districtList, districtValue);

            List<String> finalAllowedTalukas = allowedTalukas;
            districtSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (position == 0) {
                        return;
                    }
                    String selectedDistrict = districtList.get(position);

                    JSONObject talukasJson = districtMap.get(selectedDistrict);
                    List<String> talukaList = new ArrayList<>();
                    talukaList.add(getString(R.string.str_select_taluka));
                    talukaMap.clear();
                    Iterator<String> talukaKeys = talukasJson.keys();
                    while (talukaKeys.hasNext()) {
                        String taluka = talukaKeys.next();
                        try {
                            if (finalAllowedTalukas != null && !finalAllowedTalukas.isEmpty()) {
                                if (finalAllowedTalukas.contains(taluka)) {
                                    talukaList.add(taluka);
                                    talukaMap.put(taluka, talukasJson.getJSONObject(taluka));
                                }
                            } else {
                                talukaList.add(taluka);
                                talukaMap.put(taluka, talukasJson.getJSONObject(taluka));
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    setCustomSpinnerData(talukaSpinner, talukaList, talukaValue);
                }

                public void onNothingSelected(AdapterView<?> parent) {
                }
            });

            List<String> finalAllowedGPs = allowedGPs;
            talukaSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (position == 0) {
                        return;
                    }
                    String selectedTaluka = parent.getItemAtPosition(position).toString();

                    JSONObject gpJson = talukaMap.get(selectedTaluka);
                    List<String> gpList = new ArrayList<>();
                    gpList.add(getString(R.string.str_select_gram_panchayat));
                    gpMap.clear();
                    Iterator<String> gpKeys = gpJson.keys();
                    while (gpKeys.hasNext()) {
                        String gp = gpKeys.next();
                        try {
                            if (finalAllowedGPs != null && !finalAllowedGPs.isEmpty()) {
                                if (finalAllowedGPs.contains(gp)) {
                                    gpList.add(gp);
                                    gpMap.put(gp, gpJson.getJSONArray(gp));
                                }
                            } else {
                                gpList.add(gp);
                                gpMap.put(gp, gpJson.getJSONArray(gp));
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    setCustomSpinnerData(gpSpinner, gpList, gramPValue);
                }

                public void onNothingSelected(AdapterView<?> parent) {
                }
            });

            List<String> finalAllowedVillages = allowedVillages;
            gpSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (position == 0) {
                        return;
                    }
                    String selectedGp = parent.getItemAtPosition(position).toString();

                    JSONArray villagesArray = gpMap.get(selectedGp);
                    List<String> villageList = new ArrayList<>();
                    villageList.add(getString(R.string.str_select_village));
                    for (int i = 0; i < villagesArray.length(); i++) {
                        String village = villagesArray.optString(i);
                        if (finalAllowedVillages != null && !finalAllowedVillages.isEmpty()) {
                            if (finalAllowedVillages.contains(village)) {
                                villageList.add(village);
                            }
                        } else {
                            villageList.add(village);
                        }
                    }

                    setCustomSpinnerData(villageSpinner, villageList, villageValue);
                }

                public void onNothingSelected(AdapterView<?> parent) {
                }
            });

            villageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (position == 0) {
                        return;
                    }
                    String selectedGp = parent.getItemAtPosition(position).toString();
                }

                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void setCustomSpinnerData(Spinner spinner, List<String> stringList, String valueData) {
        try {
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(SurveyDataActivity.this, android.R.layout.simple_spinner_item, stringList) {
                @Override
                public boolean isEnabled(int position) {
                    return position != 0;
                }

                @Override
                public View getDropDownView(int position, View convertView, ViewGroup parent) {
                    View view = super.getDropDownView(position, convertView, parent);
                    TextView tv = (TextView) view;
                    if (position == 0) {
                        tv.setTextColor(Color.GRAY);
                    } else {
                        tv.setTextColor(Color.BLACK);
                    }
                    return view;
                }
            };
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setPopupBackgroundResource(R.color.white);
            spinner.setAdapter(adapter);

            if (!TextUtils.isEmpty(valueData)) {
                for (int i = 0; i < stringList.size(); i++) {
                    if (stringList.get(i).equalsIgnoreCase(valueData)) {
                        spinner.setSelection(i);
                    }
                }
            } else {
                spinner.setSelection(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void setSpinnerMaster() {
        try {
            String masterData = sharedPreferences.getString(Constants.SharedPreference_Master_DATA, "");
            if (!TextUtils.isEmpty(masterData)) {
                JSONObject data = new JSONObject(masterData);
                JSONObject json = data.optJSONObject("location_detail");
                if (json != null) {
                    Gson gson = new Gson();
                    LocationDetail locationDetail = gson.fromJson(json.toString(), LocationDetail.class);
                    setLocationData(locationDetail.getDistrict(), locationDetail.getTaluka(), locationDetail.getGram_panchayat(), locationDetail.getVillage());
                } else {
                    setLocationData("", "", "", "");
                }
                checkLocalData();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}