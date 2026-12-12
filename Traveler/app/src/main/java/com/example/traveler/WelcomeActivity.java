package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/** Welcome screen for selecting app language. */
public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (LanguageManager.hasChosenLanguage(this)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_welcome);

        UiHelper.applyInsets(findViewById(R.id.welcomeRoot), true, true);

        findViewById(R.id.buttonEnglish).setOnClickListener(v -> selectLanguage(LanguageManager.ENGLISH));
        findViewById(R.id.buttonBangla).setOnClickListener(v -> selectLanguage(LanguageManager.BANGLA));
    }

    private void selectLanguage(String languageCode) {
        LanguageManager.setLanguage(this, languageCode);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
