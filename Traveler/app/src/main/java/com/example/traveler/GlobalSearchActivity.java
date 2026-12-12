package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/** Searches attractions, hotels and travel destinations at the same time. */
public class GlobalSearchActivity extends AppCompatActivity {

    public static final String EXTRA_QUERY = "query";
    public static final String EXTRA_IN_ATTRACTIONS = "in_attractions";
    public static final String EXTRA_IN_HOTELS = "in_hotels";
    public static final String EXTRA_IN_DESTINATIONS = "in_destinations";

    // Same district as the Explore list
    private static final String DISTRICT = "Dhaka";
    private static final int MAX_PER_SECTION = 8;

    private boolean searchAttractions;
    private boolean searchHotels;
    private boolean searchDestinations;
    private boolean bangla;

    private AttractionRepository attractionRepository;
    private List<Hotel> hotels = null;   // null until the hotel file is loaded

    private EditText searchEdit;
    private ListView listView;
    private TextView stateText;
    private SearchResultAdapter adapter;

    private final HotelRepository.Callback hotelCallback = new HotelRepository.Callback() {
        @Override
        public void onLoaded(List<Hotel> loadedHotels) {
            hotels = loadedHotels;
            search();   // the hotels can now appear in the results
        }

        @Override
        public void onError(HotelRepository.LoadError error) {
            // The other sections still work, so there is nothing to show here
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_global_search);

        UiHelper.applyInsets(findViewById(R.id.header), true, false);

        Intent intent = getIntent();
        searchAttractions = intent.getBooleanExtra(EXTRA_IN_ATTRACTIONS, true);
        searchHotels = intent.getBooleanExtra(EXTRA_IN_HOTELS, true);
        searchDestinations = intent.getBooleanExtra(EXTRA_IN_DESTINATIONS, true);
        bangla = LanguageManager.isBangla(this);
        attractionRepository = new AttractionRepository(this);

        searchEdit = findViewById(R.id.editGlobalSearch);
        listView = findViewById(R.id.listSearchResults);
        stateText = findViewById(R.id.textSearchState);
        UiHelper.applyInsets(listView, false, true);

        adapter = new SearchResultAdapter(this, new ArrayList<>());
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> openResult(adapter.getItem(position)));

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                search();
            }
        });
        searchEdit.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                ProfileRepository.recordSearch(this, searchEdit.getText().toString());
            }
            return actionId == EditorInfo.IME_ACTION_SEARCH;
        });

        String startQuery = intent.getStringExtra(EXTRA_QUERY);
        if (startQuery != null) {
            searchEdit.setText(startQuery);
            searchEdit.setSelection(startQuery.length());
        }
        search();

        if (searchHotels) {
            HotelRepository.getInstance(this).load(hotelCallback);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        HotelRepository.getInstance(this).cancel(hotelCallback);
    }

    // ---------- Searching ----------

    private void search() {
        String query = searchEdit.getText().toString().trim();
        List<SearchResultRow> rows = new ArrayList<>();

        if (query.isEmpty()) {
            show(rows, getString(R.string.search_type_to_search));
            return;
        }

        if (searchAttractions) {
            List<Attraction> found = attractionRepository.search(DISTRICT, null, query);
            if (!found.isEmpty()) {
                rows.add(SearchResultRow.header(
                        getString(R.string.search_section_attractions, found.size())));
                for (int i = 0; i < found.size() && i < MAX_PER_SECTION; i++) {
                    Attraction attraction = found.get(i);
                    rows.add(SearchResultRow.attraction(attraction.id, attraction.getName(bangla),
                            attraction.getCategoryLabel(this) + "  •  " + attraction.getAreaText(bangla)));
                }
            }
        }

        if (searchHotels && hotels != null) {
            HotelFilter filter = new HotelFilter();
            filter.searchText = query;
            List<HotelListItem> found = filter.apply(hotels);
            if (!found.isEmpty()) {
                rows.add(SearchResultRow.header(
                        getString(R.string.search_section_hotels, found.size())));
                for (int i = 0; i < found.size() && i < MAX_PER_SECTION; i++) {
                    Hotel hotel = found.get(i).hotel;
                    rows.add(SearchResultRow.hotel(hotel.id, hotel.name, hotel.location));
                }
            }
        }

        if (searchDestinations) {
            List<TravelPlaces.Place> found = TravelPlaces.search(query);
            if (!found.isEmpty()) {
                rows.add(SearchResultRow.header(
                        getString(R.string.search_section_destinations, found.size())));
                for (TravelPlaces.Place place : found) {
                    rows.add(SearchResultRow.destination(place.nameEn, place.getName(bangla),
                            getString(R.string.search_destination_subtitle)));
                }
            }
        }

        show(rows, getString(R.string.search_no_results, query));
    }

    private void show(List<SearchResultRow> rows, String emptyMessage) {
        adapter.clear();
        adapter.addAll(rows);

        boolean empty = rows.isEmpty();
        listView.setVisibility(empty ? View.GONE : View.VISIBLE);
        stateText.setVisibility(empty ? View.VISIBLE : View.GONE);
        stateText.setText(emptyMessage);
    }

    // ---------- Opening a result ----------

    private void openResult(SearchResultRow row) {
        ProfileRepository.recordSearch(this, searchEdit.getText().toString());

        switch (row.type) {
            case ATTRACTION: {
                Intent intent = new Intent(this, AttractionDetailActivity.class);
                intent.putExtra(AttractionDetailActivity.EXTRA_ATTRACTION_ID, row.itemId);
                startActivity(intent);
                break;
            }
            case HOTEL: {
                // The hotel list opens with the hotel name already typed in the search box
                Intent intent = new Intent(this, HotelListActivity.class);
                intent.putExtra(HotelListActivity.EXTRA_INITIAL_SEARCH, row.title);
                startActivity(intent);
                break;
            }
            case DESTINATION: {
                Intent intent = new Intent(this, TravelActivity.class);
                intent.putExtra(TravelActivity.EXTRA_TO, row.destinationName);
                startActivity(intent);
                break;
            }
            default:
                break;
        }
    }
}