package com.example.studysprint;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom RecyclerView adapter that binds TaskItem rows from the SQLite
 * data source onto the task list layout (item_task.xml).
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskClickListener {
        void onTaskClick(View view, TaskItem task);

        void onTaskLongClick(View view, TaskItem task);
    }

    private final List<TaskItem> tasks = new ArrayList<>();
    private OnTaskClickListener listener;

    public void setOnTaskClickListener(OnTaskClickListener listener) {
        this.listener = listener;
    }

    public void setTasks(List<TaskItem> newTasks) {
        tasks.clear();
        tasks.addAll(newTasks);
        notifyDataSetChanged();
    }

    public TaskItem getTaskAt(int position) {
        if (position >= 0 && position < tasks.size()) {
            return tasks.get(position);
        }
        return null;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskItem task = tasks.get(position);
        holder.bind(task);
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvTitle;
        private final TextView tvSubject;
        private final TextView tvDue;
        private final TextView tvPriority;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvSubject = itemView.findViewById(R.id.tvTaskSubject);
            tvDue = itemView.findViewById(R.id.tvTaskDue);
            tvPriority = itemView.findViewById(R.id.tvTaskPriority);
        }

        void bind(final TaskItem task) {
            tvTitle.setText(task.getTitle());
            tvSubject.setText(task.getSubject());
            tvDue.setText("Due " + task.getDueDate());
            tvPriority.setText(task.getPriority());

            int priorityColor;
            switch (task.getPriority()) {
                case StudySprintDbHelper.PRIORITY_HIGH:
                    priorityColor = ContextCompat.getColor(itemView.getContext(), R.color.error);
                    break;
                case StudySprintDbHelper.PRIORITY_LOW:
                    priorityColor = ContextCompat.getColor(itemView.getContext(), R.color.success);
                    break;
                default:
                    priorityColor = ContextCompat.getColor(itemView.getContext(), R.color.secondary);
                    break;
            }
            tvPriority.setTextColor(priorityColor);

            boolean done = StudySprintDbHelper.STATUS_DONE.equals(task.getStatus());
            tvTitle.setPaintFlags(done
                    ? (tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG)
                    : (tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG));
            tvTitle.setAlpha(done ? 0.55f : 1f);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onTaskClick(v, task);
                    }
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    if (listener != null) {
                        listener.onTaskLongClick(v, task);
                        return true;
                    }
                    return false;
                }
            });
        }
    }
}
