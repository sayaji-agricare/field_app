package com.fieldapp.data;

import java.util.List;

public class ParentItem {
    public String title;
    public List<ChildItem> children;
    public boolean isExpanded;

    public ParentItem(String title, List<ChildItem> children) {
        this.title = title;
        this.children = children;
        this.isExpanded = true;
    }
}

