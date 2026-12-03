package com.fieldapp.training;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.fieldapp.FieldApp;
import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.database.AppDatabase;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public class TrainingActivity extends AppCompatActivity {

    SharedPreferences sharedPreferences;
    AppDatabase appDatabase;
    long mLastLongClick = 0;

    TrainingActivity trainingActivity;
    ViewPager2 viewPager;
    SurveyPagerAdapter adapter;
    Button btnNext, btnPrevious;
    ImageView imgBack;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    protected void onCreate(Bundle savedInstanceState) {
        Functions.setLocale(TrainingActivity.this, FieldApp.getDefaultLanguage());
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_training);

        trainingActivity = this;
        sharedPreferences = getSharedPreferences(Constants.MediaPrefs, 0);
        appDatabase = AppDatabase.getDatabase(this);

        imgBack = findViewById(R.id.imgBack);
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        viewPager = findViewById(R.id.viewPager);
        adapter = new SurveyPagerAdapter(this);
        viewPager.setAdapter(adapter);

        btnNext = findViewById(R.id.btnNext);
        btnPrevious = findViewById(R.id.btnPrevious);

        btnPrevious.setOnClickListener(v -> navigatePrevious());
//        btnNext.setOnClickListener(v -> navigateNext());

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (btnNext.getText().toString().trim().equals("Submit")) {
                    openTraningSuccessPopup();
                } else {
                    navigateNext();
                }
            }
        });
        updateButtons();
    }

    void navigateNext() {
        int pos = viewPager.getCurrentItem();
        if (pos < adapter.getItemCount() - 1) {
            viewPager.setCurrentItem(pos + 1);
        }
        updateButtons();
    }

    void navigatePrevious() {
        int pos = viewPager.getCurrentItem();
        if (pos > 0) {
            viewPager.setCurrentItem(pos - 1);
        }
        updateButtons();
    }

    void updateButtons() {
        int pos = viewPager.getCurrentItem();

        btnPrevious.setEnabled(pos != 0);

        if (pos == 0) {
            btnPrevious.setVisibility(INVISIBLE);
        } else {
            btnPrevious.setVisibility(VISIBLE);
        }

        if (pos == adapter.getItemCount() - 1) {
            btnNext.setText("Submit");
        } else {
            btnNext.setText("Next");
        }
    }

    class SurveyPagerAdapter extends FragmentStateAdapter {

        public SurveyPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new PageSearchFragment(trainingActivity);
                case 1:
                    return new PagePersonalFragment();
                case 2:
                    return new PageLocationFragment();
                case 3:
                    return new PagePlotFragment();
                case 4:
                    return new PageCropFragment();
                default:
                    return new PageSearchFragment(trainingActivity);
            }
        }

        @Override
        public int getItemCount() {
            return 5;
        }
    }


    void openTraningSuccessPopup() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this).inflate(R.layout.bottom_success_traning_dialog, null);
        bottomSheetDialog.setContentView(sheetView);

        View bottomSheet = bottomSheetDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
            behavior.setHideable(true);
            behavior.setPeekHeight(0); // Disable the peek height
            bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT; // Full height
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED); // Start in expanded state
            bottomSheet.requestLayout();
            behavior.setBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
                @Override
                public void onStateChanged(@NonNull View bottomSheet, int newState) {
                    try {
                        bottomSheetDialog.dismiss();
                        if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                            bottomSheetDialog.dismiss();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                }
            });
        } else {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from((View) sheetView.getParent());
            behavior.setHideable(true); // Allows dismissing when sliding down
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            behavior.setBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
                @Override
                public void onStateChanged(@NonNull View bottomSheet, int newState) {
                    try {
                        bottomSheetDialog.dismiss();
                        if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                            bottomSheetDialog.dismiss();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                }
            });
        }

        ImageView imgClose = sheetView.findViewById(R.id.imgClose);
        imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomSheetDialog.dismiss();
            }
        });

        TextView txtDarjKare = sheetView.findViewById(R.id.txtDarjKare);
        txtDarjKare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();
                finish();
            }
        });

        CoordinatorLayout.LayoutParams params = (CoordinatorLayout.LayoutParams) ((View) sheetView.getParent()).getLayoutParams();
        ((View) sheetView.getParent()).setBackgroundColor(getResources().getColor(android.R.color.transparent));
        bottomSheetDialog.show();
    }
}
