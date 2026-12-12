package com.example.traveler;

import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Admin: add a trip, or edit or delete one. */
public class AdminTripEditActivity extends AppCompatActivity {

    /** Leave out (or 0) to add a new trip. */
    public static final String EXTRA_ID = "trip_id";

    private static final TravelMode[] MODES = TravelMode.values();
    private static final Pattern TIME = Pattern.compile("^([01]?\\d|2[0-3]):([0-5]\\d)$");

    private AdminTrip trip;
    private Spinner modeSpinner;
    private Spinner fromSpinner;
    private Spinner toSpinner;
    private EditText operatorEdit;
    private EditText classEdit;
    private EditText departEdit;
    private EditText arriveEdit;
    private EditText priceEdit;
    private EditText dateEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isAdmin(this)) {
            finish();
            return;
        }
        int id = getIntent().getIntExtra(EXTRA_ID, 0);
        if (id == 0) {
            trip = new AdminTrip();
        } else {
            trip = new AdminTripRepository(this).get(id);
            if (trip == null) {
                finish();
                return;
            }
        }

        boolean bangla = LanguageManager.isBangla(this);
        String[] modeNames = new String[MODES.length];
        for (int i = 0; i < MODES.length; i++) modeNames[i] = getString(MODES[i].labelResId);
        String[] cityNames = new String[TravelPlaces.ALL.size()];
        for (int i = 0; i < cityNames.length; i++) cityNames[i] = TravelPlaces.ALL.get(i).getName(bangla);

        LinearLayout form = AdminUi.formScreen(this, R.string.admin_trip_details);
        modeSpinner = AdminUi.spinner(this, form, modeNames);
        AdminUi.note(this, form, R.string.travel_from);
        fromSpinner = AdminUi.spinner(this, form, cityNames);
        AdminUi.note(this, form, R.string.travel_to);
        toSpinner = AdminUi.spinner(this, form, cityNames);
        int text = InputType.TYPE_CLASS_TEXT;
        operatorEdit = AdminUi.field(this, form, R.string.admin_trip_operator, text);
        classEdit = AdminUi.field(this, form, R.string.admin_trip_class, text);
        departEdit = AdminUi.field(this, form, R.string.admin_trip_depart, text);
        arriveEdit = AdminUi.field(this, form, R.string.admin_trip_arrive, text);
        priceEdit = AdminUi.field(this, form, R.string.admin_trip_price, InputType.TYPE_CLASS_NUMBER);
        dateEdit = AdminUi.field(this, form, R.string.admin_trip_date, text);

        if (id == 0) {
            toSpinner.setSelection(1);
        } else {
            modeSpinner.setSelection(TravelMode.valueOf(trip.mode).ordinal());
            for (int i = 0; i < TravelPlaces.ALL.size(); i++) {
                if (TravelPlaces.ALL.get(i).nameEn.equals(trip.fromEn)) fromSpinner.setSelection(i);
                if (TravelPlaces.ALL.get(i).nameEn.equals(trip.toEn)) toSpinner.setSelection(i);
            }
            operatorEdit.setText(trip.operator);
            classEdit.setText(trip.className);
            departEdit.setText(TravelFormat.time(trip.departMin));
            arriveEdit.setText(TravelFormat.time(trip.arriveMin));
            priceEdit.setText(String.valueOf(trip.price));
            dateEdit.setText(trip.dateKey);
        }

        AdminUi.button(this, form, R.string.panel_save, v -> save());
        if (id != 0) AdminUi.button(this, form, R.string.panel_delete, v -> confirmDelete());
    }

    private void save() {
        String operator = AdminUi.text(operatorEdit);
        if (operator.isEmpty()) {
            operatorEdit.setError(getString(R.string.panel_required));
            return;
        }
        int from = fromSpinner.getSelectedItemPosition();
        int to = toSpinner.getSelectedItemPosition();
        if (from == to) {
            Toast.makeText(this, R.string.admin_trip_same_city, Toast.LENGTH_LONG).show();
            return;
        }
        int depart = parseTime(AdminUi.text(departEdit));
        if (depart < 0) {
            departEdit.setError(getString(R.string.admin_trip_bad_time));
            return;
        }
        int arrive = parseTime(AdminUi.text(arriveEdit));
        if (arrive < 0) {
            arriveEdit.setError(getString(R.string.admin_trip_bad_time));
            return;
        }
        if (arrive <= depart) arrive += 1440;   // arrives the next day

        int price;
        try {
            price = Integer.parseInt(AdminUi.text(priceEdit));
        } catch (NumberFormatException e) {
            price = 0;
        }
        if (price <= 0) {
            priceEdit.setError(getString(R.string.admin_bad_number));
            return;
        }
        String date = AdminUi.text(dateEdit);
        if (!date.isEmpty() && !isValidDate(date)) {
            dateEdit.setError(getString(R.string.admin_trip_bad_date));
            return;
        }

        trip.mode = MODES[modeSpinner.getSelectedItemPosition()].name();
        trip.fromEn = TravelPlaces.ALL.get(from).nameEn;
        trip.toEn = TravelPlaces.ALL.get(to).nameEn;
        trip.operator = operator;
        trip.className = AdminUi.text(classEdit);
        trip.departMin = depart;
        trip.arriveMin = arrive;
        trip.price = price;
        trip.dateKey = date;

        if (new AdminTripRepository(this).save(trip)) {
            Toast.makeText(this, R.string.panel_saved, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.panel_save_failed, Toast.LENGTH_LONG).show();
        }
    }

    /** Minutes after midnight, or -1 if the text is not like 08:30. */
    private static int parseTime(String text) {
        Matcher m = TIME.matcher(text);
        if (!m.matches()) return -1;
        return Integer.parseInt(m.group(1)) * 60 + Integer.parseInt(m.group(2));
    }

    // Exactly yyyy-MM-dd, because the Travel screen compares dates as text
    private static boolean isValidDate(String text) {
        if (!text.matches("\\d{4}-\\d{2}-\\d{2}")) return false;
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        format.setLenient(false);
        try {
            format.parse(text);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.panel_delete)
                .setMessage(getString(R.string.panel_delete_question, trip.operator))
                .setPositiveButton(R.string.panel_delete, (d, w) -> {
                    new AdminTripRepository(this).delete(trip.id);
                    finish();
                })
                .setNegativeButton(R.string.panel_cancel, null)
                .show();
    }
}