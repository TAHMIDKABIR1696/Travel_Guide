package com.example.traveler;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Groups the 32 raw categories of the CSV into the 3 groups the app shows.
 * To move a category to another group, change it in the static block below.
 */
public class CategoryMapper {

    public static final String HISTORICAL = "historical";
    public static final String CULTURAL = "cultural";
    public static final String NATURAL = "natural";
    public static final String OTHER = "other";   // used when a raw category is not listed

    private static final Map<String, String> RAW_TO_GROUP = new HashMap<>();

    static {
        addGroup(HISTORICAL,
                "historical", "archaeology", "heritage", "memorial");

        addGroup(CULTURAL,
                "religious", "museum", "landmark", "campus",
                "floating_market", "amusement park", "bridge", "border");

        addGroup(NATURAL,
                "nature", "lake", "waterfall", "park", "hill", "beach", "island",
                "forest", "haor", "viewpoint", "river", "safari park", "tea garden",
                "zoo", "cave", "char", "wetland", "orchard", "riverfront", "recreation");
    }

    private static void addGroup(String group, String... rawCategories) {
        for (String rawCategory : rawCategories) {
            RAW_TO_GROUP.put(rawCategory, group);
        }
    }

    /** Returns historical, cultural, natural, or other. */
    public static String toGroup(String rawCategory) {
        if (rawCategory == null) return OTHER;
        String group = RAW_TO_GROUP.get(rawCategory.trim().toLowerCase(Locale.ROOT));
        return group != null ? group : OTHER;
    }
}