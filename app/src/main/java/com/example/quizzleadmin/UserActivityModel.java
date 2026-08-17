package com.example.quizzleadmin;

public class UserActivityModel {
    private User user;
    private boolean attempted;
    private int latestScore;
    private int bestScore;
    private int totalAttempts;

    public UserActivityModel(User user) {
        this.user = user;
        this.attempted = false;
        this.latestScore = 0;
        this.bestScore = 0;
        this.totalAttempts = 0;
    }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public boolean isAttempted() { return attempted; }
    public void setAttempted(boolean attempted) { this.attempted = attempted; }

    public int getLatestScore() { return latestScore; }
    public void setLatestScore(int latestScore) { this.latestScore = latestScore; }

    public int getBestScore() { return bestScore; }
    public void setBestScore(int bestScore) { this.bestScore = bestScore; }

    public int getTotalAttempts() { return totalAttempts; }
    public void setTotalAttempts(int totalAttempts) { this.totalAttempts = totalAttempts; }
}
