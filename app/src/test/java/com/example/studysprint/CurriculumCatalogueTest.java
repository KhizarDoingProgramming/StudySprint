package com.example.studysprint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.studysprint.data.CurriculumCatalogue;
import com.example.studysprint.data.model.AcademicProfile;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Data-integrity tests for the built-in CS/BBA curriculum catalogue. */
public class CurriculumCatalogueTest {

    @Test
    public void everyDegreeSemesterHasSubjects() {
        String[] degrees = {AcademicProfile.DEGREE_CS, AcademicProfile.DEGREE_BBA};
        for (String degree : degrees) {
            for (int semester = 1; semester <= 8; semester++) {
                List<CurriculumCatalogue.Entry> entries =
                        CurriculumCatalogue.forDegreeSemester(degree, semester);
                assertFalse(degree + " semester " + semester + " is empty",
                        entries.isEmpty());
                assertTrue(degree + " semester " + semester + " looks overloaded",
                        entries.size() <= 8);
            }
        }
    }

    @Test
    public void noDuplicateSubjectsWithinDegreeSemester() {
        Set<String> seen = new HashSet<>();
        for (CurriculumCatalogue.Entry entry : CurriculumCatalogue.all()) {
            String key = entry.degree + "|" + entry.semester + "|"
                    + entry.name.trim().toLowerCase();
            assertTrue("Duplicate catalogue subject: " + key, seen.add(key));
        }
    }

    @Test
    public void onlyCsAndBbaDegreesExist() {
        for (CurriculumCatalogue.Entry entry : CurriculumCatalogue.all()) {
            assertTrue(entry.degree.equals(AcademicProfile.DEGREE_CS)
                    || entry.degree.equals(AcademicProfile.DEGREE_BBA));
            assertTrue(entry.semester >= 1 && entry.semester <= 8);
            assertFalse(entry.name.trim().isEmpty());
        }
    }

    @Test
    public void coreSubjectsArePresent() {
        assertTrue(namesFor(AcademicProfile.DEGREE_CS, 3)
                .contains("Database Systems"));
        assertTrue(namesFor(AcademicProfile.DEGREE_CS, 4)
                .contains("Operating Systems"));
        assertTrue(namesFor(AcademicProfile.DEGREE_BBA, 1)
                .contains("Financial Accounting I"));
        assertTrue(namesFor(AcademicProfile.DEGREE_BBA, 4)
                .contains("Human Resource Management"));
    }

    @Test
    public void catalogueIsNotEmptyAndCountIsStable() {
        // 47 CS subjects + 48 BBA subjects at Phase 2 launch. Update this
        // deliberately when the catalogue changes, never silently.
        assertEquals(95, CurriculumCatalogue.all().size());
    }

    private Set<String> namesFor(String degree, int semester) {
        Set<String> names = new HashSet<>();
        for (CurriculumCatalogue.Entry entry
                : CurriculumCatalogue.forDegreeSemester(degree, semester)) {
            names.add(entry.name);
        }
        return names;
    }
}
