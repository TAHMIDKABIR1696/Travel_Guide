package com.example.traveler;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.nl.translate.TranslateLanguage;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.Translator;
import com.google.mlkit.nl.translate.TranslatorOptions;

import java.util.ArrayList;
import java.util.List;

/**
 * Text and voice translator.
 * Speech to text: the phone's speech recognizer (RecognizerIntent).
 * Translation: ML Kit on-device translation (language data is downloaded once).
 */
public class TranslatorActivity extends AppCompatActivity {

    /** One language the user can choose. */
    private static class LanguageOption {
        final String displayName;
        final String translateCode;   // code used by ML Kit translation
        final String speechTag;       // language tag used by speech recognition

        LanguageOption(String displayName, String translateCode, String speechTag) {
            this.displayName = displayName;
            this.translateCode = translateCode;
            this.speechTag = speechTag;
        }
    }

    private List<LanguageOption> languages;
    private Spinner sourceSpinner;
    private Spinner targetSpinner;
    private EditText inputEdit;
    private TextView statusText;
    private TextView resultText;
    private Button translateButton;

    private Translator translator;
    private int translationCounter = 0;   // lets us ignore answers from old requests

    // Receives the spoken text from the speech recognizer
    private final ActivityResultLauncher<Intent> speechLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) return;

                ArrayList<String> matches =
                        result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (matches != null && !matches.isEmpty()) {
                    inputEdit.setText(matches.get(0));
                    translate();   // voice translation: speak, then translate right away
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_translator);
        UiHelper.applyInsets(findViewById(R.id.header), true, false);
        UiHelper.applyInsets(findViewById(R.id.scrollContent), false, true);
        sourceSpinner = findViewById(R.id.spinnerSource);
        targetSpinner = findViewById(R.id.spinnerTarget);
        inputEdit = findViewById(R.id.editInput);
        statusText = findViewById(R.id.textStatus);
        resultText = findViewById(R.id.textResult);
        translateButton = findViewById(R.id.buttonTranslate);

        setUpLanguageSpinners();

        translateButton.setOnClickListener(v -> translate());
        findViewById(R.id.buttonSpeak).setOnClickListener(v -> startVoiceInput());
        findViewById(R.id.buttonSwap).setOnClickListener(v -> swapLanguages());
        findViewById(R.id.buttonCopy).setOnClickListener(v -> copyTranslation());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        translationCounter++;   // ignore any answer that arrives after we close
        closeTranslator();
    }

    // ---------- Languages ----------

    private void setUpLanguageSpinners() {
        languages = buildLanguageList();

        List<String> names = new ArrayList<>();
        for (LanguageOption language : languages) {
            names.add(language.displayName);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sourceSpinner.setAdapter(adapter);
        targetSpinner.setAdapter(adapter);

        // Default: English -> Bangla
        if (languages.size() > 1) {
            targetSpinner.setSelection(1);
        }
    }


    private List<LanguageOption> buildLanguageList() {
        String[][] candidates = {
                // display name, ML Kit tag, speech recognition tag
                {"English", "en", "en-US"},
                {"Bangla (বাংলা)", "bn", "bn-BD"},
                {"Hindi (हिन्दी)", "hi", "hi-IN"},
                {"Urdu (اردو)", "ur", "ur-PK"},
                {"Arabic (العربية)", "ar", "ar-SA"},
                {"Chinese (中文)", "zh", "zh-CN"},
                {"Japanese (日本語)", "ja", "ja-JP"},
                {"Korean (한국어)", "ko", "ko-KR"},
                {"French (Français)", "fr", "fr-FR"},
                {"German (Deutsch)", "de", "de-DE"},
                {"Spanish (Español)", "es", "es-ES"}
        };

        List<LanguageOption> list = new ArrayList<>();
        for (String[] candidate : candidates) {
            String translateCode = TranslateLanguage.fromLanguageTag(candidate[1]);
            if (translateCode != null) {
                list.add(new LanguageOption(candidate[0], translateCode, candidate[2]));
            }
        }
        return list;
    }

    private void swapLanguages() {
        int oldSourcePosition = sourceSpinner.getSelectedItemPosition();
        sourceSpinner.setSelection(targetSpinner.getSelectedItemPosition());
        targetSpinner.setSelection(oldSourcePosition);

        // The translation becomes the new input, which is handy for a two-way conversation
        String translated = resultText.getText().toString();
        if (!translated.isEmpty()) {
            inputEdit.setText(translated);
            resultText.setText("");
        }
        statusText.setText("");
    }

    // ---------- Voice input ----------

    private void startVoiceInput() {
        LanguageOption source = languages.get(sourceSpinner.getSelectedItemPosition());

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, source.speechTag);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.translator_speak_prompt));

        try {
            speechLauncher.launch(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.translator_speech_unavailable, Toast.LENGTH_LONG).show();
        }
    }

    // ---------- Translation ----------

    private void translate() {
        String text = inputEdit.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, R.string.translator_enter_text, Toast.LENGTH_SHORT).show();
            return;
        }

        LanguageOption source = languages.get(sourceSpinner.getSelectedItemPosition());
        LanguageOption target = languages.get(targetSpinner.getSelectedItemPosition());

        // Same language on both sides: nothing to translate
        if (source.translateCode.equals(target.translateCode)) {
            resultText.setText(text);
            statusText.setText("");
            return;
        }

        closeTranslator();
        TranslatorOptions translatorOptions = new TranslatorOptions.Builder()
                .setSourceLanguage(source.translateCode)
                .setTargetLanguage(target.translateCode)
                .build();
        Translator currentTranslator = Translation.getClient(translatorOptions);
        translator = currentTranslator;

        int requestId = ++translationCounter;
        translateButton.setEnabled(false);
        resultText.setText("");
        statusText.setText(R.string.translator_downloading);

        // Language data is downloaded only the first time it is needed
        currentTranslator.downloadModelIfNeeded(new DownloadConditions.Builder().build())
                .addOnSuccessListener(unused -> {
                    if (requestId != translationCounter) return;
                    statusText.setText(R.string.translator_translating);

                    currentTranslator.translate(text)
                            .addOnSuccessListener(translatedText -> {
                                if (requestId != translationCounter) return;
                                resultText.setText(translatedText);
                                statusText.setText("");
                                translateButton.setEnabled(true);
                            })
                            .addOnFailureListener(e ->
                                    showError(requestId, R.string.translator_failed));
                })
                .addOnFailureListener(e ->
                        showError(requestId, R.string.translator_download_failed));
    }

    private void showError(int requestId, int messageResId) {
        if (requestId != translationCounter) return;
        statusText.setText(messageResId);
        translateButton.setEnabled(true);
    }

    private void closeTranslator() {
        if (translator != null) {
            translator.close();
            translator = null;
        }
    }

    // ---------- Copy ----------

    private void copyTranslation() {
        String translated = resultText.getText().toString();
        if (translated.isEmpty()) {
            Toast.makeText(this, R.string.translator_nothing_to_copy, Toast.LENGTH_SHORT).show();
            return;
        }

        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("translation", translated));
        Toast.makeText(this, R.string.translator_copied, Toast.LENGTH_SHORT).show();
    }
}
