package com.fieldapp.ui;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.expendableList.ChildData;
import com.fieldapp.expendableList.ParentData;
import com.fieldapp.utilities.InternetConnection;
import com.fieldapp.verticalViewPager.VerticalViewPager;
import com.fieldapp.views.Log;
import com.makeramen.roundedimageview.RoundedImageView;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class VideoPlayerActivity extends AppCompatActivity {

    static VideoPlayerActivity activity;
    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;
    static AppCompatTextView tvTitle, tvSubTitle;
    ViewPager2 videosViewPager;
    ArrayList<ParentData> parentData;
    List<ChildData> videoList;
    String title = "", data = "", type = "";
    RelativeLayout rlNoInternetConnection;
    LinearLayout llMoreVideoView;
    ImageView ivAudioIcon;
    AudioManager audioManager = null;
    VerticalViewPager viewPager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        activity = this;
        sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(this);

        Bundle b = getIntent().getExtras();
        if (b != null) {
            if (b.containsKey("title")) {
                title = b.getString("title");
            }
            if (b.containsKey("type")) {
                type = b.getString("type");
            }
            if (b.containsKey("data")) {
                data = b.getString("data");
            }
        }
        Log.v("", "url:-" + data);

        tvTitle = findViewById(R.id.tvTitle);
        tvSubTitle = findViewById(R.id.tvDecs);

        RoundedImageView ivClose = findViewById(R.id.ivClose);
        ivClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ivAudioIcon = findViewById(R.id.ivAudioIcon);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
            int musicVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            int systemVolume = audioManager.getStreamVolume(AudioManager.STREAM_SYSTEM);

            if (musicVolume > 1) {
                ivAudioIcon.setImageResource(R.mipmap.audio);
            } else {
                ivAudioIcon.setImageResource(R.mipmap.audio_w_off);
            }

            ivAudioIcon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int musicVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                    if (musicVolume > 1) {
                        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0);
                        ivAudioIcon.setImageResource(R.mipmap.audio_w_off);
                    } else {
                        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0);
                        ivAudioIcon.setImageResource(R.mipmap.audio);
                    }
                }
            });
        }

        llMoreVideoView = findViewById(R.id.llMoreVideoView);

        rlNoInternetConnection = findViewById(R.id.rlNoInternetConnection);
        videosViewPager = findViewById(R.id.viewPagerVideos);

        viewPager = findViewById(R.id.viewPager);

        if (InternetConnection.checkConnection(VideoPlayerActivity.this)) {
            rlNoInternetConnection.setVisibility(View.GONE);
            addData();
        } else {
            rlNoInternetConnection.setVisibility(View.VISIBLE);
        }
    }

    void addData() {
        try {
            parentData = new ArrayList<ParentData>();
            videoList = new ArrayList<ChildData>();

            String best_practices = sharedPreferences.getString(Constants.SharedPreferences_videoList, "");
            if (!TextUtils.isEmpty(best_practices)) {
                parentData = new ArrayList<ParentData>();
                JSONObject data = new JSONObject(best_practices);
                if (data != null & data.length() > 0) {
                    Iterator<String> it = data.keys();
                    while (it.hasNext()) {
                        String key = it.next();
                        if (title.equalsIgnoreCase(key)) {
                            videoList = new ArrayList<>();
                            JSONArray videoData = new JSONArray("" + data.optString(key));
                            if (videoData != null && videoData.length() > 0) {
                                for (int a = 0; a < videoData.length(); a++) {
                                    JSONObject result = videoData.optJSONObject(a);
                                    videoList.add(new ChildData(key, result.optString("video_url"), result.optString("type"),
                                            result.optString("category"), result.optString("description")));
                                }
                                parentData.add(new ParentData(key, videoList));
                            }
                        }
                    }
                }
            }

            if (!videoList.isEmpty()) {
                viewPager.setAdapter(new MyAdapter(getSupportFragmentManager(), videoList));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public class MyAdapter extends FragmentPagerAdapter {
        List<ChildData> stringList = new ArrayList<>();

        public MyAdapter(FragmentManager fm, List<ChildData> stringList) {
            super(fm);
            this.stringList = stringList;
        }

        @Override
        public Fragment getItem(int position) {
            if (position <= getCount()) {
                return MyFragment.newInstance(stringList.get(position).getName(),
                        stringList.get(position).getDescription(), stringList.get(position).getVideo_url());
            }
            return null;
        }

        @Override
        public int getCount() {
            return stringList.size();
        }
    }

    public static class MyFragment extends Fragment {
        String name, decs, url;
        private static final String URL = "url";
        private static final String NAME = "name";
        private static final String DECS = "decs";
        WebView webView;
        ProgressBar mProgressBar;

        public MyFragment() {
            // Required empty public constructor
        }

        public static MyFragment newInstance(String name, String decs, String url) {
            MyFragment fragment = new MyFragment();
            Bundle bundle = new Bundle(1);
            bundle.putString(URL, url);
            bundle.putString(NAME, name);
            bundle.putString(DECS, decs);
            fragment.setArguments(bundle);
            return fragment;
        }

        @Override
        public void onDestroyView() {
            super.onDestroyView();
            if (webView != null) {
                webView.loadUrl("about:blank");
                webView.clearHistory();
                webView.clearCache(true);
                webView.onPause();
                webView.removeAllViews();
                webView.destroy();
                webView = null;
            }
        }

        @Override
        public void onCreate(@Nullable Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            this.name = getArguments().getString(NAME);
            this.decs = getArguments().getString(DECS);
            this.url = getArguments().getString(URL);
        }

        @Override
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            View itemView = inflater.inflate(R.layout.yu_video_play, container, false);
            webView = itemView.findViewById(R.id.webView);
            mProgressBar = itemView.findViewById(R.id.progressBar);
            mProgressBar.setVisibility(View.VISIBLE);

            if (!TextUtils.isEmpty(name)) {
                tvTitle.setText(name);
            } else {
                tvTitle.setText(getResources().getString(R.string.app_name));
            }
            tvSubTitle.setText(decs);

            YouTubePlayerView youTubePlayerView = itemView.findViewById(R.id.youtube_player_view);
            getLifecycle().addObserver(youTubePlayerView);

            youTubePlayerView.addYouTubePlayerListener(new AbstractYouTubePlayerListener() {
                @Override
                public void onReady(@NonNull YouTubePlayer youTubePlayer) {
//                    String videoId = "S0Q4gqBUs7c";
                    youTubePlayer.loadVideo(url, 0);
                    youTubePlayer.play();
                    mProgressBar.setVisibility(View.GONE);
                }
            });
            return itemView;
        }
    }

}

