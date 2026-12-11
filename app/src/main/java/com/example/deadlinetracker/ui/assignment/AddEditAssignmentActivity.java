package com.example.deadlinetracker.ui.assignment;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.deadlinetracker.R;
import com.example.deadlinetracker.model.Assignment;
import com.example.deadlinetracker.repository.AssignmentRepository;
import com.example.deadlinetracker.util.Constants;
import com.example.deadlinetracker.util.DateUtils;
import com.example.deadlinetracker.util.NotificationHelper;
import com.example.deadlinetracker.util.Validators;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Calendar;
import java.util.TimeZone;

 // Allows students to create a new assignment or edit/delete an existing one.
 // Uses MaterialDatePicker and MaterialTimePicker and saves changes via {@link AssignmentRepository}.
public class AddEditAssignmentActivity extends AppCompatActivity {

    private AssignmentRepository repository;
    private String editingAssignmentId;
    private Assignment existingAssignment;

    private View rootView;
    private MaterialToolbar toolbar;
    private TextInputLayout titleInputLayout;
    private TextInputLayout courseInputLayout;
    private TextInputLayout dueDateInputLayout;
    private TextInputLayout dueTimeInputLayout;
    private TextInputEditText titleEditText;
    private TextInputEditText courseEditText;
    private TextInputEditText descriptionEditText;
    private TextInputEditText dueDateEditText;
    private TextInputEditText dueTimeEditText;
    private MaterialButtonToggleGroup priorityToggleGroup;
    private MaterialButton saveButton;
    private MaterialButton deleteButton;
    private ProgressBar progressBar;

