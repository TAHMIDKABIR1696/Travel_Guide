package com.example.traveler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

/** A traveler's phone numbers, addresses and search history. */
public class ProfileRepository {

    private final DatabaseHelper helper;
    private final String[] userId;

    public ProfileRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
        userId = new String[]{String.valueOf(SessionManager.getUserId(context))};
    }

    /** Returns {phone, second phone, home address, other address}. */
    public String[] loadDetails() {
        String[] details = {"", "", "", ""};
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT phone, phone2, address, address2 FROM user_profiles WHERE user_id = ?",
                userId)) {
            if (cursor.moveToFirst()) {
                for (int i = 0; i < details.length; i++) details[i] = cursor.getString(i);
            }
        }
        return details;
    }

    public void saveDetails(String[] details) {
        ContentValues values = new ContentValues();
        values.put("user_id", userId[0]);
        values.put("phone", details[0]);
        values.put("phone2", details[1]);
        values.put("address", details[2]);
        values.put("address2", details[3]);
        helper.getWritableDatabase().replace("user_profiles", null, values);
    }

    /** Newest first. */
    public List<String> history() {
        List<String> result = new ArrayList<>();
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT query FROM search_history WHERE user_id = ? ORDER BY id DESC LIMIT 50",
                userId)) {
            while (cursor.moveToNext()) result.add(cursor.getString(0));
        }
        return result;
    }

    public void clearHistory() {
        helper.getWritableDatabase().delete("search_history", "user_id = ?", userId);
    }

    /** Call this after a search. Guests and the admin have no history. */
    public static void recordSearch(Context context, String text) {
        String query = text.trim();
        if (query.isEmpty() || !SessionManager.isLoggedIn(context)
                || SessionManager.isAdmin(context)) return;

        ProfileRepository repository = new ProfileRepository(context);
        SQLiteDatabase db = repository.helper.getWritableDatabase();
        // The same search again moves to the top instead of appearing twice
        db.delete("search_history", "user_id = ? AND query = ?",
                new String[]{repository.userId[0], query});
        ContentValues values = new ContentValues();
        values.put("user_id", repository.userId[0]);
        values.put("query", query);
        db.insert("search_history", null, values);
        // Keep only the newest 50 searches of this traveler
        db.execSQL("DELETE FROM search_history WHERE user_id = ? AND id NOT IN ("
                        + "SELECT id FROM search_history WHERE user_id = ? ORDER BY id DESC LIMIT 50)",
                new Object[]{repository.userId[0], repository.userId[0]});
    }
}