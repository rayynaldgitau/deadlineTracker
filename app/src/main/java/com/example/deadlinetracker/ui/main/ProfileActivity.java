package com.example.deadlinetracker.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.deadlinetracker.R;
import com.example.deadlinetracker.ui.auth.LoginActivity;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

 // Displays the signed-in student's Firebase account details using a LinearLayout
 // and provides a sign-out action.
public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_profile);

        firebaseAuth = FirebaseAuth.getInstance();
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            navigateToLogin();
            return;
        }

        applyWindowInsets();
        setupToolbar();
        bindUserDetails(user);
    }

    private void applyWindowInsets() {
        View rootView = findViewById(R.id.profileRoot);
        AppBarLayout appBarLayout = findViewById(R.id.appBarLayout);
        View profileContent = findViewById(R.id.profileContent);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            appBarLayout.setPadding(bars.left, bars.top, bars.right, 0);
            int pad = getResources().getDimensionPixelSize(R.dimen.spacing_md);
            profileContent.setPadding(pad + bars.left, pad, pad + bars.right, pad + bars.bottom);
            return windowInsets;
        });
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.profileToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindUserDetails(FirebaseUser user) {
        TextView nameText = findViewById(R.id.profileNameText);
        TextView emailText = findViewById(R.id.profileEmailText);
        TextView emailDetailText = findViewById(R.id.profileEmailDetailText);
        TextView uidText = findViewById(R.id.profileUidText);
        MaterialButton logoutButton = findViewById(R.id.profileLogoutButton);

        String displayName = user.getDisplayName();
        nameText.setText(TextUtils.isEmpty(displayName)
                ? getString(R.string.profile_default_name)
                : displayName);

        String email = user.getEmail() != null ? user.getEmail() : "";
        emailText.setText(email);
        emailDetailText.setText(email);
        uidText.setText(user.getUid());

        logoutButton.setOnClickListener(v -> {
            firebaseAuth.signOut();
            navigateToLogin();
        });
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
