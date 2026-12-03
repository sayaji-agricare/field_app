package com.fieldapp.saveFileLocal;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;

import com.fieldapp.FieldApp;
import com.fieldapp.views.Log;

import java.io.File;

public class FileDownloader {

    public static void audioFileDownloader(Context context, String filename, String downloadUrl) {
        try {
//            Log.d("filename", "" + filename + " -- " + downloadUrl);
            DownloadManager dm = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(downloadUrl));
            request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI | DownloadManager.Request.NETWORK_MOBILE)
                    .setAllowedOverRoaming(false)
                    .setTitle(filename)
                    .setMimeType("audio/mp3")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_MUSIC, File.separator + filename + ".mp3");
//            Log.v("path1-:-", " - " + CreateFileDirectory.createAudioDirectory()+File.separator + filename + ".mp3");
            dm.enqueue(request);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void imageFileDownloader(Context context, String filename, String downloadUrl) {
        try {
            File file = new File(Environment.getExternalStorageDirectory().getPath() + "/.FieldImage/");
            if (!file.exists()) {
                file.mkdirs();
            }
//            Log.v("filename", "" + filename + " -- " + downloadUrl + " = " + file.getAbsolutePath());
            DownloadManager dm = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
            Uri downloadUri = Uri.parse(downloadUrl);
            DownloadManager.Request request = new DownloadManager.Request(downloadUri);
            request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI | DownloadManager.Request.NETWORK_MOBILE)
                    .setAllowedOverRoaming(false)
                    .setTitle(filename)
                    .setMimeType("image/jpeg")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                    .setDestinationInExternalFilesDir(FieldApp.getInstance(),
                            Environment.getExternalStorageDirectory().getPath()
                                    + "/.FieldImage/", filename + ".jpg");
            dm.enqueue(request);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void imagesDownloader(Context context, String filename, String downloadUrl) {
        try {
            File file = new File(Environment.getExternalStorageDirectory().getPath() + "/.Field/" + filename + ".jpg");
            if (!file.exists()) {
                DownloadManager dm = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
                Uri downloadUri = Uri.parse(downloadUrl);
                DownloadManager.Request request = new DownloadManager.Request(downloadUri);
                request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI | DownloadManager.Request.NETWORK_MOBILE)
                        .setAllowedOverRoaming(false)
                        .setTitle(filename)
                        .setMimeType("image/jpeg")
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                        .setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES,  "/.Field/" + filename + ".jpg");
                dm.enqueue(request);
                Log.v("filename1", "" + filename + " -- " + downloadUrl + " = " + file.getAbsolutePath());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void videoDownloader(Context context, String filename, String downloadUrl) {
        try {
            File file = new File("/Video/Rongo/" + filename + ".mp4");
            if (!file.exists()) {
                DownloadManager dm = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
                Uri downloadUri = Uri.parse(downloadUrl);
                DownloadManager.Request request = new DownloadManager.Request(downloadUri);
                request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI | DownloadManager.Request.NETWORK_MOBILE)
                        .setAllowedOverRoaming(false)
                        .setTitle(filename)
                        .setMimeType("image/jpeg")
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                        .setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, File.separator + "Rongo/" + filename + ".mp4");
                dm.enqueue(request);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
