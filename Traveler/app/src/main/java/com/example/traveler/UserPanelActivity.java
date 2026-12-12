package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/** The traveler panel: phone numbers, addresses and search history. */
public class UserPanelActivity extends AppCompatActivity {

    private static final int[] FIELDS =
            {R.id.editPhone, R.id.editPhone2, R.id.editAddress, R.id.editAddress2};

    private ProfileRepository repository;
    private LinearLayout historyContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isLoggedIn(this)) {
            finish();
            return;
        }
        setContentView(R.layout.activity_user_panel);
        UiHelper.applyInsets(findViewById(R.id.header), true, false);
        UiHelper.applyInsets(findViewById(R.id.content), false, true, true);   // true = keyboard too
        repository = new ProfileRepository(this);
        historyContainer = findViewById(R.id.historyContainer);

        String[] details = repository.loadDetails();
        for (int i = 0; i < FIELDS.length; i++) {
            ((EditText) findViewById(FIELDS[i])).setText(details[i]);
        }
        findViewById(R.id.buttonSaveDetails).setOnClickListener(v -> save());
        findViewById(R.id.buttonClearHistory).setOnClickListener(v -> {
            repository.clearHistory();
            showHistory();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (repository != null) showHistory();
    }

    private void showHistory() {
        historyContainer.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        int padding = (int) (12 * density);

        for (String query : repository.history()) {
            TextView row = new TextView(this);
            row.setText(query);
            row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            row.setPadding(0, padding, 0, padding);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            row.setOnClickListener((View v) -> {
                Intent intent = new Intent(this, GlobalSearchActivity.class);
                intent.putExtra(GlobalSearchActivity.EXTRA_QUERY, query);
                startActivity(intent);
            });
            historyContainer.addView(row);
        }
    }

    private void save() {
        String[] details = new String[FIELDS.length];
        for (int i = 0; i < FIELDS.length; i++) {
            EditText field = findViewById(FIELDS[i]);
            details[i] = field.getText().toString().trim();
            boolean isPhone = i < 2;
            if (isPhone && !details[i].isEmpty() && !details[i].matches("\\+?[0-9 \\-]{6,20}")) {
                field.setError(getString(R.string.panel_bad_phone));
                return;
            }
        }
        repository.saveDetails(details);
        Toast.makeText(this, R.string.panel_saved, Toast.LENGTH_SHORT).show();
    }
}