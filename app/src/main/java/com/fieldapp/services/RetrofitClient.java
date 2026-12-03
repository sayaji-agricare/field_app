package com.fieldapp.services;

import android.text.TextUtils;

import androidx.multidex.BuildConfig;

import com.fieldapp.FieldApp;
import com.fieldapp.R;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static RetrofitClient mInstance;
    private Retrofit retrofit;
    String domain = "https";

    private RetrofitClient() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.level(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient();
        try {
            TLSSocketFactory tlsSocketFactory = new TLSSocketFactory();
            if (tlsSocketFactory.getTrustManager() != null) {
                client = new OkHttpClient.Builder()
                        .connectTimeout(90, TimeUnit.SECONDS)
                        .readTimeout(90, TimeUnit.SECONDS)
                        .writeTimeout(90, TimeUnit.SECONDS)
                        .addInterceptor(interceptor)
                        .addInterceptor(new AuthenticationInterceptor("PRIVATE-TOKEN dGVzdA=="))
                        .addNetworkInterceptor(new Interceptor() {
                    @Override
                    public okhttp3.Response intercept(Chain chain) throws IOException {
                        Request request = chain.request().newBuilder().build();
                        return chain.proceed(request);
                    }
                }).sslSocketFactory(tlsSocketFactory, tlsSocketFactory.getTrustManager()).build();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

//        if (BuildConfig.DEBUG) {
//            domain = "http";
//        } else {
//            domain = FieldApp.getProtocol();
//        }

        retrofit = new Retrofit.Builder().baseUrl(domain + FieldApp.getInstance().getString(R.string.SERVER_URL))
                .client(client).addConverterFactory(new NullOnEmptyConverterFactory())
                .addConverterFactory(GsonConverterFactory.create()).build();
    }

    public static synchronized RetrofitClient getInstance() {
        if (mInstance == null) {
            mInstance = new RetrofitClient();
        }
        return mInstance;
    }

    public Api getApi() {
        return retrofit.create(Api.class);
    }

}