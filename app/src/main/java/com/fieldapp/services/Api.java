package com.fieldapp.services;

import java.util.Map;

import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PartMap;

public interface Api {

    @POST("reportAppError")
    @FormUrlEncoded
    Call<ResponseBody> reportAppError(@Field("app_language") String app_language, @Field("app_version") String app_version,
                                      @Field("user_id") String user_id, @Field("metadata") String metadata);

    @POST("updateDebugInfo")
    @FormUrlEncoded
    Call<ResponseBody> updateDebugInfo(@Field("app_language") String app_language, @Field("app_version") String app_version,
                                       @Field("device_id") String device_id, @Field("user_id") String user_id);

    @POST("logoutTrigger")
    @FormUrlEncoded
    Call<ResponseBody> logoutTrigger(@Field("app_language") String app_language, @Field("app_version") String app_version,
                                     @Field("device_id") String device_id, @Field("fcm_token") String fcm_token,
                                     @Field("user_id") String user_id, @Field("metadata") String metadata);

    @POST("getMasterData")
    @FormUrlEncoded
    Call<ResponseBody> getMasterData(@Field("app_language") String app_language, @Field("app_version") String app_version, @Field("device_id") String device_id,
                                     @Field("user_id") String user_id, @Field("fcm_token") String fcm_token);

    @POST("getRequestProtocol")
    @FormUrlEncoded
    Call<ResponseBody> getRequestProtocol(@Field("app_language") String app_language, @Field("app_version") String app_version, @Field("device_id") String device_id);

    @POST("login")
    @FormUrlEncoded
    Call<ResponseBody> login(@Field("device_info") String device_info, @Field("app_version") String app_version,
                             @Field("device_id") String device_id, @Field("fcm_token") String fcm_token,
                             @Field("phone_number") String phone_number, @Field("password") String password, @Field("network_type") String network_type);

    @POST("updateSetting")
    @FormUrlEncoded
    Call<ResponseBody> updateSetting(@Field("app_language") String app_language, @Field("app_version") String app_version,
                                     @Field("device_id") String device_id, @Field("fcm_token") String fcm_token,
                                     @Field("user_id") String user_id, @Field("phone_number") String phone_number,
                                     @Field("first_name") String first_name, @Field("last_name") String last_name,
                                     @Field("email") String email, @Field("meta_data") String meta_data);

    @POST("checkForUpdate")
    @FormUrlEncoded
    Call<ResponseBody> checkForUpdate(@Field("app_language") String app_language, @Field("app_version") String app_version,
                                      @Field("device_id") String device_id, @Field("user_id") String user_id,
                                      @Field("geo_latitude") String geo_latitude, @Field("geo_longitude") String geo_longitude,
                                      @Field("offline_map") String offline_map, @Field("survey_data") String survey_data);

    @POST("verifyOTP")
    @FormUrlEncoded
    Call<ResponseBody> verifyOTP(@Field("app_language") String app_language,
                                 @Field("app_version") String app_version, @Field("device_id") String device_id,
                                 @Field("fcm_token") String fcm_token, @Field("phone_number") String phone_number,
                                 @Field("user_id") String user_id, @Field("network_type") String network_type,
                                 @Field("metadata") String metadata);

    @POST("updateFCMToken")
    @FormUrlEncoded
    Call<ResponseBody> updateFCMToken(@Field("app_language") String app_language, @Field("app_version") String app_version,
                                      @Field("device_id") String device_id, @Field("fcm_token") String fcm_token,
                                      @Field("model_no_name") String model_no_name, @Field("device_os") String device_os, @Field("device_brand_name") String device_brand_name);

    @POST("syncData")
    @FormUrlEncoded
    Call<ResponseBody> syncData(@Field("app_language") String app_language, @Field("app_version") String app_version, @Field("device_id") String device_id, @Field("fcm_token") String fcm_token,
                                @Field("user_id") String user_id, @Field("local_id") String local_id, @Field("metadata") String metadata,
                                @Field("location_detail") String location_detail, @Field("personal_detail") String personal_detail,
                                @Field("field_detail") String field_detail);

    @POST("reportIssue")
    @FormUrlEncoded
    Call<ResponseBody> reportIssue(@Field("app_language") String app_language, @Field("app_version") String app_version, @Field("user_id") String user_id, @Field("phone_number") String phone_number,
                                   @Field("description") String description);

    @POST("getFarmerData")
    @FormUrlEncoded
    Call<ResponseBody> getFarmerData(@Field("app_language") String app_language, @Field("app_version") String app_version, @Field("user_id") String user_id, @Field("phone_number") String phone_number,
                                     @Field("description") String description);

    @POST("getSurveyMasterData")
    @FormUrlEncoded
    Call<ResponseBody> getSurveyMasterData(@Field("app_language") String app_language, @Field("app_version") String app_version, @Field("user_id") String user_id,
                                           @Field("phone_number") String phone_number, @Field("description") String description,
                                           @Field("district") String district, @Field("taluka") String taluka,
                                           @Field("gram_panchayat") String gram_panchayat, @Field("village") String village);

    @POST("getData")
    @FormUrlEncoded
    Call<ResponseBody> getData(@Field("app_language") String app_language, @Field("app_version") String app_version, @Field("user_id") String user_id, @Field("phone_number") String phone_number);

    @Multipart
    @POST("postQuestion")
    Call<ResponseBody> postQuestion(@PartMap Map<String, RequestBody> params);


    @POST("viewLog")
    @FormUrlEncoded
    Call<ResponseBody> viewLog(@Field("log") String log);

}