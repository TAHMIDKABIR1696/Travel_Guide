package com.example.traveler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The admin's changes to the hotels. The CSV file is never touched. Every change is a row in the
 * table "hotel_changes" that is laid over the hotels read from the CSV:
 *   edit   = new texts for a CSV hotel (and for its first room offer)
 *   delete = a CSV hotel that is hidden
 *   add    = a new hotel made by the admin
 */
public class AdminHotelRepository {

    /** Hotels made by the admin get ids from this number up, so they never clash with CSV ids. */
    public static final int ADDED_ID_BASE = 100000;

    public static class Fields {
        public String name = "";
        public String location = "";
        public Double rating;          // null = not rated
        public String ratingLabel = "";
        public Integer reviews;        // null = unknown
        public String roomType = "";
        public String bedType = "";
        public Double price;           // null = no price

        public static Fields fromHotel(Hotel hotel) {
            Fields fields = new Fields();
            fields.name = hotel.name;
            fields.location = hotel.location;
            fields.rating = hotel.rating;
            fields.ratingLabel = hotel.ratingLabel;
            fields.reviews = hotel.reviewCount;
            if (!hotel.rooms.isEmpty()) {
                HotelRoom room = hotel.rooms.get(0);
                fields.roomType = room.roomType;
                fields.bedType = room.bedType;
                fields.price = room.price;
            }
            return fields;
        }
    }

    private final DatabaseHelper helper;
    private final Context appContext;

    public AdminHotelRepository(Context context) {
        appContext = context.getApplicationContext();
        helper = DatabaseHelper.getInstance(context);
    }

    // ---------- Used by HotelRepository when it loads the hotels ----------

    /** Lays the admin's changes over the hotels read from the CSV. Safe to call in the background. */
    public static HotelCsvParser.ParseResult apply(Context context, HotelCsvParser.ParseResult parsed) {
        Set<Integer> deleted = new HashSet<>();
        Map<Integer, Fields> edits = new HashMap<>();
        Map<Integer, Fields> added = new LinkedHashMap<>();   // table row id -> fields

        SQLiteDatabase db = DatabaseHelper.getInstance(context).getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id, csv_id, action, name, location, rating, "
                + "rating_label, reviews, room_type, bed_type, price "
                + "FROM hotel_changes ORDER BY id", null)) {
            while (c.moveToNext()) {
                int rowId = c.getInt(0);
                int csvId = c.getInt(1);
                String action = c.getString(2);
                if ("delete".equals(action)) {
                    deleted.add(csvId);
                } else if ("edit".equals(action)) {
                    edits.put(csvId, read(c));
                } else {
                    added.put(rowId, read(c));
                }
            }
        }
        if (deleted.isEmpty() && edits.isEmpty() && added.isEmpty()) return parsed;

        List<Hotel> result = new ArrayList<>();
        for (Hotel hotel : parsed.hotels) {
            if (deleted.contains(hotel.id)) continue;
            Fields edit = edits.get(hotel.id);
            result.add(edit == null ? hotel : edited(hotel, edit));
        }
        for (Map.Entry<Integer, Fields> entry : added.entrySet()) {
            Fields f = entry.getValue();
            List<HotelRoom> rooms = new ArrayList<>();
            rooms.add(new HotelRoom(f.roomType, f.bedType, f.price, null));
            result.add(new Hotel(ADDED_ID_BASE + entry.getKey(), f.name, f.location, f.rating,
                    f.ratingLabel, f.reviews, rooms));
        }
        return new HotelCsvParser.ParseResult(result, parsed.dataRows, parsed.duplicateRows,
                parsed.skippedRows);
    }

    // The first room offer gets the new room texts and price. The other rooms stay as they are.
    private static Hotel edited(Hotel hotel, Fields f) {
        List<HotelRoom> rooms = new ArrayList<>(hotel.rooms);
        Double oldScore = rooms.isEmpty() ? null : rooms.get(0).roomScore;
        HotelRoom newRoom = new HotelRoom(f.roomType, f.bedType, f.price, oldScore);
        if (rooms.isEmpty()) {
            rooms.add(newRoom);
        } else {
            rooms.set(0, newRoom);
        }
        return new Hotel(hotel.id, f.name, f.location, f.rating, f.ratingLabel, f.reviews, rooms);
    }

    private static Fields read(Cursor c) {
        Fields f = new Fields();
        f.name = text(c, 3);
        f.location = text(c, 4);
        f.rating = c.isNull(5) ? null : c.getDouble(5);
        f.ratingLabel = text(c, 6);
        f.reviews = c.isNull(7) ? null : c.getInt(7);
        f.roomType = text(c, 8);
        f.bedType = text(c, 9);
        f.price = c.isNull(10) ? null : c.getDouble(10);
        return f;
    }

    private static String text(Cursor c, int column) {
        String value = c.getString(column);
        return value == null ? "" : value;
    }

    // ---------- Changes made by the admin screens ----------

    public void add(Fields fields) {
        insert(0, "add", fields);
        changed();
    }

    /** Edits a hotel of the CSV. */
    public void saveEdit(int csvId, Fields fields) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete("hotel_changes", "csv_id = ? AND action = 'edit'", new String[]{String.valueOf(csvId)});
        insert(csvId, "edit", fields);
        changed();
    }

    /** Edits a hotel that the admin made earlier. */
    public void updateAdded(int hotelId, Fields fields) {
        helper.getWritableDatabase().update("hotel_changes", values(0, "add", fields),
                "id = ? AND action = 'add'", new String[]{String.valueOf(hotelId - ADDED_ID_BASE)});
        changed();
    }

    /** Deletes any hotel: a CSV hotel is hidden, an added hotel is removed. */
    public void delete(int hotelId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        if (hotelId >= ADDED_ID_BASE) {
            db.delete("hotel_changes", "id = ? AND action = 'add'",
                    new String[]{String.valueOf(hotelId - ADDED_ID_BASE)});
        } else {
            db.delete("hotel_changes", "csv_id = ?", new String[]{String.valueOf(hotelId)});
            insert(hotelId, "delete", new Fields());
        }
        changed();
    }

    /** Removes the admin's edit of a CSV hotel, so the original texts come back. */
    public void restoreOriginal(int csvId) {
        helper.getWritableDatabase().delete("hotel_changes", "csv_id = ? AND action = 'edit'",
                new String[]{String.valueOf(csvId)});
        changed();
    }

    /** Brings back every CSV hotel that the admin deleted. */
    public void restoreDeleted() {
        helper.getWritableDatabase().delete("hotel_changes", "action = 'delete'", null);
        changed();
    }

    private void insert(int csvId, String action, Fields fields) {
        helper.getWritableDatabase().insert("hotel_changes", null, values(csvId, action, fields));
    }

    private static ContentValues values(int csvId, String action, Fields f) {
        ContentValues v = new ContentValues();
        v.put("csv_id", csvId);
        v.put("action", action);
        v.put("name", f.name);
        v.put("location", f.location);
        if (f.rating == null) v.putNull("rating"); else v.put("rating", f.rating);
        v.put("rating_label", f.ratingLabel);
        if (f.reviews == null) v.putNull("reviews"); else v.put("reviews", f.reviews);
        v.put("room_type", f.roomType);
        v.put("bed_type", f.bedType);
        if (f.price == null) v.putNull("price"); else v.put("price", f.price);
        return v;
    }

    // The hotel screens must read the hotels again
    private void changed() {
        HotelRepository.getInstance(appContext).invalidate();
    }
}