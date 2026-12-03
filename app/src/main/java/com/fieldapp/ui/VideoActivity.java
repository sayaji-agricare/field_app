package com.fieldapp.ui;

import static com.fieldapp.FieldApp.sharedPreferences;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

import com.fieldapp.FieldApp;
import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.controller.SharedPreferencesUtils;
import com.fieldapp.services.RetrofitClient;
import com.fieldapp.utilities.InternetConnection;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VideoActivity extends AppCompatActivity {

    ProgressBar progressBar;
    VideoView videoView;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    protected void onCreate(Bundle savedInstanceState) {
        Functions.setLocale(VideoActivity.this, FieldApp.getDefaultLanguage());
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_video);

        progressBar = findViewById(R.id.progressBar);
        videoView = findViewById(R.id.videoView);

        findViewById(R.id.next_btn).setOnClickListener(v -> {
            startActivity(new Intent(VideoActivity.this, QuizActivity.class));
            finish();
        });

        if (!TextUtils.isEmpty(sharedPreferences.getString(Constants.SharedPreference_HOW_USE_VIDEO_URL, ""))) {
            setVideoPlayer(sharedPreferences.getString(Constants.SharedPreference_HOW_USE_VIDEO_URL, ""));
        } else {
            if (TextUtils.isEmpty(sharedPreferences.getString(Constants.SharedPreference_Master_DATA, ""))) {
                getMasterData();
            }
        }
    }

    void getMasterData() {
        try {
            if (InternetConnection.checkConnection(VideoActivity.this)) {
                RetrofitClient.getInstance().getApi().getMasterData(FieldApp.getDefaultLanguage(), FieldApp.getAppVersion(),
                        Functions.getDeviceid(this), FieldApp.getUserId(), "0").enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        try {
                            if (!TextUtils.isEmpty(response.toString()) && response != null) {
                                String responseStr = response.body().string();
                                if (!TextUtils.isEmpty(responseStr)) {
                                    JSONObject jb = new JSONObject(responseStr);
                                    if (jb != null && jb.length() > 0) {
                                        JSONObject jData = jb.optJSONObject("data");
                                        if (jData != null && jData.length() > 0) {
                                            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Master_Data_Version, "" + jData.optString("master_data_version"));
                                            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Master_DATA, "" + jData);
                                            setVideoPlayer("" + jData.optString("tutorial_url"));
                                        }
                                    }
                                }
                            }
                        } catch (Exception exception) {
                            exception.printStackTrace();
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

    void setVideoPlayer(String videoUrl) {
        try {
            progressBar.setVisibility(View.VISIBLE);

            // Create a MediaController
            MediaController mediaController = new MediaController(this);
            mediaController.setAnchorView(videoView);
            // Set the MediaController to VideoView
            videoView.setMediaController(mediaController);
            // Set video URI
            videoView.setVideoURI(Uri.parse(videoUrl));
            // Start playback
            videoView.requestFocus();

            videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mp) {
                    progressBar.setVisibility(View.GONE);
                    videoView.start();
                }
            });

            videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    progressBar.setVisibility(View.GONE);
                }
            });

            videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer mp, int what, int extra) {
                    progressBar.setVisibility(View.GONE);
                    return false;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}