package com.fieldapp.controller;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

public class SharedPreferencesUtils {

    public static void storeStateOfString(SharedPreferences mediaPrefs, String prefsKeys, String prefsValue) {
        SharedPreferences.Editor prefEditor = mediaPrefs.edit();
        prefEditor.putString(prefsKeys, prefsValue);
        prefEditor.commit();
    }

    public static void storeState(SharedPreferences mediaPrefs, String prefsKeys, int prefsValue) {
        SharedPreferences.Editor prefEditor = mediaPrefs.edit();
        prefEditor.putInt(prefsKeys, prefsValue);
        prefEditor.commit();
    }

    public static void storeStateLong(SharedPreferences mediaPrefs, String prefsKeys, long prefsValue) {
        SharedPreferences.Editor prefEditor = mediaPrefs.edit();
        prefEditor.putLong(prefsKeys, prefsValue);
        prefEditor.commit();
    }

    public static void storeBoolean(SharedPreferences mediaPrefs, String prefsKeys, boolean prefsValue) {
        SharedPreferences.Editor prefEditor = mediaPrefs.edit();
        prefEditor.putBoolean(prefsKeys, prefsValue);
        prefEditor.commit();
    }

    public static String getUserId(Context activity) {
        SharedPreferences sharedPreferences = activity.getSharedPreferences(Constants.MediaPrefs, 0);
        return sharedPreferences.getString(Constants.SharedPreference_UserId, "");
    }

    public static void saveList(Context c, List<String> list, String key) {
        SharedPreferences prefs = c.getSharedPreferences(Constants.MediaPrefs, 0);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(list);
        editor.putString(key, json);
        editor.commit();
    }

    public static List<String> getList(Context c, String key) {
        SharedPreferences prefs = c.getSharedPreferences(Constants.MediaPrefs, 0);
        Gson gson = new Gson();
        String json = prefs.getString(key, null);
        Type type = new TypeToken<List<String>>() {
        }.getType();
        return gson.fromJson(json, type);
    }


    public static void saveArrayList(Context c, List<String> list, String key) {
        SharedPreferences prefs = c.getSharedPreferences(Constants.MediaPrefs, 0);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(list);
        editor.putString(key, json);
        editor.commit();
    }

    public static List<String> getArrayList(Context c, String key) {
        SharedPreferences prefs = c.getSharedPreferences(Constants.MediaPrefs, 0);
        Gson gson = new Gson();
        String json = prefs.getString(key, null);
        Type type = new TypeToken<List<String>>() {
        }.getType();
        return gson.fromJson(json, type);
    }

}
