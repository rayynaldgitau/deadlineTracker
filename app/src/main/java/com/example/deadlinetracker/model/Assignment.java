package com.example.deadlinetracker.model;

import com.example.deadlinetracker.util.Constants;
import com.google.firebase.firestore.Exclude;

 // Represents a student assignment stored in Cloud Firestore.
 // Includes a no-argument constructor and standard getters/setters
 // required by Firestore's automatic object mapping.
public class Assignment {

    private String id;
    private String userId;
    private String title;
    private String course;
    private String description;
    private long dueAtMillis;
    private String priority;
    private boolean done;
    private long createdAtMillis;

    public Assignment() {
        // Required empty constructor for Firestore deserialization.
        this.priority = Constants.PRIORITY_MEDIUM;
    }

    public Assignment(
            String userId,
            String title,
            String course,
            String description,
            long dueAtMillis,
            String priority,
            boolean done,
            long createdAtMillis
    ) {
        this.userId = userId;
        this.title = title;
        this.course = course;
        this.description = description;
        this.dueAtMillis = dueAtMillis;
        this.priority = priority;
        this.done = done;
        this.createdAtMillis = createdAtMillis;
    }

    @Exclude
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getDueAtMillis() {
        return dueAtMillis;
    }

    public void setDueAtMillis(long dueAtMillis) {
        this.dueAtMillis = dueAtMillis;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public long getCreatedAtMillis() {
        return createdAtMillis;
    }

    public void setCreatedAtMillis(long createdAtMillis) {
        this.createdAtMillis = createdAtMillis;
    }
}
