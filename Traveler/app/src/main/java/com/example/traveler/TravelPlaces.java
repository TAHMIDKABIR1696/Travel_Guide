package com.example.traveler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The places of Bangladesh that the travel module will connect.
 * The Home search uses this list now; the Travel screens use it next.
 */
public class TravelPlaces {

    public static class Place {
        public final String nameEn;
        public final String nameBn;
        private final List<String> searchWords;   // normalized names and other common spellings

        Place(String nameEn, String nameBn, String... otherSpellings) {
            this.nameEn = nameEn;
            this.nameBn = nameBn;
            List<String> words = new ArrayList<>();
            words.add(TextNormalizer.normalize(nameEn));
            words.add(TextNormalizer.normalize(nameBn));
            for (String spelling : otherSpellings) words.add(TextNormalizer.normalize(spelling));
            this.searchWords = words;
        }

        public String getName(boolean bangla) {
            return bangla ? nameBn : nameEn;
        }

        boolean matches(String normalizedQuery) {
            for (String word : searchWords) {
                if (word.contains(normalizedQuery)) return true;
            }
            return false;
        }
    }

    // The 8 divisional cities of Bangladesh and Cox's Bazar
    public static final List<Place> ALL = Collections.unmodifiableList(Arrays.asList(
            new Place("Dhaka", "ঢাকা", "Dacca"),
            new Place("Chattogram", "চট্টগ্রাম", "Chittagong", "Chattagram"),
            new Place("Sylhet", "সিলেট"),
            new Place("Cox's Bazar", "কক্সবাজার", "Coxs Bazar", "Cox Bazar"),
            new Place("Rajshahi", "রাজশাহী"),
            new Place("Khulna", "খুলনা"),
            new Place("Barishal", "বরিশাল", "Barisal"),
            new Place("Rangpur", "রংপুর"),
            new Place("Mymensingh", "ময়মনসিংহ")
    ));

    /** Places whose name (or another common spelling) contains the typed text. */
    public static List<Place> search(String query) {
        List<Place> result = new ArrayList<>();
        String normalized = TextNormalizer.normalize(query);
        if (normalized.isEmpty()) return result;

        for (Place place : ALL) {
            if (place.matches(normalized)) result.add(place);
        }
        return result;
    }
}