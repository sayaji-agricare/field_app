package com.fieldapp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class RemoteNotificationData {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String message;
    private String title;
    private String type;
    private String status;
    private String metadata;
    private String created_on;

    public RemoteNotificationData() {
    }

    public RemoteNotificationData(int id, String message, String title, String type, String status, String metadata, String created_on) {
        this.id = id;
        this.message = message;
        this.title = title;
        this.type = type;
        this.status = status;
        this.metadata = metadata;
        this.created_on = created_on;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public String getCreated_on() {
        return created_on;
    }

    public void setCreated_on(String created_on) {
        this.created_on = created_on;
    }
}
