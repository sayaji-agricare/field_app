package com.fieldapp.training;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.ui.FieldMapDrawActivity;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.SettingsClient;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class PageCropFragment extends Fragment {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;
    long mLastLongClick = 0;

    TextView tvAddMoreCrop;

    String boundaryJson = "", field_geo_latitude, field_geo_longitude, field_size, field_created;

    int selectedPlotIndex = 0, selectedCropIndex = 0, cropday = 0, cropmonth, cropyear;

    List<PlotData> plotDataList = new ArrayList<>();
    LinearLayout cropTab, cropContainer;

    class PlotData {
        View plotView;
        List<View> cropViews = new ArrayList<>();

        PlotData(View plotView) {
            this.plotView = plotView;
        }
    }

    public PageCropFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.page_crop_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        sharedPreferences = getActivity().getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(getActivity());

        tvAddMoreCrop = v.findViewById(R.id.tvAddMoreCrop);
        cropTab = v.findViewById(R.id.cropTab);
        cropContainer = v.findViewById(R.id.cropContainer);

        tvAddMoreCrop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addCropRow(null);
            }
        });

        addCropRow(null);

        ImageView ivSpeaker = v.findViewById(R.id.ivSpeaker);
        ivSpeaker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(getResources().getString(R.string.you_will_be_filling_in_crop_details_like_crop_name_variety_sowing_date_and_cultivated_area_either_single_or_multiple_crops_based_on_plots), ivSpeaker);
            }
        });
    }


    void addCropRow(JSONObject cropData) {
        int index = plotDataList.size() + 1;

        TextView tab = new TextView(getContext());
        tab.setText(getString(R.string.str_crop) + index);
        tab.setTextColor(getResources().getColor(R.color.white));
        tab.setTextSize(19f);
        tab.setGravity(Gravity.CENTER);
        tab.setPadding(22, 12, 22, 12);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 8, 8, 8);
        tab.setLayoutParams(params);
        tab.setBackgroundResource(R.drawable.rounded_green_border);
        cropTab.addView(tab);

        View cropView = LayoutInflater.from(getActivity()).inflate(R.layout.training_crop_field, null, false);
        cropView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        PlotData plotData = new PlotData(cropView);
        plotDataList.add(plotData);

        int finalIndex = index - 1;
        selectedCropIndex = finalIndex;
        tab.setOnClickListener(v -> showCrop(finalIndex));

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
//            deleteCurrentCrop(finalIndex);
        });

        ImageView ivCVoice = cropView.findViewById(R.id.ivCVoice);
        TextView tvCVoice = cropView.findViewById(R.id.tvCVoice);
        LinearLayout llCHintView = cropView.findViewById(R.id.llCHintView);
        llCHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvCVoice.getText().toString().trim(), ivCVoice);
            }
        });
        crop_name.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                llCHintView.setVisibility(VISIBLE);
            } else {
                llCHintView.setVisibility(GONE);
            }
        });

        LinearLayout llVDHintView = cropView.findViewById(R.id.llVDHintView);
        ImageView ivVDVoice = cropView.findViewById(R.id.ivVDVoice);
        TextView tvVDVoice = cropView.findViewById(R.id.tvVDVoice);
        llVDHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvVDVoice.getText().toString().trim(), ivVDVoice);
            }
        });

        cropView.findViewById(R.id.duration_spinner).setFocusable(true);
        cropView.findViewById(R.id.duration_spinner).setFocusableInTouchMode(true);
        cropView.findViewById(R.id.duration_spinner).setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                llVDHintView.setVisibility(VISIBLE);
            } else {
                llVDHintView.setVisibility(GONE);
            }
        });

        ImageView ivSDVoice = cropView.findViewById(R.id.ivSDVoice);
        TextView tvSDVoice = cropView.findViewById(R.id.tvSDVoice);
        LinearLayout llSDHintView = cropView.findViewById(R.id.llSDHintView);
        llSDHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvSDVoice.getText().toString().trim(), ivSDVoice);
            }
        });
        sowing.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                llSDHintView.setVisibility(VISIBLE);
            } else {
                llSDHintView.setVisibility(GONE);
            }
        });

        ImageView ivCAVoice = cropView.findViewById(R.id.ivCAVoice);
        TextView tvCAVoice = cropView.findViewById(R.id.tvCAVoice);
        LinearLayout llCAHintView = cropView.findViewById(R.id.llCAHintView);
        llCAHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvCAVoice.getText().toString().trim(), ivCAVoice);
            }
        });
        field_acreage.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                llCAHintView.setVisibility(VISIBLE);
            } else {
                llCAHintView.setVisibility(GONE);
            }
        });

        ImageView ivAUVoice = cropView.findViewById(R.id.ivAUVoice);
        TextView tvAUVoice = cropView.findViewById(R.id.tvAUVoice);
        LinearLayout llAUHintView = cropView.findViewById(R.id.llAUHintView);
        llAUHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvAUVoice.getText().toString().trim(), ivAUVoice);
            }
        });
        cropView.findViewById(R.id.unit_spinner).setFocusable(true);
        cropView.findViewById(R.id.unit_spinner).setFocusableInTouchMode(true);
        cropView.findViewById(R.id.unit_spinner).setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                llAUHintView.setVisibility(VISIBLE);
            } else {
                llAUHintView.setVisibility(GONE);
            }
        });


        ImageView ivFBVoice = cropView.findViewById(R.id.ivFBVoice);
        TextView tvFBVoice = cropView.findViewById(R.id.tvFBVoice);
        LinearLayout llFBHintView = cropView.findViewById(R.id.llFBHintView);
        llFBHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvFBVoice.getText().toString().trim(), ivFBVoice);
            }
        });

        ImageView ivRVoice = cropView.findViewById(R.id.ivRVoice);
        TextView tvRVoice = cropView.findViewById(R.id.tvRVoice);
        LinearLayout llRHintView = cropView.findViewById(R.id.llRHintView);
        llRHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvRVoice.getText().toString().trim(), ivRVoice);
            }
        });
        cropView.findViewById(R.id.remark).setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                llRHintView.setVisibility(VISIBLE);
            } else {
                llRHintView.setVisibility(GONE);
            }
        });

        showCrop(finalIndex);
    }

    void showCrop(int index) {
        PlotData plotData = plotDataList.get(index);
        cropContainer.removeAllViews();
        cropContainer.addView(plotData.plotView);

        selectedCropIndex = index;

        for (int i = 0; i < cropTab.getChildCount(); i++) {
            TextView tab = (TextView) cropTab.getChildAt(i);
            if (i == index) {
                tab.setBackgroundResource(R.drawable.rounded_green_border);
                tab.setTextColor(getResources().getColor(R.color.white));
            } else {
                tab.setBackgroundResource(R.drawable.edittext_rect);
                tab.setTextColor(getResources().getColor(R.color.green));
            }
        }
    }

    ActivityResultLauncher<Intent> mapDrawLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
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
    });

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 1001 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            checkLocationPermission("");
        }
    }

    void checkLocationPermission(String tvFarmBountry) {
        try {
            if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            } else {
                LocationRequest locationRequest = LocationRequest.create().setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY).setInterval(10000).setFastestInterval(5000);
                LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);
                SettingsClient client = LocationServices.getSettingsClient(getActivity());
                client.checkLocationSettings(builder.build()).addOnSuccessListener(locationSettingsResponse -> {

                    Intent intent = new Intent(getActivity(), FieldMapDrawActivity.class);
                    intent.putExtra("boundaryJson", tvFarmBountry);
                    intent.putExtra("plot_id", "" + selectedPlotIndex);
                    intent.putExtra("crop_id", "" + selectedCropIndex);
//                    SurveyDataEntity surveyData = getSurveyData();
//                    if (surveyData != null) {
//                        intent.putExtra("geoJsonFileName", "" + surveyData.survey_geojson);
//                    } else {
                    intent.putExtra("geoJsonFileName", "");
//                    }
                    mapDrawLauncher.launch(intent);

                }).addOnFailureListener(e -> {
                    if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    void setCustomSpinnerData(Spinner spinner, List<String> stringList, String valueData) {
        try {
            ArrayAdapter<String> adapter = new ArrayAdapter<String>(getActivity(), android.R.layout.simple_spinner_item, stringList) {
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
        Dialog sheetView = new Dialog(getActivity(), R.style.BottomDialogTheme);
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
//                    Toast.makeText(getActivity(), getResources().getString(R.string.str_date_darj_kare), Toast.LENGTH_SHORT).show();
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
