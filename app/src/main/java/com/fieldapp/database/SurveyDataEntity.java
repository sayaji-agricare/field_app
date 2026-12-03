package com.fieldapp.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "survey_data")
public class SurveyDataEntity {
    @PrimaryKey(autoGenerate = true)
    public int surveyId;
    public String state, district, taluka, gpName, village;
    public String survey_geojson, land_record, survey_data, survey_map, land_recordData, farmer_data, captured_on, status;
    public String survey_geojson_status, land_record_status, survey_data_status, survey_map_status;
}