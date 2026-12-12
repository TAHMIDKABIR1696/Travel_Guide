
package com.example.traveler;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.Locale;

/**
 * The profile sheet: who is signed in,
 * sign in / sign out, and language selection.
 */
public class ProfileSheet {

    /**
     * @param onChanged called after the user signs out,
     *                  so the screen can refresh.
     */
    public static void show(Activity activity, Runnable onChanged) {

        BottomSheetDialog dialog = new BottomSheetDialog(activity);

        View view = LayoutInflater.from(activity)
                .inflate(R.layout.dialog_profile, null);

        dialog.setContentView(view);

        TextView avatarText = view.findViewById(R.id.textAvatar);
        ImageView avatarIcon = view.findViewById(R.id.imageAvatarIcon);

        TextView nameText = view.findViewById(R.id.textProfileName);
        TextView infoText = view.findViewById(R.id.textProfileInfo);

        Button primaryButton = view.findViewById(R.id.buttonProfilePrimary);
        Button languageButton = view.findViewById(R.id.buttonProfileLanguage);

        if (SessionManager.isLoggedIn(activity)) {

            String name = SessionManager.getUserName(activity);

            avatarText.setText(firstLetter(name));
            avatarText.setVisibility(View.VISIBLE);

            avatarIcon.setVisibility(View.GONE);

            nameText.setText(name);
            infoText.setText(SessionManager.getUserEmail(activity));

            // Admin or normal user panel button
            Button panelButton = new Button(activity);
            panelButton.setAllCaps(false);

            boolean admin = SessionManager.isAdmin(activity);

            panelButton.setText(
                    admin
                            ? R.string.panel_button_admin
                            : R.string.panel_button_account
            );

            panelButton.setOnClickListener(v -> {

                dialog.dismiss();

                activity.startActivity(
                        new Intent(
                                activity,
                                admin
                                        ? AdminHomeActivity.class
                                        : UserPanelActivity.class
                        )
                );
            });

            // Add panel button above the primary button
            ViewGroup parent = (ViewGroup) primaryButton.getParent();

            parent.addView(
                    panelButton,
                    parent.indexOfChild(primaryButton)
            );

            // Sign out button
            primaryButton.setText(R.string.profile_sign_out);

            primaryButton.setOnClickListener(v -> {

                SessionManager.logout(activity);

                dialog.dismiss();

                if (onChanged != null) {
                    onChanged.run();
                }
            });

        } else {

            // Guest profile
            avatarText.setVisibility(View.GONE);
            avatarIcon.setVisibility(View.VISIBLE);

            nameText.setText(R.string.profile_guest_name);
            infoText.setText(R.string.account_subtitle_guest);

            primaryButton.setText(R.string.auth_button_login);

            primaryButton.setOnClickListener(v -> {

                dialog.dismiss();

                activity.startActivity(
                        new Intent(activity, AuthActivity.class)
                );
            });
        }

        // Language selection
        languageButton.setOnClickListener(v -> {

            dialog.dismiss();

            showLanguageDialog(activity);
        });

        dialog.show();
    }

    /**
     * Displays available app languages.
     */
    private static void showLanguageDialog(Activity activity) {

        String[] languageNames = {
                activity.getString(R.string.language_english),
                activity.getString(R.string.language_bangla)
        };

        String[] languageCodes = {
                LanguageManager.ENGLISH,
                LanguageManager.BANGLA
        };

        new AlertDialog.Builder(activity)
                .setTitle(R.string.change_language)
                .setItems(languageNames, (dialog, which) -> {

                    LanguageManager.setLanguage(
                            activity,
                            languageCodes[which]
                    );

                })
                .show();
    }

    /**
     * Returns the first character of a user's name.
     */
    private static String firstLetter(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "?";
        }

        String trimmed = name.trim();

        int end = trimmed.offsetByCodePoints(0, 1);

        return trimmed.substring(0, end)
                .toUpperCase(Locale.ROOT);
    }
}
