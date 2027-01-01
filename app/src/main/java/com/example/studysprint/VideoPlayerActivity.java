package com.example.studysprint;
import android.annotation.SuppressLint; import android.content.Intent; import android.net.Uri;
import android.os.Bundle; import android.view.View; import android.webkit.WebChromeClient;
import android.webkit.WebSettings; import android.webkit.WebView; import android.webkit.WebViewClient;
import android.widget.FrameLayout; import android.widget.ProgressBar; import android.widget.TextView; import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity; import androidx.appcompat.widget.Toolbar;
import com.example.studysprint.data.model.LearningResource;
import com.example.studysprint.data.repository.BaseRepository;
import com.example.studysprint.data.repository.LibraryRepository;
/**
 * YouTube learning via the official IFrame Player API in a WebView.
 * No API key, no scraping, no downloads, no offline/background playback.
 * Channel pages (no video/playlist id) fall back to opening YouTube.
 */
public class VideoPlayerActivity extends AppCompatActivity {
    private WebView webView; private View customView; private WebChromeClient.CustomViewCallback customCallback;
    private FrameLayout container; private LearningResource resource;
    @SuppressLint("SetJavaScriptEnabled")
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_video_player);
        Toolbar toolbar = findViewById(R.id.toolbarVideo);
        toolbar.setTitle(R.string.title_video);
        toolbar.setNavigationOnClickListener(v -> finish());
        resource = new LearningResource();
        resource.id = getIntent().getLongExtra("resource_id", -1);
        resource.title = getIntent().getStringExtra("title");
        resource.url = getIntent().getStringExtra("url");
        resource.provider = getIntent().getStringExtra("provider");
        ((TextView) findViewById(R.id.tvVideoTitle)).setText(resource.title);
        ((TextView) findViewById(R.id.tvVideoProvider)).setText(resource.provider);
        container = findViewById(R.id.videoContainer);
        webView = findViewById(R.id.webVideo);
        final ProgressBar progress = findViewById(R.id.progressVideo);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) { progress.setVisibility(View.GONE); }
        });
        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onShowCustomView(View view, CustomViewCallback callback) {
                customView = view; customCallback = callback;
                container.addView(view, new FrameLayout.LayoutParams(-1, -1));
                webView.setVisibility(View.GONE);
            }
            @Override public void onHideCustomView() {
                if (customView != null) container.removeView(customView);
                customView = null; webView.setVisibility(View.VISIBLE);
                if (customCallback != null) customCallback.onCustomViewHidden();
            }
        });
        String videoId = resource.youtubeVideoId();
        String playlistId = resource.youtubePlaylistId();
        if (videoId != null || playlistId != null) {
            webView.loadDataWithBaseURL("https://www.youtube-nocookie.com",
                    iframeHtml(videoId, playlistId), "text/html", "utf-8", null);
        } else {
            progress.setVisibility(View.GONE);
            webView.loadUrl(resource.url);
        }
        LibraryRepository repo = new LibraryRepository(this);
        String email = UserManager.getLoggedInUserEmail(this);
        if (resource.id > 0) repo.recordVideoWatched(email, resource, new BaseRepository.Callback<Boolean>() {
            public void onSuccess(Boolean b) {} public void onError(String m) {}
        });
        findViewById(R.id.btnOpenYoutube).setOnClickListener(v -> {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(resource.url))); }
            catch (Exception e) { toast(getString(R.string.msg_cannot_open_link)); }
        });
        findViewById(R.id.btnVideoBookmark).setOnClickListener(v -> {
            if (resource.id <= 0) return;
            repo.toggleBookmark(email, resource, new BaseRepository.Callback<Boolean>() {
                public void onSuccess(Boolean now) { resource.bookmarked = now;
                    toast(getString(now ? R.string.msg_bookmarked : R.string.msg_unbookmarked)); }
                public void onError(String m) { toast(m); }
            });
        });
    }
    private String iframeHtml(String videoId, String playlistId) {
        String src = "https://www.youtube-nocookie.com/embed/"
                + (videoId != null ? videoId : "videoseries")
                + "?rel=0&playsinline=1"
                + (playlistId != null ? "&list=" + playlistId : "");
        return "<!DOCTYPE html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<style>html,body{margin:0;padding:0;background:#000;height:100%}"
            + ".wrap{position:relative;width:100%;height:100%}"
            + "iframe{position:absolute;inset:0;width:100%;height:100%;border:0}</style></head>"
            + "<body><div class='wrap'><iframe src='" + src + "' "
            + "allow='accelerometer; autoplay; encrypted-media; gyroscope; picture-in-picture' "
            + "allowfullscreen></iframe></div></body></html>";
    }
    @Override public void onBackPressed() {
        if (customView != null) { webView.getWebChromeClient().onHideCustomView(); }
        else super.onBackPressed();
    }
    @Override protected void onPause() { super.onPause(); if (webView != null) webView.onPause(); }
    @Override protected void onResume() { super.onResume(); if (webView != null) webView.onResume(); }
    @Override protected void onDestroy() {
        if (webView != null) { container.removeView(webView); webView.destroy(); }
        super.onDestroy();
    }
    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); }
}
