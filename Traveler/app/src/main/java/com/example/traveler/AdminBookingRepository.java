package com.example.traveler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

/** All booking requests of all travelers, for the admin. */
public class AdminBookingRepository {

    private final DatabaseHelper helper;

    public AdminBookingRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /** Newest first. */
    public List<Booking> all() {
        List<Booking> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT b.id, b.mode, b.from_city, b.to_city, b.travel_date, b.operator, "
                        + "b.class_name, b.depart_min, b.arrive_min, b.passengers, b.total_price, "
                        + "b.status, u.email FROM bookings b "
                        + "LEFT JOIN users u ON u.id = b.user_id ORDER BY b.id DESC", null)) {
            while (c.moveToNext()) {
                Booking b = new Booking();
                b.id = c.getInt(0);
                b.mode = c.getString(1);
                b.fromEn = c.getString(2);
                b.toEn = c.getString(3);
                b.dateKey = c.getString(4);
                b.operator = c.getString(5);
                b.className = c.getString(6);
                b.departMin = c.getInt(7);
                b.arriveMin = c.getInt(8);
                b.passengers = c.getInt(9);
                b.totalPrice = c.getInt(10);
                b.status = c.getString(11);
                b.userEmail = c.getString(12) == null ? "?" : c.getString(12);
                result.add(b);
            }
        }
        return result;
    }

    public void setStatus(int id, String status) {
        ContentValues values = new ContentValues();
        values.put("status", status);
        helper.getWritableDatabase().update("bookings", values, "id = ?",
                new String[]{String.valueOf(id)});
    }

    public void delete(int id) {
        helper.getWritableDatabase().delete("bookings", "id = ?", new String[]{String.valueOf(id)});
    }
}