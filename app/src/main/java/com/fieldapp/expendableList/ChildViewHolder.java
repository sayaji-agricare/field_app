package com.fieldapp.expendableList;

import android.content.Intent;
import android.view.View;
import android.widget.ImageView;

import com.fieldapp.FieldApp;
import com.fieldapp.R;
import com.fieldapp.controller.Functions;
import com.fieldapp.expendableList.expandablerecyclerview.models.ExpandableGroup;
import com.fieldapp.ui.VideoPlayerActivity;

public class ChildViewHolder extends com.fieldapp.expendableList.expandablerecyclerview.viewholders.ChildViewHolder {

    ImageView ivThumb;
    String type = "";

    public ChildViewHolder(View itemView, String type) {
        super(itemView);
        this.type = type;
        ivThumb = (ImageView) itemView.findViewById(R.id.ivThumb);
    }

    public void onBind(ChildData childData, ExpandableGroup group) {
//        tvVideoName.setText(group.getTitle());
        try {
            String thumb = "https://img.youtube.com/vi/" + childData.getName() + "/0.jpg";
//            GlideApp.with(FieldApp.getInstance()).load(thumb)
//                    .placeholder(Functions.imageProgressLoader()).into(ivThumb);

            String url = "https://www.youtube.com/watch?v=" + childData.getName();
            String frameVideo = "<html><body><iframe width=\"314\" height=\"189\" src=https://www.youtube.com/embed/"
                    + Functions.getYoutubeID(url) + "/frameborder=\"0\" allowfullscreen></iframe></body></html>";

//            ivThumb.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    Functions.videoPlayDialog(itemView.getContext(), url);
//                    RongoApp.ytContentActivity(Functions.getYoutubeID(url));
//                }
//            });

            ivThumb.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent i = new Intent(itemView.getContext(), VideoPlayerActivity.class);
                    i.putExtra("title", group.getTitle());
                    i.putExtra("type", type);
                    itemView.getContext().startActivity(i);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}