    private final Calendar selectedCalendar = Calendar.getInstance();
    private boolean hasSelectedDateTime = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add_edit_assignment);

        repository = new AssignmentRepository();
        editingAssignmentId = getIntent().getStringExtra(Constants.EXTRA_ASSIGNMENT_ID);

        bindViews();
        applyWindowInsets();
        setupToolbar();
        setupDateAndTimePickers();

        if (editingAssignmentId != null && !editingAssignmentId.isEmpty()) {
            loadExistingAssignment();
        } else {
            initializeDefaultDueTime();
        }
    }

    private void bindViews() {
        rootView = findViewById(R.id.addEditRoot);
        toolbar = findViewById(R.id.addEditToolbar);
        titleInputLayout = findViewById(R.id.titleInputLayout);
        courseInputLayout = findViewById(R.id.courseInputLayout);
        dueDateInputLayout = findViewById(R.id.dueDateInputLayout);
        dueTimeInputLayout = findViewById(R.id.dueTimeInputLayout);
        titleEditText = findViewById(R.id.titleEditText);
        courseEditText = findViewById(R.id.courseEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        dueDateEditText = findViewById(R.id.dueDateEditText);
        dueTimeEditText = findViewById(R.id.dueTimeEditText);
        priorityToggleGroup = findViewById(R.id.priorityToggleGroup);
        saveButton = findViewById(R.id.saveAssignmentButton);
        deleteButton = findViewById(R.id.deleteAssignmentButton);
        progressBar = findViewById(R.id.addEditProgress);

        saveButton.setOnClickListener(v -> saveAssignment());
        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    private void applyWindowInsets() {
        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout);
        View formConstraint = findViewById(R.id.formConstraint);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            appBarLayout.setPadding(bars.left, bars.top, bars.right, 0);
            int pad = getResources().getDimensionPixelSize(R.dimen.spacing_md);
            formConstraint.setPadding(pad + bars.left, pad, pad + bars.right, pad + bars.bottom);
            return windowInsets;
        });
    }

    private void setupToolbar() {
        boolean isEdit = editingAssignmentId != null && !editingAssignmentId.isEmpty();
        toolbar.setTitle(isEdit ? R.string.edit_assignment_title : R.string.add_assignment_title);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void initializeDefaultDueTime() {
        // Default new assignments to tomorrow at 11:59 PM so students can adjust quickly.
        selectedCalendar.add(Calendar.DAY_OF_YEAR, 1);
        selectedCalendar.set(Calendar.HOUR_OF_DAY, 23);
        selectedCalendar.set(Calendar.MINUTE, 59);
        selectedCalendar.set(Calendar.SECOND, 0);
        selectedCalendar.set(Calendar.MILLISECOND, 0);
        hasSelectedDateTime = true;
        refreshDateTimeFields();
    }

    private void setupDateAndTimePickers() {
        View.OnClickListener dateClick = v -> openDatePicker();
        View.OnClickListener timeClick = v -> openTimePicker();
        dueDateEditText.setOnClickListener(dateClick);
        dueDateInputLayout.setEndIconOnClickListener(dateClick);
        dueTimeEditText.setOnClickListener(timeClick);
        dueTimeInputLayout.setEndIconOnClickListener(timeClick);
    }

    private void openDatePicker() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.assignment_due_date_label)
                .setSelection(selectedCalendar.getTimeInMillis())
                .build();

        picker.addOnPositiveButtonClickListener(utcMillis -> {
            Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            utc.setTimeInMillis(utcMillis);
            selectedCalendar.set(Calendar.YEAR, utc.get(Calendar.YEAR));
            selectedCalendar.set(Calendar.MONTH, utc.get(Calendar.MONTH));
            selectedCalendar.set(Calendar.DAY_OF_MONTH, utc.get(Calendar.DAY_OF_MONTH));
            hasSelectedDateTime = true;
            dueDateInputLayout.setError(null);
            refreshDateTimeFields();
        });
        picker.show(getSupportFragmentManager(), "due_date_picker");
    }

    private void openTimePicker() {
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(selectedCalendar.get(Calendar.HOUR_OF_DAY))
                .setMinute(selectedCalendar.get(Calendar.MINUTE))
                .setTitleText(R.string.assignment_due_time_label)
                .build();

        picker.addOnPositiveButtonClickListener(v -> {
            selectedCalendar.set(Calendar.HOUR_OF_DAY, picker.getHour());
            selectedCalendar.set(Calendar.MINUTE, picker.getMinute());
            selectedCalendar.set(Calendar.SECOND, 0);
            selectedCalendar.set(Calendar.MILLISECOND, 0);
            hasSelectedDateTime = true;
            dueTimeInputLayout.setError(null);
            refreshDateTimeFields();
        });
        picker.show(getSupportFragmentManager(), "due_time_picker");
    }

    private void refreshDateTimeFields() {
        long millis = selectedCalendar.getTimeInMillis();
        dueDateEditText.setText(DateUtils.formatDate(millis));
        dueTimeEditText.setText(DateUtils.formatTime(millis));
    }

    private void loadExistingAssignment() {
        setLoading(true);
        repository.getAssignmentById(editingAssignmentId, new AssignmentRepository.SingleAssignmentCallback() {
            @Override
            public void onSuccess(Assignment assignment) {
                setLoading(false);
                if (assignment == null) {
                    Snackbar.make(rootView, R.string.error_firestore_load, Snackbar.LENGTH_LONG).show();
                    return;
                }
                existingAssignment = assignment;
                populateFields(assignment);
            }

            @Override
            public void onError(Exception exception) {
                setLoading(false);
                Snackbar.make(rootView, R.string.error_firestore_load, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void populateFields(Assignment assignment) {
        titleEditText.setText(assignment.getTitle());
        courseEditText.setText(assignment.getCourse());
        descriptionEditText.setText(assignment.getDescription());
        selectedCalendar.setTimeInMillis(assignment.getDueAtMillis());
        hasSelectedDateTime = true;
        refreshDateTimeFields();
        selectPriorityButton(assignment.getPriority());
        deleteButton.setVisibility(View.VISIBLE);
    }

    private void selectPriorityButton(String priority) {
        if (Constants.PRIORITY_HIGH.equals(priority)) {
            priorityToggleGroup.check(R.id.priorityHighButton);
        } else if (Constants.PRIORITY_LOW.equals(priority)) {
            priorityToggleGroup.check(R.id.priorityLowButton);
        } else {
            priorityToggleGroup.check(R.id.priorityMediumButton);
        }
    }

    private String getSelectedPriority() {
        int checkedId = priorityToggleGroup.getCheckedButtonId();
        if (checkedId == R.id.priorityHighButton) {
            return Constants.PRIORITY_HIGH;
        }
        if (checkedId == R.id.priorityLowButton) {
            return Constants.PRIORITY_LOW;
        }
        return Constants.PRIORITY_MEDIUM;
    }

    private void saveAssignment() {
        String title = readText(titleEditText).trim();
        String course = readText(courseEditText).trim();
        String description = readText(descriptionEditText).trim();

        boolean titleValid = Validators.validateRequired(
                this, titleInputLayout, title, R.string.error_title_required);
        boolean courseValid = Validators.validateRequired(
                this, courseInputLayout, course, R.string.error_course_required);

        if (!hasSelectedDateTime) {
            dueDateInputLayout.setError(getString(R.string.error_due_date_required));
            return;
        }
        if (!titleValid || !courseValid) {
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        long dueAtMillis = selectedCalendar.getTimeInMillis();
        String priority = getSelectedPriority();
        boolean isDone = existingAssignment != null && existingAssignment.isDone();
        long createdAt = existingAssignment != null
                ? existingAssignment.getCreatedAtMillis()
                : System.currentTimeMillis();

        Assignment assignment = new Assignment(
                user.getUid(), title, course, description, dueAtMillis, priority, isDone, createdAt
        );

        setLoading(true);
        AssignmentRepository.ActionCallback callback = new AssignmentRepository.ActionCallback() {
            @Override
            public void onSuccess(String documentId) {
                NotificationHelper.scheduleReminder(
                        AddEditAssignmentActivity.this,
                        documentId,
                        title,
                        course,
                        dueAtMillis,
                        isDone
                );
                finish();
            }

            @Override
            public void onError(Exception exception) {
                setLoading(false);
                Snackbar.make(rootView, R.string.error_firestore_save, Snackbar.LENGTH_LONG).show();
            }
        };

        if (existingAssignment != null) {
            assignment.setId(existingAssignment.getId());
            repository.updateAssignment(assignment, callback);
        } else {
            repository.addAssignment(assignment, callback);
        }
    }

    private void confirmDelete() {
        if (existingAssignment == null) {
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(getString(R.string.delete_confirm_message, existingAssignment.getTitle()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> performDelete())
                .show();
    }

    private void performDelete() {
        setLoading(true);
        repository.deleteAssignment(existingAssignment.getId(), new AssignmentRepository.ActionCallback() {
            @Override
            public void onSuccess(String documentId) {
                NotificationHelper.cancelReminder(AddEditAssignmentActivity.this, documentId);
                finish();
            }

            @Override
            public void onError(Exception exception) {
                setLoading(false);
                Snackbar.make(rootView, R.string.error_firestore_delete, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        saveButton.setEnabled(!loading);
        deleteButton.setEnabled(!loading);
    }

    private static String readText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }
}
