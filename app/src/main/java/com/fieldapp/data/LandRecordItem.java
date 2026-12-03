package com.fieldapp.data;

public class LandRecordItem {
    public String surveyKey;
    public String farmerName;

    public LandRecordItem(String surveyKey, String farmerName) {
        this.surveyKey = surveyKey;
        this.farmerName = farmerName;
    }

    @Override
    public String toString() {
        return surveyKey + " - " + farmerName;
    }
}
