package com.fieldapp.expendableList;

import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.fieldapp.R;
import com.fieldapp.expendableList.expandablerecyclerview.models.ExpandableGroup;
import com.fieldapp.expendableList.expandablerecyclerview.viewholders.GroupViewHolder;
import com.fieldapp.ui.VideoPlayerActivity;

public class ParentViewHolder extends GroupViewHolder {

    RelativeLayout rlMainView;
    TextView tvGroupTitle;
    String title = "", type = "";

    public ParentViewHolder(View itemView, String type) {
        super(itemView);
        this.type = type;
        rlMainView = (RelativeLayout) itemView.findViewById(R.id.rlMainView);
        tvGroupTitle = (TextView) itemView.findViewById(R.id.tvGroupTitle);

        rlMainView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(itemView.getContext(), VideoPlayerActivity.class);
                i.putExtra("title", title);
                i.putExtra("type", type);
                itemView.getContext().startActivity(i);
            }
        });
    }

    @Override
    public void expand() {
//        tvGroupTitle.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.arrow_up, 0);
        Log.i("Adapter", "expand");
    }

    @Override
    public void collapse() {
        Log.i("Adapter", "collapse");
//        tvGroupTitle.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.arrow_down, 0);
    }

    public void setGroupName(ExpandableGroup group) {
        tvGroupTitle.setText(group.getTitle());
        title = group.getTitle();
    }

}