package com.example.studysprint;
import android.content.Intent; import android.os.Bundle;
import java.util.ArrayList; import java.util.List;
/** Phase 6: student toolkit hub (calculators + templates + checklists). */
public class ToolkitActivity extends BaseListActivity {
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setupList(getString(R.string.title_toolkit), getString(R.string.toolkit_subtitle), true, false);
        SimpleListAdapter adapter = new SimpleListAdapter(item -> {
            String id = (String) item.payload;
            Intent i;
            if (id.startsWith("checklist:")) {
                i = new Intent(this, ChecklistActivity.class);
                i.putExtra("checklist", id.substring(10)); i.putExtra("title", item.title);
            } else if (id.startsWith("template:")) {
                i = new Intent(this, TemplateActivity.class);
                i.putExtra("template", id.substring(9)); i.putExtra("title", item.title);
            } else if (id.equals("timer")) {
                i = new Intent(this, SprintTimerActivity.class);
            } else {
                i = new Intent(this, CalculatorActivity.class);
                i.putExtra("tool", id); i.putExtra("title", item.title);
            }
            startActivity(i); UiAnimations.transition(this);
        });
        recycler.setAdapter(adapter);
        List<SimpleListAdapter.Item> all = buildItems();
        adapter.setItems(all);
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){
                List<SimpleListAdapter.Item> f=new ArrayList<>();
                for (SimpleListAdapter.Item it: all)
                    if (it.title.toLowerCase().contains(s.toString().toLowerCase())) f.add(it);
                adapter.setItems(f);
            }
            public void afterTextChanged(android.text.Editable s){}
        });
        UiAnimations.runListAnimation(recycler);
    }
    private List<SimpleListAdapter.Item> buildItems() {
        List<SimpleListAdapter.Item> l = new ArrayList<>();
        l.add(item("🎯","GPA Calculator","Grade points + credit hours","gpa"));
        l.add(item("📈","CGPA Calculator","Combine previous CGPA with this semester","cgpa"));
        l.add(item("✅","Attendance Calculator","Percentage + classes needed for a target","attendance"));
        l.add(item("💯","Percentage Calculator","Part of a whole","percentage"));
        l.add(item("⏱️","Pomodoro Sprint Timer","25-minute focus sessions","timer"));
        l.add(item("🔁","Unit Converter","Length, mass, data, temperature","units"));
        l.add(item("📊","Financial Ratios","Current ratio, debt/equity, ROE","ratios"));
        l.add(item("⚖️","Break-even Analysis","Units needed to cover costs","breakeven"));
        l.add(item("💰","Profit Margin & Markup","Margin and markup percentages","margin"));
        l.add(item("🏦","Interest Calculator","Simple + compound interest","interest"));
        l.add(item("🕰️","Present / Future Value","Time value of money","pvfv"));
        l.add(item("🧮","Business Statistics","Mean, median, standard deviation","stats"));
        l.add(item("📣","Marketing KPIs","CTR, CPC, ROI, conversion rate","kpi"));
        l.add(item("🧠","DSA Topic Checklist","Track data structures & algorithms topics","checklist:dsa"));
        l.add(item("💻","Code Snippet Library","Everyday snippets to copy and learn from","template:snippets"));
        l.add(item("💡","Project Idea Library","CS + BBA project ideas by level","template:projects"));
        l.add(item("🗺️","Programming Roadmaps","What to learn, in what order","template:roadmaps"));
        l.add(item("🧩","SWOT Analysis Template","Fill, save and share your SWOT","template:swot"));
        l.add(item("🎨","Business Model Canvas","Nine blocks, saved on your device","template:bmc"));
        l.add(item("📝","Citation Generator","APA-style reference from fields","template:citation"));
        l.add(item("🗓️","Assignment Planner","Plan backwards from a deadline","template:assignment"));
        l.add(item("🎤","Presentation Planner","Structure slides and timing","template:presentation"));
        l.add(item("⏳","Exam Countdown","Days left and a revision split","template:countdown"));
        l.add(item("📅","Study Timetable Generator","Weekly plan from your subjects","template:timetable"));
        return l;
    }
    private SimpleListAdapter.Item item(String e,String t,String d,String id){
        return new SimpleListAdapter.Item(e,t,d,"",id);
    }
}
