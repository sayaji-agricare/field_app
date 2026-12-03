package com.fieldapp.expendableList;

import android.os.Parcel;
import android.os.Parcelable;

public class ChildData implements Parcelable {
    private String name;
    private String video_url;
    private String type;
    private String category;
    private String description;

    public ChildData(Parcel in) {
        name = in.readString();
        video_url = in.readString();
        type = in.readString();
        category = in.readString();
        description = in.readString();
    }

    public ChildData(String name, String video_url, String type, String category, String description) {
        this.name = name;
        this.video_url = video_url;
        this.type = type;
        this.category = category;
        this.description = description;
    }

    public String getVideo_url() {
        return video_url;
    }

    public void setVideo_url(String video_url) {
        this.video_url = video_url;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<ChildData> CREATOR = new Creator<ChildData>() {
        @Override
        public ChildData createFromParcel(Parcel in) {
            return new ChildData(in);
        }

        @Override
        public ChildData[] newArray(int size) {
            return new ChildData[size];
        }
    };
}