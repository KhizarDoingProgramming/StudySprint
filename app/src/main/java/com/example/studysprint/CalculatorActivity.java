package com.example.studysprint;
import android.os.Bundle; import android.text.InputType; import android.widget.EditText;
import android.widget.LinearLayout; import android.widget.TextView; import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity; import androidx.appcompat.widget.Toolbar;
import com.example.studysprint.data.Calculators;
import java.util.ArrayList; import java.util.List; import java.util.Locale;
/** One validated calculator screen driven by tool definitions. */
public class CalculatorActivity extends AppCompatActivity {
    private String tool; private final List<EditText> fields = new ArrayList<>();
    private TextView result;
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_calculator);
        tool = getIntent().getStringExtra("tool");
        Toolbar toolbar = findViewById(R.id.toolbarCalc);
        toolbar.setTitle(getIntent().getStringExtra("title"));
        toolbar.setNavigationOnClickListener(v -> finish());
        result = findViewById(R.id.tvCalcResult);
        ((TextView) findViewById(R.id.tvCalcHint)).setText(hintFor(tool));
        LinearLayout container = findViewById(R.id.fieldsContainer);
        for (String label : labelsFor(tool)) {
            TextView tv = new TextView(this); tv.setText(label);
            tv.setTextColor(getResources().getColor(R.color.text_primary));
            tv.setPadding(0, 14, 0, 4);
            EditText et = new EditText(this);
            et.setSingleLine(!label.contains("comma"));
            et.setInputType(InputType.TYPE_CLASS_TEXT);
            et.setBackgroundColor(getResources().getColor(R.color.surface));
            et.setPadding(16, 14, 16, 14);
            container.addView(tv); container.addView(et); fields.add(et);
        }
        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());
    }
    private String[] labelsFor(String t) {
        switch (t) {
            case "gpa": return new String[]{"Grade points (comma separated, e.g. 3.7, 4.0, 3.3)","Credit hours (comma separated, e.g. 3, 3, 2)"};
            case "cgpa": return new String[]{"Previous CGPA","Previous total credit hours","This semester GPA","This semester credit hours"};
            case "attendance": return new String[]{"Classes attended","Total classes held","Target attendance % (e.g. 75)"};
            case "percentage": return new String[]{"Part","Whole"};
            case "units": return new String[]{"Value","From unit (m, km, cm, mi, ft, kg, g, lb, MB, GB, C, F)","To unit"};
            case "ratios": return new String[]{"Current assets","Current liabilities","Total liabilities","Total equity","Net income"};
            case "breakeven": return new String[]{"Fixed costs","Price per unit","Variable cost per unit"};
            case "margin": return new String[]{"Revenue / selling price","Total costs / cost price"};
            case "interest": return new String[]{"Principal","Annual rate %","Years","Compounds per year (1 = yearly, 12 = monthly)"};
            case "pvfv": return new String[]{"Amount","Annual rate %","Years"};
            case "stats": return new String[]{"Values (comma separated)"};
            case "kpi": return new String[]{"Clicks","Impressions","Ad spend","Conversions","Visitors","Revenue gain","Campaign cost"};
            default: return new String[]{"Value"};
        }
    }
    private String hintFor(String t) {
        switch (t) {
            case "gpa": return "Weighted by credit hours. Grade points are on a 4.0 scale.";
            case "attendance": return "Also tells you how many upcoming classes you must attend to hit your target.";
            case "units": return "Units: m, km, cm, mm, mi, ft, in, kg, g, lb, KB, MB, GB, TB, C, F.";
            case "pvfv": return "Shows both present value and future value of the amount.";
            default: return "All inputs are validated; results show the formula outcome.";
        }
    }
    private double num(int i) {
        String s = fields.get(i).getText().toString().trim();
        if (s.isEmpty()) throw new IllegalArgumentException("Fill in every field.");
        try { return Double.parseDouble(s); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Not a number: " + s); }
    }
    private String fmt(double v) { return String.format(Locale.US, "%,.2f", v); }
    private void calculate() {
        try {
            String out;
            switch (tool) {
                case "gpa": out = "GPA = " + fmt(Calculators.gpa(
                        Calculators.parseNumbers(fields.get(0).getText().toString()),
                        Calculators.parseNumbers(fields.get(1).getText().toString()))); break;
                case "cgpa": out = "New CGPA = " + fmt(Calculators.cgpa(num(0), num(1), num(2), num(3))); break;
                case "attendance": {
                    double pct = Calculators.attendancePercent(num(0), num(1));
                    int need = Calculators.classesNeededForTarget(num(0), num(1), num(2));
                    out = "Attendance = " + fmt(pct) + "%\n" + (need == 0
                            ? "You are already at or above your target. 🎉"
                            : "Attend the next " + need + " class(es) in a row to reach " + fmt(num(2)) + "%.");
                    break; }
                case "percentage": out = fmt(Calculators.percentage(num(0), num(1))) + "%"; break;
                case "units": out = fmt(Calculators.convert(num(0),
                        fields.get(1).getText().toString().trim(),
                        fields.get(2).getText().toString().trim()))
                        + " " + fields.get(2).getText().toString().trim(); break;
                case "ratios": out = "Current ratio = " + fmt(Calculators.currentRatio(num(0), num(1)))
                        + "\nDebt-to-equity = " + fmt(Calculators.debtToEquity(num(2), num(3)))
                        + "\nReturn on equity = " + fmt(Calculators.returnOnEquity(num(4), num(3))) + "%"; break;
                case "breakeven": { double u = Calculators.breakEvenUnits(num(0), num(1), num(2));
                    out = "Break-even = " + fmt(u) + " units\nBreak-even revenue = " + fmt(u * num(1)); break; }
                case "margin": out = "Profit margin = " + fmt(Calculators.profitMargin(num(0), num(1)))
                        + "%\nMarkup on cost = " + fmt(Calculators.markup(num(1), num(0))) + "%"; break;
                case "interest": { double si = Calculators.simpleInterest(num(0), num(1), num(2));
                    double ca = Calculators.compoundAmount(num(0), num(1), num(2), (int) num(3));
                    out = "Simple interest = " + fmt(si) + " (total " + fmt(num(0) + si) + ")"
                        + "\nCompound amount = " + fmt(ca) + " (interest " + fmt(ca - num(0)) + ")"; break; }
                case "pvfv": out = "Present value = " + fmt(Calculators.presentValue(num(0), num(1), num(2)))
                        + "\nFuture value = " + fmt(Calculators.futureValue(num(0), num(1), num(2))); break;
                case "stats": { double[] v = Calculators.parseNumbers(fields.get(0).getText().toString());
                    out = "Count = " + v.length + "\nMean = " + fmt(Calculators.mean(v))
                        + "\nMedian = " + fmt(Calculators.median(v))
                        + "\nStd deviation (population) = " + fmt(Calculators.standardDeviation(v, false))
                        + (v.length > 1 ? "\nStd deviation (sample) = " + fmt(Calculators.standardDeviation(v, true)) : ""); break; }
                case "kpi": out = "CTR = " + fmt(Calculators.ctr(num(0), num(1))) + "%"
                        + "\nCPC = " + fmt(Calculators.cpc(num(2), num(0)))
                        + "\nConversion rate = " + fmt(Calculators.conversionRate(num(3), num(4))) + "%"
                        + "\nROI = " + fmt(Calculators.roi(num(5), num(6))) + "%"; break;
                default: out = "";
            }
            result.setText(out);
            new com.example.studysprint.data.repository.StudyRepository(this)
                    .logActivity(UserManager.getLoggedInUserEmail(this), "calculator_used");
        } catch (IllegalArgumentException e) {
            result.setText(e.getMessage());
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
