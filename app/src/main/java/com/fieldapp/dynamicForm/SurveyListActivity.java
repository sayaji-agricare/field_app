package com.fieldapp.dynamicForm;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;

public class SurveyListActivity extends AppCompatActivity {

    SurveyResponse sr;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        ListView lv = new ListView(this);
        lv.setBackgroundColor(Color.parseColor("#F5F5F5")); // any color you want

        setContentView(lv);

        String json = JsonUtils.loadJSONFromAsset(this, "school_survey.json");
        sr = new Gson().fromJson(json, SurveyResponse.class);

        String[] titles = new String[sr.surveys.size()];
        for (int i = 0; i < sr.surveys.size(); i++) titles[i] = sr.surveys.get(i).surveyData.title;

        lv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, titles));
        lv.setOnItemClickListener((p, v, pos, id) -> {
            Intent i = new Intent(this, SurveyActivity.class);
            i.putExtra("surveyIndex", pos);
            i.putExtra("surveyJson", json);
            i.putExtra("title", titles[pos]);
            startActivity(i);
        });

//        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, titles) {
//            @Override
//            public View getView(int position, View convertView, ViewGroup parent) {
//                View v = super.getView(position, convertView, parent);
//                v.setBackgroundColor(Color.WHITE); // your color
//                return v;
//            }
//        };
//        lv.setAdapter(adapter);

    }
}
