package com.example.studysprint;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studysprint.data.CurriculumCatalogue;
import com.example.studysprint.data.QuestionBank;
import com.example.studysprint.data.ResourceCatalogue;

import java.util.ArrayList;
import java.util.List;

/**
 * Internal data source (SQLite) for StudySprint.
 *
 * <p>v1 (Assignments 3-4): study tasks and revision notes, seeded on first run.
 * <p>v2 (StudySprint 4.0 Phase 2): academic profiles, the CS/BBA subject
 * catalogue (including per-user custom subjects) and profile subject
 * selections. The v1 -&gt; v2 migration is additive only: existing tasks,
 * notes and user data are preserved.
 *
 * <p>New 4.0 features should go through a repository (see
 * {@code data.repository}) rather than calling this helper from Activities.
 */
public class StudySprintDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "studysprint.db";
    public static final int DB_VERSION = 3;

    public static final String TABLE_TASKS = "tasks";
    public static final String TABLE_NOTES = "notes";

    // StudySprint 4.0 Phase 2 tables.
    public static final String TABLE_ACADEMIC_PROFILES = "academic_profiles";
    public static final String TABLE_SUBJECTS = "subjects";
    public static final String TABLE_PROFILE_SUBJECTS = "profile_subjects";

    public static final String COL_ID = "_id";
    public static final String COL_TITLE = "title";
    public static final String COL_SUBJECT = "subject";
    public static final String COL_PRIORITY = "priority";
    public static final String COL_STATUS = "status";
    public static final String COL_DUE_DATE = "due_date";
    public static final String COL_CONTENT = "content";

    public static final String STATUS_TODO = "todo";
    public static final String STATUS_DOING = "doing";
    public static final String STATUS_DONE = "done";

    public static final String PRIORITY_HIGH = "High";
    public static final String PRIORITY_MEDIUM = "Medium";
    public static final String PRIORITY_LOW = "Low";

    private static StudySprintDbHelper instance;

    public static synchronized StudySprintDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new StudySprintDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    private StudySprintDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_TASKS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_SUBJECT + " TEXT NOT NULL, "
                + COL_PRIORITY + " TEXT NOT NULL, "
                + COL_STATUS + " TEXT NOT NULL, "
                + COL_DUE_DATE + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_NOTES + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_SUBJECT + " TEXT NOT NULL, "
                + COL_CONTENT + " TEXT NOT NULL)");

        seedTasks(db);
        seedNotes(db);
        createAcademicTables(db);
        seedSubjectCatalogue(db);
        createLibraryTables(db);
        seedLibraryCatalogue(db);
    }

    /**
     * Creates the 4.0 academic tables if they do not exist yet.
     * Safe to call from both onCreate (fresh install) and onUpgrade
     * (existing v3.0 install); never touches tasks/notes.
     */
    static void createAcademicTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ACADEMIC_PROFILES + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_email TEXT NOT NULL UNIQUE, "
                + "degree TEXT NOT NULL CHECK (degree IN ('CS','BBA')), "
                + "university TEXT NOT NULL, "
                + "current_semester INTEGER NOT NULL CHECK (current_semester BETWEEN 1 AND 8), "
                + "academic_year TEXT NOT NULL, "
                + "study_goals TEXT NOT NULL DEFAULT '', "
                + "created_at INTEGER NOT NULL, "
                + "updated_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SUBJECTS + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "degree TEXT NOT NULL CHECK (degree IN ('CS','BBA')), "
                + "semester INTEGER NOT NULL CHECK (semester BETWEEN 1 AND 8), "
                + "code TEXT NOT NULL DEFAULT '', "
                + "name TEXT NOT NULL, "
                + "is_custom INTEGER NOT NULL DEFAULT 0, "
                + "owner_email TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_PROFILE_SUBJECTS + " ("
                + "profile_id INTEGER NOT NULL REFERENCES " + TABLE_ACADEMIC_PROFILES + "(_id) ON DELETE CASCADE, "
                + "subject_id INTEGER NOT NULL REFERENCES " + TABLE_SUBJECTS + "(_id) ON DELETE CASCADE, "
                + "selected_at INTEGER NOT NULL, "
                + "PRIMARY KEY (profile_id, subject_id))");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_subjects_degree_semester ON "
                + TABLE_SUBJECTS + " (degree, semester)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_profile_subjects_subject ON "
                + TABLE_PROFILE_SUBJECTS + " (subject_id)");
        // Catalogue subjects are unique per degree+semester+name (case-insensitive);
        // custom subjects are unique per owner+degree+semester+name.
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_subjects_catalogue_unique ON "
                + TABLE_SUBJECTS + " (degree, semester, lower(name)) WHERE is_custom = 0");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_subjects_custom_unique ON "
                + TABLE_SUBJECTS + " (owner_email, degree, semester, lower(name)) WHERE is_custom = 1");
    }

    /** Inserts the built-in CS/BBA catalogue; idempotent via the unique index. */
    static void seedSubjectCatalogue(SQLiteDatabase db) {
        for (CurriculumCatalogue.Entry entry : CurriculumCatalogue.all()) {
            ContentValues values = new ContentValues();
            values.put("degree", entry.degree);
            values.put("semester", entry.semester);
            values.put("code", "");
            values.put("name", entry.name);
            values.put("is_custom", 0);
            db.insertWithOnConflict(TABLE_SUBJECTS, null, values,
                    SQLiteDatabase.CONFLICT_IGNORE);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Additive migrations only. Existing user data (tasks, notes) is
        // never dropped; each step creates what the new version needs.
        if (oldVersion < 2) {
            createAcademicTables(db);
            seedSubjectCatalogue(db);
        }
        if (oldVersion < 3) {
            createLibraryTables(db);
            seedLibraryCatalogue(db);
        }
    }


    // ------------------------------------------------------------------
    // StudySprint 4.0 Phases 3-9 tables (DB v3, additive)
    // ------------------------------------------------------------------

    public static final String TABLE_TEACHERS = "teachers";
    public static final String TABLE_RESOURCES = "educational_resources";
    public static final String TABLE_RESOURCE_BOOKMARKS = "resource_bookmarks";
    public static final String TABLE_VIDEO_HISTORY = "video_history";
    public static final String TABLE_COURSE_PROGRESS = "course_progress";
    public static final String TABLE_FLASHCARDS = "flashcards";
    public static final String TABLE_QUIZ_QUESTIONS = "quiz_questions";
    public static final String TABLE_QUIZ_ATTEMPTS = "quiz_attempts";
    public static final String TABLE_QUESTION_BOOKMARKS = "question_bookmarks";
    public static final String TABLE_APPLICATIONS = "applications";
    public static final String TABLE_ACTIVITY_LOG = "activity_log";

    static void createLibraryTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_TEACHERS + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "stable_key TEXT NOT NULL UNIQUE, "
                + "name TEXT NOT NULL, provider TEXT NOT NULL, "
                + "degree TEXT NOT NULL, subjects TEXT NOT NULL DEFAULT '', "
                + "topics TEXT NOT NULL DEFAULT '', language TEXT NOT NULL DEFAULT '', "
                + "level TEXT NOT NULL DEFAULT '', style TEXT NOT NULL DEFAULT '', "
                + "url TEXT NOT NULL, verified_at TEXT NOT NULL)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_RESOURCES + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "stable_key TEXT NOT NULL UNIQUE, "
                + "title TEXT NOT NULL, provider TEXT NOT NULL, "
                + "teacher_name TEXT NOT NULL DEFAULT '', "
                + "type TEXT NOT NULL, description TEXT NOT NULL DEFAULT '', "
                + "degree TEXT NOT NULL, subject_name TEXT NOT NULL DEFAULT '', "
                + "topic TEXT NOT NULL DEFAULT '', difficulty TEXT NOT NULL DEFAULT '', "
                + "language TEXT NOT NULL DEFAULT '', url TEXT NOT NULL, "
                + "cost_status TEXT NOT NULL DEFAULT 'Free', "
                + "verified_at TEXT NOT NULL, availability TEXT NOT NULL DEFAULT 'Available')");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_resources_degree_subject ON "
                + TABLE_RESOURCES + " (degree, subject_name)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_resources_type ON "
                + TABLE_RESOURCES + " (type)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_RESOURCE_BOOKMARKS + " ("
                + "user_email TEXT NOT NULL, "
                + "resource_id INTEGER NOT NULL REFERENCES " + TABLE_RESOURCES + "(_id) ON DELETE CASCADE, "
                + "created_at INTEGER NOT NULL, PRIMARY KEY (user_email, resource_id))");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_VIDEO_HISTORY + " ("
                + "user_email TEXT NOT NULL, "
                + "resource_id INTEGER NOT NULL REFERENCES " + TABLE_RESOURCES + "(_id) ON DELETE CASCADE, "
                + "title TEXT NOT NULL, url TEXT NOT NULL, provider TEXT NOT NULL DEFAULT '', "
                + "watched_at INTEGER NOT NULL, PRIMARY KEY (user_email, resource_id))");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_COURSE_PROGRESS + " ("
                + "user_email TEXT NOT NULL, "
                + "resource_id INTEGER NOT NULL REFERENCES " + TABLE_RESOURCES + "(_id) ON DELETE CASCADE, "
                + "status TEXT NOT NULL DEFAULT 'Not started', updated_at INTEGER NOT NULL, "
                + "PRIMARY KEY (user_email, resource_id))");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_FLASHCARDS + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_email TEXT NOT NULL, deck TEXT NOT NULL DEFAULT 'General', "
                + "subject_name TEXT NOT NULL DEFAULT '', "
                + "front TEXT NOT NULL, back TEXT NOT NULL, "
                + "ease REAL NOT NULL DEFAULT 2.5, repetitions INTEGER NOT NULL DEFAULT 0, "
                + "interval_days INTEGER NOT NULL DEFAULT 0, "
                + "due_at INTEGER NOT NULL, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_flashcards_due ON "
                + TABLE_FLASHCARDS + " (user_email, due_at)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_QUIZ_QUESTIONS + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "degree TEXT NOT NULL, subject_name TEXT NOT NULL, topic TEXT NOT NULL DEFAULT '', "
                + "question TEXT NOT NULL, option_a TEXT NOT NULL, option_b TEXT NOT NULL, "
                + "option_c TEXT NOT NULL, option_d TEXT NOT NULL, "
                + "correct_index INTEGER NOT NULL CHECK (correct_index BETWEEN 0 AND 3), "
                + "explanation TEXT NOT NULL DEFAULT '', "
                + "is_custom INTEGER NOT NULL DEFAULT 0, owner_email TEXT)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_quiz_subject ON "
                + TABLE_QUIZ_QUESTIONS + " (degree, subject_name)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_QUIZ_ATTEMPTS + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_email TEXT NOT NULL, degree TEXT NOT NULL, subject_name TEXT NOT NULL, "
                + "score INTEGER NOT NULL, total INTEGER NOT NULL, "
                + "weak_topics TEXT NOT NULL DEFAULT '', "
                + "started_at INTEGER NOT NULL, finished_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_QUESTION_BOOKMARKS + " ("
                + "user_email TEXT NOT NULL, "
                + "question_id INTEGER NOT NULL REFERENCES " + TABLE_QUIZ_QUESTIONS + "(_id) ON DELETE CASCADE, "
                + "created_at INTEGER NOT NULL, PRIMARY KEY (user_email, question_id))");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_APPLICATIONS + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_email TEXT NOT NULL, kind TEXT NOT NULL, "
                + "title TEXT NOT NULL, company TEXT NOT NULL DEFAULT '', "
                + "status TEXT NOT NULL DEFAULT 'Saved', deadline TEXT NOT NULL DEFAULT '', "
                + "notes TEXT NOT NULL DEFAULT '', created_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ACTIVITY_LOG + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_email TEXT NOT NULL, action TEXT NOT NULL, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_activity_user_time ON "
                + TABLE_ACTIVITY_LOG + " (user_email, created_at)");
    }

    /** Seeds verified teachers/resources and the built-in question bank. Idempotent. */
    static void seedLibraryCatalogue(SQLiteDatabase db) {
        for (ResourceCatalogue.TeacherEntry t : ResourceCatalogue.teachers()) {
            ContentValues v = new ContentValues();
            v.put("stable_key", t.key); v.put("name", t.name); v.put("provider", t.provider);
            v.put("degree", t.degree); v.put("subjects", t.subjects); v.put("topics", t.topics);
            v.put("language", t.language); v.put("level", t.level); v.put("style", t.style);
            v.put("url", t.url); v.put("verified_at", ResourceCatalogue.VERIFIED_AT);
            db.insertWithOnConflict(TABLE_TEACHERS, null, v, SQLiteDatabase.CONFLICT_IGNORE);
        }
        for (ResourceCatalogue.ResourceEntry r : ResourceCatalogue.resources()) {
            ContentValues v = new ContentValues();
            v.put("stable_key", r.key); v.put("title", r.title); v.put("provider", r.provider);
            v.put("teacher_name", r.teacher); v.put("type", r.type);
            v.put("description", r.description); v.put("degree", r.degree);
            v.put("subject_name", r.subject); v.put("topic", r.topic);
            v.put("difficulty", r.difficulty); v.put("language", r.language);
            v.put("url", r.url); v.put("cost_status", r.costStatus);
            v.put("verified_at", ResourceCatalogue.VERIFIED_AT);
            v.put("availability", "Available");
            db.insertWithOnConflict(TABLE_RESOURCES, null, v, SQLiteDatabase.CONFLICT_IGNORE);
        }
        // Built-in questions: seed only when none exist yet, so user edits/custom
        // questions are never duplicated on re-seed.
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_QUIZ_QUESTIONS
                + " WHERE is_custom = 0", null);
        int existing = 0;
        if (c.moveToFirst()) existing = c.getInt(0);
        c.close();
        if (existing == 0) {
            for (QuestionBank.Question q : QuestionBank.questions()) {
                ContentValues v = new ContentValues();
                v.put("degree", q.degree); v.put("subject_name", q.subject);
                v.put("topic", q.topic); v.put("question", q.question);
                v.put("option_a", q.options[0]); v.put("option_b", q.options[1]);
                v.put("option_c", q.options[2]); v.put("option_d", q.options[3]);
                v.put("correct_index", q.correctIndex);
                v.put("explanation", q.explanation);
                v.put("is_custom", 0);
                db.insert(TABLE_QUIZ_QUESTIONS, null, v);
            }
        }
    }

    private void seedTasks(SQLiteDatabase db) {
        insertTaskRow(db, "Submit calculus problem set 4", "Mathematics", PRIORITY_HIGH, STATUS_TODO, "18 Dec 2026");
        insertTaskRow(db, "Read chapter 7 - Thermodynamics", "Physics", PRIORITY_MEDIUM, STATUS_TODO, "20 Dec 2026");
        insertTaskRow(db, "Prepare flashcards for vocabulary", "English", PRIORITY_LOW, STATUS_TODO, "22 Dec 2026");
        insertTaskRow(db, "Draft lab report outline", "Chemistry", PRIORITY_HIGH, STATUS_TODO, "19 Dec 2026");

        insertTaskRow(db, "Revise integration techniques", "Mathematics", PRIORITY_HIGH, STATUS_DOING, "17 Dec 2026");
        insertTaskRow(db, "Watch lectures on OS scheduling", "Computer Science", PRIORITY_MEDIUM, STATUS_DOING, "21 Dec 2026");
        insertTaskRow(db, "Group presentation slides", "Physics", PRIORITY_MEDIUM, STATUS_DOING, "23 Dec 2026");

        insertTaskRow(db, "Complete trigonometry worksheet", "Mathematics", PRIORITY_MEDIUM, STATUS_DONE, "14 Dec 2026");
        insertTaskRow(db, "Summarize chapter 3 notes", "Islamiat", PRIORITY_LOW, STATUS_DONE, "13 Dec 2026");
        insertTaskRow(db, "Solve past paper 2024", "Chemistry", PRIORITY_HIGH, STATUS_DONE, "12 Dec 2026");
    }

    private void insertTaskRow(SQLiteDatabase db, String title, String subject,
                               String priority, String status, String dueDate) {
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_SUBJECT, subject);
        values.put(COL_PRIORITY, priority);
        values.put(COL_STATUS, status);
        values.put(COL_DUE_DATE, dueDate);
        db.insert(TABLE_TASKS, null, values);
    }

    private void seedNotes(SQLiteDatabase db) {
        insertNoteRow(db, "Quadratic formula", "Mathematics", "x = (-b +/- sqrt(b^2 - 4ac)) / 2a, where a, b, c are coefficients.");
        insertNoteRow(db, "Newton's laws", "Physics", "1) Inertia 2) F = ma 3) Every action has an equal and opposite reaction.");
        insertNoteRow(db, "Periodic trends", "Chemistry", "Electronegativity increases across a period and decreases down a group.");
        insertNoteRow(db, "MVC pattern", "Computer Science", "Model holds data, View renders UI, Controller handles user input.");
        insertNoteRow(db, "Essay structure", "English", "Introduction, three body paragraphs with evidence, then a conclusion.");
        insertNoteRow(db, "Five pillars", "Islamiat", "Shahadah, Salah, Zakat, Sawm and Hajj - core practices of Islam.");
    }

    private void insertNoteRow(SQLiteDatabase db, String title, String subject, String content) {
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_SUBJECT, subject);
        values.put(COL_CONTENT, content);
        db.insert(TABLE_NOTES, null, values);
    }

    public List<TaskItem> getTasksByStatus(String status) {
        List<TaskItem> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS, null, COL_STATUS + " = ?",
                new String[]{status}, null, null,
                "CASE " + COL_PRIORITY + " WHEN '" + PRIORITY_HIGH + "' THEN 0 WHEN '"
                        + PRIORITY_MEDIUM + "' THEN 1 ELSE 2 END, " + COL_ID + " ASC");
        while (cursor.moveToNext()) {
            tasks.add(readTask(cursor));
        }
        cursor.close();
        return tasks;
    }

    public List<TaskItem> getAllTasks() {
        List<TaskItem> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_TASKS, null, null, null, null, null, COL_ID + " ASC");
        while (cursor.moveToNext()) {
            tasks.add(readTask(cursor));
        }
        cursor.close();
        return tasks;
    }

    private TaskItem readTask(Cursor cursor) {
        return new TaskItem(
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_PRIORITY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DUE_DATE)));
    }

    public long insertTask(String title, String subject, String priority, String status, String dueDate) {
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_SUBJECT, subject);
        values.put(COL_PRIORITY, priority);
        values.put(COL_STATUS, status);
        values.put(COL_DUE_DATE, dueDate);
        return getWritableDatabase().insert(TABLE_TASKS, null, values);
    }

    public void updateTask(long id, String title, String subject, String priority, String dueDate) {
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_SUBJECT, subject);
        values.put(COL_PRIORITY, priority);
        values.put(COL_DUE_DATE, dueDate);
        getWritableDatabase().update(TABLE_TASKS, values, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public void updateTaskStatus(long id, String status) {
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, status);
        getWritableDatabase().update(TABLE_TASKS, values, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public void deleteTask(long id) {
        getWritableDatabase().delete(TABLE_TASKS, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public int[] getTaskCounts() {
        int[] counts = new int[3];
        SQLiteDatabase db = getReadableDatabase();
        String[] statuses = {STATUS_TODO, STATUS_DOING, STATUS_DONE};
        for (int i = 0; i < statuses.length; i++) {
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TASKS
                    + " WHERE " + COL_STATUS + " = ?", new String[]{statuses[i]});
            if (cursor.moveToFirst()) {
                counts[i] = cursor.getInt(0);
            }
            cursor.close();
        }
        return counts;
    }

    public int getNoteCount() {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_NOTES, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public List<NoteItem> getAllNotes() {
        List<NoteItem> notes = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null, null, null, null, null, COL_ID + " ASC");
        while (cursor.moveToNext()) {
            notes.add(new NoteItem(
                    cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTENT))));
        }
        cursor.close();
        return notes;
    }

    public long insertNote(String title, String subject, String content) {
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_SUBJECT, subject);
        values.put(COL_CONTENT, content);
        return getWritableDatabase().insert(TABLE_NOTES, null, values);
    }

    public void deleteNote(long id) {
        getWritableDatabase().delete(TABLE_NOTES, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }
}
