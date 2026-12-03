package com.fieldapp.database;

import android.content.Context;

import androidx.annotation.VisibleForTesting;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.fieldapp.data.RemoteNotificationData;

@Database(entities = {RemoteNotificationData.class, FarmerEntity.class, PlotEntity.class, SurveyDataEntity.class}, version = 4, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public static AppDatabase INSTANCE;

    @VisibleForTesting
    public static final String DATABASE_NAME = "field-db";

    public abstract RemoteNotificationDao remoteNotificationDao();

    public abstract FarmerDao farmerDao();

    public abstract PlotDao plotDao();

    public abstract SurveyDataDao surveyDataDao();


    public static AppDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, DATABASE_NAME)
                    .allowMainThreadQueries()
//                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return INSTANCE;
    }

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Create a new table
            database.execSQL("CREATE TABLE ContactsData (contactId TEXT, name TEXT, mobileNumber TEXT, _id INTEGER PRIMARY KEY NOT NULL)");

            // Copy the data
//            database.execSQL("INSERT INTO `user_new` (id, name, mobile_no) SELECT id, name, mobile_no FROM user");

            // Change the table name to the correct one & Add New Column
//            database.execSQL("ALTER TABLE user_new RENAME TO user");
            database.execSQL("ALTER TABLE PostData ADD COLUMN recording_key TEXT");

            // Remove the old table
//            database.execSQL("DROP TABLE user");
        }
    };

}