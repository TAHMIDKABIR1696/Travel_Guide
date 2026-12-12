package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/** My Travel: the booking requests this traveler saved on this phone. */
public class MyTravelActivity extends AppCompatActivity {

    private BookingRepository repository;
    private ArrayAdapter<Booking> adapter;
    private boolean bangla;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isLoggedIn(this)) {
            Toast.makeText(this, R.string.travel_sign_in_first, Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }
        if (SessionManager.isAdmin(this)) {
            Toast.makeText(this, R.string.travel_admin_cannot, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        setContentView(R.layout.activity_my_travel);
        UiHelper.applyInsets(findViewById(R.id.header), true, false);
        UiHelper.applyInsets(findViewById(R.id.listBookings), false, true);
        bangla = LanguageManager.isBangla(this);
        repository = new BookingRepository(this);

        ListView list = findViewById(R.id.listBookings);
        list.setEmptyView(findViewById(R.id.textNoBookings));
        adapter = new ArrayAdapter<Booking>(this, android.R.layout.simple_list_item_2,
                new ArrayList<>()) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View row = super.getView(position, convertView, parent);
                Booking b = getItem(position);
                ((TextView) row.findViewById(android.R.id.text1)).setText(
                        TravelFormat.city(b.fromEn, bangla) + " → "
                                + TravelFormat.city(b.toEn, bangla));
                ((TextView) row.findViewById(android.R.id.text2)).setText(
                        b.dateKey + "  " + TravelFormat.time(b.departMin) + "  •  "
                                + getString(TravelMode.valueOf(b.mode).labelResId) + "  •  "
                                + b.passengers + "  •  " + TravelFormat.price(b.totalPrice)
                                + "  •  " + getString(TravelFormat.statusLabelResId(b.status)));
                return row;
            }
        };
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> showDetails(adapter.getItem(position)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (repository == null) return;
        adapter.clear();
        adapter.addAll(repository.list());
    }

    private void showDetails(Booking b) {
        String message = TravelFormat.city(b.fromEn, bangla) + " → "
                + TravelFormat.city(b.toEn, bangla) + "\n"
                + b.dateKey + "  " + TravelFormat.time(b.departMin) + " → "
                + TravelFormat.time(b.arriveMin) + (b.arriveMin >= 1440 ? " (+1)" : "") + "\n"
                + getString(TravelMode.valueOf(b.mode).labelResId) + "  •  " + b.operator
                + "  •  " + b.className + "\n"
                + getString(R.string.travel_total, b.passengers, TravelFormat.price(b.totalPrice))
                + "\n\n" + getString(TravelFormat.statusMessageResId(b.status));

        new AlertDialog.Builder(this)
                .setTitle(R.string.travel_booking_title)
                .setMessage(message)
                .setPositiveButton(R.string.common_ok, null)
                .setNegativeButton(R.string.travel_remove, (d, w) -> {
                    repository.remove(b.id);
                    adapter.remove(b);
                })
                .show();
    }
}