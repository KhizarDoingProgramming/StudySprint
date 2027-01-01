package com.example.studysprint;
import android.content.Intent; import android.net.Uri; import android.os.Bundle; import android.view.View;
import android.widget.AdapterView; import android.widget.ArrayAdapter;
import com.example.studysprint.data.model.Teacher;
import com.example.studysprint.data.repository.BaseRepository;
import com.example.studysprint.data.repository.LibraryRepository;
import java.util.ArrayList; import java.util.List;
/** Phase 4: verified teacher/channel directory. No affiliation claims. */
public class TeacherDirectoryActivity extends BaseListActivity {
    private LibraryRepository repo; private SimpleListAdapter adapter;
    private String degree = "ALL", query = "";
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setupList(getString(R.string.title_teachers), getString(R.string.teachers_subtitle), true, true);
        repo = new LibraryRepository(this);
        adapter = new SimpleListAdapter(item -> {
            Teacher t = (Teacher) item.payload;
            String[] options = {getString(R.string.btn_open_channel), getString(R.string.btn_view_resources)};
            new android.app.AlertDialog.Builder(this).setTitle(t.name)
                .setMessage(t.subjects + "\n" + t.language + " · " + t.level + "\n" + t.style
                        + "\n\n" + getString(R.string.teacher_no_affiliation))
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(t.url))); }
                        catch (Exception e) { toast(getString(R.string.msg_cannot_open_link)); }
                    } else {
                        Intent i = new Intent(this, ResourceListActivity.class);
                        i.putExtra("title", t.name); i.putExtra("provider", t.provider);
                        open(ResourceListActivity.class, i);
                    }
                }).show();
        });
        recycler.setAdapter(adapter);
        spDegree.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"All degrees", "Computer Science", "BBA"}));
        spSecond.setVisibility(View.GONE);
        spDegree.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                degree = pos == 1 ? "CS" : pos == 2 ? "BBA" : "ALL"; load();
            }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        load();
    }
    @Override protected void onSearchChanged(String q) { query = q; load(); }
    private void load() {
        showLoading(true);
        repo.loadTeachers(degree, query, new BaseRepository.Callback<List<Teacher>>() {
            public void onSuccess(List<Teacher> teachers) {
                showLoading(false);
                List<SimpleListAdapter.Item> items = new ArrayList<>();
                for (Teacher t : teachers) items.add(new SimpleListAdapter.Item("🎓", t.name,
                        t.subjects + "\n" + t.language + " · " + t.level, t.degree, t));
                adapter.setItems(items);
                showEmpty(getString(R.string.teachers_empty), items.isEmpty());
                UiAnimations.runListAnimation(recycler);
            }
            public void onError(String m) { showLoading(false); showEmpty(m, true); }
        });
    }
}
