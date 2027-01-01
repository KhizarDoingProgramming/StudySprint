package com.example.studysprint;
import android.content.ClipData; import android.content.ClipboardManager; import android.content.Context;
import android.content.Intent; import android.content.SharedPreferences; import android.os.Bundle;
import android.widget.EditText; import android.widget.LinearLayout; import android.widget.TextView; import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity; import androidx.appcompat.widget.Toolbar;
import com.example.studysprint.data.model.AcademicProfile;
import com.example.studysprint.data.repository.AcademicRepository;
import com.example.studysprint.data.repository.BaseRepository;
import java.util.ArrayList; import java.util.List;
/** Simple CV builder: fields -> clean text CV you can copy/share. */
public class CvBuilderActivity extends AppCompatActivity {
    private final List<EditText> fields = new ArrayList<>();
    private TextView output; private String academicLine = "";
    private static final String[] LABELS = {"Full name","Email","Phone","Target role",
        "Summary (2-3 lines)","Skills (comma separated)","Projects (one per line)",
        "Experience / internships","Education","Links (GitHub, LinkedIn, portfolio)"};
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_calculator);
        Toolbar toolbar = findViewById(R.id.toolbarCalc);
        toolbar.setTitle(R.string.career_cv);
        toolbar.setNavigationOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvCalcHint)).setText(R.string.cv_hint);
        output = findViewById(R.id.tvCalcResult);
        LinearLayout container = findViewById(R.id.fieldsContainer);
        SharedPreferences prefs = getSharedPreferences("cv_builder", MODE_PRIVATE);
        for (int i = 0; i < LABELS.length; i++) {
            TextView tv = new TextView(this); tv.setText(LABELS[i]);
            tv.setTextColor(getResources().getColor(R.color.text_primary)); tv.setPadding(0,14,0,4);
            EditText et = new EditText(this);
            et.setMinLines(1); et.setBackgroundColor(getResources().getColor(R.color.surface));
            et.setPadding(16,14,16,14);
            String prefill = prefs.getString("cv_" + i, "");
            if (prefill.isEmpty() && i == 0) prefill = UserManager.getLoggedInUserName(this);
            if (prefill.isEmpty() && i == 1) prefill = UserManager.getLoggedInUserEmail(this);
            et.setText(prefill);
            container.addView(tv); container.addView(et); fields.add(et);
        }
        new AcademicRepository(this).loadProfile(UserManager.getLoggedInUserEmail(this),
            new BaseRepository.Callback<AcademicProfile>() {
                public void onSuccess(AcademicProfile p) {
                    if (p != null) academicLine = p.getDegreeLabel() + ", Semester "
                            + p.getCurrentSemester() + " — " + p.getUniversity();
                }
                public void onError(String m) {}
            });
        android.widget.Button btn = findViewById(R.id.btnCalculate);
        btn.setText(R.string.btn_generate_cv);
        btn.setOnClickListener(v -> generate());
    }
    private String val(int i) { return fields.get(i).getText().toString().trim(); }
    private void generate() {
        SharedPreferences.Editor editor = getSharedPreferences("cv_builder", MODE_PRIVATE).edit();
        for (int i = 0; i < fields.size(); i++) editor.putString("cv_" + i, val(i));
        editor.apply();
        StringBuilder sb = new StringBuilder();
        sb.append(val(0).toUpperCase()).append("\n").append(val(3)).append("\n")
          .append(val(1)).append(" · ").append(val(2)).append("\n");
        if (!academicLine.isEmpty()) sb.append(academicLine).append("\n");
        section(sb, "SUMMARY", val(4));
        section(sb, "SKILLS", val(5));
        section(sb, "PROJECTS", val(6));
        section(sb, "EXPERIENCE", val(7));
        section(sb, "EDUCATION", val(8).isEmpty() ? academicLine : val(8));
        section(sb, "LINKS", val(9));
        String cv = sb.toString().trim();
        output.setText(cv);
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("CV", cv));
        Toast.makeText(this, R.string.msg_cv_copied, Toast.LENGTH_LONG).show();
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain"); share.putExtra(Intent.EXTRA_TEXT, cv);
        startActivity(Intent.createChooser(share, getString(R.string.career_cv)));
    }
    private void section(StringBuilder sb, String title, String body) {
        if (body == null || body.isEmpty()) return;
        sb.append("\n").append(title).append("\n").append(body).append("\n");
    }
}
