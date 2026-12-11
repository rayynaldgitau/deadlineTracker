package com.example.deadlinetracker.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.deadlinetracker.R;
import com.example.deadlinetracker.adapter.AssignmentAdapter;
import com.example.deadlinetracker.model.Assignment;
import com.example.deadlinetracker.repository.AssignmentRepository;
import com.example.deadlinetracker.ui.assignment.AddEditAssignmentActivity;
import com.example.deadlinetracker.ui.auth.LoginActivity;
import com.example.deadlinetracker.util.Constants;
import com.example.deadlinetracker.util.DateUtils;
import com.example.deadlinetracker.util.NotificationHelper;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

 // Displays the signed-in student's assignments from Cloud Firestore in a RecyclerView.
 // Provides Options Menu (search, filter, stats, profile, logout) and per-item Popup Menu.
public class HomeActivity extends AppCompatActivity implements AssignmentAdapter.OnAssignmentActionListener {

    private FirebaseAuth firebaseAuth;
    private AssignmentRepository repository;
    private ListenerRegistration assignmentsListener;

    private View rootView;
    private RecyclerView recyclerView;
    private LinearLayout emptyStateLayout;
    private TextView emptyTitleText;
    private TextView emptySubtitleText;
    private ProgressBar progressBar;
    private AssignmentAdapter adapter;

