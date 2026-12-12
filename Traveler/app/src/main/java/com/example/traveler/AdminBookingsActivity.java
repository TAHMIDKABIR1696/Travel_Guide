package com.example.traveler;

import android.os.Bundle;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

/** Admin: every travel request. Tap one to change its status or delete it. */
public class AdminBookingsActivity extends AppCompatActivity {

    private AdminBookingRepository repository;
    private ArrayAdapter<String> adapter;
    private List<Booking> bookings = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isAdmin(this)) {
            finish();
            return;
        }
        repository = new AdminBookingRepository(this);
        AdminUi.ListScreen screen = AdminUi.listScreen(this, R.string.admin_bookings);
        AdminUi.note(this, screen.top, R.string.admin_bookings_note);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        screen.list.setAdapter(adapter);
        screen.list.setOnItemClickListener((parent, view, position, id) -> choose(bookings.get(position)));
        reload();
    }

    private void reload() {
        boolean bangla = LanguageManager.isBangla(this);
        bookings = repository.all();
        adapter.clear();
        for (Booking b : bookings) {
            adapter.add(b.userEmail + "\n" + TravelFormat.city(b.fromEn, bangla) + " → "
                    + TravelFormat.city(b.toEn, bangla) + "  •  " + b.dateKey + " "
                    + TravelFormat.time(b.departMin) + "\n" + b.passengers + "  •  "
                    + TravelFormat.price(b.totalPrice) + "  •  "
                    + getString(TravelFormat.statusLabelResId(b.status)));
        }
    }

    private void choose(Booking booking) {
        String[] options = {
                getString(R.string.admin_set_pending),
                getString(R.string.admin_set_confirmed),
                getString(R.string.admin_set_cancelled),
                getString(R.string.admin_request_delete)
        };
        new AlertDialog.Builder(this)
                .setTitle(booking.userEmail)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) repository.setStatus(booking.id, Booking.STATUS_PENDING);
                    if (which == 1) repository.setStatus(booking.id, Booking.STATUS_CONFIRMED);
                    if (which == 2) repository.setStatus(booking.id, Booking.STATUS_CANCELLED);
                    if (which == 3) repository.delete(booking.id);
                    reload();
                })
                .show();
    }
}