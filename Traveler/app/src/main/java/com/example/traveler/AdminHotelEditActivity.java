package com.example.traveler;

import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/** Admin: add a hotel, or edit or delete one. Only the first room offer is edited. */
public class AdminHotelEditActivity extends AppCompatActivity {

    /** Leave out (or 0) to add a new hotel. */
    public static final String EXTRA_HOTEL_ID = "hotel_id";

    private int hotelId;
    private Hotel hotel;
    private EditText nameEdit;
    private EditText locationEdit;
    private EditText ratingEdit;
    private EditText labelEdit;
    private EditText reviewsEdit;
    private EditText roomEdit;
    private EditText bedEdit;
    private EditText priceEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isAdmin(this)) {
            finish();
            return;
        }
        hotelId = getIntent().getIntExtra(EXTRA_HOTEL_ID, 0);
        if (hotelId != 0) {
            hotel = HotelRepository.getInstance(this).getHotel(hotelId);
            if (hotel == null) {   // the list was not loaded
                finish();
                return;
            }
        }

        LinearLayout form = AdminUi.formScreen(this, R.string.admin_hotel_details);
        int text = InputType.TYPE_CLASS_TEXT;
        int decimal = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL;
        nameEdit = AdminUi.field(this, form, R.string.admin_hotel_name, text);
        locationEdit = AdminUi.field(this, form, R.string.admin_hotel_location, text);
        ratingEdit = AdminUi.field(this, form, R.string.admin_hotel_rating, decimal);
        labelEdit = AdminUi.field(this, form, R.string.admin_hotel_rating_label, text);
        reviewsEdit = AdminUi.field(this, form, R.string.admin_hotel_reviews,
                InputType.TYPE_CLASS_NUMBER);
        AdminUi.note(this, form, R.string.admin_hotel_room_note);
        roomEdit = AdminUi.field(this, form, R.string.admin_hotel_room_type, text);
        bedEdit = AdminUi.field(this, form, R.string.admin_hotel_bed_type, text);
        priceEdit = AdminUi.field(this, form, R.string.admin_hotel_price, decimal);

        if (hotel != null) fill(AdminHotelRepository.Fields.fromHotel(hotel));

        AdminUi.button(this, form, R.string.panel_save, v -> save());
        if (hotel != null) {
            if (hotelId < AdminHotelRepository.ADDED_ID_BASE) {
                AdminUi.button(this, form, R.string.admin_restore_original, v -> {
                    new AdminHotelRepository(this).restoreOriginal(hotelId);
                    finish();
                });
            }
            AdminUi.button(this, form, R.string.panel_delete, v -> confirmDelete());
        }
    }

    private void fill(AdminHotelRepository.Fields f) {
        nameEdit.setText(f.name);
        locationEdit.setText(f.location);
        if (f.rating != null) ratingEdit.setText(String.valueOf(f.rating));
        labelEdit.setText(f.ratingLabel);
        if (f.reviews != null) reviewsEdit.setText(String.valueOf(f.reviews));
        roomEdit.setText(f.roomType);
        bedEdit.setText(f.bedType);
        if (f.price != null) priceEdit.setText(String.valueOf(f.price));
    }

    private void save() {
        AdminHotelRepository.Fields f = new AdminHotelRepository.Fields();
        f.name = AdminUi.text(nameEdit);
        if (f.name.isEmpty()) {
            nameEdit.setError(getString(R.string.panel_required));
            return;
        }
        f.location = AdminUi.text(locationEdit);
        f.ratingLabel = AdminUi.text(labelEdit);
        f.roomType = AdminUi.text(roomEdit);
        f.bedType = AdminUi.text(bedEdit);

        try {
            f.rating = number(ratingEdit, HotelConfig.MAX_RATING);
        } catch (NumberFormatException e) {
            ratingEdit.setError(getString(R.string.admin_bad_number));
            return;
        }
        try {
            Double reviews = number(reviewsEdit, 100000000);
            f.reviews = reviews == null ? null : (int) Math.round(reviews);
        } catch (NumberFormatException e) {
            reviewsEdit.setError(getString(R.string.admin_bad_number));
            return;
        }
        try {
            f.price = number(priceEdit, 1e12);
        } catch (NumberFormatException e) {
            priceEdit.setError(getString(R.string.admin_bad_number));
            return;
        }

        AdminHotelRepository repository = new AdminHotelRepository(this);
        if (hotel == null) {
            repository.add(f);
        } else if (hotelId >= AdminHotelRepository.ADDED_ID_BASE) {
            repository.updateAdded(hotelId, f);
        } else {
            repository.saveEdit(hotelId, f);
        }
        Toast.makeText(this, R.string.panel_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    /** Empty text gives null. Anything that is not a number from 0 to max throws. */
    private static Double number(EditText edit, double max) {
        String text = AdminUi.text(edit);
        if (text.isEmpty()) return null;
        double value = Double.parseDouble(text);
        if (Double.isNaN(value) || value < 0 || value > max) throw new NumberFormatException();
        return value;
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.panel_delete)
                .setMessage(getString(R.string.panel_delete_question, hotel.name))
                .setPositiveButton(R.string.panel_delete, (d, w) -> {
                    new AdminHotelRepository(this).delete(hotelId);
                    finish();
                })
                .setNegativeButton(R.string.panel_cancel, null)
                .show();
    }
}