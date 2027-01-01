package com.example.studysprint;
import android.content.Intent; import android.os.Bundle; import android.view.View;
import android.widget.AdapterView; import android.widget.ArrayAdapter;
import com.example.studysprint.data.repository.BaseRepository;
import com.example.studysprint.data.repository.StudyRepository;
import java.util.ArrayList; import java.util.List;
/** Phase 6: exam preparation hub. */
public class ExamPreparationActivity extends BaseListActivity {
    private StudyRepository repo; private String degree = "CS";
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setupList(getString(R.string.title_exam_prep), getString(R.string.exam_subtitle), false, true);
        repo = new StudyRepository(this);
        spDegree.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"Computer Science", "BBA"}));
        spSecond.setVisibility(View.GONE);
        spDegree.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                degree = pos == 1 ? "BBA" : "CS"; load();
            }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        load();
    }
    @Override protected void onResume() { super.onResume(); load(); }
    private void load() {
        final List<SimpleListAdapter.Item> items = new ArrayList<>();
        items.add(new SimpleListAdapter.Item("🎲", getString(R.string.exam_mixed_quiz),
                getString(R.string.exam_mixed_desc), "", "mixed"));
        items.add(new SimpleListAdapter.Item("⏱️", getString(R.string.exam_mock),
                getString(R.string.exam_mock_desc), "", "mock"));
        items.add(new SimpleListAdapter.Item("➕", getString(R.string.exam_add_question),
                getString(R.string.exam_add_desc), "", "add"));
        items.add(new SimpleListAdapter.Item("🃏", getString(R.string.title_flashcards),
                getString(R.string.exam_flashcards_desc), "", "flashcards"));
        SimpleListAdapter adapter = new SimpleListAdapter(item -> {
            String id = (String) item.payload;
            Intent i;
            switch (id) {
                case "mixed": i = quizIntent(null, 10, 0); break;
                case "mock": i = quizIntent(null, 20, 20); break;
                case "add": i = new Intent(this, AddQuestionActivity.class); i.putExtra("degree", degree); break;
                case "flashcards": i = new Intent(this, FlashcardsActivity.class); break;
                case "history": return;
                default: i = quizIntent(id, 10, 0);
            }
            startActivity(i); UiAnimations.transition(this);
        });
        recycler.setAdapter(adapter);
        repo.loadSubjectsWithQuestions(degree, new BaseRepository.Callback<List<String>>() {
            public void onSuccess(List<String> subjects) {
                for (String s : subjects)
                    items.add(new SimpleListAdapter.Item("📖", s, getString(R.string.exam_subject_desc), "", s));
                adapter.setItems(items);
                repo.loadAttemptHistory(userEmail, new BaseRepository.Callback<List<String>>() {
                    public void onSuccess(List<String> history) {
                        if (!history.isEmpty()) {
                            items.add(new SimpleListAdapter.Item("🏆", getString(R.string.exam_history),
                                    String.join("\n\n", history), "", "history"));
                            adapter.setItems(items);
                        }
                        UiAnimations.runListAnimation(recycler);
                    }
                    public void onError(String m) {}
                });
            }
            public void onError(String m) { adapter.setItems(items); }
        });
    }
    private Intent quizIntent(String subject, int count, int minutes) {
        Intent i = new Intent(this, QuizActivity.class);
        i.putExtra("degree", degree); i.putExtra("subject", subject);
        i.putExtra("count", count); i.putExtra("minutes", minutes);
        return i;
    }
}
