package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import android.widget.ViewFlipper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowInsetsControllerCompat;

import java.util.Calendar;

/**
 * The home screen: greeting, search, four categories,
 * picture slider, popular destinations and bottom navigation.
 */
public class MainActivity extends AppCompatActivity {

    // Same district as the Explore list
    private static final String DISTRICT = "Dhaka";

    private ImageSlider imageSlider;
    private DestinationGrid destinationGrid;

    private TextView greetingText;
    private TextView greetingNameText;
    private EditText searchEdit;

    // What the search covers
    private boolean searchInAttractions = true;
    private boolean searchInHotels = true;
    private boolean searchInDestinations = true;
    private boolean firstResume = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Light status bar icons for the green gradient home screen
        new WindowInsetsControllerCompat(
                getWindow(),
                getWindow().getDecorView()
        ).setAppearanceLightStatusBars(false);

        UiHelper.applyInsets(findViewById(R.id.header), true, false);
        UiHelper.applyInsets(findViewById(R.id.scrollContent), false, true);
        UiHelper.applyInsets(findViewById(R.id.navContainer), false, true);

        greetingText = findViewById(R.id.textGreeting);
        greetingNameText = findViewById(R.id.textGreetingName);
        searchEdit = findViewById(R.id.editHomeSearch);

        setUpHeader();
        setUpSearch();
        setUpCategories();
        setUpSlider();
        setUpDestinations();
        setUpNavigation();
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (imageSlider != null) {
            imageSlider.start();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        showGreeting();   // the name changes after signing in or out
        if (firstResume) {
            firstResume = false;
        } else {
            destinationGrid.load(DISTRICT);   // the admin may have changed the attractions
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (imageSlider != null) {
            imageSlider.stop();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (imageSlider != null) {
            imageSlider.release();
        }

        if (destinationGrid != null) {
            destinationGrid.release();
        }
    }

    // ---------- Header ----------

    private void setUpHeader() {

        findViewById(R.id.locationChip)
                .setOnClickListener(v -> showLocationInfo());

        findViewById(R.id.buttonNotifications)
                .setOnClickListener(v -> showNotifications());
    }

    private void showGreeting() {

        int hour = Calendar.getInstance()
                .get(Calendar.HOUR_OF_DAY);

        int greetingResId;

        switch (GreetingHelper.partOfDay(hour)) {

            case MORNING:
                greetingResId = R.string.greeting_morning;
                break;

            case AFTERNOON:
                greetingResId = R.string.greeting_afternoon;
                break;

            default:
                greetingResId = R.string.greeting_evening;
                break;
        }

        greetingText.setText(greetingResId);

        if (SessionManager.isLoggedIn(this)) {

            greetingNameText.setText(
                    getString(
                            R.string.greeting_name_format,
                            SessionManager.getUserName(this)
                    )
            );

        } else {

            greetingNameText.setText(
                    R.string.greeting_name_default
            );
        }
    }

    private void showLocationInfo() {

        new AlertDialog.Builder(this)
                .setTitle(R.string.home_location_title)
                .setMessage(R.string.home_location_message)
                .setPositiveButton(R.string.common_ok, null)
                .show();
    }

    private void showNotifications() {

        new AlertDialog.Builder(this)
                .setTitle(R.string.home_notifications_title)
                .setMessage(R.string.home_notifications_empty)
                .setPositiveButton(R.string.common_ok, null)
                .show();
    }

    // ---------- Search ----------

    private void setUpSearch() {

        searchEdit.setOnEditorActionListener(
                (v, actionId, event) -> {

                    if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                        openSearch();
                        return true;
                    }

                    return false;
                }
        );

        findViewById(R.id.buttonSearchFilter)
                .setOnClickListener(v -> showSearchScopeDialog());
    }

    private void openSearch() {

        String query = searchEdit.getText().toString().trim();

        // Record the search in the user's profile history
        if (!query.isEmpty()) {
            ProfileRepository.recordSearch(this, query);
        }

        Intent intent = new Intent(this, GlobalSearchActivity.class);

        intent.putExtra(
                GlobalSearchActivity.EXTRA_QUERY,
                query
        );

        intent.putExtra(
                GlobalSearchActivity.EXTRA_IN_ATTRACTIONS,
                searchInAttractions
        );

        intent.putExtra(
                GlobalSearchActivity.EXTRA_IN_HOTELS,
                searchInHotels
        );

        intent.putExtra(
                GlobalSearchActivity.EXTRA_IN_DESTINATIONS,
                searchInDestinations
        );

        startActivity(intent);
    }

    // Search filter dialog
    private void showSearchScopeDialog() {

        String[] labels = {
                getString(R.string.search_scope_attractions),
                getString(R.string.search_scope_hotels),
                getString(R.string.search_scope_destinations)
        };

        boolean[] checked = {
                searchInAttractions,
                searchInHotels,
                searchInDestinations
        };

        new AlertDialog.Builder(this)
                .setTitle(R.string.home_filter_title)

                .setMultiChoiceItems(
                        labels,
                        checked,
                        (dialog, which, isChecked) ->
                                checked[which] = isChecked
                )

                .setPositiveButton(
                        R.string.filter_apply,
                        (dialog, which) -> {

                            boolean anything =
                                    checked[0] ||
                                            checked[1] ||
                                            checked[2];

                            // Keep everything enabled if nothing is selected
                            searchInAttractions = anything
                                    ? checked[0] : true;

                            searchInHotels = anything
                                    ? checked[1] : true;

                            searchInDestinations = anything
                                    ? checked[2] : true;
                        }
                )

                .setNegativeButton(
                        R.string.profile_close,
                        null
                )

                .show();
    }

    // ---------- Categories ----------

    private void setUpCategories() {

        addCategory(
                R.drawable.ic_explore,
                R.string.category_explore,
                v -> startActivity(
                        new Intent(this, AttractionListActivity.class)
                )
        );

        addCategory(
                R.drawable.ic_hotel,
                R.string.category_hotels,
                v -> startActivity(
                        new Intent(this, HotelListActivity.class)
                )
        );

        addCategory(R.drawable.ic_plane, R.string.category_travel,
                v -> startActivity(new Intent(this, TravelActivity.class)));

        addCategory(
                R.drawable.ic_translate,
                R.string.category_translator,
                v -> startActivity(
                        new Intent(this, TranslatorActivity.class)
                )
        );
    }

    private void addCategory(
            int iconResId,
            int labelResId,
            View.OnClickListener onClick
    ) {

        LinearLayout row = findViewById(R.id.categoryRow);

        View tile = LayoutInflater.from(this)
                .inflate(
                        R.layout.item_category_tile,
                        row,
                        false
                );

        ImageView icon = tile.findViewById(
                R.id.imageCategoryIcon
        );

        TextView label = tile.findViewById(
                R.id.textCategoryLabel
        );

        icon.setImageResource(iconResId);
        label.setText(labelResId);

        tile.setOnClickListener(onClick);

        row.addView(tile);
    }

    // ---------- Slider and destinations ----------

    private void setUpSlider() {

        imageSlider = new ImageSlider(
                this,
                findViewById(R.id.cardSlider),
                (ViewFlipper) findViewById(R.id.imageFlipper),
                (LinearLayout) findViewById(R.id.sliderDots)
        );

        imageSlider.load();
    }

    private void setUpDestinations() {

        destinationGrid = new DestinationGrid(
                this,

                (LinearLayout) findViewById(
                        R.id.destinationContainer
                ),

                findViewById(R.id.textDestinationsEmpty),

                attraction -> {

                    Intent intent = new Intent(
                            this,
                            AttractionDetailActivity.class
                    );

                    intent.putExtra(
                            AttractionDetailActivity.EXTRA_ATTRACTION_ID,
                            attraction.id
                    );

                    startActivity(intent);
                }
        );

        destinationGrid.load(DISTRICT);

        findViewById(R.id.textSeeAll)
                .setOnClickListener(v ->
                        startActivity(
                                new Intent(
                                        this,
                                        AttractionListActivity.class
                                )
                        )
                );
    }

    // ---------- Bottom navigation ----------

    private void setUpNavigation() {

        // Explore
        findViewById(R.id.navExplore)
                .setOnClickListener(v ->
                        startActivity(
                                new Intent(
                                        this,
                                        AttractionListActivity.class
                                )
                        )
                );

        // Travel
        findViewById(R.id.navTravel).setOnClickListener(v ->
                startActivity(new Intent(this, MyTravelActivity.class)));

        // Profile
        findViewById(R.id.navProfile)
                .setOnClickListener(v ->
                        ProfileSheet.show(this, this::showGreeting)
                );
    }
}