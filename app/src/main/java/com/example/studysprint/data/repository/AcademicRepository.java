package com.example.studysprint.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;

import com.example.studysprint.StudySprintDbHelper;
import com.example.studysprint.data.AcademicValidator;
import com.example.studysprint.data.model.AcademicProfile;
import com.example.studysprint.data.model.Subject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository for the academic profile + subject catalogue (4.0 Phase 2).
 *
 * <p>Activities talk to this class, never to SQLite directly. All database
 * work runs on a background executor; results are delivered on the main
 * thread, following the same pattern as {@code ApiClient}.
 */
public class AcademicRepository {

    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final StudySprintDbHelper dbHelper;

    public AcademicRepository(Context context) {
        this.dbHelper = StudySprintDbHelper.getInstance(context);
    }

    // ------------------------------------------------------------------
    // Profile
    // ------------------------------------------------------------------

    /** Loads the profile for {@code email}, or null if none exists yet. */
    public void loadProfile(final String email, final Callback<AcademicProfile> callback) {
        runAsync(callback, new Work<AcademicProfile>() {
            @Override public AcademicProfile execute() {
                return queryProfile(normalize(email));
            }
        });
    }

    /**
     * Saves (inserts or updates) the profile and replaces the subject
     * selection for the profile's current degree+semester with
     * {@code selectedSubjectIds}. Selections made for other semesters are
     * preserved, so moving to a new semester never loses history.
     */
    public void saveProfile(final AcademicProfile profile,
                            final List<Long> selectedSubjectIds,
                            final Callback<AcademicProfile> callback) {
        runAsync(callback, new Work<AcademicProfile>() {
            @Override public AcademicProfile execute() {
                String error = AcademicValidator.validateProfile(profile);
                if (error != null) throw new IllegalArgumentException(error);

                SQLiteDatabase db = dbHelper.getWritableDatabase();
                long now = System.currentTimeMillis();
                db.beginTransaction();
                try {
                    ContentValues values = new ContentValues();
                    values.put("user_email", normalize(profile.getUserEmail()));
                    values.put("degree", profile.getDegree());
                    values.put("university", profile.getUniversity().trim());
                    values.put("current_semester", profile.getCurrentSemester());
                    values.put("academic_year", profile.getAcademicYear().trim());
                    values.put("study_goals", profile.getStudyGoals() == null
                            ? "" : profile.getStudyGoals().trim());
                    values.put("updated_at", now);

                    AcademicProfile existing = queryProfile(normalize(profile.getUserEmail()));
                    long profileId;
                    if (existing == null) {
                        values.put("created_at", now);
                        profileId = db.insertOrThrow(
                                StudySprintDbHelper.TABLE_ACADEMIC_PROFILES, null, values);
                    } else {
                        profileId = existing.getId();
                        db.update(StudySprintDbHelper.TABLE_ACADEMIC_PROFILES, values,
                                "_id = ?", new String[]{String.valueOf(profileId)});
                    }
                    profile.setId(profileId);

                    replaceSelection(db, profile, selectedSubjectIds, now);
                    db.setTransactionSuccessful();
                    return profile;
                } finally {
                    db.endTransaction();
                }
            }
        });
    }

    private void replaceSelection(SQLiteDatabase db, AcademicProfile profile,
                                  List<Long> selectedSubjectIds, long now) {
        // Remove this semester's previous selections only.
        db.execSQL("DELETE FROM " + StudySprintDbHelper.TABLE_PROFILE_SUBJECTS
                        + " WHERE profile_id = ? AND subject_id IN (SELECT _id FROM "
                        + StudySprintDbHelper.TABLE_SUBJECTS
                        + " WHERE degree = ? AND semester = ?)",
                new Object[]{profile.getId(), profile.getDegree(),
                        profile.getCurrentSemester()});
        if (selectedSubjectIds == null) return;
        for (Long subjectId : selectedSubjectIds) {
            if (subjectId == null) continue;
            ContentValues link = new ContentValues();
            link.put("profile_id", profile.getId());
            link.put("subject_id", subjectId);
            link.put("selected_at", now);
            db.insertWithOnConflict(StudySprintDbHelper.TABLE_PROFILE_SUBJECTS,
                    null, link, SQLiteDatabase.CONFLICT_IGNORE);
        }
    }

