package com.example.traveler;

import android.content.ContentValues;
import android.content.Context;

/** Add, update and delete attractions. */
public class AdminRepository {

    private final DatabaseHelper helper;

    public AdminRepository(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /** Adds the attraction if its id is 0, otherwise updates it. */
    public boolean save(Attraction a) {
        ContentValues v = new ContentValues();
        v.put(DatabaseHelper.COL_NAME_EN, a.nameEn);
        v.put(DatabaseHelper.COL_NAME_BN, a.nameBn);
        v.put(DatabaseHelper.COL_DIVISION_EN, a.divisionEn);
        v.put(DatabaseHelper.COL_DIVISION_BN, a.divisionBn);
        v.put(DatabaseHelper.COL_DISTRICT_EN, a.districtEn);
        v.put(DatabaseHelper.COL_DISTRICT_BN, a.districtBn);
        v.put(DatabaseHelper.COL_UPAZILA_EN, a.upazilaEn);
        v.put(DatabaseHelper.COL_UPAZILA_BN, a.upazilaBn);
        v.put(DatabaseHelper.COL_CATEGORY_RAW, a.categoryRaw);
        v.put(DatabaseHelper.COL_CATEGORY_GROUP, a.categoryGroup);
        v.put(DatabaseHelper.COL_DESCRIPTION_EN, a.descriptionEn);
        v.put(DatabaseHelper.COL_DESCRIPTION_BN, a.descriptionBn);
        v.put(DatabaseHelper.COL_LATITUDE, a.latitude);
        v.put(DatabaseHelper.COL_LONGITUDE, a.longitude);
        v.put(DatabaseHelper.COL_HAS_COORDINATES, a.hasCoordinates ? 1 : 0);
        v.put(DatabaseHelper.COL_IMAGE_PATH, a.imagePath);

        if (a.id == 0) {
            return helper.getWritableDatabase()
                    .insert(DatabaseHelper.TABLE_ATTRACTIONS, null, v) != -1;
        }
        return helper.getWritableDatabase().update(DatabaseHelper.TABLE_ATTRACTIONS, v,
                DatabaseHelper.COL_ID + " = ?", new String[]{String.valueOf(a.id)}) == 1;
    }

    public void delete(Attraction a) {
        String[] id = {String.valueOf(a.id)};
        helper.getWritableDatabase().delete(DatabaseHelper.TABLE_ATTRACTIONS,
                DatabaseHelper.COL_ID + " = ?", id);
        helper.getWritableDatabase().delete(DatabaseHelper.TABLE_SAVED_PLACES,
                DatabaseHelper.COL_SAVED_ATTRACTION_ID + " = ?", id);
        ImageStore.delete(a.imagePath);
    }
}