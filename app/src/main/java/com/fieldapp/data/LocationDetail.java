package com.fieldapp.data;

public class LocationDetail {
    private String state;
    private String district;
    private String taluka;
    private String gram_panchayat;
    private String village;

    // Getters and setters
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getTaluka() { return taluka; }
    public void setTaluka(String taluka) { this.taluka = taluka; }

    public String getGram_panchayat() { return gram_panchayat; }
    public void setGram_panchayat(String gram_panchayat) { this.gram_panchayat = gram_panchayat; }

    public String getVillage() { return village; }
    public void setVillage(String village) { this.village = village; }
}
