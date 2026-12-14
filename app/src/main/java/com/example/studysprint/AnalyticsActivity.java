package com.example.studysprint;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

/**
 * Analytics screen: reads live aggregates (task counts per status and note
 * count) straight from the internal SQLite data source.
 */
public class AnalyticsActivity extends AppCompatActivity {

    private StudySprintDbHelper dbHelper;

    private TextView statTotal;
    private TextView statTodo;
    private TextView statDoing;
    private TextView statDone;
    private TextView statNotes;
    private TextView tvCompletion;
    private ProgressBar progressCompletion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        dbHelper = StudySprintDbHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        statTotal = findViewById(R.id.statTotal);
        statTodo = findViewById(R.id.statTodo);
        statDoing = findViewById(R.id.statDoing);
        statDone = findViewById(R.id.statDone);
        statNotes = findViewById(R.id.statNotes);
        tvCompletion = findViewById(R.id.tvCompletion);
        progressCompletion = findViewById(R.id.progressCompletion);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
        Toast.makeText(this, R.string.msg_data_refreshed, Toast.LENGTH_SHORT).show();
    }

    private void loadStats() {
        int[] counts = dbHelper.getTaskCounts(); // {todo, doing, done}
        int total = counts[0] + counts[1] + counts[2];
        int notes = dbHelper.getNoteCount();

        statTotal.setText(String.valueOf(total));
        statTodo.setText(String.valueOf(counts[0]));
        statDoing.setText(String.valueOf(counts[1]));
        statDone.setText(String.valueOf(counts[2]));
        statNotes.setText(String.valueOf(notes));

        int completion = total == 0 ? 0 : (counts[2] * 100) / total;
        tvCompletion.setText(getString(R.string.analytics_completion, completion));
        progressCompletion.setProgress(completion);
    }
}
