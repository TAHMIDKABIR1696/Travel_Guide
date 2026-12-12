package com.example.traveler;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

/** Saves the user's language ("en" or "bn") and switches the whole app to it. */
public class LanguageManager {

    public static final String ENGLISH = "en";
    public static final String BANGLA = "bn";


    private static final String PREFS_NAME = "travelers_settings";
    private static final String KEY_LANGUAGE = "language";


    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** False until the user picks a language on the welcome screen. */
    public static boolean hasChosenLanguage(Context context) {
        return prefs(context).contains(KEY_LANGUAGE);
    }

    public static String getLanguage(Context context) {
        return prefs(context).getString(KEY_LANGUAGE, ENGLISH);
    }

    public static boolean isBangla(Context context) {
        return BANGLA.equals(getLanguage(context));
    }


    /** Saves the choice and switches the app language right away. */
    public static void setLanguage(Context context, String languageCode) {
        prefs(context).edit().putString(KEY_LANGUAGE, languageCode).apply();
        applyLanguage(languageCode);
    }

    /** Called when the app starts, so the saved language is used again. */
    public static void applySavedLanguage(Context context) {
        if (hasChosenLanguage(context)) {
            applyLanguage(getLanguage(context));
        }
    }

    private static void applyLanguage(String languageCode) {
        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(languageCode));
    }
}