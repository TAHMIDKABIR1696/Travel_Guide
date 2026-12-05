package com.example.traveler;

import android.app.Application;
import android.os.Build;

public class TravelersApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Android 13+ remembers the app language by itself.
        // Older versions need us to apply the saved language at startup.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            LanguageManager.applySavedLanguage(this);
        }
    }
}