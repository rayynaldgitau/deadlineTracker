package com.example.deadlinetracker.ui.main;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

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
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

 // Displays live assignment counts (total, pending, completed, overdue, due soon,
 // and high priority) computed from the student's Firestore collection.
public class StatsActivity extends AppCompatActivity {

    private AssignmentRepository repository;
    private ListenerRegistration listenerRegistration;

    private View rootView;
    private TextView completionSubtitle;
    private LinearProgressIndicator completionProgressBar;
    private TextView totalCountText;
    private TextView pendingCountText;
    private TextView doneCountText;
    private TextView overdueCountText;
    private TextView dueSoonCountText;
    private TextView highPriorityCountText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_stats);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        repository = new AssignmentRepository();
        bindViews();
        applyWindowInsets();
        setupToolbar();
        listenForStats(user.getUid());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
    }

    private void bindViews() {
        rootView = findViewById(R.id.statsRoot);
        completionSubtitle = findViewById(R.id.completionSubtitle);
        completionProgressBar = findViewById(R.id.completionProgressBar);
        totalCountText = findViewById(R.id.totalCountText);
        pendingCountText = findViewById(R.id.pendingCountText);
        doneCountText = findViewById(R.id.doneCountText);
        overdueCountText = findViewById(R.id.overdueCountText);
        dueSoonCountText = findViewById(R.id.dueSoonCountText);
        highPriorityCountText = findViewById(R.id.highPriorityCountText);
    }

    private void applyWindowInsets() {
        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout);
        View statsConstraint = findViewById(R.id.statsConstraint);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            appBarLayout.setPadding(bars.left, bars.top, bars.right, 0);
            int pad = getResources().getDimensionPixelSize(R.dimen.spacing_md);
            statsConstraint.setPadding(pad + bars.left, pad, pad + bars.right, pad + bars.bottom);
            return windowInsets;
        });
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.statsToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void listenForStats(String userId) {
        listenerRegistration = repository.listenToUserAssignments(
                userId,
                new AssignmentRepository.AssignmentsListener() {
                    @Override
                    public void onSuccess(List<Assignment> assignments) {
                        renderStats(assignments);
                    }

                    @Override
                    public void onError(Exception exception) {
                        Snackbar.make(rootView, R.string.error_firestore_load, Snackbar.LENGTH_LONG).show();
                    }
                }
        );
    }

    private void renderStats(List<Assignment> assignments) {
        int total = assignments.size();
        int done = 0;
        int overdue = 0;
        int dueSoon = 0;
        int highPriorityPending = 0;
        long nowMillis = System.currentTimeMillis();

        for (Assignment item : assignments) {
            if (item.isDone()) {
                done++;
                continue;
            }
            if (DateUtils.isOverdue(item, nowMillis)) {
                overdue++;
            } else if (DateUtils.isDueSoon(item, nowMillis)) {
                dueSoon++;
            }
            if (Constants.PRIORITY_HIGH.equals(item.getPriority())) {
                highPriorityPending++;
            }
        }

        int pending = total - done;
        int progressPercent = total == 0 ? 0 : Math.round((done * 100f) / total);

        completionSubtitle.setText(getString(R.string.stats_completion_subtitle, done, total));
        completionProgressBar.setProgressCompat(progressPercent, true);
        totalCountText.setText(String.valueOf(total));
        pendingCountText.setText(String.valueOf(pending));
        doneCountText.setText(String.valueOf(done));
        overdueCountText.setText(String.valueOf(overdue));
        dueSoonCountText.setText(String.valueOf(dueSoon));
        highPriorityCountText.setText(String.valueOf(highPriorityPending));
    }
}
