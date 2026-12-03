package com.fieldapp.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "farmers")
public class FarmerEntity {
    @PrimaryKey(autoGenerate = true)
    public int localId;
    public String field_id, state, district, taluka, gpName, village;
    public String farmer_id, farmer_phone_number, farmerName, phoneNumber, phoneNumber2, sampleRegisterNo, address, created;
    public String status, isSync, metadata;
}