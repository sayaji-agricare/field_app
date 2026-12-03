package com.fieldapp.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface FarmerDao {
    @Insert
    void insert(FarmerEntity farmer);

    @Query("SELECT * FROM farmers")
    List<FarmerEntity> getAllFarmers();

    @Query("SELECT * FROM farmers WHERE field_id = :field_id AND status = 0")
    List<FarmerEntity> getFarmersByFieldId(String field_id);

    @Query("SELECT * FROM farmers WHERE  phoneNumber = :phone AND farmerName = :name AND status = :status")
    List<FarmerEntity> getFarmersByFieldId(String phone, String name, String status);

    @Query("SELECT * FROM farmers WHERE status = 0 AND created LIKE :todayDate || '%'")
    List<FarmerEntity> getTodayPendingData(String todayDate);

    @Query("Select * from  farmers WHERE  isSync =:isUpdated")
    public List<FarmerEntity> getFarmerSyncsData(String isUpdated);

    @Query("Select * from  farmers WHERE  isSync =:isSync AND status = 1")
    public List<FarmerEntity> getFarmerUnSyncsData(String isSync);

    @Query("Select * from  farmers WHERE  status =:status")
    public List<FarmerEntity> getFarmerAutoSaveData(String status);

    @Query("Select * from  farmers WHERE  isSync =:isSync AND status = 1")
    public FarmerEntity getFarmerSyncData(String isSync);

    @Query("UPDATE farmers SET isSync =:isSync WHERE localId =:iD")
    void updateSyncStatus(String isSync, int iD);

    @Query("UPDATE farmers SET isSync =:isSync WHERE field_id =:field_id")
    void updateSyncStatusByField(String isSync, String field_id);

    @Query("SELECT COUNT(*) FROM farmers WHERE field_id = :fieldId")
    int isFieldIdExists(String fieldId);

    @Query("SELECT COUNT(*) FROM farmers WHERE phoneNumber = :phone AND farmerName = :name")
    int isFarmerExists(String phone, String name);

//    @Query("UPDATE WeeklyCropInfo SET status = :status WHERE cropWeek =:cropWeek AND cropDay = :cropDay AND pcropId = :pCropId")
//    void updateWeeklyCropStatus(String status, String cropWeek, String cropDay, String pCropId);

    @Query("DELETE FROM farmers WHERE isSync = :isSync AND status = 1")
    public void deleteTableByUnSync(String isSync);

    @Query("DELETE FROM farmers WHERE status = :status")
    public void deleteTableByAutoSave(String status);

    @Query("DELETE FROM farmers WHERE field_id = :fieldId")
    public void deleteTableByFieldId(String fieldId);

    @Query("DELETE FROM farmers")
    public void nukeTable();

}
