package com.fieldapp.ui;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.FieldApp;
import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.controller.SharedPreferencesUtils;
import com.fieldapp.data.LandRecordItem;
import com.fieldapp.data.LocationDetail;
import com.fieldapp.data.SearchFarmerItem;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.database.FarmerEntity;
import com.fieldapp.database.PlotEntity;
import com.fieldapp.database.SurveyDataEntity;
import com.fieldapp.farmerData.Farmer;
import com.fieldapp.farmerData.FieldDetail;
import com.fieldapp.farmerData.RootData;
import com.fieldapp.fragment.MapDialog;
import com.fieldapp.services.RetrofitClient;
import com.fieldapp.utilities.InternetConnection;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.SettingsClient;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddFarmerActivity extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;
    long mLastLongClick = 0;

    Button search_btn;
    RecyclerView rcvFarmer;

    String district = "", taluka = "", gpName = "", viName = "";

    ImageView ivPersonalDetailEdit;
    TextView tvPersonalDetailEdit, tvSFarmerNumber, tvFarmerName, tvPhoneNUmber1, tvPhoneNUmber2, tvAddress,
            tvNoFarmerFound, tvDistrict, tvTaluka, tvGramPanchayat, tvVillage;
    EditText farmerPhoneNumber, farmerName, phone1, phone2, sampleRegister, address;
    Spinner districtSpinner, talukaSpinner, gpSpinner, villageSpinner;
    String comFrom = "new", fieldID = "", searchData = "", boundaryJson = "", field_geo_latitude, field_geo_longitude, field_size, field_created;

    NestedScrollView nestedScroll;
    LinearLayout llSurveyForm, llMapView, llExcelView, llPersonalTextView, llPersonalEdit, llAddNewFarmer, llLocationData, llPhoneSearchView, llLocationTextView, llLocationEdit;
    FrameLayout plotContainer;
    List<View> plotViews = new ArrayList<>();
    List<TextView> plotTabList = new ArrayList<>();
    List<View> cropViews = new ArrayList<>();
    List<TextView> cropTabList = new ArrayList<>();

    int selectedPlotIndex = 0, selectedCropIndex = 0, cropday = 0, cropmonth, cropyear;

    // Replace these global variables with a list of PlotData
    List<PlotData> plotDataList = new ArrayList<>();
    LinearLayout plotTabs, cropContainer;

    // Helper class to hold data per plot
    class PlotData {
        View plotView;
        List<View> cropViews = new ArrayList<>();
        List<TextView> cropTabList = new ArrayList<>();
        LinearLayout cropTabs;
        LinearLayout cropContainer;
        int selectedCropIndex = 0;

        PlotData(View plotView) {
            this.plotView = plotView;
        }
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    protected void onCreate(Bundle savedInstanceState) {
        Functions.setLocale(AddFarmerActivity.this, FieldApp.getDefaultLanguage());
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_farmer);

        sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(this);

        fieldID = "";
        searchData = sharedPreferences.getString(Constants.SharedPreferences_SurveyMasterData, "");

        findViewById(R.id.imgBack).setOnClickListener(v -> {
            finish();
        });

        nestedScroll = findViewById(R.id.nestedScroll);

        llSurveyForm = findViewById(R.id.llServeyForm);
        llSurveyForm.setVisibility(View.GONE);

        llLocationData = findViewById(R.id.llLocationData);
        llLocationData.setVisibility(View.VISIBLE);

        llLocationTextView = findViewById(R.id.llLocationTextView);
        llLocationEdit = findViewById(R.id.llLocationEdit);
        llLocationTextView.setVisibility(View.GONE);
        llLocationEdit.setVisibility(View.GONE);

        tvDistrict = findViewById(R.id.tvDistrict);
        tvTaluka = findViewById(R.id.tvTaluka);
        tvGramPanchayat = findViewById(R.id.tvGramPanchayat);
        tvVillage = findViewById(R.id.tvVillage);

        llPhoneSearchView = findViewById(R.id.llPhoneSearchView);
        llPhoneSearchView.setVisibility(View.VISIBLE);

        llPersonalEdit = findViewById(R.id.llPersonalEdit);
        llPersonalTextView = findViewById(R.id.llPersonalTextView);
        llPersonalEdit.setVisibility(View.GONE);
        llPersonalTextView.setVisibility(View.GONE);

        districtSpinner = findViewById(R.id.district_spinner);
        talukaSpinner = findViewById(R.id.taluka_spinner);
        gpSpinner = findViewById(R.id.gp_spinner);
        villageSpinner = findViewById(R.id.village_spinner);
        districtSpinner.setEnabled(false);
        talukaSpinner.setEnabled(false);
        gpSpinner.setEnabled(false);
        villageSpinner.setEnabled(false);

        farmerName = findViewById(R.id.farmer_name);
        phone1 = findViewById(R.id.phone1);
        phone2 = findViewById(R.id.phone2);
        sampleRegister = findViewById(R.id.sampleRegister);
        address = findViewById(R.id.address);

        farmerPhoneNumber = findViewById(R.id.farmerPhoneNumber);
        search_btn = findViewById(R.id.search_btn);
        tvNoFarmerFound = findViewById(R.id.tvNoFarmerFound);
        tvNoFarmerFound.setVisibility(View.GONE);

        tvSFarmerNumber = findViewById(R.id.tvSFarmerNumber);

        ivPersonalDetailEdit = findViewById(R.id.ivPersonalDetailEdit);
        tvPersonalDetailEdit = findViewById(R.id.tvPersonalDetailEdit);
        tvFarmerName = findViewById(R.id.tvFarmerName);
        tvPhoneNUmber1 = findViewById(R.id.tvPhoneNUmber1);
        tvPhoneNUmber2 = findViewById(R.id.tvPhoneNUmber2);
        tvAddress = findViewById(R.id.tvAddress);

        plotTabs = findViewById(R.id.plotTabs);
        plotContainer = findViewById(R.id.plotContainer);

        rcvFarmer = findViewById(R.id.rcvFarmer);
        rcvFarmer.setLayoutManager(new LinearLayoutManager(this));
        rcvFarmer.setNestedScrollingEnabled(false);
        rcvFarmer.setHasFixedSize(false); // Optional, improves layout in some cases

        llMapView = findViewById(R.id.llMapView);
        llMapView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                ImageZoomDialog.openImages(AddFarmerActivity.this, "", sharedPreferences);
                if (locationDetailValidation()) {
                    SurveyDataEntity surveyData = getSurveyData();
                    if (surveyData != null) {
                        MapDialog dialog = MapDialog.newInstance(surveyData.survey_geojson);
                        dialog.show(getSupportFragmentManager(), "MapDialog");
                    } else {
                        Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_download_survey_data));
                    }
                }
            }
        });

        llExcelView = findViewById(R.id.llExcelView);
        llExcelView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (locationDetailValidation()) {
                    SurveyDataEntity surveyData = getSurveyData();
                    if (surveyData != null) {
                        Functions.viewXlsxFile(AddFarmerActivity.this, surveyData.land_record);
                    } else {
                        Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_download_survey_data));
                    }
                }
            }
        });

        llAddNewFarmer = findViewById(R.id.llAddNewFarmer);
        llAddNewFarmer.setVisibility(View.GONE);
        llAddNewFarmer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    setAllViewClear();
                    setNewPlotData();

                    llLocationData.setVisibility(View.VISIBLE);
                    llLocationTextView.setVisibility(View.GONE);
                    llLocationEdit.setVisibility(View.VISIBLE);
                    llPersonalEdit.setVisibility(View.VISIBLE);
                    llPersonalTextView.setVisibility(View.GONE);
                    llSurveyForm.setVisibility(View.VISIBLE);
                    llAddNewFarmer.setVisibility(View.GONE);
                    tvNoFarmerFound.setVisibility(View.GONE);
                    rcvFarmer.setVisibility(View.GONE);

                    ivPersonalDetailEdit.setVisibility(View.GONE);
                    phone1.setText("" + farmerPhoneNumber.getText().toString());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        ivPersonalDetailEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                districtSpinner.setEnabled(true);
                talukaSpinner.setEnabled(true);
                gpSpinner.setEnabled(true);
                villageSpinner.setEnabled(true);
                llLocationData.setVisibility(View.VISIBLE);
                llLocationTextView.setVisibility(View.GONE);
                llLocationEdit.setVisibility(View.VISIBLE);
                llPersonalEdit.setVisibility(View.VISIBLE);
                llPersonalTextView.setVisibility(View.GONE);
                ivPersonalDetailEdit.setVisibility(View.GONE);

            }
        });

        setLocationDataLast();

        findViewById(R.id.tvAddMorePlot).setOnClickListener(v -> {
//            Log.e("collectPlotData: ", "= " + collectPlotData());
            if (validateAllFormData()) {
                setNewPlotData();
            }
        });

        findViewById(R.id.submit_btn).setOnClickListener(v -> {
//            showSubmitConfirmDialog();
            if (locationDetailValidation() && validateAllFormData()) {
                storeDataInDatabase("1");
            }
        });

        findViewById(R.id.search_btn).setOnClickListener(v -> {
            setAllViewClear();
            Functions.hideKeyboardFrom(AddFarmerActivity.this, v);
            tvNoFarmerFound.setVisibility(View.GONE);
            llAddNewFarmer.setVisibility(View.GONE);
            rcvFarmer.setVisibility(View.GONE);
            llSurveyForm.setVisibility(View.GONE);

            if (checkSearchValid()) {
                if (!TextUtils.isEmpty(searchData)) {
                    getLocalFarmerSearch(farmerPhoneNumber.getText().toString().trim());
                } else {
                    getFarmerData();
                }
            }

        });

        String phone = getIntent().getStringExtra("phone");
        if (phone != null && !phone.isEmpty()) {
            try {
                llLocationData.setVisibility(View.VISIBLE);
                List<FarmerEntity> farmers = FieldApp.appDatabase.farmerDao().getFarmersByFieldId(getIntent().getStringExtra("field_id"));
                if (!farmers.isEmpty()) {
                    setSearchFarmerData(farmers);
//                    Gson gson = new Gson();
//                    String json = gson.toJson(farmers);
//                    viewLog(json);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    SurveyDataEntity getSurveyData() {
        SurveyDataEntity surveyDataEntity = new SurveyDataEntity();
//        surveyDataEntity = FieldApp.appDatabase.surveyDataDao().getDataByGV(gpSpinner.getSelectedItem().toString(), villageSpinner.getSelectedItem().toString());
        surveyDataEntity = FieldApp.appDatabase.surveyDataDao().getDataByGV(gpName.toString().trim(), viName.toString().trim());
        return surveyDataEntity;
    }

    void viewLog(String data) {
        try {
            if (InternetConnection.checkConnection(AddFarmerActivity.this)) {
                RetrofitClient.getInstance().getApi().viewLog(data).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    boolean checkSearchValid() {
        if (TextUtils.isEmpty(farmerPhoneNumber.getText().toString().trim())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_phone_number));
            return false;
        }
        if (!TextUtils.isEmpty(farmerPhoneNumber.getText().toString().trim()) && farmerPhoneNumber.getText().toString().trim().length() < 10) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_please_enter_valid_number));
            return false;
        }
        if (!TextUtils.isEmpty(farmerPhoneNumber.getText().toString().trim()) && !Functions.validCellPhone(farmerPhoneNumber.getText().toString().trim())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_please_enter_valid_number));
            return false;
        }
        return true;
    }

    void setSearchFarmerData(List<FarmerEntity> farmerData) {
        try {
            setAllViewClear();

            districtSpinner.setEnabled(false);
            talukaSpinner.setEnabled(false);
            gpSpinner.setEnabled(false);
            villageSpinner.setEnabled(false);
            ivPersonalDetailEdit.setVisibility(View.VISIBLE);

            tvSFarmerNumber.setText(getIntent().getStringExtra("fphone"));
            if (!TextUtils.isEmpty(farmerPhoneNumber.getText().toString())) {
                tvSFarmerNumber.setText(farmerPhoneNumber.getText().toString());
            }

            comFrom = farmerData.get(0).metadata;
            fieldID = farmerData.get(0).field_id;
            tvFarmerName.setText(getString(R.string.str_farmer_name) + ": " + farmerData.get(0).farmerName);
            tvPhoneNUmber1.setText(getString(R.string.str_primary_phone_number) + ": " + farmerData.get(0).phoneNumber);
            tvPhoneNUmber2.setText(getString(R.string.str_secondary_phone_number_2) + ": " + farmerData.get(0).phoneNumber2);
            tvAddress.setText(getString(R.string.str_address) + ": " + farmerData.get(0).address);

            farmerName.setText(farmerData.get(0).farmerName);
            sampleRegister.setText(farmerData.get(0).sampleRegisterNo);
            phone1.setText(farmerData.get(0).phoneNumber);
            phone2.setText(farmerData.get(0).phoneNumber2);
            address.setText(farmerData.get(0).address);

            district = farmerData.get(0).district;
            taluka = farmerData.get(0).taluka;
            gpName = farmerData.get(0).gpName;
            viName = farmerData.get(0).village;

            tvDistrict.setText(getString(R.string.str_district) + ": " + farmerData.get(0).district);
            tvTaluka.setText(getString(R.string.str_taluka) + ": " + farmerData.get(0).taluka);
            tvGramPanchayat.setText(getString(R.string.str_gram_panchayat) + ": " + farmerData.get(0).gpName);
            tvVillage.setText(getString(R.string.str_village) + ": " + farmerData.get(0).village);

            setLocationData(farmerData.get(0).district, farmerData.get(0).taluka, farmerData.get(0).gpName, farmerData.get(0).village);

            List<PlotEntity> allPlots = FieldApp.appDatabase.plotDao().getAllPlotsId(farmerData.get(0).field_id);
            if (!allPlots.isEmpty()) {
                for (int i = 0; i < allPlots.size(); i++) {
                    if (allPlots.get(i).field_id.equalsIgnoreCase(farmerData.get(0).field_id)) {
                        addNewPlot(false, allPlots.get(i).surveyNo, allPlots.get(i).plotName,
                                allPlots.get(i).nextCrop, allPlots.get(i).remark, allPlots.get(i).fieldGeoLatitude,
                                allPlots.get(i).fieldGeoLongitude, allPlots.get(i).cropDetails);
                    }
                }
            } else {
                setNewPlotData();
            }

            llLocationTextView.setVisibility(View.VISIBLE);
            llLocationEdit.setVisibility(View.GONE);
            llLocationData.setVisibility(View.VISIBLE);
            llPersonalEdit.setVisibility(View.GONE);
            llPersonalTextView.setVisibility(View.VISIBLE);
            llSurveyForm.setVisibility(View.VISIBLE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onBackPressed() {
        storeDataInDatabase("0");
        super.onBackPressed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        storeDataInDatabase("0");
    }

    RootData getDataFromGson(String searchData) {
        RootData rootData = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<RootData>() {
            }.getType();
            rootData = gson.fromJson(searchData, type);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rootData;
    }

    void getLocalFarmerSearch(String number) {
        try {
            if (!TextUtils.isEmpty(searchData)) {
                searchFarmerByPhone(number, getDataFromGson(searchData));
            } else {
                if (InternetConnection.checkConnection(AddFarmerActivity.this)) {
                    getFarmerData();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void searchFarmerByPhone(String number, RootData data) {
        Map<String, Farmer> farmers = data.get(number);
        if (farmers != null) {
            rcvFarmer.setVisibility(View.VISIBLE);
            List<SearchFarmerItem> searchFarmerItems = new ArrayList<SearchFarmerItem>();
            for (String farmerName : farmers.keySet()) {
                Farmer farmer = farmers.get(farmerName);
                searchFarmerItems.add(new SearchFarmerItem(farmer.farmerId, farmer.personalDetail.phoneNumber, farmer.personalDetail.farmerName, farmer.locationDetail.village));
            }

            SearchFarmerAdapter adapter = new SearchFarmerAdapter(searchFarmerItems);
            rcvFarmer.setAdapter(adapter);
        } else {
            setNewFarmerView();
        }
    }

    public class SearchFarmerAdapter extends RecyclerView.Adapter<SearchFarmerAdapter.ViewHolder> {
        List<SearchFarmerItem> farmerList;

        public SearchFarmerAdapter(List<SearchFarmerItem> farmerList) {
            this.farmerList = farmerList;
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            TextView farmer_name, farmer_farm, tvSurveyNo;
            ImageView ivStatus;

            public ViewHolder(View view) {
                super(view);
                tvSurveyNo = view.findViewById(R.id.tvSurveyNo);
                farmer_name = view.findViewById(R.id.farmer_name);
                farmer_farm = view.findViewById(R.id.farmer_farm);
                ivStatus = view.findViewById(R.id.ivStatus);
            }
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.search_farmer_items, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            SearchFarmerItem farmer = farmerList.get(position);
            holder.farmer_name.setText(farmer.farmerName);
            holder.farmer_farm.setText(" (" + farmer.village + ") ");
            holder.tvSurveyNo.setText(farmer.phoneNumber);

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
//                    System.out.println("phoneNumber: " + farmer.phoneNumber);
                    rcvFarmer.setVisibility(View.GONE);
                    llAddNewFarmer.setVisibility(View.GONE);

                    setSearchFarmerData(getSearchFarmerDataById(farmer.phoneNumber, farmer.farmerId), "0");
                }
            });
        }

        @Override
        public int getItemCount() {
            return farmerList.size();
        }
    }

    Farmer getSearchFarmerDataById(String number, String farmerId) {
        Farmer farmer = null;
        Map<String, Farmer> farmers = getDataFromGson(searchData).get(number);
        if (farmers != null) {
            for (String names : farmers.keySet()) {
                Farmer f = farmers.get(names);
                if (farmerId != null && f.farmerId.equals(farmerId)) {
                    return f;
                }
//                setSearchFarmerData(f);
            }
        }
        return farmer;
    }

    void getFarmerData() {
        try {
            if (InternetConnection.checkConnection(AddFarmerActivity.this)) {
                RetrofitClient.getInstance().getApi().getFarmerData(FieldApp.getDefaultLanguage(), FieldApp.getAppVersion(), FieldApp.getUserId(), farmerPhoneNumber.getText().toString(), "").enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        try {
                            tvNoFarmerFound.setVisibility(View.GONE);
                            llAddNewFarmer.setVisibility(View.GONE);
                            if (!TextUtils.isEmpty(response.toString()) && response != null) {
                                String responseStr = response.body().string();
                                if (!TextUtils.isEmpty(responseStr)) {
                                    JSONObject root = new JSONObject(responseStr);
                                    JSONObject data = root.optJSONObject("data");
                                    if (data != null && data.length() > 0) {
                                        searchData = data.toString();
                                        searchFarmerByPhone(farmerPhoneNumber.getText().toString().trim(), getDataFromGson(searchData));
                                    } else {
                                        setNewFarmerView();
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
            } else {
                setAllViewClear();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void setNewFarmerView() {
        tvNoFarmerFound.setVisibility(View.VISIBLE);
        llAddNewFarmer.setVisibility(View.VISIBLE);
        llSurveyForm.setVisibility(View.GONE);
        llPhoneSearchView.setVisibility(View.VISIBLE);
    }

    void setSearchFarmerData(Farmer f, String type) {
        try {
            Functions.hideKeyboardFrom(this, farmerPhoneNumber);
            Functions.hideKeyboard(this);

            llLocationData.setVisibility(View.VISIBLE);
            llSurveyForm.setVisibility(View.VISIBLE);
            tvNoFarmerFound.setVisibility(View.GONE);
            llAddNewFarmer.setVisibility(View.GONE);

            if (type.equalsIgnoreCase("1")) {
                ivPersonalDetailEdit.setVisibility(View.GONE);
                llPersonalTextView.setVisibility(View.GONE);
                llPersonalEdit.setVisibility(View.VISIBLE);
                llLocationTextView.setVisibility(View.GONE);
                llLocationEdit.setVisibility(View.VISIBLE);

                districtSpinner.setEnabled(true);
                talukaSpinner.setEnabled(true);
                gpSpinner.setEnabled(true);
                villageSpinner.setEnabled(true);
                comFrom = "survey_number";
            } else {
                ivPersonalDetailEdit.setVisibility(View.VISIBLE);
                llPersonalTextView.setVisibility(View.VISIBLE);
                llPersonalEdit.setVisibility(View.GONE);
                llLocationTextView.setVisibility(View.VISIBLE);
                llLocationEdit.setVisibility(View.GONE);

                districtSpinner.setEnabled(false);
                talukaSpinner.setEnabled(false);
                gpSpinner.setEnabled(false);
                villageSpinner.setEnabled(false);
                comFrom = "phone_number";
            }

            tvSFarmerNumber.setText(getIntent().getStringExtra("fphone"));
            if (!TextUtils.isEmpty(farmerPhoneNumber.getText().toString())) {
                tvSFarmerNumber.setText(farmerPhoneNumber.getText().toString());
            }

            if (f.personalDetail != null) {
                tvFarmerName.setText(getString(R.string.str_farmer_name) + ": " + f.personalDetail.farmerName);
                tvPhoneNUmber1.setText(getString(R.string.str_primary_phone_number) + ": " + f.personalDetail.phoneNumber);
                tvPhoneNUmber2.setText(getString(R.string.str_secondary_phone_number_2) + ": " + f.personalDetail.phoneNumber2);
                tvAddress.setText(getString(R.string.str_address) + ": " + f.personalDetail.address);

                farmerName.setText(f.personalDetail.farmerName);
                sampleRegister.setText(f.personalDetail.sampledRegistration);
                phone1.setText(f.personalDetail.phoneNumber);
                phone2.setText(f.personalDetail.phoneNumber2);
                address.setText(f.personalDetail.address);
            }

            if (f.locationDetail != null) {
                district = f.locationDetail.district;
                taluka = f.locationDetail.taluka;
                gpName = f.locationDetail.gram_panchayat;
                viName = f.locationDetail.village;

                tvDistrict.setText(getString(R.string.str_district) + ": " + f.locationDetail.district);
                tvTaluka.setText(getString(R.string.str_taluka) + ": " + f.locationDetail.taluka);
                tvGramPanchayat.setText(getString(R.string.str_gram_panchayat) + ": " + f.locationDetail.gram_panchayat);
                tvVillage.setText(getString(R.string.str_village) + ": " + f.locationDetail.village);

                setLocationData(f.locationDetail.district, f.locationDetail.taluka, f.locationDetail.gram_panchayat, f.locationDetail.village);
            }

            if (f.fieldDetail != null) {
                for (FieldDetail field : f.fieldDetail) {
                    addNewPlot(false, field.surveyNumber, field.plotName, "", field.remark,
                            "0.0", "0.0", field.cropDetail);
                }
            } else {
                setNewPlotData();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    void setAllViewClear() {
        try {
            Functions.hideKeyboard(AddFarmerActivity.this);
            ivPersonalDetailEdit.setVisibility(View.GONE);
            llLocationData.setVisibility(View.VISIBLE);
            llPersonalEdit.setVisibility(View.VISIBLE);
            llPersonalTextView.setVisibility(View.GONE);
            llLocationTextView.setVisibility(View.GONE);
            llLocationEdit.setVisibility(View.VISIBLE);

            llAddNewFarmer.setVisibility(View.GONE);
            rcvFarmer.setVisibility(View.GONE);

//            setSpinnerHint();
            setLocationDataLast();
            districtSpinner.setEnabled(true);
            talukaSpinner.setEnabled(true);
            gpSpinner.setEnabled(true);
            villageSpinner.setEnabled(true);

            district = "";
            taluka = "";
            gpName = "";
            viName = "";

            farmerName.setText("");
            sampleRegister.setText("");
            phone1.setText("");
            phone2.setText("");
            address.setText("");

            plotContainer.removeAllViews(); // remove from layout
            plotViews = new ArrayList<>();             // clear reference list
            plotTabs.removeAllViews();      // remove all tab views
            plotTabList = new ArrayList<>();
            selectedPlotIndex = 0;

            if (cropContainer != null) {
                cropContainer.removeAllViews();
            }
            cropViews = new ArrayList<>();
            cropTabList = new ArrayList<>();
            selectedCropIndex = 0;

            plotDataList = new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    boolean checkDatabaseStore() {
        if (TextUtils.isEmpty(farmerName.getText().toString())) {
//            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_please_enter_name));
            return false;
        }
        if (TextUtils.isEmpty(phone1.getText().toString().trim())) {
//            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_phone_number));
            return false;
        }
        if (!TextUtils.isEmpty(phone1.getText().toString().trim()) && phone1.getText().toString().trim().length() == 10) {
            return true;
        }
//        if (!TextUtils.isEmpty(phone1.getText().toString().trim()) && !Functions.validCellPhone(phone1.getText().toString().trim())) {
//            return false;
//        }
        return true;
    }

    /*
     * @Todo Store Data in Database
     * */
    void storeDataInDatabase(String status) {
        if (Functions.doubleTapCheck(mLastLongClick)) {
            return;
        }
        mLastLongClick = SystemClock.elapsedRealtime();

        if (status.equalsIgnoreCase("1")) {
            if (validateAllFormData()) {
                new Thread(() -> {
                    try {
                        //Check if phone_number+farmer_name+status==0 autosave entry already existins in local
                        List<FarmerEntity> farmers = FieldApp.appDatabase.farmerDao().getFarmersByFieldId(phone1.getText().toString().trim(), farmerName.getText().toString().trim(), "0");
                        if (!farmers.isEmpty()) {
                            //Delete auto saved entry
                            Log.v("field_id:", "field_id==" + farmers.get(0).field_id + " - " + status);
                            FieldApp.appDatabase.farmerDao().deleteTableByFieldId(farmers.get(0).field_id);
                            FieldApp.appDatabase.plotDao().deleteTableByFieldId(farmers.get(0).field_id);

                            //Add newly submitted entry
                            fieldID = farmers.get(0).field_id;
                            storeData(status, farmers.get(0).field_id);
                        } else {
                            storeData(status, "");
                            Log.v("field_id:", "field_id==" + fieldID + " - " + status);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();
            }
        } else {
            new Thread(() -> {
                try {
                    //Check if phone_number+farmer_name+status==0 autosave entry already existins in local
                    List<FarmerEntity> farmers = FieldApp.appDatabase.farmerDao().getFarmersByFieldId(phone1.getText().toString().trim(), farmerName.getText().toString().trim(), "0");
                    if (!farmers.isEmpty()) {
                        //Delete auto saved entry
                        Log.v("field_id:", "field_id==" + farmers.get(0).field_id + " - " + status);
                        FieldApp.appDatabase.farmerDao().deleteTableByFieldId(farmers.get(0).field_id);
                        FieldApp.appDatabase.plotDao().deleteTableByFieldId(farmers.get(0).field_id);

                        //Add newly submitted entry
                        fieldID = farmers.get(0).field_id;
                        storeData(status, farmers.get(0).field_id);
                    } else {
                        storeData(status, "");
                        Log.v("field_id:", "field_id==" + fieldID + " - " + status);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }

    void storeData(String status, String field_id) {
        new Thread(() -> {
            try {
                if (checkDatabaseStore()) {
                    if (TextUtils.isEmpty(field_id)) {
                        fieldID = Functions.generateSixDigitId();
                    }

                    FarmerEntity farmerEntity = new FarmerEntity();
                    farmerEntity.field_id = fieldID;
                    farmerEntity.state = "Karnataka";
                    farmerEntity.farmer_id = "";
                    farmerEntity.farmer_phone_number = tvSFarmerNumber.getText().toString().trim();

//                    farmerEntity.district = districtSpinner.getSelectedItem().toString();
//                    farmerEntity.taluka = talukaSpinner.getSelectedItem().toString();
//                    farmerEntity.gpName = gpSpinner.getSelectedItem().toString();
//                    farmerEntity.village = villageSpinner.getSelectedItem().toString();

                    farmerEntity.district = district;
                    farmerEntity.taluka = taluka;
                    farmerEntity.gpName = gpName;
                    farmerEntity.village = viName;

                    SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_District, "" + district);
                    SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Taluka, "" + taluka);
                    SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_GramP, "" + gpName);
                    SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Village, "" + viName);

                    farmerEntity.farmerName = farmerName.getText().toString().trim();
                    farmerEntity.phoneNumber = phone1.getText().toString().toString();
                    farmerEntity.phoneNumber2 = phone2.getText().toString();
                    farmerEntity.sampleRegisterNo = sampleRegister.getText().toString().trim();
                    farmerEntity.address = address.getText().toString();
                    farmerEntity.created = Functions.getCurrentDateTime();
                    farmerEntity.status = status;
                    farmerEntity.isSync = "0";
                    farmerEntity.isSync = "0";
                    farmerEntity.metadata = comFrom;
                    FieldApp.appDatabase.farmerDao().insert(farmerEntity);

                    for (int i = 0; i < plotDataList.size(); i++) {
                        PlotData plotData = plotDataList.get(i);
                        View plotView = plotData.plotView;

                        String plotId = "plot_" + (i + 1);
                        AutoCompleteTextView survey = plotView.findViewById(R.id.survey_no);
                        EditText plotName = plotView.findViewById(R.id.plot_name);
                        EditText remark = plotView.findViewById(R.id.remark);
                        EditText next_crop = plotView.findViewById(R.id.next_crop);
                        TextView tvPlotLat = plotView.findViewById(R.id.tvPlotLat);
                        TextView tvPlotLong = plotView.findViewById(R.id.tvPlotLong);

                        PlotEntity plotEntity = new PlotEntity();
                        plotEntity.field_id = fieldID;
                        plotEntity.surveyNo = survey.getText().toString().trim();
                        plotEntity.plotName = plotName.getText().toString().trim();
                        plotEntity.nextCrop = next_crop.getText().toString();
                        plotEntity.remark = remark.getText().toString();
                        plotEntity.cropDetails = getFilledCropDetails(plotData, plotId).toString();
                        plotEntity.captured_on = Functions.getCurrentDateTime();
                        plotEntity.status = status;
                        plotEntity.fieldGeoLatitude = tvPlotLat.getText().toString().trim();
                        plotEntity.fieldGeoLongitude = tvPlotLong.getText().toString().trim();
                        plotEntity.isSync = "0";
                        FieldApp.appDatabase.plotDao().insert(plotEntity);
                    }
                }

                if (status.equalsIgnoreCase("1")) {
                    setAllViewClear();
                    finish();
                }

                Intent intent = new Intent();
                intent.putExtra("MSG", "Y");
                intent.setAction(Constants.BROADCAST_RECEIVER.UPDATE_DATA);
                sendBroadcast(intent);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }


    JSONArray getFilledCropDetails(PlotData plotData, String plotId) {
        JSONArray cropArray = new JSONArray();
        try {
            for (int j = 0; j < plotData.cropViews.size(); j++) {
                View cropView = plotData.cropViews.get(j);
                String cropId = plotId + "_crop_" + (j + 1);

                EditText cropName = cropView.findViewById(R.id.crop_name);
                EditText sowing = cropView.findViewById(R.id.sowing);
                Spinner unitSpinner = cropView.findViewById(R.id.unit_spinner);
                Spinner durationSpinner = cropView.findViewById(R.id.duration_spinner);
                EditText fieldAcreage = cropView.findViewById(R.id.field_acreage);
                TextView tvFarmBountry = cropView.findViewById(R.id.tvFarmBountry);
                TextView tvFarmSize = cropView.findViewById(R.id.tvFarmSize);
                TextView tvFarmCreated = cropView.findViewById(R.id.tvFarmCreated);
                TextView tvFarmLat = cropView.findViewById(R.id.tvFarmLat);
                TextView tvFarmLong = cropView.findViewById(R.id.tvFarmLong);

                JSONObject cropJson = new JSONObject();
                cropJson.put("crop_id", cropId);
                cropJson.put("field_id", fieldID);
                cropJson.put("crop_name", cropName.getText().toString());
                cropJson.put("sowing_date", sowing.getText().toString());
                cropJson.put("field_acreage", fieldAcreage.getText().toString());
                cropJson.put("field_area_unit", unitSpinner.getSelectedItem().toString());
                cropJson.put("variety_duration", durationSpinner.getSelectedItem().toString());
                cropJson.put("field_boundaries", tvFarmBountry.getText().toString());
                cropJson.put("field_geo_latitude", tvFarmLat.getText().toString());
                cropJson.put("field_geo_longitude", tvFarmLong.getText().toString());
                cropJson.put("field_size", tvFarmSize.getText().toString());
                cropJson.put("Field_Created", tvFarmCreated.getText().toString());

                if (!TextUtils.isEmpty(cropName.getText().toString())) {
                    cropArray.put(cropJson);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cropArray;
    }

    void setNewPlotData() {
        try {
            llSurveyForm.setVisibility(View.VISIBLE);
            district = districtSpinner.getSelectedItem().toString().trim();
            taluka = talukaSpinner.getSelectedItem().toString().trim();
            gpName = gpSpinner.getSelectedItem().toString().trim();
            viName = villageSpinner.getSelectedItem().toString().trim();
            addNewPlot(true, "", "", "", "", "0.0", "0.0", "");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    boolean locationDetailValidation() {
//        if (districtSpinner.getSelectedItem() == null || TextUtils.isEmpty(districtSpinner.getSelectedItem().toString()) || districtSpinner.getSelectedItem().toString().equalsIgnoreCase(getString(R.string.str_select_district))) {
//            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_district));
//            return false;
//        }
//        if (talukaSpinner.getSelectedItem() == null || TextUtils.isEmpty(talukaSpinner.getSelectedItem().toString()) || talukaSpinner.getSelectedItem().toString().equalsIgnoreCase(getString(R.string.str_select_taluka))) {
//            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_taluka));
//            return false;
//        }
//        if (gpSpinner.getSelectedItem() == null || TextUtils.isEmpty(gpSpinner.getSelectedItem().toString()) || gpSpinner.getSelectedItem().toString().equalsIgnoreCase(getString(R.string.str_select_gram_panchayat))) {
//            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_gram_panchayat));
//            return false;
//        }
//        if (villageSpinner.getSelectedItem() == null || TextUtils.isEmpty(villageSpinner.getSelectedItem().toString()) || villageSpinner.getSelectedItem().toString().equalsIgnoreCase(getString(R.string.str_select_village))) {
//            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_village));
//            return false;
//        }
        if (TextUtils.isEmpty(district.toString().trim())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_district));
            return false;
        }
        if (TextUtils.isEmpty(taluka.toString().trim())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_taluka));
            return false;
        }
        if (TextUtils.isEmpty(gpName.toString().trim())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_gram_panchayat));
            return false;
        }
        if (TextUtils.isEmpty(viName.toString().trim())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_village));
            return false;
        }
        if (TextUtils.isEmpty(farmerName.getText().toString())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_farmer_name));
            return false;
        }
        if (TextUtils.isEmpty(phone1.getText().toString())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_primary_phone_number));
            return false;
        }
//        if (TextUtils.isEmpty(sampleRegister.getText().toString())) {
//            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_sampled_registration));
//            return false;
//        }
        return true;
    }

    boolean validateAllFormData() {
        Functions.hideKeyboard(AddFarmerActivity.this);
        for (int i = 0; i < plotDataList.size(); i++) {
            PlotData plotData = plotDataList.get(i);
            View plotView = plotData.plotView;

            // Plot fields
            AutoCompleteTextView etSurveyNo = plotView.findViewById(R.id.survey_no);
            EditText etPlotName = plotView.findViewById(R.id.plot_name);

            if (TextUtils.isEmpty(etSurveyNo.getText().toString().trim())) {
//                etSurveyNo.setError("Enter Survey No for Plot " + (i + 1));
                Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_survey_number));
                return false;
            }
            if (TextUtils.isEmpty(etPlotName.getText().toString().trim())) {
//                etPlotName.setError("Enter Plot Name for Plot " + (i + 1));
                Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_plot_name));
                return false;
            }

            // Crop validations
            for (int j = 0; j < plotData.cropViews.size(); j++) {
                View cropView = plotData.cropViews.get(j);

                EditText etCropName = cropView.findViewById(R.id.crop_name);
                EditText etSowingDate = cropView.findViewById(R.id.sowing);
                EditText etAcreage = cropView.findViewById(R.id.field_acreage);
                TextView tvBountry = cropView.findViewById(R.id.tvBountry);
                Spinner VSpinner = cropView.findViewById(R.id.duration_spinner);
                Spinner unitSpinner = cropView.findViewById(R.id.unit_spinner);
                TextView tvFarmBountry = cropView.findViewById(R.id.tvFarmBountry);

                if (!TextUtils.isEmpty(etCropName.getText().toString().trim())) {
                    if (checkCropName(etCropName.getText().toString().trim())) {
                        return true;
                    } else {
                        if (TextUtils.isEmpty(tvFarmBountry.getText().toString().trim())) {
                            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_mark_field_boundaries));
                            return false;
                        }
                    }
                } else {

                    if (TextUtils.isEmpty(etCropName.getText().toString().trim())) {
//                    etCropName.setError("Enter Crop Name for Plot " + (i + 1) + " Crop " + (j + 1));
                        Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_crop_name));
                        return false;
                    }

//                    if (VSpinner.getSelectedItem() == null || TextUtils.isEmpty(VSpinner.getSelectedItem().toString()) || VSpinner.getSelectedItem().toString().equalsIgnoreCase(getString(R.string.str_select_variety))) {
//                        Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_variety));
//                        return false;
//                    }
//
//                    if (TextUtils.isEmpty(etSowingDate.getText().toString().trim())) {
////                    etSowingDate.setError("Select Sowing Date for Plot " + (i + 1) + " Crop " + (j + 1));
//                        Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_sowing_date));
//                        return false;
//                    }
//
//                    if (TextUtils.isEmpty(etAcreage.getText().toString().trim())) {
////                    etAcreage.setError("Enter Acreage for Plot " + (i + 1) + " Crop " + (j + 1));
//                        Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_cultivated_area));
//                        return false;
//                    }
//
//                    if (unitSpinner.getSelectedItem() == null || TextUtils.isEmpty(unitSpinner.getSelectedItem().toString()) || unitSpinner.getSelectedItem().toString().equalsIgnoreCase(getString(R.string.str_select_area_unit))) {
//                        Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_select_area_unit));
//                        return false;
//                    }

                    if (TextUtils.isEmpty(tvFarmBountry.getText().toString().trim())) {
                        Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_mark_field_boundaries));
                        return false;
                    }
                }

            }
        }
        return true;
    }

    boolean checkCropName(String cropName) {
        boolean shouldSkip = false;
        try {
            String masterData = sharedPreferences.getString(Constants.SharedPreference_Master_DATA, "");
            if (!TextUtils.isEmpty(masterData)) {
                JSONObject data = new JSONObject(masterData);
                JSONArray skipArray = data.getJSONArray("crop_validation_skip");
                boolean exists = Arrays.asList(skipArray).contains(cropName);
                if (exists) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return shouldSkip;
    }


    void addNewPlot(boolean isNewPlot, String surveyNumber, String plotNames, String nextcrop, String remarkes,
                    String lat, String lang, String cropsDetails) {

        int index = plotDataList.size() + 1;

        // Add tab for this plot
        TextView tab = new TextView(this);
        tab.setText(getString(R.string.str_plot) + index);
        tab.setTextColor(getResources().getColor(R.color.green));
        tab.setTextSize(19f);
        tab.setGravity(Gravity.CENTER);
        tab.setPadding(22, 12, 22, 12);
//        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(222, LinearLayout.LayoutParams.WRAP_CONTENT);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 8, 8, 8);
        tab.setLayoutParams(params);
        tab.setBackgroundResource(R.drawable.edittext_rect);
        plotTabs.addView(tab);

        // Inflate plot layout
        View plotView = LayoutInflater.from(this).inflate(R.layout.plot_field, null, false);

        PlotData plotData = new PlotData(plotView);
        plotDataList.add(plotData);

        int finalIndex = index - 1;
        selectedPlotIndex = finalIndex;
        tab.setOnClickListener(v -> showPlot(finalIndex));

        // Setup plot view details
        LinearLayout llPlotTextView = plotView.findViewById(R.id.llPlotTextView);
        llPlotTextView.setVisibility(View.VISIBLE);
        LinearLayout llPlotEdit = plotView.findViewById(R.id.llPlotEdit);
        llPlotEdit.setVisibility(View.GONE);

        TextView tvSurveyNo = plotView.findViewById(R.id.tvSurveyNo);
        tvSurveyNo.setText(getString(R.string.str_survey_number) + ": " + surveyNumber);
        TextView tvPlotName = plotView.findViewById(R.id.tvPlotName);
        tvPlotName.setText(getString(R.string.str_plot_name) + ": " + plotNames);

        AutoCompleteTextView searchSurveyNumber = plotView.findViewById(R.id.survey_no);
        if (!TextUtils.isEmpty(surveyNumber)) {
            searchSurveyNumber.setText(surveyNumber);
            searchSurveyNumber.post(() -> {
                searchSurveyNumber.setText(surveyNumber);
                searchSurveyNumber.setSelection(surveyNumber.length());
            });
            searchSurveyNumber.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    searchSurveyNumber.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                    searchSurveyNumber.setText(surveyNumber);
                    searchSurveyNumber.setSelection(surveyNumber.length());
//                    searchSurveyNumber.requestFocus();
//                    searchSurveyNumber.showDropDown();
                }
            });
        }

        setupSearchSurveyAutoComplete(searchSurveyNumber);

        tvSurveyNo.setOnClickListener(v -> {
            llPlotTextView.setVisibility(View.GONE);
            llPlotEdit.setVisibility(View.VISIBLE);

            searchSurveyNumber.setText(surveyNumber);
            searchSurveyNumber.setSelection(surveyNumber.length());
//            searchSurveyNumber.requestFocus();
//            searchSurveyNumber.post(searchSurveyNumber::showDropDown);
            setupSearchSurveyAutoComplete(searchSurveyNumber);

            showPlot(finalIndex); // select tab if needed
        });

        if (TextUtils.isEmpty(surveyNumber) || TextUtils.isEmpty(plotNames)) {
            llPlotTextView.setVisibility(View.GONE);
            llPlotEdit.setVisibility(View.VISIBLE);
        }

        ((EditText) plotView.findViewById(R.id.plot_name)).setText(plotNames);
        ((EditText) plotView.findViewById(R.id.next_crop)).setText(nextcrop);
        ((EditText) plotView.findViewById(R.id.remark)).setText(remarkes);

        try {
            String masterData = sharedPreferences.getString(Constants.SharedPreference_Master_DATA, "");
            if (!TextUtils.isEmpty(masterData)) {
                JSONObject data = new JSONObject(masterData);
                JSONObject additional = data.getJSONObject("additional_question");
                if (!TextUtils.isEmpty(additional.toString())) {
                    String en = additional.getJSONObject("en").getString("next_season");
                    String hi = additional.getJSONObject("hi").getString("next_season");

                    String text = additional.getJSONObject(FieldApp.getDefaultLanguage()).getString("next_season");
                    TextView tvNextSeasonText = plotView.findViewById(R.id.tvNextSeasonText);
                    tvNextSeasonText.setText("" + text);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        TextView tvPlotLat = plotView.findViewById(R.id.tvPlotLat);
        tvPlotLat.setText(lat);
        TextView tvPlotLong = plotView.findViewById(R.id.tvPlotLong);
        tvPlotLong.setText(lang);

//        plotView.findViewById(R.id.ivPlotDelete).setOnClickListener(v -> {
//            deleteCurrentPlot();
//        });

        // Setup crop containers specific to this plot
        plotData.cropTabs = plotView.findViewById(R.id.cropTab);
        plotData.cropContainer = plotView.findViewById(R.id.cropContainer);

        TextView tvAddMoreCrop = plotView.findViewById(R.id.tvAddMoreCrop);
        tvAddMoreCrop.setOnClickListener(view -> {
            if (validateAllFormData()) {
                addCropRow(plotData, null);
            }
        });

        if (!TextUtils.isEmpty(cropsDetails)) {
            try {
                JSONArray cropArray = new JSONArray(cropsDetails);
                if (cropArray != null && cropArray.length() > 0) {
                    for (int i = 0; i < cropArray.length(); i++) {
                        JSONObject cropObj = cropArray.getJSONObject(i);
                        addCropRow(plotData, cropObj);
                    }
                } else {
                    addCropRow(plotData, null);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            addCropRow(plotData, null);
        }

        if (isNewPlot) {
            showPlot(finalIndex);
        } else {
            showPlot(0);
        }
    }

    void setupSearchSurveyAutoComplete(AutoCompleteTextView searchSurveyNumber) {
        try {
            Map<String, Map<String, Farmer>> landRecordData = getLandRecordData();
            if (landRecordData == null) return;

            List<LandRecordItem> allItems = new ArrayList<>();
            for (String surveyKey : landRecordData.keySet()) {
                Map<String, Farmer> farmers = landRecordData.get(surveyKey);
                if (farmers != null && !farmers.isEmpty()) {
                    Farmer farmer = farmers.get(farmers.keySet().iterator().next());
                    String farmerName = farmer.personalDetail.farmerName;
                    allItems.add(new LandRecordItem(surveyKey, farmerName));
                }
            }

            List<LandRecordItem> filteredItems = new ArrayList<>(allItems);
            ArrayAdapter<LandRecordItem> landRecordItemArrayAdapter = new ArrayAdapter<>(this, R.layout.spinner_custom_item_list, filteredItems);
            searchSurveyNumber.setAdapter(landRecordItemArrayAdapter);
            searchSurveyNumber.setThreshold(1);
            searchSurveyNumber.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    String selectedValue = parent.getItemAtPosition(position).toString();
                    searchSurveyNumber.setText(selectedValue);
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    // Optional: Clear EditText or do nothing
                }
            });

            searchSurveyNumber.addTextChangedListener(new TextWatcher() {
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String query = s.toString().trim().toLowerCase();

                    List<LandRecordItem> filtered = new ArrayList<>();
                    for (LandRecordItem item : allItems) {
                        if (item.surveyKey.toLowerCase().contains(query)) {
                            filtered.add(item);
                        }
                    }

                    landRecordItemArrayAdapter.clear();
                    landRecordItemArrayAdapter.addAll(filtered);
                    landRecordItemArrayAdapter.notifyDataSetChanged();

                    searchSurveyNumber.post(() -> {
                        if (!filtered.isEmpty()) {
                            searchSurveyNumber.showDropDown();
                        }
                    });
                }

                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    Map<String, Map<String, Farmer>> getLandRecordData() {
        String landRecordData = "";
        Type type = new TypeToken<Map<String, Map<String, Farmer>>>() {
        }.getType();
//        SurveyDataEntity surveyData = getSurveyData();
//        if (surveyData != null) {
//            landRecordData = surveyData.land_recordData;
//        }

        String FileName = gpName.toString().trim().toLowerCase() + "_" + viName.toString().trim().toLowerCase();
        landRecordData = sharedPreferences.getString(FileName, "");
//        Log.e("landRecordData= ", FileName + " =  " + landRecordData);
        return new Gson().fromJson(landRecordData, type);
    }


    void showPlot(int index) {
        PlotData plotData = plotDataList.get(index);
        plotContainer.removeAllViews();
        plotContainer.addView(plotData.plotView);

        // Highlight tab
        for (int i = 0; i < plotTabs.getChildCount(); i++) {
            TextView tab = (TextView) plotTabs.getChildAt(i);
            if (i == index) {
                tab.setBackgroundResource(R.drawable.rounded_green_border);
                tab.setTextColor(getResources().getColor(R.color.white));
            } else {
                tab.setBackgroundResource(R.drawable.edittext_rect);
                tab.setTextColor(getResources().getColor(R.color.green));
            }
        }

        showCrop(plotData, plotData.selectedCropIndex);
        selectedPlotIndex = index;

        PlotData plotDatas = plotDataList.get(selectedPlotIndex);
        AutoCompleteTextView searchSurveyNumber = plotDatas.plotView.findViewById(R.id.survey_no);
        setupSearchSurveyAutoComplete(searchSurveyNumber);
    }

    void deleteCurrentPlot() {
        // Remove tab and view
        plotTabs.removeView(plotTabList.get(selectedPlotIndex));
        plotTabList.remove(selectedPlotIndex);

// Remove from plot data
        plotDataList.remove(selectedPlotIndex);

// Rebuild the plotViews list
        plotViews.clear();
        for (PlotData pd : plotDataList) {
            plotViews.add(pd.plotView);
        }

// Re-index tabs
        for (int i = 0; i < plotTabList.size(); i++) {
            TextView tab = plotTabList.get(i);
            tab.setText(getString(R.string.str_plot) + (i + 1));
            int finalI = i;
            tab.setOnClickListener(v -> showPlot(finalI));
        }

// Show the previous or first plot if available
        int newIndex = Math.max(0, selectedPlotIndex - 1);
        if (plotDataList.size() > 0) {
            showPlot(newIndex);
        } else {
            plotContainer.removeAllViews(); // Nothing to show
        }
    }

    void addCropRow(PlotData plotData, JSONObject cropData) {
        int index = plotData.cropViews.size() + 1;

        TextView tab = new TextView(this);
        tab.setText(getString(R.string.str_crop) + index);
        tab.setTextColor(getResources().getColor(R.color.white));
        tab.setTextSize(19f);
        tab.setGravity(Gravity.CENTER);
        tab.setPadding(22, 12, 22, 12);
//        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(222, LinearLayout.LayoutParams.WRAP_CONTENT);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 8, 8, 8);
        tab.setLayoutParams(params);
        tab.setBackgroundResource(R.drawable.rounded_green_border);

        int finalIndex = index - 1;
        selectedCropIndex = finalIndex;
        tab.setOnClickListener(v -> showCrop(plotData, finalIndex));

        plotData.cropTabs.addView(tab);
        plotData.cropTabList.add(tab);

        View cropView = LayoutInflater.from(this).inflate(R.layout.crop_field, null, false);
//        cropView.setLayoutParams(new LinearLayout.LayoutParams(888, LinearLayout.LayoutParams.WRAP_CONTENT));
        cropView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        plotData.cropViews.add(cropView);
        plotData.cropContainer.addView(cropView);

        EditText crop_name = cropView.findViewById(R.id.crop_name);
        EditText sowing = cropView.findViewById(R.id.sowing);
        EditText field_acreage = cropView.findViewById(R.id.field_acreage);

        TextView tvFarmBountry = cropView.findViewById(R.id.tvFarmBountry);
        TextView tvFarmSize = cropView.findViewById(R.id.tvFarmSize);
        TextView tvFarmCreated = cropView.findViewById(R.id.tvFarmCreated);
        TextView tvBountry = cropView.findViewById(R.id.tvBountry);

        if (cropData != null && cropData.length() > 0) {
            crop_name.setText(cropData.optString("crop_name"));
            sowing.setText(cropData.optString("sowing_date"));
            field_acreage.setText(cropData.optString("field_acreage"));
            setAreaUnitSpinner(cropView.findViewById(R.id.unit_spinner), cropData.optString("field_area_unit"));
            setVarietySpinner(cropView.findViewById(R.id.duration_spinner), cropData.optString("variety_duration"));

//            Log.e("data", "data: " + cropData.optString("field_boundaries"));
            try {
                if (!TextUtils.isEmpty(cropData.optString("field_boundaries"))) {
                    tvFarmBountry.setText("" + cropData.optString("field_boundaries"));

                    JSONArray jsonArray = new JSONArray(cropData.optString("field_boundaries"));
                    tvBountry.setText(getString(R.string.str_saved) + "" + jsonArray.length() + " " + getString(R.string.str_point));
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
            tvFarmSize.setText(cropData.optString("field_size"));
            tvFarmCreated.setText(cropData.optString("Field_Created"));

        } else {
            crop_name.setText("");
            sowing.setText("");
            field_acreage.setText("");
            setAreaUnitSpinner(cropView.findViewById(R.id.unit_spinner), "");
            setVarietySpinner(cropView.findViewById(R.id.duration_spinner), "");

            tvFarmBountry.setText("");
            tvFarmSize.setText("");
            tvFarmCreated.setText("");

            tvBountry.setText(getResources().getText(R.string.str_pending));
        }

        sowing.setOnClickListener(v -> openSowingDate(sowing));

        cropView.findViewById(R.id.llBountry).setOnClickListener(v -> {
            checkLocationPermission(tvFarmBountry.getText().toString());
        });

        cropView.findViewById(R.id.ivCropDelete).setOnClickListener(v -> {
            deleteCurrentCrop(plotData, finalIndex);
        });

        showCrop(plotData, finalIndex);
    }

    void showCrop(PlotData plotData, int index) {
        selectedCropIndex = index;
        plotData.selectedCropIndex = index;
        plotData.cropContainer.removeAllViews();
        plotData.cropContainer.addView(plotData.cropViews.get(index));

        for (int i = 0; i < plotData.cropTabList.size(); i++) {
            TextView tab = plotData.cropTabList.get(i);
            if (i == index) {
                tab.setBackgroundResource(R.drawable.rounded_green_border);
                tab.setTextColor(getResources().getColor(R.color.white));
            } else {
                tab.setBackgroundResource(R.drawable.edittext_rect);
                tab.setTextColor(getResources().getColor(R.color.green));
            }
        }
    }

    void deleteCurrentCrop(PlotData plotData, int cropIndex) {
        plotData.cropContainer.removeView(plotData.cropViews.get(cropIndex));
        plotData.cropTabs.removeView(plotData.cropTabList.get(cropIndex));

        plotData.cropViews.remove(cropIndex);
        plotData.cropTabList.remove(cropIndex);

        for (int i = 0; i < plotData.cropTabList.size(); i++) {
            int finalI = i;
            plotData.cropTabList.get(i).setText(getString(R.string.str_crop) + (i + 1));
            plotData.cropTabList.get(i).setOnClickListener(v -> showCrop(plotData, finalI));
        }

        int newIndex = Math.max(0, cropIndex - 1);
        showCrop(plotData, newIndex);
    }

    ActivityResultLauncher<Intent> mapDrawLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() == RESULT_OK) {
            Intent data = result.getData();
            if (data != null) {
                try {
                    boundaryJson = data.getStringExtra("boundary_json");
                    field_geo_latitude = data.getStringExtra("field_geo_latitude");
                    field_geo_longitude = data.getStringExtra("field_geo_longitude");
                    field_size = data.getStringExtra("field_size");
                    field_created = data.getStringExtra("field_created");
                    String plot_id = data.getStringExtra("plot_id");
                    String crop_id = data.getStringExtra("crop_id");

//                            Log.e("boundaryJson: ", "" + boundaryJson);
                    PlotData plotData = plotDataList.get(Integer.parseInt(plot_id));

                    ((TextView) plotData.plotView.findViewById(R.id.tvPlotLat)).setText(field_geo_latitude);
                    ((TextView) plotData.plotView.findViewById(R.id.tvPlotLong)).setText(field_geo_longitude);

                    View cropView = plotData.cropViews.get(Integer.parseInt(crop_id));

                    JSONArray jsonArray = new JSONArray(boundaryJson);
                    ((TextView) cropView.findViewById(R.id.tvFarmBountry)).setText(boundaryJson);
                    ((TextView) cropView.findViewById(R.id.tvBountry)).setTextColor(getResources().getColor(R.color.green));
                    ((TextView) cropView.findViewById(R.id.tvBountry)).setText(getString(R.string.str_saved) + "" + jsonArray.length() + " " + getString(R.string.str_point));
                    ((TextView) cropView.findViewById(R.id.tvFarmSize)).setText(field_size);
                    ((TextView) cropView.findViewById(R.id.tvFarmCreated)).setText(field_created);

                    ((TextView) cropView.findViewById(R.id.tvFarmLat)).setText(field_geo_latitude);
                    ((TextView) cropView.findViewById(R.id.tvFarmLong)).setText(field_geo_longitude);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    });

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1001 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            checkLocationPermission("");
        }
    }

    void checkLocationPermission(String tvFarmBountry) {
        try {
            if (ContextCompat.checkSelfPermission(AddFarmerActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(AddFarmerActivity.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            } else {
                LocationRequest locationRequest = LocationRequest.create().setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY).setInterval(10000).setFastestInterval(5000);
                LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);
                SettingsClient client = LocationServices.getSettingsClient(AddFarmerActivity.this);
                client.checkLocationSettings(builder.build()).addOnSuccessListener(locationSettingsResponse -> {

                    Intent intent = new Intent(AddFarmerActivity.this, FieldMapDrawActivity.class);
                    intent.putExtra("boundaryJson", tvFarmBountry);
                    intent.putExtra("plot_id", "" + selectedPlotIndex);
                    intent.putExtra("crop_id", "" + selectedCropIndex);
                    SurveyDataEntity surveyData = getSurveyData();
                    if (surveyData != null) {
                        intent.putExtra("geoJsonFileName", "" + surveyData.survey_geojson);
                    } else {
                        intent.putExtra("geoJsonFileName", "");
                    }
                    mapDrawLauncher.launch(intent);

                }).addOnFailureListener(e -> {
                    Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_no_location));
                    if (ContextCompat.checkSelfPermission(AddFarmerActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(AddFarmerActivity.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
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
        if (requestCode == 101 && resultCode == RESULT_OK) {
            boundaryJson = data.getStringExtra("boundary_json");
            field_geo_latitude = data.getStringExtra("field_geo_latitude");
            field_geo_longitude = data.getStringExtra("field_geo_longitude");
            field_size = data.getStringExtra("field_size");
            field_created = data.getStringExtra("field_created");
            String plot_id = data.getStringExtra("plot_id");
            String crop_id = data.getStringExtra("crop_id");
//            Log.e("boundaryJson: ", "" + boundaryJson);
            try {
                PlotData plotData = plotDataList.get(Integer.parseInt(plot_id));
                ((TextView) plotData.plotView.findViewById(R.id.tvPlotLat)).setText(field_geo_latitude);
                ((TextView) plotData.plotView.findViewById(R.id.tvPlotLong)).setText(field_geo_longitude);

                View cropView = plotData.cropViews.get(Integer.parseInt(crop_id));

                JSONArray jsonArray = new JSONArray(boundaryJson);
                ((TextView) cropView.findViewById(R.id.tvFarmBountry)).setText(boundaryJson);
                ((TextView) cropView.findViewById(R.id.tvBountry)).setTextColor(getResources().getColor(R.color.green));
                ((TextView) cropView.findViewById(R.id.tvBountry)).setText(getString(R.string.str_saved) + "" + jsonArray.length() + " " + getString(R.string.str_point));
                ((TextView) cropView.findViewById(R.id.tvFarmSize)).setText(field_size);
                ((TextView) cropView.findViewById(R.id.tvFarmCreated)).setText(field_created);

                ((TextView) cropView.findViewById(R.id.tvFarmLat)).setText(field_geo_latitude);
                ((TextView) cropView.findViewById(R.id.tvFarmLong)).setText(field_geo_longitude);

            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
    }


    void setLocationDataLast() {
        try {
            String spinnerD = sharedPreferences.getString(Constants.SharedPreference_District, "");
            String spinnerT = sharedPreferences.getString(Constants.SharedPreference_Taluka, "");
            String spinnerG = sharedPreferences.getString(Constants.SharedPreference_GramP, "");
            String spinnerV = sharedPreferences.getString(Constants.SharedPreference_Village, "");
            if (!TextUtils.isEmpty(spinnerD) && !TextUtils.isEmpty(spinnerV)) {
                setLocationData(spinnerD, spinnerT, spinnerG, spinnerV);
            } else {
                String masterData = sharedPreferences.getString(Constants.SharedPreference_Master_DATA, "");
                if (!TextUtils.isEmpty(masterData)) {
                    JSONObject data = new JSONObject(masterData);
                    LocationDetail locationDetail = new Gson().fromJson(data.getJSONObject("location_detail").toString(), LocationDetail.class);
                    setLocationData(locationDetail.getDistrict(), locationDetail.getTaluka(), locationDetail.getGram_panchayat(), locationDetail.getVillage());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    Map<String, JSONObject> districtMap = new HashMap<>();
    Map<String, JSONObject> talukaMap = new HashMap<>();
    Map<String, JSONArray> gpMap = new HashMap<>();

    void setLocationData(String districtValue, String talukaValue, String gramPValue, String villageValue) {
        try {
//            String jsonStr = Functions.loadJSONFromAsset(this, Constants.ASSETS_PARTNER_MASTER_LOCATION);

            JSONObject jsonObject = new JSONObject(sharedPreferences.getString(Constants.SharedPreference_Master_DATA, ""));
            JSONObject masterLocation = jsonObject.getJSONObject("master_location");
//            JSONObject karnatakaJson = new JSONObject(masterLocation.toString()).getJSONObject(Constants.Karnataka);
            JSONObject karnatakaJson = masterLocation.getJSONObject(Constants.Karnataka);
            setSpinnerHint();

            List<String> districtList = new ArrayList<>();
            districtList.add(getString(R.string.str_select_district));
            Iterator<String> districtKeys = karnatakaJson.keys();
            while (districtKeys.hasNext()) {
                String district = districtKeys.next();
                districtList.add(district);
                districtMap.put(district, karnatakaJson.getJSONObject(district));
            }

            setCustomSpinnerData(districtSpinner, districtList, districtValue);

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
                            talukaList.add(taluka);
                            talukaMap.put(taluka, talukasJson.getJSONObject(taluka));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    setCustomSpinnerData(talukaSpinner, talukaList, talukaValue);
                }

                public void onNothingSelected(AdapterView<?> parent) {
                }
            });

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
                            gpList.add(gp);
                            gpMap.put(gp, gpJson.getJSONArray(gp));
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    setCustomSpinnerData(gpSpinner, gpList, gramPValue);
                }

                public void onNothingSelected(AdapterView<?> parent) {
                }
            });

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
                        villageList.add(village);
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
                    district = districtSpinner.getSelectedItem().toString().trim();
                    taluka = talukaSpinner.getSelectedItem().toString().trim();
                    gpName = gpSpinner.getSelectedItem().toString().trim();
                    viName = villageSpinner.getSelectedItem().toString().trim();

                    PlotData plotData = plotDataList.get(0);
                    AutoCompleteTextView searchSurveyNumber = plotData.plotView.findViewById(R.id.survey_no);
                    setupSearchSurveyAutoComplete(searchSurveyNumber);
                }

                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void setSpinnerHint() {
        try {
            List<String> stringList = new ArrayList<>();
            stringList.add(getString(R.string.str_select_district));
            setCustomSpinnerData(districtSpinner, stringList, "");

            stringList = new ArrayList<>();
            stringList.add(getString(R.string.str_select_taluka));
            setCustomSpinnerData(talukaSpinner, stringList, "");

            stringList = new ArrayList<>();
            stringList.add(getString(R.string.str_select_gram_panchayat));
            setCustomSpinnerData(gpSpinner, stringList, "");

            stringList = new ArrayList<>();
            stringList.add(getString(R.string.str_select_village));
            setCustomSpinnerData(villageSpinner, stringList, "");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void setCustomSpinnerData(Spinner spinner, List<String> stringList, String valueData) {
        try {
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(AddFarmerActivity.this, android.R.layout.simple_spinner_item, stringList) {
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

    void setAreaUnitSpinner(Spinner unitSpinner, String unit) {
        try {
            String masterData = sharedPreferences.getString(Constants.SharedPreference_Master_DATA, "");
            if (!TextUtils.isEmpty(masterData)) {
                JSONObject data = new JSONObject(masterData);

                JSONArray unitNamesArray = data.getJSONArray("field_size_unit");
                List<String> unitNameList = new ArrayList<>();
                unitNameList.add(getString(R.string.str_select_area_unit));
                for (int i = 0; i < unitNamesArray.length(); i++) {
                    unitNameList.add(unitNamesArray.getString(i));
                }
                setCustomSpinnerData(unitSpinner, unitNameList, unit);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void setVarietySpinner(Spinner durationSpinner, String varietyDuration) {
        try {
            String masterData = sharedPreferences.getString(Constants.SharedPreference_Master_DATA, "");
            if (!TextUtils.isEmpty(masterData)) {
                JSONObject data = new JSONObject(masterData);

//                JSONArray cropNamesArray = data.getJSONArray("crop_name");
//                List<String> cropNameList = new ArrayList<>();
//                cropNameList.add(getString(R.string.str_select_crop));
//                for (int i = 0; i < cropNamesArray.length(); i++) {
//                    cropNameList.add(cropNamesArray.getString(i));
//                }
//                setCustomSpinnerData(cropSpinner, cropNameList, cropName);

                JSONObject durationJson = data.getJSONObject("crop_variety_duration");
                List<String> durationList = new ArrayList<>();
                durationList.add(getString(R.string.str_select_variety));
                Iterator<String> durationKeys = durationJson.keys();
                while (durationKeys.hasNext()) {
                    String key = durationKeys.next();
                    durationList.add(durationJson.getString(key));
                }
                setCustomSpinnerData(durationSpinner, durationList, varietyDuration);
//                durationSpinner.setAdapter(new SpinnerArrayAdapter(this, R.layout.spinner_item_list, durationList));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    void openSowingDate(EditText sowing) {
        Dialog sheetView = new Dialog(this, R.style.BottomDialogTheme);
        sheetView.setContentView(R.layout.sowing_date_dialog);
        Window window = sheetView.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.getDecorView().getWindowInsetsController().hide(WindowInsets.Type.navigationBars());
        }

        DatePicker datePicker = sheetView.findViewById(R.id.datePicker);
        datePicker.setOnDateChangedListener((view, year, monthOfYear, dayOfMonth) -> {
            cropday = dayOfMonth;
            cropmonth = monthOfYear; // Note: 0-based index for month
            cropyear = year;
            String selectedDate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year;
        });

        ImageView imgClose = sheetView.findViewById(R.id.imgClose);
        imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sheetView.dismiss();
            }
        });

        AppCompatTextView txtEnter = sheetView.findViewById(R.id.txtEnter);
        txtEnter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (cropday == 0) {
//                    Toast.makeText(AddFarmerActivity.this, getResources().getString(R.string.str_date_darj_kare), Toast.LENGTH_SHORT).show();
                } else {
                    Calendar c = Calendar.getInstance(Locale.US);
                    c.set(Calendar.DAY_OF_MONTH, cropday);
                    c.set(Calendar.MONTH, cropmonth);
                    c.set(Calendar.YEAR, cropyear);

                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                    String formattedDate = simpleDateFormat.format(c.getTime());
                    sowing.setText(formattedDate.toString().trim());

                    sheetView.dismiss();
                }
            }
        });

        sheetView.show();
    }

}