package com.example.deadlinetracker.util;

import android.content.Context;
import android.text.TextUtils;
import android.util.Patterns;

import com.example.deadlinetracker.R;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthException;

 // Validates form inputs on TextInputLayout fields and translates Firebase Auth exceptions
 // into clear, student-friendly error messages.
public final class Validators {

    private Validators() {
        // Utility class; prevent instantiation.
    }

     // Checks that a text field is not blank and displays the given error message if it is.
     //
     // @param context    Context used to resolve string resources.
     // @param layout     Target TextInputLayout where the error is shown.
     // @param value      Current text entered by the user.
     // @param errorResId String resource ID for the empty-field error.
     // @return true if the value contains non-whitespace characters, false otherwise.
    public static boolean validateRequired(
            Context context,
            TextInputLayout layout,
            String value,
            int errorResId
    ) {
        if (TextUtils.isEmpty(value) || value.trim().isEmpty()) {
            layout.setError(context.getString(errorResId));
            return false;
        }
        layout.setError(null);
        return true;
    }

     // Validates that the email is non-empty and matches Android's standard email pattern.
     //
     // @param context Context used to resolve string resources.
     // @param layout  Email TextInputLayout.
     // @param email   Trimmed or raw email string.
     // @return true if valid, false otherwise.
    public static boolean validateEmail(Context context, TextInputLayout layout, String email) {
        String trimmed = email == null ? "" : email.trim();
        if (trimmed.isEmpty()) {
            layout.setError(context.getString(R.string.error_email_required));
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            layout.setError(context.getString(R.string.error_email_invalid));
            return false;
        }
        layout.setError(null);
        return true;
    }

     // Validates that the password is non-empty and meets Firebase's minimum length requirement.
     //
     // @param context  Context used to resolve string resources.
     // @param layout   Password TextInputLayout.
     // @param password Raw password string.
     // @return true if valid, false otherwise.
    public static boolean validatePassword(
            Context context,
            TextInputLayout layout,
            String password
    ) {
        if (TextUtils.isEmpty(password)) {
            layout.setError(context.getString(R.string.error_password_required));
            return false;
        }
        if (password.length() < Constants.MIN_PASSWORD_LENGTH) {
            layout.setError(context.getString(R.string.error_password_short));
            return false;
        }
        layout.setError(null);
        return true;
    }

     // Validates that the confirmation password is non-empty and matches the primary password.
     //
     // @param context         Context used to resolve string resources.
     // @param layout          Confirm-password TextInputLayout.
     // @param password        Primary password string.
     // @param confirmPassword Confirmation password string.
     // @return true if both match, false otherwise.
    public static boolean validateConfirmPassword(
            Context context,
            TextInputLayout layout,
            String password,
            String confirmPassword
    ) {
        if (TextUtils.isEmpty(confirmPassword)) {
            layout.setError(context.getString(R.string.error_confirm_password_required));
            return false;
        }
        if (!confirmPassword.equals(password)) {
            layout.setError(context.getString(R.string.error_passwords_mismatch));
            return false;
        }
        layout.setError(null);
        return true;
    }

     // Converts a Firebase Auth failure into a readable message for the user.
     //
     // @param context   Context used to resolve string resources.
     // @param exception Exception returned by the Firebase Auth task.
     // @return User-friendly error message.
    public static String getAuthErrorMessage(Context context, Exception exception) {
        if (exception instanceof FirebaseNetworkException) {
            return context.getString(R.string.error_auth_network);
        }
        if (exception instanceof FirebaseTooManyRequestsException) {
            return context.getString(R.string.error_auth_too_many_requests);
        }
        if (exception instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) exception).getErrorCode();
            if ("ERROR_EMAIL_ALREADY_IN_USE".equals(code)) {
                return context.getString(R.string.error_auth_email_in_use);
            }
            if ("ERROR_INVALID_CREDENTIAL".equals(code)
                    || "ERROR_WRONG_PASSWORD".equals(code)
                    || "ERROR_USER_NOT_FOUND".equals(code)) {
                return context.getString(R.string.error_auth_invalid_credentials);
            }
        }
        return context.getString(R.string.error_auth_generic);
    }
}
