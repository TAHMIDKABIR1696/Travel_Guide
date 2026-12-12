package com.example.traveler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

/** The trips made by the admin (table admin_trips). */
public class AdminTripRepository {

    private static final String COLUMNS = "id, mode, from_city, to_city, operator, class_name, "
            + "depart_min, arrive_min, price, date_key";

    private final DatabaseHelper helper;

    public AdminTripRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public List<AdminTrip> list() {
        List<AdminTrip> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery("SELECT " + COLUMNS
                + " FROM admin_trips ORDER BY mode, from_city, to_city, depart_min", null)) {
            while (c.moveToNext()) result.add(read(c));
        }
        return result;
    }

    /** Returns null if there is no such trip. */
    public AdminTrip get(int id) {
        try (Cursor c = helper.getReadableDatabase().rawQuery("SELECT " + COLUMNS
                + " FROM admin_trips WHERE id = ?", new String[]{String.valueOf(id)})) {
            return c.moveToFirst() ? read(c) : null;
        }
    }

    /** Adds the trip if its id is 0, otherwise updates it. */
    public boolean save(AdminTrip t) {
        ContentValues v = new ContentValues();
        v.put("mode", t.mode);
        v.put("from_city", t.fromEn);
        v.put("to_city", t.toEn);
        v.put("operator", t.operator);
        v.put("class_name", t.className);
        v.put("depart_min", t.departMin);
        v.put("arrive_min", t.arriveMin);
        v.put("price", t.price);
        v.put("date_key", t.dateKey);
        if (t.id == 0) {
            return helper.getWritableDatabase().insert("admin_trips", null, v) != -1;
        }
        return helper.getWritableDatabase().update("admin_trips", v, "id = ?",
                new String[]{String.valueOf(t.id)}) == 1;
    }

    public void delete(int id) {
        helper.getWritableDatabase().delete("admin_trips", "id = ?", new String[]{String.valueOf(id)});
    }

    /** The admin's trips for one search, as ordinary travel options. */
    public static List<TravelOption> matching(Context context, TravelMode mode, String fromEn,
                                              String toEn, String dateKey) {
        List<TravelOption> result = new ArrayList<>();
        try (Cursor c = DatabaseHelper.getInstance(context).getReadableDatabase().rawQuery(
                "SELECT " + COLUMNS + " FROM admin_trips WHERE mode = ? AND from_city = ? "
                        + "AND to_city = ? AND (date_key = '' OR date_key = ?)",
                new String[]{mode.name(), fromEn, toEn, dateKey})) {
            while (c.moveToNext()) {
                AdminTrip t = read(c);
                result.add(new TravelOption(mode, t.fromEn, t.toEn, dateKey, t.operator,
                        t.className, t.departMin, t.arriveMin, t.price));
            }
        }
        return result;
    }

    private static AdminTrip read(Cursor c) {
        AdminTrip t = new AdminTrip();
        t.id = c.getInt(0);
        t.mode = c.getString(1);
        t.fromEn = c.getString(2);
        t.toEn = c.getString(3);
        t.operator = c.getString(4) == null ? "" : c.getString(4);
        t.className = c.getString(5) == null ? "" : c.getString(5);
        t.departMin = c.getInt(6);
        t.arriveMin = c.getInt(7);
        t.price = c.getInt(8);
        t.dateKey = c.getString(9) == null ? "" : c.getString(9);
        return t;
    }
}