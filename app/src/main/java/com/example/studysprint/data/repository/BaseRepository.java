package com.example.studysprint.data.repository;
import android.content.Context; import android.os.Handler; import android.os.Looper;
import com.example.studysprint.StudySprintDbHelper;
import java.util.concurrent.ExecutorService; import java.util.concurrent.Executors;
/** Shared background-execution plumbing for 4.0 repositories. */
public abstract class BaseRepository {
    public interface Callback<T> { void onSuccess(T result); void onError(String message); }
    protected interface Work<T> { T execute() throws Exception; }
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    protected final StudySprintDbHelper dbHelper;
    protected BaseRepository(Context context) { dbHelper = StudySprintDbHelper.getInstance(context); }
    protected <T> void runAsync(final Callback<T> callback, final Work<T> work) {
        EXECUTOR.execute(() -> {
            try { final T r = work.execute(); MAIN.post(() -> callback.onSuccess(r)); }
            catch (final Exception e) {
                final String m = e.getMessage() == null ? "Something went wrong. Please try again." : e.getMessage();
                MAIN.post(() -> callback.onError(m));
            }
        });
    }
    protected static String norm(String email) { return email == null ? "" : email.trim().toLowerCase(); }
    public void logActivity(final String email, final String action) {
        EXECUTOR.execute(() -> {
            android.content.ContentValues v = new android.content.ContentValues();
            v.put("user_email", norm(email)); v.put("action", action);
            v.put("created_at", System.currentTimeMillis());
            dbHelper.getWritableDatabase().insert(StudySprintDbHelper.TABLE_ACTIVITY_LOG, null, v);
        });
    }
}
