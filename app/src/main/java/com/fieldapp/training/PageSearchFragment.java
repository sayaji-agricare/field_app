package com.fieldapp.training;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.R;
import com.fieldapp.controller.Functions;
import com.google.android.material.textfield.TextInputEditText;

public class PageSearchFragment extends Fragment {

    private EditText etPhone;
    private Button btnSearch;
    private RecyclerView rcvFarmer;
    private LinearLayout llAddNewFarmer, llFarmerInfo, llHintView;
    private TextView tvNoFarmerFound;

    TrainingActivity trainingActivity;

    public PageSearchFragment(TrainingActivity trainingActivity) {
        this.trainingActivity = trainingActivity;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.page_search_farmer, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        etPhone = v.findViewById(R.id.farmerPhoneNumber);
        btnSearch = v.findViewById(R.id.search_btn);
        rcvFarmer = v.findViewById(R.id.rcvFarmer);
        llFarmerInfo = v.findViewById(R.id.llFarmerInfo);
        llAddNewFarmer = v.findViewById(R.id.llAddNewFarmer);
        tvNoFarmerFound = v.findViewById(R.id.tvNoFarmerFound);

        ImageView ivVoice = v.findViewById(R.id.ivVoice);
        TextView tvVoice = v.findViewById(R.id.tvVoice);
        llHintView = v.findViewById(R.id.llHintView);
        llHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvVoice.getText().toString().trim(), ivVoice);
            }
        });

        etPhone.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus) {
                llHintView.setVisibility(VISIBLE);
            } else {
                llHintView.setVisibility(GONE);
            }
        });

        btnSearch.setOnClickListener(view -> {
            String phone = etPhone.getText().toString().trim();
            if (phone.length() != 10) {
                tvNoFarmerFound.setVisibility(VISIBLE);
                llAddNewFarmer.setVisibility(VISIBLE);
                llFarmerInfo.setVisibility(GONE);
            } else {
                llFarmerInfo.setVisibility(VISIBLE);
                llAddNewFarmer.setVisibility(GONE);
                tvNoFarmerFound.setVisibility(GONE);
            }
            Functions.hideKeyboard(getActivity());
        });

        llAddNewFarmer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.hideKeyboard(getActivity());
                trainingActivity.navigateNext();
            }
        });

        llFarmerInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.hideKeyboard(getActivity());
                trainingActivity.navigateNext();
            }
        });

        ImageView ivSpeaker = v.findViewById(R.id.ivSpeaker);
        ivSpeaker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(getResources().getString(R.string.str_please_enter_the_farmers_field_survey_number_to_get_details), ivSpeaker);
            }
        });
    }

    public String getSearchedPhone() {
        return etPhone.getText().toString().trim();
    }
}
