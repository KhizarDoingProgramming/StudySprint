package com.example.studysprint;
import android.os.Bundle; import android.widget.EditText; import android.widget.LinearLayout;
import android.widget.TextView; import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity; import androidx.appcompat.widget.Toolbar;
import com.example.studysprint.data.model.QuizQuestion;
import com.example.studysprint.data.repository.BaseRepository;
import com.example.studysprint.data.repository.StudyRepository;
import java.util.ArrayList; import java.util.List;
/** Add a custom MCQ to your own question bank. */
public class AddQuestionActivity extends AppCompatActivity {
    private final List<EditText> fields = new ArrayList<>();
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_calculator);
        Toolbar toolbar = findViewById(R.id.toolbarCalc);
        toolbar.setTitle(R.string.exam_add_question);
        toolbar.setNavigationOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvCalcHint)).setText(R.string.add_question_hint);
        LinearLayout container = findViewById(R.id.fieldsContainer);
        String[] labels = {"Subject","Topic","Question","Option A","Option B","Option C","Option D",
                "Correct option (A/B/C/D)","Explanation (optional)"};
        for (String label : labels) {
            TextView tv = new TextView(this); tv.setText(label);
            tv.setTextColor(getResources().getColor(R.color.text_primary)); tv.setPadding(0,14,0,4);
            EditText et = new EditText(this);
            et.setBackgroundColor(getResources().getColor(R.color.surface)); et.setPadding(16,14,16,14);
            container.addView(tv); container.addView(et); fields.add(et);
        }
        android.widget.Button btn = findViewById(R.id.btnCalculate);
        btn.setText(R.string.btn_save_question);
        btn.setOnClickListener(v -> save());
    }
    private String val(int i) { return fields.get(i).getText().toString().trim(); }
    private void save() {
        QuizQuestion q = new QuizQuestion();
        q.degree = getIntent().getStringExtra("degree");
        if (q.degree == null) q.degree = "CS";
        q.subject = val(0); q.topic = val(1); q.question = val(2);
        q.options[0]=val(3); q.options[1]=val(4); q.options[2]=val(5); q.options[3]=val(6);
        String letter = val(7).toUpperCase();
        q.correctIndex = "ABCD".indexOf(letter.isEmpty() ? "A" : letter.substring(0,1));
        if (q.correctIndex < 0) { toast(getString(R.string.err_correct_option)); return; }
        if (q.subject.isEmpty()) { toast(getString(R.string.err_subject_required)); return; }
        q.explanation = val(8);
        new StudyRepository(this).addCustomQuestion(UserManager.getLoggedInUserEmail(this), q,
            new BaseRepository.Callback<QuizQuestion>() {
                public void onSuccess(QuizQuestion saved) { toast(getString(R.string.msg_question_saved)); finish(); }
                public void onError(String m) { toast(m); }
            });
    }
    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); }
}
