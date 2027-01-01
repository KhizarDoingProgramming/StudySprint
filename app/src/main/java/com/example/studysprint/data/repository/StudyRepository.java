package com.example.studysprint.data.repository;
import android.content.ContentValues; import android.content.Context;
import android.database.Cursor; import android.database.sqlite.SQLiteDatabase;
import com.example.studysprint.StudySprintDbHelper;
import com.example.studysprint.data.SpacedRepetition;
import com.example.studysprint.data.model.Flashcard;
import com.example.studysprint.data.model.QuizQuestion;
import java.util.ArrayList; import java.util.Collections; import java.util.List;
/** Flashcards (spaced repetition), quiz questions/attempts, streaks. */
public class StudyRepository extends BaseRepository {
    public StudyRepository(Context c) { super(c); }

    public void loadFlashcards(final String email, final boolean dueOnly, final Callback<List<Flashcard>> cb) {
        runAsync(cb, () -> {
            String where = "user_email=?" + (dueOnly ? " AND due_at<=?" : "");
            String[] args = dueOnly ? new String[]{norm(email), String.valueOf(System.currentTimeMillis())}
                                    : new String[]{norm(email)};
            List<Flashcard> out = new ArrayList<>();
            Cursor c = dbHelper.getReadableDatabase().query(StudySprintDbHelper.TABLE_FLASHCARDS, null,
                    where, args, null, null, "due_at ASC");
            try { while (c.moveToNext()) out.add(readCard(c)); } finally { c.close(); }
            return out;
        });
    }
    public void addFlashcard(final String email, final String deck, final String subject,
                             final String front, final String back, final Callback<Flashcard> cb) {
        runAsync(cb, () -> {
            if (front == null || front.trim().isEmpty() || back == null || back.trim().isEmpty())
                throw new IllegalArgumentException("Both sides of the flashcard are required.");
            ContentValues v = new ContentValues();
            v.put("user_email", norm(email)); v.put("deck", deck==null||deck.trim().isEmpty()?"General":deck.trim());
            v.put("subject_name", subject==null?"":subject.trim());
            v.put("front", front.trim()); v.put("back", back.trim());
            long now = System.currentTimeMillis();
            v.put("due_at", now); v.put("created_at", now);
            long id = dbHelper.getWritableDatabase().insertOrThrow(StudySprintDbHelper.TABLE_FLASHCARDS, null, v);
            Flashcard f = new Flashcard(); f.id=id; f.deck=v.getAsString("deck");
            f.subject=v.getAsString("subject_name"); f.front=front.trim(); f.back=back.trim();
            f.ease=2.5; f.dueAt=now;
            logActivity(email, "flashcard_added");
            return f;
        });
    }
    public void reviewFlashcard(final String email, final Flashcard card, final int quality, final Callback<Flashcard> cb) {
        runAsync(cb, () -> {
            SpacedRepetition.Result r = SpacedRepetition.review(card.ease, card.repetitions, card.intervalDays, quality);
            long due = System.currentTimeMillis() + r.intervalDays * 24L*60*60*1000;
            ContentValues v = new ContentValues();
            v.put("ease", r.ease); v.put("repetitions", r.repetitions);
            v.put("interval_days", r.intervalDays); v.put("due_at", due);
            dbHelper.getWritableDatabase().update(StudySprintDbHelper.TABLE_FLASHCARDS, v,
                    "_id=? AND user_email=?", new String[]{String.valueOf(card.id), norm(email)});
            card.ease=r.ease; card.repetitions=r.repetitions; card.intervalDays=r.intervalDays; card.dueAt=due;
            logActivity(email, "flashcard_reviewed");
            return card;
        });
    }
    public void deleteFlashcard(final String email, final long id, final Callback<Boolean> cb) {
        runAsync(cb, () -> dbHelper.getWritableDatabase().delete(StudySprintDbHelper.TABLE_FLASHCARDS,
                "_id=? AND user_email=?", new String[]{String.valueOf(id), norm(email)}) > 0);
    }

