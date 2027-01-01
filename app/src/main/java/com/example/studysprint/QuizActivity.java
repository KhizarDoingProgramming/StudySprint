package com.example.studysprint;
import android.os.Bundle; import android.os.CountDownTimer; import android.view.View;
import android.widget.LinearLayout; import android.widget.ProgressBar; import android.widget.TextView; import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity; import androidx.appcompat.widget.Toolbar;
import com.example.studysprint.data.QuizScoring;
import com.example.studysprint.data.model.QuizQuestion;
import com.example.studysprint.data.repository.BaseRepository;
import com.example.studysprint.data.repository.StudyRepository;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList; import java.util.List; import java.util.Locale;
/** MCQ practice / timed mock exam with explanations and weak-topic report. */
public class QuizActivity extends AppCompatActivity {
    private StudyRepository repo; private String email, degree, subject;
    private List<QuizQuestion> questions = new ArrayList<>();
    private final List<Integer> answers = new ArrayList<>();
    private int index; private long startedAt; private CountDownTimer timer;
    private TextView tvProgress, tvTimer, tvTopic, tvQuestion, tvExplanation;
    private LinearLayout optionsBox; private ProgressBar progress; private MaterialButton btnNext;
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_quiz);
        email = UserManager.getLoggedInUserEmail(this);
        degree = getIntent().getStringExtra("degree");
        subject = getIntent().getStringExtra("subject");
        int count = getIntent().getIntExtra("count", 10);
        int minutes = getIntent().getIntExtra("minutes", 0);
        Toolbar toolbar = findViewById(R.id.toolbarQuiz);
        toolbar.setNavigationOnClickListener(v -> finish());
        tvProgress = findViewById(R.id.tvQuizProgress); tvTimer = findViewById(R.id.tvQuizTimer);
        tvTopic = findViewById(R.id.tvQuizTopic); tvQuestion = findViewById(R.id.tvQuizQuestion);
        tvExplanation = findViewById(R.id.tvQuizExplanation);
        optionsBox = findViewById(R.id.optionsContainer);
        progress = findViewById(R.id.progressQuiz); btnNext = findViewById(R.id.btnQuizNext);
        repo = new StudyRepository(this);
        btnNext.setOnClickListener(v -> { index++; render(); });
        findViewById(R.id.btnQuizBookmark).setOnClickListener(v -> {
            if (index >= questions.size()) return;
            QuizQuestion q = questions.get(index);
            repo.toggleQuestionBookmark(email, q, new BaseRepository.Callback<Boolean>() {
                public void onSuccess(Boolean now) { q.bookmarked = now;
                    Toast.makeText(QuizActivity.this, now ? R.string.msg_bookmarked : R.string.msg_unbookmarked, Toast.LENGTH_SHORT).show(); }
                public void onError(String m) { toast(m); }
            });
        });
        startedAt = System.currentTimeMillis();
        repo.loadQuestions(email, degree, subject, count, new BaseRepository.Callback<List<QuizQuestion>>() {
            public void onSuccess(List<QuizQuestion> list) {
                questions = list;
                if (questions.isEmpty()) {
                    tvQuestion.setText(R.string.quiz_empty);
                    return;
                }
                if (minutes > 0) startTimer(minutes);
                render();
            }
            public void onError(String m) { tvQuestion.setText(m); }
        });
    }
    private void startTimer(int minutes) {
        timer = new CountDownTimer(minutes * 60 * 1000L, 1000) {
            public void onTick(long ms) {
                tvTimer.setText(String.format(Locale.US, "%02d:%02d", ms/60000, (ms/1000)%60));
            }
            public void onFinish() { toast(getString(R.string.msg_time_up)); finishQuiz(); }
        }.start();
    }
    private void render() {
        if (index >= questions.size()) { finishQuiz(); return; }
        QuizQuestion q = questions.get(index);
        tvProgress.setText(getString(R.string.quiz_progress, index + 1, questions.size()));
        progress.setProgress((index) * 100 / questions.size());
        tvTopic.setText(q.subject + (q.topic.isEmpty() ? "" : " · " + q.topic));
        tvQuestion.setText(q.question);
        tvExplanation.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);
        optionsBox.removeAllViews();
        String[] letters = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            final int choice = i;
            MaterialButton btn = new MaterialButton(this);
            btn.setText(letters[i] + ".  " + q.options[i]);
            btn.setAllCaps(false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = 10; btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> answer(choice, btn));
            optionsBox.addView(btn);
        }
    }
    private void answer(int choice, MaterialButton chosen) {
        QuizQuestion q = questions.get(index);
        while (answers.size() <= index) answers.add(-1);
        answers.set(index, choice);
        for (int i = 0; i < optionsBox.getChildCount(); i++) {
            MaterialButton b = (MaterialButton) optionsBox.getChildAt(i);
            b.setEnabled(false);
            if (i == q.correctIndex) b.setBackgroundColor(getResources().getColor(R.color.success));
            else if (i == choice) b.setBackgroundColor(getResources().getColor(R.color.error));
        }
        tvExplanation.setText((choice == q.correctIndex
                ? getString(R.string.quiz_correct) : getString(R.string.quiz_wrong))
                + (q.explanation.isEmpty() ? "" : "\n" + q.explanation));
        tvExplanation.setVisibility(View.VISIBLE);
        btnNext.setText(index == questions.size() - 1 ? R.string.btn_finish : R.string.btn_next);
        btnNext.setVisibility(View.VISIBLE);
    }
    private void finishQuiz() {
        if (timer != null) timer.cancel();
        while (answers.size() < questions.size()) answers.add(-1);
        List<Integer> correct = new ArrayList<>(); List<String> topics = new ArrayList<>();
        for (QuizQuestion q : questions) { correct.add(q.correctIndex); topics.add(q.topic.isEmpty() ? q.subject : q.topic); }
        int score = QuizScoring.score(answers, correct);
        double pct = QuizScoring.percent(score, questions.size());
        List<String> weak = QuizScoring.weakTopics(topics, answers, correct);
        String weakText = String.join(", ", weak);
        repo.recordAttempt(email, degree == null ? "CS" : degree,
                subject == null ? getString(R.string.exam_mixed_quiz) : subject,
                score, questions.size(), weakText, startedAt, new BaseRepository.Callback<Boolean>() {
                    public void onSuccess(Boolean b) {} public void onError(String m) {}
                });
        new android.app.AlertDialog.Builder(this)
            .setTitle(getString(R.string.quiz_result_title, score, questions.size()))
            .setMessage(getString(R.string.quiz_result_msg, (int) Math.round(pct),
                    weak.isEmpty() ? getString(R.string.quiz_no_weak) : weakText))
            .setPositiveButton(R.string.btn_close, (d, w) -> finish())
            .setCancelable(false).show();
    }
    @Override protected void onDestroy() { if (timer != null) timer.cancel(); super.onDestroy(); }
    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); }
}
