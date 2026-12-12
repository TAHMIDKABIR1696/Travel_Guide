package com.example.traveler;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

/** Travel: pick bus, train or plane, two cities, a date and passengers, then see SAMPLE trips. */
public class TravelActivity extends AppCompatActivity {

    /** Optional: English name of the city to travel to (used by the search screen). */
    public static final String EXTRA_TO = "to_city";

    private boolean bangla;
    private TravelMode mode = TravelMode.BUS;
    private final Calendar date = Calendar.getInstance();

    private Spinner fromSpinner;
    private Spinner toSpinner;
    private Spinner passengerSpinner;
    private Button dateButton;
    private Button prevDayButton;
    private TextView messageText;
    private ArrayAdapter<TravelOption> adapter;
    private boolean searched = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_travel);
        UiHelper.applyInsets(findViewById(R.id.header), true, false);
        UiHelper.applyInsets(findViewById(R.id.content), false, true);
        bangla = LanguageManager.isBangla(this);

        ListView list = findViewById(R.id.content);
        View form = getLayoutInflater().inflate(R.layout.header_travel, list, false);
        list.addHeaderView(form, null, false);

        fromSpinner = form.findViewById(R.id.spinnerFrom);
        toSpinner = form.findViewById(R.id.spinnerTo);
        passengerSpinner = form.findViewById(R.id.spinnerPassengers);
        dateButton = form.findViewById(R.id.buttonDate);
        prevDayButton = form.findViewById(R.id.buttonPrevDay);
        messageText = form.findViewById(R.id.textTravelMessage);

        List<String> names = new ArrayList<>();
        for (TravelPlaces.Place place : TravelPlaces.ALL) names.add(place.getName(bangla));
        fromSpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, names));
        toSpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, names));
        toSpinner.setSelection(1);

        String wantedTo = getIntent().getStringExtra(EXTRA_TO);
        for (int i = 0; wantedTo != null && i < TravelPlaces.ALL.size(); i++) {
            if (TravelPlaces.ALL.get(i).nameEn.equals(wantedTo)) {
                if (i == 0) fromSpinner.setSelection(1);   // keep From and To different
                toSpinner.setSelection(i);
            }
        }

        List<String> counts = new ArrayList<>();
        for (int i = 1; i <= 9; i++) counts.add(String.valueOf(i));
        passengerSpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, counts));

        ((RadioGroup) form.findViewById(R.id.groupMode)).setOnCheckedChangeListener((g, id) -> {
            mode = id == R.id.radioTrain ? TravelMode.TRAIN
                    : id == R.id.radioAir ? TravelMode.AIR : TravelMode.BUS;
            clearResults();
        });

        form.findViewById(R.id.buttonSwap).setOnClickListener(v -> {
            int from = fromSpinner.getSelectedItemPosition();
            fromSpinner.setSelection(toSpinner.getSelectedItemPosition());
            toSpinner.setSelection(from);
        });
        prevDayButton.setOnClickListener(v -> moveDate(-1));
        form.findViewById(R.id.buttonNextDay).setOnClickListener(v -> moveDate(1));
        dateButton.setOnClickListener(v -> pickDate());
        form.findViewById(R.id.buttonSearchTrips).setOnClickListener(v -> search());
        form.findViewById(R.id.buttonMyTravel).setOnClickListener(v ->
                startActivity(new Intent(this, MyTravelActivity.class)));

        adapter = new ArrayAdapter<TravelOption>(this, android.R.layout.simple_list_item_2,
                new ArrayList<>()) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View row = super.getView(position, convertView, parent);
                TravelOption o = getItem(position);
                ((TextView) row.findViewById(android.R.id.text1)).setText(
                        o.operator + "  •  " + o.className);
                ((TextView) row.findViewById(android.R.id.text2)).setText(
                        TravelFormat.time(o.departMin) + " → " + TravelFormat.arrival(o)
                                + "  •  " + TravelFormat.duration(o) + "\n"
                                + getString(R.string.travel_price_each,
                                TravelFormat.price(o.pricePerPerson)));
                return row;
            }
        };
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Object item = parent.getItemAtPosition(position);
            if (item instanceof TravelOption) confirm((TravelOption) item);
        });

        showDate();
    }

    // ---------- Date ----------

    private void moveDate(int days) {
        date.add(Calendar.DAY_OF_MONTH, days);
        showDate();
        if (searched) search();
    }

    private void pickDate() {
        DatePickerDialog dialog = new DatePickerDialog(this, (picker, y, m, d) -> {
            date.set(y, m, d);
            showDate();
            if (searched) search();
        }, date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(startOfToday().getTimeInMillis());
        dialog.show();
    }

    private static Calendar startOfToday() {
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        return today;
    }

    private void showDate() {
        dateButton.setText(DateFormat.getMediumDateFormat(this).format(date.getTime()));
        prevDayButton.setEnabled(TravelFormat.dateKey(date)
                .compareTo(TravelFormat.dateKey(startOfToday())) > 0);
    }

    // ---------- Search ----------

    private void clearResults() {
        searched = false;
        adapter.clear();
        messageText.setText(R.string.travel_sample_notice);
    }

    private void search() {
        TravelPlaces.Place from = TravelPlaces.ALL.get(fromSpinner.getSelectedItemPosition());
        TravelPlaces.Place to = TravelPlaces.ALL.get(toSpinner.getSelectedItemPosition());
        searched = true;
        adapter.clear();

        if (from.nameEn.equals(to.nameEn)) {
            messageText.setText(R.string.travel_same_city);
            return;
        }
        String dateKey = TravelFormat.dateKey(date);
        List<TravelOption> found = new ArrayList<>(
                SampleTravelProvider.search(mode, from.nameEn, to.nameEn, dateKey));
        // the trips made by the admin are shown together with the sample trips
        found.addAll(AdminTripRepository.matching(this, mode, from.nameEn, to.nameEn, dateKey));
        Collections.sort(found, (a, b) -> Integer.compare(a.departMin, b.departMin));
        if (found.isEmpty()) {
            messageText.setText(getString(R.string.travel_none, getString(mode.labelResId)));
            return;
        }
        messageText.setText(R.string.travel_sample_notice);
        adapter.addAll(found);
    }

    // ---------- Saving a booking request ----------

    private void confirm(TravelOption option) {
        int passengers = passengerSpinner.getSelectedItemPosition() + 1;
        String message = TravelFormat.city(option.fromEn, bangla) + " → "
                + TravelFormat.city(option.toEn, bangla) + "\n"
                + option.dateKey + "  " + TravelFormat.time(option.departMin) + " → "
                + TravelFormat.arrival(option) + "\n"
                + option.operator + "  •  " + option.className + "\n"
                + getString(R.string.travel_total, passengers,
                TravelFormat.price(option.pricePerPerson * passengers)) + "\n\n"
                + getString(R.string.travel_request_note);

        new AlertDialog.Builder(this)
                .setTitle(R.string.travel_save_title)
                .setMessage(message)
                .setPositiveButton(R.string.travel_save_button, (d, w) -> saveRequest(option, passengers))
                .setNegativeButton(R.string.panel_cancel, null)
                .show();
    }

    private void saveRequest(TravelOption option, int passengers) {
        if (!SessionManager.isLoggedIn(this)) {
            Toast.makeText(this, R.string.travel_sign_in_first, Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, AuthActivity.class));
            return;
        }
        if (SessionManager.isAdmin(this)) {
            Toast.makeText(this, R.string.travel_admin_cannot, Toast.LENGTH_LONG).show();
            return;
        }
        if (new BookingRepository(this).add(option, passengers)) {
            Toast.makeText(this, R.string.travel_saved, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MyTravelActivity.class));
        } else {
            Toast.makeText(this, R.string.panel_save_failed, Toast.LENGTH_LONG).show();
        }
    }
}