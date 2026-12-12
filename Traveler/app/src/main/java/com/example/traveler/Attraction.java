package com.example.traveler;

import android.content.Context;

import java.util.Locale;

import androidx.core.content.ContextCompat;

/** One tourist attraction. Plain data plus a few helpers for showing it. */
public class Attraction {

    public int id;
    public String nameEn = "";
    public String nameBn = "";
    public String divisionEn = "";
    public String divisionBn = "";
    public String districtEn = "";
    public String districtBn = "";
    public String upazilaEn = "";
    public String upazilaBn = "";
    public String categoryRaw = "";                        // text from the CSV, e.g. "museum"
    public String categoryGroup = CategoryMapper.OTHER;    // historical / cultural / natural / other
    public String descriptionEn = "";
    public String descriptionBn = "";
    public double latitude;
    public double longitude;
    public boolean hasCoordinates;
    public String imagePath = "";                          // photo added by the admin (Part 3)

    public String getName(boolean bangla) {
        if (bangla && !nameBn.isEmpty()) return nameBn;
        return nameEn;
    }

    /** The name in the other language, shown on a second line. Empty if it would repeat. */
    public String getSecondName(boolean bangla) {
        String secondName = bangla ? nameEn : nameBn;
        return secondName.equals(getName(bangla)) ? "" : secondName;
    }

    /** Description in the chosen language, or the other language if that one is empty. */
    public String getDescription(boolean bangla) {
        String preferred = bangla ? descriptionBn : descriptionEn;
        if (!preferred.isEmpty()) return preferred;
        return bangla ? descriptionEn : descriptionBn;
    }

    /** True if getDescription(bangla) returns Bangla text (the audio guide needs this in Part 2). */
    public boolean isDescriptionBangla(boolean bangla) {
        if (bangla) return !descriptionBn.isEmpty();
        return descriptionEn.isEmpty() && !descriptionBn.isEmpty();
    }

    /** Area-level location, e.g. "Lalbagh, Dhaka". The dataset has no street addresses. */
    public String getAreaText(boolean bangla) {
        StringBuilder text = new StringBuilder();
        appendPart(text, pick(bangla, upazilaBn, upazilaEn));
        appendPart(text, pick(bangla, districtBn, districtEn));
        if (!divisionEn.equals(districtEn)) {
            appendPart(text, pick(bangla, divisionBn, divisionEn));
        }
        return text.toString();
    }

    public String getCategoryLabel(Context context) {
        switch (categoryGroup) {
            case CategoryMapper.HISTORICAL:
                return context.getString(R.string.category_historical);
            case CategoryMapper.CULTURAL:
                return context.getString(R.string.category_cultural);
            case CategoryMapper.NATURAL:
                return context.getString(R.string.category_natural);
            default:
                return context.getString(R.string.category_other);
        }
    }

    /** "Lalbagh Fort" -> "lalbagh_fort". The image file in res/drawable must have this name. */
    public String getImageName() {
        if (nameEn == null) return "";
        String slug = nameEn.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
        return slug.replaceAll("^_+|_+$", "");
    }

    private static String pick(boolean bangla, String banglaText, String englishText) {
        return (bangla && !banglaText.isEmpty()) ? banglaText : englishText;
    }

    private static void appendPart(StringBuilder text, String part) {
        if (part.isEmpty()) return;
        if (text.length() > 0) text.append(", ");
        text.append(part);
    }
    public int getCategoryColor(Context context) {
        switch (categoryGroup) {
            case CategoryMapper.HISTORICAL:
                return ContextCompat.getColor(context, R.color.category_historical);
            case CategoryMapper.CULTURAL:
                return ContextCompat.getColor(context, R.color.category_cultural);
            case CategoryMapper.NATURAL:
                return ContextCompat.getColor(context, R.color.category_natural);
            default:
                return ContextCompat.getColor(context, R.color.category_other);
        }
    }
}