package com.example.studysprint;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Smooth brand entrance: logo pops in like a launch, text fades up after it.
        Animation logoPop = AnimationUtils.loadAnimation(this, R.anim.logo_pop);
        findViewById(R.id.ivSplashLogo).startAnimation(logoPop);
        Animation titleFade = AnimationUtils.loadAnimation(this, R.anim.fade_up);
        titleFade.setStartOffset(220);
        findViewById(R.id.tvSplashTitle).startAnimation(titleFade);
        Animation taglineFade = AnimationUtils.loadAnimation(this, R.anim.fade_up);
        taglineFade.setStartOffset(380);
        findViewById(R.id.tvSplashTagline).startAnimation(taglineFade);

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent;
                if (UserManager.isLoggedIn(SplashActivity.this)) {
                    intent = new Intent(SplashActivity.this, MainActivity.class);
                } else {
                    intent = new Intent(SplashActivity.this, LoginActivity.class);
                }
                startActivity(intent);
                finish();
            }
        }, SPLASH_DELAY);
    }
}