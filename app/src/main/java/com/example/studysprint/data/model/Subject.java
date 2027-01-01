package com.example.studysprint.data.model;

/** One catalogue or custom subject within a degree + semester. */
public class Subject {
    private final long id;
    private final String degree;
    private final int semester;
    private final String code;
    private final String name;
    private final boolean custom;
    private boolean selected;

    public Subject(long id, String degree, int semester, String code, String name,
                   boolean custom, boolean selected) {
        this.id = id;
        this.degree = degree;
        this.semester = semester;
        this.code = code == null ? "" : code;
        this.name = name;
        this.custom = custom;
        this.selected = selected;
    }

    public long getId() { return id; }
    public String getDegree() { return degree; }
    public int getSemester() { return semester; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public boolean isCustom() { return custom; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
}
