package com.fieldapp.adapter;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.FieldApp;
import com.fieldapp.R;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.database.SurveyDataEntity;
import com.fieldapp.fragment.MapDialog;
import com.fieldapp.utilities.InternetConnection;

import java.io.File;
import java.util.List;
import java.util.concurrent.Executors;

public class SurveyDataAdapter extends RecyclerView.Adapter<SurveyDataAdapter.ViewHolder> {
    List<SurveyDataEntity> farmerList;
    FragmentActivity activity;

    public SurveyDataAdapter(FragmentActivity activity, List<SurveyDataEntity> farmerList) {
        this.activity = activity;
        this.farmerList = farmerList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitleNo, tvSurveyMap, tvSurveyLand, tvSurveyData;
        ImageView ivDelete, ivMap, ivExcel, ivData;
        LinearLayout llDownloadMapView, llDownloadLandExcel, llDownloadSurveyData;

        public ViewHolder(View view) {
            super(view);
            tvTitleNo = view.findViewById(R.id.tvTitleNo);
            ivDelete = view.findViewById(R.id.ivDelete);
            ivMap = view.findViewById(R.id.ivMap);
            ivExcel = view.findViewById(R.id.ivExcel);
            ivData = view.findViewById(R.id.ivData);
            tvSurveyMap = view.findViewById(R.id.tvSurveyMap);
            tvSurveyLand = view.findViewById(R.id.tvSurveyLand);
            tvSurveyData = view.findViewById(R.id.tvSurveyData);
            llDownloadMapView = view.findViewById(R.id.llDownloadMapView);
            llDownloadLandExcel = view.findViewById(R.id.llDownloadLandExcel);
            llDownloadSurveyData = view.findViewById(R.id.llDownloadSurveyData);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.survey_data_item, parent, false);
        return new ViewHolder(view);
    }

    public void updateList(List<SurveyDataEntity> newList) {
        farmerList.clear();
        farmerList.addAll(newList);
        notifyDataSetChanged();
    }

    public void removeItem(int position) {
        if (position >= 0 && position < farmerList.size()) {
            farmerList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, farmerList.size());
        }
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        SurveyDataEntity farmer = farmerList.get(position);
        if (farmer != null) {
            try {
                holder.tvTitleNo.setText("" + (position + 1) + ". " + farmer.gpName + " - " + farmer.village);

                holder.ivExcel.setImageResource(R.mipmap.sexcel);
                holder.ivData.setImageResource(R.mipmap.sfsd);
                holder.ivMap.setImageResource(R.mipmap.maptick);

                if (farmer.land_record != null) {
                    File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), farmer.land_record);
                    if (!file.exists()) {
                        holder.ivExcel.setImageResource(R.mipmap.excel);
                        holder.llDownloadSurveyData.setOnClickListener(null);
                        holder.tvSurveyLand.setVisibility(View.GONE);
                    } else {
                        holder.tvSurveyLand.setVisibility(View.VISIBLE);
                        holder.ivExcel.setImageResource(R.mipmap.sexcel);
                    }
                }

                if (farmer.survey_data != null) {
                    File fileData = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), farmer.survey_data);
                    if (!fileData.exists()) {
                        holder.ivData.setImageResource(R.mipmap.fsd);
                        holder.llDownloadLandExcel.setOnClickListener(null);
                        holder.tvSurveyData.setVisibility(View.GONE);
                    } else {
                        holder.ivData.setImageResource(R.mipmap.sfsd);
                        holder.tvSurveyData.setVisibility(View.VISIBLE);
                    }
                }

                if (farmer.survey_geojson != null) {
                    File hiddenDir = new File(activity.getExternalFilesDir(null), Constants.HiddenFolderName);
                    File fileGeo = new File(hiddenDir, farmer.survey_geojson);
                    if (!fileGeo.exists()) {
                        holder.ivMap.setImageResource(R.mipmap.view_map_thumb);
                        holder.llDownloadMapView.setOnClickListener(null);
                        holder.tvSurveyMap.setVisibility(View.GONE);
                    } else {
                        holder.tvSurveyMap.setVisibility(View.VISIBLE);
                        holder.ivMap.setImageResource(R.mipmap.maptick);
                    }
                }

                holder.ivDelete.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showDeleteDialog(holder.itemView.getContext(), holder, farmer);
                    }
                });

                holder.llDownloadMapView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        MapDialog dialog = MapDialog.newInstance(farmer.survey_geojson);
                        dialog.show(activity.getSupportFragmentManager(), "MapDialog");
                    }
                });

                holder.llDownloadSurveyData.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try {
                            Functions.viewXlsxFile(activity, farmer.survey_data);
                        } catch (Exception e) {
                            Toast.makeText(activity, R.string.str_no_app_found_to_open_this_file, Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                holder.llDownloadLandExcel.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try {
                            Functions.viewXlsxFile(activity, farmer.land_record);
                        } catch (Exception e) {
                            Toast.makeText(activity, R.string.str_no_app_found_to_open_this_file, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public int getItemCount() {
        return farmerList.size();
    }

    public void showDeleteDialog(Context context, ViewHolder holder, SurveyDataEntity farmer) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_confirm_delete);

        dialog.setCancelable(true);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        Button btnOk = dialog.findViewById(R.id.btnOk);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnOk.setOnClickListener(v -> {
            try {
                if (farmer != null && farmer.land_record != null) {
                    File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), farmer.land_record);
                    if (file.exists()) {
                        file.delete();
                    }
                }
                if (farmer != null && farmer.survey_data != null) {
                    File fileData = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), farmer.survey_data);
                    if (fileData.exists()) {
                        fileData.delete();
                    }
                }
                if (farmer != null && farmer.survey_geojson != null) {
                    File hiddenDir = new File(activity.getExternalFilesDir(null), Constants.HiddenFolderName);
                    File fileGeo = new File(hiddenDir, farmer.survey_geojson);
                    if (fileGeo.exists()) {
                        fileGeo.delete();
                    }
                }

                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    int position = holder.getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        // Optional: delete from Room DB first (if using Room)
                        Executors.newSingleThreadExecutor().execute(() -> {
                            FieldApp.appDatabase.surveyDataDao().deleteAllById(farmerList.get(position).surveyId);

                            if (!farmerList.isEmpty()) {
                                ((Activity) activity).runOnUiThread(() -> {
                                    removeItem(position);
                                });

                                Intent intent = new Intent();
                                intent.putExtra("MSG", "Y");
                                intent.setAction(Constants.BROADCAST_RECEIVER.UPDATE_UI);
                                context.sendBroadcast(intent);
                            }
                        });
                    }
                }, 222);
            } catch (Exception e) {
                e.printStackTrace();
            }
            dialog.dismiss();
        });

        dialog.show();
    }

}
