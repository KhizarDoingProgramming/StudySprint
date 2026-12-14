package com.example.studysprint;

public class TaskItem {

    private long id;
    private String title;
    private String subject;
    private String priority;
    private String status;
    private String dueDate;

    public TaskItem(long id, String title, String subject, String priority, String status, String dueDate) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.priority = priority;
        this.status = status;
        this.dueDate = dueDate;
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

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
