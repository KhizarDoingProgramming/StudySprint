package com.example.studysprint;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;

/**
 * Study Notes screen: GridView fed by the custom {@link NoteAdapter},
 * which reads note rows from the internal SQLite data source.
 */
public class NotesActivity extends AppCompatActivity {

    private StudySprintDbHelper dbHelper;
    private NoteAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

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

        tvEmpty = findViewById(R.id.tvEmptyNotes);
        GridView gridView = findViewById(R.id.gridNotes);
        adapter = new NoteAdapter(this);
        gridView.setAdapter(adapter);

        gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                NoteItem note = (NoteItem) adapter.getItem(position);
                new AlertDialog.Builder(NotesActivity.this)
                        .setTitle(R.string.note_details_title)
                        .setMessage(note.getTitle() + "\n\n" + note.getSubject() + "\n\n"
                                + note.getContent())
                        .setPositiveButton(R.string.btn_close, null)
                        .show();
            }
        });

        gridView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                final NoteItem note = (NoteItem) adapter.getItem(position);
                new AlertDialog.Builder(NotesActivity.this)
                        .setTitle(note.getTitle())
                        .setItems(new String[]{getString(R.string.popup_delete)},
                                new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        dbHelper.deleteNote(note.getId());
                                        Toast.makeText(NotesActivity.this, R.string.msg_note_deleted,
                                                Toast.LENGTH_SHORT).show();
                                        loadNotes();
                                    }
                                })
                        .setNegativeButton(R.string.dialog_cancel, null)
                        .show();
                return true;
            }
        });

        findViewById(R.id.fabAddNote).setOnClickListener(v -> showAddNoteDialog());
        loadNotes();
    }

    // StudySprint 4.0: notes can finally be created in-app (insertNote was dead code).
    private void showAddNoteDialog() {
        android.widget.LinearLayout box = new android.widget.LinearLayout(this);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        final android.widget.EditText etTitle = new android.widget.EditText(this);
        etTitle.setHint(R.string.hint_task_title);
        final android.widget.EditText etSubject = new android.widget.EditText(this);
        etSubject.setHint(R.string.hint_task_subject);
        final android.widget.EditText etContent = new android.widget.EditText(this);
        etContent.setHint(R.string.hint_type_here);
        etContent.setMinLines(3);
        box.addView(etTitle); box.addView(etSubject); box.addView(etContent);
        new AlertDialog.Builder(this)
                .setTitle(R.string.action_add_note)
                .setView(box)
                .setPositiveButton(R.string.dialog_save, (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String subject = etSubject.getText().toString().trim();
                    String content = etContent.getText().toString().trim();
                    if (title.isEmpty() || content.isEmpty()) {
                        Toast.makeText(this, R.string.err_empty_field, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    dbHelper.insertNote(title, subject.isEmpty() ? "General" : subject, content);
                    Toast.makeText(this, R.string.msg_note_saved, Toast.LENGTH_SHORT).show();
                    loadNotes();
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    private void loadNotes() {
        List<NoteItem> notes = dbHelper.getAllNotes();
        adapter.setNotes(notes);
        tvEmpty.setVisibility(notes.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
