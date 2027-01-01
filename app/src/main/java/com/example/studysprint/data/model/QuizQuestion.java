package com.example.studysprint.data.model;
public class QuizQuestion {
    public long id; public String degree,subject,topic,question,explanation;
    public String[] options = new String[4]; public int correctIndex; public boolean custom,bookmarked;
}
