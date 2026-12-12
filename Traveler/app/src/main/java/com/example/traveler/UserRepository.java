package com.example.traveler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import java.security.SecureRandom;
import java.util.Locale;

/** Creates accounts and checks passwords. The accounts live in the database on this phone. */
public class UserRepository {

    private final DatabaseHelper databaseHelper;

    public UserRepository(Context context) {
        databaseHelper = DatabaseHelper.getInstance(context);
    }

    public boolean emailExists(String email) {
        try (Cursor cursor = databaseHelper.getReadableDatabase().query(
                DatabaseHelper.TABLE_USERS, new String[]{DatabaseHelper.COL_ID},
                DatabaseHelper.COL_USER_EMAIL + " = ?", new String[]{normalizeEmail(email)},
                null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    /** Creates a normal traveler account. Returns the new user, or null if it failed. */
    public User register(String displayName, String email, String password) {
        String cleanEmail = normalizeEmail(email);
        String cleanName = displayName.trim();

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = PasswordHasher.hash(password, salt);
        if (hash == null) return null;

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USER_EMAIL, cleanEmail);
        values.put(DatabaseHelper.COL_USER_NAME, cleanName);
        values.put(DatabaseHelper.COL_USER_PASSWORD_HASH, PasswordHasher.toHex(hash));
        values.put(DatabaseHelper.COL_USER_SALT, PasswordHasher.toHex(salt));
        values.put(DatabaseHelper.COL_USER_ROLE, User.ROLE_USER);

        long newId = databaseHelper.getWritableDatabase()
                .insert(DatabaseHelper.TABLE_USERS, null, values);
        if (newId == -1) return null;

        return new User((int) newId, cleanName, cleanEmail, User.ROLE_USER);
    }

    /** Returns the user if the email and password match, otherwise null. */
    public User login(String email, String password) {
        String cleanEmail = normalizeEmail(email);

        try (Cursor cursor = databaseHelper.getReadableDatabase().query(
                DatabaseHelper.TABLE_USERS, null,
                DatabaseHelper.COL_USER_EMAIL + " = ?", new String[]{cleanEmail},
                null, null, null)) {

            if (!cursor.moveToFirst()) return null;

            byte[] salt = PasswordHasher.fromHex(getText(cursor, DatabaseHelper.COL_USER_SALT));
            byte[] expectedHash = PasswordHasher.fromHex(
                    getText(cursor, DatabaseHelper.COL_USER_PASSWORD_HASH));

            if (!PasswordHasher.matches(password, salt, expectedHash)) return null;

            return new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)),
                    getText(cursor, DatabaseHelper.COL_USER_NAME),
                    cleanEmail,
                    getText(cursor, DatabaseHelper.COL_USER_ROLE));
        }
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String getText(Cursor cursor, String column) {
        String value = cursor.getString(cursor.getColumnIndexOrThrow(column));
        return value == null ? "" : value;
    }
}