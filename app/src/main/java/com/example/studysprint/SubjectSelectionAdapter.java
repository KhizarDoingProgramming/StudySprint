package com.example.studysprint;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studysprint.data.model.Subject;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;

/** Checkable subject rows for the academic profile screen. */
public class SubjectSelectionAdapter
        extends RecyclerView.Adapter<SubjectSelectionAdapter.ViewHolder> {

    public interface Listener {
        void onDeleteCustomSubject(Subject subject);
    }

    private final List<Subject> subjects = new ArrayList<>();
    private final Listener listener;

    public SubjectSelectionAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setSubjects(List<Subject> newSubjects) {
        subjects.clear();
        if (newSubjects != null) subjects.addAll(newSubjects);
        notifyDataSetChanged();
    }

    public List<Long> getSelectedSubjectIds() {
        List<Long> ids = new ArrayList<>();
        for (Subject subject : subjects) {
            if (subject.isSelected()) ids.add(subject.getId());
        }
        return ids;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject_selection, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final Subject subject = subjects.get(position);
        holder.tvName.setText(subject.getName());

        StringBuilder meta = new StringBuilder();
        if (!subject.getCode().isEmpty()) meta.append(subject.getCode()).append("  ·  ");
        meta.append(subject.isCustom()
                ? holder.itemView.getContext().getString(R.string.subject_custom)
                : holder.itemView.getContext().getString(R.string.subject_catalogue));
        holder.tvMeta.setText(meta.toString());

        holder.cbSelected.setOnCheckedChangeListener(null);
        holder.cbSelected.setChecked(subject.isSelected());
        holder.cbSelected.setOnCheckedChangeListener(
                (buttonView, isChecked) -> subject.setSelected(isChecked));
        holder.itemView.setOnClickListener(v -> {
            subject.setSelected(!subject.isSelected());
            holder.cbSelected.setChecked(subject.isSelected());
        });

        holder.btnDelete.setVisibility(subject.isCustom() ? View.VISIBLE : View.GONE);
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteCustomSubject(subject);
        });
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final MaterialCheckBox cbSelected;
        final TextView tvName;
        final TextView tvMeta;
        final MaterialButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cbSelected = itemView.findViewById(R.id.cbSubjectSelected);
            tvName = itemView.findViewById(R.id.tvSubjectName);
            tvMeta = itemView.findViewById(R.id.tvSubjectMeta);
            btnDelete = itemView.findViewById(R.id.btnDeleteSubject);
        }
    }
}
