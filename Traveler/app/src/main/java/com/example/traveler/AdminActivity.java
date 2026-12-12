package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/** Admin home: all attractions, with search and an Add button. */
public class AdminActivity extends AppCompatActivity {

    private static final String DISTRICT = "Dhaka";

    private AttractionRepository repository;
    private ArrayAdapter<String> adapter;
    private List<Attraction> shown = new ArrayList<>();
    private EditText searchEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isAdmin(this)) {   // only the admin may open this screen
            finish();
            return;
        }
        setContentView(R.layout.activity_admin);
        UiHelper.applyInsets(findViewById(R.id.header), true, false);
        UiHelper.applyInsets(findViewById(R.id.content), false, true);

        repository = new AttractionRepository(this);
        searchEdit = findViewById(R.id.editAdminSearch);
        ListView list = findViewById(R.id.listAdmin);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> openEditor(shown.get(position).id));
        findViewById(R.id.buttonAdd).setOnClickListener(v -> openEditor(0));

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                load();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (repository != null) load();
    }

    private void openEditor(int attractionId) {
        Intent intent = new Intent(this, AdminEditActivity.class);
        intent.putExtra(AdminEditActivity.EXTRA_ID, attractionId);
        startActivity(intent);
    }

    private void load() {
        shown = repository.search(DISTRICT, null, searchEdit.getText().toString());
        boolean bangla = LanguageManager.isBangla(this);
        adapter.clear();
        for (Attraction a : shown) adapter.add(a.getName(bangla));
    }
}