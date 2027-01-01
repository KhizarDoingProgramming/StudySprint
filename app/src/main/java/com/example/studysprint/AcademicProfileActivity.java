package com.example.studysprint;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studysprint.data.AcademicValidator;
import com.example.studysprint.data.CurriculumCatalogue;
import com.example.studysprint.data.model.AcademicProfile;
import com.example.studysprint.data.model.Subject;
import com.example.studysprint.data.repository.AcademicRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * StudySprint 4.0 Phase 2: academic profile onboarding / editing.
 *
 * <p>The student picks a degree (CS or BBA only), university, current
 * semester, academic year and study goals, then selects their subjects
 * from the built-in curriculum catalogue, adding custom subjects where
 * their university differs. All persistence goes through
 * {@link AcademicRepository}; this Activity never touches SQLite.
 */
public class AcademicProfileActivity extends AppCompatActivity
        implements SubjectSelectionAdapter.Listener {

    private AcademicRepository repository;
    private String userEmail;
    private AcademicProfile existingProfile;

    private RadioGroup rgDegree;
    private AutoCompleteTextView etUniversity;
    private Spinner spSemester;
    private TextInputEditText etAcademicYear;
    private TextInputEditText etStudyGoals;
    private TextView tvSubjectsHeader;
    private TextView tvSubjectsEmpty;
    private ProgressBar progressSubjects;
    private SubjectSelectionAdapter subjectAdapter;
    private MaterialButton btnSave;

    private boolean suppressSubjectReload;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_academic_profile);

        repository = new AcademicRepository(this);
        userEmail = UserManager.getLoggedInUserEmail(this);

        Toolbar toolbar = findViewById(R.id.toolbarAcademic);
        toolbar.setNavigationOnClickListener(v -> finish());

        rgDegree = findViewById(R.id.rgDegree);
        etUniversity = findViewById(R.id.etUniversity);
        spSemester = findViewById(R.id.spSemester);
        etAcademicYear = findViewById(R.id.etAcademicYear);
        etStudyGoals = findViewById(R.id.etStudyGoals);
        tvSubjectsHeader = findViewById(R.id.tvSubjectsHeader);
        tvSubjectsEmpty = findViewById(R.id.tvSubjectsEmpty);
        progressSubjects = findViewById(R.id.progressSubjects);
        btnSave = findViewById(R.id.btnSaveAcademicProfile);

        etUniversity.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line,
                CurriculumCatalogue.UNIVERSITY_SUGGESTIONS));

        List<String> semesterLabels = new ArrayList<>();
        for (int i = AcademicValidator.MIN_SEMESTER; i <= AcademicValidator.MAX_SEMESTER; i++) {
            semesterLabels.add(getString(R.string.semester_label, i));
        }
        ArrayAdapter<String> semesterAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, semesterLabels);
        semesterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSemester.setAdapter(semesterAdapter);

        RecyclerView rvSubjects = findViewById(R.id.rvSubjects);
        rvSubjects.setLayoutManager(new LinearLayoutManager(this));
        subjectAdapter = new SubjectSelectionAdapter(this);
        rvSubjects.setAdapter(subjectAdapter);

        // Defaults for a first-run student; replaced below if a profile exists.
        suppressSubjectReload = true;
        rgDegree.check(R.id.rbDegreeCs);
        spSemester.setSelection(0);
        int year = Calendar.getInstance().get(Calendar.YEAR);
        etAcademicYear.setText(year + "-" + String.valueOf(year + 1).substring(2));
        suppressSubjectReload = false;

        rgDegree.setOnCheckedChangeListener((group, checkedId) -> {
            if (!suppressSubjectReload) reloadSubjects();
        });
        spSemester.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!suppressSubjectReload) reloadSubjects();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        findViewById(R.id.btnAddCustomSubject).setOnClickListener(v -> showAddCustomSubjectDialog());
        btnSave.setOnClickListener(v -> saveProfile());

        loadExistingProfile();
    }

    private String selectedDegree() {
        return rgDegree.getCheckedRadioButtonId() == R.id.rbDegreeBba
                ? AcademicProfile.DEGREE_BBA : AcademicProfile.DEGREE_CS;
    }

    private int selectedSemester() {
        return spSemester.getSelectedItemPosition() + 1;
    }

    private void loadExistingProfile() {
        progressSubjects.setVisibility(View.VISIBLE);
        repository.loadProfile(userEmail, new com.example.studysprint.data.repository.BaseRepository.Callback<AcademicProfile>() {
            @Override
            public void onSuccess(AcademicProfile profile) {
                existingProfile = profile;
                if (profile != null) {
                    suppressSubjectReload = true;
                    rgDegree.check(AcademicProfile.DEGREE_BBA.equals(profile.getDegree())
                            ? R.id.rbDegreeBba : R.id.rbDegreeCs);
                    etUniversity.setText(profile.getUniversity());
                    spSemester.setSelection(profile.getCurrentSemester() - 1);
                    etAcademicYear.setText(profile.getAcademicYear());
                    etStudyGoals.setText(profile.getStudyGoals());
                    suppressSubjectReload = false;
                }
                reloadSubjects();
            }

            @Override
            public void onError(String message) {
                progressSubjects.setVisibility(View.GONE);
                toast(message);
                reloadSubjects();
            }
        });
    }

    private void reloadSubjects() {
        final String degree = selectedDegree();
        final int semester = selectedSemester();
        tvSubjectsHeader.setText(getString(R.string.label_subjects_for,
                AcademicProfile.DEGREE_BBA.equals(degree)
                        ? getString(R.string.degree_bba) : getString(R.string.degree_cs),
                semester));
        progressSubjects.setVisibility(View.VISIBLE);
        tvSubjectsEmpty.setVisibility(View.GONE);
        repository.loadSubjects(userEmail, degree, semester,
                new com.example.studysprint.data.repository.BaseRepository.Callback<List<Subject>>() {
                    @Override
                    public void onSuccess(List<Subject> subjects) {
                        // Ignore stale results if the user changed degree/semester.
                        if (!degree.equals(selectedDegree()) || semester != selectedSemester()) {
                            return;
                        }
                        progressSubjects.setVisibility(View.GONE);
                        subjectAdapter.setSubjects(subjects);
                        tvSubjectsEmpty.setVisibility(
                                subjects.isEmpty() ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onError(String message) {
                        progressSubjects.setVisibility(View.GONE);
                        tvSubjectsEmpty.setVisibility(View.VISIBLE);
                        toast(message);
                    }
                });
    }

    private void showAddCustomSubjectDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding / 2, padding, 0);

        final EditText etName = new EditText(this);
        etName.setHint(R.string.hint_custom_subject_name);
        etName.setSingleLine(true);
        container.addView(etName);

        final EditText etCode = new EditText(this);
        etCode.setHint(R.string.hint_custom_subject_code);
        etCode.setSingleLine(true);
        container.addView(etCode);

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_add_custom_subject)
                .setMessage(getString(R.string.dialog_add_custom_subject_msg,
                        selectedSemester()))
                .setView(container)
                .setPositiveButton(R.string.btn_add_subject, (dialog, which) -> {
                    String name = etName.getText().toString();
                    String code = etCode.getText().toString();
                    String error = AcademicValidator.validateCustomSubject(name, code);
                    if (error != null) {
                        toast(error);
                        return;
                    }
                    repository.addCustomSubject(userEmail, selectedDegree(),
                            selectedSemester(), name, code,
                            new com.example.studysprint.data.repository.BaseRepository.Callback<Subject>() {
                                @Override
                                public void onSuccess(Subject subject) {
                                    toast(getString(R.string.msg_custom_subject_added,
                                            subject.getName()));
                                    reloadSubjects();
                                }

                                @Override
                                public void onError(String message) {
                                    toast(message);
                                }
                            });
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    @Override
    public void onDeleteCustomSubject(final Subject subject) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_remove_subject_title)
                .setMessage(getString(R.string.dialog_remove_subject_msg, subject.getName()))
                .setPositiveButton(R.string.btn_remove_subject, (dialog, which) ->
                        repository.deleteCustomSubject(userEmail, subject.getId(),
                                new com.example.studysprint.data.repository.BaseRepository.Callback<Boolean>() {
                                    @Override
                                    public void onSuccess(Boolean result) {
                                        toast(getString(R.string.msg_custom_subject_removed,
                                                subject.getName()));
                                        reloadSubjects();
                                    }

                                    @Override
                                    public void onError(String message) {
                                        toast(message);
                                    }
                                }))
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    private void saveProfile() {
        AcademicProfile profile = new AcademicProfile(
                existingProfile == null ? 0 : existingProfile.getId(),
                userEmail,
                selectedDegree(),
                textOf(etUniversity),
                selectedSemester(),
                textOf(etAcademicYear),
                textOf(etStudyGoals));

        String error = AcademicValidator.validateProfile(profile);
        if (error != null) {
            toast(error);
            return;
        }

        btnSave.setEnabled(false);
        repository.saveProfile(profile, subjectAdapter.getSelectedSubjectIds(),
                new com.example.studysprint.data.repository.BaseRepository.Callback<AcademicProfile>() {
                    @Override
                    public void onSuccess(AcademicProfile saved) {
                        btnSave.setEnabled(true);
                        toast(getString(R.string.msg_academic_profile_saved,
                                saved.getDegreeLabel(), saved.getCurrentSemester()));
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        btnSave.setEnabled(true);
                        toast(message);
                    }
                });
    }

    private static String textOf(android.widget.TextView view) {
        return view.getText() == null ? "" : view.getText().toString().trim();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
