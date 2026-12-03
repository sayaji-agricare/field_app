package com.fieldapp.saveFileLocal;

import android.os.Environment;

import java.io.File;

public class CreateFileDirectory {

    public static String mainFolder = "Field";
    //    public static File fileDirectoryPath = Environment.getExternalStorageDirectory();
    public static File fileDirectoryPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);

    public static String createAudioDirectory() {
        File myDirectory = new File(Environment.DIRECTORY_DCIM, File.separator + "Organic_Audio");
        if (!myDirectory.exists()) {
            myDirectory.mkdirs();
        }
//        Log.v("path-:-", " - " + myDirectory.getPath());
        return myDirectory.getPath();
    }

    public static String createImageDirectory() {
        File myDirectory = new File(fileDirectoryPath + File.separator + mainFolder, File.separator + "Field_Image");
        if (!myDirectory.exists()) {
            myDirectory.mkdirs();
        }
        return myDirectory.getPath();
    }

    public static String createFileDirectory() {
        File myDirectory = new File(fileDirectoryPath + File.separator + mainFolder, File.separator + "Files");
        if (!myDirectory.exists()) {
            myDirectory.mkdirs();
        }
        return myDirectory.getPath();
    }

}
