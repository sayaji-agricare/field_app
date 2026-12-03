package com.fieldapp.farmerData;

import com.google.gson.annotations.SerializedName;

public class FieldDetail {
    @SerializedName("plot_id")
    public String plotId;

    @SerializedName("plot_name")
    public String plotName;

    @SerializedName("survey_hissa_number")
    public String survey_hissa_number;

    @SerializedName("survey_number")
    public String surveyNumber;

    @SerializedName("registration_name_for_plot")
    public String registrationName;

    @SerializedName("crop_detail")
    public String cropDetail;

    public String remark;

    @SerializedName("is_updated")
    public String isUpdated;
}