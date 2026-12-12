package com.example.traveler;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/** The hotel list: search, filters, sorting and hotel cards. Everything works on the phone. */
public class HotelListActivity extends AppCompatActivity {


    /** Optional: text that is typed into the search box when the screen opens. */
    public static final String EXTRA_INITIAL_SEARCH = "initial_search";

    private enum Screen {LOADING, LIST, EMPTY, ERROR}

    private HotelFilter filter = new HotelFilter();
    private List<Hotel> allHotels = new ArrayList<>();
    private List<String> locations = new ArrayList<>();
    private boolean dataLoaded = false;

    private HotelAdapter adapter;
    private EditText searchEdit;
    private ListView listView;
    private ProgressBar progressBar;
    private View stateLayout;
    private TextView stateText;
    private View retryButton;
    private MaterialButton filtersButton;
    private TextView resultCountText;
    private View clearFiltersButton;

    private final HotelRepository.Callback loadCallback = new HotelRepository.Callback() {
        @Override
        public void onLoaded(List<Hotel> hotels) {
            allHotels = hotels;
            locations = HotelRepository.getInstance(HotelListActivity.this).getLocations();
            dataLoaded = true;
            refresh();
        }

        @Override
        public void onError(HotelRepository.LoadError error) {
            int messageResId;
            switch (error) {
                case FILE_MISSING:
                    messageResId = R.string.hotel_error_file_missing;
                    break;
                case NO_HOTELS:
                    messageResId = R.string.hotel_error_no_hotels;
                    break;
                default:
                    messageResId = R.string.hotel_error_read;
                    break;
            }
            showScreen(Screen.ERROR, messageResId);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_list);

        UiHelper.applyInsets(findViewById(R.id.header), true, false);

        searchEdit = findViewById(R.id.editHotelSearch);
        listView = findViewById(R.id.listHotels);
        progressBar = findViewById(R.id.progressHotels);
        stateLayout = findViewById(R.id.layoutHotelState);
        stateText = findViewById(R.id.textHotelState);
        retryButton = findViewById(R.id.buttonRetry);
        filtersButton = findViewById(R.id.buttonFilters);
        resultCountText = findViewById(R.id.textResultCount);
        clearFiltersButton = findViewById(R.id.buttonClearFilters);
        Spinner sortSpinner = findViewById(R.id.spinnerSort);

        UiHelper.applyInsets(listView, false, true);

        // The sample-data notice stays until a verified Dhaka file is used
        findViewById(R.id.textNotice).setVisibility(
                HotelConfig.DATASET_IS_VERIFIED_DHAKA ? View.GONE : View.VISIBLE);

        adapter = new HotelAdapter(this, new ArrayList<>());
        listView.setAdapter(adapter);

        // Sort spinner. The order of the items must match HotelFilter.SortOrder.
        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                this, R.array.hotel_sort_options, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(sortAdapter);
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filter.sortOrder = HotelFilter.SortOrder.values()[position];
                refresh();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                filter.searchText = s.toString();
                refresh();
            }
        });

        filtersButton.setOnClickListener(v ->
                HotelFilterDialog.show(this, filter, locations, newFilter -> {
                    filter = newFilter;
                    refresh();
                }));

        clearFiltersButton.setOnClickListener(v -> {
            filter.clearAll();
            searchEdit.setText("");   // also clears the search box on screen
            refresh();
        });

        retryButton.setOnClickListener(v -> loadHotels());

        listView.setOnItemClickListener((parent, view, position, id) -> {
            HotelListItem clicked = adapter.getItem(position);
            Hotel hotel = clicked.hotel;
            String query = hotel.location.isEmpty() ? hotel.name : hotel.name + ", " + hotel.location;
            MapLauncher.openSearch(this, query);
        });

        String initialSearch = getIntent().getStringExtra(EXTRA_INITIAL_SEARCH);
        if (initialSearch != null) {
            searchEdit.setText(initialSearch);
        }

        loadHotels();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        HotelRepository.getInstance(this).cancel(loadCallback);
    }

    private void loadHotels() {
        showScreen(Screen.LOADING, 0);
        HotelRepository.getInstance(this).load(loadCallback);
    }

    // Applies the search, filters and sort order, then shows the result
    private void refresh() {
        if (!dataLoaded) return;

        List<HotelListItem> results = filter.apply(allHotels);
        adapter.clear();
        adapter.addAll(results);
        listView.setSelection(0);

        int filterCount = filter.activeFilterCount();
        filtersButton.setText(filterCount > 0
                ? getString(R.string.hotel_filters_count, filterCount)
                : getString(R.string.hotel_filters));

        String total = HotelFormatter.formatNumber(allHotels.size());
        resultCountText.setText(filter.isNarrowing()
                ? getString(R.string.hotel_result_count_filtered,
                HotelFormatter.formatNumber(results.size()), total)
                : getString(R.string.hotel_result_count, total));
        clearFiltersButton.setVisibility(filter.isNarrowing() ? View.VISIBLE : View.GONE);

        if (results.isEmpty()) {
            showScreen(Screen.EMPTY, R.string.hotel_empty);
        } else {
            showScreen(Screen.LIST, 0);
        }
    }

    private void showScreen(Screen screen, int messageResId) {
        progressBar.setVisibility(screen == Screen.LOADING ? View.VISIBLE : View.GONE);
        listView.setVisibility(screen == Screen.LIST ? View.VISIBLE : View.GONE);

        boolean showMessage = screen == Screen.EMPTY || screen == Screen.ERROR;
        stateLayout.setVisibility(showMessage ? View.VISIBLE : View.GONE);
        retryButton.setVisibility(screen == Screen.ERROR ? View.VISIBLE : View.GONE);
        if (showMessage) {
            stateText.setText(messageResId);
        }
    }
}