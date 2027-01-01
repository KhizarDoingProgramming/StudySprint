package com.example.studysprint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.studysprint.data.AcademicValidator;
import com.example.studysprint.data.model.AcademicProfile;

import org.junit.Test;

/** Validation rules for academic profiles and custom subjects. */
public class AcademicValidatorTest {

    private AcademicProfile profile(String degree, String university,
                                    int semester, String year) {
        return new AcademicProfile(0, "student@example.com", degree, university,
                semester, year, "Graduate with distinction");
    }

    @Test
    public void validCsAndBbaProfilesPass() {
        assertNull(AcademicValidator.validateProfile(
                profile("CS", "Arid Agriculture University Rawalpindi", 5, "2026-27")));
        assertNull(AcademicValidator.validateProfile(
                profile("BBA", "University of the Punjab", 1, "2026")));
    }

    @Test
    public void onlyCsAndBbaDegreesAreAccepted() {
        assertTrue(AcademicValidator.isValidDegree("CS"));
        assertTrue(AcademicValidator.isValidDegree("BBA"));
        assertFalse(AcademicValidator.isValidDegree("MBBS"));
        assertFalse(AcademicValidator.isValidDegree("cs"));
        assertFalse(AcademicValidator.isValidDegree(null));
        assertNotNull(AcademicValidator.validateProfile(
                profile("Engineering", "Some University", 3, "2026-27")));
    }

    @Test
    public void semesterBoundsAreEnforced() {
        assertFalse(AcademicValidator.isValidSemester(0));
        assertTrue(AcademicValidator.isValidSemester(1));
        assertTrue(AcademicValidator.isValidSemester(8));
        assertFalse(AcademicValidator.isValidSemester(9));
        assertNotNull(AcademicValidator.validateProfile(
                profile("CS", "Some University", 9, "2026-27")));
    }

    @Test
    public void universityIsRequired() {
        assertNotNull(AcademicValidator.validateProfile(
                profile("CS", "  ", 3, "2026-27")));
        assertNotNull(AcademicValidator.validateProfile(
                profile("CS", null, 3, "2026-27")));
    }

    @Test
    public void academicYearFormats() {
        assertTrue(AcademicValidator.isValidAcademicYear("2026"));
        assertTrue(AcademicValidator.isValidAcademicYear("2026-27"));
        assertTrue(AcademicValidator.isValidAcademicYear("2026-2027"));
        assertFalse(AcademicValidator.isValidAcademicYear("26-27"));
        assertFalse(AcademicValidator.isValidAcademicYear("Fall 2026"));
        assertFalse(AcademicValidator.isValidAcademicYear(""));
        assertFalse(AcademicValidator.isValidAcademicYear(null));
    }

    @Test
    public void customSubjectValidation() {
        assertNull(AcademicValidator.validateCustomSubject("Compiler Design Lab", "CS-510"));
        assertNull(AcademicValidator.validateCustomSubject("Taxation", ""));
        assertNull(AcademicValidator.validateCustomSubject("Taxation", null));
        assertNotNull(AcademicValidator.validateCustomSubject("", "CS-510"));
        assertNotNull(AcademicValidator.validateCustomSubject("x", ""));
        assertNotNull(AcademicValidator.validateCustomSubject(null, ""));
    }

    @Test
    public void degreeLabels() {
        assertEquals("Computer Science", profile("CS", "U", 1, "2026").getDegreeLabel());
        assertEquals("BBA", profile("BBA", "U", 1, "2026").getDegreeLabel());
    }
}