    private AcademicProfile queryProfile(String email) {
        Cursor cursor = dbHelper.getReadableDatabase().query(
                StudySprintDbHelper.TABLE_ACADEMIC_PROFILES, null,
                "user_email = ?", new String[]{email}, null, null, null);
        try {
            if (!cursor.moveToFirst()) return null;
            return new AcademicProfile(
                    cursor.getLong(cursor.getColumnIndexOrThrow("_id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("user_email")),
                    cursor.getString(cursor.getColumnIndexOrThrow("degree")),
                    cursor.getString(cursor.getColumnIndexOrThrow("university")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("current_semester")),
                    cursor.getString(cursor.getColumnIndexOrThrow("academic_year")),
                    cursor.getString(cursor.getColumnIndexOrThrow("study_goals")));
        } finally {
            cursor.close();
        }
    }

    // ------------------------------------------------------------------
    // Subjects
    // ------------------------------------------------------------------

    /**
     * Catalogue subjects for a degree+semester plus the user's own custom
     * subjects for that semester, each flagged with whether the user's
     * profile currently has it selected.
     */
    public void loadSubjects(final String email, final String degree, final int semester,
                             final Callback<List<Subject>> callback) {
        runAsync(callback, new Work<List<Subject>>() {
            @Override public List<Subject> execute() {
                if (!AcademicValidator.isValidDegree(degree)
                        || !AcademicValidator.isValidSemester(semester)) {
                    throw new IllegalArgumentException("Invalid degree or semester.");
                }
                SQLiteDatabase db = dbHelper.getReadableDatabase();
                Set<Long> selectedIds = querySelectedSubjectIds(db, normalize(email));

                List<Subject> subjects = new ArrayList<>();
                Cursor cursor = db.query(StudySprintDbHelper.TABLE_SUBJECTS, null,
                        "degree = ? AND semester = ? AND (is_custom = 0 OR owner_email = ?)",
                        new String[]{degree, String.valueOf(semester), normalize(email)},
                        null, null, "is_custom ASC, name COLLATE NOCASE ASC");
                try {
                    while (cursor.moveToNext()) {
                        long id = cursor.getLong(cursor.getColumnIndexOrThrow("_id"));
                        subjects.add(new Subject(
                                id,
                                cursor.getString(cursor.getColumnIndexOrThrow("degree")),
                                cursor.getInt(cursor.getColumnIndexOrThrow("semester")),
                                cursor.getString(cursor.getColumnIndexOrThrow("code")),
                                cursor.getString(cursor.getColumnIndexOrThrow("name")),
                                cursor.getInt(cursor.getColumnIndexOrThrow("is_custom")) == 1,
                                selectedIds.contains(id)));
                    }
                } finally {
                    cursor.close();
                }
                return subjects;
            }
        });
    }

    private Set<Long> querySelectedSubjectIds(SQLiteDatabase db, String email) {
        Set<Long> ids = new HashSet<>();
        Cursor cursor = db.rawQuery(
                "SELECT ps.subject_id FROM " + StudySprintDbHelper.TABLE_PROFILE_SUBJECTS
                        + " ps JOIN " + StudySprintDbHelper.TABLE_ACADEMIC_PROFILES
                        + " ap ON ap._id = ps.profile_id WHERE ap.user_email = ?",
                new String[]{email});
        try {
            while (cursor.moveToNext()) ids.add(cursor.getLong(0));
        } finally {
            cursor.close();
        }
        return ids;
    }

    /**
     * Adds a custom subject for the user. Fails with a clear message when a
     * subject with the same name already exists for that degree+semester
     * (catalogue or the user's own custom list).
     */
    public void addCustomSubject(final String email, final String degree, final int semester,
                                 final String name, final String code,
                                 final Callback<Subject> callback) {
        runAsync(callback, new Work<Subject>() {
            @Override public Subject execute() {
                String error = AcademicValidator.validateCustomSubject(name, code);
                if (error != null) throw new IllegalArgumentException(error);
                if (!AcademicValidator.isValidDegree(degree)
                        || !AcademicValidator.isValidSemester(semester)) {
                    throw new IllegalArgumentException("Invalid degree or semester.");
                }
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                String trimmedName = name.trim();
                Cursor dup = db.rawQuery(
                        "SELECT _id FROM " + StudySprintDbHelper.TABLE_SUBJECTS
                                + " WHERE degree = ? AND semester = ? AND lower(name) = lower(?)"
                                + " AND (is_custom = 0 OR owner_email = ?)",
                        new String[]{degree, String.valueOf(semester), trimmedName,
                                normalize(email)});
                try {
                    if (dup.moveToFirst()) {
                        throw new IllegalArgumentException(
                                "\"" + trimmedName + "\" already exists for this semester.");
                    }
                } finally {
                    dup.close();
                }
                ContentValues values = new ContentValues();
                values.put("degree", degree);
                values.put("semester", semester);
                values.put("code", code == null ? "" : code.trim());
                values.put("name", trimmedName);
                values.put("is_custom", 1);
                values.put("owner_email", normalize(email));
                long id = db.insertOrThrow(StudySprintDbHelper.TABLE_SUBJECTS, null, values);
                return new Subject(id, degree, semester,
                        code == null ? "" : code.trim(), trimmedName, true, true);
            }
        });
    }

    /** Deletes one of the user's own custom subjects (and its selections). */
    public void deleteCustomSubject(final String email, final long subjectId,
                                    final Callback<Boolean> callback) {
        runAsync(callback, new Work<Boolean>() {
            @Override public Boolean execute() {
                int rows = dbHelper.getWritableDatabase().delete(
                        StudySprintDbHelper.TABLE_SUBJECTS,
                        "_id = ? AND is_custom = 1 AND owner_email = ?",
                        new String[]{String.valueOf(subjectId), normalize(email)});
                if (rows == 0) {
                    throw new IllegalArgumentException(
                            "Only your own custom subjects can be removed.");
                }
                return true;
            }
        });
    }

    // ------------------------------------------------------------------
    // Plumbing
    // ------------------------------------------------------------------

    private interface Work<T> {
        T execute() throws Exception;
    }

    private <T> void runAsync(final Callback<T> callback, final Work<T> work) {
        EXECUTOR.execute(new Runnable() {
            @Override public void run() {
                try {
                    final T result = work.execute();
                    MAIN.post(new Runnable() {
                        @Override public void run() { callback.onSuccess(result); }
                    });
                } catch (final Exception e) {
                    final String message = e.getMessage() == null
                            ? "Something went wrong. Please try again." : e.getMessage();
                    MAIN.post(new Runnable() {
                        @Override public void run() { callback.onError(message); }
                    });
                }
            }
        });
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
