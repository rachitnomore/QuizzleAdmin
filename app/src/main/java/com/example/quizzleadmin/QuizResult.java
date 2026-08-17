package com.example.quizzleadmin;

import com.google.firebase.Timestamp;

public class QuizResult {
    private int score;
    private int correctAnswers;
    private int totalQuestions;
    private long attemptNumber;
    private Timestamp completedAt;

    public QuizResult() {}

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public long getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(long attemptNumber) { this.attemptNumber = attemptNumber; }

    public Timestamp getCompletedAt() { return completedAt; }
    public void setCompletedAt(Timestamp completedAt) { this.completedAt = completedAt; }
}
