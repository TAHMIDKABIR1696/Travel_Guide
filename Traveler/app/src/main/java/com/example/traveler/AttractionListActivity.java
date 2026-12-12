package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;

/** List of attractions with a search box and category chips. */
public class AttractionListActivity extends AppCompatActivity {

    // Change this one word later to show another district, e.g. "Chattogram"
    private static final String DISTRICT = "Dhaka";

    private AttractionRepository repository;
    private AttractionAdapter adapter;
    private EditText searchEdit;
    private ChipGroup categoryChips;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attraction_list);

        repository = new AttractionRepository(this);

        searchEdit = findViewById(R.id.editSearch);
        categoryChips = findViewById(R.id.chipGroupCategory);
        ListView listView = findViewById(R.id.listAttractions);

        UiHelper.applyInsets(findViewById(R.id.header), true, false);
        UiHelper.applyInsets(listView, false, true);

        adapter = new AttractionAdapter(this, new ArrayList<>());
        listView.setAdapter(adapter);
        listView.setEmptyView(findViewById(R.id.textEmpty));

        // Reload the list whenever the search text or the selected chip changes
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

        categoryChips.setOnCheckedStateChangeListener((group, checkedIds) -> loadAttractions());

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
        String searchText = searchEdit.getText().toString();

        adapter.clear();
        adapter.addAll(repository.search(DISTRICT, getSelectedGroup(), searchText));
    }

    /** Returns historical / cultural / natural, or null when "All" is selected. */
    private String getSelectedGroup() {
        int checkedId = categoryChips.getCheckedChipId();

        if (checkedId == R.id.chipHistorical) return CategoryMapper.HISTORICAL;
        if (checkedId == R.id.chipCultural) return CategoryMapper.CULTURAL;
        if (checkedId == R.id.chipNatural) return CategoryMapper.NATURAL;
        return null;
    }
}