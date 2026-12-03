package com.fieldapp.controller;

import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;

import com.fieldapp.R;
import com.fieldapp.utilities.TouchImageView;

public class ImageZoomDialog {

    public static void openImages(Activity context, String imageUrl, SharedPreferences sharedPreferences) {
        Dialog dialog = new Dialog(context, R.style.NewDialog);
        dialog.setContentView(R.layout.bottom_show_images);
        dialog.show();

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        Window window = dialog.getWindow();
        lp.copyFrom(window.getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.MATCH_PARENT;
        window.setAttributes(lp);

        ImageView imgClose = dialog.findViewById(R.id.imgClose);
        imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        TouchImageView ivTouch = dialog.findViewById(R.id.ivTouch);
//        ivTouch.setScaleType(ImageView.ScaleType.FIT_XY);


//        String downloadImageName = sharedPreferences.getString(Constants.SharedPreference_Survey_Map_FileName, Constants.DownloadFileName);
//        File imageFile = new File(context.getExternalFilesDir(null), Constants.HiddenImageFolderName + "/" + downloadImageName);
//        if (imageFile.exists()) {
//            Log.e("==","==="+imageFile.getAbsolutePath());
//            imageView.setImage(ImageSource.uri(Uri.fromFile(imageFile)));
//        }

//        GlideApp.with(ivTouch.getContext()).load(imageUrl)
//                .placeholder(Functions.imageProgressLoader(context))
//                .error(R.mipmap.placeholder)
//                .into(photoView);

    }

}
