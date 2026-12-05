package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/** First screen. Asks for a language once, then always goes straight to the home screen. */
public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (LanguageManager.hasChosenLanguage(this)) {
            openHome();
            return;
        }

        setContentView(R.layout.activity_welcome);
        findViewById(R.id.buttonEnglish)
                .setOnClickListener(v -> chooseLanguage(LanguageManager.ENGLISH));
        findViewById(R.id.buttonBangla)
                .setOnClickListener(v -> chooseLanguage(LanguageManager.BANGLA));
    }

    private void chooseLanguage(String languageCode) {
        LanguageManager.setLanguage(this, languageCode);
        openHome();
    }

    private void openHome() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}