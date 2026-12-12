package com.example.traveler;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

/** The admin start screen: one button for each thing the admin can manage. */
public class AdminHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isAdmin(this)) {   // only the admin may open this screen
            finish();
            return;
        }
        LinearLayout form = AdminUi.formScreen(this, R.string.admin_home_title);
        AdminUi.button(this, form, R.string.admin_attractions,
                v -> startActivity(new Intent(this, AdminActivity.class)));
        AdminUi.button(this, form, R.string.admin_hotels,
                v -> startActivity(new Intent(this, AdminHotelsActivity.class)));
        AdminUi.button(this, form, R.string.admin_trips,
                v -> startActivity(new Intent(this, AdminTripsActivity.class)));
        AdminUi.button(this, form, R.string.admin_bookings,
                v -> startActivity(new Intent(this, AdminBookingsActivity.class)));
        AdminUi.button(this, form, R.string.admin_users,
                v -> startActivity(new Intent(this, AdminUsersActivity.class)));
    }
}