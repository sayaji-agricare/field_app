package com.fieldapp.market;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.fieldapp.R;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private static final String API_KEY = "579b464db66ec23bdd000001987c65666f9c49656f0f9ef4fa3650e7";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        ApmcApiInterface api = ApmcApiClient.getClient().create(ApmcApiInterface.class);

        Call<APMCMain> call = api.getApmcData(API_KEY, "json", 0, 100);
        call.enqueue(new Callback<APMCMain>() {
            @Override
            public void onResponse(Call<APMCMain> call, Response<APMCMain> response) {
                if (response.isSuccessful()) {
                    APMCMain data = response.body();
                    if (data != null && data.getRecords() != null) {
                        List<APMCMain.Record> records = data.getRecords();
                        for (APMCMain.Record record : records) {
                            Log.d("APMC", record.getCommodity() +" = "+ record.getVariety() + " - ₹" + record.getModalPrice());
                        }
                    }
                } else {
                    Log.e("APMC", "API Response Error");
                }
            }

            @Override
            public void onFailure(Call<APMCMain> call, Throwable t) {
                Log.e("APMC", "API Call Failed: " + t.getMessage());
            }
        });


        Call<APMCMain> filteredData = api.getFilteredData(API_KEY, "json", 0, 100, "Ahmedabad");
        filteredData.enqueue(new Callback<APMCMain>() {
            @Override
            public void onResponse(Call<APMCMain> call, Response<APMCMain> response) {
                if (response.isSuccessful()) {
                    APMCMain data = response.body();
                    if (data != null && data.getRecords() != null) {
                        List<APMCMain.Record> records = data.getRecords();
                        for (APMCMain.Record record : records) {
                            Log.e("FilteredAPMC", record.getCommodity() + " - ₹" + record.getModalPrice());
                        }
                    }
                } else {
                    Log.e("FilteredAPMC", "API Response Error: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<APMCMain> call, Throwable t) {
                Log.e("FilteredAPMC", "API Call Failed: " + t.getMessage());
            }
        });


    }
}
