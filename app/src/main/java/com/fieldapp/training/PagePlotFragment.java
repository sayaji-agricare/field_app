package com.fieldapp.training;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fieldapp.FieldApp;
import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.data.LandRecordItem;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.farmerData.Farmer;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;

import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PagePlotFragment extends Fragment {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;
    long mLastLongClick = 0;

    TextView btnAddPlot;

    FrameLayout plotContainer;
    List<View> plotViews = new ArrayList<>();
    List<TextView> plotTabList = new ArrayList<>();

    int selectedPlotIndex = 0;

    // Replace these global variables with a list of PlotData
    List<PlotData> plotDataList = new ArrayList<>();
    LinearLayout plotTabs;

    // Helper class to hold data per plot
    class PlotData {
        View plotView;

        PlotData(View plotView) {
            this.plotView = plotView;
        }
    }

    public PagePlotFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.page_plot_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        sharedPreferences = getActivity().getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(getActivity());

        btnAddPlot = v.findViewById(R.id.tvAddMorePlot);
        plotTabs = v.findViewById(R.id.plotTabs);
        plotContainer = v.findViewById(R.id.plotContainer);

        btnAddPlot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addNewPlot(true, "", "", "", "", "0.0", "0.0", "");
            }
        });

        addNewPlot(true, "", "", "", "", "0.0", "0.0", "");

        ImageView ivSpeaker = v.findViewById(R.id.ivSpeaker);
        ivSpeaker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(getResources().getString(R.string.you_will_be_filling_in_farmers_field_data_based_on_the_survey_number_with_either_single_or_multiple_plots), ivSpeaker);
            }
        });
    }

    void addNewPlot(boolean isNewPlot, String surveyNumber, String plotNames, String nextcrop, String remarkes,
                    String lat, String lang, String cropsDetails) {

        int index = plotDataList.size() + 1;

        // Add tab for this plot
        TextView tab = new TextView(getActivity());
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
        View plotView = LayoutInflater.from(getActivity()).inflate(R.layout.training_plot_field, null, false);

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

        ImageView ivSNVoice = plotView.findViewById(R.id.ivSNVoice);
        TextView tvSNVoice = plotView.findViewById(R.id.tvSNVoice);
        LinearLayout llSNHintView = plotView.findViewById(R.id.llSNHintView);
        llSNHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvSNVoice.getText().toString().trim(), ivSNVoice);
            }
        });
        searchSurveyNumber.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                llSNHintView.setVisibility(VISIBLE);
            } else {
                llSNHintView.setVisibility(GONE);
            }
        });

        ImageView ivPNVoice = plotView.findViewById(R.id.ivPNVoice);
        TextView tvPNVoice = plotView.findViewById(R.id.tvPNVoice);
        LinearLayout llPNHintView = plotView.findViewById(R.id.llPNHintView);
        llPNHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvPNVoice.getText().toString().trim(), ivPNVoice);
            }
        });
        ((EditText) plotView.findViewById(R.id.plot_name)).setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                llPNHintView.setVisibility(VISIBLE);
            } else {
                llPNHintView.setVisibility(GONE);
            }
        });

        ImageView ivCVoice = plotView.findViewById(R.id.ivCVoice);
        TextView tvCVoice = plotView.findViewById(R.id.tvCVoice);
        LinearLayout llCHintView = plotView.findViewById(R.id.llCHintView);
        llCHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvCVoice.getText().toString().trim(), ivCVoice);
            }
        });
        ((EditText) plotView.findViewById(R.id.next_crop)).setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                llCHintView.setVisibility(VISIBLE);
            } else {
                llCHintView.setVisibility(GONE);
            }
        });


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
            ArrayAdapter<LandRecordItem> landRecordItemArrayAdapter = new ArrayAdapter<>(getActivity(), R.layout.spinner_custom_item_list, filteredItems);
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
//        String FileName = gpName.toString().trim().toLowerCase() + "_" + viName.toString().trim().toLowerCase();
        String FileName = "KOTHALAVADI_Kothalavadi";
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

//        showCrop(plotData, plotData.selectedCropIndex);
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

}
