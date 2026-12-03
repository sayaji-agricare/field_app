package com.fieldapp.adapter;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.R;
import com.fieldapp.expendableList.ParentData;
import com.fieldapp.ui.VideoPlayerActivity;
import com.fieldapp.utilities.InternetConnection;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.List;

public class VideoListAdapter extends RecyclerView.Adapter<VideoListAdapter.ViewHolder> {
    List<ParentData> dataSet;
    Activity context;
    String type = "";

    public VideoListAdapter(Activity context, List<ParentData> dataSet, String status) {
        this.context = context;
        this.dataSet = dataSet;
        this.type = status;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        ImageView ivPlay;
        RoundedImageView imageView;

        public ViewHolder(View view) {
            super(view);
            textView = view.findViewById(R.id.tvTitle);
            imageView = view.findViewById(R.id.imageView);
            ivPlay = view.findViewById(R.id.ivPlay);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.video_list_item_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        try {
            holder.textView.setText(dataSet.get(position).getTitle());

//            Log.e("_+_+_+-- ", dataSet.get(position).getTitle() + " = " + dataSet.get(position).getItems().get(0).getCategory());
//            GlideApp.with(holder.itemView.getContext()).load(dataSet.get(position).getItems().get(0).getCategory())
//                    .placeholder(R.drawable.image_placeholder).into(holder.imageView);

            String url = "https://www.youtube.com/watch?v=" + dataSet.get(position).getItems().get(0).getVideo_url();
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    if (InternetConnection.checkConnection(context)) {
                        Intent i = new Intent(holder.itemView.getContext(), VideoPlayerActivity.class);
                        i.putExtra("title", dataSet.get(position).getTitle());
                        i.putExtra("type", type);
                        holder.itemView.getContext().startActivity(i);
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return dataSet.size();
    }
}
