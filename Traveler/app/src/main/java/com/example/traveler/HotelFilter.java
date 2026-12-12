package com.example.traveler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * The search text, the filters and the sort order of the hotel list,
 * plus the code that applies them to the hotels. Everything works on the phone, from the CSV data.
 */
public class HotelFilter {

    public enum SortOrder {DEFAULT, PRICE_LOW_TO_HIGH, PRICE_HIGH_TO_LOW, RATING_HIGH_TO_LOW}

    public String searchText = "";          // hotel name or location
    public Double minPrice = null;          // null = no limit
    public Double maxPrice = null;          // null = no limit
    public Double minRating = null;         // null = any rating
    public String locationText = "";        // part of the location
    public String roomTypeText = "";        // part of the room type, for example "suite"
    public SortOrder sortOrder = SortOrder.DEFAULT;

    public HotelFilter copy() {
        HotelFilter copy = new HotelFilter();
        copy.searchText = searchText;
        copy.minPrice = minPrice;
        copy.maxPrice = maxPrice;
        copy.minRating = minRating;
        copy.locationText = locationText;
        copy.roomTypeText = roomTypeText;
        copy.sortOrder = sortOrder;
        return copy;
    }

    /** How many filters are on (the search text and the sort order do not count). */
    public int activeFilterCount() {
        int count = 0;
        if (minPrice != null || maxPrice != null) count++;
        if (minRating != null) count++;
        if (!locationText.trim().isEmpty()) count++;
        if (!roomTypeText.trim().isEmpty()) count++;
        return count;
    }

    /** True if the search text or any filter is on. */
    public boolean isNarrowing() {
        return activeFilterCount() > 0 || !searchText.trim().isEmpty();
    }

    /** Clears the search text and all filters. The sort order stays. */
    public void clearAll() {
        searchText = "";
        clearFilters();
    }

    /** Clears the filters. The search text and the sort order stay. */
    public void clearFilters() {
        minPrice = null;
        maxPrice = null;
        minRating = null;
        locationText = "";
        roomTypeText = "";
    }

    /**
     * Returns the hotels that match, sorted. Each hotel appears once, together with the room
     * that matched (the cheapest one if several rooms match).
     */
    public List<HotelListItem> apply(List<Hotel> hotels) {
        List<String> searchWords = words(searchText);
        List<String> locationWords = words(locationText);
        String roomTypeKey = TextNormalizer.normalize(roomTypeText);

        List<HotelListItem> result = new ArrayList<>();
        for (Hotel hotel : hotels) {
            if (!containsAll(hotel.searchKey, searchWords)) continue;
            if (!containsAll(hotel.locationKey, locationWords)) continue;
            if (minRating != null && (hotel.rating == null || hotel.rating < minRating)) continue;

            int roomIndex = findBestRoom(hotel, roomTypeKey);
            if (roomIndex < 0) continue;

            result.add(new HotelListItem(hotel, roomIndex));
        }

        Collections.sort(result, createComparator());
        return result;
    }

    // ---------- Inside ----------

    // The cheapest room that fits the price range and the room type. -1 if no room fits.
    private int findBestRoom(Hotel hotel, String roomTypeKey) {
        int bestIndex = -1;
        for (int i = 0; i < hotel.rooms.size(); i++) {
            HotelRoom room = hotel.rooms.get(i);

            if (!roomTypeKey.isEmpty()
                    && !TextNormalizer.normalize(room.roomType).contains(roomTypeKey)) {
                continue;
            }
            if (minPrice != null && (room.price == null || room.price < minPrice)) continue;
            if (maxPrice != null && (room.price == null || room.price > maxPrice)) continue;

            if (bestIndex < 0 || isCheaper(room, hotel.rooms.get(bestIndex))) {
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    // A room with a price is cheaper than a room without one
    private static boolean isCheaper(HotelRoom room, HotelRoom other) {
        if (room.price == null) return false;
        if (other.price == null) return true;
        return room.price < other.price;
    }

    private Comparator<HotelListItem> createComparator() {
        final Comparator<HotelListItem> byOriginalOrder =
                (a, b) -> Integer.compare(a.hotel.id, b.hotel.id);

        switch (sortOrder) {
            case PRICE_LOW_TO_HIGH:
                return (a, b) -> {
                    int result = compareNullsLast(a.getRoom().price, b.getRoom().price, true);
                    return result != 0 ? result : byOriginalOrder.compare(a, b);
                };
            case PRICE_HIGH_TO_LOW:
                return (a, b) -> {
                    int result = compareNullsLast(a.getRoom().price, b.getRoom().price, false);
                    return result != 0 ? result : byOriginalOrder.compare(a, b);
                };
            case RATING_HIGH_TO_LOW:
                return (a, b) -> {
                    int result = compareNullsLast(a.hotel.rating, b.hotel.rating, false);
                    if (result == 0) {
                        Double countA = a.hotel.reviewCount == null ? null : a.hotel.reviewCount.doubleValue();
                        Double countB = b.hotel.reviewCount == null ? null : b.hotel.reviewCount.doubleValue();
                        result = compareNullsLast(countA, countB, false);
                    }
                    return result != 0 ? result : byOriginalOrder.compare(a, b);
                };
            default:
                return byOriginalOrder;
        }
    }

    // Missing values always go to the end of the list
    private static int compareNullsLast(Double a, Double b, boolean ascending) {
        if (a == null && b == null) return 0;
        if (a == null) return 1;
        if (b == null) return -1;
        return ascending ? Double.compare(a, b) : Double.compare(b, a);
    }

    private static List<String> words(String text) {
        List<String> words = new ArrayList<>();
        String normalized = TextNormalizer.normalize(text);
        if (normalized.isEmpty()) return words;
        for (String word : normalized.split(" ")) {
            if (!word.isEmpty()) words.add(word);
        }
        return words;
    }

    // Every typed word must appear somewhere in the text
    private static boolean containsAll(String text, List<String> words) {
        for (String word : words) {
            if (!text.contains(word)) return false;
        }
        return true;
    }
}