package com.example.studysprint;
import android.app.AlertDialog; import android.content.Intent; import android.os.Bundle;
import android.widget.EditText; import android.widget.LinearLayout;
import com.example.studysprint.data.model.LearningResource;
import com.example.studysprint.data.repository.BaseRepository;
import com.example.studysprint.data.repository.LibraryRepository;
import com.example.studysprint.data.repository.StudyRepository;
import java.util.ArrayList; import java.util.List;
/**
 * Subject hub: verified resources for one subject plus connected actions
 * (task, note, flashcard, quiz) so learning flows into study management.
 */
public class SubjectDetailActivity extends BaseListActivity implements ResourceAdapter.Listener {
    private LibraryRepository repo; private ResourceAdapter adapter;
    private String degree, subject;
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        degree = getIntent().getStringExtra("degree");
        subject = getIntent().getStringExtra("subject");
        setupList(subject, getString(R.string.subject_detail_subtitle), false, false);
        repo = new LibraryRepository(this);
        adapter = new ResourceAdapter(this, getString(R.string.btn_subject_actions));
        recycler.setAdapter(adapter);
        btnAction.setVisibility(android.view.View.VISIBLE);
        btnAction.setText(R.string.btn_subject_actions);
        btnAction.setOnClickListener(v -> showActions());
        load();
    }
    private void load() {
        showLoading(true);
        repo.loadResources(userEmail, degree, subject, null, null, null,
            new BaseRepository.Callback<List<LearningResource>>() {
                public void onSuccess(List<LearningResource> list) {
                    showLoading(false); adapter.setItems(list);
                    showEmpty(getString(R.string.subject_resources_empty), list.isEmpty());
                    UiAnimations.runListAnimation(recycler);
                }
                public void onError(String m) { showLoading(false); showEmpty(m, true); }
            });
    }
    private void showActions() {
        String[] actions = {getString(R.string.action_add_study_task), getString(R.string.action_add_note),
                getString(R.string.action_add_flashcard), getString(R.string.action_take_quiz),
                getString(R.string.action_search_videos)};
        new AlertDialog.Builder(this).setTitle(subject).setItems(actions, (d, which) -> {
            switch (which) {
                case 0: promptText(getString(R.string.action_add_study_task), text -> {
                    StudySprintDbHelper.getInstance(this).insertTask(text, subject, "Medium", "todo", "No deadline");
                    toast(getString(R.string.msg_task_added));
                }); break;
                case 1: promptText(getString(R.string.action_add_note), text -> {
                    StudySprintDbHelper.getInstance(this).insertNote(subject + " note", subject, text);
                    toast(getString(R.string.msg_note_saved));
                }); break;
                case 2: promptTwo(getString(R.string.action_add_flashcard), (front, back) ->
                    new StudyRepository(this).addFlashcard(userEmail, subject, subject, front, back,
                        new BaseRepository.Callback<com.example.studysprint.data.model.Flashcard>() {
                            public void onSuccess(com.example.studysprint.data.model.Flashcard f) { toast(getString(R.string.msg_flashcard_added)); }
                            public void onError(String m) { toast(m); }
                        })); break;
                case 3: Intent qi = new Intent(this, QuizActivity.class);
                    qi.putExtra("degree", degree); qi.putExtra("subject", subject);
                    open(QuizActivity.class, qi); break;
                case 4: Intent ri = new Intent(this, ResourceListActivity.class);
                    ri.putExtra("title", subject); ri.putExtra("degree", degree);
                    ri.putExtra("subject", subject);
                    open(ResourceListActivity.class, ri); break;
            }
        }).show();
    }
    private interface TextCallback { void onText(String text); }
    private interface TwoCallback { void onText(String a, String b); }
    private void promptText(String title, TextCallback cb) {
        EditText et = new EditText(this); et.setHint(R.string.hint_type_here);
        new AlertDialog.Builder(this).setTitle(title).setView(et)
            .setPositiveButton(R.string.dialog_save, (d,w) -> {
                String t = et.getText().toString().trim();
                if (!t.isEmpty()) cb.onText(t);
            }).setNegativeButton(R.string.dialog_cancel, null).show();
    }
    private void promptTwo(String title, TwoCallback cb) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        EditText front = new EditText(this); front.setHint(R.string.hint_flashcard_front);
        EditText back = new EditText(this); back.setHint(R.string.hint_flashcard_back);
        box.addView(front); box.addView(back);
        new AlertDialog.Builder(this).setTitle(title).setView(box)
            .setPositiveButton(R.string.dialog_save, (d,w) ->
                cb.onText(front.getText().toString(), back.getText().toString()))
            .setNegativeButton(R.string.dialog_cancel, null).show();
    }
    @Override public void onOpen(LearningResource r) { openResource(r); }
    @Override public void onBookmark(final LearningResource r) {
        repo.toggleBookmark(userEmail, r, new BaseRepository.Callback<Boolean>() {
            public void onSuccess(Boolean now) { r.bookmarked = now; adapter.notifyDataSetChanged(); }
            public void onError(String m) { toast(m); }
        });
    }
    @Override public void onExtra(LearningResource r) { showActions(); }
    private void openResource(LearningResource r) {
        if (r.isVideo() && (r.url.contains("youtube") || r.url.contains("youtu.be"))) {
            Intent i = new Intent(this, VideoPlayerActivity.class);
            i.putExtra("resource_id", r.id); i.putExtra("title", r.title);
            i.putExtra("url", r.url); i.putExtra("provider", r.provider);
            open(VideoPlayerActivity.class, i);
        } else {
            try { startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(r.url))); }
            catch (Exception e) { toast(getString(R.string.msg_cannot_open_link)); }
        }
    }
}
