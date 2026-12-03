package com.fieldapp.views;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.fieldapp.R;

public class CustomSnackbarGreen extends BaseTransientBottomBar<CustomSnackbarGreen> {

    protected CustomSnackbarGreen(@NonNull ViewGroup parent, @NonNull View content, @NonNull ContentViewCallback contentViewCallback) {
        super(parent, content, contentViewCallback);
    }

    public static CustomSnackbarGreen make(ViewGroup parent, int duration) {
        // inflate custom layout
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.custom_sneackbar_green, parent, false);
        view.setPadding(0, 0, 0, 0);
        // create with custom view
        ContentViewCallback callback = new ContentViewCallback(view);
        CustomSnackbarGreen customSnackbar = new CustomSnackbarGreen(parent, view, callback);
        customSnackbar.setDuration(duration);

        return customSnackbar;
    }

    private static class ContentViewCallback implements BaseTransientBottomBar.ContentViewCallback {
        // view inflated from custom layout
        private View view;

        public ContentViewCallback(View view) {
            this.view = view;
        }

        @Override
        public void animateContentIn(int delay, int duration) {
            // TODO: handle enter animation}
        }

        @Override
        public void animateContentOut(int i, int i1) {
        }
    }

}