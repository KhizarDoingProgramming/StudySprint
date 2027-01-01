package com.example.studysprint.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Verified starter catalogue for StudySprint 4.0 Phases 3-5.
 *
 * <p>Every URL was checked against a search result or fetched provider page
 * on {@link #VERIFIED_AT}. Playlist and channel identifiers were copied from
 * those sources, never constructed or guessed. A small number of tracking
 * query parameters returned by search tools were removed; the destination
 * path itself was not changed. Items whose exact URL could not be verified
 * (for example, an AWS Skill Builder deep link and several teacher playlist
 * IDs) are deliberately excluded rather than approximated.
 *
 * <p>Cost labels are intentionally specific. "Free" does not silently imply
 * a recognised certificate, formal credit, or free certification exam where
 * the provider charges for those extras. Course availability can still
 * change after the verification date, so the app stores that date and offers
 * broken-link reporting.
 *
 * <p>Pure Java with no Android dependencies so catalogue integrity can be
 * unit tested on the JVM.
 */
public final class ResourceCatalogue {

    public static final String VERIFIED_AT = "2027-01-01";

    /** One teacher/channel directory entry before it is persisted. */
    public static final class TeacherEntry {
        public final String key;
        public final String name;
        public final String provider;
        public final String degree;
        public final String subjects;
        public final String topics;
        public final String language;
        public final String level;
        public final String style;
        public final String url;

        TeacherEntry(String key, String name, String provider, String degree,
                     String subjects, String topics, String language, String level,
                     String style, String url) {
            this.key = key;
            this.name = name;
            this.provider = provider;
            this.degree = degree;
            this.subjects = subjects;
            this.topics = topics;
            this.language = language;
            this.level = level;
            this.style = style;
            this.url = url;
        }
    }

    /** One learning resource before it is persisted. */
    public static final class ResourceEntry {
        public final String key;
        public final String title;
        public final String provider;
        public final String teacher;
        public final String type;
        public final String description;
        public final String degree;
        public final String subject;
        public final String topic;
        public final String difficulty;
        public final String language;
        public final String url;
        public final String costStatus;

        ResourceEntry(String key, String title, String provider, String teacher,
                      String type, String description, String degree, String subject,
                      String topic, String difficulty, String language, String url,
                      String costStatus) {
            this.key = key;
            this.title = title;
            this.provider = provider;
            this.teacher = teacher;
            this.type = type;
            this.description = description;
            this.degree = degree;
            this.subject = subject;
            this.topic = topic;
            this.difficulty = difficulty;
            this.language = language;
            this.url = url;
            this.costStatus = costStatus;
        }
    }

    private static final List<TeacherEntry> TEACHERS = buildTeachers();
    private static final List<ResourceEntry> RESOURCES = buildResources();

    private ResourceCatalogue() { }

    public static List<TeacherEntry> teachers() {
        return Collections.unmodifiableList(TEACHERS);
    }

    public static List<ResourceEntry> resources() {
        return Collections.unmodifiableList(RESOURCES);
    }

    private static List<TeacherEntry> buildTeachers() {
        List<TeacherEntry> list = new ArrayList<>();

        // Computer Science teachers and channels.
        teacher(list, "teacher-gate-smashers", "Gate Smashers", "Gate Smashers", "CS",
                "Database Systems, Operating Systems, Computer Networks, Data Structures and Algorithms, Theory of Automata, Compiler Construction, Software Engineering, Artificial Intelligence, Machine Learning",
                "Core CS playlists, SQL, C/C++, cloud computing, system design",
                "Hindi (English technical terms)", "Beginner-Intermediate",
                "Subject-wise complete playlists",
                "https://youtube.com/gatesmashers");
        teacher(list, "teacher-abdul-bari", "Abdul Bari", "Abdul Bari", "CS",
                "Design and Analysis of Algorithms, Data Structures and Algorithms",
                "Algorithm analysis, greedy methods, dynamic programming, graphs",
                "English", "Intermediate", "Theory-first lectures",
                "https://www.youtube.com/@abdul_bari");
        teacher(list, "teacher-jennys-lectures", "Jenny's Lectures CS IT",
                "Jayanti Khatri Lamba (Jenny)", "CS",
                "Data Structures and Algorithms, Database Systems, Operating Systems, Programming Fundamentals, Object Oriented Programming",
                "C, C++, Java, Python, DBMS, OS, algorithms",
                "English", "Beginner-Intermediate", "Concept lectures and examples",
                "https://www.youtube.com/@jennyslecturescsit");
        teacher(list, "teacher-neso-academy", "Neso Academy", "Neso Academy", "CS",
                "Computer Networks, Operating Systems, Database Systems, Theory of Automata, Digital Logic Design, Data Structures and Algorithms",
                "Core CS concepts and programming",
                "English", "Beginner-Intermediate", "Structured concept lectures",
                "https://www.youtube.com/@nesoacademy");
        teacher(list, "teacher-knowledgegate", "KnowledgeGATE by Sanchit Sir",
                "Knowledge Gate (Sanchit Jain)", "CS",
                "Database Systems, Operating Systems, Computer Networks, Design and Analysis of Algorithms, Theory of Automata, Compiler Construction",
                "Core CS revision and GATE-style preparation",
                "Hindi/Urdu mix", "Intermediate", "One-shot revision lectures",
                "https://www.youtube.com/@KNOWLEDGEGATE_kg");
        teacher(list, "teacher-codewithharry", "CodeWithHarry",
                "Haris Ali Khan (Harry)", "CS",
                "Programming Fundamentals, Object Oriented Programming, Web Technologies, Data Structures and Algorithms",
                "Python, web development, Java, C/C++, projects",
                "Hindi", "Beginner", "Practical programming tutorials",
                "https://www.youtube.com/@CodeWithHarry");
        teacher(list, "teacher-freecodecamp", "freeCodeCamp.org", "freeCodeCamp", "CS",
                "Programming Fundamentals, Web Technologies, Database Systems",
                "Full-length programming, maths and computer science courses",
                "English", "Beginner-Advanced", "Long-form free courses",
                "https://youtube.com/freecodecamp");
        teacher(list, "teacher-cs50", "CS50", "Harvard University", "CS",
                "Programming Fundamentals, Artificial Intelligence, Web Technologies, Database Systems",
                "Introductory computer science, Python, AI, web and SQL",
                "English", "Beginner-Intermediate", "University lectures and problem sets",
                "https://youtube.com/cs50");
        teacher(list, "teacher-mit-ocw", "MIT OpenCourseWare", "MIT", "CS",
                "Design and Analysis of Algorithms, Programming Fundamentals, Artificial Intelligence, Machine Learning",
                "Open university course materials across EECS and mathematics",
                "English", "Undergraduate-Graduate", "Open courseware; no certificate or credit",
                "https://ocw.mit.edu/");

        // BBA teachers and channels.
        teacher(list, "teacher-accounting-stuff", "Accounting Stuff",
                "Accounting Stuff / James", "BBA",
                "Financial Accounting I, Financial Accounting II",
                "Accounting equation, debits and credits, journals, statements, bookkeeping, QuickBooks",
                "English", "Beginner", "Short accounting tutorials",
                "https://www.youtube.com/@AccountingStuff");
        teacher(list, "teacher-edspira", "Edspira", "Edspira / Michael McLaughlin", "BBA",
                "Financial Accounting I, Financial Accounting II, Corporate Finance",
                "Financial, managerial and intermediate accounting; corporate finance; taxation; investing",
                "English", "Beginner-Advanced", "Accounting and finance lectures",
                "https://www.youtube.com/channel/UCzRF-OFuv8os-bGzANpQGqg");
        teacher(list, "teacher-farhat-lectures", "Farhat Lectures", "Farhat Lectures", "BBA",
                "Financial Accounting I, Financial Accounting II",
                "Accounting foundations, college accounting and professional-exam preparation",
                "English", "Beginner-Advanced", "Professor-led accounting instruction",
                "https://farhatlectures.com/about-me/");
        teacher(list, "teacher-professionals-legacy", "Professional's Legacy",
                "Professional's Legacy", "BBA",
                "Financial Accounting I, Financial Accounting II",
                "Bookkeeping, QuickBooks Online, Xero, Excel accounting, Pakistan CA/ACCA and BBA guidance",
                "Urdu/Hindi and English", "Beginner-Intermediate",
                "Pakistan-focused accounting and career guidance",
                "https://www.youtube.com/channel/UC0NDAeBU4f7Yfpt_2CxBUBw");
        teacher(list, "teacher-corporate-finance-institute", "Corporate Finance Institute",
                "Corporate Finance Institute (CFI)", "BBA",
                "Corporate Finance, Financial Management, Investment Analysis",
                "Financial statements, FP&A, forecasting, modelling, DCF, capital markets, M&A",
                "English", "Intermediate-Advanced", "Professional finance training",
                "https://www.youtube.com/channel/UCGtbVv_ACgV7difdVZ92NMw");
        teacher(list, "teacher-aswath-damodaran", "Aswath Damodaran",
                "Aswath Damodaran / NYU Stern", "BBA",
                "Corporate Finance, Investment Analysis",
                "Corporate finance, valuation and investment philosophies",
                "English", "Intermediate-Advanced", "University finance lectures",
                "https://www.youtube.com/channel/UCLvnJL8htRR1T9cbSccaoVw");
        teacher(list, "teacher-jacob-clifford", "Jacob Clifford", "Jacob Clifford", "BBA",
                "Microeconomics, Macroeconomics",
                "Supply and demand, elasticity, GDP, monopoly, business and personal finance",
                "English", "Beginner-Intermediate", "Visual economics lessons",
                "https://www.youtube.com/@JacobAClifford");
        teacher(list, "teacher-marginal-revolution-university",
                "Marginal Revolution University", "Marginal Revolution University", "BBA",
                "Microeconomics, Macroeconomics",
                "GDP, opportunity cost, consumer surplus, growth, inflation, investing, econometrics",
                "English", "Beginner-Intermediate", "Free economics video lessons",
                "https://www.youtube.com/@MarginalRevolutionUniversity");
        teacher(list, "teacher-professor-online", "Professor Online",
                "Professor Online / Dr Yasir Rashid", "BBA",
                "Principles of Marketing, Consumer Behavior, Digital Marketing",
                "Consumer behaviour, pricing, product strategy, integrated marketing communication, digital marketing",
                "Urdu", "Beginner-Intermediate", "Urdu marketing lectures",
                "https://www.youtube.com/channel/UCwTbSyY7sbT760M8yOAO6cg");
        teacher(list, "teacher-two-teachers", "Two Teachers", "Two Teachers", "BBA",
                "Principles of Marketing, Consumer Behavior",
                "Marketing mix, consumer behaviour, branding and business case studies",
                "English", "Beginner", "Business-studies articles and cases",
                "https://www.twoteachers.co.uk/blog/tags/business-studies");
        teacher(list, "teacher-mindtools", "Mindtools Kineo", "Mindtools Kineo", "BBA",
                "Principles of Management, Leadership and Change Management, Human Resource Management",
                "Leadership, productivity, time management, creativity, problem-solving, coaching, emotional intelligence",
                "English", "Beginner-Intermediate", "Workplace and management skills videos",
                "https://www.youtube.com/channel/UCQMAg3OSqJKZTbyuRvyVxyA");
        teacher(list, "teacher-crash-course", "Crash Course", "Crash Course", "BBA",
                "Business Communication, Principles of Management",
                "Business soft skills, negotiation, goals, teamwork, conflict, leadership and burnout",
                "English", "Beginner", "Short animated business lessons",
                "https://www.youtube.com/playlist?list=PLH2l6uzC4UEV7F8DJZvvSoAQyPoLAgPm0");
        teacher(list, "teacher-virtual-university-pakistan",
                "Virtual University of Pakistan", "Virtual University of Pakistan", "ALL",
                "Principles of Marketing, Entrepreneurship, Programming Fundamentals, Business Communication",
                "University course lectures across business, computing, English and Pakistan studies",
                "Urdu/English depending on course", "Beginner-Intermediate",
                "Official university course lectures",
                "https://www.youtube.com/channel/UCAQfQqunzE8frH3ukEbgOhA");

        return list;
    }

    private static List<ResourceEntry> buildResources() {
        List<ResourceEntry> list = new ArrayList<>();

        // ------------------------------------------------------------------
        // Gate Smashers: dedicated CS section. Provider spelling is exact so
        // the Learn hub provider filter can find every entry.
        // ------------------------------------------------------------------
        String gate = "Gate Smashers";
        String gateTeacher = "Varun Singla";
        String hindi = "Hindi (English technical terms)";
        resource(list, "gate-smashers-channel", "Gate Smashers", gate, gateTeacher,
                "Channel", "Official Gate Smashers YouTube channel for core computer science subjects.",
                "CS", "", "Core computer science", "All levels", hindi,
                "https://youtube.com/gatesmashers", "Free");
        resource(list, "gate-smashers-website", "Gate Smashers website", gate, gateTeacher,
                "Website", "Official website with core CS material and roadmaps. The wider site also sells paid exam courses.",
                "CS", "", "Core CS, roadmaps and notes", "All levels", hindi,
                "https://gatesmashers.com", "Free + paid courses");
        resource(list, "gate-smashers-free-library",
                "Free Computer Science Courses | Gate Smashers", gate, gateTeacher,
                "Course", "Free learning library with paths including DBMS, OS, networks, DSA, ML, C++, system design, TOC, COA and software engineering.",
                "CS", "Software Engineering", "Free CS learning paths", "Beginner-Intermediate", hindi,
                "https://www.gatesmashers.com/learn", "Free");
        resource(list, "gate-dbms-playlist", "Database Management System (DBMS) Complete Playlist",
                gate, gateTeacher, "Playlist", "DBMS, SQL basics, normalization and transactions.",
                "CS", "Database Systems", "DBMS and SQL", "Beginner", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiFAN6I8CuViBuCdJgiOkT2Y", "Free");
        resource(list, "gate-os-playlist", "Operating System (Complete Playlist)",
                gate, gateTeacher, "Playlist", "Operating systems, scheduling, deadlock and memory management.",
                "CS", "Operating Systems", "Scheduling, deadlock and memory", "Beginner", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiGz9donHRrE9I3Mwn6XdP8p", "Free");
        resource(list, "gate-networks-playlist", "Computer Networks (Complete Playlist)",
                gate, gateTeacher, "Playlist", "OSI/TCP-IP, routing and network protocols.",
                "CS", "Computer Networks", "OSI, TCP/IP, routing and protocols", "Beginner", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiGFBD2-2joCpWOLUrDLvVV_", "Free");
        resource(list, "gate-data-structures-playlist", "Data Structure",
                gate, gateTeacher, "Playlist", "Data structures for DSA preparation and coursework.",
                "CS", "Data Structures and Algorithms", "Data structures", "Intermediate", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiEwaANNt3OqJPVIxwp2ebiT", "Free");
        resource(list, "gate-algorithms-playlist", "Design and Analysis of Algorithms (DAA)",
                gate, gateTeacher, "Playlist", "Algorithm design and analysis topics.",
                "CS", "Design and Analysis of Algorithms", "Algorithms", "Intermediate", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiHcmS4i14bI0VrMbZTUvlTa", "Free");
        resource(list, "gate-toc-playlist", "Theory of Computation (TOC)",
                gate, gateTeacher, "Playlist", "Automata, grammars and theory of computation.",
                "CS", "Theory of Automata", "Automata and grammars", "Intermediate", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiFM9Lj5G9G_76adtyb4ef7i", "Free");
        resource(list, "gate-compiler-playlist", "Compiler Design (Complete Playlist)",
                gate, gateTeacher, "Playlist", "Compiler design and parsing.",
                "CS", "Compiler Construction", "Compiler design and parsing", "Intermediate", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiEKtKSIHYusizkESC42diyc", "Free");
        resource(list, "gate-coa-playlist", "Computer Organization and Architecture (COA)",
                gate, gateTeacher, "Playlist", "Computer architecture, cache, pipelining and addressing.",
                "CS", "Computer Organization and Assembly Language",
                "Cache, pipelining and addressing", "Intermediate", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiHMonh3G6QNKq53C6oNXGrX", "Free");
        resource(list, "gate-software-engineering-playlist", "Software Engineering",
                gate, gateTeacher, "Playlist", "Software development life cycle and testing.",
                "CS", "Software Engineering", "SDLC and testing", "Beginner", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiEed7SKZBnC6ypFDWYLRvB2", "Free");
        resource(list, "gate-ai-playlist", "Artificial Intelligence (Complete Playlist)",
                gate, gateTeacher, "Playlist", "AI search and knowledge representation.",
                "CS", "Artificial Intelligence", "Search and knowledge representation", "Intermediate", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiHGhOHV-nwb0HR5US5GFKFI", "Free");
        resource(list, "gate-ml-playlist", "Machine Learning",
                gate, gateTeacher, "Playlist", "Supervised and unsupervised machine learning.",
                "CS", "Machine Learning", "Supervised and unsupervised learning", "Intermediate", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiEXg5BV10k9THtjnS48yI-T", "Free");
        resource(list, "gate-discrete-maths-playlist", "Discrete Mathematics",
                gate, gateTeacher, "Playlist", "Logic, sets and graph basics for discrete structures.",
                "CS", "Discrete Structures", "Logic, sets and graphs", "Beginner-Intermediate", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiH2wwES9vPWsEL6ipTaUSl3", "Free");
        resource(list, "gate-digital-logic-playlist", "Digital Logic (Complete Playlist)",
                gate, gateTeacher, "Playlist", "Boolean algebra and digital circuits.",
                "CS", "Digital Logic Design", "Boolean algebra and circuits", "Beginner", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiGmXg4NoX6R31AsC5LeCPHe", "Free");
        resource(list, "gate-cloud-playlist", "Cloud Computing (Complete Course)",
                gate, gateTeacher, "Playlist", "Cloud computing concepts and services.",
                "CS", "Cloud Computing", "Cloud concepts", "Beginner", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiHRHVUtR-O52MsrdUSrzuy4", "Free");
        resource(list, "gate-system-design-playlist", "System Design",
                gate, gateTeacher, "Playlist", "System-design concepts useful for projects and interviews.",
                "CS", "Software Engineering", "System design", "Intermediate", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiHanm1nA5_fMwbx5dCNFkDX", "Free");
        resource(list, "gate-sql-playlist", "Structured Query Language (SQL)",
                gate, gateTeacher, "Playlist", "SQL for database coursework and practice.",
                "CS", "Database Systems", "SQL", "Beginner", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiHqU4HKL7-SITyuSIcD93id", "Free");
        resource(list, "gate-c-playlist", "Programming in C / C Programming",
                gate, gateTeacher, "Playlist", "C programming fundamentals.",
                "CS", "Programming Fundamentals", "C programming", "Beginner", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiGmiGl_DOuRMJYG8tOVuapB", "Free");
        resource(list, "gate-cpp-playlist", "C++ Programming (Complete Course)",
                gate, gateTeacher, "Playlist", "C++ programming course playlist.",
                "CS", "Object Oriented Programming", "C++ programming", "Beginner", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiF6yRNI5OHQsnUJQfl7Geqj", "Free");
        resource(list, "gate-deep-learning-playlist", "Deep Learning",
                gate, gateTeacher, "Playlist", "Deep learning including ANN, RNN and Transformers.",
                "CS", "Machine Learning", "Deep learning", "Intermediate", hindi,
                "https://youtube.com/playlist?list=PLxCzCOWd7aiHQ9Qyo70JCTkTxczPnVC6s", "Free");

        // Other verified CS teachers, channels and websites.
        resource(list, "abdul-bari-channel", "Abdul Bari", "Abdul Bari", "Abdul Bari",
                "Channel", "Algorithms and DSA theory channel.",
                "CS", "Design and Analysis of Algorithms", "Algorithms and DSA theory",
                "Intermediate", "English", "https://www.youtube.com/@abdul_bari", "Free");
        resource(list, "abdul-bari-algorithms-playlist", "Algorithms", "Abdul Bari", "Abdul Bari",
                "Playlist", "Complexity, greedy algorithms, dynamic programming and graphs.",
                "CS", "Design and Analysis of Algorithms", "Complexity, greedy, DP and graphs",
                "Intermediate", "English",
                "https://youtube.com/playlist?list=PLDN4rrl48XKpZkf03iYFl-O29szjTrs_O", "Free");
        resource(list, "jennys-lectures-channel", "Jenny's Lectures CS IT",
                "Jenny's Lectures", "Jayanti Khatri Lamba (Jenny)", "Channel",
                "DSA, C, C++, Java, Python, DBMS, operating systems and algorithms.",
                "CS", "Data Structures and Algorithms", "Core CS and programming",
                "Beginner-Intermediate", "English",
                "https://www.youtube.com/@jennyslecturescsit", "Free");
        resource(list, "jennys-lectures-website", "Jenny's Lectures (official site)",
                "Jenny's Lectures", "Jayanti Khatri Lamba (Jenny)", "Website",
                "Official site for DSA, DBMS, OS and programming; paid courses are also sold.",
                "CS", "Data Structures and Algorithms", "DSA, DBMS, OS and programming",
                "Beginner-Intermediate", "English", "https://www.jennyslectures.com/",
                "Free + paid courses");
        resource(list, "neso-academy-channel", "Neso Academy", "Neso Academy", "Neso Academy",
                "Channel", "Computer networks, OS, DBMS, TOC, COA, digital logic, DSA and C/C++.",
                "CS", "Computer Networks", "Core CS subjects", "Beginner-Intermediate", "English",
                "https://www.youtube.com/@nesoacademy", "Free");
        resource(list, "neso-academy-website", "Neso Academy (official site)",
                "Neso Academy", "Neso Academy", "Website",
                "Structured core-CS courses; free material sits alongside paid/membership offerings.",
                "CS", "Computer Networks", "Structured core CS courses",
                "Beginner-Intermediate", "English", "https://www.nesoacademy.org/",
                "Free + paid courses");
        resource(list, "neso-data-structures-playlist", "Data Structures (Neso Academy)",
                "Neso Academy", "Neso Academy", "Playlist",
                "Data structures playlist, linked through its verified introductory video URL.",
                "CS", "Data Structures and Algorithms", "Data structures", "Beginner", "English",
                "https://www.youtube.com/watch?v=xLetJpcjHS0&list=PLBlnK6fEyqRj9lld8sWIUNwlKfdUoPd1Y",
                "Free");
        resource(list, "knowledgegate-channel", "KnowledgeGATE by Sanchit Sir",
                "Knowledge Gate", "Sanchit Jain", "Channel",
                "Core CS subjects and GATE-style preparation.",
                "CS", "Operating Systems", "Core CS revision", "Intermediate", "Hindi/Urdu mix",
                "https://www.youtube.com/@KNOWLEDGEGATE_kg", "Free");
        resource(list, "knowledgegate-website", "KnowledgeGate (official site)",
                "Knowledge Gate", "Sanchit Jain", "Website",
                "Official site with GATE/NET CS courses and practice; paid courses are also offered.",
                "CS", "Operating Systems", "Core CS courses and practice", "Intermediate",
                "Hindi/English mix", "https://www.knowledgegate.ai", "Free + paid courses");
        resource(list, "knowledgegate-one-shots-playlist", "Subject-wise GATE one-shots",
                "Knowledge Gate", "Sanchit Jain", "Playlist",
                "Subject-wise one-shot revision lectures for core CS.",
                "CS", "Operating Systems", "Core CS one-shot revision", "Intermediate",
                "Hindi/Urdu mix",
                "https://www.youtube.com/playlist?list=PLmXKhU9FNesTaKDC-MKWt-rFuB8OwqrCY", "Free");
        resource(list, "codewithharry-channel", "CodeWithHarry", "CodeWithHarry",
                "Haris Ali Khan (Harry)", "Channel",
                "Python, web development, Java, C/C++, DSA and projects in Hindi.",
                "CS", "Programming Fundamentals", "Programming and projects", "Beginner", "Hindi",
                "https://www.youtube.com/@CodeWithHarry", "Free");
        resource(list, "codewithharry-website", "CodeWithHarry (official site)",
                "CodeWithHarry", "Haris Ali Khan (Harry)", "Website",
                "Tutorials, notes and source code; paid courses are also available.",
                "CS", "Programming Fundamentals", "Tutorials, notes and code", "Beginner",
                "Hindi/English", "https://www.codewithharry.com", "Free + paid courses");
        resource(list, "freecodecamp-channel", "freeCodeCamp.org", "freeCodeCamp",
                "freeCodeCamp", "Channel",
                "Full-length programming, mathematics and computer science courses.",
                "CS", "Web Technologies", "Programming and computer science",
                "Beginner-Advanced", "English", "https://youtube.com/freecodecamp", "Free");
        resource(list, "cs50-channel", "CS50", "Harvard University", "CS50", "Channel",
                "Introductory CS, Python, AI, web development and SQL.",
                "CS", "Programming Fundamentals", "Introductory computer science",
                "Beginner-Intermediate", "English", "https://youtube.com/cs50", "Free");
        resource(list, "mit-ocw-website", "MIT OpenCourseWare", "MIT", "MIT OpenCourseWare",
                "Website", "Free and open MIT course materials. OCW does not award credit or certification.",
                "CS", "Design and Analysis of Algorithms", "Open university course materials",
                "Undergraduate-Graduate", "English", "https://ocw.mit.edu/", "Free");

        // Verified CS courses and platforms.
        resource(list, "cs50x-course", "CS50x — Introduction to Computer Science",
                "Harvard University", "CS50", "Course",
                "Introductory CS with C, Python, SQL and web basics. The CS50 certificate is free when requirements are met; an optional verified edX certificate is paid.",
                "CS", "Programming Fundamentals", "C, Python, SQL, HTML/CSS/JavaScript",
                "Beginner", "English", "https://cs50.harvard.edu/x",
                "Free; optional paid verified certificate");
        resource(list, "mit-6006-course", "MIT 6.006 Introduction to Algorithms",
                "MIT OpenCourseWare", "MIT", "Course",
                "Algorithms and data structures course materials, including lecture resources and problem sets. No certificate.",
                "CS", "Design and Analysis of Algorithms", "Algorithms and data structures",
                "Undergraduate / Intermediate", "English",
                "https://ocw.mit.edu/courses/6-006-introduction-to-algorithms-fall-2011/pages/syllabus/",
                "Free");
        resource(list, "freecodecamp-curriculum", "freeCodeCamp curriculum / certifications",
                "freeCodeCamp", "freeCodeCamp", "Course",
                "Web development, JavaScript, Python, relational databases/SQL, back-end APIs and full-stack curriculum with free certificates.",
                "CS", "Web Technologies", "Web, JavaScript, Python, SQL and APIs",
                "Beginner-Intermediate", "English", "https://www.freecodecamp.org/learn/", "Free");
        resource(list, "khan-computer-programming",
                "Computer programming — JavaScript and the web", "Khan Academy", "Khan Academy",
                "Course", "Introductory JavaScript, HTML/CSS, SQL and advanced JavaScript units. No recognised certificate.",
                "CS", "Programming Fundamentals", "JavaScript, HTML/CSS and SQL", "Beginner",
                "English", "https://www.khanacademy.org/computing/computer-programming", "Free");
        resource(list, "cisco-networking-academy", "Cisco Networking Academy",
                "Cisco", "Cisco Networking Academy", "Course",
                "Free self-paced networking, cybersecurity, Python, data science and IoT courses. Proctored certification exams such as CCNA are paid separately.",
                "CS", "Computer Networks", "Networking, cybersecurity, Python and IoT",
                "Beginner-Intermediate", "English",
                "https://www.cisco.com/site/us/en/learn/training-certifications/training/netacad/index.html",
                "Free courses; paid certification exams");
        resource(list, "microsoft-learn-training", "Microsoft Learn training",
                "Microsoft", "Microsoft Learn", "Course",
                "Free Azure, AI, development, data and security training. Microsoft certification exams are paid separately.",
                "CS", "Cloud Computing", "Azure, AI, development, data and security",
                "Beginner-Advanced", "English and other languages",
                "https://learn.microsoft.com/en-us/training/",
                "Free training; paid certification exams");
        resource(list, "grow-with-google-courses", "Grow with Google — courses and tools",
                "Google", "Grow with Google", "Course",
                "Digital skills, AI, data, IT support, cloud and marketing learning. Some Google Career Certificates are paid through Coursera; this verified link is the APAC/ALL_in variant.",
                "ALL", "", "Digital skills, AI, data, IT, cloud and marketing", "Beginner",
                "English", "https://grow.google/intl/ALL_in/learn-skills/",
                "Free + paid courses");

        // ------------------------------------------------------------------
        // BBA teachers, channels and reference websites.
        // ------------------------------------------------------------------
        resource(list, "accounting-stuff-channel", "Accounting Stuff", "Accounting Stuff",
                "James", "Channel",
                "Accounting equation, debits/credits, journal entries, financial statements, bookkeeping and QuickBooks.",
                "BBA", "Financial Accounting I", "Accounting basics and bookkeeping", "Beginner",
                "English", "https://www.youtube.com/@AccountingStuff",
                "Free videos; optional paid extras");
        resource(list, "edspira-channel", "Edspira", "Edspira", "Michael McLaughlin", "Channel",
                "Financial, managerial and intermediate accounting, corporate finance, taxation and investing.",
                "BBA", "Financial Accounting II", "Accounting and corporate finance",
                "Beginner-Advanced", "English",
                "https://www.youtube.com/channel/UCzRF-OFuv8os-bGzANpQGqg", "Free");
        resource(list, "farhat-lectures-website", "Farhat Lectures — About Professor Mansour Farhat",
                "Farhat Lectures", "Professor Mansour Farhat", "Website",
                "Accounting foundations and college accounting from Professor Mansour Farhat. A free sample is offered; fuller courses and practice may be paid.",
                "BBA", "Financial Accounting I", "Accounting foundations and practice",
                "Beginner-Advanced", "English", "https://farhatlectures.com/about-me/",
                "Free sample; paid courses");
        resource(list, "professionals-legacy-channel", "Professional's Legacy",
                "Professional's Legacy", "Professional's Legacy", "Channel",
                "Bookkeeping, QuickBooks Online, Xero, Excel accounting and Pakistan CA/ACCA/BBA guidance.",
                "BBA", "Financial Accounting I", "Bookkeeping, accounting software and careers",
                "Beginner-Intermediate", "Urdu/Hindi and English",
                "https://www.youtube.com/channel/UC0NDAeBU4f7Yfpt_2CxBUBw", "Free");
        resource(list, "cfi-channel", "Corporate Finance Institute",
                "Corporate Finance Institute (CFI)", "Corporate Finance Institute", "Channel",
                "Corporate finance, statements, FP&A, forecasting, modelling, DCF, capital markets and M&A. CFI courses and certifications are mostly paid.",
                "BBA", "Corporate Finance", "Finance, modelling and valuation",
                "Intermediate-Advanced", "English",
                "https://www.youtube.com/channel/UCGtbVv_ACgV7difdVZ92NMw",
                "Free videos; paid courses");
        resource(list, "damodaran-channel", "Aswath Damodaran",
                "Aswath Damodaran / NYU Stern", "Aswath Damodaran", "Channel",
                "Corporate finance, valuation and investment philosophies from NYU Stern teaching.",
                "BBA", "Corporate Finance", "Valuation and investment", "Intermediate-Advanced",
                "English", "https://www.youtube.com/channel/UCLvnJL8htRR1T9cbSccaoVw", "Free");
        resource(list, "jacob-clifford-channel", "Jacob Clifford", "Jacob Clifford",
                "Jacob Clifford", "Channel",
                "Microeconomics, macroeconomics, elasticity, GDP, monopoly, business and personal finance.",
                "BBA", "Microeconomics", "Micro and macroeconomics", "Beginner-Intermediate",
                "English", "https://www.youtube.com/@JacobAClifford",
                "Free videos; optional paid review material");
        resource(list, "mru-channel", "Marginal Revolution University",
                "Marginal Revolution University", "Marginal Revolution University", "Channel",
                "Microeconomics, macroeconomics, GDP, opportunity cost, consumer surplus, growth, inflation and econometrics.",
                "BBA", "Microeconomics", "Economics foundations", "Beginner-Intermediate",
                "English", "https://www.youtube.com/@MarginalRevolutionUniversity", "Free");
        resource(list, "professor-online-channel", "Professor Online", "Professor Online",
                "Dr Yasir Rashid", "Channel",
                "Principles of Marketing, consumer behaviour, pricing, product strategy, integrated marketing communication and digital marketing in Urdu.",
                "BBA", "Principles of Marketing", "Marketing principles and strategy",
                "Beginner-Intermediate", "Urdu",
                "https://www.youtube.com/channel/UCwTbSyY7sbT760M8yOAO6cg", "Free");
        resource(list, "two-teachers-business-studies", "Two Teachers — Business Studies",
                "Two Teachers", "Two Teachers", "Website",
                "Marketing mix, consumer behaviour, branding and business case-study articles.",
                "BBA", "Principles of Marketing", "Marketing mix and consumer behaviour",
                "Beginner", "English", "https://www.twoteachers.co.uk/blog/tags/business-studies",
                "Free");
        resource(list, "mindtools-channel", "Mindtools Kineo", "Mindtools Kineo",
                "Mindtools Kineo", "Channel",
                "Leadership, management, productivity, time management, creativity, problem-solving, coaching and emotional intelligence. Fuller Mindtools content is paid membership.",
                "BBA", "Principles of Management", "Leadership and management skills",
                "Beginner-Intermediate", "English",
                "https://www.youtube.com/channel/UCQMAg3OSqJKZTbyuRvyVxyA",
                "Free videos; paid membership");
        resource(list, "crash-course-business-soft-skills", "Crash Course: Business – Soft Skills",
                "Crash Course", "Crash Course", "Playlist",
                "Business communication, negotiation, SMART goals, time management, decision-making, teamwork, conflict, leadership, power and burnout.",
                "BBA", "Business Communication", "Business soft skills", "Beginner", "English",
                "https://www.youtube.com/playlist?list=PLH2l6uzC4UEV7F8DJZvvSoAQyPoLAgPm0", "Free");
        resource(list, "virtual-university-channel", "Virtual University of Pakistan",
                "Virtual University of Pakistan", "Virtual University of Pakistan", "Channel",
                "Official university course lectures across business, marketing, computing, English, Pakistan studies and other subjects.",
                "ALL", "", "University course lectures", "Beginner-Intermediate",
                "Urdu/English depending on course",
                "https://www.youtube.com/channel/UCAQfQqunzE8frH3ukEbgOhA", "Free");

        // Verified BBA courses.
        resource(list, "khan-economics-course", "Economics", "Khan Academy", "Khan Academy",
                "Course", "Macroeconomics, microeconomics, finance and capital markets, and personal finance course hub.",
                "BBA", "Microeconomics", "Micro, macro, finance and capital markets",
                "Beginner-Intermediate", "English", "https://www.khanacademy.org/economics-finance-domain",
                "Free");
        resource(list, "khan-financial-literacy-course", "Financial Literacy",
                "Khan Academy", "Khan Academy", "Course",
                "Budgeting, saving, credit, loans, insurance, investing, retirement, fraud, careers, taxes and banking. Some tax, insurance, retirement and credit content is US-specific.",
                "BBA", "Business Finance", "Personal finance foundations", "Beginner", "English",
                "https://www.khanacademy.org/college-careers-more/financial-literacy", "Free");
        resource(list, "nptel-marketing-management-course", "Marketing Management – I",
                "NPTEL / IIT Kanpur", "IIT Kanpur", "Course",
                "Marketing principles, practices and process. Lectures and assignments are free; the proctored certificate exam is paid, and enrolment depends on the current run.",
                "BBA", "Marketing Management", "Marketing principles and process",
                "Undergraduate / Beginner-Intermediate", "English",
                "https://nptel.ac.in/courses/110104068", "Free learning / paid certificate");
        resource(list, "nptel-corporate-finance-course", "Corporate Finance",
                "NPTEL / IIT Kharagpur", "IIT Kharagpur", "Course",
                "Capital budgeting, capital structure, working capital, payout policy, valuation and risk-return. Learning is free; the proctored certificate exam is paid and run availability varies.",
                "BBA", "Corporate Finance", "Capital budgeting, structure and valuation",
                "Intermediate-Advanced", "English", "https://nptel.ac.in/courses/110105156",
                "Free learning / paid certificate");
        resource(list, "nptel-financial-accounting-course", "Financial Accounting",
                "NPTEL / IIT Bombay", "IIT Bombay", "Course",
                "Financial accounting and reporting, terminology, recording transactions and analysing statements. Learning is free; the proctored certificate exam is paid and run availability varies.",
                "BBA", "Financial Accounting I", "Recording and analysing financial statements",
                "Beginner-Intermediate", "English", "https://nptel.ac.in/courses/110101131",
                "Free learning / paid certificate");
        resource(list, "openlearn-money-business-catalogue", "Money & Business — Free Courses",
                "OpenLearn / The Open University", "The Open University", "Course",
                "Free business catalogue covering communication, leadership, entrepreneurship, marketing, cost accounting, HRM and money management. Statements of Participation do not carry formal credit.",
                "BBA", "Principles of Management", "Business and management course catalogue",
                "Introductory-Advanced", "English",
                "https://www.open.edu/openlearn/money-management/free-courses?page=0", "Free");
        resource(list, "openlearn-marketing-communications-course",
                "Marketing Communications in the Digital Age",
                "OpenLearn / The Open University", "The Open University", "Course",
                "Marketing communication models, digital tools, media selection, message appeals and ethics. Free Statement of Participation; no formal credit.",
                "BBA", "Strategic Marketing", "Digital marketing communications", "Intermediate",
                "English",
                "https://www.open.edu/openlearn/money-business/marketing/marketing-communications-the-digital-age/content-section-0?active-tab=description-tab",
                "Free");
        resource(list, "openlearn-cost-accounting-course",
                "Fundamentals of Cost Accounting and Environmental Management Accounting",
                "OpenLearn / The Open University", "The Open University", "Course",
                "Cost behaviour, fixed and variable costs, direct and indirect costs, cost objects and centres, and environmental management accounting. No formal credit.",
                "BBA", "Cost Accounting", "Cost behaviour and environmental accounting",
                "Intermediate", "English",
                "https://www.open.edu/openlearn/money-business/fundamentals-cost-accounting-and-environmental-management-accounting/content-section-0?active-tab=description-tab",
                "Free");
        resource(list, "openlearn-hrm-edi-course", "Human Resource Management and EDI",
                "OpenLearn / The Open University", "The Open University", "Course",
                "HRM, equality, diversity and inclusion, fairness, talent management, legal compliance, HR policy and training. No formal credit.",
                "BBA", "Human Resource Management", "HRM, EDI and talent management", "Advanced",
                "English",
                "https://www.open.edu/openlearn/money-business/human-resource-management-and-edi/content-section-0?active-tab=description-tab",
                "Free");
        resource(list, "openlearn-entrepreneurship-course",
                "Entrepreneurship – From Ideas to Reality",
                "OpenLearn / The Open University", "The Open University", "Course",
                "Business ideas, models, funding, business types, location, risk, growth and pitching. The free digital badge is not OU-accredited and carries no formal credit.",
                "BBA", "Entrepreneurship", "Business ideas, funding and growth", "Intermediate",
                "English",
                "https://www.open.edu/openlearn/money-business/entrepreneurship-ideas-reality/content-section-overview?active-tab=description-tab",
                "Free");
        resource(list, "cfi-careers-in-finance-course", "Careers in Finance",
                "Corporate Finance Institute", "Corporate Finance Institute", "Course",
                "Finance industry structure, investment banking, FP&A, lending, private equity, hedge funds, capital markets, venture capital and finance careers. CFI identifies this as its full free course; most other CFI courses are paid or preview-only.",
                "BBA", "Corporate Finance", "Finance careers and industry structure", "Beginner",
                "English", "https://corporatefinanceinstitute.com/course/careers-in-finance/", "Free");
        resource(list, "hubspot-digital-marketing-course", "Digital Marketing Certification Course",
                "HubSpot Academy", "HubSpot Academy", "Course",
                "Digital strategy, SEO, content, email, social media, advertising, inbound marketing and reporting. A free HubSpot Academy account is required.",
                "BBA", "Digital Marketing", "Digital marketing strategy and channels", "Beginner",
                "English", "https://academy.hubspot.com/courses/digital-marketing", "Free");
        resource(list, "hubspot-inbound-optimization-course",
                "Inbound Marketing Optimization Certification", "HubSpot Academy",
                "HubSpot Academy", "Course",
                "Inbound strategy, analytics, conversational marketing, conversion-rate optimisation, customer insights and website UX. A free account is required.",
                "BBA", "Digital Marketing", "Inbound optimisation and analytics", "Intermediate",
                "English", "https://academy.hubspot.com/courses/inbound-marketing-optimization",
                "Free");
        resource(list, "google-skillshop-digital-marketing-course",
                "Fundamentals of Digital Marketing", "Google Skillshop / Grow with Google",
                "Google Skillshop", "Course",
                "Digital marketing fundamentals, AI tools, video marketing and online growth. Completion gives a Skillshop Badge/Award, not the retired Digital Garage certificate.",
                "BBA", "Digital Marketing", "Digital marketing fundamentals", "Beginner", "English",
                "https://skillshop.exceedlms.com/student/catalog/list?search=digital+marketing",
                "Free");
        resource(list, "alison-business-management-entrepreneurship-course",
                "Diploma in Business Management and Entrepreneurship", "Alison", "Alison",
                "Course",
                "Business structures, management, operations, HR, projects, risk, financial statements, lean startup and entrepreneurship. Learning is free; the diploma certificate is paid and is not a university degree.",
                "BBA", "Principles of Management", "Management and entrepreneurship",
                "Beginner-Intermediate", "English",
                "https://alison.com/course/diploma-in-business-management-and-entrepreneurship-revised-2017",
                "Free learning / paid certificate");
        resource(list, "saylor-principles-of-marketing-course", "BUS203: Principles of Marketing",
                "Saylor University", "Saylor University", "Course",
                "Marketing process, consumer needs, value proposition, product and service decisions, communication, delivery and exchange of value. Saylor states a free certificate.",
                "BBA", "Principles of Marketing", "Marketing process and value creation",
                "Beginner-Intermediate", "English", "https://learn.saylor.org/course/bus203",
                "Free");
        resource(list, "saylor-principles-of-management-course", "BUS208: Principles of Management",
                "Saylor University", "Saylor University", "Course",
                "Management fundamentals, organisational goals, resources, manager tasks and business growth. Saylor states a free certificate.",
                "BBA", "Principles of Management", "Management fundamentals",
                "Beginner-Intermediate", "English", "https://learn.saylor.org/course/bus208",
                "Free");
        resource(list, "saylor-human-resource-management-course",
                "BUS301: Human Resource Management", "Saylor University", "Saylor University",
                "Course",
                "HRM, employee relations, performance and discipline, policies, ethics, legal compliance and workplace expectations. Some employment-law content may be US-oriented; check certificate terms at enrolment.",
                "BBA", "Human Resource Management", "HRM and employee relations", "Intermediate",
                "English", "https://learn.saylor.org/course/bus301", "Free");
        resource(list, "vu-mgt301-principles-of-marketing-course",
                "VU MGT301: Principles of Marketing",
                "Virtual University of Pakistan (indexed by Sabaq/DanixSoft)",
                "Virtual University of Pakistan", "Course",
                "Marketing orientations, strategy, consumer behaviour, segmentation, positioning, products, brands, pricing and promotion. Sabaq is the index; videos play from VU's official channel and no certificate is issued.",
                "BBA", "Principles of Marketing", "Marketing strategy and consumer behaviour",
                "Beginner", "English with Urdu explanation",
                "https://sabaq.danixsoft.com/courses/vu-mgt301-principles-of-marketing", "Free");
        resource(list, "vu-mgt602-entrepreneurship-course", "VU MGT602: Entrepreneurship",
                "Virtual University of Pakistan (indexed by Sabaq/DanixSoft)",
                "Virtual University of Pakistan", "Course",
                "Entrepreneur skills, opportunity recognition, business planning, market research, branding, financing, growth and ethics. Sabaq is the index; no certificate is issued.",
                "BBA", "Entrepreneurship", "Opportunity, planning, financing and growth",
                "Beginner-Intermediate", "Urdu and English",
                "https://sabaq.danixsoft.com/courses/vu-mgt602-entrepreneurship", "Free");
        resource(list, "saima-accounting-basics-course",
                "Accounting Basics in Urdu/Hindi by Saima Academy",
                "Saima Academy (indexed by Sabaq/DanixSoft)", "Saima Academy", "Course",
                "Accounting cycle, transactions, T-accounts, trial balance, statements, journals, adjusting and closing entries, and depreciation. Sabaq is the index; no certificate is issued.",
                "BBA", "Financial Accounting I", "Accounting cycle and financial statements",
                "Beginner", "Urdu/Hindi",
                "https://sabaq.danixsoft.com/courses/accounting-basics-urdu-hindi-saima-academy",
                "Free");

        // Verified BBA reference websites. The paid Mindtools membership page
        // is intentionally omitted; its free-to-watch channel is included.
        resource(list, "accountingtools-dictionary", "Dictionary of Accounting Topics",
                "AccountingTools", "AccountingTools", "Website",
                "A-Z accounting definitions and topic reference. AccountingTools books and CPE courses are paid.",
                "BBA", "Financial Accounting I", "Accounting terminology reference",
                "Beginner-Advanced", "English", "https://www.accountingtools.com/dictionary",
                "Free reference; paid books/courses");
        resource(list, "investopedia-website", "Investopedia", "Investopedia", "Investopedia",
                "Website",
                "Finance, investing, accounting, economics, markets and personal-finance definitions and explainers. Educational reference only, not personalised financial advice.",
                "BBA", "Business Finance", "Finance and accounting reference",
                "Beginner-Intermediate", "English", "https://www.investopedia.com/", "Free");
        resource(list, "wall-street-prep-free-resources", "Wall Street Prep Free Resources",
                "Wall Street Prep", "Wall Street Prep", "Website",
                "Free financial modelling, Excel, accounting, valuation, corporate finance, capital markets and interview-preparation resources. Main programmes are paid.",
                "BBA", "Corporate Finance", "Modelling, valuation and interview preparation",
                "Intermediate-Advanced", "English",
                "https://www.wallstreetprep.com/free-resources/",
                "Free resources; paid programmes");

        return list;
    }

    private static void teacher(List<TeacherEntry> list, String key, String name,
                                String provider, String degree, String subjects, String topics,
                                String language, String level, String style, String url) {
        list.add(new TeacherEntry(key, name, provider, degree, subjects, topics,
                language, level, style, url));
    }

    private static void resource(List<ResourceEntry> list, String key, String title,
                                 String provider, String teacher, String type,
                                 String description, String degree, String subject,
                                 String topic, String difficulty, String language,
                                 String url, String costStatus) {
        list.add(new ResourceEntry(key, title, provider, teacher, type, description,
                degree, subject, topic, difficulty, language, url, costStatus));
    }
}
