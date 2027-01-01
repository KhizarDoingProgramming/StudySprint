package com.example.studysprint.data;

import com.example.studysprint.data.model.AcademicProfile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Built-in curriculum template: standard HEC-style subject names for
 * BS Computer Science and BBA, semesters 1-8.
 *
 * <p>These are editable starting points, not a claim about any single
 * university's exact scheme of studies: students can deselect catalogue
 * subjects and add their own custom subjects (with their university's
 * course codes). Course codes are deliberately left blank here because
 * they differ between universities.
 *
 * <p>Pure Java with no Android dependencies so the data can be unit tested.
 */
public final class CurriculumCatalogue {

    /** One catalogue entry before it is persisted (no database id yet). */
    public static final class Entry {
        public final String degree;
        public final int semester;
        public final String name;

        Entry(String degree, int semester, String name) {
            this.degree = degree;
            this.semester = semester;
            this.name = name;
        }
    }

    private static final List<Entry> ENTRIES = build();

    private CurriculumCatalogue() { }

    public static List<Entry> all() {
        return Collections.unmodifiableList(ENTRIES);
    }

    public static List<Entry> forDegreeSemester(String degree, int semester) {
        List<Entry> result = new ArrayList<>();
        for (Entry e : ENTRIES) {
            if (e.degree.equals(degree) && e.semester == semester) result.add(e);
        }
        return result;
    }

    /** Suggestions for the university field; free text is always allowed. */
    public static final String[] UNIVERSITY_SUGGESTIONS = {
            "Arid Agriculture University Rawalpindi",
            "COMSATS University Islamabad",
            "FAST National University",
            "National University of Sciences and Technology (NUST)",
            "University of Engineering and Technology Lahore",
            "University of the Punjab",
            "University of Karachi",
            "Institute of Business Administration (IBA) Karachi",
            "Lahore University of Management Sciences (LUMS)",
            "Bahria University",
            "Air University",
            "International Islamic University Islamabad",
            "Virtual University of Pakistan",
            "University of Central Punjab",
            "Riphah International University",
            "Government College University Lahore",
            "Quaid-i-Azam University",
            "University of Peshawar",
            "University of Sindh",
            "Bahauddin Zakariya University"
    };

    private static List<Entry> build() {
        List<Entry> list = new ArrayList<>();
        String cs = AcademicProfile.DEGREE_CS;
        String bba = AcademicProfile.DEGREE_BBA;

        // ---- BS Computer Science ----
        add(list, cs, 1, "Programming Fundamentals",
                "Introduction to Information and Communication Technologies",
                "Calculus and Analytical Geometry",
                "Applied Physics",
                "English Composition and Comprehension",
                "Islamic Studies / Ethics");
        add(list, cs, 2, "Object Oriented Programming",
                "Discrete Structures",
                "Multivariable Calculus",
                "Digital Logic Design",
                "Communication and Presentation Skills",
                "Pakistan Studies");
        add(list, cs, 3, "Data Structures and Algorithms",
                "Computer Organization and Assembly Language",
                "Database Systems",
                "Probability and Statistics",
                "Linear Algebra",
                "Software Engineering");
        add(list, cs, 4, "Operating Systems",
                "Design and Analysis of Algorithms",
                "Computer Networks",
                "Theory of Automata",
                "Numerical Computing",
                "Technical and Business Writing");
        add(list, cs, 5, "Compiler Construction",
                "Web Technologies",
                "Artificial Intelligence",
                "Information Security",
                "Human Computer Interaction",
                "Professional Practices");
        add(list, cs, 6, "Machine Learning",
                "Mobile Application Development",
                "Distributed Systems",
                "Data Science Fundamentals",
                "Cloud Computing",
                "CS Elective I");
        add(list, cs, 7, "Final Year Project I",
                "Big Data Analytics",
                "Computer Vision",
                "Natural Language Processing",
                "CS Elective II",
                "CS Elective III");
        add(list, cs, 8, "Final Year Project II",
                "Entrepreneurship",
                "Internet of Things",
                "CS Elective IV",
                "CS Elective V");

        // ---- BBA ----
        add(list, bba, 1, "Principles of Management",
                "Financial Accounting I",
                "Microeconomics",
                "Business Mathematics",
                "English Composition and Comprehension",
                "Introduction to Computing");
        add(list, bba, 2, "Principles of Marketing",
                "Financial Accounting II",
                "Macroeconomics",
                "Business Statistics",
                "Business Communication",
                "Islamic Studies / Ethics");
        add(list, bba, 3, "Cost Accounting",
                "Organizational Behavior",
                "Business Finance",
                "Marketing Management",
                "Business Law",
                "Pakistan Studies");
        add(list, bba, 4, "Financial Management",
                "Human Resource Management",
                "Operations Management",
                "Consumer Behavior",
                "Business Research Methods",
                "Entrepreneurship");
        add(list, bba, 5, "Corporate Finance",
                "Strategic Marketing",
                "Supply Chain Management",
                "Management Information Systems",
                "Business Ethics",
                "BBA Elective I");
        add(list, bba, 6, "Strategic Management",
                "International Business",
                "Investment Analysis",
                "Brand Management",
                "Project Management",
                "BBA Elective II");
        add(list, bba, 7, "Business Analytics",
                "E-Commerce",
                "Leadership and Change Management",
                "Final Year Project I / Internship",
                "BBA Elective III",
                "BBA Elective IV");
        add(list, bba, 8, "Corporate Governance",
                "Small Business Management",
                "Digital Marketing",
                "Final Year Project II",
                "BBA Elective V",
                "BBA Elective VI");

        return list;
    }

    private static void add(List<Entry> list, String degree, int semester, String... names) {
        for (String name : names) {
            list.add(new Entry(degree, semester, name));
        }
    }
}
