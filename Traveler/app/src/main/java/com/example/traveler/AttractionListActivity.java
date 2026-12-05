package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/** List of attractions with a search box and a category filter. */
public class AttractionListActivity extends AppCompatActivity {

    // Change this one word later to show another district, e.g. "Chattogram"
    private static final String DISTRICT = "Dhaka";

    // Same order as the items of the array "category_filter_names" in strings.xml.
    // null means "All".
    private static final String[] FILTER_GROUPS = {
            null,
            CategoryMapper.HISTORICAL,
            CategoryMapper.CULTURAL,
            CategoryMapper.NATURAL
    };

    private AttractionRepository repository;
    private AttractionAdapter adapter;
    private EditText searchEdit;
    private Spinner categorySpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attraction_list);

        repository = new AttractionRepository(this);

        searchEdit = findViewById(R.id.editSearch);
        categorySpinner = findViewById(R.id.spinnerCategory);
        ListView listView = findViewById(R.id.listAttractions);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                this, R.array.category_filter_names, android.R.layout.simple_spinner_item);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(spinnerAdapter);

        adapter = new AttractionAdapter(this, new ArrayList<>());
        listView.setAdapter(adapter);
        listView.setEmptyView(findViewById(R.id.textEmpty));

        // Reload the list whenever the search text or the category changes
        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                loadAttractions();
            }
        });

        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadAttractions();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Attraction clicked = adapter.getItem(position);
            Intent intent = new Intent(this, AttractionDetailActivity.class);
            intent.putExtra(AttractionDetailActivity.EXTRA_ATTRACTION_ID, clicked.id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAttractions();   // also refreshes the list after coming back from another screen
    }

    private void loadAttractions() {
        String categoryGroup = FILTER_GROUPS[categorySpinner.getSelectedItemPosition()];
        String searchText = searchEdit.getText().toString();

        adapter.clear();
        adapter.addAll(repository.search(DISTRICT, categoryGroup, searchText));
    }
}