package com.fieldapp.market;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApmcApiInterface {
    @GET("resource/9ef84268-d588-465a-a308-a864a43d0070")
    Call<APMCMain> getApmcData(
        @Query("api-key") String apiKey,
        @Query("format") String format,
        @Query("offset") int offset,
        @Query("limit") int limit
    );

    @GET("resource/9ef84268-d588-465a-a308-a864a43d0070")
    Call<APMCMain> getFilteredData(
        @Query("api-key") String apiKey,
        @Query("format") String format,
        @Query("offset") int offset,
        @Query("limit") int limit,
        @Query("filters[district]") String district
    );
}
