package com.example.studysprint;
import android.content.SharedPreferences; import android.os.Bundle;
import java.util.ArrayList; import java.util.List;
/** Persisted checklists: DSA, LinkedIn, portfolio, interview prep. */
public class ChecklistActivity extends BaseListActivity {
    private String key; private SimpleListAdapter adapter; private List<String> items;
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        key = getIntent().getStringExtra("checklist");
        setupList(getIntent().getStringExtra("title"), getString(R.string.checklist_subtitle), false, false);
        items = itemsFor(key);
        adapter = new SimpleListAdapter(item -> {
            SharedPreferences prefs = getSharedPreferences("checklists", MODE_PRIVATE);
            String k = key + "_" + item.payload;
            prefs.edit().putBoolean(k, !prefs.getBoolean(k, false)).apply();
            render();
        });
        recycler.setAdapter(adapter);
        render();
    }
    private void render() {
        SharedPreferences prefs = getSharedPreferences("checklists", MODE_PRIVATE);
        List<SimpleListAdapter.Item> out = new ArrayList<>();
        int done = 0;
        for (int i = 0; i < items.size(); i++) {
            boolean checked = prefs.getBoolean(key + "_" + i, false);
            if (checked) done++;
            out.add(new SimpleListAdapter.Item(checked ? "✅" : "⬜", items.get(i), "", "", i));
        }
        adapter.setItems(out);
        tvSubtitle.setText(getString(R.string.checklist_progress, done, items.size()));
    }
    private List<String> itemsFor(String k) {
        List<String> l = new ArrayList<>();
        switch (k == null ? "" : k) {
            case "dsa":
                String[] dsa = {"Arrays & strings","Two pointers","Sliding window","Hash maps & sets",
                    "Stacks & queues","Linked lists","Binary search","Sorting algorithms","Recursion & backtracking",
                    "Trees & BST","Heaps / priority queues","Graphs: BFS & DFS","Dynamic programming basics",
                    "Greedy algorithms","Bit manipulation","Big-O analysis confidence"};
                for (String s : dsa) l.add(s); break;
            case "linkedin":
                String[] li = {"Professional photo","Headline with role + skills (not just 'student')",
                    "About section: degree, skills, projects, goal","Experience section updated",
                    "Projects with links","Skills added (top 3 pinned)","Education with semester/degree",
                    "Custom profile URL","Open-to-work / internship preferences set","One post about a project"};
                for (String s : li) l.add(s); break;
            case "portfolio":
                String[] pf = {"Live portfolio site","3+ projects with demos","GitHub READMEs with screenshots",
                    "CV PDF downloadable","Contact email visible","Skills section matches target role",
                    "No broken links","Mobile responsive","Project descriptions explain impact"};
                for (String s : pf) l.add(s); break;
            case "interview":
                String[] iv = {"60-second self introduction rehearsed","Explain your best project end-to-end",
                    "Core subject revision (DBMS/OS/CN or accounting/marketing)","DSA / case practice this week",
                    "Questions prepared for the interviewer","CV printed / PDF ready","Test camera, mic and internet",
                    "Know the company's product","Salary expectation researched"};
                for (String s : iv) l.add(s); break;
            default: l.add("No items");
        }
        return l;
    }
}
