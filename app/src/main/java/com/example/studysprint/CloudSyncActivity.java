package com.example.studysprint;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Assignment 4: cloud synchronisation screen.
 * Talks to the public JSONPlaceholder REST API through {@link ApiClient}
 * (GET / POST / PUT / DELETE) and stores the last-sync timestamp in
 * SharedPreferences so the data survives an app restart (offline support).
 */
public class CloudSyncActivity extends AppCompatActivity {

    private static final String PREF_NAME = "cloud_sync_prefs";
    private static final String KEY_LAST_SYNC = "last_sync_at";

    private TextView tvLastSync;
    private TextView tvSyncLog;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cloud_sync);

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

        tvLastSync = findViewById(R.id.tvLastSync);
        tvSyncLog = findViewById(R.id.tvSyncLog);
        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        ((TextView) findViewById(R.id.tvApiEndpoint)).setText(ApiClient.BASE_URL);
        showLastSync();

        MaterialButton btnPull = findViewById(R.id.btnPullCloud);
        MaterialButton btnPush = findViewById(R.id.btnPushCloud);
        MaterialButton btnPut = findViewById(R.id.btnPutCloud);
        MaterialButton btnDelete = findViewById(R.id.btnDeleteCloud);

        btnPull.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pullFromCloud();
            }
        });
        btnPush.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pushToCloud();
            }
        });
        btnPut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateOnCloud();
            }
        });
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteOnCloud();
            }
        });
    }

    // ------------------------------------------------------------------
    // GET: download remote todos and store the summary in SQLite + prefs
    // ------------------------------------------------------------------

    private void pullFromCloud() {
        appendLog("GET /todos?_limit=5");
        ApiClient.get("/todos?_limit=5", new ApiClient.Callback() {
            @Override
            public void onResult(int statusCode, String body) {
                appendLog("  -> HTTP " + statusCode);
                if (statusCode != 200) {
                    appendLog("  !! " + trim(body));
                    return;
                }
                try {
                    JSONArray array = new JSONArray(body);
                    int imported = 0;
                    StudySprintDbHelper db = StudySprintDbHelper.getInstance(CloudSyncActivity.this);
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject item = array.getJSONObject(i);
                        String title = item.getString("title");
                        boolean done = item.getBoolean("completed");
                        // Map the remote todo onto a local task row
                        db.insertTask(title, "Cloud Sync",
                                StudySprintDbHelper.PRIORITY_LOW,
                                done ? StudySprintDbHelper.STATUS_DONE
                                        : StudySprintDbHelper.STATUS_TODO,
                                "Cloud");
                        imported++;
                        appendLog("  + " + title);
                    }
                    markSynced();
                    String msg = getString(R.string.msg_cloud_pull, imported);
                    appendLog("  " + msg);
                    Toast.makeText(CloudSyncActivity.this, msg, Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    appendLog("  !! parse error: " + e.getMessage());
                }
            }

            @Override
            public void onError(String message) {
                appendLog("  !! " + message);
                Toast.makeText(CloudSyncActivity.this,
                        R.string.err_cloud_network, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ------------------------------------------------------------------
    // POST: upload a local task to the cloud
    // ------------------------------------------------------------------

    private void pushToCloud() {
        try {
            JSONObject payload = new JSONObject();
            payload.put("title", "Revise Assignment 4 requirements");
            payload.put("subject", "Android Development");
            payload.put("priority", "High");
            payload.put("userId", 911);

            appendLog("POST /todos");
            appendLog("  body: " + payload);
            ApiClient.post("/todos", payload, new ApiClient.Callback() {
                @Override
                public void onResult(int statusCode, String body) {
                    appendLog("  -> HTTP " + statusCode);
                    appendLog("  " + trim(body));
                    if (statusCode == 201) {
                        markSynced();
                        Toast.makeText(CloudSyncActivity.this,
                                R.string.msg_cloud_push, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String message) {
                    appendLog("  !! " + message);
                }
            });
        } catch (Exception e) {
            appendLog("  !! build error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // PUT: update a remote record
    // ------------------------------------------------------------------

    private void updateOnCloud() {
        try {
            JSONObject payload = new JSONObject();
            payload.put("id", 1);
            payload.put("title", "Updated by StudySprint on device");
            payload.put("completed", true);
            payload.put("userId", 1);

            appendLog("PUT /todos/1");
            ApiClient.put("/todos/1", payload, new ApiClient.Callback() {
                @Override
                public void onResult(int statusCode, String body) {
                    appendLog("  -> HTTP " + statusCode);
                    appendLog("  " + trim(body));
                    if (statusCode == 200) {
                        markSynced();
                        Toast.makeText(CloudSyncActivity.this,
                                R.string.msg_cloud_put, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(String message) {
                    appendLog("  !! " + message);
                }
            });
        } catch (Exception e) {
            appendLog("  !! build error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // DELETE: remove a remote record
    // ------------------------------------------------------------------

    private void deleteOnCloud() {
        appendLog("DELETE /todos/5");
        ApiClient.delete("/todos/5", new ApiClient.Callback() {
            @Override
            public void onResult(int statusCode, String body) {
                appendLog("  -> HTTP " + statusCode);
                appendLog("  " + trim(body));
                if (statusCode == 200) {
                    markSynced();
                    Toast.makeText(CloudSyncActivity.this,
                            R.string.msg_cloud_delete, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String message) {
                appendLog("  !! " + message);
            }
        });
    }

    // ------------------------------------------------------------------
    // SharedPreferences helpers (offline support)
    // ------------------------------------------------------------------

    private void markSynced() {
        prefs.edit().putLong(KEY_LAST_SYNC, System.currentTimeMillis()).apply();
        showLastSync();
    }

    private void showLastSync() {
        long at = prefs.getLong(KEY_LAST_SYNC, 0L);
        if (at == 0L) {
            tvLastSync.setText(R.string.cloud_never_synced);
            return;
        }
        String stamp = new SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.US)
                .format(new Date(at));
        tvLastSync.setText(stamp);
    }

    private void appendLog(String line) {
        CharSequence current = tvSyncLog.getText();
        String empty = getString(R.string.cloud_log_empty);
        if (current == null || current.toString().equals(empty)
                || current.toString().isEmpty()) {
            tvSyncLog.setText(line);
        } else {
            tvSyncLog.setText(current + "\n" + line);
        }
    }

    private String trim(String body) {
        if (body == null) {
            return "";
        }
        String flat = body.replaceAll("\\s+", " ");
        return flat.length() > 160 ? flat.substring(0, 160) + "…" : flat;
    }
}
