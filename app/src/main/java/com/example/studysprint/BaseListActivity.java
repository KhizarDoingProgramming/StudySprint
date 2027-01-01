package com.example.studysprint;
import android.os.Bundle; import android.text.Editable; import android.text.TextWatcher;
import android.view.View; import android.widget.EditText; import android.widget.ProgressBar;
import android.widget.Spinner; import android.widget.TextView; import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity; import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager; import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
/** Shared scaffold for 4.0 list screens: toolbar, search, filters, states. */
public abstract class BaseListActivity extends AppCompatActivity {
    protected RecyclerView recycler; protected TextView tvEmpty, tvSubtitle;
    protected ProgressBar progress; protected EditText etSearch;
    protected Spinner spDegree, spSecond; protected MaterialButton btnAction;
    protected String userEmail;
    protected void setupList(String title, String subtitle, boolean showSearch, boolean showFilters) {
        setContentView(R.layout.activity_simple_list);
        userEmail = UserManager.getLoggedInUserEmail(this);
        Toolbar toolbar = findViewById(R.id.toolbarSimple);
        toolbar.setTitle(title);
        toolbar.setNavigationOnClickListener(v -> finish());
        tvSubtitle = findViewById(R.id.tvSimpleSubtitle);
        tvSubtitle.setText(subtitle);
        tvSubtitle.setVisibility(subtitle == null || subtitle.isEmpty() ? View.GONE : View.VISIBLE);
        etSearch = findViewById(R.id.etSearch);
        findViewById(R.id.tilSearch).setVisibility(showSearch ? View.VISIBLE : View.GONE);
        findViewById(R.id.rowFilters).setVisibility(showFilters ? View.VISIBLE : View.GONE);
        spDegree = findViewById(R.id.spFilterDegree);
        spSecond = findViewById(R.id.spFilterSecond);
        recycler = findViewById(R.id.rvSimple);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        UiAnimations.applyListAnimation(recycler);
        tvEmpty = findViewById(R.id.tvSimpleEmpty);
        progress = findViewById(R.id.progressSimple);
        btnAction = findViewById(R.id.btnSimpleAction);
        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){ onSearchChanged(s.toString()); }
            public void afterTextChanged(Editable s){}
        });
    }
    protected void onSearchChanged(String query) {}
    protected void showLoading(boolean loading) { progress.setVisibility(loading ? View.VISIBLE : View.GONE); }
    protected void showEmpty(String message, boolean empty) {
        tvEmpty.setText(message); tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }
    protected void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_LONG).show(); }
    protected void open(Class<?> target, android.content.Intent intent) {
        startActivity(intent); UiAnimations.transition(this);
    }
}
