package com.example.traveler;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Spinner;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

/** The "Filters" sheet: price range, rating, location and room type. */
public class HotelFilterDialog {

    public interface Listener {
        void onApply(HotelFilter newFilter);
    }

    // Same order as the array "hotel_rating_options" in strings.xml. 0 means "any rating".
    private static final double[] RATING_STEPS = {0, 6, 7, 8, 9};

    // Words that are really used in the room types of the data. The filter looks for the word in the room type.
    private static final String[] ROOM_TYPE_WORDS = {
            "Double", "Twin", "Single", "Suite", "Apartment", "Studio", "Villa",
            "Family", "Deluxe", "Superior", "Standard", "King", "Queen"
    };

    public static void show(Context context, HotelFilter current,
                            List<String> locations, Listener listener) {
        BottomSheetDialog dialog = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_hotel_filters, null);
        dialog.setContentView(view);

        TextInputLayout minPriceLayout = view.findViewById(R.id.layoutMinPrice);
        TextInputLayout maxPriceLayout = view.findViewById(R.id.layoutMaxPrice);
        TextInputEditText minPriceEdit = view.findViewById(R.id.editMinPrice);
        TextInputEditText maxPriceEdit = view.findViewById(R.id.editMaxPrice);
        Spinner ratingSpinner = view.findViewById(R.id.spinnerRating);
        AutoCompleteTextView locationEdit = view.findViewById(R.id.editFilterLocation);
        Spinner roomTypeSpinner = view.findViewById(R.id.spinnerRoomType);

        // ----- Rating spinner -----
        ArrayAdapter<CharSequence> ratingAdapter = ArrayAdapter.createFromResource(
                context, R.array.hotel_rating_options, android.R.layout.simple_spinner_item);
        ratingAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ratingSpinner.setAdapter(ratingAdapter);

        // ----- Room type spinner -----
        List<String> roomTypeOptions = new ArrayList<>();
        roomTypeOptions.add(context.getString(R.string.filter_any_room_type));
        for (String word : ROOM_TYPE_WORDS) roomTypeOptions.add(word);
        ArrayAdapter<String> roomTypeAdapter = new ArrayAdapter<>(
                context, android.R.layout.simple_spinner_item, roomTypeOptions);
        roomTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roomTypeSpinner.setAdapter(roomTypeAdapter);

        // ----- Location suggestions -----
        locationEdit.setAdapter(new ArrayAdapter<>(
                context, android.R.layout.simple_dropdown_item_1line, locations));
        locationEdit.setThreshold(1);

        // ----- Show the current filters -----
        minPriceEdit.setText(numberToText(current.minPrice));
        maxPriceEdit.setText(numberToText(current.maxPrice));
        locationEdit.setText(current.locationText);
        ratingSpinner.setSelection(ratingStepIndex(current.minRating));
        roomTypeSpinner.setSelection(roomTypeIndex(current.roomTypeText));

        // ----- Buttons -----
        view.findViewById(R.id.buttonFilterClear).setOnClickListener(v -> {
            HotelFilter cleared = current.copy();
            cleared.clearFilters();
            listener.onApply(cleared);
            dialog.dismiss();
        });

        view.findViewById(R.id.buttonFilterApply).setOnClickListener(v -> {
            minPriceLayout.setError(null);
            maxPriceLayout.setError(null);

            String minText = getText(minPriceEdit).trim();
            String maxText = getText(maxPriceEdit).trim();
            Double minPrice = textToNumber(minText);
            Double maxPrice = textToNumber(maxText);

            boolean valid = true;
            if (!minText.isEmpty() && minPrice == null) {
                minPriceLayout.setError(context.getString(R.string.filter_error_number));
                valid = false;
            }
            if (!maxText.isEmpty() && maxPrice == null) {
                maxPriceLayout.setError(context.getString(R.string.filter_error_number));
                valid = false;
            }
            if (valid && minPrice != null && maxPrice != null && minPrice > maxPrice) {
                maxPriceLayout.setError(context.getString(R.string.filter_error_range));
                valid = false;
            }
            if (!valid) return;

            HotelFilter result = current.copy();
            result.minPrice = minPrice;
            result.maxPrice = maxPrice;
            double ratingStep = RATING_STEPS[ratingSpinner.getSelectedItemPosition()];
            result.minRating = ratingStep > 0 ? ratingStep : null;
            result.locationText = locationEdit.getText().toString().trim();
            int roomTypePosition = roomTypeSpinner.getSelectedItemPosition();
            result.roomTypeText = roomTypePosition == 0 ? "" : ROOM_TYPE_WORDS[roomTypePosition - 1];

            listener.onApply(result);
            dialog.dismiss();
        });

        dialog.show();

        // Open the sheet fully, so all fields are visible on small screens
        BottomSheetBehavior<?> behavior = dialog.getBehavior();
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        behavior.setSkipCollapsed(true);
    }

    // ---------- Inside ----------

    private static int ratingStepIndex(Double minRating) {
        if (minRating == null) return 0;
        for (int i = 0; i < RATING_STEPS.length; i++) {
            if (RATING_STEPS[i] == minRating) return i;
        }
        return 0;
    }

    private static int roomTypeIndex(String roomTypeText) {
        for (int i = 0; i < ROOM_TYPE_WORDS.length; i++) {
            if (ROOM_TYPE_WORDS[i].equalsIgnoreCase(roomTypeText.trim())) return i + 1;
        }
        return 0;
    }

    private static String numberToText(Double number) {
        if (number == null) return "";
        if (number == Math.floor(number)) return String.valueOf(number.longValue());
        return String.valueOf(number);
    }

    // Returns null for empty text and for texts that are not a valid positive number
    private static Double textToNumber(String text) {
        if (text.isEmpty()) return null;
        try {
            double value = Double.parseDouble(text);
            if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) return null;
            return value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String getText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }
}