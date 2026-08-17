package com.example.quizzleadmin;

import com.google.firebase.firestore.Exclude;
import java.io.Serializable;

public class Question implements Serializable {
    private String id;
    private String question;
    private String questionA;
    private String questionB;
    private String questionC;
    private String questionD;
    private String correctAnswer;

    public Question() {}

    public Question(String id, String question, String questionA, String questionB, String questionC, String questionD, String correctAnswer) {
        this.id = id;
        this.question = question;
        this.questionA = questionA;
        this.questionB = questionB;
        this.questionC = questionC;
        this.questionD = questionD;
        this.correctAnswer = correctAnswer;
    }

    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getQuestionA() { return questionA; }
    public void setQuestionA(String questionA) { this.questionA = questionA; }

    public String getQuestionB() { return questionB; }
    public void setQuestionB(String questionB) { this.questionB = questionB; }

    public String getQuestionC() { return questionC; }
    public void setQuestionC(String questionC) { this.questionC = questionC; }

    public String getQuestionD() { return questionD; }
    public void setQuestionD(String questionD) { this.questionD = questionD; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
}
