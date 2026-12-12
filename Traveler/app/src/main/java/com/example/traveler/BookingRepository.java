package com.example.traveler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

/** Booking requests saved on this phone, one list per signed-in traveler. */
public class BookingRepository {

    private final DatabaseHelper helper;
    private final String[] userId;

    public BookingRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
        userId = new String[]{String.valueOf(SessionManager.getUserId(context))};
    }

    public boolean add(TravelOption o, int passengers) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId[0]);
        v.put("mode", o.mode.name());
        v.put("from_city", o.fromEn);
        v.put("to_city", o.toEn);
        v.put("travel_date", o.dateKey);
        v.put("operator", o.operator);
        v.put("class_name", o.className);
        v.put("depart_min", o.departMin);
        v.put("arrive_min", o.arriveMin);
        v.put("passengers", passengers);
        v.put("total_price", o.pricePerPerson * passengers);
        return helper.getWritableDatabase().insert("bookings", null, v) != -1;
    }

    /** Soonest travel date first. */
    public List<Booking> list() {
        List<Booking> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT id, mode, from_city, to_city, travel_date, operator, class_name, "
                        + "depart_min, arrive_min, passengers, total_price, status FROM bookings "
                        + "WHERE user_id = ? ORDER BY travel_date ASC, depart_min ASC", userId)) {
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
                result.add(b);
            }
        }
        return result;
    }

    public void remove(int id) {
        helper.getWritableDatabase().delete("bookings", "id = ? AND user_id = ?",
                new String[]{String.valueOf(id), userId[0]});
    }
}