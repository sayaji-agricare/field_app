package com.fieldapp.training;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.database.AppDatabase;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class PageLocationFragment extends Fragment {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;
    long mLastLongClick = 0;

    String district = "", taluka = "", gpName = "", viName = "";

    private Spinner districtSpinner, talukaSpinner, gpSpinner, villageSpinner;

    public PageLocationFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.page_location_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        sharedPreferences = getActivity().getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(getActivity());

        districtSpinner = v.findViewById(R.id.district_spinner);
        talukaSpinner = v.findViewById(R.id.taluka_spinner);
        gpSpinner = v.findViewById(R.id.gp_spinner);
        villageSpinner = v.findViewById(R.id.village_spinner);

        // TODO: load spinner data from API or local DB
        setLocationData("", "", "", "");

        ImageView ivSpeaker = v.findViewById(R.id.ivSpeaker);
        ivSpeaker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(getResources().getString(R.string.please_fill_in_carefully_the_district_taluka_gram_panchayat_and_village_name_as_per_the_land_record_only), ivSpeaker);
            }
        });

        LinearLayout llDHintView = v.findViewById(R.id.llDHintView);
        ImageView ivDVoice = v.findViewById(R.id.ivDVoice);
        TextView tvDVoice = v.findViewById(R.id.tvDVoice);
        llDHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvDVoice.getText().toString().trim(), ivDVoice);
            }
        });

        districtSpinner.setFocusable(true);
        districtSpinner.setFocusableInTouchMode(true);
        districtSpinner.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                llDHintView.setVisibility(VISIBLE);
            } else {
                llDHintView.setVisibility(GONE);
            }
        });

        LinearLayout llTHintView = v.findViewById(R.id.llTHintView);
        ImageView ivTVoice = v.findViewById(R.id.ivTVoice);
        TextView tvTVoice = v.findViewById(R.id.tvTVoice);
        llTHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvTVoice.getText().toString().trim(), ivTVoice);
            }
        });

        talukaSpinner.setFocusable(true);
        talukaSpinner.setFocusableInTouchMode(true);
        talukaSpinner.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                llTHintView.setVisibility(VISIBLE);
            } else {
                llTHintView.setVisibility(GONE);
            }
        });

        LinearLayout llGPHintView = v.findViewById(R.id.llGPHintView);
        ImageView ivGPVoice = v.findViewById(R.id.ivGPVoice);
        TextView tvGPVoice = v.findViewById(R.id.tvGPVoice);
        llGPHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvGPVoice.getText().toString().trim(), ivGPVoice);
            }
        });

        gpSpinner.setFocusable(true);
        gpSpinner.setFocusableInTouchMode(true);
        gpSpinner.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                llGPHintView.setVisibility(VISIBLE);
            } else {
                llGPHintView.setVisibility(GONE);
            }
        });

        LinearLayout llVHintView = v.findViewById(R.id.llVHintView);
        ImageView ivVVoice = v.findViewById(R.id.ivVVoice);
        TextView tvVVoice = v.findViewById(R.id.tvVVoice);
        llVHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvVVoice.getText().toString().trim(), ivVVoice);
            }
        });

        villageSpinner.setFocusable(true);
        villageSpinner.setFocusableInTouchMode(true);
        villageSpinner.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                llVHintView.setVisibility(VISIBLE);
            } else {
                llVHintView.setVisibility(GONE);
            }
        });
    }

    public String getDistrict() {
        return districtSpinner.getSelectedItem().toString();
    }

    public String getTaluka() {
        return talukaSpinner.getSelectedItem().toString();
    }

    public String getGP() {
        return gpSpinner.getSelectedItem().toString();
    }

    public String getVillage() {
        return villageSpinner.getSelectedItem().toString();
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

}
