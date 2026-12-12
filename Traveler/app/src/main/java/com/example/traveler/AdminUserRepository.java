package com.example.traveler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

/** The registered travelers, for the admin. (The hard-coded admin is not in this table.) */
public class AdminUserRepository {

    public static class Row {
        public int id;
        public String name = "";
        public String email = "";
    }

    private final DatabaseHelper helper;

    public AdminUserRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public List<Row> list() {
        List<Row> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT id, display_name, email FROM users ORDER BY id", null)) {
            while (c.moveToNext()) {
                Row row = new Row();
                row.id = c.getInt(0);
                row.name = c.getString(1) == null ? "" : c.getString(1);
                row.email = c.getString(2);
                result.add(row);
            }
        }
        return result;
    }

    public void rename(int id, String name) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USER_NAME, name);
        helper.getWritableDatabase().update(DatabaseHelper.TABLE_USERS, values, "id = ?",
                new String[]{String.valueOf(id)});
    }

    /** Returns false if the phone cannot hash passwords. */
    public boolean resetPassword(int id, String newPassword) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = PasswordHasher.hash(newPassword, salt);
        if (hash == null) return false;

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USER_PASSWORD_HASH, PasswordHasher.toHex(hash));
        values.put(DatabaseHelper.COL_USER_SALT, PasswordHasher.toHex(salt));
        helper.getWritableDatabase().update(DatabaseHelper.TABLE_USERS, values, "id = ?",
                new String[]{String.valueOf(id)});
        return true;
    }

    /** Deletes the traveler and everything saved for that traveler. */
    public void delete(int id) {
        String[] args = {String.valueOf(id)};
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(DatabaseHelper.TABLE_USERS, "id = ?", args);
            db.delete("user_profiles", "user_id = ?", args);
            db.delete("search_history", "user_id = ?", args);
            db.delete("bookings", "user_id = ?", args);
            db.delete(DatabaseHelper.TABLE_SAVED_PLACES,
                    DatabaseHelper.COL_SAVED_USER_ID + " = ?", args);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}