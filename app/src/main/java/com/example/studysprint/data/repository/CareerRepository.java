package com.example.studysprint.data.repository;
import android.content.ContentValues; import android.content.Context; import android.database.Cursor;
import com.example.studysprint.StudySprintDbHelper;
import java.util.ArrayList; import java.util.List;
/** Internship/job application tracker. */
public class CareerRepository extends BaseRepository {
    public CareerRepository(Context c) { super(c); }
    public static class ApplicationItem {
        public long id; public String kind,title,company,status,deadline,notes;
    }
    public void loadApplications(final String email, final Callback<List<ApplicationItem>> cb) {
        runAsync(cb, () -> {
            List<ApplicationItem> out = new ArrayList<>();
            Cursor c = dbHelper.getReadableDatabase().query(StudySprintDbHelper.TABLE_APPLICATIONS, null,
                    "user_email=?", new String[]{norm(email)}, null, null, "created_at DESC");
            try { while (c.moveToNext()) { ApplicationItem a=new ApplicationItem();
                a.id=c.getLong(c.getColumnIndexOrThrow("_id")); a.kind=s(c,"kind"); a.title=s(c,"title");
                a.company=s(c,"company"); a.status=s(c,"status"); a.deadline=s(c,"deadline"); a.notes=s(c,"notes");
                out.add(a); } } finally { c.close(); }
            return out;
        });
    }
    public void addApplication(final String email, final ApplicationItem a, final Callback<ApplicationItem> cb) {
        runAsync(cb, () -> {
            if (a.title == null || a.title.trim().isEmpty())
                throw new IllegalArgumentException("Role/title is required.");
            ContentValues v=new ContentValues();
            v.put("user_email",norm(email)); v.put("kind",a.kind); v.put("title",a.title.trim());
            v.put("company",a.company); v.put("status",a.status); v.put("deadline",a.deadline);
            v.put("notes",a.notes); v.put("created_at",System.currentTimeMillis());
            a.id=dbHelper.getWritableDatabase().insertOrThrow(StudySprintDbHelper.TABLE_APPLICATIONS,null,v);
            logActivity(email,"application_tracked");
            return a;
        });
    }
    public void updateStatus(final String email, final long id, final String status, final Callback<Boolean> cb) {
        runAsync(cb, () -> { ContentValues v=new ContentValues(); v.put("status",status);
            return dbHelper.getWritableDatabase().update(StudySprintDbHelper.TABLE_APPLICATIONS,v,
                "_id=? AND user_email=?",new String[]{String.valueOf(id),norm(email)})>0; });
    }
    public void deleteApplication(final String email, final long id, final Callback<Boolean> cb) {
        runAsync(cb, () -> dbHelper.getWritableDatabase().delete(StudySprintDbHelper.TABLE_APPLICATIONS,
                "_id=? AND user_email=?",new String[]{String.valueOf(id),norm(email)})>0);
    }
    private static String s(Cursor c,String col){String v=c.getString(c.getColumnIndexOrThrow(col));return v==null?"":v;}
}
