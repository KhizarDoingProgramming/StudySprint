package com.example.studysprint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.studysprint.data.CurriculumCatalogue;
import com.example.studysprint.data.ResourceCatalogue;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Integrity tests for the verified Phase 3-5 resource catalogue. */
public class ResourceCatalogueTest {

    private static final Set<String> DEGREES =
            new HashSet<>(Arrays.asList("CS", "BBA", "ALL"));
    private static final Set<String> TYPES =
            new HashSet<>(Arrays.asList("Playlist", "Video", "Channel", "Course", "Website"));
    private static final Set<String> COST_STATUSES = new HashSet<>(Arrays.asList(
            "Free",
            "Free + paid courses",
            "Free learning / paid certificate",
            "Free; optional paid verified certificate",
            "Free courses; paid certification exams",
            "Free training; paid certification exams",
            "Free videos; optional paid extras",
            "Free sample; paid courses",
            "Free videos; paid courses",
            "Free videos; optional paid review material",
            "Free videos; paid membership",
            "Free reference; paid books/courses",
            "Free resources; paid programmes"));

    @Test
    public void catalogueCountsAndVerificationDateAreStable() {
        assertEquals("2027-01-01", ResourceCatalogue.VERIFIED_AT);
        assertEquals(22, ResourceCatalogue.teachers().size());
        assertEquals(81, ResourceCatalogue.resources().size());
    }

    @Test
    public void teacherEntriesAreCompleteAndUnique() {
        Set<String> keys = new HashSet<>();
        for (ResourceCatalogue.TeacherEntry teacher : ResourceCatalogue.teachers()) {
            assertTrue("Duplicate teacher key: " + teacher.key, keys.add(teacher.key));
            assertFalse(teacher.name.trim().isEmpty());
            assertFalse(teacher.provider.trim().isEmpty());
            assertTrue("Unknown teacher degree: " + teacher.degree,
                    DEGREES.contains(teacher.degree));
            assertFalse(teacher.subjects.trim().isEmpty());
            assertFalse(teacher.topics.trim().isEmpty());
            assertFalse(teacher.language.trim().isEmpty());
            assertFalse(teacher.level.trim().isEmpty());
            assertFalse(teacher.style.trim().isEmpty());
            assertTrue("Teacher URL must use HTTPS: " + teacher.url,
                    teacher.url.startsWith("https://"));
        }
    }

    @Test
    public void resourceEntriesAreCompleteAndUnique() {
        Set<String> keys = new HashSet<>();
        for (ResourceCatalogue.ResourceEntry resource : ResourceCatalogue.resources()) {
            assertTrue("Duplicate resource key: " + resource.key, keys.add(resource.key));
            assertFalse(resource.title.trim().isEmpty());
            assertFalse(resource.provider.trim().isEmpty());
            assertFalse(resource.teacher.trim().isEmpty());
            assertTrue("Unknown resource type: " + resource.type,
                    TYPES.contains(resource.type));
            assertFalse(resource.description.trim().isEmpty());
            assertTrue("Unknown resource degree: " + resource.degree,
                    DEGREES.contains(resource.degree));
            assertFalse(resource.topic.trim().isEmpty());
            assertFalse(resource.difficulty.trim().isEmpty());
            assertFalse(resource.language.trim().isEmpty());
            assertTrue("Resource URL must use HTTPS: " + resource.url,
                    resource.url.startsWith("https://"));
            assertTrue("Unknown cost status: " + resource.costStatus,
                    COST_STATUSES.contains(resource.costStatus));
        }
    }

    @Test
    public void namedSubjectsMatchCurriculumCatalogue() {
        Set<String> curriculumSubjects = new HashSet<>();
        for (CurriculumCatalogue.Entry entry : CurriculumCatalogue.all()) {
            curriculumSubjects.add(entry.degree + "|" + entry.name);
        }

        for (ResourceCatalogue.ResourceEntry resource : ResourceCatalogue.resources()) {
            if (resource.subject.trim().isEmpty()) {
                continue;
            }
            if ("ALL".equals(resource.degree)) {
                assertTrue("ALL-degree subject is not in either curriculum: "
                                + resource.subject,
                        curriculumSubjects.contains("CS|" + resource.subject)
                                || curriculumSubjects.contains("BBA|" + resource.subject));
            } else {
                assertTrue("Subject does not match curriculum for " + resource.key
                                + ": " + resource.degree + "|" + resource.subject,
                        curriculumSubjects.contains(resource.degree + "|" + resource.subject));
            }
        }
    }

    @Test
    public void gateSmashersSectionIsCompleteAndFilterable() {
        int gateResources = 0;
        int gatePlaylists = 0;
        Set<String> gateSubjects = new HashSet<>();
        for (ResourceCatalogue.ResourceEntry resource : ResourceCatalogue.resources()) {
            if ("Gate Smashers".equals(resource.provider)) {
                gateResources++;
                assertEquals("CS", resource.degree);
                if ("Playlist".equals(resource.type)) {
                    gatePlaylists++;
                    gateSubjects.add(resource.subject);
                    assertTrue(resource.url.contains("youtube.com/playlist?list="));
                }
            }
        }
        assertEquals(22, gateResources);
        assertEquals(19, gatePlaylists);
        assertTrue(gateSubjects.contains("Database Systems"));
        assertTrue(gateSubjects.contains("Operating Systems"));
        assertTrue(gateSubjects.contains("Computer Networks"));
        assertTrue(gateSubjects.contains("Compiler Construction"));
        assertTrue(gateSubjects.contains("Machine Learning"));
        assertTrue(gateSubjects.contains("Cloud Computing"));
    }

    @Test
    public void videoAndCourseFiltersHaveVerifiedEntries() {
        int videos = 0;
        int courses = 0;
        for (ResourceCatalogue.ResourceEntry resource : ResourceCatalogue.resources()) {
            if ("Playlist".equals(resource.type)
                    || "Video".equals(resource.type)
                    || "Channel".equals(resource.type)) {
                videos++;
            }
            if ("Course".equals(resource.type)) {
                courses++;
            }
        }
        assertTrue("Video Learning would be empty", videos > 0);
        assertTrue("Free Courses would be empty", courses > 0);
    }
}
