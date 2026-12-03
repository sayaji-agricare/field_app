package com.fieldapp.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

import com.fieldapp.FieldApp;
import com.fieldapp.LaunchActivity;
import com.fieldapp.R;
import com.fieldapp.adapter.SpinnerArrayAdapter;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleHelper;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.controller.SharedPreferencesUtils;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.services.RetrofitClient;
import com.fieldapp.utilities.InternetConnection;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;

    EditText etFirstName, etLastName, etPhone, etEmail;
    TextView tvLogout, tvVersion, tvAppUrl;
    ImageView ivEdit;
    Button submit_btn;
    LinearLayout howToUseBtn, llReport;
    MaterialCardView cardLanguage;
    RelativeLayout rlLangSpinner;
    Spinner spinnerLang;
    String language = LocaleManager.ENGLISH;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    protected void onCreate(Bundle savedInstanceState) {
        Functions.setLocale(ProfileActivity.this, FieldApp.getDefaultLanguage());
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_profile);

        sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(this);

        findViewById(R.id.imgBack).setOnClickListener(v -> {
            finish();
        });

        ivEdit = findViewById(R.id.iv_edit);
        submit_btn = findViewById(R.id.submit_btn);

        tvVersion = findViewById(R.id.tv_version);
        tvVersion.setText(FieldApp.getAppVersion());

        tvAppUrl = findViewById(R.id.tvAppUrl);
        tvAppUrl.setVisibility(View.VISIBLE);
        tvAppUrl.setText(getResources().getText(R.string.SERVER_URL));

