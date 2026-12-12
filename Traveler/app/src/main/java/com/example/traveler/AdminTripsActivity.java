package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/** Admin: the trips the admin made. Tap one to edit or delete it. */
public class AdminTripsActivity extends AppCompatActivity {

    private ArrayAdapter<String> adapter;
    private List<AdminTrip> trips = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isAdmin(this)) {
            finish();
            return;
        }
        AdminUi.ListScreen screen = AdminUi.listScreen(this, R.string.admin_trips);
        AdminUi.button(this, screen.top, R.string.admin_add_trip,
                v -> startActivity(new Intent(this, AdminTripEditActivity.class)));
        AdminUi.note(this, screen.top, R.string.admin_trip_note);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        screen.list.setAdapter(adapter);
        screen.list.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, AdminTripEditActivity.class);
            intent.putExtra(AdminTripEditActivity.EXTRA_ID, trips.get(position).id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter == null) return;
        boolean bangla = LanguageManager.isBangla(this);
        trips = new AdminTripRepository(this).list();
        adapter.clear();
        for (AdminTrip t : trips) {
            adapter.add(getString(TravelMode.valueOf(t.mode).labelResId) + ":  "
                    + TravelFormat.city(t.fromEn, bangla) + " → " + TravelFormat.city(t.toEn, bangla)
                    + "\n" + TravelFormat.time(t.departMin) + "  •  " + t.operator
                    + "  •  " + TravelFormat.price(t.price) + "  •  "
                    + (t.dateKey.isEmpty() ? getString(R.string.admin_trip_every_day) : t.dateKey));
        }
    }
}