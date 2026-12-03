package com.fieldapp.data;

public class TutorialItem {
    private String title;
    private String description;
    private String url;

    public TutorialItem(String title, String url,String description) {
        this.title = title;
        this.url = url;
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
