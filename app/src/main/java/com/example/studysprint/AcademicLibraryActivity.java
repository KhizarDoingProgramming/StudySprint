package com.example.studysprint;
import android.content.Intent; import android.os.Bundle; import android.view.View;
import android.widget.AdapterView; import android.widget.ArrayAdapter;
import com.example.studysprint.data.model.AcademicProfile;
import com.example.studysprint.data.model.Subject;
import com.example.studysprint.data.repository.AcademicRepository;
import com.example.studysprint.data.repository.BaseRepository;
import java.util.ArrayList; import java.util.List;
/** Phase 3: Degree -> Semester -> Subject -> verified resources. */
public class AcademicLibraryActivity extends BaseListActivity {
    private AcademicRepository repo; private SimpleListAdapter adapter;
    private String degree = "CS"; private int semester = 1; private String query = "";
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setupList(getString(R.string.title_library), getString(R.string.library_subtitle), true, true);
        repo = new AcademicRepository(this);
        adapter = new SimpleListAdapter(item -> {
            Subject s = (Subject) item.payload;
            Intent i = new Intent(this, SubjectDetailActivity.class);
            i.putExtra("degree", s.getDegree()); i.putExtra("subject", s.getName());
            i.putExtra("semester", s.getSemester());
            open(SubjectDetailActivity.class, i);
        });
        recycler.setAdapter(adapter);
        spDegree.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"Computer Science", "BBA"}));
        List<String> sems = new ArrayList<>();
        for (int i = 1; i <= 8; i++) sems.add(getString(R.string.semester_label, i));
        spSecond.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sems));
        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                degree = spDegree.getSelectedItemPosition() == 1 ? "BBA" : "CS";
                semester = spSecond.getSelectedItemPosition() + 1;
                loadSubjects();
            }
            public void onNothingSelected(AdapterView<?> p) {}
        };
        spDegree.setOnItemSelectedListener(listener);
        spSecond.setOnItemSelectedListener(listener);
        // Default to the student's own profile when one exists.
        repo.loadProfile(userEmail, new BaseRepository.Callback<AcademicProfile>() {
            public void onSuccess(AcademicProfile profile) {
                if (profile != null) {
                    spDegree.setSelection("BBA".equals(profile.getDegree()) ? 1 : 0);
                    spSecond.setSelection(profile.getCurrentSemester() - 1);
                }
                loadSubjects();
            }
            public void onError(String m) { loadSubjects(); }
        });
    }
    @Override protected void onSearchChanged(String q) { query = q; loadSubjects(); }
    private void loadSubjects() {
        showLoading(true);
        repo.loadSubjects(userEmail, degree, semester, new BaseRepository.Callback<List<Subject>>() {
            public void onSuccess(List<Subject> subjects) {
                showLoading(false);
                List<SimpleListAdapter.Item> items = new ArrayList<>();
                for (Subject s : subjects) {
                    if (!query.isEmpty() && !s.getName().toLowerCase().contains(query.toLowerCase())) continue;
                    items.add(new SimpleListAdapter.Item(
                            s.isSelected() ? "⭐" : "📚", s.getName(),
                            (s.isCustom() ? getString(R.string.subject_custom) : getString(R.string.subject_catalogue))
                                    + " · " + getString(R.string.semester_label, s.getSemester()),
                            s.isSelected() ? getString(R.string.badge_my_subject) : "", s));
                }
                adapter.setItems(items);
                showEmpty(getString(R.string.library_empty), items.isEmpty());
                UiAnimations.runListAnimation(recycler);
            }
            public void onError(String m) { showLoading(false); showEmpty(m, true); }
        });
    }
}