//        if (BuildConfig.DEBUG) {
//            tvAppUrl.setVisibility(View.VISIBLE);
//            tvAppUrl.setText(getResources().getText(R.string.SERVER_URL));
//        } else {
//            tvAppUrl.setVisibility(View.GONE);
//        }

        etFirstName = findViewById(R.id.et_first_name);
        etFirstName.setText("" + sharedPreferences.getString(Constants.SharedPreference_First_Name, ""));
        etLastName = findViewById(R.id.et_last_name);
        etLastName.setText("" + sharedPreferences.getString(Constants.SharedPreference_Last_Name, ""));
        etPhone = findViewById(R.id.et_phone);
        etPhone.setText("" + sharedPreferences.getString(Constants.SharedPreference_MOBILE_NO, ""));
        etEmail = findViewById(R.id.et_email);
        etEmail.setText("" + sharedPreferences.getString(Constants.SharedPreference_Email, ""));

        tvLogout = findViewById(R.id.tv_logout);

        howToUseBtn = findViewById(R.id.layout_how_to_use);
        llReport = findViewById(R.id.llReport);

        // Edit profile fields (you can toggle editability)
        ivEdit.setOnClickListener(v -> {
            etFirstName.setEnabled(true);
            etLastName.setEnabled(true);
            etEmail.setEnabled(true);
            etFirstName.setBackgroundResource(R.drawable.rounded_box_orange_border);
            etLastName.setBackgroundResource(R.drawable.rounded_box_orange_border);
            etEmail.setBackgroundResource(R.drawable.rounded_box_orange_border);
            submit_btn.setVisibility(View.VISIBLE);
            etFirstName.setFocusable(true);
            etFirstName.setFocusableInTouchMode(true);
            etFirstName.setCursorVisible(true);
            etFirstName.requestFocus();
            Functions.showKeyboardview(ProfileActivity.this, etFirstName);
        });

        submit_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (InternetConnection.checkConnection(ProfileActivity.this)) {
                    if (!TextUtils.isEmpty(etFirstName.getText().toString().trim())) {

                        submit_btn.setVisibility(View.GONE);
                        etFirstName.setEnabled(false);
                        etLastName.setEnabled(false);
                        etEmail.setEnabled(false);
                        etFirstName.setBackgroundResource(R.drawable.edittext_rect);
                        etLastName.setBackgroundResource(R.drawable.edittext_rect);
                        etEmail.setBackgroundResource(R.drawable.edittext_rect);
                        Functions.hideKeyboard(ProfileActivity.this);

                        updateProfileApi();
                    } else {
                        Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_please_enter_name));
                    }
                }
            }
        });

        howToUseBtn.setOnClickListener(v -> {
//            Functions.youtubeVideoPlayDialog(ProfileActivity.this, "How to use", "https://www.youtube.com/watch?v=" + "HnqHHQOUzqM");
//            if (InternetConnection.checkConnection(ProfileActivity.this)) {
//                String url = sharedPreferences.getString(Constants.SharedPreference_HOW_USE_VIDEO_URL, "");
//                if (!TextUtils.isEmpty(url)) {
//                    Functions.videoPlayDialog(ProfileActivity.this, getString(R.string.str_how_to_use), url);
//                }
//            }

            startActivity(new Intent(ProfileActivity.this, TutorialVideoListActivity.class));

        });

        llReport.setOnClickListener(v -> {
            // Launch password change activity/dialog
            openReportPopup();
        });

        tvLogout.setOnClickListener(v -> {
            // Handle logout
            Functions.userLogout(ProfileActivity.this, sharedPreferences);
            Functions.setLogoutEvent(ProfileActivity.this);
        });

        cardLanguage = findViewById(R.id.cardLanguage);
        rlLangSpinner = findViewById(R.id.rlLangSpinner);
        spinnerLang = findViewById(R.id.spinnerLang);
        setLanguageSpinnerData();
    }

    void setLanguageSpinnerData() {
        ArrayList<String> languageList = new ArrayList<>();
        languageList.add(Constants.English_Language);
        languageList.add(Constants.Kannada_Language);
        languageList.add(Constants.Hindi_Language);

        spinnerLang.setAdapter(new SpinnerArrayAdapter(this, R.layout.spinner_item_list, languageList));
        spinnerLang.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String item = parent.getItemAtPosition(position).toString();
                if (!TextUtils.isEmpty(item)) {
                    if (item.equalsIgnoreCase(Constants.English_Language)) {
                        language = LocaleManager.ENGLISH;
                    } else if (item.equalsIgnoreCase(Constants.Hindi_Language)) {
                        language = LocaleManager.HINDI;
                    } else if (item.equalsIgnoreCase(Constants.Kannada_Language)) {
                        language = LocaleManager.KANNADA;
                    }

                    if (!FieldApp.getDefaultLanguage().equalsIgnoreCase(language)) {
                        SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Default_Language, language);
                        LocaleManager.setLanguagePref(ProfileActivity.this, language);
                        updateAPIData(language);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        if (languageList.size() > 1) {
            if (FieldApp.getDefaultLanguage().equalsIgnoreCase(LocaleManager.HINDI)) {
                spinnerLang.setSelection(2);
            } else if (FieldApp.getDefaultLanguage().equalsIgnoreCase(LocaleManager.ENGLISH)) {
                spinnerLang.setSelection(0);
            } else if (FieldApp.getDefaultLanguage().equalsIgnoreCase(LocaleManager.KANNADA)) {
                spinnerLang.setSelection(1);
            }
        }
    }

    void updateAPIData(final String language) {
        try {
            FieldApp.getMasterData();
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Default_Language, language);
                    LocaleHelper.setLocale(ProfileActivity.this, language);
                    LocaleManager.setLanguagePref(ProfileActivity.this, language);
                    FieldApp.setDefaultLocale(ProfileActivity.this, language);
                    LocaleManager.setNewLocale(ProfileActivity.this, language);

                    Intent intent = new Intent(ProfileActivity.this, LaunchActivity.class);
                    intent.putExtra("fromLaunch", "A");
                    startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
                    finish();
                }
            }, 222);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void updateProfileApi() {
        try {
            if (InternetConnection.checkConnection(ProfileActivity.this)) {
                RetrofitClient.getInstance().getApi().updateSetting(FieldApp.getDefaultLanguage(),
                        FieldApp.getAppVersion(), Functions.getDeviceid(this), FieldApp.getFCMToken(),
                        FieldApp.getUserId(), FieldApp.getUserNumber(), etFirstName.getText().toString(),
                        etLastName.getText().toString(), etEmail.getText().toString(), "").enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                                Constants.SharedPreference_First_Name, etFirstName.getText().toString().trim());
                        SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                                Constants.SharedPreference_Last_Name, etLastName.getText().toString().trim());
                        SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                                Constants.SharedPreference_Email, etEmail.getText().toString().trim());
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

    void openReportPopup() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.bottom_feedback_dialog, null);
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
                if (!TextUtils.isEmpty(editTextDescription.getText().toString())) {
                    if (InternetConnection.checkConnection(ProfileActivity.this)) {
                        bottomSheetDialog.dismiss();
                        ReportApi(editTextDescription.getText().toString());
                    }
                } else {
                    Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_your_issue));
                }
            }
        });

        CoordinatorLayout.LayoutParams params = (CoordinatorLayout.LayoutParams) ((View) sheetView.getParent()).getLayoutParams();
        ((View) sheetView.getParent()).setBackgroundColor(getResources().getColor(android.R.color.transparent));
        bottomSheetDialog.show();
    }

    void ReportApi(String issues) {
        try {
            if (InternetConnection.checkConnection(ProfileActivity.this)) {
                Functions.setCustomBlackToastBar(ProfileActivity.this, getString(R.string.str_our_team_will_review_your_report_and_get_back_to_you_as_soon_as_possible));

                RetrofitClient.getInstance().getApi().reportIssue(FieldApp.getDefaultLanguage(),
                        FieldApp.getAppVersion(), FieldApp.getUserId(),
                        FieldApp.getUserNumber(), issues.toString()).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        try {
//                            if (!TextUtils.isEmpty(response.toString()) && response != null) {
//                                JSONObject jsonObject = new JSONObject(response.body().string());
//                                if (jsonObject != null && jsonObject.length() > 0) {
//                                    Toast.makeText(ProfileActivity.this, "" + jsonObject.optString("message"), Toast.LENGTH_SHORT).show();
//                                }
//                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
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

}