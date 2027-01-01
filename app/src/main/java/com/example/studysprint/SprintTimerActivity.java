package com.example.studysprint;
import android.os.Bundle; import android.os.CountDownTimer; import android.widget.ProgressBar;
import android.widget.TextView; import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity; import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import java.util.Locale;
/** Real Pomodoro timer: focus/break cycles, session count, streak logging. */
public class SprintTimerActivity extends AppCompatActivity {
    private CountDownTimer timer; private boolean running, breakMode;
    private long focusMs = 25 * 60 * 1000L, remainingMs = focusMs;
    private int sessions;
    private TextView clock, mode, sessionsView; private ProgressBar progress; private MaterialButton toggle;
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_timer);
        Toolbar toolbar = findViewById(R.id.toolbarTimer);
        toolbar.setNavigationOnClickListener(v -> finish());
        clock = findViewById(R.id.tvTimerClock); mode = findViewById(R.id.tvTimerMode);
        sessionsView = findViewById(R.id.tvTimerSessions);
        progress = findViewById(R.id.progressTimer); toggle = findViewById(R.id.btnTimerToggle);
        sessions = getSharedPreferences("timer", MODE_PRIVATE).getInt("sessions", 0);
        toggle.setOnClickListener(v -> { if (running) pause(); else start(); });
        findViewById(R.id.btnTimerReset).setOnClickListener(v -> reset(focusMs));
        findViewById(R.id.btnTimer25).setOnClickListener(v -> { focusMs = 25*60*1000L; reset(focusMs); });
        findViewById(R.id.btnTimer50).setOnClickListener(v -> { focusMs = 50*60*1000L; reset(focusMs); });
        render();
    }
    private void start() {
        running = true; toggle.setText(R.string.btn_pause);
        final long total = breakMode ? 5*60*1000L : focusMs;
        timer = new CountDownTimer(remainingMs, 250) {
            public void onTick(long ms) { remainingMs = ms; render();
                progress.setProgress((int) ((total - ms) * 100 / total)); }
            public void onFinish() { running = false; toggle.setText(R.string.btn_start);
                if (!breakMode) {
                    sessions++;
                    getSharedPreferences("timer", MODE_PRIVATE).edit().putInt("sessions", sessions).apply();
                    new com.example.studysprint.data.repository.StudyRepository(SprintTimerActivity.this)
                        .logActivity(UserManager.getLoggedInUserEmail(SprintTimerActivity.this), "pomodoro_completed");
                    Toast.makeText(SprintTimerActivity.this, R.string.msg_focus_done, Toast.LENGTH_LONG).show();
                    breakMode = true; remainingMs = 5*60*1000L;
                } else {
                    Toast.makeText(SprintTimerActivity.this, R.string.msg_break_done, Toast.LENGTH_LONG).show();
                    breakMode = false; remainingMs = focusMs;
                }
                render();
            }
        }.start();
    }
    private void pause() { running = false; toggle.setText(R.string.btn_start); if (timer != null) timer.cancel(); }
    private void reset(long ms) { pause(); breakMode = false; remainingMs = ms; progress.setProgress(0); render(); }
    private void render() {
        long sec = remainingMs / 1000;
        clock.setText(String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60));
        mode.setText(breakMode ? R.string.timer_break : R.string.timer_focus);
        sessionsView.setText(getString(R.string.timer_sessions, sessions));
    }
    @Override protected void onDestroy() { if (timer != null) timer.cancel(); super.onDestroy(); }
}
