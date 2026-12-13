package com.example.studysprint;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity {

    private TextView tvWelcomeUser;
    private ImageView btnHeaderProfile;

    private MaterialCardView cardSprintTimer;
    private MaterialCardView cardTaskPlanner;
    private MaterialCardView cardStudyNotes;
    private MaterialCardView cardAnalytics;
    private MaterialCardView cardResourceHub;
    private MaterialCardView cardProfileSettings;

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

        setupHeader();
        setupModuleCards();
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupHeader();
    }

    private void setupHeader() {
        String userName = UserManager.getLoggedInUserName(this);
        tvWelcomeUser.setText(getString(R.string.welcome_user, userName));
        AvatarHelper.bindAvatar(this, btnHeaderProfile, UserManager.getLoggedInUserAvatar(this));

        btnHeaderProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openProfile();
            }
        });
    }

    private void setupModuleCards() {
        cardSprintTimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Sprint Timer: 25-min Pomodoro session ready!", Toast.LENGTH_SHORT).show();
            }
        });

        cardTaskPlanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Task Planner: 4 study assignments pending!", Toast.LENGTH_SHORT).show();
            }
        });

        cardStudyNotes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Study Notes: 3 revision guides saved!", Toast.LENGTH_SHORT).show();
            }
        });

        cardAnalytics.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Analytics: 5-day study streak recorded.", Toast.LENGTH_SHORT).show();
            }
        });

        cardResourceHub.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Resource Hub: 12 course materials available!", Toast.LENGTH_SHORT).show();
            }
        });

        cardProfileSettings.setOnClickListener(new View.OnClickListener() {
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
}