package com.example.studysprint;
import android.app.AlertDialog; import android.os.Bundle; import android.view.View;
import android.widget.EditText; import android.widget.LinearLayout;
import com.example.studysprint.data.repository.BaseRepository;
import com.example.studysprint.data.repository.CareerRepository;
import java.util.ArrayList; import java.util.List;
/** Internship + job application tracker. */
public class ApplicationTrackerActivity extends BaseListActivity {
    private CareerRepository repo;
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setupList(getString(R.string.career_tracker), getString(R.string.tracker_subtitle), false, false);
        repo = new CareerRepository(this);
        btnAction.setVisibility(View.VISIBLE);
        btnAction.setText(R.string.btn_add_application);
        btnAction.setOnClickListener(v -> showAddDialog());
        load();
    }
    private void load() {
        repo.loadApplications(userEmail, new BaseRepository.Callback<List<CareerRepository.ApplicationItem>>() {
            public void onSuccess(List<CareerRepository.ApplicationItem> list) {
                List<SimpleListAdapter.Item> items = new ArrayList<>();
                for (CareerRepository.ApplicationItem a : list)
                    items.add(new SimpleListAdapter.Item("📌", a.title,
                            a.company + (a.deadline.isEmpty() ? "" : " · " + a.deadline)
                                    + (a.notes.isEmpty() ? "" : "\n" + a.notes),
                            a.status, a));
                SimpleListAdapter adapter = new SimpleListAdapter(item -> showStatusDialog(
                        (CareerRepository.ApplicationItem) item.payload));
                recycler.setAdapter(adapter);
                adapter.setItems(items);
                showEmpty(getString(R.string.tracker_empty), items.isEmpty());
                UiAnimations.runListAnimation(recycler);
            }
            public void onError(String m) { showEmpty(m, true); }
        });
    }
    private void showStatusDialog(CareerRepository.ApplicationItem a) {
        String[] statuses = {"Saved","Applied","Interview","Offer","Rejected","Delete"};
        new AlertDialog.Builder(this).setTitle(a.title).setItems(statuses, (d, which) -> {
            if (which == statuses.length - 1) {
                repo.deleteApplication(userEmail, a.id, simpleCb());
            } else {
                repo.updateStatus(userEmail, a.id, statuses[which], simpleCb());
            }
        }).show();
    }
    private BaseRepository.Callback<Boolean> simpleCb() {
        return new BaseRepository.Callback<Boolean>() {
            public void onSuccess(Boolean b) { load(); }
            public void onError(String m) { toast(m); }
        };
    }
    private void showAddDialog() {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        EditText kind = field(box, "Kind (Internship / Job / Certification)");
        EditText title = field(box, "Role / title");
        EditText company = field(box, "Company / organisation");
        EditText deadline = field(box, "Deadline (optional)");
        EditText notes = field(box, "Notes (optional)");
        new AlertDialog.Builder(this).setTitle(R.string.btn_add_application).setView(box)
            .setPositiveButton(R.string.dialog_save, (d, w) -> {
                CareerRepository.ApplicationItem a = new CareerRepository.ApplicationItem();
                a.kind = kind.getText().toString(); a.title = title.getText().toString();
                a.company = company.getText().toString(); a.status = "Saved";
                a.deadline = deadline.getText().toString(); a.notes = notes.getText().toString();
                repo.addApplication(userEmail, a, new BaseRepository.Callback<CareerRepository.ApplicationItem>() {
                    public void onSuccess(CareerRepository.ApplicationItem saved) { load(); }
                    public void onError(String m) { toast(m); }
                });
            }).setNegativeButton(R.string.dialog_cancel, null).show();
    }
    private EditText field(LinearLayout box, String hint) {
        EditText et = new EditText(this); et.setHint(hint); box.addView(et); return et;
    }
}
