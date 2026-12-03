package com.fieldapp.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.fieldapp.data.RemoteNotificationData;

import java.util.List;

@Dao
public interface RemoteNotificationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(RemoteNotificationData remoteNotificationData);

    @Query("Select * from  RemoteNotificationData")
    public List<RemoteNotificationData> getAllData();

    @Query("DELETE FROM RemoteNotificationData")
    public void nukeTable();

    @Query("DELETE FROM RemoteNotificationData where id=:id")
    public void deleteById(String id);

}
