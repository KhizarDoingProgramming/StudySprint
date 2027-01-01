package com.example.studysprint.data.repository;
import android.content.ContentValues; import android.content.Context;
import android.database.Cursor; import android.database.sqlite.SQLiteDatabase;
import com.example.studysprint.StudySprintDbHelper;
import com.example.studysprint.data.model.LearningResource;
import com.example.studysprint.data.model.Teacher;
import java.util.ArrayList; import java.util.HashSet; import java.util.List; import java.util.Set;
/** Teachers, resources, bookmarks, video history and course progress. */
public class LibraryRepository extends BaseRepository {
    public LibraryRepository(Context c) { super(c); }

    public void loadResources(final String email, final String degree, final String subject,
                              final String type, final String provider, final String query,
                              final Callback<List<LearningResource>> cb) {
        runAsync(cb, () -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Set<Long> bookmarks = ids(db, "SELECT resource_id FROM " + StudySprintDbHelper.TABLE_RESOURCE_BOOKMARKS + " WHERE user_email=?", norm(email));
            StringBuilder where = new StringBuilder("1=1");
            List<String> args = new ArrayList<>();
            if (degree != null && !degree.isEmpty() && !"ALL".equals(degree)) { where.append(" AND (degree=? OR degree='ALL')"); args.add(degree); }
            if (subject != null && !subject.isEmpty()) { where.append(" AND subject_name=?"); args.add(subject); }
            if ("Video".equals(type)) {
                // Learn hub's Video Learning entry is a family filter, not a
                // stored resource type: playlists, individual videos and
                // channels all belong there.
                where.append(" AND type IN ('Playlist','Video','Channel')");
            } else if (type != null && !type.isEmpty()) { where.append(" AND type=?"); args.add(type); }
            if (provider != null && !provider.isEmpty()) { where.append(" AND provider=?"); args.add(provider); }
            if (query != null && !query.trim().isEmpty()) {
                where.append(" AND (lower(title) LIKE ? OR lower(provider) LIKE ? OR lower(subject_name) LIKE ? OR lower(topic) LIKE ? OR lower(teacher_name) LIKE ?)");
                String like = "%" + query.trim().toLowerCase() + "%";
                for (int i=0;i<5;i++) args.add(like);
            }
            List<LearningResource> out = new ArrayList<>();
            Cursor c = db.query(StudySprintDbHelper.TABLE_RESOURCES, null, where.toString(),
                    args.toArray(new String[0]), null, null, "subject_name, provider, title");
            try { while (c.moveToNext()) out.add(readResource(c, bookmarks)); } finally { c.close(); }
            return out;
        });
    }
    public void loadBookmarked(final String email, final Callback<List<LearningResource>> cb) {
        runAsync(cb, () -> {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            List<LearningResource> out = new ArrayList<>();
            Cursor c = db.rawQuery("SELECT r.* FROM " + StudySprintDbHelper.TABLE_RESOURCES + " r JOIN "
                    + StudySprintDbHelper.TABLE_RESOURCE_BOOKMARKS + " b ON b.resource_id=r._id WHERE b.user_email=? ORDER BY b.created_at DESC",
                    new String[]{norm(email)});
            Set<Long> all = new HashSet<>();
            try { while (c.moveToNext()) { LearningResource r = readResource(c, all); r.bookmarked = true; out.add(r); } }
            finally { c.close(); }
            return out;
        });
    }
    public void toggleBookmark(final String email, final LearningResource r, final Callback<Boolean> cb) {
        runAsync(cb, () -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            if (r.bookmarked) {
                db.delete(StudySprintDbHelper.TABLE_RESOURCE_BOOKMARKS, "user_email=? AND resource_id=?",
                        new String[]{norm(email), String.valueOf(r.id)});
                return false;
            }
            ContentValues v = new ContentValues();
            v.put("user_email", norm(email)); v.put("resource_id", r.id);
            v.put("created_at", System.currentTimeMillis());
            db.insertWithOnConflict(StudySprintDbHelper.TABLE_RESOURCE_BOOKMARKS, null, v, SQLiteDatabase.CONFLICT_IGNORE);
            return true;
        });
    }
    public void loadTeachers(final String degree, final String query, final Callback<List<Teacher>> cb) {
        runAsync(cb, () -> {
            StringBuilder where = new StringBuilder("1=1"); List<String> args = new ArrayList<>();
            if (degree != null && !"ALL".equals(degree) && !degree.isEmpty()) { where.append(" AND (degree=? OR degree='ALL')"); args.add(degree); }
            if (query != null && !query.trim().isEmpty()) {
                where.append(" AND (lower(name) LIKE ? OR lower(subjects) LIKE ? OR lower(topics) LIKE ?)");
                String like = "%"+query.trim().toLowerCase()+"%"; args.add(like); args.add(like); args.add(like);
            }
            List<Teacher> out = new ArrayList<>();
            Cursor c = dbHelper.getReadableDatabase().query(StudySprintDbHelper.TABLE_TEACHERS, null,
                    where.toString(), args.toArray(new String[0]), null, null, "degree, name");
            try { while (c.moveToNext()) { Teacher t = new Teacher();
                t.id=c.getLong(c.getColumnIndexOrThrow("_id")); t.key=str(c,"stable_key"); t.name=str(c,"name");
                t.provider=str(c,"provider"); t.degree=str(c,"degree"); t.subjects=str(c,"subjects");
                t.topics=str(c,"topics"); t.language=str(c,"language"); t.level=str(c,"level");
                t.style=str(c,"style"); t.url=str(c,"url"); t.verifiedAt=str(c,"verified_at"); out.add(t); } }
            finally { c.close(); }
            return out;
        });
    }
    public void recordVideoWatched(final String email, final LearningResource r, final Callback<Boolean> cb) {
        runAsync(cb, () -> {
            ContentValues v = new ContentValues();
            v.put("user_email", norm(email)); v.put("resource_id", r.id); v.put("title", r.title);
            v.put("url", r.url); v.put("provider", r.provider); v.put("watched_at", System.currentTimeMillis());
            dbHelper.getWritableDatabase().insertWithOnConflict(StudySprintDbHelper.TABLE_VIDEO_HISTORY,
                    null, v, SQLiteDatabase.CONFLICT_REPLACE);
            logActivity(email, "watched_video");
            return true;
        });
    }
    public void loadVideoHistory(final String email, final Callback<List<LearningResource>> cb) {
        runAsync(cb, () -> {
            List<LearningResource> out = new ArrayList<>();
            Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT r.* FROM " + StudySprintDbHelper.TABLE_VIDEO_HISTORY + " h JOIN "
                + StudySprintDbHelper.TABLE_RESOURCES + " r ON r._id=h.resource_id WHERE h.user_email=? ORDER BY h.watched_at DESC",
                new String[]{norm(email)});
            try { while (c.moveToNext()) out.add(readResource(c, new HashSet<>())); } finally { c.close(); }
            return out;
        });
    }
    public void setCourseProgress(final String email, final long resourceId, final String status, final Callback<Boolean> cb) {
        runAsync(cb, () -> {
            ContentValues v = new ContentValues();
            v.put("user_email", norm(email)); v.put("resource_id", resourceId);
            v.put("status", status); v.put("updated_at", System.currentTimeMillis());
            dbHelper.getWritableDatabase().insertWithOnConflict(StudySprintDbHelper.TABLE_COURSE_PROGRESS,
                    null, v, SQLiteDatabase.CONFLICT_REPLACE);
            logActivity(email, "course_progress");
            return true;
        });
    }
    public void loadCourseProgress(final String email, final Callback<java.util.Map<Long,String>> cb) {
        runAsync(cb, () -> {
            java.util.Map<Long,String> map = new java.util.HashMap<>();
            Cursor c = dbHelper.getReadableDatabase().query(StudySprintDbHelper.TABLE_COURSE_PROGRESS,
                    null, "user_email=?", new String[]{norm(email)}, null, null, null);
            try { while (c.moveToNext()) map.put(c.getLong(c.getColumnIndexOrThrow("resource_id")), str(c,"status")); }
            finally { c.close(); }
            return map;
        });
    }
    /** Broken-link report: marks availability so catalogue can be reviewed. */
    public void reportBrokenLink(final long resourceId, final Callback<Boolean> cb) {
        runAsync(cb, () -> {
            ContentValues v = new ContentValues(); v.put("availability", "Reported broken");
            dbHelper.getWritableDatabase().update(StudySprintDbHelper.TABLE_RESOURCES, v, "_id=?",
                    new String[]{String.valueOf(resourceId)});
            return true;
        });
    }
    private Set<Long> ids(SQLiteDatabase db, String sql, String arg) {
        Set<Long> s = new HashSet<>(); Cursor c = db.rawQuery(sql, new String[]{arg});
        try { while (c.moveToNext()) s.add(c.getLong(0)); } finally { c.close(); } return s;
    }
    private LearningResource readResource(Cursor c, Set<Long> bookmarks) {
        LearningResource r = new LearningResource();
        r.id=c.getLong(c.getColumnIndexOrThrow("_id")); r.key=str(c,"stable_key"); r.title=str(c,"title");
        r.provider=str(c,"provider"); r.teacher=str(c,"teacher_name"); r.type=str(c,"type");
        r.description=str(c,"description"); r.degree=str(c,"degree"); r.subject=str(c,"subject_name");
        r.topic=str(c,"topic"); r.difficulty=str(c,"difficulty"); r.language=str(c,"language");
        r.url=str(c,"url"); r.costStatus=str(c,"cost_status"); r.verifiedAt=str(c,"verified_at");
        r.bookmarked = bookmarks.contains(r.id);
        return r;
    }
    private static String str(Cursor c, String col) { String v=c.getString(c.getColumnIndexOrThrow(col)); return v==null?"":v; }
}
