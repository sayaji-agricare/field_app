package com.fieldapp.data;

public class SearchFarmerItem {
    public String farmerId;
    public String phoneNumber;
    public String farmerName;
    public String village;

    public SearchFarmerItem(String farmerId,String phoneNumber, String farmerName, String village) {
        this.farmerId = farmerId;
        this.phoneNumber = phoneNumber;
        this.farmerName = farmerName;
        this.village = village;
    }
}