    private final List<Assignment> allAssignments = new ArrayList<>();
    private String searchQuery = "";
    private int activeFilter = Constants.FILTER_ALL;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_home);

        firebaseAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser == null) {
            navigateToLogin();
            return;
        }

        repository = new AssignmentRepository();
        NotificationHelper.createNotificationChannel(this);
        NotificationHelper.requestNotificationPermissionIfNeeded(this);

        bindViews();
        applyWindowInsets();
        setupToolbar();
        setupRecyclerView();
        startListeningToAssignments(currentUser.getUid());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (assignmentsListener != null) {
            assignmentsListener.remove();
            assignmentsListener = null;
        }
    }

    private void bindViews() {
        rootView = findViewById(R.id.homeRoot);
        recyclerView = findViewById(R.id.assignmentsRecyclerView);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        emptyTitleText = findViewById(R.id.emptyTitleText);
        emptySubtitleText = findViewById(R.id.emptySubtitleText);
        progressBar = findViewById(R.id.homeProgress);

        FloatingActionButton addFab = findViewById(R.id.addAssignmentFab);
        addFab.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditAssignmentActivity.class))
        );
    }

    private void applyWindowInsets() {
        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout);
        FloatingActionButton addFab = findViewById(R.id.addAssignmentFab);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            appBarLayout.setPadding(bars.left, bars.top, bars.right, 0);
            recyclerView.setPadding(
                    getResources().getDimensionPixelSize(R.dimen.spacing_md) + bars.left,
                    getResources().getDimensionPixelSize(R.dimen.spacing_md),
                    getResources().getDimensionPixelSize(R.dimen.spacing_md) + bars.right,
                    getResources().getDimensionPixelSize(R.dimen.fab_bottom_list_padding) + bars.bottom
            );
            addFab.setTranslationY(-bars.bottom);
            return windowInsets;
        });
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.homeToolbar);
        setSupportActionBar(toolbar);
    }

    private void setupRecyclerView() {
        adapter = new AssignmentAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void startListeningToAssignments(String userId) {
        progressBar.setVisibility(View.VISIBLE);
        assignmentsListener = repository.listenToUserAssignments(
                userId,
                new AssignmentRepository.AssignmentsListener() {
                    @Override
                    public void onSuccess(List<Assignment> assignments) {
                        progressBar.setVisibility(View.GONE);
                        allAssignments.clear();
                        allAssignments.addAll(assignments);
                        applySearchAndFilter();
                    }

                    @Override
                    public void onError(Exception exception) {
                        progressBar.setVisibility(View.GONE);
                        Snackbar.make(rootView, R.string.error_firestore_load, Snackbar.LENGTH_LONG).show();
                    }
                }
        );
    }

    private void applySearchAndFilter() {
        List<Assignment> filtered = new ArrayList<>();
        String normalizedQuery = searchQuery.trim().toLowerCase(Locale.getDefault());
        long nowMillis = System.currentTimeMillis();

        for (Assignment item : allAssignments) {
            if (!matchesFilter(item, nowMillis)) {
                continue;
            }
            if (!normalizedQuery.isEmpty() && !matchesQuery(item, normalizedQuery)) {
                continue;
            }
            filtered.add(item);
        }

        adapter.submitList(filtered);
        updateEmptyState(filtered.isEmpty());
    }

    private boolean matchesFilter(Assignment item, long nowMillis) {
        switch (activeFilter) {
            case Constants.FILTER_PENDING:
                return !item.isDone();
            case Constants.FILTER_DONE:
                return item.isDone();
            case Constants.FILTER_OVERDUE:
                return DateUtils.isOverdue(item, nowMillis);
            case Constants.FILTER_HIGH_PRIORITY:
                return Constants.PRIORITY_HIGH.equals(item.getPriority()) && !item.isDone();
            case Constants.FILTER_ALL:
            default:
                return true;
        }
    }

    private boolean matchesQuery(Assignment item, String query) {
        String title = item.getTitle() == null ? "" : item.getTitle().toLowerCase(Locale.getDefault());
        String course = item.getCourse() == null ? "" : item.getCourse().toLowerCase(Locale.getDefault());
        return title.contains(query) || course.contains(query);
    }

    private void updateEmptyState(boolean isEmpty) {
        if (!isEmpty) {
            emptyStateLayout.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            return;
        }
        recyclerView.setVisibility(View.GONE);
        emptyStateLayout.setVisibility(View.VISIBLE);

        boolean hasActiveCriteria = !searchQuery.trim().isEmpty()
                || activeFilter != Constants.FILTER_ALL;
        if (hasActiveCriteria && !allAssignments.isEmpty()) {
            emptyTitleText.setText(R.string.empty_filtered_title);
            emptySubtitleText.setText(R.string.empty_filtered_subtitle);
        } else {
            emptyTitleText.setText(R.string.empty_title);
            emptySubtitleText.setText(R.string.empty_subtitle);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint(getString(R.string.search_hint));
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    searchQuery = query != null ? query : "";
                    applySearchAndFilter();
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    searchQuery = newText != null ? newText : "";
                    applySearchAndFilter();
                    return true;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_filter) {
            showFilterDialog();
            return true;
        }
        if (id == R.id.action_stats) {
            startActivity(new Intent(this, StatsActivity.class));
            return true;
        }
        if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        if (id == R.id.action_logout) {
            firebaseAuth.signOut();
            navigateToLogin();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showFilterDialog() {
        String[] options = new String[]{
                getString(R.string.filter_all),
                getString(R.string.filter_pending),
                getString(R.string.filter_done),
                getString(R.string.filter_overdue),
                getString(R.string.filter_high_priority)
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.filter_dialog_title)
                .setSingleChoiceItems(options, activeFilter, (dialog, which) -> {
                    activeFilter = which;
                    applySearchAndFilter();
                    dialog.dismiss();
                })
                .show();
    }

    @Override
    public void onItemClick(Assignment assignment) {
        openEditScreen(assignment);
    }

    @Override
    public void onMoreClick(Assignment assignment, View anchorView) {
        PopupMenu popup = new PopupMenu(this, anchorView);
        popup.getMenuInflater().inflate(R.menu.menu_assignment_item, popup.getMenu());
        MenuItem toggleItem = popup.getMenu().findItem(R.id.popup_toggle_done);
        toggleItem.setTitle(assignment.isDone() ? R.string.popup_mark_pending : R.string.popup_mark_done);

        popup.setOnMenuItemClickListener(menuItem -> {
            int itemId = menuItem.getItemId();
            if (itemId == R.id.popup_edit) {
                openEditScreen(assignment);
                return true;
            }
            if (itemId == R.id.popup_toggle_done) {
                toggleDoneStatus(assignment);
                return true;
            }
            if (itemId == R.id.popup_delete) {
                confirmDelete(assignment);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void openEditScreen(Assignment assignment) {
        Intent intent = new Intent(this, AddEditAssignmentActivity.class);
        intent.putExtra(Constants.EXTRA_ASSIGNMENT_ID, assignment.getId());
        startActivity(intent);
    }

    private void toggleDoneStatus(Assignment assignment) {
        boolean nextDone = !assignment.isDone();
        repository.setAssignmentDone(assignment.getId(), nextDone, new AssignmentRepository.ActionCallback() {
            @Override
            public void onSuccess(String documentId) {
                if (nextDone) {
                    NotificationHelper.cancelReminder(HomeActivity.this, assignment.getId());
                } else {
                    NotificationHelper.scheduleReminder(
                            HomeActivity.this,
                            assignment.getId(),
                            assignment.getTitle(),
                            assignment.getCourse(),
                            assignment.getDueAtMillis(),
                            false
                    );
                }
                int msgRes = nextDone ? R.string.msg_marked_done : R.string.msg_marked_pending;
                Snackbar.make(rootView, msgRes, Snackbar.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Exception exception) {
                Snackbar.make(rootView, R.string.error_firestore_save, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void confirmDelete(Assignment assignment) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(getString(R.string.delete_confirm_message, assignment.getTitle()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> deleteAssignment(assignment))
                .show();
    }

    private void deleteAssignment(Assignment assignment) {
        repository.deleteAssignment(assignment.getId(), new AssignmentRepository.ActionCallback() {
            @Override
            public void onSuccess(String documentId) {
                NotificationHelper.cancelReminder(HomeActivity.this, assignment.getId());
                Snackbar.make(rootView, R.string.msg_assignment_deleted, Snackbar.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Exception exception) {
                Snackbar.make(rootView, R.string.error_firestore_delete, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
