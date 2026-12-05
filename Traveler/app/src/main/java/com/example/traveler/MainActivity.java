package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/** Home screen. */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Browse Attractions Button
        findViewById(R.id.buttonBrowse).setOnClickListener(v ->
                startActivity(new Intent(this, AttractionListActivity.class)));

        // Change Language Button
        findViewById(R.id.buttonChangeLanguage).setOnClickListener(v ->
                showLanguageDialog());

        // Translator Button
        findViewById(R.id.buttonTranslator).setOnClickListener(v ->
                startActivity(new Intent(this, TranslatorActivity.class)));
    }

    // Language Selection Dialog
    private void showLanguageDialog() {

        String[] languageNames = {
                getString(R.string.language_english),
                getString(R.string.language_bangla)
        };

        String[] languageCodes = {
                LanguageManager.ENGLISH,
                LanguageManager.BANGLA
        };

        new AlertDialog.Builder(this)
                .setTitle(R.string.change_language)
                .setItems(languageNames, (dialog, which) ->
                        LanguageManager.setLanguage(this, languageCodes[which]))
                .show();
    }
}
