package com.example.deadlinetracker.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.deadlinetracker.R;
import com.example.deadlinetracker.ui.main.HomeActivity;
import com.example.deadlinetracker.util.Validators;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

 // Handles student sign-in using Firebase Authentication.
 // Automatically forwards already-authenticated users to {@link HomeActivity}.
public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;
    private View rootView;
    private TextInputLayout emailInputLayout;
    private TextInputLayout passwordInputLayout;
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private MaterialButton loginButton;
    private MaterialButton goToSignupButton;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);

        firebaseAuth = FirebaseAuth.getInstance();

        // Skip login immediately if the user still has an active Firebase session.
        if (firebaseAuth.getCurrentUser() != null) {
            navigateToHome();
            return;
        }

        bindViews();
        applyWindowInsets();
        setupListeners();
    }

    private void bindViews() {
        rootView = findViewById(R.id.loginRoot);
        emailInputLayout = findViewById(R.id.emailInputLayout);
        passwordInputLayout = findViewById(R.id.passwordInputLayout);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        goToSignupButton = findViewById(R.id.goToSignupButton);
        progressBar = findViewById(R.id.loginProgress);
    }

    private void applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });
    }

    private void setupListeners() {
        loginButton.setOnClickListener(v -> attemptLogin());
        goToSignupButton.setOnClickListener(v ->
                startActivity(new Intent(this, SignupActivity.class))
        );
    }

    private void attemptLogin() {
        String email = readText(emailEditText).trim();
        String password = readText(passwordEditText);

        boolean emailValid = Validators.validateEmail(this, emailInputLayout, email);
        boolean passwordValid = Validators.validatePassword(this, passwordInputLayout, password);
        if (!emailValid || !passwordValid) {
            return;
        }

        setLoading(true);
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> navigateToHome())
                .addOnFailureListener(exception -> {
                    setLoading(false);
                    String message = Validators.getAuthErrorMessage(this, exception);
                    Snackbar.make(rootView, message, Snackbar.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!loading);
        goToSignupButton.setEnabled(!loading);
    }

    private void navigateToHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private static String readText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }
}
