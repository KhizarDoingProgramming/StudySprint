package com.example.studysprint;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

/**
 * Task Planner screen: options menu, TabLayout + ViewPager2 navigation over
 * three task lists backed by the SQLite data source, add/edit dialog and a FAB.
 */
public class TasksActivity extends AppCompatActivity implements TaskListFragment.TaskChangeListener {

    private StudySprintDbHelper dbHelper;
    private final List<TaskListFragment> attachedFragments = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        dbHelper = StudySprintDbHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ViewPager2 viewPager = findViewById(R.id.viewPagerTasks);
        viewPager.setAdapter(new TaskPagerAdapter(this));
        viewPager.setOffscreenPageLimit(2);

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        new TabLayoutMediator(tabLayout, viewPager,
                new TabLayoutMediator.TabConfigurationStrategy() {
                    @Override
                    public void onConfigureTab(@androidx.annotation.NonNull TabLayout.Tab tab, int position) {
                        if (position == 0) {
                            tab.setText(R.string.tab_todo);
                        } else if (position == 1) {
                            tab.setText(R.string.tab_doing);
                        } else {
                            tab.setText(R.string.tab_done);
                        }
                    }
                }).attach();

        FloatingActionButton fab = findViewById(R.id.fabAddTask);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTaskDialog(null);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        attachedFragments.clear();
    }

    // ------------------------------------------------------------------
    // Options menu
    // ------------------------------------------------------------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_tasks, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_add_task) {
            showTaskDialog(null);
            return true;
        } else if (itemId == R.id.action_refresh) {
            onTasksChanged();
            Toast.makeText(this, R.string.msg_data_refreshed, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ------------------------------------------------------------------
    // Task fragments register here so status changes refresh every tab
    // ------------------------------------------------------------------

    @Override
    public void onAttachFragment(androidx.fragment.app.Fragment fragment) {
        super.onAttachFragment(fragment);
        if (fragment instanceof TaskListFragment && !attachedFragments.contains(fragment)) {
            attachedFragments.add((TaskListFragment) fragment);
        }
    }

    @Override
    public void onTasksChanged() {
        for (TaskListFragment fragment : attachedFragments) {
            fragment.refresh();
        }
    }

    // ------------------------------------------------------------------
    // Add / edit task dialog (shared by FAB, options menu and context menu)
    // ------------------------------------------------------------------

    public void showTaskDialog(@Nullable final TaskItem existing) {
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null);
        final TextView etTitle = form.findViewById(R.id.etTaskTitle);
        final TextView etSubject = form.findViewById(R.id.etTaskSubject);
        final TextView etDue = form.findViewById(R.id.etTaskDue);
        final Spinner spinner = form.findViewById(R.id.spinnerPriority);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                this, R.array.priority_options, android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);

        if (existing != null) {
            etTitle.setText(existing.getTitle());
            etSubject.setText(existing.getSubject());
            etDue.setText(existing.getDueDate());
            int position = spinnerAdapter.getPosition(existing.getPriority());
            if (position >= 0) {
                spinner.setSelection(position);
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? R.string.dialog_add_task : R.string.dialog_edit_task)
                .setView(form)
                .setPositiveButton(existing == null ? R.string.btn_add_task : R.string.btn_save_task, null)
                .setNegativeButton(R.string.dialog_cancel, null)
                .create();

        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                ((AlertDialog) d).getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String title = etTitle.getText().toString().trim();
                                String subject = etSubject.getText().toString().trim();
                                String due = etDue.getText().toString().trim();
                                String priority = spinner.getSelectedItem().toString();

                                if (title.isEmpty()) {
                                    etTitle.setError(getString(R.string.err_task_title));
                                    etTitle.requestFocus();
                                    return;
                                }
                                if (subject.isEmpty()) {
                                    etSubject.setError(getString(R.string.err_task_subject));
                                    etSubject.requestFocus();
                                    return;
                                }
                                if (due.isEmpty()) {
                                    due = "No deadline";
                                }

                                if (existing == null) {
                                    dbHelper.insertTask(title, subject, priority,
                                            StudySprintDbHelper.STATUS_TODO, due);
                                    Toast.makeText(TasksActivity.this, R.string.msg_task_added,
                                            Toast.LENGTH_SHORT).show();
                                } else {
                                    dbHelper.updateTask(existing.getId(), title, subject,
                                            priority, due);
                                    Toast.makeText(TasksActivity.this, R.string.msg_task_updated,
                                            Toast.LENGTH_SHORT).show();
                                }
                                d.dismiss();
                                onTasksChanged();
                            }
                        });
            }
        });

        dialog.show();
    }
}
