package com.fieldapp.farmerData;

import com.google.gson.annotations.SerializedName;

public class PersonalDetail {
    @SerializedName("farmer_name")
    public String farmerName = "";

    @SerializedName("sampled_registration")
    public String sampledRegistration;

    @SerializedName("phone_number")
    public String phoneNumber = "";

    @SerializedName("phone_number_2")
    public String phoneNumber2 = "";

    public String address = "";
}