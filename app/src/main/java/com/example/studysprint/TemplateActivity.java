package com.example.studysprint;
import android.content.ClipData; import android.content.ClipboardManager; import android.content.Context;
import android.content.Intent; import android.content.SharedPreferences; import android.os.Bundle;
import android.widget.EditText; import android.widget.LinearLayout; import android.widget.TextView; import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity; import androidx.appcompat.widget.Toolbar;
import java.util.ArrayList; import java.util.List;
/** Fill-and-save templates + reference content for the toolkit. */
public class TemplateActivity extends AppCompatActivity {
    private String template; private final List<EditText> fields = new ArrayList<>();
    private TextView output;
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_calculator);
        template = getIntent().getStringExtra("template");
        Toolbar toolbar = findViewById(R.id.toolbarCalc);
        toolbar.setTitle(getIntent().getStringExtra("title"));
        toolbar.setNavigationOnClickListener(v -> finish());
        output = findViewById(R.id.tvCalcResult);
        ((TextView) findViewById(R.id.tvCalcHint)).setText(hint());
        LinearLayout container = findViewById(R.id.fieldsContainer);
        SharedPreferences prefs = getSharedPreferences("templates", MODE_PRIVATE);
        String[] labels = labels();
        for (int i = 0; i < labels.length; i++) {
            TextView tv = new TextView(this); tv.setText(labels[i]);
            tv.setTextColor(getResources().getColor(R.color.text_primary)); tv.setPadding(0,14,0,4);
            EditText et = new EditText(this);
            et.setMinLines(2); et.setBackgroundColor(getResources().getColor(R.color.surface));
            et.setPadding(16,14,16,14);
            et.setText(prefs.getString(template + "_" + i, ""));
            container.addView(tv); container.addView(et); fields.add(et);
        }
        android.widget.Button btn = findViewById(R.id.btnCalculate);
        btn.setText(labels.length == 0 ? R.string.btn_copy : R.string.btn_generate_save);
        btn.setOnClickListener(v -> generate());
        if (labels.length == 0) output.setText(referenceContent());
    }
    private String hint() {
        switch (template) {
            case "swot": return "Be honest and specific. Saved on this device.";
            case "bmc": return "Nine building blocks of a business model. Saved on this device.";
            case "citation": return "Generates an APA-style reference. Always check your university's style guide.";
            case "countdown": return "Enter your exam date as yyyy-MM-dd.";
            case "timetable": return "One subject per line; hours you can study per day.";
            default: return "Reference content you can copy and adapt.";
        }
    }
    private String[] labels() {
        switch (template) {
            case "swot": return new String[]{"Strengths","Weaknesses","Opportunities","Threats"};
            case "bmc": return new String[]{"Customer Segments","Value Propositions","Channels","Customer Relationships",
                    "Revenue Streams","Key Resources","Key Activities","Key Partners","Cost Structure"};
            case "citation": return new String[]{"Author (Last, First)","Year","Title","Source / Publisher / Journal","URL or DOI (optional)"};
            case "assignment": return new String[]{"Assignment title","Deadline (yyyy-MM-dd)","What exactly is required?"};
            case "presentation": return new String[]{"Topic","Total minutes","Audience"};
            case "countdown": return new String[]{"Exam name","Exam date (yyyy-MM-dd)","Topics to revise (one per line)"};
            case "timetable": return new String[]{"Subjects (one per line)","Study hours per day","Days per week (1-7)"};
            default: return new String[0];
        }
    }
    private void generate() {
        if (fields.isEmpty()) { copy(output.getText().toString()); return; }
        SharedPreferences.Editor editor = getSharedPreferences("templates", MODE_PRIVATE).edit();
        for (int i = 0; i < fields.size(); i++)
            editor.putString(template + "_" + i, fields.get(i).getText().toString());
        editor.apply();
        StringBuilder sb = new StringBuilder();
        String[] labels = labels();
        switch (template) {
            case "citation":
                sb.append(val(0)).append(" (").append(val(1)).append("). ")
                  .append(val(2)).append(". ").append(val(3)).append(".");
                if (!val(4).isEmpty()) sb.append(" ").append(val(4));
                break;
            case "countdown": {
                long days = daysUntil(val(1));
                sb.append(val(0)).append(": ").append(days).append(" day(s) left.\n");
                String[] topics = val(2).split("\n");
                if (days > 0 && topics.length > 0)
                    sb.append("Revise about ").append(Math.max(1, (int)Math.ceil((double)topics.length/days)))
                      .append(" topic(s) per day to finish on time.");
                break; }
            case "assignment": {
                long days = daysUntil(val(1));
                sb.append(val(0)).append(" — ").append(days).append(" day(s) left.\n\n")
                  .append("Plan:\n• Today: read the brief, outline, gather sources\n")
                  .append("• Middle: draft the main body / build the core\n")
                  .append("• 2 days before: review against requirements: ").append(val(2)).append("\n")
                  .append("• Day before: proofread, format, submit early");
                break; }
            case "presentation": {
                int mins = parseInt(val(1), 10);
                sb.append(val(0)).append(" for ").append(val(2)).append(" (").append(mins).append(" min)\n\n")
                  .append("• Hook + agenda: ").append(Math.max(1, mins/10)).append(" min\n")
                  .append("• Main points (3 max): ").append(Math.max(1, mins*6/10)).append(" min\n")
                  .append("• Example/demo: ").append(Math.max(1, mins*2/10)).append(" min\n")
                  .append("• Summary + questions: ").append(Math.max(1, mins/10)).append(" min\n")
                  .append("Rule: one idea per slide, rehearse out loud twice.");
                break; }
            case "timetable": {
                String[] subjects = val(0).split("\n");
                double hours = parseDouble(val(1), 3); int days = parseInt(val(2), 6);
                String[] dayNames = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};
                sb.append("Weekly plan (").append(hours).append("h/day):\n");
                for (int d = 0; d < Math.min(days,7); d++) {
                    sb.append(dayNames[d]).append(": ");
                    for (int sIdx = 0; sIdx < subjects.length; sIdx++) {
                        if ((sIdx + d) % 2 == 0) sb.append(subjects[sIdx].trim()).append("  ");
                    }
                    sb.append("\n");
                }
                sb.append("Rotate subjects, keep one lighter day, revise with flashcards daily.");
                break; }
            default:
                for (int i = 0; i < labels.length; i++)
                    sb.append(labels[i]).append(":\n").append(val(i)).append("\n\n");
        }
        output.setText(sb.toString().trim());
        copy(sb.toString().trim());
    }
    private String val(int i) { return fields.get(i).getText().toString().trim(); }
    private int parseInt(String s, int fallback) { try { return Integer.parseInt(s); } catch (Exception e) { return fallback; } }
    private double parseDouble(String s, double fallback) { try { return Double.parseDouble(s); } catch (Exception e) { return fallback; } }
    private long daysUntil(String date) {
        try {
            java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
            long diff = fmt.parse(date).getTime() - System.currentTimeMillis();
            return Math.max(0, (long) Math.ceil(diff / 86400000.0));
        } catch (Exception e) { return 0; }
    }
    private void copy(String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("StudySprint", text));
        Toast.makeText(this, R.string.msg_copied, Toast.LENGTH_SHORT).show();
    }
    private String referenceContent() {
        switch (template) {
            case "snippets": return
                "Binary search (Java)\nint lo=0, hi=a.length-1;\nwhile(lo<=hi){int mid=(lo+hi)/2;\n if(a[mid]==x) return mid;\n if(a[mid]<x) lo=mid+1; else hi=mid-1;}\n\n"
              + "SQL join\nSELECT s.name, c.title FROM students s\nJOIN enrollments e ON e.student_id=s.id\nJOIN courses c ON c.id=e.course_id;\n\n"
              + "Git daily flow\ngit status · git add . · git commit -m \"...\" · git push\n\n"
              + "REST status codes\n200 OK · 201 Created · 400 Bad Request · 401 Unauthorized · 404 Not Found · 500 Server Error";
            case "projects": return
                "CS ideas\n• Beginner: to-do app with SQLite, unit converter, quiz app\n"
              + "• Intermediate: REST API + auth, chat app, expense tracker with charts\n"
              + "• Advanced: AI study assistant, real-time collaboration, recommendation system\n\n"
              + "BBA ideas\n• Market research survey + analysis report\n• Business plan with financial projections\n"
              + "• Social media campaign with measured results\n• Process improvement proposal for a local shop";
            case "roadmaps": return
                "Web development\nHTML/CSS → JavaScript → Git → React → Node + SQL → deploy\n\n"
              + "Android\nJava → Android Studio basics → RecyclerView/SQLite → REST APIs → publish\n\n"
              + "Data / AI\nPython → statistics → pandas → ML basics → projects → portfolio\n\n"
              + "Business analytics\nExcel → statistics → SQL → dashboards → case studies";
            default: return "";
        }
    }
}
