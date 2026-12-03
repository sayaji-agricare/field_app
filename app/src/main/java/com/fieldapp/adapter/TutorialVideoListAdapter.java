package com.fieldapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.fieldapp.R;
import com.fieldapp.data.TutorialItem;

import java.util.List;

public class TutorialVideoListAdapter extends BaseAdapter {

    private Context context;
    private List<TutorialItem> list;

    public TutorialVideoListAdapter(Context context, List<TutorialItem> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_tutorial, parent, false);
        }

        TextView title = convertView.findViewById(R.id.txtTitle);
        title.setText(list.get(position).getTitle());

        TextView txtDecs = convertView.findViewById(R.id.txtDecs);
        txtDecs.setText(list.get(position).getDescription());

        ImageView imgThumb = convertView.findViewById(R.id.imgPlay);

        Glide.with(context)
                .load(list.get(position).getUrl())
                .thumbnail(0.1f) // loads first frame
                .placeholder(R.mipmap.placeholder)
                .centerCrop()
                .into(imgThumb);

        return convertView;
    }
}
