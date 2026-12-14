package com.example.studysprint;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom BaseAdapter that binds {@link NoteItem} rows from the SQLite
 * data source onto the Study Notes GridView (item_note.xml).
 */
public class NoteAdapter extends BaseAdapter {

    private final Context context;
    private final List<NoteItem> notes = new ArrayList<>();
    private final LayoutInflater inflater;

    public NoteAdapter(Context context) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
    }

    public void setNotes(List<NoteItem> newNotes) {
        notes.clear();
        notes.addAll(newNotes);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return notes.size();
    }

    @Override
    public Object getItem(int position) {
        return notes.get(position);
    }

    @Override
    public long getItemId(int position) {
        return notes.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_note, parent, false);
            holder = new ViewHolder();
            holder.tvSubject = convertView.findViewById(R.id.tvNoteSubject);
            holder.tvTitle = convertView.findViewById(R.id.tvNoteTitle);
            holder.tvContent = convertView.findViewById(R.id.tvNoteContent);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        NoteItem note = notes.get(position);
        holder.tvSubject.setText(note.getSubject().toUpperCase());
        holder.tvTitle.setText(note.getTitle());
        holder.tvContent.setText(note.getContent());
        return convertView;
    }

    private static class ViewHolder {
        TextView tvSubject;
        TextView tvTitle;
        TextView tvContent;
    }
}
