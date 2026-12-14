package com.example.studysprint;

public class NoteItem {

    private long id;
    private String title;
    private String subject;
    private String content;

    public NoteItem(long id, String title, String subject, String content) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.content = content;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubject() {
        return subject;
    }

    public String getContent() {
        return content;
    }
}
