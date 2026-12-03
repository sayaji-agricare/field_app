package com.fieldapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.R;
import com.fieldapp.data.ChildItem;
import com.fieldapp.data.ParentItem;

import java.util.ArrayList;
import java.util.List;

public class ExpandableAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int PARENT = 0;
    private static final int CHILD = 1;
    List<Object> displayList;

    public ExpandableAdapter(List<ParentItem> parentItemList) {
        displayList = new ArrayList<>();

        for (ParentItem item : parentItemList) {
            displayList.add(item);
            if (item.isExpanded) displayList.addAll(item.children);
        }
    }

    @Override
    public int getItemViewType(int position) {
        return (displayList.get(position) instanceof ParentItem) ? PARENT : CHILD;
    }

    @Override
    public int getItemCount() {
        return displayList.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == PARENT) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_month, parent, false);
            return new ParentViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_layout, parent, false);
            return new ChildViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof ParentViewHolder) {
            ParentItem parentItem = (ParentItem) displayList.get(position);
            ParentViewHolder vh = (ParentViewHolder) holder;
            vh.tvParent.setText(parentItem.title);
//            vh.imgArrow.setImageResource(parentItem.isExpanded ? R.drawable.arrow_up : R.drawable.arrow_down);
            vh.imgArrow.setImageResource(R.drawable.arrow_up);

            vh.itemView.setOnClickListener(v -> {
                int pos = holder.getAdapterPosition();
                if (parentItem.isExpanded) {
                    for (ChildItem child : parentItem.children) {
                        displayList.remove(pos + 1);
                    }
                    parentItem.isExpanded = false;
                    notifyItemRangeRemoved(pos + 1, parentItem.children.size());
                    vh.imgArrow.setImageResource(R.drawable.arrow_down);
                } else {
                    displayList.addAll(pos + 1, parentItem.children);
                    parentItem.isExpanded = true;
                    notifyItemRangeInserted(pos + 1, parentItem.children.size());
                    vh.imgArrow.setImageResource(R.drawable.arrow_up);
                }
            });
        } else {
            ChildItem childItem = (ChildItem) displayList.get(position);
            ((ChildViewHolder) holder).tvChild.setText(childItem.name);
            ((ChildViewHolder) holder).tvNo.setText("" + position);
        }
    }

    static class ParentViewHolder extends RecyclerView.ViewHolder {
        TextView tvParent;
        ImageView imgArrow;

        ParentViewHolder(View itemView) {
            super(itemView);
            tvParent = itemView.findViewById(R.id.tvMonthTitle);
            imgArrow = itemView.findViewById(R.id.ivArrow);
        }
    }

    static class ChildViewHolder extends RecyclerView.ViewHolder {
        TextView tvChild, tvNo;

        ChildViewHolder(View itemView) {
            super(itemView);
            tvChild = itemView.findViewById(R.id.tvChild);
            tvNo = itemView.findViewById(R.id.tvNo);
        }
    }
}
