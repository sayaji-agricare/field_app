package com.fieldapp.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "plot")
public class PlotEntity {
    @PrimaryKey(autoGenerate = true)
    public int plotId;
    public String field_id, surveyNo, plotName, nextCrop, cropDetails, remark, captured_on, status, isSync, fieldGeoLatitude, fieldGeoLongitude;
}