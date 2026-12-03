package com.fieldapp.training;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fieldapp.R;
import com.fieldapp.controller.Functions;

public class PagePersonalFragment extends Fragment {

    private LinearLayout llPersonalEdit;
    private EditText etFarmerName, etPhone1, etPhone2, etAddress;

    public PagePersonalFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.page_personal_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize references
        llPersonalEdit = view.findViewById(R.id.llPersonalEdit);

        etFarmerName = view.findViewById(R.id.farmer_name);
        etPhone1 = view.findViewById(R.id.phone1);
        etPhone2 = view.findViewById(R.id.phone2);
        etAddress = view.findViewById(R.id.address);

        // Example default values (you can remove or update)
//        showReadMode("Farmer Name", "9999999999", "8888888888", "Village abc");

        ImageView ivSpeaker = view.findViewById(R.id.ivSpeaker);
        ivSpeaker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(getResources().getString(R.string.please_fill_carefully_the_farmer_s_name_phone_number_and_address_as_per_the_land_record), ivSpeaker);
            }
        });

        ImageView ivFNVoice = view.findViewById(R.id.ivFNVoice);
        TextView tvFNVoice = view.findViewById(R.id.tvFNVoice);
        LinearLayout llFNameHintView = view.findViewById(R.id.llFNameHintView);
        llFNameHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvFNVoice.getText().toString().trim(), ivFNVoice);
            }
        });
        etFarmerName.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                llFNameHintView.setVisibility(VISIBLE);
            } else {
                llFNameHintView.setVisibility(GONE);
            }
        });

        ImageView ivPNVoice = view.findViewById(R.id.ivPNVoice);
        TextView tvPNVoice = view.findViewById(R.id.tvPNVoice);
        LinearLayout llPNameHintView = view.findViewById(R.id.llPNameHintView);
        llFNameHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvPNVoice.getText().toString().trim(), ivPNVoice);
            }
        });
        etPhone1.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                llPNameHintView.setVisibility(VISIBLE);
            } else {
                llPNameHintView.setVisibility(GONE);
            }
        });

        ImageView ivSPNVoice = view.findViewById(R.id.ivSPNVoice);
        TextView tvSPNVoice = view.findViewById(R.id.tvSPNVoice);
        LinearLayout llSPNameHintView = view.findViewById(R.id.llSPNameHintView);
        llSPNameHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvSPNVoice.getText().toString().trim(), ivSPNVoice);
            }
        });
        etPhone2.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                llSPNameHintView.setVisibility(VISIBLE);
            } else {
                llSPNameHintView.setVisibility(GONE);
            }
        });

        ImageView ivAddressVoice = view.findViewById(R.id.ivAddressVoice);
        TextView tvAddressVoice = view.findViewById(R.id.tvAddressVoice);
        LinearLayout llAddressHintView = view.findViewById(R.id.llAddressHintView);
        llAddressHintView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Functions.setAudioPlayer(tvAddressVoice.getText().toString().trim(), ivAddressVoice);
            }
        });
        etAddress.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                llAddressHintView.setVisibility(VISIBLE);
            } else {
                llAddressHintView.setVisibility(GONE);
            }
        });

    }

    public void showReadMode(String name, String phone1, String phone2, String address) {
        etFarmerName.setText(name);
        etPhone1.setText(phone1);
        etPhone2.setText(phone2);
        etAddress.setText(address);
    }

}