    public void loadQuestions(final String email, final String degree, final String subject,
                              final int limit, final Callback<List<QuizQuestion>> cb) {
        runAsync(cb, () -> {
            StringBuilder where = new StringBuilder("(is_custom=0 OR owner_email=?)");
            List<String> args = new ArrayList<>(); args.add(norm(email));
            if (degree != null && !degree.isEmpty() && !"ALL".equals(degree)) { where.append(" AND degree=?"); args.add(degree); }
            if (subject != null && !subject.isEmpty()) { where.append(" AND subject_name=?"); args.add(subject); }
            List<QuizQuestion> out = new ArrayList<>();
            Cursor c = dbHelper.getReadableDatabase().query(StudySprintDbHelper.TABLE_QUIZ_QUESTIONS, null,
                    where.toString(), args.toArray(new String[0]), null, null, "subject_name, _id");
            try { while (c.moveToNext()) out.add(readQuestion(c)); } finally { c.close(); }
            Collections.shuffle(out);
            if (limit > 0 && out.size() > limit) out = new ArrayList<>(out.subList(0, limit));
            return out;
        });
    }
    public void loadSubjectsWithQuestions(final String degree, final Callback<List<String>> cb) {
        runAsync(cb, () -> {
            List<String> out = new ArrayList<>();
            Cursor c = dbHelper.getReadableDatabase().rawQuery(
                "SELECT DISTINCT subject_name FROM " + StudySprintDbHelper.TABLE_QUIZ_QUESTIONS
                + " WHERE degree=? ORDER BY subject_name", new String[]{degree});
            try { while (c.moveToNext()) out.add(c.getString(0)); } finally { c.close(); }
            return out;
        });
    }
    public void addCustomQuestion(final String email, final QuizQuestion q, final Callback<QuizQuestion> cb) {
        runAsync(cb, () -> {
            if (q.question == null || q.question.trim().isEmpty())
                throw new IllegalArgumentException("Question text is required.");
            for (String o : q.options) if (o == null || o.trim().isEmpty())
                throw new IllegalArgumentException("All four options are required.");
            ContentValues v = new ContentValues();
            v.put("degree", q.degree); v.put("subject_name", q.subject); v.put("topic", q.topic);
            v.put("question", q.question.trim());
            v.put("option_a", q.options[0].trim()); v.put("option_b", q.options[1].trim());
            v.put("option_c", q.options[2].trim()); v.put("option_d", q.options[3].trim());
            v.put("correct_index", q.correctIndex); v.put("explanation", q.explanation);
            v.put("is_custom", 1); v.put("owner_email", norm(email));
            q.id = dbHelper.getWritableDatabase().insertOrThrow(StudySprintDbHelper.TABLE_QUIZ_QUESTIONS, null, v);
            q.custom = true;
            return q;
        });
    }
    public void toggleQuestionBookmark(final String email, final QuizQuestion q, final Callback<Boolean> cb) {
        runAsync(cb, () -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            if (q.bookmarked) { db.delete(StudySprintDbHelper.TABLE_QUESTION_BOOKMARKS,
                "user_email=? AND question_id=?", new String[]{norm(email), String.valueOf(q.id)}); return false; }
            ContentValues v = new ContentValues();
            v.put("user_email", norm(email)); v.put("question_id", q.id);
            v.put("created_at", System.currentTimeMillis());
            db.insertWithOnConflict(StudySprintDbHelper.TABLE_QUESTION_BOOKMARKS, null, v, SQLiteDatabase.CONFLICT_IGNORE);
            return true;
        });
    }
    public void recordAttempt(final String email, final String degree, final String subject,
                              final int score, final int total, final String weakTopics,
                              final long startedAt, final Callback<Boolean> cb) {
        runAsync(cb, () -> {
            ContentValues v = new ContentValues();
            v.put("user_email", norm(email)); v.put("degree", degree); v.put("subject_name", subject);
            v.put("score", score); v.put("total", total); v.put("weak_topics", weakTopics);
            v.put("started_at", startedAt); v.put("finished_at", System.currentTimeMillis());
            dbHelper.getWritableDatabase().insertOrThrow(StudySprintDbHelper.TABLE_QUIZ_ATTEMPTS, null, v);
            logActivity(email, "quiz_completed");
            return true;
        });
    }
    public void loadAttemptHistory(final String email, final Callback<List<String>> cb) {
        runAsync(cb, () -> {
            List<String> out = new ArrayList<>();
            Cursor c = dbHelper.getReadableDatabase().query(StudySprintDbHelper.TABLE_QUIZ_ATTEMPTS, null,
                    "user_email=?", new String[]{norm(email)}, null, null, "finished_at DESC", "20");
            java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("dd MMM, HH:mm", java.util.Locale.US);
            try { while (c.moveToNext()) {
                out.add(str(c,"subject_name") + " — " + c.getInt(c.getColumnIndexOrThrow("score"))
                    + "/" + c.getInt(c.getColumnIndexOrThrow("total")) + " · "
                    + fmt.format(new java.util.Date(c.getLong(c.getColumnIndexOrThrow("finished_at"))))
                    + (str(c,"weak_topics").isEmpty() ? "" : "\nWeak: " + str(c,"weak_topics")));
            } } finally { c.close(); }
            return out;
        });
    }
    /** Current daily streak from the activity log (consecutive days incl. today/yesterday). */
    public void loadStreak(final String email, final Callback<Integer> cb) {
        runAsync(cb, () -> {
            java.util.Set<String> days = new java.util.HashSet<>();
            Cursor c = dbHelper.getReadableDatabase().query(StudySprintDbHelper.TABLE_ACTIVITY_LOG,
                    new String[]{"created_at"}, "user_email=?", new String[]{norm(email)}, null, null, null);
            java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
            try { while (c.moveToNext()) days.add(fmt.format(new java.util.Date(c.getLong(0)))); }
            finally { c.close(); }
            int streak = 0; java.util.Calendar cal = java.util.Calendar.getInstance();
            if (!days.contains(fmt.format(cal.getTime()))) cal.add(java.util.Calendar.DAY_OF_YEAR, -1);
            while (days.contains(fmt.format(cal.getTime()))) { streak++; cal.add(java.util.Calendar.DAY_OF_YEAR, -1); }
            return streak;
        });
    }
    private Flashcard readCard(Cursor c) {
        Flashcard f = new Flashcard();
        f.id=c.getLong(c.getColumnIndexOrThrow("_id")); f.deck=str(c,"deck"); f.subject=str(c,"subject_name");
        f.front=str(c,"front"); f.back=str(c,"back"); f.ease=c.getDouble(c.getColumnIndexOrThrow("ease"));
        f.repetitions=c.getInt(c.getColumnIndexOrThrow("repetitions"));
        f.intervalDays=c.getInt(c.getColumnIndexOrThrow("interval_days"));
        f.dueAt=c.getLong(c.getColumnIndexOrThrow("due_at"));
        return f;
    }
    private QuizQuestion readQuestion(Cursor c) {
        QuizQuestion q = new QuizQuestion();
        q.id=c.getLong(c.getColumnIndexOrThrow("_id")); q.degree=str(c,"degree");
        q.subject=str(c,"subject_name"); q.topic=str(c,"topic"); q.question=str(c,"question");
        q.options[0]=str(c,"option_a"); q.options[1]=str(c,"option_b");
        q.options[2]=str(c,"option_c"); q.options[3]=str(c,"option_d");
        q.correctIndex=c.getInt(c.getColumnIndexOrThrow("correct_index"));
        q.explanation=str(c,"explanation");
        q.custom=c.getInt(c.getColumnIndexOrThrow("is_custom"))==1;
        return q;
    }
    private static String str(Cursor c, String col) { String v=c.getString(c.getColumnIndexOrThrow(col)); return v==null?"":v; }
}
