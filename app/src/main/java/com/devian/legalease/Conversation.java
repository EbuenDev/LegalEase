package com.devian.legalease;

import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

public class Conversation {
    private String id;
    private String summary;
    @ServerTimestamp
    private Date timestamp;

    public Conversation() {
        // Required for Firebase
    }

    public Conversation(String id, String summary, Date timestamp) {
        this.id = id;
        this.summary = summary;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}