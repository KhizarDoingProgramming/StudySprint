package com.example.studysprint.data;

import com.example.studysprint.data.model.AcademicProfile;

import java.util.regex.Pattern;

/** Pure validation rules for the academic profile; unit-testable on the JVM. */
public final class AcademicValidator {

    public static final int MIN_SEMESTER = 1;
    public static final int MAX_SEMESTER = 8;
    private static final Pattern ACADEMIC_YEAR =
            Pattern.compile("^20\\d{2}(-\\d{2,4})?$");

    private AcademicValidator() { }

    public static boolean isValidDegree(String degree) {
        return AcademicProfile.DEGREE_CS.equals(degree)
                || AcademicProfile.DEGREE_BBA.equals(degree);
    }

    public static boolean isValidSemester(int semester) {
        return semester >= MIN_SEMESTER && semester <= MAX_SEMESTER;
    }

    public static boolean isValidAcademicYear(String year) {
        return year != null && ACADEMIC_YEAR.matcher(year.trim()).matches();
    }

    /** Returns a human-readable error, or null when the profile is valid. */
    public static String validateProfile(AcademicProfile profile) {
        if (profile == null) return "Profile is missing.";
        if (!isValidDegree(profile.getDegree())) {
            return "Choose a degree: Computer Science or BBA.";
        }
        if (profile.getUniversity() == null || profile.getUniversity().trim().isEmpty()) {
            return "Enter your university.";
        }
        if (!isValidSemester(profile.getCurrentSemester())) {
            return "Semester must be between 1 and 8.";
        }
        if (!isValidAcademicYear(profile.getAcademicYear())) {
            return "Academic year must look like 2026 or 2026-27.";
        }
        return null;
    }

    /** Returns a human-readable error, or null when the custom subject is valid. */
    public static String validateCustomSubject(String name, String code) {
        if (name == null || name.trim().length() < 2) {
            return "Subject name is required (at least 2 characters).";
        }
        if (name.trim().length() > 120) {
            return "Subject name is too long.";
        }
        if (code != null && code.trim().length() > 20) {
            return "Course code is too long.";
        }
        return null;
    }
}
