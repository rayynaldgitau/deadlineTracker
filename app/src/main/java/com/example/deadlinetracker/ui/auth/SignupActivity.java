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
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

 // Registers a new student account with Firebase Authentication and stores their display name
 // on the FirebaseUser profile before opening {@link HomeActivity}.
public class SignupActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;
    private View rootView;
    private TextInputLayout nameInputLayout;
    private TextInputLayout emailInputLayout;
    private TextInputLayout passwordInputLayout;
    private TextInputLayout confirmPasswordInputLayout;
    private TextInputEditText nameEditText;
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private TextInputEditText confirmPasswordEditText;
    private MaterialButton signupButton;
    private MaterialButton goToLoginButton;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_signup);

        firebaseAuth = FirebaseAuth.getInstance();
        bindViews();
        applyWindowInsets();
        setupListeners();
    }

    private void bindViews() {
        rootView = findViewById(R.id.signupRoot);
        nameInputLayout = findViewById(R.id.nameInputLayout);
        emailInputLayout = findViewById(R.id.emailInputLayout);
        passwordInputLayout = findViewById(R.id.passwordInputLayout);
        confirmPasswordInputLayout = findViewById(R.id.confirmPasswordInputLayout);
        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        signupButton = findViewById(R.id.signupButton);
        goToLoginButton = findViewById(R.id.goToLoginButton);
        progressBar = findViewById(R.id.signupProgress);
    }

    private void applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });
    }

    private void setupListeners() {
        signupButton.setOnClickListener(v -> attemptSignup());
        goToLoginButton.setOnClickListener(v -> finish());
    }

    private void attemptSignup() {
        String name = readText(nameEditText).trim();
        String email = readText(emailEditText).trim();
        String password = readText(passwordEditText);
        String confirmPassword = readText(confirmPasswordEditText);

        boolean nameValid = Validators.validateRequired(
                this, nameInputLayout, name, R.string.error_name_required);
        boolean emailValid = Validators.validateEmail(this, emailInputLayout, email);
        boolean passwordValid = Validators.validatePassword(this, passwordInputLayout, password);
        boolean confirmValid = Validators.validateConfirmPassword(
                this, confirmPasswordInputLayout, password, confirmPassword);

        if (!nameValid || !emailValid || !passwordValid || !confirmValid) {
            return;
        }

        setLoading(true);
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> updateDisplayName(name))
                .addOnFailureListener(exception -> {
                    setLoading(false);
                    String message = Validators.getAuthErrorMessage(this, exception);
                    Snackbar.make(rootView, message, Snackbar.LENGTH_LONG).show();
                });
    }

     // Saves the student's name to Firebase Auth so ProfileActivity can display it later.
    private void updateDisplayName(String name) {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            navigateToHome();
            return;
        }
        UserProfileChangeRequest request = new UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build();
        user.updateProfile(request)
                .addOnCompleteListener(task -> navigateToHome());
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        signupButton.setEnabled(!loading);
        goToLoginButton.setEnabled(!loading);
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
