package com.example.traveler;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The "Popular Destinations" grid of the home screen (two cards per row).
 *
 * Pictures come from app/src/main/assets/images/destinations. A picture belongs to a place when its
 * file name is the place name in small letters with underscores, for example lalbagh_fort.jpg.
 * Places that have a picture are shown first. Places without a picture get a green placeholder.
 */
public class DestinationGrid {

    public interface OnDestinationClick {
        void onClick(Attraction attraction);
    }

    private static final String IMAGE_FOLDER = "images";
    private static final String[] EXTENSIONS = {".jpg", ".jpeg", ".png", ".webp"};
    private static final int MAX_DESTINATIONS = 6;
    private static final int SIDE_PADDING_DP = 20;   // same as the padding in activity_main.xml
    private static final int GAP_DP = 12;
    private static final float CARD_HEIGHT_FACTOR = 1.3f;

    private final Context context;
    private final LinearLayout container;
    private final View emptyText;
    private final OnDestinationClick listener;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private boolean released = false;

    public DestinationGrid(Context context, LinearLayout container, View emptyText,
                           OnDestinationClick listener) {
        this.context = context;
        this.container = container;
        this.emptyText = emptyText;
        this.listener = listener;
    }

    /** Reads the places and their pictures in the background, then shows the cards. */
    public void load(String district) {
        final Context appContext = context.getApplicationContext();
        final int cardWidth = computeCardWidth();

        executor.execute(() -> {
            List<Attraction> all = new AttractionRepository(appContext).search(district, null, "");
            Map<String, String> imageFiles = listImageFiles(appContext.getAssets());
            final List<Attraction> chosen = pick(all, imageFiles);

            final Map<Integer, Bitmap> bitmaps = new HashMap<>();
            for (Attraction attraction : chosen) {
                String fileName = findImageFile(attraction.getImageName(), imageFiles);
                if (fileName == null) continue;
                Bitmap bitmap = BitmapLoader.decodeAsset(
                        appContext.getAssets(), IMAGE_FOLDER + "/" + fileName, cardWidth);
                if (bitmap != null) bitmaps.put(attraction.id, bitmap);
            }

            handler.post(() -> {
                if (!released) show(chosen, bitmaps, cardWidth);
            });
        });
    }

    public void release() {
        released = true;
        executor.shutdownNow();
    }

    // ---------- Inside ----------

    private int computeCardWidth() {
        float density = context.getResources().getDisplayMetrics().density;
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int sidePadding = (int) (SIDE_PADDING_DP * density);
        int gap = (int) (GAP_DP * density);
        return (screenWidth - 2 * sidePadding - gap) / 2;
    }

    // Maps normalized slug -> file name for destination pictures in app/src/main/assets/images
    private static Map<String, String> listImageFiles(AssetManager assets) {
        Map<String, String> result = new HashMap<>();
        try {
            String[] fileNames = assets.list(IMAGE_FOLDER);
            if (fileNames == null) return result;

            for (String fileName : fileNames) {
                String lower = fileName.toLowerCase(Locale.ROOT);
                if (lower.startsWith("home")) continue;   // skip home slider pictures

                for (String extension : EXTENSIONS) {
                    if (lower.endsWith(extension)) {
                        String nameWithoutExt = lower.substring(0, lower.length() - extension.length());
                        String slug = nameWithoutExt.replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
                        result.put(slug, fileName);
                        break;
                    }
                }
            }
        } catch (IOException e) {
            // no folder = no pictures
        }
        return result;
    }

    private static String findImageFile(String attractionSlug, Map<String, String> imageFiles) {
        if (attractionSlug == null || attractionSlug.isEmpty()) return null;
        if (imageFiles.containsKey(attractionSlug)) {
            return imageFiles.get(attractionSlug);
        }
        for (Map.Entry<String, String> entry : imageFiles.entrySet()) {
            String imageSlug = entry.getKey();
            if (attractionSlug.startsWith(imageSlug) || imageSlug.startsWith(attractionSlug)) {
                return entry.getValue();
            }
        }
        return null;
    }

    // Places with a picture first, then the others in the order of the data. At most MAX_DESTINATIONS.
    static List<Attraction> pick(List<Attraction> all, Map<String, String> imageFiles) {
        List<Attraction> withPicture = new ArrayList<>();
        List<Attraction> withoutPicture = new ArrayList<>();
        for (Attraction attraction : all) {
            if (findImageFile(attraction.getImageName(), imageFiles) != null) {
                withPicture.add(attraction);
            } else {
                withoutPicture.add(attraction);
            }
        }

        List<Attraction> result = new ArrayList<>(withPicture);
        result.addAll(withoutPicture);
        return result.size() > MAX_DESTINATIONS ? result.subList(0, MAX_DESTINATIONS) : result;
    }

    private void show(List<Attraction> destinations, Map<Integer, Bitmap> bitmaps, int cardWidth) {
        container.removeAllViews();
        emptyText.setVisibility(destinations.isEmpty() ? View.VISIBLE : View.GONE);

        float density = context.getResources().getDisplayMetrics().density;
        int gap = (int) (GAP_DP * density);
        int cardHeight = (int) (cardWidth * CARD_HEIGHT_FACTOR);
        boolean bangla = LanguageManager.isBangla(context);
        LayoutInflater inflater = LayoutInflater.from(context);

        for (int i = 0; i < destinations.size(); i += 2) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.bottomMargin = gap;
            row.setLayoutParams(rowParams);

            for (int column = 0; column < 2; column++) {
                int index = i + column;
                LinearLayout.LayoutParams cardParams =
                        new LinearLayout.LayoutParams(0, cardHeight, 1f);
                if (column == 0) cardParams.setMarginEnd(gap);

                if (index < destinations.size()) {
                    Attraction attraction = destinations.get(index);
                    View card = inflater.inflate(R.layout.item_destination_card, row, false);
                    card.setLayoutParams(cardParams);
                    bindCard(card, attraction, bitmaps.get(attraction.id), bangla);
                    row.addView(card);
                } else {
                    View spacer = new View(context);   // keeps a single last card at half width
                    spacer.setLayoutParams(cardParams);
                    row.addView(spacer);
                }
            }
            container.addView(row);
        }
    }

    private void bindCard(View card, Attraction attraction, Bitmap bitmap, boolean bangla) {
        ((TextView) card.findViewById(R.id.textDestinationName)).setText(attraction.getName(bangla));
        ((TextView) card.findViewById(R.id.textDestinationLocation))
                .setText(attraction.getAreaText(bangla));

        if (bitmap != null) {
            ImageView imageView = card.findViewById(R.id.imageDestination);
            imageView.setImageBitmap(bitmap);
            imageView.setVisibility(View.VISIBLE);
            card.findViewById(R.id.layoutDestinationPlaceholder).setVisibility(View.GONE);
        }

        card.setOnClickListener(v -> listener.onClick(attraction));
    }
}