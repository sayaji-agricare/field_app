package com.fieldapp.saveFileLocal;

import android.os.Environment;

import java.io.File;

public class CheckGetLocalFile {

    public static boolean checkAudioFile(String fileName) {
        boolean isLoad = false;
        String path = Environment.getExternalStorageDirectory().toString() + "/Music/" + fileName;
        File file = new File(path);
//        File file = new File(CreateFileDirectory.createAudioDirectory() + File.separator + fileName);
        if (file.exists()) {
//            Log.v("filename-if", "-:" + file.getAbsolutePath());
            int file_size = Integer.parseInt(String.valueOf(file.length() / 1024));
//            Log.v("filename-if1-", "-:" + file_size);
            if (file_size > 10) {
                isLoad = true;
            } else {
                file.delete();
                file.deleteOnExit();
                isLoad = false;
            }
        }
        return isLoad;
    }

    public static boolean checkImageFile(String fileName) {
        boolean isLoad = false;
        String path = Environment.getExternalStorageDirectory().toString() + "/Pictures/" + fileName;
        File file = new File(path);
//        File file = new File(CreateFileDirectory.createImageDirectory() + File.separator + fileName);
        if (file.exists()) {
//            Log.v("filename-if", "-:" + file.getAbsolutePath());
            isLoad = true;
        }
        return isLoad;
    }

    public static boolean checkVideoFile(String fileName) {
        boolean isLoad = false;
        String path = Environment.getExternalStorageDirectory().toString() + "/Download/" + fileName;
        File file = new File(path);
        if (file.exists()) {
            int file_size = Integer.parseInt(String.valueOf(file.length() / 1024));
            if (file_size > 10) {
                isLoad = true;
            } else {
                file.delete();
                file.deleteOnExit();
                isLoad = false;
            }
        }
        return isLoad;
    }

    public static String getAudioPath(String fileName) {
        String isLoad = "";
        String path = Environment.getExternalStorageDirectory().toString() + "/Music/" + fileName;
        File file = new File(path);
//        File file = new File(CreateFileDirectory.createAudioDirectory() + File.separator + fileName);
        if (file.exists()) {
            isLoad = file.getAbsolutePath();
//            Log.v("filename-if", "-:" + file.getAbsolutePath());
        }
        return isLoad;
    }

    public static String getImagePath(String fileName) {
        String isLoad = "";
        String path = Environment.getExternalStorageDirectory().toString() + "/Pictures/" + fileName;
        File file = new File(path);
//        File file = new File(CreateFileDirectory.createImageDirectory() + File.separator + fileName);
        if (file.exists()) {
//            Log.v("filename-if", "-:" + file.getAbsolutePath());
            isLoad = file.getAbsolutePath();
        }
        return isLoad;
    }

    public static String getAdvisoryImagePath(String fileName) {
        String isLoad = "";
//        String path = Environment.getExternalStorageDirectory().getPath()+"/Pictures/Rongo/" + fileName + ".jpg";
//        String path = "/Pictures/Field/" + fileName + ".jpg";
        String path = Environment.getExternalStorageDirectory().getPath() + "/.Field/" + fileName;
        File file = new File(path);
        if (file.exists()) {
            isLoad = file.getAbsolutePath();
        }
        return isLoad;
    }

    public static String getVideoPath(String fileName) {
        String isLoad = "";
        String path = Environment.getExternalStorageDirectory().toString() + "/Video/" + fileName;
        File file = new File(path);
        if (file.exists()) {
            isLoad = file.getAbsolutePath();
        }
        return isLoad;
    }

}
