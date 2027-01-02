package com.example.studysprint;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;

import com.example.studysprint.data.model.AcademicProfile;
import com.example.studysprint.data.repository.AcademicRepository;

import java.util.List;

public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private TextView tvWelcomeUser;
    private ImageView btnHeaderProfile;

    private MaterialCardView cardSprintTimer;
    private MaterialCardView cardTaskPlanner;
    private MaterialCardView cardStudyNotes;
    private MaterialCardView cardAnalytics;
    private MaterialCardView cardResourceHub;
    private MaterialCardView cardProfileSettings;
    private MaterialCardView cardCloudSync;
    private MaterialCardView cardBrowser;
    private MaterialCardView cardAcademicProfile;
    private TextView tvAcademicCardTitle;
    private TextView tvAcademicCardDesc;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        btnHeaderProfile = findViewById(R.id.btnHeaderProfile);

        cardSprintTimer = findViewById(R.id.cardSprintTimer);
        cardTaskPlanner = findViewById(R.id.cardTaskPlanner);
        cardStudyNotes = findViewById(R.id.cardStudyNotes);
        cardAnalytics = findViewById(R.id.cardAnalytics);
        cardResourceHub = findViewById(R.id.cardResourceHub);
        cardProfileSettings = findViewById(R.id.cardProfileSettings);
        cardCloudSync = findViewById(R.id.cardCloudSync);
        cardBrowser = findViewById(R.id.cardBrowser);
        cardAcademicProfile = findViewById(R.id.cardAcademicProfile);
        tvAcademicCardTitle = findViewById(R.id.tvAcademicCardTitle);
        tvAcademicCardDesc = findViewById(R.id.tvAcademicCardDesc);

        setupToolbarAndDrawer();
        setupHeader();
        setupModuleCards();
        setupAcademicCard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupHeader();
        refreshAcademicCard();
    }

    // ------------------------------------------------------------------
    // Navigation drawer + options menu
    // ------------------------------------------------------------------

    private void setupToolbarAndDrawer() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.nav_drawer_open, R.string.nav_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        View header = navigationView.getHeaderView(0);
        ImageView ivDrawerAvatar = header.findViewById(R.id.ivDrawerAvatar);
        TextView tvDrawerName = header.findViewById(R.id.tvDrawerName);
        TextView tvDrawerEmail = header.findViewById(R.id.tvDrawerEmail);

        String userName = UserManager.getLoggedInUserName(this);
        String userEmail = UserManager.getLoggedInUserEmail(this);
        tvDrawerName.setText(userName);
        tvDrawerEmail.setText(userEmail);
        AvatarHelper.bindAvatar(this, ivDrawerAvatar, UserManager.getLoggedInUserAvatar(this));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_search) {
            showSearchDialog();
            return true;
        } else if (itemId == R.id.action_refresh) {
            setupHeader();
            Toast.makeText(this, R.string.msg_data_refreshed, Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.action_sort) {
            showSortedTasksSummary();
            return true;
        } else if (itemId == R.id.action_about) {
            new AlertDialog.Builder(this)
                    .setIcon(R.drawable.ic_studysprint_logo)
                    .setTitle(R.string.about_title)
                    .setMessage(R.string.about_message)
                    .setPositiveButton(R.string.btn_close, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_dashboard) {
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        } else if (itemId == R.id.nav_academic) {
            openActivity(AcademicProfileActivity.class);
        } else if (itemId == R.id.nav_tasks) {
            openActivity(TasksActivity.class);
        } else if (itemId == R.id.nav_notes) {
            openActivity(NotesActivity.class);
        } else if (itemId == R.id.nav_resources) {
            openActivity(ResourcesActivity.class);
        } else if (itemId == R.id.nav_analytics) {
            openActivity(AnalyticsActivity.class);
        } else if (itemId == R.id.nav_cloud_sync) {
            openActivity(CloudSyncActivity.class);
        } else if (itemId == R.id.nav_browser) {
            openActivity(BrowserActivity.class);
        } else if (itemId == R.id.nav_learn) {
            openActivity(LearnHubActivity.class);
        } else if (itemId == R.id.nav_toolkit) {
            openActivity(ToolkitActivity.class);
        } else if (itemId == R.id.nav_exam) {
            openActivity(ExamPreparationActivity.class);
        } else if (itemId == R.id.nav_flashcards) {
            openActivity(FlashcardsActivity.class);
        } else if (itemId == R.id.nav_career) {
            openActivity(CareerActivity.class);
        } else if (itemId == R.id.nav_timer) {
            openActivity(SprintTimerActivity.class);
        } else if (itemId == R.id.nav_profile) {
            openActivity(ProfileActivity.class);
        } else if (itemId == R.id.nav_logout) {
            confirmLogout();
            return true;
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    // ------------------------------------------------------------------
    // Search (queries the SQLite data source)
    // ------------------------------------------------------------------

    private void showSearchDialog() {
        final android.widget.EditText input = new android.widget.EditText(this);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        input.setPadding(padding, padding / 2, padding, 0);
        input.setHint(R.string.search_hint);
        input.setTextSize(16);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.search_title)
                .setView(input)
                .setPositiveButton(R.string.btn_search, null)
                .setNegativeButton(R.string.dialog_cancel, null)
                .create();

        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                ((AlertDialog) d).getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String query = input.getText().toString().trim();
                                if (query.isEmpty()) {
                                    Toast.makeText(MainActivity.this, R.string.err_empty_field,
                                            Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                runSearch(query);
                                d.dismiss();
                            }
                        });
            }
        });
        dialog.show();
    }

    private void runSearch(String query) {
        StudySprintDbHelper db = StudySprintDbHelper.getInstance(this);
        List<TaskItem> tasks = db.getAllTasks();
        List<NoteItem> notes = db.getAllNotes();

        StringBuilder results = new StringBuilder();
        int count = 0;
        for (TaskItem task : tasks) {
            if (task.getTitle().toLowerCase().contains(query.toLowerCase())
                    || task.getSubject().toLowerCase().contains(query.toLowerCase())) {
                count++;
                results.append("\u2022 [Task] ").append(task.getTitle()).append("\n");
            }
        }
        for (NoteItem note : notes) {
            if (note.getTitle().toLowerCase().contains(query.toLowerCase())
                    || note.getContent().toLowerCase().contains(query.toLowerCase())) {
                count++;
                results.append("\u2022 [Note] ").append(note.getTitle()).append("\n");
            }
        }

        if (count == 0) {
            Toast.makeText(this, R.string.msg_no_results, Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.msg_search_results, count))
                .setMessage(results.toString().trim())
                .setPositiveButton(R.string.btn_close, null)
                .show();
    }

    private void showSortedTasksSummary() {
        StudySprintDbHelper db = StudySprintDbHelper.getInstance(this);
        StringBuilder summary = new StringBuilder();
        for (TaskItem task : db.getAllTasks()) {
            summary.append("\u2022 [").append(task.getPriority()).append("] ")
                    .append(task.getTitle()).append("\n");
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.action_sort)
                .setMessage(summary.length() == 0
                        ? getString(R.string.empty_tasks)
                        : summary.toString().trim())
                .setPositiveButton(R.string.btn_close, null)
                .show();
    }

    // ------------------------------------------------------------------
    // Module cards
    // ------------------------------------------------------------------

    private void setupModuleCards() {
        cardSprintTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openActivity(SprintTimerActivity.class);
            }
        });

        cardTaskPlanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openActivity(TasksActivity.class);
            }
        });

        cardStudyNotes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openActivity(NotesActivity.class);
            }
        });

        cardAnalytics.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openActivity(AnalyticsActivity.class);
            }
        });

        cardResourceHub.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openActivity(ResourcesActivity.class);
            }
        });

        cardProfileSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openProfile();
            }
        });

        cardCloudSync.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openActivity(CloudSyncActivity.class);
            }
        });

        cardBrowser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openActivity(BrowserActivity.class);
            }
        });

        findViewById(R.id.cardLearn).setOnClickListener(v -> openActivity(LearnHubActivity.class));
        findViewById(R.id.cardToolkit).setOnClickListener(v -> openActivity(ToolkitActivity.class));
        findViewById(R.id.cardExamPrep).setOnClickListener(v -> openActivity(ExamPreparationActivity.class));
        findViewById(R.id.cardCareer).setOnClickListener(v -> openActivity(CareerActivity.class));

        // Web-parity modules on the dashboard
        findViewById(R.id.cardDashboardSearch).setOnClickListener(v -> openActivity(GlobalSearchActivity.class));
        findViewById(R.id.cardAcademicLibrary).setOnClickListener(v -> openActivity(AcademicLibraryActivity.class));
        findViewById(R.id.cardTeachers).setOnClickListener(v -> openActivity(TeacherDirectoryActivity.class));
        findViewById(R.id.cardFlashcards).setOnClickListener(v -> openActivity(FlashcardsActivity.class));
        findViewById(R.id.cardGateSmashers).setOnClickListener(v ->
                startActivity(resourceIntent(getString(R.string.title_gate_smashers), "CS", null, null, "Gate Smashers", "normal")));
        findViewById(R.id.cardVideos).setOnClickListener(v ->
                startActivity(resourceIntent(getString(R.string.title_videos), null, null, "Video", null, "normal")));
        findViewById(R.id.cardCourses).setOnClickListener(v ->
                startActivity(resourceIntent(getString(R.string.title_courses), null, null, "Course", null, "courses")));
        findViewById(R.id.cardBookmarks).setOnClickListener(v ->
                startActivity(resourceIntent(getString(R.string.title_bookmarks), null, null, null, null, "bookmarks")));
    }

    private Intent resourceIntent(String title, String degree, String subject, String type, String provider, String mode) {
        Intent i = new Intent(this, ResourceListActivity.class);
        i.putExtra("title", title);
        i.putExtra("degree", degree);
        i.putExtra("subject", subject);
        i.putExtra("type", type);
        i.putExtra("provider", provider);
        i.putExtra("mode", mode);
        return i;
    }

    private void setupHeader() {
        String userName = UserManager.getLoggedInUserName(this);
        tvWelcomeUser.setText(getString(R.string.welcome_user, userName));
        AvatarHelper.bindAvatar(this, btnHeaderProfile, UserManager.getLoggedInUserAvatar(this));

        final TextView tvStreak = findViewById(R.id.tvStreak);
        new com.example.studysprint.data.repository.StudyRepository(this)
                .loadStreak(UserManager.getLoggedInUserEmail(this),
                        new com.example.studysprint.data.repository.BaseRepository.Callback<Integer>() {
                            @Override public void onSuccess(Integer streak) {
                                tvStreak.setText(streak > 0
                                        ? getString(R.string.streak_label, streak) : "");
                            }
                            @Override public void onError(String message) { tvStreak.setText(""); }
                        });

        btnHeaderProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openProfile();
            }
        });
    }

    private void openProfile() {
        Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
        startActivity(intent);
    }

    private void openActivity(Class<?> target) {
        startActivity(new Intent(MainActivity.this, target));
        UiAnimations.transition(this);
    }

    // ------------------------------------------------------------------
    // StudySprint 4.0: academic profile setup / summary card.
    // Non-blocking: existing users keep full access to v3 features and
    // can dismiss the prompt; the drawer entry always remains.
    // ------------------------------------------------------------------

    private static final String PREFS_ACADEMIC_CARD = "academic_card_prefs";

    private void setupAcademicCard() {
        cardAcademicProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openActivity(AcademicProfileActivity.class);
            }
        });
        findViewById(R.id.btnDismissAcademicCard).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getSharedPreferences(PREFS_ACADEMIC_CARD, MODE_PRIVATE).edit()
                        .putBoolean(dismissedKey(), true).apply();
                cardAcademicProfile.setVisibility(View.GONE);
            }
        });
    }

    private String dismissedKey() {
        return "dismissed_" + UserManager.getLoggedInUserEmail(this);
    }

    private void refreshAcademicCard() {
        SharedPreferences prefs = getSharedPreferences(PREFS_ACADEMIC_CARD, MODE_PRIVATE);
        final boolean dismissed = prefs.getBoolean(dismissedKey(), false);
        new AcademicRepository(this).loadProfile(UserManager.getLoggedInUserEmail(this),
                new com.example.studysprint.data.repository.BaseRepository.Callback<AcademicProfile>() {
                    @Override
                    public void onSuccess(AcademicProfile profile) {
                        if (profile == null) {
                            cardAcademicProfile.setVisibility(
                                    dismissed ? View.GONE : View.VISIBLE);
                            tvAcademicCardTitle.setText(R.string.academic_setup_title);
                            tvAcademicCardDesc.setText(R.string.academic_setup_desc);
                        } else {
                            cardAcademicProfile.setVisibility(View.VISIBLE);
                            tvAcademicCardTitle.setText(getString(
                                    R.string.academic_summary_title,
                                    profile.getDegreeLabel(), profile.getCurrentSemester()));
                            tvAcademicCardDesc.setText(getString(
                                    R.string.academic_summary_desc, profile.getUniversity()));
                        }
                    }

                    @Override
                    public void onError(String message) {
                        // Keep the dashboard usable even if the profile read fails.
                        cardAcademicProfile.setVisibility(dismissed ? View.GONE : View.VISIBLE);
                    }
                });
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_logout_title)
                .setMessage(R.string.dialog_logout_msg)
                .setPositiveButton(R.string.dialog_yes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        UserManager.logout(MainActivity.this);
                        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }
}
