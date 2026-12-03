package com.fieldapp.farmerData;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Farmer {
    @SerializedName("farmer_id")
    public String farmerId;

    @SerializedName("user_id")
    public String userId;

    @SerializedName("is_update")
    public String isUpdate;

    @SerializedName("created_on")
    public String createdOn;

    @SerializedName("updated_on")
    public String updatedOn;

    @SerializedName("location_detail")
    public LocationDetail locationDetail;

    @SerializedName("personal_detail")
    public PersonalDetail personalDetail;

    @SerializedName("field_detail")
    public List<FieldDetail> fieldDetail;
}

