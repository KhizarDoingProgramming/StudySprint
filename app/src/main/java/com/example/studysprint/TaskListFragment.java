package com.example.studysprint;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * One tab of the Task Planner. Loads tasks for a single status from the
 * SQLite data source and displays them with the custom {@link TaskAdapter}.
 * Long press opens a context menu, tap opens a popup menu.
 */
public class TaskListFragment extends Fragment {

    public interface TaskChangeListener {
        void onTasksChanged();
    }

    private static final String ARG_STATUS = "status";

    private String status;
    private StudySprintDbHelper dbHelper;
    private TaskAdapter adapter;
    private TextView tvEmpty;
    private TaskChangeListener changeListener;

    private TaskItem contextTask;
    private boolean contextMenuOwned;

    public static TaskListFragment newInstance(String status) {
        TaskListFragment fragment = new TaskListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_STATUS, status);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof TaskChangeListener) {
            changeListener = (TaskChangeListener) context;
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        changeListener = null;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        status = getArguments() != null
                ? getArguments().getString(ARG_STATUS, StudySprintDbHelper.STATUS_TODO)
                : StudySprintDbHelper.STATUS_TODO;
        dbHelper = StudySprintDbHelper.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_task_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvEmpty = view.findViewById(R.id.tvEmptyTasks);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new TaskAdapter();
        adapter.setOnTaskClickListener(new TaskAdapter.OnTaskClickListener() {
            @Override
            public void onTaskClick(View view, TaskItem task) {
                showTaskPopupMenu(view, task);
            }

            @Override
            public void onTaskLongClick(View view, TaskItem task) {
                contextTask = task;
                registerForContextMenu(view);
                requireActivity().openContextMenu(view);
            }
        });
        recyclerView.setAdapter(adapter);

        loadTasks();
    }

    private void loadTasks() {
        if (adapter == null) {
            return;
        }
        List<TaskItem> tasks = dbHelper.getTasksByStatus(status);
        adapter.setTasks(tasks);
        tvEmpty.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
    }

    public void refresh() {
        loadTasks();
    }

    private void notifyChanged() {
        loadTasks();
        if (changeListener != null) {
            changeListener.onTasksChanged();
        }
    }

    // ------------------------------------------------------------------
    // Context menu (long press on a task row)
    // ------------------------------------------------------------------

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (contextTask == null) {
            return;
        }
        contextMenuOwned = true;
        menu.setHeaderTitle(contextTask.getTitle());
        MenuInflater inflater = requireActivity().getMenuInflater();
        inflater.inflate(R.menu.menu_task_context, menu);
        MenuItem markDone = menu.findItem(R.id.action_mark_done);
        if (StudySprintDbHelper.STATUS_DONE.equals(contextTask.getStatus())) {
            markDone.setTitle(R.string.ctx_mark_todo);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (!contextMenuOwned || contextTask == null) {
            return false;
        }
        final TaskItem task = contextTask;
        contextMenuOwned = false;

        int itemId = item.getItemId();
        if (itemId == R.id.action_edit_task) {
            showEditDialog(task);
            return true;
        } else if (itemId == R.id.action_mark_done) {
            String next = StudySprintDbHelper.STATUS_DONE.equals(task.getStatus())
                    ? StudySprintDbHelper.STATUS_TODO
                    : StudySprintDbHelper.STATUS_DONE;
            dbHelper.updateTaskStatus(task.getId(), next);
            Toast.makeText(requireContext(), R.string.msg_status_updated, Toast.LENGTH_SHORT).show();
            notifyChanged();
            return true;
        } else if (itemId == R.id.action_delete_task) {
            confirmDelete(task);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Popup menu (tap on a task row)
    // ------------------------------------------------------------------

    private void showTaskPopupMenu(View anchor, final TaskItem task) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_task_popup, popup.getMenu());

        MenuItem moveItem = popup.getMenu().findItem(R.id.action_move_next);
        String nextStatus = nextStatus(task.getStatus());
        if (StudySprintDbHelper.STATUS_DOING.equals(nextStatus)) {
            moveItem.setTitle(R.string.popup_move_doing);
        } else if (StudySprintDbHelper.STATUS_DONE.equals(nextStatus)) {
            moveItem.setTitle(R.string.popup_move_done);
        } else {
            moveItem.setTitle(R.string.popup_move_todo);
        }

        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.action_view_details) {
                    showDetailsDialog(task);
                    return true;
                } else if (itemId == R.id.action_move_next) {
                    dbHelper.updateTaskStatus(task.getId(), nextStatus(task.getStatus()));
                    Toast.makeText(requireContext(), R.string.msg_status_updated, Toast.LENGTH_SHORT).show();
                    notifyChanged();
                    return true;
                } else if (itemId == R.id.action_edit) {
                    showEditDialog(task);
                    return true;
                } else if (itemId == R.id.action_delete) {
                    confirmDelete(task);
                    return true;
                }
                return false;
            }
        });
        popup.show();
    }

    private String nextStatus(String current) {
        if (StudySprintDbHelper.STATUS_TODO.equals(current)) {
            return StudySprintDbHelper.STATUS_DOING;
        }
        if (StudySprintDbHelper.STATUS_DOING.equals(current)) {
            return StudySprintDbHelper.STATUS_DONE;
        }
        return StudySprintDbHelper.STATUS_TODO;
    }

    private String statusLabel(String current) {
        if (StudySprintDbHelper.STATUS_TODO.equals(current)) {
            return getString(R.string.tab_todo);
        }
        if (StudySprintDbHelper.STATUS_DOING.equals(current)) {
            return getString(R.string.tab_doing);
        }
        return getString(R.string.tab_done);
    }

    private void showDetailsDialog(TaskItem task) {
        String message = "Subject: " + task.getSubject()
                + "\nPriority: " + task.getPriority()
                + "\nStatus: " + statusLabel(task.getStatus())
                + "\nDue date: " + task.getDueDate();
        new AlertDialog.Builder(requireContext())
                .setTitle(task.getTitle())
                .setMessage(message)
                .setPositiveButton(R.string.btn_close, null)
                .show();
    }

    private void showEditDialog(TaskItem task) {
        if (requireActivity() instanceof TasksActivity) {
            ((TasksActivity) requireActivity()).showTaskDialog(task);
        }
    }

    private void confirmDelete(final TaskItem task) {
        new AlertDialog.Builder(requireContext())
                .setMessage(R.string.confirm_delete_task)
                .setPositiveButton(R.string.ctx_delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deleteTask(task.getId());
                        Toast.makeText(requireContext(), R.string.msg_task_deleted,
                                Toast.LENGTH_SHORT).show();
                        notifyChanged();
                    }
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }
}
