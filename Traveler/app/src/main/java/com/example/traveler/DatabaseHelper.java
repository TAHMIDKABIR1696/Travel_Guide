package com.example.traveler;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "travelers.db";
    private static final int DATABASE_VERSION = 4;
    private static final String CREATE_PROFILES =
            "CREATE TABLE IF NOT EXISTS user_profiles ("
                    + "user_id INTEGER PRIMARY KEY, "
                    + "phone TEXT, phone2 TEXT, address TEXT, address2 TEXT)";

    private static final String CREATE_HISTORY =
            "CREATE TABLE IF NOT EXISTS search_history ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "user_id INTEGER NOT NULL, "
                    + "query TEXT NOT NULL)";
    private static final String CREATE_BOOKINGS =
            "CREATE TABLE IF NOT EXISTS bookings ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "user_id INTEGER NOT NULL, mode TEXT, from_city TEXT, to_city TEXT, "
                    + "travel_date TEXT, operator TEXT, class_name TEXT, "
                    + "depart_min INTEGER, arrive_min INTEGER, "
                    + "passengers INTEGER, total_price INTEGER)";
    private static final String CSV_FILE_NAME = "tour_spots_dataset.csv";

    // Table: attractions
    public static final String TABLE_ATTRACTIONS = "attractions";
    public static final String COL_ID = "id";
    public static final String COL_NAME_EN = "name_en";
    public static final String COL_NAME_BN = "name_bn";
    public static final String COL_DIVISION_EN = "division_en";
    public static final String COL_DIVISION_BN = "division_bn";
    public static final String COL_DISTRICT_EN = "district_en";
    public static final String COL_DISTRICT_BN = "district_bn";
    public static final String COL_UPAZILA_EN = "upazila_en";
    public static final String COL_UPAZILA_BN = "upazila_bn";
    public static final String COL_CATEGORY_RAW = "category_raw";
    public static final String COL_CATEGORY_GROUP = "category_group";
    public static final String COL_DESCRIPTION_EN = "description_en";
    public static final String COL_DESCRIPTION_BN = "description_bn";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";
    public static final String COL_HAS_COORDINATES = "has_coordinates";
    public static final String COL_IMAGE_PATH = "image_path";

    // Table: users (used in Part 2)
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_NAME = "display_name";
    public static final String COL_USER_PASSWORD_HASH = "password_hash";
    public static final String COL_USER_SALT = "salt";
    public static final String COL_USER_ROLE = "role";

    // Table: saved_places (used in Part 2)
    public static final String TABLE_SAVED_PLACES = "saved_places";
    public static final String COL_SAVED_USER_ID = "user_id";
    public static final String COL_SAVED_ATTRACTION_ID = "attraction_id";
    public static final String COL_SAVED_STATUS = "status";

    private static final String CREATE_ATTRACTIONS =
            "CREATE TABLE attractions ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "name_en TEXT NOT NULL, "
                    + "name_bn TEXT, "
                    + "division_en TEXT, division_bn TEXT, "
                    + "district_en TEXT, district_bn TEXT, "
                    + "upazila_en TEXT, upazila_bn TEXT, "
                    + "category_raw TEXT, category_group TEXT, "
                    + "description_en TEXT, description_bn TEXT, "
                    + "latitude REAL, longitude REAL, "
                    + "has_coordinates INTEGER NOT NULL DEFAULT 0, "
                    + "image_path TEXT)";

    private static final String CREATE_USERS =
            "CREATE TABLE users ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "email TEXT NOT NULL UNIQUE, "
                    + "display_name TEXT, "
                    + "password_hash TEXT NOT NULL, "
                    + "salt TEXT NOT NULL, "
                    + "role TEXT NOT NULL DEFAULT 'user')";

    private static final String CREATE_SAVED_PLACES =
            "CREATE TABLE saved_places ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "user_id INTEGER NOT NULL, "
                    + "attraction_id INTEGER NOT NULL, "
                    + "status TEXT)";

    private static final String CREATE_HOTEL_CHANGES =
            "CREATE TABLE IF NOT EXISTS hotel_changes ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "csv_id INTEGER NOT NULL DEFAULT 0, action TEXT NOT NULL, "
                    + "name TEXT, location TEXT, rating REAL, rating_label TEXT, reviews INTEGER, "
                    + "room_type TEXT, bed_type TEXT, price REAL)";

    private static final String CREATE_ADMIN_TRIPS =
            "CREATE TABLE IF NOT EXISTS admin_trips ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "mode TEXT NOT NULL, from_city TEXT NOT NULL, to_city TEXT NOT NULL, "
                    + "operator TEXT, class_name TEXT, depart_min INTEGER, arrive_min INTEGER, "
                    + "price INTEGER, date_key TEXT NOT NULL DEFAULT '')";

    private static DatabaseHelper instance;

    private final Context appContext;

    // One shared helper for the whole app
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.appContext = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_ATTRACTIONS);
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_SAVED_PLACES);
        db.execSQL(CREATE_PROFILES);
        db.execSQL(CREATE_HISTORY);
        db.execSQL(CREATE_BOOKINGS);
        db.execSQL(CREATE_HOTEL_CHANGES);
        db.execSQL(CREATE_ADMIN_TRIPS);
        importAttractionsFromCsv(db);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL(CREATE_PROFILES);
            db.execSQL(CREATE_HISTORY);
        }
        if (oldVersion < 3) {
            db.execSQL(CREATE_BOOKINGS);   // already includes the status column
        }
        if (oldVersion == 3) {
            db.execSQL("ALTER TABLE bookings ADD COLUMN status TEXT NOT NULL DEFAULT 'pending'");
        }
        if (oldVersion < 4) {
            db.execSQL(CREATE_HOTEL_CHANGES);
            db.execSQL(CREATE_ADMIN_TRIPS);
        }
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTRACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS saved_places");
        db.execSQL("DROP TABLE IF EXISTS user_profiles");
        db.execSQL("DROP TABLE IF EXISTS search_history");
        onCreate(db);
    }

    private void importAttractionsFromCsv(SQLiteDatabase db) {
        try {
            List<Map<String, String>> rows =
                    CsvReader.read(appContext.getAssets().open(CSV_FILE_NAME));
            for (Map<String, String> row : rows) {
                db.insert(TABLE_ATTRACTIONS, null, rowToValues(row));
            }
        } catch (IOException e) {
            // Stop loudly instead of creating an empty database
            throw new RuntimeException("Cannot read " + CSV_FILE_NAME + " from assets", e);
        }
    }

    private ContentValues rowToValues(Map<String, String> row) {
        String nameBn = text(row, "spot_name_bn");
        String nameEn = text(row, "spot_name_en");
        if (nameEn.isEmpty()) nameEn = nameBn;   // fallback if the English name is missing

        double latitude = 0;
        double longitude = 0;
        boolean hasCoordinates = false;
        try {
            latitude = Double.parseDouble(text(row, "latitude"));
            longitude = Double.parseDouble(text(row, "longitude"));
            hasCoordinates = true;
        } catch (NumberFormatException e) {
            latitude = 0;
            longitude = 0;
        }

        String categoryRaw = text(row, "category");

        ContentValues values = new ContentValues();
        values.put(COL_NAME_EN, nameEn);
        values.put(COL_NAME_BN, nameBn);
        values.put(COL_DIVISION_EN, text(row, "division_en"));
        values.put(COL_DIVISION_BN, text(row, "division_bn"));
        values.put(COL_DISTRICT_EN, text(row, "district_en"));
        values.put(COL_DISTRICT_BN, text(row, "district_bn"));
        values.put(COL_UPAZILA_EN, text(row, "upazila_en"));
        values.put(COL_UPAZILA_BN, text(row, "upazila_bn"));
        values.put(COL_CATEGORY_RAW, categoryRaw);
        values.put(COL_CATEGORY_GROUP, CategoryMapper.toGroup(categoryRaw));
        values.put(COL_DESCRIPTION_EN, text(row, "description"));   // the CSV has one description column
        values.put(COL_DESCRIPTION_BN, "");
        values.put(COL_LATITUDE, latitude);
        values.put(COL_LONGITUDE, longitude);
        values.put(COL_HAS_COORDINATES, hasCoordinates ? 1 : 0);
        values.put(COL_IMAGE_PATH, "");
        return values;
    }

    private static String text(Map<String, String> row, String column) {
        String value = row.get(column);
        return value == null ? "" : value;
    }
}