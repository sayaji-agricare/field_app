package com.fieldapp.expendableList;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.fieldapp.R;
import com.fieldapp.expendableList.expandablerecyclerview.ExpandableRecyclerViewAdapter;
import com.fieldapp.expendableList.expandablerecyclerview.models.ExpandableGroup;

import java.util.List;

public class ExpendRecyclerAdapter extends ExpandableRecyclerViewAdapter<ParentViewHolder, ChildViewHolder> {

    Activity activity;
    String type = "";

    public ExpendRecyclerAdapter(Activity activity, List<? extends ExpandableGroup> groups, String type) {
        super(groups);
        this.activity = activity;
        this.type = type;
    }

    @Override
    public ParentViewHolder onCreateGroupViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = (LayoutInflater) activity.getSystemService(Activity.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.group_view_holder, parent, false);
        return new ParentViewHolder(view, type);
    }

    @Override
    public ChildViewHolder onCreateChildViewHolder(ViewGroup parent, final int viewType) {
        LayoutInflater inflater = (LayoutInflater) activity.getSystemService(Activity.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.child_view_holder, parent, false);
        return new ChildViewHolder(view,type);
    }

    @Override
    public void onBindChildViewHolder(ChildViewHolder holder, int flatPosition, ExpandableGroup group, int childIndex) {
        ChildData childData = ((ParentData) group).getItems().get(childIndex);
        holder.onBind(childData, group);
    }

    @Override
    public void onBindGroupViewHolder(ParentViewHolder holder, int flatPosition, ExpandableGroup group) {
        holder.setGroupName(group);
    }

}