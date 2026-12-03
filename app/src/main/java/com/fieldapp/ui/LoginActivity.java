package com.fieldapp.ui;

import static com.fieldapp.FieldApp.mAppOpenData;
import static com.fieldapp.FieldApp.sharedPreferences;
import static com.fieldapp.utilities.AppSignatureHelper.hash;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.fieldapp.FieldApp;
import com.fieldapp.LaunchActivity;
import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.controller.SharedPreferencesUtils;
import com.fieldapp.otp.MySMSBroadcastReceiver;
import com.fieldapp.otp.OtpView;
import com.fieldapp.services.RetrofitClient;
import com.fieldapp.utilities.InternetConnection;
import com.google.android.gms.auth.api.phone.SmsRetriever;
import com.google.android.gms.auth.api.phone.SmsRetrieverClient;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity implements MySMSBroadcastReceiver.Listener {

    EditText phone_input;
    OtpView ediTextOTP;
    Button login_btn;
    String mobileNumber = "", is_skip_verif = "", fromOTP = "", networkType = Constants.NETWORK_TYPE;
    LinearLayout llOTPView;
    long mLastLongClick = 0;

    MySMSBroadcastReceiver mySMSBroadcastReceiver = new MySMSBroadcastReceiver();

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    protected void onCreate(Bundle savedInstanceState) {
        Functions.setLocale(LoginActivity.this, FieldApp.getDefaultLanguage());
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        phone_input = findViewById(R.id.phone_input);
        llOTPView = findViewById(R.id.llOTPView);
        ediTextOTP = findViewById(R.id.ediTextOTP);

        login_btn = findViewById(R.id.login_btn);
        login_btn.setText(R.string.str_login_now);
        login_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (fieldsValidation()) {
                    if (InternetConnection.checkConnection(LoginActivity.this)) {
                        if (!TextUtils.isEmpty(fromOTP)) {
                            login_btn.setText(R.string.str_verify_otp);
                            if (validate()) {
                                verifyOTP();
                            }
                        } else {
                            login_btn.setText(R.string.str_login_now);
                            LoginApi();
                        }
                    }
                }
            }
        });
    }

    boolean validate() {
        if (TextUtils.isEmpty(phone_input.getText().toString().trim())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.please_enter_your_number));
            return false;
        }
        if (TextUtils.isEmpty(ediTextOTP.getText().toString().trim())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_please_enter_otp));
            return false;
        }
        if (!TextUtils.isEmpty(fromOTP)) {
            if (!ediTextOTP.getText().toString().trim().equalsIgnoreCase(fromOTP)) {
                if (!ediTextOTP.getText().toString().trim().equalsIgnoreCase(Functions.getCurrentDDMM())) {
                    Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_please_enter_valid_otp));
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Get all the app signatures for the current package
     *
     * @return
     */
    public ArrayList<String> getAppSignatures() {
        ArrayList<String> appCodes = new ArrayList<>();
        try {
            // Get all package signatures for the current package
            String packageName = getPackageName();
            PackageManager packageManager = getPackageManager();
            Signature[] signatures = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES).signatures;

            // For each signature create a compatible hash
            for (Signature signature : signatures) {
                String hash = hash(packageName, signature.toCharsString());
                if (hash != null) {
                    appCodes.add(String.format("%s", hash));
                    Log.v("OTP HASHTAG", hash);
                }
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.v("TAG", "Unable to find package to obtain hash.", e);
        }
        return appCodes;
    }

    void getSMS() {
        Log.v("getAppSignatures", "" + getAppSignatures());
        SmsRetrieverClient client = SmsRetriever.getClient(this /* context */);
        Task<Void> task = client.startSmsRetriever();
        task.addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                mySMSBroadcastReceiver.bindListener(LoginActivity.this);
                ContextCompat.registerReceiver(LoginActivity.this, mySMSBroadcastReceiver, new IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION), ContextCompat.RECEIVER_NOT_EXPORTED);
            }
        });

        task.addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.v("TImeout", "onFailure()");
            }
        });
    }

    @Override
    public void onSMSReceived(String otp) {
        try {
            ediTextOTP.setText("");
            ediTextOTP.setText(otp);
//            if (validate()) {
//                if (InternetConnection.checkConnection(LoginActivity.this)) {
//                    verifyOTP();
//                }
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onTimeOut() {
        Log.v("Timeout", "onTimeOut()");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
//        activity.unregisterReceiver(mySMSBroadcastReceiver);
    }

    boolean fieldsValidation() {
        if (TextUtils.isEmpty(phone_input.getText().toString().trim())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_your_phone_number));
            return false;
        }
        if (!TextUtils.isEmpty(phone_input.getText().toString().trim()) && phone_input.getText().toString().trim().length() < 10) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_your_valid_phone_number));
            return false;
        }
        if (!TextUtils.isEmpty(phone_input.getText().toString().trim()) && !Functions.validCellPhone(phone_input.getText().toString().trim())) {
            Functions.showSnackBar(findViewById(android.R.id.content), getString(R.string.str_enter_your_valid_phone_number));
            return false;
        }
        return true;
    }

    JSONArray getDeviceInfoJson() {
        JSONArray jsonArray = new JSONArray();
        try {
            JSONObject obj = new JSONObject();
            obj.put("model_no_name", mAppOpenData.getmModel());
            obj.put("device_os", mAppOpenData.getmOsVersion());
            obj.put("device_brand_name", mAppOpenData.getmBrand());
            obj.put("device_id", mAppOpenData.getAndroidId());
            jsonArray.put(obj);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return jsonArray;
    }

    void LoginApi() {
        try {
            mobileNumber = phone_input.getText().toString();
            networkType = sharedPreferences.getString(Constants.SharedPreference_NetworkType, networkType);
            Functions.hideKeyboardFrom(LoginActivity.this, ediTextOTP);

            if (InternetConnection.checkConnection(LoginActivity.this)) {
                RetrofitClient.getInstance().getApi().login(getDeviceInfoJson().toString(), FieldApp.getAppVersion(), Functions.getDeviceid(this),
                        FieldApp.getFCMToken(), phone_input.getText().toString(), "", networkType).enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        try {
                            if (!TextUtils.isEmpty(response.toString()) && response != null) {
                                String responseStr = response.body().string();
                                if (!TextUtils.isEmpty(responseStr)) {
                                    JSONObject jb = new JSONObject(responseStr);
                                    if (jb.optString("status_code").equalsIgnoreCase("0")) {
                                        Functions.showSnackBar(findViewById(android.R.id.content), TextUtils.htmlEncode(jb.optString("message")));
                                    } else {
                                        if (jb != null && jb.length() > 0) {
                                            JSONObject jData = jb.optJSONObject("data");
                                            if (jData != null && jData.length() > 0) {
                                                SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                                                        Constants.SharedPreference_UserId, jData.optString("user_id"));
//                                                SharedPreferencesUtils.storeStateOfString(sharedPreferences,
//                                                        Constants.SharedPreference_UserId,"17");
                                                SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                                                        Constants.SharedPreference_First_Name, jData.optString("first_name"));
                                                SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                                                        Constants.SharedPreference_Last_Name, jData.optString("last_name"));
                                                SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                                                        Constants.SharedPreference_Created_On, jData.optString("created_on"));
                                                SharedPreferencesUtils.storeStateOfString(sharedPreferences,
                                                        Constants.SharedPreference_MOBILE_NO, phone_input.getText().toString().trim());
                                                fromOTP = jData.optString("otp");

                                                if (jData.optString("metadata").equalsIgnoreCase("skip_otp")) {
                                                    Functions.hideKeyboard(LoginActivity.this);
                                                    sendNextScreen();
                                                } else {
                                                    llOTPView.setVisibility(View.VISIBLE);
                                                    login_btn.setText(R.string.str_verify_otp);
                                                    getSMS();
                                                }

                                            }
                                        }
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
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void verifyOTP() {
        try {
            RetrofitClient.getInstance().getApi().verifyOTP(FieldApp.getDefaultLanguage(), FieldApp.getAppVersion(),
                    Functions.getDeviceid(this), FieldApp.getFCMToken(), phone_input.getText().toString().trim(),
                    FieldApp.getUserId(), networkType, is_skip_verif).enqueue(new Callback<ResponseBody>() {

                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    if (response != null) {
                        try {
                            String responseString = response.body().string();
                            if (!TextUtils.isEmpty(responseString)) {
                                JSONObject jsonObject = new JSONObject(responseString);
                                if (jsonObject != null && jsonObject.length() > 0) {
                                    if (jsonObject.optString("status_code").equalsIgnoreCase("0")) {
                                        Functions.showSnackBar(findViewById(android.R.id.content), TextUtils.htmlEncode(jsonObject.optString("status_message")));
                                    } else {
                                        sendNextScreen();
                                    }
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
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

    void sendNextScreen() {
        try {
            if (Functions.doubleTapCheck(mLastLongClick)) {
                return;
            }
            mLastLongClick = SystemClock.elapsedRealtime();

            FieldApp.getMasterData();
            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_VERIFY_OTP, "Y");
            startActivity(new Intent(LoginActivity.this, VideoActivity.class));
            finish();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}