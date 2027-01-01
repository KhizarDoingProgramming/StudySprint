package com.example.studysprint;
import android.content.Intent; import android.net.Uri; import android.os.Bundle; import android.view.View;
import com.example.studysprint.data.model.LearningResource;
import com.example.studysprint.data.repository.BaseRepository;
import com.example.studysprint.data.repository.LibraryRepository;
import java.util.List; import java.util.Map;
/**
 * Generic verified-resource list. Modes via extras:
 *  title, subtitle, degree, subject, type, provider, query,
 *  mode = normal | bookmarks | history | courses
 */
public class ResourceListActivity extends BaseListActivity implements ResourceAdapter.Listener {
    private LibraryRepository repo; private ResourceAdapter adapter;
    private String degree, subject, type, provider, mode, query = "";
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        Intent i = getIntent();
        degree = i.getStringExtra("degree"); subject = i.getStringExtra("subject");
        type = i.getStringExtra("type"); provider = i.getStringExtra("provider");
        mode = i.getStringExtra("mode"); if (mode == null) mode = "normal";
        String title = i.getStringExtra("title"); if (title == null) title = getString(R.string.title_library);
        setupList(title, i.getStringExtra("subtitle"), true, false);
        repo = new LibraryRepository(this);
        adapter = new ResourceAdapter(this, "courses".equals(mode) ? getString(R.string.btn_course_progress) : null);
        recycler.setAdapter(adapter);
        load();
    }
    @Override protected void onResume() { super.onResume(); load(); }
    @Override protected void onSearchChanged(String q) { query = q; load(); }
    private void load() {
        showLoading(true);
        BaseRepository.Callback<List<LearningResource>> cb = new BaseRepository.Callback<List<LearningResource>>() {
            public void onSuccess(List<LearningResource> list) {
                showLoading(false);
                List<LearningResource> filtered = new java.util.ArrayList<>();
                for (LearningResource r : list) {
                    if (query.isEmpty() || (r.title+" "+r.provider+" "+r.subject+" "+r.topic)
                            .toLowerCase().contains(query.toLowerCase())) filtered.add(r);
                }
                if ("courses".equals(mode)) attachProgress(filtered); else show(filtered);
            }
            public void onError(String m) { showLoading(false); showEmpty(m, true); }
        };
        if ("bookmarks".equals(mode)) repo.loadBookmarked(userEmail, cb);
        else if ("history".equals(mode)) repo.loadVideoHistory(userEmail, cb);
        else repo.loadResources(userEmail, degree, subject, type, provider, null, cb);
    }
    private void attachProgress(final List<LearningResource> list) {
        repo.loadCourseProgress(userEmail, new BaseRepository.Callback<Map<Long,String>>() {
            public void onSuccess(Map<Long,String> map) {
                for (LearningResource r : list) r.progressStatus = map.get(r.id);
                show(list);
            }
            public void onError(String m) { show(list); }
        });
    }
    private void show(List<LearningResource> list) {
        adapter.setItems(list);
        showEmpty(getString(R.string.resources_empty), list.isEmpty());
        UiAnimations.runListAnimation(recycler);
    }
    @Override public void onOpen(LearningResource r) {
        if (r.isVideo() && (r.youtubeVideoId() != null || r.youtubePlaylistId() != null
                || r.url.contains("youtube.com") || r.url.contains("youtu.be"))) {
            Intent i = new Intent(this, VideoPlayerActivity.class);
            i.putExtra("resource_id", r.id); i.putExtra("title", r.title);
            i.putExtra("url", r.url); i.putExtra("provider", r.provider);
            open(VideoPlayerActivity.class, i);
        } else {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(r.url))); }
            catch (Exception e) { toast(getString(R.string.msg_cannot_open_link)); }
            repo.logActivity(userEmail, "resource_opened");
        }
    }
    @Override public void onBookmark(final LearningResource r) {
        repo.toggleBookmark(userEmail, r, new BaseRepository.Callback<Boolean>() {
            public void onSuccess(Boolean now) { r.bookmarked = now; adapter.notifyDataSetChanged();
                toast(getString(now ? R.string.msg_bookmarked : R.string.msg_unbookmarked)); }
            public void onError(String m) { toast(m); }
        });
    }
    @Override public void onExtra(final LearningResource r) {
        final String[] states = {"Not started","In progress","Completed"};
        new android.app.AlertDialog.Builder(this)
            .setTitle(r.title)
            .setItems(states, (d, which) -> repo.setCourseProgress(userEmail, r.id, states[which],
                new BaseRepository.Callback<Boolean>() {
                    public void onSuccess(Boolean b) { r.progressStatus = states[which]; adapter.notifyDataSetChanged(); }
                    public void onError(String m) { toast(m); }
                }))
            .setNeutralButton(R.string.btn_report_broken, (d, w) -> repo.reportBrokenLink(r.id,
                new BaseRepository.Callback<Boolean>() {
                    public void onSuccess(Boolean b) { toast(getString(R.string.msg_broken_reported)); }
                    public void onError(String m) { toast(m); }
                }))
            .show();
    }
}
