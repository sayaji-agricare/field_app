package com.fieldapp.controller;

import static java.lang.String.valueOf;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.media.MediaPlayer;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.provider.Settings;
import android.provider.Telephony;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.text.HtmlCompat;
import androidx.room.Room;
import androidx.swiperefreshlayout.widget.CircularProgressDrawable;

import com.fieldapp.FieldApp;
import com.fieldapp.LaunchActivity;
import com.fieldapp.R;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.database.FarmerEntity;
import com.fieldapp.database.PlotEntity;
import com.fieldapp.database.SurveyDataEntity;
import com.fieldapp.services.RetrofitClient;
import com.fieldapp.speech.Speech;
import com.fieldapp.speech.TextToSpeechCallback;
import com.fieldapp.utilities.InternetConnection;
import com.fieldapp.views.CustomSnackbar;
import com.fieldapp.views.CustomSnackbarGreen;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.InetAddress;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Functions {

    public static void showVideoDialog(Context context, String title, String videoUrl) {
        Dialog dialog = new Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_video);
        dialog.setCancelable(false);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }

        TextView txtTitle = dialog.findViewById(R.id.txtTitle);
        txtTitle.setText(""+title);

        ProgressBar progressBar = dialog.findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE);

        VideoView videoView = dialog.findViewById(R.id.videoView);

        MediaController mediaController = new MediaController(context);
        mediaController.setAnchorView(videoView);
        videoView.setMediaController(mediaController);
        videoView.setVideoURI(Uri.parse(videoUrl));
        videoView.requestFocus();
        videoView.setOnPreparedListener(mp -> {
            // 🔥 THIS makes video fill screen
            mp.setVideoScalingMode(
                    MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
            );
            progressBar.setVisibility(View.GONE);
            videoView.start();
        });

        videoView.setOnErrorListener((mp, what, extra) -> {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(context, "Unable to play video", Toast.LENGTH_SHORT).show();
            return true;
        });

        ImageView btnClose = dialog.findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> {
            videoView.stopPlayback();
            dialog.dismiss();
        });

        dialog.show();
    }

    public static void setLogoutEvent(Activity activity) {
        try {
            Intent intent = new Intent(activity, LaunchActivity.class);
            intent.putExtra("fromLaunch", "A");
            activity.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
            activity.finish();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static int compareVersions(String v1, String v2) {
        Log.e("", "Version: " + v1 + " = " + v2);
        if (TextUtils.isEmpty(v2)) {
            v2 = "0.0.0";
        }
        String[] parts1 = v1.split("\\.");
        String[] parts2 = v2.split("\\.");

        int length = Math.max(parts1.length, parts2.length);
        for (int i = 0; i < length; i++) {
            int p1 = i < parts1.length ? Integer.parseInt(parts1[i]) : 0;
            int p2 = i < parts2.length ? Integer.parseInt(parts2[i]) : 0;

            if (p1 < p2) return -1;
            if (p1 > p2) return 1;
        }
        return 0;
    }

    public static boolean isUpdateAvailable(String latestVersion) {
        String currentVersion = FieldApp.getAppVersion();
        Log.e("", " check " + currentVersion + " == " + latestVersion);
        String[] currentParts = currentVersion.split("\\.");
        String[] latestParts = latestVersion.split("\\.");

        int length = Math.max(currentParts.length, latestParts.length);
        for (int i = 0; i < length; i++) {
            int currentPart = i < currentParts.length ? Integer.parseInt(currentParts[i]) : 0;
            int latestPart = i < latestParts.length ? Integer.parseInt(latestParts[i]) : 0;

            if (currentPart < latestPart) return true;
            if (currentPart > latestPart) return false;
        }
        return false; // versions are equal
    }

    public static void showUpdateDialog(Activity activity, String apkUrl) {
        new AlertDialog.Builder(activity).setTitle("New update available\n")
                .setMessage("Step 1: \"Sync now\" all pending survey. \nStep 2: Uninstall current app \nStep 3: Download the latest version " + FieldApp.getAppVersion())
                .setPositiveButton("Update", (dialog, which) -> {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl));
                    activity.startActivity(browserIntent);
                }).setNegativeButton("Later", null).setCancelable(false).show();
    }

    public static void updateFlag(Activity activity, JSONObject debug) {
        try {
            if (debug != null) {
                int clearDatabase = debug.optInt("clear_database");
                if (clearDatabase == 1) {
                    FieldApp.appDatabase.farmerDao().nukeTable();
                    FieldApp.appDatabase.plotDao().nukeTable();
                    FieldApp.appDatabase.surveyDataDao().nukeTable();
                    FieldApp.updateDebugInfo(activity);
                }
                if (debug.optInt("sync_unsynced") == 1) {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        if (InternetConnection.checkConnection(activity)) {
                            List<FarmerEntity> farmers = FieldApp.appDatabase.farmerDao().getFarmerUnSyncsData("0");
                            for (FarmerEntity entity : farmers) {
                                syncFarmerData(activity, entity);
                            }

                            FieldApp.updateDebugInfo(activity);
                        }
                    });
                }
                if (debug.optInt("sync_all") == 1) {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        if (InternetConnection.checkConnection(activity)) {
                            List<FarmerEntity> farmers = FieldApp.appDatabase.farmerDao().getAllFarmers();
                            if (farmers != null && !farmers.isEmpty()) {
                                for (FarmerEntity farmer : farmers) {
                                    syncFarmerData(activity, farmer);
                                }
                            }

                            FieldApp.updateDebugInfo(activity);
                        }
                    });
                }
                if (debug.optInt("clear_autosave") == 1) {
                    FieldApp.appDatabase.farmerDao().deleteTableByAutoSave("0");
                    FieldApp.appDatabase.plotDao().deleteTableByAutoSave("0");
                    FieldApp.updateDebugInfo(activity);
                }
                if (debug.optInt("clear_unsynced") == 1) {
                    FieldApp.appDatabase.farmerDao().deleteTableByUnSync("0");
                    FieldApp.appDatabase.plotDao().deleteTableByUnSync("0");
                    FieldApp.updateDebugInfo(activity);
                }
                if (debug.optInt("clear_download") == 1) {
                    List<SurveyDataEntity> surveyData = FieldApp.appDatabase.surveyDataDao().getAllData();
                    if (surveyData != null && !surveyData.isEmpty()) {
                        for (SurveyDataEntity entity : surveyData) {
                            deleteDataInLocal(activity, entity);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void deleteDataInLocal(Activity activity, SurveyDataEntity surveyData) {
        if (activity == null || surveyData == null) return;

        try {
            // 1. Delete land_record file from Downloads
            if (!TextUtils.isEmpty(surveyData.land_record)) {
                File landFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), surveyData.land_record);
                if (landFile.exists()) {
                    boolean deleted = landFile.delete();
                    Log.d("SurveyDelete", "Land Record deleted: " + deleted);
                }
            }

            // 2. Delete survey_data file from Downloads
            if (!TextUtils.isEmpty(surveyData.survey_data)) {
                File surveyFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), surveyData.survey_data);
                if (surveyFile.exists()) {
                    boolean deleted = surveyFile.delete();
                    Log.d("SurveyDelete", "Survey Data deleted: " + deleted);
                }
            }

            // 3. Delete survey_geojson file from hidden folder
            if (!TextUtils.isEmpty(surveyData.survey_geojson)) {
                File hiddenDir = new File(activity.getExternalFilesDir(null), Constants.HiddenFolderName);
                File geojsonFile = new File(hiddenDir, surveyData.survey_geojson);
                if (geojsonFile.exists()) {
                    boolean deleted = geojsonFile.delete();
                    Log.d("SurveyDelete", "GeoJSON deleted: " + deleted);
                }
            }

            // 4. Delete database entry for this GP and Village
            if (!TextUtils.isEmpty(surveyData.gpName) && !TextUtils.isEmpty(surveyData.village)) {
                FieldApp.appDatabase.surveyDataDao().deleteByGpAndVillage(surveyData.gpName, surveyData.village);
                Log.d("SurveyDelete", "Database entry deleted for GP: " + surveyData.gpName + ", Village: " + surveyData.village);
            }

            FieldApp.updateDebugInfo(activity);
        } catch (Exception e) {
            Log.e("SurveyDelete", "Error while deleting survey data", e);
        }
    }

    public static void syncFarmerData(Activity activity, FarmerEntity farmer) {
        if (farmer == null || farmer.isSync.equals("1")) return;

        if (!InternetConnection.checkConnection(activity)) return;

        try {
            RetrofitClient.getInstance().getApi().syncData(FieldApp.getDefaultLanguage(), Functions.getDeviceid(activity), FieldApp.getAppVersion(), FieldApp.getFCMToken(), FieldApp.getUserId(), farmer.field_id, farmer.metadata, getLocationJsonObject(farmer).toString(), getPersonalJsonObject(farmer).toString(), getPlotJsonArray(farmer).toString()).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    try {
                        if (response.isSuccessful() && response.body() != null) {
                            String r = response.body().string();
                            JSONObject json = new JSONObject(r);
                            if (json.optString("status_code").equals("1")) {
                                // Update sync status
                                FieldApp.appDatabase.farmerDao().updateSyncStatusByField("1", farmer.field_id);
                                FieldApp.appDatabase.plotDao().updateSyncStatusByField("1", farmer.field_id);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Log.e("SyncFarmer", "Network failure: " + farmer.field_id, t);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JSONObject getPersonalJsonObject(FarmerEntity farmerEntity) {
        JSONObject obj = new JSONObject();
        try {
            obj.put("farmer_phone_number", farmerEntity.farmer_phone_number);
            obj.put("farmer_name", farmerEntity.farmerName);
            obj.put("address", farmerEntity.address);
            obj.put("phone_number", farmerEntity.phoneNumber);
            obj.put("phone_number2", farmerEntity.phoneNumber2);
            obj.put("sampled_registration", farmerEntity.sampleRegisterNo);
            obj.put("captured_on", farmerEntity.created);
            obj.put("metadata", farmerEntity.metadata);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public static JSONObject getLocationJsonObject(FarmerEntity farmerEntity) {
        JSONObject obj = new JSONObject();
        try {
            obj.put("state", farmerEntity.state);
            obj.put("district", farmerEntity.district);
            obj.put("taluka", farmerEntity.taluka);
            obj.put("gram_panchayat", farmerEntity.gpName);
            obj.put("village", farmerEntity.village);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return obj;
    }

    public static JSONArray getPlotJsonArray(FarmerEntity farmerEntity) {
        JSONArray jsonArray = new JSONArray();
        List<PlotEntity> allPlots = FieldApp.appDatabase.plotDao().getAllPlots();
        if (!allPlots.isEmpty()) {
            for (int i = 0; i < allPlots.size(); i++) {
                if (allPlots.get(i).field_id.equalsIgnoreCase(farmerEntity.field_id)) {
                    try {
                        JSONObject obj = new JSONObject();
                        obj.put("field_id", allPlots.get(i).field_id);
                        obj.put("plot_id", allPlots.get(i).plotId);
                        obj.put("plot_name", allPlots.get(i).plotName);
                        obj.put("next_crop", allPlots.get(i).nextCrop);
                        obj.put("survey_number", allPlots.get(i).surveyNo);
                        obj.put("crop_detail", allPlots.get(i).cropDetails);
                        obj.put("remark", allPlots.get(i).remark);
                        obj.put("captured_on", allPlots.get(i).captured_on);
                        obj.put("field_geo_latitude", allPlots.get(i).fieldGeoLatitude);
                        obj.put("field_geo_longitude", allPlots.get(i).fieldGeoLongitude);
                        jsonArray.put(obj);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return jsonArray;
    }


    public static String getContentFilePath(Context context, Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = null;
        try {
            cursor = context.getContentResolver().query(uri, projection, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                return cursor.getString(columnIndex);
            }
        } catch (Exception e) {
            Log.e("UriHelper", "Exception retrieving file path from content URI", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    public static String getDataColumn(Context context, Uri uri, String selection, String[] selectionArgs) {
        Cursor cursor = null;
        final String column = "_data";
        final String[] projection = {column};
        try {
            cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs, null);
            if (cursor != null && cursor.moveToFirst()) {
                final int index = cursor.getColumnIndexOrThrow(column);
                return cursor.getString(index);
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    public static String convertCStringToJniSafeString(byte[] input) {
        try {
            String nativeString = new String(input, "UTF-8"); // please debate what the safest charset should be?
            return nativeString;
        } catch (UnsupportedEncodingException e) {
            // TODO Simplistic Error handling, tune to your needs.
            Log.e("error-", "Couldn't convert the jbyteArray to jstring");
            return ""; //JSTRING_CONVERT_FAIL
        }
    }

    // To check if server is reachable
    public static boolean isServerReachable() {
        try {
            InetAddress.getByName("rongoapp.in").isReachable(3000);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static void showProgress(Activity activity, ProgressBar progressBar) {
        progressBar.setVisibility(View.VISIBLE);
//        activity.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
//                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    public static void hideProgress(Activity activity, ProgressBar progressBar) {
        progressBar.setVisibility(View.GONE);
//        activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    public static String milliSecondsToTimer(long milliseconds) {
        String finalTimerString = "";
        String secondsString = "";

        int hours = (int) (milliseconds / (1000 * 60 * 60));
        int minutes = (int) (milliseconds % (1000 * 60 * 60)) / (1000 * 60);
        int seconds = (int) ((milliseconds % (1000 * 60 * 60)) % (1000 * 60) / 1000);
        if (hours > 0) {
            finalTimerString = hours + ":";
        }

        if (seconds < 10) {
            secondsString = "0" + seconds;
        } else {
            secondsString = "" + seconds;
        }

        finalTimerString = finalTimerString + minutes + ":" + secondsString;

        return finalTimerString;
    }

    public static String formatTime(int millis) {
        int seconds = millis / 1000;
        int minutes = seconds / 60;
        seconds %= 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }


    public static Drawable imageProgressLoader() {
        CircularProgressDrawable drawable = new CircularProgressDrawable(FieldApp.getInstance());
        drawable.setColorSchemeColors(R.color.colorPrimary, R.color.colorPrimaryDark, R.color.colorAccent);
        drawable.setCenterRadius(30f);
        drawable.setStrokeWidth(5f);
        drawable.start();
        return drawable;
    }

    public static Drawable imageProgressLoader(Activity activity) {
        CircularProgressDrawable drawable = new CircularProgressDrawable(activity);
        drawable.setColorSchemeColors(R.color.colorPrimary, R.color.colorPrimaryDark, R.color.colorAccent);
        drawable.setCenterRadius(52f);
        drawable.setStrokeWidth(9f);
        drawable.start();
        return drawable;
    }

    public static void userLogout(Activity context, SharedPreferences mediaPrefs) {
        try {
//           SharedPreferences.Editor prefEditor = mediaPrefs.edit();
//           prefEditor.putString(Constants.SharedPreference_UserId, "");
//           prefEditor.putString(Constants.SharedPreference_MOBILE_NO, "");
//           prefEditor.putString(Constants.SharedPreference_VERIFY_OTP, "");
//           prefEditor.commit();
//           prefEditor.clear();
//           prefEditor.apply();

            FieldApp.logoutUser();

            // Clear all database table
            clearAllTables(context);

            SharedPreferences sharedPreferences = context.getSharedPreferences(Constants.MediaPrefs, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear(); // Clear all stored data
            editor.apply(); // Apply changes asynchronously (use commit() for synchronous saving)

            // This approach deletes all shared preferences files, including their metadata.
            File sharedPrefsDir = new File(context.getFilesDir(), "../shared_prefs");
            File[] sharedPrefsFiles = sharedPrefsDir.listFiles();
            if (sharedPrefsFiles != null) {
                for (File file : sharedPrefsFiles) {
                    file.delete(); // Deletes each SharedPreferences file
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void clearAllTables(Context context) {
        try {
            AppDatabase db = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, AppDatabase.DATABASE_NAME).build();
            // Clear all tables in a background thread
            new Thread(new Runnable() {
                @Override
                public void run() {
                    db.clearAllTables();
                }
            }).start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static void setAudioPlayer(String voice, ImageView ivAiVoice) {
        try {
            if (TextUtils.isEmpty(voice) || Speech.getInstance().isSpeaking()) {
                Speech.getInstance().stopTextToSpeech();
                ivAiVoice.setImageResource(R.mipmap.audio);
            } else {
                Speech.getInstance().say(voice.toString(), new TextToSpeechCallback() {
                    @Override
                    public void onStart() {
                        ivAiVoice.setImageResource(R.mipmap.pause);
                    }

                    @Override
                    public void onCompleted() {
                        ivAiVoice.setImageResource(R.mipmap.audio);
                    }

                    @Override
                    public void onError() {
                        ivAiVoice.setImageResource(R.mipmap.audio);
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getYoutubeID(String youtubeUrl) {
        if (TextUtils.isEmpty(youtubeUrl)) {
            return "";
        }
        String video_id = "";
        String expression = "^.*((youtu.be" + "\\/)" + "|(v\\/)|(\\/u\\/w\\/)|(embed\\/)|(watch\\?))\\??v?=?([^#\\&\\?]*).*"; // var regExp = /^.*((youtu.be\/)|(v\/)|(\/u\/\w\/)|(embed\/)|(watch\?))\??v?=?([^#\&\?]*).*/;
        CharSequence input = youtubeUrl;
        Pattern pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(input);
        if (matcher.matches()) {
            String groupIndex1 = matcher.group(7);
            if (groupIndex1 != null && groupIndex1.length() == 11) video_id = groupIndex1;
        }
        if (TextUtils.isEmpty(video_id)) {
            if (youtubeUrl.contains("youtu.be/")) {
                String spl = youtubeUrl.split("youtu.be/")[1];
                if (spl.contains("\\?")) {
                    video_id = spl.split("\\?")[0];
                } else {
                    video_id = spl;
                }
            }
        }
        return video_id;
    }

    public static void youtubeVideoPlayDialog(Activity activity, String title, String videoUrl) {
        try {
//            Log.v("videoUrl", "videoUrl- " + videoUrl);
            Dialog dialog = new Dialog(activity, R.style.NewDialog);
            dialog.setContentView(R.layout.youtube_video_player_dialog);
            dialog.show();

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            Window window = dialog.getWindow();
            lp.copyFrom(window.getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.MATCH_PARENT;
            window.setAttributes(lp);

            ImageView imgClose = dialog.findViewById(R.id.imgClose);
            imgClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });

            TextView tvTitle = dialog.findViewById(R.id.tvTitle);
            tvTitle.setText(title);

            RelativeLayout rlNoInternetConnection = dialog.findViewById(R.id.rlNoInternetConnection);
            if (InternetConnection.checkConnection(activity)) {
                rlNoInternetConnection.setVisibility(View.GONE);
            } else {
                rlNoInternetConnection.setVisibility(View.VISIBLE);
            }

            ProgressBar progressBar = dialog.findViewById(R.id.progressBar);
            progressBar.setVisibility(View.VISIBLE);
            WebView webView = dialog.findViewById(R.id.webView);

            String iframeUrl = "https://www.youtube.com/embed/" + getYoutubeID(videoUrl);
            String frameVideo = "<html><head><style>body,html{margin:0;padding:0;}</style></head><body>" + "<iframe width=\"100%\" height=\"100%\" src=\"" + iframeUrl + "\" frameborder=\"0\" allowfullscreen></iframe></body></html>";

            webView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    return false;
                }

                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                }

                public void onPageFinished(WebView view, String url) {
                    progressBar.setVisibility(View.GONE);
                }
            });
            WebSettings webSettings = webView.getSettings();
            webSettings.setJavaScriptEnabled(true);
            webSettings.setDisplayZoomControls(false);
            webSettings.setBuiltInZoomControls(true);
            webSettings.setAllowFileAccess(true);
            webView.loadDataWithBaseURL(null, frameVideo, Constants.MIME_TYPE_TH, Constants.FILE_ENCODING_TYPE, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void videoPlayDialog(Activity activity, String title, String videoUrl) {
        try {
            Dialog dialog = new Dialog(activity, R.style.NewDialog);
            dialog.setContentView(R.layout.video_player_dialog);
            dialog.show();

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            Window window = dialog.getWindow();
            lp.copyFrom(window.getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.MATCH_PARENT;
            window.setAttributes(lp);

            ImageView imgClose = dialog.findViewById(R.id.imgClose);
            imgClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });

            TextView tvTitle = dialog.findViewById(R.id.tvTitle);
            tvTitle.setText(title);

            ProgressBar progressBar = dialog.findViewById(R.id.progressBar);
            progressBar.setVisibility(View.VISIBLE);
            VideoView videoView = dialog.findViewById(R.id.videoView);

            RelativeLayout rlNoInternetConnection = dialog.findViewById(R.id.rlNoInternetConnection);
            if (InternetConnection.checkConnection(activity)) {
                rlNoInternetConnection.setVisibility(View.GONE);

                MediaController mediaController = new MediaController(activity);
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
            } else {
                rlNoInternetConnection.setVisibility(View.VISIBLE);
                progressBar.setVisibility(View.GONE);
            }

//            videoView.setVideoPath(videoUrl);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void shortVideoPlayDialog(Activity activity, String title, String videoUrl) {
        try {
            Dialog dialog = new Dialog(activity, R.style.NewDialog);
            dialog.setContentView(R.layout.short_video_player_dialog);
            dialog.show();

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            Window window = dialog.getWindow();
            lp.copyFrom(window.getAttributes());
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.MATCH_PARENT;
            window.setAttributes(lp);

            ImageView imgClose = dialog.findViewById(R.id.imgClose);
            imgClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });

            TextView tvTitle = dialog.findViewById(R.id.tvTitle);
            tvTitle.setText(title);

            RelativeLayout rlNoInternetConnection = dialog.findViewById(R.id.rlNoInternetConnection);
            if (InternetConnection.checkConnection(activity)) {
                rlNoInternetConnection.setVisibility(View.GONE);
            } else {
                rlNoInternetConnection.setVisibility(View.VISIBLE);
            }

            ProgressBar progressBar = dialog.findViewById(R.id.progressBar);
            progressBar.setVisibility(View.VISIBLE);
            WebView webView = dialog.findViewById(R.id.webView);
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    return false;
                }

                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                }

                public void onPageFinished(WebView view, String url) {
                    progressBar.setVisibility(View.GONE);
                }
            });
            WebSettings webSettings = webView.getSettings();
            webSettings.setJavaScriptEnabled(true);
            webSettings.setDisplayZoomControls(false);
            webSettings.setBuiltInZoomControls(true);
            webSettings.setAllowFileAccess(true);
            webView.loadUrl(videoUrl);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getMobileNumber(String num) {
        if (TextUtils.isEmpty(num)) return num;

        String finalNumber = null;
        String Trimmed = num.toString().trim();
        if (Trimmed.length() > 10) {
            char[] number = Trimmed.toCharArray();
            int extra;
            int dif = Trimmed.length() - 10;
            for (int i = dif; i < Trimmed.length(); i++) {
                extra = i - dif;
                number[extra] = number[i];
            }
            for (int i = 10; i < Trimmed.length(); i++) {
                number[i] = ' ';
            }
            finalNumber = valueOf(number);
        }
        if (!TextUtils.isEmpty(finalNumber)) {
            return finalNumber.trim();
        } else {
            return num;
        }
    }

    public static void setCustomBlackToastBar(Activity context, String text) {
        View layout = context.getLayoutInflater().inflate(R.layout.custom_toast_black, (ViewGroup) context.findViewById(R.id.custom_toast_layout));
        Toast toast = new Toast(context);
        TextView textView = (TextView) layout.findViewById(R.id.tvTitle);
        textView.setText(text);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER, 0, 82);
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setView(layout);
        toast.show();
    }

    public static GradientDrawable getBorderWithColor(String radius, String color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(Float.parseFloat(radius));
        shape.setColor(Color.parseColor(color));
        return shape;
    }

    public static Spanned getConvertHtml(String text) {
        text = text.replace("<br>", "").replace("<li>", "<br>&#8226; ").replace("</li>", "");
        return HtmlCompat.fromHtml(text, HtmlCompat.FROM_HTML_MODE_LEGACY);
    }

    public static Drawable getDrawable(Activity context, int draw) {
        Drawable drawable = null;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN) {
            drawable = ContextCompat.getDrawable(context, draw);
        } else {
            drawable = ContextCompat.getDrawable(context, draw);
        }
        return drawable;
    }

    public static Locale getLocaleLanguage() {
        Locale locale = new Locale(Constants.Hindi_Language_code);
        if (FieldApp.getDefaultLanguage().equalsIgnoreCase(LocaleManager.GUJARATI)) {
            locale = new Locale("gu", "IN");
        } else if (FieldApp.getDefaultLanguage().equalsIgnoreCase(LocaleManager.MARATHI)) {
            locale = new Locale("mr", "IN");
        } else {
            locale = new Locale("hi", "IN");
        }
        return locale;
    }

    public static float convertDpToPixel(float dp, Context context) {
        Resources resources = context.getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        float px = dp * ((float) metrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT);
        return px;
    }

    public static String getString(JSONArray array) {
        String result = "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < array.length(); i++) {
            try {
                sb.append(array.getString(i)).append(", ");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        result = sb.deleteCharAt(sb.length() - 2).toString();
        return result;
    }

    public static int getDaysDifference(Date fromDate, Date toDate) {
        if (fromDate == null || toDate == null) return 0;

        return (int) ((toDate.getTime() - fromDate.getTime()) / (1000 * 60 * 60 * 24));
    }

    public static boolean doubleTapCheck(long mLastLongClick) {
        if (SystemClock.elapsedRealtime() - mLastLongClick < 1000) {
            return true;
        } else {
            return false;
        }
    }

    public static SpannableString spannableStr(String text, int start, int end) {
        SpannableString spannableString = new SpannableString(text);
        ForegroundColorSpan foregroundSpan = new ForegroundColorSpan(Color.rgb(241, 106, 48));
//        BackgroundColorSpan backgroundSpan = new BackgroundColorSpan(Color.YELLOW);
        spannableString.setSpan(foregroundSpan, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
//        spannableString.setSpan(backgroundSpan, 3, spannableString.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

        spannableString.setSpan(new RelativeSizeSpan(1.2f), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        return spannableString;
    }

//    public static void showSnackBar(View view, String message) {
//        CustomSnackbar customSnackbar = CustomSnackbar.make((ViewGroup) view, CustomSnackbar.LENGTH_LONG);
//        View view1 = customSnackbar.getView();
//        customSnackbar.getView().setPadding(0, 0, 0, 0);
//        AppCompatTextView appCompatTextView = view1.findViewById(R.id.snackbar_text);
//        appCompatTextView.setText(message);
//        customSnackbar.show();
//    }

    public static void showSnackBar(View view, String message) {
        Snackbar snackbar = Snackbar.make(view, message, Snackbar.LENGTH_LONG);
//        snackbar.setAnimationMode(Snackbar.ANIMATION_MODE_FADE);
        View sbView = snackbar.getView();
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) sbView.getLayoutParams();
        params.gravity = Gravity.TOP;
        sbView.setLayoutParams(params);
        sbView.setBackgroundColor(Color.RED); // Optional
        snackbar.show();
    }

    public static void showSnackBarGreen(View view, String message) {
        CustomSnackbarGreen customSnackbar = CustomSnackbarGreen.make((ViewGroup) view, CustomSnackbar.LENGTH_LONG);
        View view1 = customSnackbar.getView();
        customSnackbar.getView().setPadding(0, 0, 0, 0);
        AppCompatTextView appCompatTextView = view1.findViewById(R.id.snackbar_text_green);
        appCompatTextView.setText(message);
        customSnackbar.show();
    }

    public static void setLocale(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        context.getResources().updateConfiguration(config, context.getResources().getDisplayMetrics());
    }

    @SuppressLint("HardwareIds")
    public static String getDeviceid(Context con) {
        String deviceId = "";
        deviceId = Settings.Secure.getString(con.getContentResolver(), Settings.Secure.ANDROID_ID);
        return deviceId;
    }

    public static String milliSecondsToDateFormat(long millis, String dateFormat) {
        SimpleDateFormat formatter = new SimpleDateFormat(dateFormat, Locale.US);
        String dateString = formatter.format(new Date(millis));
        return dateString;
    }

    public static boolean isValidEmail(String email) {
        Pattern pattern;
        Matcher matcher;
        final String EMAIL_PATTERN = "^[_A-Za-z0-9-]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
        pattern = Pattern.compile(EMAIL_PATTERN);
        matcher = pattern.matcher(email);
        return matcher.matches();
    }

    public static void showKeyboard(Activity activity, View view) {
        InputMethodManager inputMethodManager = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        inputMethodManager.toggleSoftInputFromWindow(view.getApplicationWindowToken(), InputMethodManager.SHOW_FORCED, 0);
    }

    public static void showKeyboardview(Activity activity, View view) {
        InputMethodManager inputMethodManager = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        inputMethodManager.toggleSoftInputFromWindow(view.getApplicationWindowToken(), InputMethodManager.SHOW_IMPLICIT, 0);
    }

    public static void hideKeyboard(Activity activity) {
        View view = activity.getCurrentFocus();
        InputMethodManager methodManager = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (view != null && methodManager != null) {
            methodManager.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
        }
    }

    public static void hideKeyboardFrom(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        imm.toggleSoftInput(InputMethodManager.HIDE_IMPLICIT_ONLY, 0);
    }

    public static String getGooglePhotoImagePath(Bitmap bitmap, Activity contex) {
        String mCurrentPhotoPath = "";
        String fileName = "google_image" + ".JPEG";
        ContentValues values = new ContentValues();

        values.put(MediaStore.Images.Media.TITLE, fileName);
        values.put(MediaStore.Images.Media.DATE_ADDED, System.currentTimeMillis());
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");

        File folder = null;
        if (Build.VERSION.SDK_INT >= 29) {
            folder = new File(contex.getExternalFilesDir(null) + File.separator + ".GooglePhoto");
        } else {
            if (Build.VERSION.SDK_INT >= 26) {
                folder = new File(Environment.getExternalStorageDirectory(), ".GooglePhoto");
            } else {
                folder = new File(Environment.getExternalStorageDirectory() + File.separator + ".GooglePhoto");
            }
        }
        folder.mkdir();
        File file = new File(folder, fileName);
        if (file.exists()) {
            file.delete();
        }
        mCurrentPhotoPath = file.getAbsolutePath();
        // get a Uri for the location to save the file
        Uri uri = contex.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        try {
            FileOutputStream outStream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outStream);
            outStream.flush(); // empty the buffer
            outStream.close(); // close the stream
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
                File f = new File("file://" + Environment.getExternalStorageDirectory());
                Uri contentUri = Uri.fromFile(f);
                mediaScanIntent.setData(contentUri);
                contex.sendBroadcast(mediaScanIntent);
                MediaScannerConnection.scanFile(contex, new String[]{file.getPath()}, new String[]{"image/jpeg"}, null);
            } else {
                contex.sendBroadcast(new Intent(Intent.ACTION_MEDIA_MOUNTED, uri));
                MediaScannerConnection.scanFile(contex, new String[]{file.getPath()}, new String[]{"image/jpeg"}, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return mCurrentPhotoPath;
    }

    public static Bitmap getBitmapFromUri(Uri uri, Activity contex) throws IOException {
        ParcelFileDescriptor parcelFileDescriptor = contex.getContentResolver().openFileDescriptor(uri, "r");
        FileDescriptor fileDescriptor = parcelFileDescriptor.getFileDescriptor();
        Bitmap image = BitmapFactory.decodeFileDescriptor(fileDescriptor);
        parcelFileDescriptor.close();
        return image;
    }

    public static Drawable getAssetsKeywordImage(Activity activity, String path) {
        Drawable drawable = null;
        InputStream inputStream = null;
        try {
            inputStream = activity.getAssets().open(path);
            drawable = Drawable.createFromStream(inputStream, null);
        } catch (Exception e) {
            e.printStackTrace();
            drawable = null;
        }

        if (drawable == null) {
            drawable = ContextCompat.getDrawable(activity, R.mipmap.ic_launcher);
        }

        return drawable;
    }

    public static Spanned fromHtml(String source) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return Html.fromHtml(source, Html.FROM_HTML_MODE_LEGACY);
        } else {
            return Html.fromHtml(source);
        }
    }

    public static int getRandomColor(int pos) {
        int color = 0xffFFF3E0;
        try {
            if (pos == 0) {
                color = Color.argb(255, 126, 215, 255);
            } else if (pos == 1) {
                color = Color.argb(255, 143, 97, 222);
            } else if (pos == 2) {
                color = Color.argb(255, 242, 206, 105);
            } else if (pos == 3) {
                color = Color.argb(255, 143, 97, 222);
            } else if (pos == 4) {
                color = Color.argb(255, 126, 215, 255);
            } else if (pos == 5) {
                color = Color.argb(255, 185, 194, 131);
            } else if (pos == 6) {
                color = Color.argb(255, 196, 162, 252);
            } else {
                color = Color.argb(255, 196, 162, 252);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return color;
    }

    public static File getFile() {
        File mediaStorageDir = new File(Environment.getExternalStorageDirectory() + "/Android/data/" + FieldApp.fieldApp.getApplicationContext().getPackageName() + "/Salah");

        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) {
                return null;
            }
        }
        File mediaFile;
        String mImageName = "_banner.JPEG";
        mediaFile = new File(mediaStorageDir.getPath() + File.separator + mImageName);
        return mediaFile;
    }

    public static void setLastAppOpenTime(SharedPreferences sharedPreferences) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            Date dateformat = new Date(System.currentTimeMillis());
            String date = dateFormat.format(dateformat);
            Log.d("App Open Time: ", date);
            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_LastLoginTime, "" + date);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean validCellPhone(String number) {
        return android.util.Patterns.PHONE.matcher(number).matches();
    }

    public static String generateSixDigitId() {
        int number = new Random().nextInt(900000) + 100000; // ensures 6 digits, range 100000–999999
        return String.valueOf(number);
    }

    public static void viewXlsxFile(Activity activity, String downloadXlsxName) {
        try {
            File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), downloadXlsxName);
            Uri uri = FileProvider.getUriForFile(activity, activity.getPackageName() + ".fileprovider", file);

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(activity, R.string.str_no_app_found_to_open_this_file, Toast.LENGTH_SHORT).show();
        }
    }


    public static String getDayFromDateString(String stringDate) {
        String day = "";
        SimpleDateFormat inFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Date date = null;
        try {
            date = inFormat.parse(stringDate);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        SimpleDateFormat outFormat = new SimpleDateFormat("EEE", Locale.getDefault());
        day = outFormat.format(date);
        return day;
    }

    public static ArrayList<String> getStartEndCustomizeDate() {
        ArrayList<String> dateList = new ArrayList<String>();
        for (int i = 0; i < 6; i++) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Calendar currentCal = Calendar.getInstance();
            currentCal.add(Calendar.DATE, i);
            String toDate = dateFormat.format(currentCal.getTime());
            dateList.add(toDate);
        }
        return dateList;
    }

    public static boolean isWithinWorkingHours() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY); // 24-hour format
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK); // Sunday = 1, Saturday = 7
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int month = calendar.get(Calendar.MONTH) + 1; // Months are 0-based in Java

        // Bypass if it's Saturday (7) or Sunday (1)
//        if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
        if (dayOfWeek == Calendar.SUNDAY) {
            return false;
        }

        // Define holidays as "MM-DD" format
        Set<String> holidays = new HashSet<>();
        holidays.add("01-01"); // New Year's Day
        holidays.add("07-04"); // Independence Day
        holidays.add("12-25"); // Christmas

        String today = String.format("%02d-%02d", month, day);

        // Bypass if today is a holiday
        if (holidays.contains(today)) {
            return false;
        }

        // Check if time is between 7 AM and 4 PM
        return hour >= 7 && hour < 16;
    }

    public static String getAfterWeekDate() {
        String date = "";
        try {
            Date dateformat = new Date(System.currentTimeMillis());
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(dateformat);
            calendar.add(Calendar.DAY_OF_YEAR, -7);
            Date newDate = calendar.getTime();
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
            date = dateFormat.format(newDate);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return date;
    }

    public static String getCurrentDate() {
        String date = "";
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
            Date dateformat = new Date(System.currentTimeMillis());
            date = dateFormat.format(dateformat);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return date;
    }

    public static String getCurrentDDMM() {
        String date = "";
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("ddMM", Locale.US);
            Date dateformat = new Date(System.currentTimeMillis());
            date = dateFormat.format(dateformat);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Log.d("DDMM", "" + date);
        return date;
    }

    public static String getCurrentTime() {
        String time = "";
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss", Locale.US);
            Date dateformat = new Date(System.currentTimeMillis());
            time = dateFormat.format(dateformat);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return time;
    }

    public static String getCurrentHours() {
        String time = "";
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("HH", Locale.US);
            Date dateformat = new Date(System.currentTimeMillis());
            time = dateFormat.format(dateformat);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return time;
    }

    public static String getCurrentDateTime() {
        String dateTime = "";
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            Date dateformat = new Date(System.currentTimeMillis());
            dateTime = dateFormat.format(dateformat);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dateTime;
    }

    public static String loadJSONFromAsset(Context context, String filename) {
        String json = null;
        try {
            InputStream is = context.getAssets().open(filename);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return json;
    }

    public static String compressImage(Activity context, String imageUri) {
        long kilobyte = 1024;
        long megabyte = kilobyte * 1024;

        File file = new File(imageUri);
        if (file.length() > 0) {
            Log.v("image Size: ", "" + file.length());
            long size = file.length() / megabyte;
            Log.v("image Size: ", "" + size);
            if (size < 2) {
                return imageUri;
            }
        }

        String filePath = getRealPathFromURI(context, imageUri);
        Bitmap scaledBitmap = null;

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        Bitmap bmp = BitmapFactory.decodeFile(filePath, options);

        int actualHeight = options.outHeight;
        int actualWidth = options.outWidth;

//      max Height and width values of the compressed image is taken as 816x612
//        float maxHeight = 1500.0f;
//        float maxWidth = 1300.0f;
        float maxHeight = actualWidth;
        float maxWidth = actualHeight;
        float imgRatio = actualWidth / actualHeight;
        float maxRatio = maxWidth / maxHeight;

//      width and height values are set maintaining the aspect ratio of the image
        if (actualHeight > maxHeight || actualWidth > maxWidth) {
            if (imgRatio < maxRatio) {
                imgRatio = maxHeight / actualHeight;
                actualWidth = (int) (imgRatio * actualWidth);
                actualHeight = (int) maxHeight;
            } else if (imgRatio > maxRatio) {
                imgRatio = maxWidth / actualWidth;
                actualHeight = (int) (imgRatio * actualHeight);
                actualWidth = (int) maxWidth;
            } else {
                actualHeight = (int) maxHeight;
                actualWidth = (int) maxWidth;
            }
        }

//      setting inSampleSize value allows to load a scaled down version of the original image
        options.inSampleSize = calculateInSampleSize(options, actualWidth, actualHeight);

//      inJustDecodeBounds set to false to load the actual bitmap
        options.inJustDecodeBounds = false;

//      this options allow android to claim the bitmap memory if it runs low on memory
        options.inPurgeable = true;
        options.inInputShareable = true;
        options.inTempStorage = new byte[16 * 1024];

        try {
//          load the bitmap from its path
            bmp = BitmapFactory.decodeFile(filePath, options);
        } catch (OutOfMemoryError exception) {
            exception.printStackTrace();

        }
        try {
            scaledBitmap = Bitmap.createBitmap(actualWidth, actualHeight, Bitmap.Config.ARGB_8888);
        } catch (OutOfMemoryError exception) {
            exception.printStackTrace();
        }

        float ratioX = actualWidth / (float) options.outWidth;
        float ratioY = actualHeight / (float) options.outHeight;
        float middleX = actualWidth / 2.0f;
        float middleY = actualHeight / 2.0f;

        Matrix scaleMatrix = new Matrix();
        scaleMatrix.setScale(ratioX, ratioY, middleX, middleY);

        Canvas canvas = new Canvas(scaledBitmap);
        canvas.setMatrix(scaleMatrix);
        canvas.drawBitmap(bmp, middleX - bmp.getWidth() / 2, middleY - bmp.getHeight() / 2, new Paint(Paint.FILTER_BITMAP_FLAG));

//      check the rotation of the image and display it properly
        ExifInterface exif;
        try {
            exif = new ExifInterface(filePath);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, 0);
            Log.v("EXIF", "Exif: " + orientation);
            Matrix matrix = new Matrix();
            if (orientation == 6) {
                matrix.postRotate(90);
                Log.v("EXIF", "Exif: " + orientation);
            } else if (orientation == 3) {
                matrix.postRotate(180);
                Log.v("EXIF", "Exif: " + orientation);
            } else if (orientation == 8) {
                matrix.postRotate(270);
                Log.v("EXIF", "Exif: " + orientation);
            }
            scaledBitmap = Bitmap.createBitmap(scaledBitmap, 0, 0, scaledBitmap.getWidth(), scaledBitmap.getHeight(), matrix, true);
        } catch (IOException e) {
            e.printStackTrace();
        }

        FileOutputStream out = null;
        String filename = getFilename(context);
        try {
            out = new FileOutputStream(filename);
//          write the compressed bitmap at the destination specified by filename.
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        Log.v("Compress Image:", "" + filename);
        return filename;
    }

    public static String getFilename(Activity activity) {
        File file = new File(Environment.getExternalStorageDirectory().getPath(), "Rongo/Images");
        if (!file.exists()) {
            file.mkdirs();
        }
        String uriSting = (file.getAbsolutePath() + "/" + System.currentTimeMillis() + ".JPEG");
        return uriSting;
    }

    public static String getRealPathFromURI(Activity context, String contentURI) {
        Uri contentUri = Uri.parse(contentURI);
        Cursor cursor = context.getContentResolver().query(contentUri, null, null, null, null);
        if (cursor == null) {
            return contentUri.getPath();
        } else {
            cursor.moveToFirst();
            int index = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA);
            return cursor.getString(index);
        }
    }

    public static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int heightRatio = Math.round((float) height / (float) reqHeight);
            final int widthRatio = Math.round((float) width / (float) reqWidth);
            inSampleSize = heightRatio < widthRatio ? heightRatio : widthRatio;
        }
        final float totalPixels = width * height;
        final float totalReqPixelsCap = reqWidth * reqHeight * 2;
        while (totalPixels / (inSampleSize * inSampleSize) > totalReqPixelsCap) {
            inSampleSize++;
        }
        return inSampleSize;
    }

    private int getAppInstallTimeHours(Activity mContext) {
        int hours = 0;
        try {
            PackageManager pm = mContext.getPackageManager();
            PackageInfo packageInfo = pm.getPackageInfo("com.fieldapp", PackageManager.GET_PERMISSIONS);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);

            String installTime = dateFormat.format(new Date(packageInfo.firstInstallTime));
            Log.d("Application Class", "Installed: " + installTime);

            String updateTime = dateFormat.format(new Date(packageInfo.lastUpdateTime));
            Log.d("Application Class", "Updated: " + updateTime);

            Date date1 = dateFormat.parse(installTime);
            Date date2 = new Date(System.currentTimeMillis());

            long mills = date2.getTime() - date1.getTime();
            hours = (int) (mills / (1000 * 60 * 60));
            Log.d("Application Class", "hours: " + hours);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return hours;
    }

    public static String saveImage(Activity activity, Bitmap myBitmap) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        myBitmap.compress(Bitmap.CompressFormat.JPEG, 90, bytes);
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String imageFileName = "JPEG_" + timeStamp + "_";
            File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
            if (!storageDir.exists()) {
                storageDir.mkdirs();
            }
            File f = new File(storageDir, Calendar.getInstance().getTimeInMillis() + ".jpg");
            f.createNewFile();   //give read write permission
            FileOutputStream fo = new FileOutputStream(f);
            fo.write(bytes.toByteArray());
            MediaScannerConnection.scanFile(activity, new String[]{f.getPath()}, new String[]{"image/jpeg"}, null);
            fo.close();
            Log.d("TAG", "File Saved::--->" + f.getAbsolutePath());
            return f.getAbsolutePath();
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        return "";
    }

    private String getCurrentDay() {
        Calendar calendar = Calendar.getInstance();
        Date date = calendar.getTime();
        String day = new SimpleDateFormat("EEEE", Locale.US).format(date.getTime());
        System.out.println(day);
        return day;
    }

    private String getExpectedDays(String exSowingDate) {
        String day = "0";
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.US);
            Date c = Calendar.getInstance().getTime();
            if (!TextUtils.isEmpty(exSowingDate)) {
                Log.d("Application Class", "exSowingDate: " + exSowingDate);
                Date date1 = dateFormat.parse(exSowingDate);
                Date date2 = dateFormat.parse(dateFormat.format(c.getTime()));
                Log.d("Application Class", "date2 day: " + date2);

                day = valueOf(printDifference(date2, date1));
                Log.d("getExpectedDays", "day: " + day);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return day;
    }

    public long printDifference(Date startDate, Date endDate) {
        //milliseconds
        long different = endDate.getTime() - startDate.getTime();

        System.out.println("startDate : " + startDate);
        System.out.println("endDate : " + endDate);
        System.out.println("different : " + different);

        long secondsInMilli = 1000;
        long minutesInMilli = secondsInMilli * 60;
        long hoursInMilli = minutesInMilli * 60;
        long daysInMilli = hoursInMilli * 24;

        long elapsedDays = different / daysInMilli;
        different = different % daysInMilli;
        System.out.println("elapsedDays : " + elapsedDays);

        long elapsedHours = different / hoursInMilli;
        different = different % hoursInMilli;
        long elapsedMinutes = different / minutesInMilli;
        return elapsedDays;
    }

    public static boolean isJSONValid(String test) {
        try {
            new JSONObject(test);
        } catch (JSONException ex) {
            try {
                new JSONArray(test);
            } catch (JSONException ex1) {
                return false;
            }
        }
        return true;
    }

    public static String getDefaultSmsAppPackageName(@NonNull Context context) {
        String defaultSmsPackageName;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            defaultSmsPackageName = Telephony.Sms.getDefaultSmsPackage(context);
            return defaultSmsPackageName;
        } else {
            Intent intent = new Intent(Intent.ACTION_VIEW).addCategory(Intent.CATEGORY_DEFAULT).setType("vnd.android-dir/mms-sms");
            final List<ResolveInfo> resolveInfos = context.getPackageManager().queryIntentActivities(intent, 0);
            if (resolveInfos != null && !resolveInfos.isEmpty())
                return resolveInfos.get(0).activityInfo.packageName;
        }
        return null;
    }

}
