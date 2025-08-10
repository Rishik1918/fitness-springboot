package com.fitness.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Map;

@Document(collection = "user_data")
public class UserData {
    @Id
    private String userEmail;
    private Map<String, Object> trackedData;
    private Map<String, Object> plan;

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public Map<String, Object> getTrackedData() {
        return trackedData;
    }

    public void setTrackedData(Map<String, Object> trackedData) {
        this.trackedData = trackedData;
    }

    public Map<String, Object> getPlan() {
        return plan;
    }

    public void setPlan(Map<String, Object> plan) {
        this.plan = plan;
    }
}