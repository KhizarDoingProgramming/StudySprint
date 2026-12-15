package com.example.studysprint;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

/**
 * Assignment 4: mini browser built on WebView.
 * Loads the bundled StudySprint website (assets/web/index.html) as its
 * home page and can navigate to any external URL typed in the bar.
 */
public class BrowserActivity extends AppCompatActivity {

    private static final String HOME_URL = "file:///android_asset/web/index.html";

    private WebView webView;
    private EditText etUrl;
    private ProgressBar progressBar;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browser);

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

        etUrl = findViewById(R.id.etUrl);
        progressBar = findViewById(R.id.browserProgress);
        webView = findViewById(R.id.webView);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setUseWideViewPort(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // Keep navigation inside the mini browser
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                progressBar.setVisibility(View.VISIBLE);
                if (!url.equals(HOME_URL)) {
                    etUrl.setText(url);
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                String shown = url.equals(HOME_URL) ? "StudySprint local site" : url;
                etUrl.setText(url.equals(HOME_URL) ? "" : url);
                Toast.makeText(BrowserActivity.this,
                        getString(R.string.msg_browser_loaded, shown),
                        Toast.LENGTH_SHORT).show();
            }
        });

        MaterialButton btnGo = findViewById(R.id.btnGo);
        btnGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigate(etUrl.getText().toString());
            }
        });

        MaterialButton btnHome = findViewById(R.id.btnHome);
        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                webView.loadUrl(HOME_URL);
                etUrl.setText("");
            }
        });

        etUrl.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_GO) {
                    navigate(etUrl.getText().toString());
                    return true;
                }
                return false;
            }
        });

        webView.loadUrl(HOME_URL);
    }

    private void navigate(String input) {
        String url = input.trim();
        if (url.isEmpty()) {
            Toast.makeText(this, R.string.browser_hint, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")
                && !url.startsWith("file:///")) {
            // Treat bare words as a search-style https URL
            url = "https://" + url;
        }
        webView.loadUrl(url);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // Back button walks the WebView history before closing the screen
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        webView.destroy();
        super.onDestroy();
    }
}
