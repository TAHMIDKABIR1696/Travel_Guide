package com.example.traveler;

import android.content.Context;
import android.database.Cursor;

import java.util.ArrayList;
import java.util.List;

public class AttractionRepository {

    private final DatabaseHelper databaseHelper;

    public AttractionRepository(Context context) {
        databaseHelper = DatabaseHelper.getInstance(context);
    }

    /**
     * @param districtEn    e.g. "Dhaka"
     * @param categoryGroup historical / cultural / natural, or null for all groups
     * @param searchText    matches names (English and Bangla) and categories; empty = no search
     */
    public List<Attraction> search(String districtEn, String categoryGroup, String searchText) {
        List<String> arguments = new ArrayList<>();
        StringBuilder where = new StringBuilder(DatabaseHelper.COL_DISTRICT_EN + " = ?");
        arguments.add(districtEn);

        if (categoryGroup != null) {
            where.append(" AND " + DatabaseHelper.COL_CATEGORY_GROUP + " = ?");
            arguments.add(categoryGroup);
        }

        if (searchText != null && !searchText.trim().isEmpty()) {
            String pattern = "%" + searchText.trim() + "%";
            where.append(" AND (" + DatabaseHelper.COL_NAME_EN + " LIKE ?"
                    + " OR " + DatabaseHelper.COL_NAME_BN + " LIKE ?"
                    + " OR " + DatabaseHelper.COL_CATEGORY_RAW + " LIKE ?"
                    + " OR " + DatabaseHelper.COL_CATEGORY_GROUP + " LIKE ?)");
            for (int i = 0; i < 4; i++) {
                arguments.add(pattern);
            }
        }

        List<Attraction> result = new ArrayList<>();
        try (Cursor cursor = databaseHelper.getReadableDatabase().query(
                DatabaseHelper.TABLE_ATTRACTIONS, null,
                where.toString(), arguments.toArray(new String[0]),
                null, null, DatabaseHelper.COL_ID + " ASC")) {

            while (cursor.moveToNext()) {
                result.add(cursorToAttraction(cursor));
            }
        }
        return result;
    }

    /** Returns null if no attraction has this id. */
    public Attraction getById(int id) {
        try (Cursor cursor = databaseHelper.getReadableDatabase().query(
                DatabaseHelper.TABLE_ATTRACTIONS, null,
                DatabaseHelper.COL_ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null)) {

            if (cursor.moveToFirst()) {
                return cursorToAttraction(cursor);
            }
        }
        return null;
    }

    private Attraction cursorToAttraction(Cursor cursor) {
        Attraction attraction = new Attraction();
        attraction.id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
        attraction.nameEn = getText(cursor, DatabaseHelper.COL_NAME_EN);
        attraction.nameBn = getText(cursor, DatabaseHelper.COL_NAME_BN);
        attraction.divisionEn = getText(cursor, DatabaseHelper.COL_DIVISION_EN);
        attraction.divisionBn = getText(cursor, DatabaseHelper.COL_DIVISION_BN);
        attraction.districtEn = getText(cursor, DatabaseHelper.COL_DISTRICT_EN);
        attraction.districtBn = getText(cursor, DatabaseHelper.COL_DISTRICT_BN);
        attraction.upazilaEn = getText(cursor, DatabaseHelper.COL_UPAZILA_EN);
        attraction.upazilaBn = getText(cursor, DatabaseHelper.COL_UPAZILA_BN);
        attraction.categoryRaw = getText(cursor, DatabaseHelper.COL_CATEGORY_RAW);
        attraction.categoryGroup = getText(cursor, DatabaseHelper.COL_CATEGORY_GROUP);
        attraction.descriptionEn = getText(cursor, DatabaseHelper.COL_DESCRIPTION_EN);
        attraction.descriptionBn = getText(cursor, DatabaseHelper.COL_DESCRIPTION_BN);
        attraction.latitude = cursor.getDouble(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LATITUDE));
        attraction.longitude = cursor.getDouble(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LONGITUDE));
        attraction.hasCoordinates = cursor.getInt(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_HAS_COORDINATES)) == 1;
        attraction.imagePath = getText(cursor, DatabaseHelper.COL_IMAGE_PATH);
        return attraction;
    }

    private static String getText(Cursor cursor, String column) {
        String value = cursor.getString(cursor.getColumnIndexOrThrow(column));
        return value == null ? "" : value;
    }
}