package com.fieldapp.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SurveyDataDao {
    @Insert
    void insert(SurveyDataEntity surveyDataEntity);

    @Query("SELECT * FROM survey_data")
    List<SurveyDataEntity> getAllData();

    @Query("Select * from  survey_data WHERE  surveyId =:surveyId")
    public List<SurveyDataEntity> getAllDataById(String surveyId);

    @Query("SELECT * FROM survey_data WHERE gpName = :gpName AND village = :village")
    List<SurveyDataEntity> getSurveyDataByGpAndVillage(String gpName, String village);

    @Query("SELECT * FROM survey_data WHERE gpName = :gpName COLLATE NOCASE AND village = :village COLLATE NOCASE")
    SurveyDataEntity getDataByGV(String gpName, String village);


    /*
     * @ToDo Update status by downloading
     * */
    @Query("UPDATE survey_data SET survey_geojson_status = :status WHERE surveyId = :surveyId")
    void updateSurveyGeoJsonStatus(int surveyId, String status);

    @Query("UPDATE survey_data SET land_record_status = :status WHERE surveyId = :surveyId")
    void updateLandRecordStatus(int surveyId, String status);

    @Query("UPDATE survey_data SET survey_data_status = :status WHERE surveyId = :surveyId")
    void updateSurveyDataStatus(int surveyId, String status);

    @Query("UPDATE survey_data SET survey_map_status = :status WHERE surveyId = :surveyId")
    void updateSurveyMapStatus(int surveyId, String status);

    /*
     * @ToDo get Data for check is Available or not
     * */
    @Query("SELECT survey_geojson_status FROM survey_data WHERE surveyId = :surveyId")
    String getSurveyGeoJsonStatus(int surveyId);

    @Query("SELECT land_record_status FROM survey_data WHERE surveyId = :surveyId")
    String getLandRecordStatus(int surveyId);

    @Query("SELECT survey_data_status FROM survey_data WHERE surveyId = :surveyId")
    String getSurveyDataStatus(int surveyId);

    @Query("SELECT survey_map_status FROM survey_data WHERE surveyId = :surveyId")
    String getSurveyMapStatus(int surveyId);

    /*
     * @todo update file path from downloading file
     * */
    @Query("UPDATE survey_data SET survey_geojson = :geoJsonData, survey_geojson_status = :status WHERE surveyId = :surveyId")
    void updateSurveyGeoJsonByGpAndVillage(int surveyId, String status, String geoJsonData);

    @Query("UPDATE survey_data SET survey_map = :surveyMap, survey_map_status = :status WHERE surveyId = :surveyId")
    void updateSurveyMapBySurveyId(int surveyId, String status, String surveyMap);

    @Query("UPDATE survey_data SET survey_data = :surveyData, survey_data_status = :status WHERE surveyId = :surveyId")
    void updateSurveyDataBySurveyId(int surveyId, String status, String surveyData);

    @Query("UPDATE survey_data SET land_record = :landRecord, land_record_status = :status WHERE surveyId = :surveyId")
    void updateLandRecordBySurveyId(int surveyId, String status, String landRecord);


    // Delete the entry with the smallest surveyId (i.e., first inserted)
    @Query("DELETE FROM survey_data WHERE surveyId = (SELECT surveyId FROM survey_data ORDER BY surveyId ASC LIMIT 1)")
    void deleteFirstEntry();

    @Query("DELETE FROM survey_data WHERE gpName = :gpName COLLATE NOCASE AND village = :village COLLATE NOCASE")
    void deleteByGpAndVillage(String gpName, String village);

    @Query("DELETE FROM survey_data WHERE surveyId = :surveyId")
    void deleteAllById(int surveyId);

    @Query("DELETE FROM plot")
    public void nukeTable();

}
