package com.example.quizzleadmin;

import com.google.firebase.firestore.Exclude;
import java.util.Date;

public class ReattemptRequest {
    private String id;
    private String userId;
    private String username;
    private String email;
    private String quizId;
    private String status;
    private Date requestedAt;
    private Date processedAt;
    
    // Transient field for display
    private long lastScore = -1;

    public ReattemptRequest() {
        // Required for Firestore
    }

    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getQuizId() {
        return quizId;
    }

    public void setQuizId(String quizId) {
        this.quizId = quizId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(Date requestedAt) {
        this.requestedAt = requestedAt;
    }

    public Date getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(Date processedAt) {
        this.processedAt = processedAt;
    }

    @Exclude
    public long getLastScore() {
        return lastScore;
    }

    @Exclude
    public void setLastScore(long lastScore) {
        this.lastScore = lastScore;
    }
}
