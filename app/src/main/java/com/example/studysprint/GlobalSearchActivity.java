package com.example.studysprint;
import android.content.Intent; import android.os.Bundle;
import com.example.studysprint.data.CareerRoadmaps;
import com.example.studysprint.data.CurriculumCatalogue;
import com.example.studysprint.data.model.LearningResource;
import com.example.studysprint.data.model.Teacher;
import com.example.studysprint.data.repository.BaseRepository;
import com.example.studysprint.data.repository.LibraryRepository;
import com.example.studysprint.data.repository.StudyRepository;
import com.example.studysprint.data.model.Flashcard;
import com.example.studysprint.data.model.QuizQuestion;
import java.util.ArrayList; import java.util.List;
/** Phase 9: global search across subjects, resources, teachers, courses,
 *  flashcards, questions and career roadmaps. */
public class GlobalSearchActivity extends BaseListActivity {
    private LibraryRepository library; private StudyRepository study;
    private SimpleListAdapter adapter;
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setupList(getString(R.string.title_global_search), getString(R.string.search_global_subtitle), true, false);
        library = new LibraryRepository(this); study = new StudyRepository(this);
        adapter = new SimpleListAdapter(item -> {
            Intent i = (Intent) item.payload;
            if (i != null) { startActivity(i); UiAnimations.transition(this); }
        });
        recycler.setAdapter(adapter);
        showEmpty(getString(R.string.search_global_hint), true);
    }
    @Override protected void onSearchChanged(String q) {
        if (q.trim().length() < 2) { adapter.setItems(new ArrayList<>()); showEmpty(getString(R.string.search_global_hint), true); return; }
        search(q.trim());
    }
    private void search(final String q) {
        showLoading(true);
        final List<SimpleListAdapter.Item> results = new ArrayList<>();
        String lower = q.toLowerCase();
        for (CurriculumCatalogue.Entry e : CurriculumCatalogue.all()) {
            if (e.name.toLowerCase().contains(lower)) {
                Intent i = new Intent(this, SubjectDetailActivity.class);
                i.putExtra("degree", e.degree); i.putExtra("subject", e.name); i.putExtra("semester", e.semester);
                results.add(new SimpleListAdapter.Item("📚", e.name,
                        e.degree + " · Semester " + e.semester, "Subject", i));
            }
        }
        for (CareerRoadmaps.Roadmap r : CareerRoadmaps.all()) {
            if ((r.title + " " + r.skills).toLowerCase().contains(lower)) {
                Intent i = new Intent(this, CareerActivity.class);
                results.add(new SimpleListAdapter.Item("🛣️", r.title, r.skills, "Career", i));
            }
        }
        library.loadResources(userEmail, null, null, null, null, q,
            new BaseRepository.Callback<List<LearningResource>>() {
                public void onSuccess(List<LearningResource> list) {
                    for (LearningResource r : list) {
                        Intent i;
                        if (r.isVideo()) {
                            i = new Intent(GlobalSearchActivity.this, VideoPlayerActivity.class);
                            i.putExtra("resource_id", r.id); i.putExtra("title", r.title);
                            i.putExtra("url", r.url); i.putExtra("provider", r.provider);
                        } else {
                            i = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(r.url));
                        }
                        results.add(new SimpleListAdapter.Item("🔗", r.title,
                                r.provider + " · " + r.subject, r.type, i));
                    }
                    library.loadTeachers(null, q, new BaseRepository.Callback<List<Teacher>>() {
                        public void onSuccess(List<Teacher> teachers) {
                            for (Teacher t : teachers) {
                                Intent i = new Intent(GlobalSearchActivity.this, TeacherDirectoryActivity.class);
                                results.add(new SimpleListAdapter.Item("🎓", t.name, t.subjects, "Teacher", i));
                            }
                            study.loadFlashcards(userEmail, false, new BaseRepository.Callback<List<Flashcard>>() {
                                public void onSuccess(List<Flashcard> cards) {
                                    for (Flashcard c : cards) {
                                        if ((c.front + " " + c.back).toLowerCase().contains(lower)) {
                                            Intent i = new Intent(GlobalSearchActivity.this, FlashcardsActivity.class);
                                            results.add(new SimpleListAdapter.Item("🃏", c.front, c.back, "Flashcard", i));
                                        }
                                    }
                                    study.loadQuestions(userEmail, null, null, 0, new BaseRepository.Callback<List<QuizQuestion>>() {
                                        public void onSuccess(List<QuizQuestion> qs) {
                                            for (QuizQuestion question : qs) {
                                                if ((question.question + " " + question.subject).toLowerCase().contains(lower)) {
                                                    Intent i = new Intent(GlobalSearchActivity.this, ExamPreparationActivity.class);
                                                    results.add(new SimpleListAdapter.Item("❓", question.question,
                                                            question.subject, "Question", i));
                                                }
                                            }
                                            showLoading(false);
                                            adapter.setItems(results);
                                            showEmpty(getString(R.string.msg_no_results), results.isEmpty());
                                            UiAnimations.runListAnimation(recycler);
                                        }
                                        public void onError(String m) { showLoading(false); adapter.setItems(results); }
                                    });
                                }
                                public void onError(String m) { showLoading(false); adapter.setItems(results); }
                            });
                        }
                        public void onError(String m) { showLoading(false); adapter.setItems(results); }
                    });
                }
                public void onError(String m) { showLoading(false); showEmpty(m, true); }
            });
    }
}
