package com.fieldapp.dynamicForm;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.R;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SurveyActivity extends AppCompatActivity {
    RecyclerView rv;
    FormAdapter adapter;
    SurveyResponse.SurveyData surveyData;

    private String currentLocationId;


    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);

        setContentView(R.layout.activity_survey);

        rv = findViewById(R.id.rvForm);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        String title = getIntent().getStringExtra("title");
        TextView tvFormTitle = findViewById(R.id.tvFormTitle);
        tvFormTitle.setText(title);

        String json = getIntent().getStringExtra("surveyJson");
        int idx = getIntent().getIntExtra("surveyIndex", 0);

        SurveyResponse sr = new Gson().fromJson(json, SurveyResponse.class);
        surveyData = sr.surveys.get(idx).surveyData;
        setTitle(surveyData.title);

        List<Object> items = new ArrayList<>();
        if (surveyData.sections != null) {
            for (SurveyResponse.Section sec : surveyData.sections) {
                if (sec.title != null) items.add(sec.title);
                if (sec.questions != null && !sec.questions.isEmpty()) {
                    for (SurveyResponse.Question q : sec.questions) items.add(q);
                } else if (sec.questionId != null && sec.inputType != null) {
                    // convert section-as-question to Question
                    SurveyResponse.Question q = new SurveyResponse.Question();
                    q.questionId = sec.questionId;
                    q.questionText = sec.questionText;
                    q.inputType = sec.inputType;
                    q.options = sec.options;
                    q.subQuestions = sec.subQuestions;
                    q.isRequired = sec.isRequired;
                    q.visibilityLogic = sec.visibilityLogic;
                    items.add(q);
                }
            }
        }

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FormAdapter(this, items, rv);
        rv.setAdapter(adapter);

        adapter.setLocationPickListener(qid -> {
            currentLocationId = qid;
            Intent i = new Intent(this, MapPickerActivity.class);
            startActivityForResult(i, 5001);
        });


        // auto-scroll when focused view changes (keeps focused EditText visible)
        rv.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            rv.post(() -> {
                View focus = getCurrentFocus();
                if (focus == null) return;

                // Climb up until we reach a direct child of RecyclerView
                View parent = focus;
                while (parent != null && parent.getParent() instanceof View
                        && parent.getParent() != rv) {
                    parent = (View) parent.getParent();
                }

                if (parent != null && parent.getParent() == rv) {
                    int pos = rv.getChildAdapterPosition(parent);
                    if (pos != RecyclerView.NO_POSITION) {
                        rv.smoothScrollToPosition(pos);
                    }
                }
            });

        });

        btnSubmit.setOnClickListener(v -> {
            List<String> errors = new ArrayList<>();
            if (!adapter.validateAll(errors)) {
                new AlertDialog.Builder(this).setTitle("Validation")
                        .setMessage(errors.get(0)).setPositiveButton("OK", null).show();
                return;
            }
            String out = new Gson().toJson(adapter.collectAnswers());
            new AlertDialog.Builder(this).setTitle("Answers").setMessage(out)
                    .setPositiveButton("OK", (d, which) -> {
                    }).show();
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (getCurrentFocus() != null && imm != null)
                imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        });
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 5001 && res == RESULT_OK) {
            double lat = data.getDoubleExtra("lat", 0);
            double lng = data.getDoubleExtra("lng", 0);

            Map<String, Object> map = new HashMap<>();
            map.put("lat", lat);
            map.put("lng", lng);

            adapter.answers.put(currentLocationId, map);
            adapter.notifyDataSetChanged();
        }
    }

}
