package com.fieldapp.training;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.fieldapp.FieldApp;
import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.database.AppDatabase;
import com.google.gson.Gson;

import java.util.Map;

public class TrainingSliderActivity extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;
    long mLastLongClick = 0;

    private ViewPager2 viewPager;
    private Button btnNext, btnPrev;
    private SurveyPagerAdapter adapter;
    private SurveyModel survey;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    protected void onCreate(Bundle savedInstanceState) {
        Functions.setLocale(TrainingSliderActivity.this, FieldApp.getDefaultLanguage());
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_training_slide);

        sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(this);

        viewPager = findViewById(R.id.viewPager);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);

        try {
            survey = JsonLoader.loadSurvey(this, "survey.json");
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        adapter = new SurveyPagerAdapter(this, survey.pages);
        viewPager.setAdapter(adapter);
        viewPager.setUserInputEnabled(false);

        btnPrev.setOnClickListener(v -> {
            int p = viewPager.getCurrentItem();
            if (p > 0)
                viewPager.setCurrentItem(p - 1);
        });

        btnNext.setOnClickListener(v -> {
            int p = viewPager.getCurrentItem();
            if (p < adapter.getItemCount() - 1) {
                viewPager.setCurrentItem(p + 1);
            } else {
                Map<String, Object> answers = adapter.collectAllAnswers();
                String json = new Gson().toJson(answers);

                new AlertDialog.Builder(this)
                        .setTitle("Result JSON")
                        .setMessage(json)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

}