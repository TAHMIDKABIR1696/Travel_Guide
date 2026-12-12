
package com.example.traveler;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * One screen for both "Sign in" and "Create account".
 * Guests can simply go back.
 */
public class AuthActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private boolean registerMode = false;

    private TextView titleText;
    private TextInputLayout nameLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;

    private TextInputEditText nameEdit;
    private TextInputEditText emailEdit;
    private TextInputEditText passwordEdit;
    private TextInputEditText confirmEdit;

    private Button submitButton;
    private Button switchModeButton;

    private UserRepository userRepository;

    // Password checking runs in the background.
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        UiHelper.applyInsets(findViewById(R.id.header), true, false);
        UiHelper.applyInsets(findViewById(R.id.scrollContent), false, true);

        userRepository = new UserRepository(this);

        titleText = findViewById(R.id.textAuthTitle);

        nameLayout = findViewById(R.id.layoutName);
        emailLayout = findViewById(R.id.layoutEmail);
        passwordLayout = findViewById(R.id.layoutPassword);
        confirmLayout = findViewById(R.id.layoutConfirm);

        nameEdit = findViewById(R.id.editName);
        emailEdit = findViewById(R.id.editEmail);
        passwordEdit = findViewById(R.id.editPassword);
        confirmEdit = findViewById(R.id.editConfirm);

        submitButton = findViewById(R.id.buttonSubmit);
        switchModeButton = findViewById(R.id.buttonSwitchMode);

        submitButton.setOnClickListener(v -> submit());

        switchModeButton.setOnClickListener(v -> {
            registerMode = !registerMode;
            updateMode();
        });

        findViewById(R.id.buttonGuest).setOnClickListener(v -> finish());

        updateMode();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }

    // Shows the correct fields for Sign in or Create account.
    private void updateMode() {
        clearErrors();

        int extraFieldsVisibility = registerMode
                ? View.VISIBLE
                : View.GONE;

        nameLayout.setVisibility(extraFieldsVisibility);
        confirmLayout.setVisibility(extraFieldsVisibility);

        titleText.setText(registerMode
                ? R.string.auth_title_register
                : R.string.auth_title_login);

        submitButton.setText(registerMode
                ? R.string.auth_button_register
                : R.string.auth_button_login);

        switchModeButton.setText(registerMode
                ? R.string.auth_switch_to_login
                : R.string.auth_switch_to_register);
    }

    private void clearErrors() {
        nameLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmLayout.setError(null);
    }

    private void submit() {
        clearErrors();

        String name = getText(nameEdit).trim();
        String email = getText(emailEdit).trim();
        String password = getText(passwordEdit);
        String confirm = getText(confirmEdit);

        if (!isInputValid(name, email, password, confirm)) {
            return;
        }

        final boolean registering = registerMode;

        setBusy(true);

        executor.execute(() -> {

            boolean emailTaken = false;
            User user = null;

            // ADMIN AND NORMAL USER AUTHENTICATION
            if (registering) {

                if (AdminAccount.isAdminEmail(email)
                        || userRepository.emailExists(email)) {

                    emailTaken = true;

                } else {

                    user = userRepository.register(
                            name,
                            email,
                            password
                    );
                }

            } else if (AdminAccount.isAdminEmail(email)) {

                // Hard-coded admin login
                user = AdminAccount.login(password);

            } else {

                // Normal user login
                user = userRepository.login(email, password);
            }

            final boolean finalEmailTaken = emailTaken;
            final User finalUser = user;

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                onAuthFinished(
                        registering,
                        finalEmailTaken,
                        finalUser
                );
            });
        });
    }

    private boolean isInputValid(
            String name,
            String email,
            String password,
            String confirm
    ) {

        boolean valid = true;

        if (registerMode && name.isEmpty()) {
            nameLayout.setError(
                    getString(R.string.auth_error_name)
            );
            valid = false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(
                    getString(R.string.auth_error_email)
            );
            valid = false;
        }

        if (registerMode && password.length() < MIN_PASSWORD_LENGTH) {

            passwordLayout.setError(
                    getString(R.string.auth_error_password_short)
            );

            valid = false;

        } else if (!registerMode && password.isEmpty()) {

            passwordLayout.setError(
                    getString(R.string.auth_error_password_empty)
            );

            valid = false;
        }

        if (registerMode && !password.equals(confirm)) {

            confirmLayout.setError(
                    getString(R.string.auth_error_password_mismatch)
            );

            valid = false;
        }

        return valid;
    }

    private void onAuthFinished(
            boolean registering,
            boolean emailTaken,
            User user
    ) {

        setBusy(false);

        if (emailTaken) {

            emailLayout.setError(
                    getString(R.string.auth_error_email_taken)
            );

            return;
        }

        if (user == null) {

            if (registering) {

                Toast.makeText(
                        this,
                        R.string.auth_error_generic,
                        Toast.LENGTH_LONG
                ).show();

            } else {

                passwordLayout.setError(
                        getString(R.string.auth_error_wrong_credentials)
                );
            }

            return;
        }

        SessionManager.saveLogin(this, user);

        Toast.makeText(
                this,
                getString(R.string.auth_welcome, user.displayName),
                Toast.LENGTH_SHORT
        ).show();

        finish();
    }

    private void setBusy(boolean busy) {

        submitButton.setEnabled(!busy);
        switchModeButton.setEnabled(!busy);

        if (busy) {

            submitButton.setText(
                    R.string.auth_please_wait
            );

        } else {

            updateMode();
        }
    }

    private static String getText(TextInputEditText editText) {

        return editText.getText() == null
                ? ""
                : editText.getText().toString();
    }
}
