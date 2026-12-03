package com.fieldapp.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PlotDao {
    @Insert
    void insert(PlotEntity plot);

    @Query("SELECT * FROM plot")
    List<PlotEntity> getAllPlots();

    @Query("Select * from  plot WHERE  field_id =:field_id AND status = 0")
    public List<PlotEntity> getAllPlotsId(String field_id);

    @Query("Select * from  plot WHERE  isSync =:isUpdated")
    public List<PlotEntity> getPlotSyncsData(String isUpdated);

    @Query("UPDATE plot SET isSync =:isUpdated WHERE field_id =:iD")
    void updateSyncStatus(String isUpdated, int iD);

    @Query("UPDATE plot SET isSync =:isSync WHERE field_id =:field_id")
    void updateSyncStatusByField(String isSync, String field_id);

    @Query("Select * from  plot WHERE  isSync =:isSync")
    public PlotEntity getPlotSyncData(String isSync);

    @Query("DELETE FROM plot WHERE field_id = :fieldId")
    public void deleteTableByFieldId(String fieldId);

    @Query("DELETE FROM plot WHERE status = :status")
    public void deleteTableByAutoSave(String status);

    @Query("DELETE FROM plot WHERE isSync = :isSync AND status = 1")
    public void deleteTableByUnSync(String isSync);

    @Query("DELETE FROM plot WHERE field_id = :fieldId")
    void deleteAllByFieldId(int fieldId);

    @Query("DELETE FROM plot")
    public void nukeTable();

}
