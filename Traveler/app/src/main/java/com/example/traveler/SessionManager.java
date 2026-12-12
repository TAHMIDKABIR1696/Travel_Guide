package com.example.traveler;

import android.content.Context;
import android.content.SharedPreferences;

/** Remembers who is signed in on this phone. No one signed in = guest. */
public class SessionManager {

    private static final String PREFS_NAME = "travelers_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_ROLE = "user_role";

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void saveLogin(Context context, User user) {
        prefs(context).edit()
                .putInt(KEY_USER_ID, user.id)
                .putString(KEY_USER_NAME, user.displayName)
                .putString(KEY_USER_EMAIL, user.email)
                .putString(KEY_USER_ROLE, user.role)
                .apply();
    }

    public static void logout(Context context) {
        prefs(context).edit().clear().apply();
    }

    public static boolean isLoggedIn(Context context) {
        return prefs(context).contains(KEY_USER_ID);
    }

    public static int getUserId(Context context) {
        return prefs(context).getInt(KEY_USER_ID, -1);
    }

    public static String getUserName(Context context) {
        return prefs(context).getString(KEY_USER_NAME, "");
    }

    public static String getUserEmail(Context context) {
        return prefs(context).getString(KEY_USER_EMAIL, "");
    }

    public static boolean isAdmin(Context context) {
        return User.ROLE_ADMIN.equals(prefs(context).getString(KEY_USER_ROLE, User.ROLE_USER));
    }
}