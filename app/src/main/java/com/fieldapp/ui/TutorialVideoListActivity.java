package com.fieldapp.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.R;
import com.fieldapp.adapter.TutorialVideoListAdapter;
import com.fieldapp.adapter.VideoListAdapter;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.data.TutorialItem;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.expendableList.ChildData;
import com.fieldapp.expendableList.ParentData;
import com.fieldapp.views.GridSpacingItemDecoration;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TutorialVideoListActivity extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;

    ImageView imgBack;
    TextView tvNoDataAvailable;
    RecyclerView rcvBestPractise;
    ArrayList<ParentData> parentData;

    GridView gridView;
    List<TutorialItem> tutorialList = new ArrayList<>();


    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorial_video_list);

        sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(this);

        init();

    }

    public void init() {
        imgBack = findViewById(R.id.imgBack);
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        tvNoDataAvailable = findViewById(R.id.tvNoDataAvailable);

        rcvBestPractise = findViewById(R.id.rcvBestPractise);
        rcvBestPractise.setLayoutManager(new GridLayoutManager(this, 2));
        rcvBestPractise.addItemDecoration(new GridSpacingItemDecoration(2, 22, false));

        //        parseListData();

        gridView = findViewById(R.id.gridTutorial);

        TutorialVideoListAdapter adapter = new TutorialVideoListAdapter(this, tutorialList);
        gridView.setAdapter(adapter);
        gridView.setOnItemClickListener((parent, view, position, id) -> {
            String videoUrl = tutorialList.get(position).getUrl();
            Functions.showVideoDialog(TutorialVideoListActivity.this, tutorialList.get(position).getDescription(), videoUrl);
        });

        parseJson();
    }

    void parseJson() {
        try {
            String json = sharedPreferences.getString(Constants.SharedPreferences_videoList, "");
            JSONArray array = new JSONArray(json);
            tutorialList.clear();
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);

                tutorialList.add(new TutorialItem(
                        item.getString("title"),
                        item.getString("url"),
                        item.getString("description")
                ));
            }

            if (parentData.isEmpty()) {
                tvNoDataAvailable.setVisibility(View.VISIBLE);
            } else {
                tvNoDataAvailable.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void parseListData() {
        try {
            parentData = new ArrayList<ParentData>();
            String bestPractices = sharedPreferences.getString(Constants.SharedPreferences_videoList, "");
            if (!TextUtils.isEmpty(bestPractices)) {
                JSONObject data = new JSONObject(bestPractices);
                if (data.length() > 0) {
                    Iterator<String> it = data.keys();
                    while (it.hasNext()) {
                        String key = it.next();
                        ArrayList<ChildData> videoListData = new ArrayList<>();
                        JSONArray videoData = new JSONArray("" + data.optString(key));
                        if (videoData.length() > 0) {
                            for (int a = 0; a < videoData.length(); a++) {
                                JSONObject result = videoData.optJSONObject(a);
                                videoListData = new ArrayList<>();

//                                String url = sharedPreferences.getString(Constants.SharedPreferences_thumbnail_path, "")
//                                        + "/" + result.optString("category") + ".png";
                                videoListData.add(new ChildData(key, result.optString("video_url"), result.optString("type"),
                                        "url", result.optString("description")));
                            }
                            parentData.add(new ParentData(key, videoListData));
                        }
                    }
                }

                if (!parentData.isEmpty()) {
                    tvNoDataAvailable.setVisibility(View.GONE);
                    rcvBestPractise.setAdapter(new VideoListAdapter(this, parentData, "111"));
                } else {
                    tvNoDataAvailable.setVisibility(View.VISIBLE);
                }
            } else {
                tvNoDataAvailable.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}