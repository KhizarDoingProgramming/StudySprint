package com.example.studysprint;
import android.content.Intent; import android.os.Bundle; import android.view.View;
import android.widget.AdapterView; import android.widget.ArrayAdapter;
import com.example.studysprint.data.CareerRoadmaps;
import java.util.ArrayList; import java.util.List;
/** Phase 8: career roadmaps + trackers + CV/checklists. */
public class CareerActivity extends BaseListActivity {
    private String degree = "CS";
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setupList(getString(R.string.title_career), getString(R.string.career_subtitle), false, true);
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
    private void load() {
        List<SimpleListAdapter.Item> items = new ArrayList<>();
        items.add(new SimpleListAdapter.Item("🧭", getString(R.string.career_tracker),
                getString(R.string.career_tracker_desc), "", "tracker"));
        items.add(new SimpleListAdapter.Item("📄", getString(R.string.career_cv),
                getString(R.string.career_cv_desc), "", "cv"));
        items.add(new SimpleListAdapter.Item("💼", getString(R.string.career_linkedin),
                getString(R.string.career_checklist_desc), "", "linkedin"));
        items.add(new SimpleListAdapter.Item("🌐", getString(R.string.career_portfolio),
                getString(R.string.career_checklist_desc), "", "portfolio"));
        items.add(new SimpleListAdapter.Item("🎤", getString(R.string.career_interview),
                getString(R.string.career_checklist_desc), "", "interview"));
        for (CareerRoadmaps.Roadmap r : CareerRoadmaps.forDegree(degree))
            items.add(new SimpleListAdapter.Item("🛣️", r.title, r.skills, degree, r));
        SimpleListAdapter adapter = new SimpleListAdapter(item -> {
            Intent i;
            if (item.payload instanceof CareerRoadmaps.Roadmap) {
                CareerRoadmaps.Roadmap r = (CareerRoadmaps.Roadmap) item.payload;
                new android.app.AlertDialog.Builder(this).setTitle(r.title)
                    .setMessage("Skills\n" + r.skills + "\n\nCourses\n" + r.courses
                        + "\n\nProjects\n" + r.projects + "\n\nPortfolio\n" + r.portfolio
                        + "\n\nInterview prep\n" + r.interview + "\n\nTools\n" + r.tools
                        + "\n\nMilestones\n" + r.milestones)
                    .setPositiveButton(R.string.btn_close, null).show();
                return;
            }
            switch ((String) item.payload) {
                case "tracker": i = new Intent(this, ApplicationTrackerActivity.class); break;
                case "cv": i = new Intent(this, CvBuilderActivity.class); break;
                default: i = new Intent(this, ChecklistActivity.class);
                    i.putExtra("checklist", (String) item.payload); i.putExtra("title", item.title);
            }
            startActivity(i); UiAnimations.transition(this);
        });
        recycler.setAdapter(adapter);
        adapter.setItems(items);
        UiAnimations.runListAnimation(recycler);
    }
}
