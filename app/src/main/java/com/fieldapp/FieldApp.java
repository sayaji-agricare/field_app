package com.fieldapp;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.database.CursorWindow;
import android.os.Build;
import android.os.StrictMode;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;

import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;

import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleHelper;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.controller.SharedPreferencesUtils;
import com.fieldapp.data.AppOpenData;
import com.fieldapp.database.AppDatabase;
import com.fieldapp.network.DroidListener;
import com.fieldapp.network.DroidNet;
import com.fieldapp.services.RetrofitClient;
import com.fieldapp.speech.Speech;
import com.fieldapp.utilities.ExceptionHandler;
import com.fieldapp.utilities.InternetConnection;
import com.google.firebase.FirebaseApp;

import org.json.JSONObject;

import java.lang.reflect.Field;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FieldApp extends MultiDexApplication implements DroidListener {

    public static FieldApp fieldApp;
    public static Context mContext;
    public static AppDatabase appDatabase;
    public static SharedPreferences sharedPreferences;
    public static AppOpenData mAppOpenData = new AppOpenData();
    public DroidNet mDroidNet;
    public static boolean isConnected, isTrackAPI = true;

    public static synchronized FieldApp getInstance() {
        return fieldApp;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            appDatabase = AppDatabase.getDatabase(this);
            sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
            mContext = getApplicationContext();
            fieldApp = this;
            DroidNet.init(this);
            mDroidNet = DroidNet.getInstance();
            mDroidNet.addInternetConnectivityListener(this);

            Speech.init(mContext);
            Speech.getInstance().setLocale(Functions.getLocaleLanguage());
            LocaleManager.setNewLocale(mContext, getDefaultLanguage());

            /*
             * Update Database memory Capacity 10MB for load data
             * */
            Field field = CursorWindow.class.getDeclaredField("sCursorWindowSize");
            field.setAccessible(true);
            field.set(null, 10 * 1024 * 1024); // 10MB

            StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
            StrictMode.setVmPolicy(builder.build());

            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().detectUnsafeIntentLaunch().build());
            }

            Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(this));

            Functions.setLocale(mContext, FieldApp.getDefaultLanguage());
            LocaleManager.setNewLocale(mContext, getDefaultLanguage());
            LocaleHelper.setLocale(this, LocaleHelper.getLanguage(this));

            FirebaseApp.initializeApp(this);

            setAppOpenData();
            reportAppError();

            if (InternetConnection.checkConnectionForFasl(this)) {
                getRequestProtocol();
                SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_NetworkType, "" + InternetConnection.getNetworkClass(mContext));
                SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_NetworkSpeed, "" + InternetConnection.getNetworkSpeed(mContext));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setAppOpenData() {
        try {
            TelephonyManager telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
            mAppOpenData.mPackageInfo = this.getPackageManager().getPackageInfo(getPackageName(), 0);
            mAppOpenData.setCurrentAppVersion(mAppOpenData.getmPackageInfo().versionName);
            mAppOpenData.setAndroidId("" + Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID));
            mAppOpenData.setmBrand(Build.BRAND);
            mAppOpenData.setmModel(Build.MODEL);
            mAppOpenData.setmDeviceType("Android");
            mAppOpenData.setmOsVersion(Build.VERSION.RELEASE);
            mAppOpenData.setmInterNetConnection(InternetConnection.getNetworkClass(this));
//            mAppOpenData.setmDeviceId("" + telephonyManager.getDeviceId());
            mAppOpenData.setmDeviceId("");
        } catch (Exception e1) {
            e1.printStackTrace();
        }
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
//        super.attachBaseContext(LocaleManager.setLocale(base));
        MultiDex.install(this);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        LocaleManager.setLocale(this);
    }

    /*
     * TODO App Language Change Function
     * */
    public static void setDefaultLocale(Activity mContext, @LocaleManager.LocaleDef String language) {
        if (TextUtils.isEmpty(language)) {
            language = LocaleManager.HINDI;
        }

        LocaleManager.setNewLocale(mContext, language);
        Locale.setDefault(new Locale(language));
        Functions.setLocale(mContext, language);

        Intent intent = new Intent(mContext, LaunchActivity.class);
        intent.putExtra("fromLaunch", "A");
        mContext.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
        mContext.finish();
    }

    public static String getProtocol() {
        return sharedPreferences.getString(Constants.SharedPreference_Protocol, mContext.getResources().getString(R.string.domain));
    }

    public static String getFCMToken() {
        return sharedPreferences.getString(Constants.SharedPreference_FCM_TOKEN, "");
    }

    public static String getUserId() {
        return sharedPreferences.getString(Constants.SharedPreference_UserId, "");
    }

    public static String getUserPic() {
        return sharedPreferences.getString(Constants.SharedPreference_profile_picture, "");
    }

    public static String getLatitute() {
        return sharedPreferences.getString(Constants.SharedPreferences_Latitude, "");
    }

    public static String getLongitude() {
        return sharedPreferences.getString(Constants.SharedPreferences_Longitude, "");
    }

    public static String getUserFullName() {
        return sharedPreferences.getString(Constants.SharedPreference_First_Name, "User") + " " + sharedPreferences.getString(Constants.SharedPreference_Last_Name, "");
    }

    public static String getUserNumber() {
        return sharedPreferences.getString(Constants.SharedPreference_MOBILE_NO, "");
    }

    public static String getDefaultLanguage() {
        return sharedPreferences.getString(Constants.SharedPreference_Default_Language, LocaleManager.ENGLISH);
    }

    public static String getAppVersion() {
        try {
            PackageInfo pInfo = mContext.getPackageManager().getPackageInfo(mContext.getPackageName(), 0);
            return pInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "0";
        }
    }

    public static int getAppVersionCode() {
        try {
            PackageInfo pInfo = mContext.getPackageManager().getPackageInfo(mContext.getPackageName(), 0);
            return pInfo.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static void getRequestProtocol() {
        try {
            RetrofitClient.getInstance().getApi().getRequestProtocol(FieldApp.getDefaultLanguage(), FieldApp.getAppVersion(), Functions.getDeviceid(mContext)).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    try {
                        String r = response.body().string();
//                        Log.e("getRequestProtocol", "= getRequestProtocol = " + r);
                        if (!TextUtils.isEmpty(r)) {
                            JSONObject jsonObject = new JSONObject(r);
                            if (jsonObject != null && jsonObject.length() > 0) {
                                String data = jsonObject.optString("data");
//                                Log.e("getRequestProtocol", "= data = " + data);
                                if (!TextUtils.isEmpty(data)) {
                                    SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Protocol, "" + data);
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void reportAppError() {
        try {
            String error = sharedPreferences.getString(Constants.SharedPreference_Error_Log, "");
            if (!TextUtils.isEmpty(error)) {
                RetrofitClient.getInstance().getApi().reportAppError(FieldApp.getDefaultLanguage(), FieldApp.getAppVersion(), FieldApp.getUserId(), error).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Error_Log, "");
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

    public static void sendEmail(Context mContext, String error) {
        try {
            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Error_Log, "" + error.toString());
            reportAppError();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void logoutUser() {
        if (InternetConnection.checkConnectionForFasl(mContext)) {
            RetrofitClient.getInstance().getApi().logoutTrigger(FieldApp.getDefaultLanguage(), FieldApp.getAppVersion(), Functions.getDeviceid(mContext), FieldApp.getFCMToken(), FieldApp.getUserId(), "").enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    FieldApp.sendEmail(FieldApp.getInstance(), t.getMessage().toString());
                }
            });
        }
    }

    public static void getMasterData() {
        try {
            if (InternetConnection.checkConnectionForFasl(mContext)) {
                RetrofitClient.getInstance().getApi().getMasterData(FieldApp.getDefaultLanguage(), FieldApp.getAppVersion(),
                        Functions.getDeviceid(mContext), getUserId(), "0").enqueue(new Callback<ResponseBody>() {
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
                                            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreferences_videoList, "" + jData.optString("tutorial_page"));
                                            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Master_Data_Version, "" + jData.optString("master_data_version"));
                                            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_HOW_USE_VIDEO_URL, "" + jData.optString("tutorial_url"));
                                            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Master_DATA, "" + jData);
                                            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreferences_SurveyMasterData, "" + jData.optString("farmer_data"));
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

    public static void updateDebugInfo(Activity activity) {
        if (!InternetConnection.checkConnection(activity)) return;

        try {
            RetrofitClient.getInstance().getApi().updateDebugInfo(FieldApp.getDefaultLanguage(),
                    Functions.getDeviceid(activity), FieldApp.getAppVersion(), FieldApp.getUserId()).enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                }
            });

            Intent intent = new Intent();
            intent.putExtra("MSG", "Y");
            intent.setAction(Constants.BROADCAST_RECEIVER.UPDATE_DATA);
            activity.sendBroadcast(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onInternetConnectivityChanged(boolean isConnected) {
        this.isConnected = isConnected;
        Log.v("onInternetChanged", "" + isConnected);
        if (isConnected) {
            if (!TextUtils.isEmpty(FieldApp.getUserId())) {
                isTrackAPI = true;
            }
        }
    }

}
