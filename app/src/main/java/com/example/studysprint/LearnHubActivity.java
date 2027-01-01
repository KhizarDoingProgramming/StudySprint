package com.example.studysprint;
import android.content.Intent; import android.os.Bundle;
import java.util.ArrayList; import java.util.List;
/** Phase 3-5 hub: library, teachers, Gate Smashers, videos, courses. */
public class LearnHubActivity extends BaseListActivity {
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setupList(getString(R.string.title_learn), getString(R.string.learn_subtitle), false, false);
        SimpleListAdapter adapter = new SimpleListAdapter(item -> {
            Intent i;
            switch ((String) item.payload) {
                case "library": i = new Intent(this, AcademicLibraryActivity.class); break;
                case "teachers": i = new Intent(this, TeacherDirectoryActivity.class); break;
                case "gate": i = resourceIntent(getString(R.string.title_gate_smashers), "CS", null, null, "Gate Smashers", "normal"); break;
                case "videos": i = resourceIntent(getString(R.string.title_videos), null, null, "Video", null, "normal"); break;
                case "courses": i = resourceIntent(getString(R.string.title_courses), null, null, "Course", null, "courses"); break;
                case "bookmarks": i = resourceIntent(getString(R.string.title_bookmarks), null, null, null, null, "bookmarks"); break;
                case "history": i = resourceIntent(getString(R.string.title_history), null, null, null, null, "history"); break;
                default: i = new Intent(this, GlobalSearchActivity.class);
            }
            open(i.getComponent() == null ? LearnHubActivity.class : LearnHubActivity.class, i);
        });
        recycler.setAdapter(adapter);
        List<SimpleListAdapter.Item> items = new ArrayList<>();
        items.add(new SimpleListAdapter.Item("📚", getString(R.string.title_library), getString(R.string.learn_library_desc), "", "library"));
        items.add(new SimpleListAdapter.Item("🎓", getString(R.string.title_teachers), getString(R.string.learn_teachers_desc), "", "teachers"));
        items.add(new SimpleListAdapter.Item("🚀", getString(R.string.title_gate_smashers), getString(R.string.learn_gate_desc), "CS", "gate"));
        items.add(new SimpleListAdapter.Item("▶️", getString(R.string.title_videos), getString(R.string.learn_videos_desc), "", "videos"));
        items.add(new SimpleListAdapter.Item("🆓", getString(R.string.title_courses), getString(R.string.learn_courses_desc), "", "courses"));
        items.add(new SimpleListAdapter.Item("🔖", getString(R.string.title_bookmarks), getString(R.string.learn_bookmarks_desc), "", "bookmarks"));
        items.add(new SimpleListAdapter.Item("🕘", getString(R.string.title_history), getString(R.string.learn_history_desc), "", "history"));
        items.add(new SimpleListAdapter.Item("🔍", getString(R.string.title_global_search), getString(R.string.learn_search_desc), "", "search"));
        adapter.setItems(items);
        UiAnimations.runListAnimation(recycler);
    }
    private Intent resourceIntent(String title, String degree, String subject, String type, String provider, String mode) {
        Intent i = new Intent(this, ResourceListActivity.class);
        i.putExtra("title", title); i.putExtra("degree", degree); i.putExtra("subject", subject);
        i.putExtra("type", type); i.putExtra("provider", provider); i.putExtra("mode", mode);
        return i;
    }
}
