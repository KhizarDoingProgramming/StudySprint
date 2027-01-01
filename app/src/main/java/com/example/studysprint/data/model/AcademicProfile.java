package com.example.studysprint.data.model;

/** A student's academic identity: degree, university, semester and goals. */
public class AcademicProfile {
    public static final String DEGREE_CS = "CS";
    public static final String DEGREE_BBA = "BBA";

    private long id;
    private final String userEmail;
    private String degree;
    private String university;
    private int currentSemester;
    private String academicYear;
    private String studyGoals;

    public AcademicProfile(long id, String userEmail, String degree, String university,
                           int currentSemester, String academicYear, String studyGoals) {
        this.id = id;
        this.userEmail = userEmail == null ? "" : userEmail.trim().toLowerCase();
        this.degree = degree;
        this.university = university;
        this.currentSemester = currentSemester;
        this.academicYear = academicYear;
        this.studyGoals = studyGoals;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getUserEmail() { return userEmail; }
    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }
    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }
    public int getCurrentSemester() { return currentSemester; }
    public void setCurrentSemester(int currentSemester) { this.currentSemester = currentSemester; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public String getStudyGoals() { return studyGoals; }
    public void setStudyGoals(String studyGoals) { this.studyGoals = studyGoals; }

    public String getDegreeLabel() {
        return DEGREE_BBA.equals(degree) ? "BBA" : "Computer Science";
    }
}
