package com.example.traveler;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/** Shows one attraction: image, names, category, location, description and a map button. */
public class AttractionDetailActivity extends AppCompatActivity {

    // The list screen sends the attraction's id using this key
    public static final String EXTRA_ATTRACTION_ID = "attraction_id";

    private Attraction attraction;
    private boolean bangla;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attraction_detail);

        bangla = LanguageManager.isBangla(this);

        int attractionId = getIntent().getIntExtra(EXTRA_ATTRACTION_ID, -1);
        attraction = new AttractionRepository(this).getById(attractionId);

        if (attraction == null) {
            Toast.makeText(this, R.string.attraction_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        setContentView(R.layout.activity_attraction_detail);
        UiHelper.applyInsets(findViewById(R.id.header), true, false);
        UiHelper.applyInsets(findViewById(R.id.scrollContent), false, true);

        showImage();
        showTexts();
        findViewById(R.id.buttonOpenMap).setOnClickListener(v -> openInMaps());
    }

    private void showImage() {
        ImageView imageView = findViewById(R.id.imageAttraction);
        TextView noImageText = findViewById(R.id.textNoImage);
        ImageHelper.showAttractionImage(this, attraction, imageView, noImageText);
    }

    private void showTexts() {
        TextView nameText = findViewById(R.id.textName);
        TextView secondNameText = findViewById(R.id.textSecondName);
        TextView categoryText = findViewById(R.id.textCategory);
        TextView locationText = findViewById(R.id.textLocation);
        TextView coordinatesText = findViewById(R.id.textCoordinates);
        TextView descriptionText = findViewById(R.id.textDescription);

        nameText.setText(attraction.getName(bangla));
        secondNameText.setText(attraction.getSecondName(bangla));
        categoryText.setText(attraction.getCategoryLabel(this));
        locationText.setText(attraction.getAreaText(bangla));

        if (attraction.hasCoordinates) {
            coordinatesText.setText(getString(R.string.detail_coordinates,
                    String.valueOf(attraction.latitude),
                    String.valueOf(attraction.longitude)));
        } else {
            coordinatesText.setText(R.string.detail_no_coordinates);
        }

        String description = attraction.getDescription(bangla);
        if (description.isEmpty()) {
            descriptionText.setText(R.string.detail_no_description);
        } else {
            descriptionText.setText(description);
        }
        categoryText.setText(attraction.getCategoryLabel(this));
        UiHelper.styleCategoryChip(categoryText, attraction.getCategoryColor(this));
    }

    private void openInMaps() {
        Uri mapUri;

        if (attraction.hasCoordinates) {
            // Format from the Google Maps docs: geo:0,0?q=latitude,longitude(label)
            mapUri = Uri.parse("geo:0,0?q=" + attraction.latitude + ","
                    + attraction.longitude + "(" + Uri.encode(attraction.nameEn) + ")");
        } else {
            // No coordinates: search the map by name instead
            String searchQuery = attraction.nameEn + ", " + attraction.upazilaEn + ", "
                    + attraction.districtEn + ", Bangladesh";
            mapUri = Uri.parse("geo:0,0?q=" + Uri.encode(searchQuery));
            Toast.makeText(this, R.string.map_search_by_name, Toast.LENGTH_LONG).show();
        }

        try {
            startActivity(new Intent(Intent.ACTION_VIEW, mapUri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.map_app_not_found, Toast.LENGTH_LONG).show();
        }
    }
}