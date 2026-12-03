package com.fieldapp.expendableList;

import android.annotation.SuppressLint;

import com.fieldapp.expendableList.expandablerecyclerview.models.ExpandableGroup;

import java.util.List;

@SuppressLint("ParcelCreator")
public class ParentData extends ExpandableGroup<ChildData> {
    public ParentData(String title, List<ChildData> items) {
        super(title, items);
    }
}