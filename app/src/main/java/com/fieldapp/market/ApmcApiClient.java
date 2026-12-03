package com.fieldapp.market;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApmcApiClient {
    private static final String BASE_URL = "https://api.data.gov.in/";
    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        }
        return retrofit;
    }
}
