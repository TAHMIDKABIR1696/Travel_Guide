package com.example.traveler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns the rows of the hotel CSV into hotels.
 *
 *  - Columns are found by their header text. If a header is not found, the usual position is used.
 *  - Texts are cleaned (extra spaces, non-breaking spaces). Empty or placeholder values become "" or null.
 *  - Rows that are exact copies of an earlier row are skipped.
 *  - Rows with the same hotel name and location become ONE hotel with several rooms.
 */
public class HotelCsvParser {

    /** What the parser found. The counts are only for information (Logcat). */
    public static class ParseResult {
        public final List<Hotel> hotels;
        public final int dataRows;
        public final int duplicateRows;
        public final int skippedRows;

        ParseResult(List<Hotel> hotels, int dataRows, int duplicateRows, int skippedRows) {
            this.hotels = hotels;
            this.dataRows = dataRows;
            this.duplicateRows = duplicateRows;
            this.skippedRows = skippedRows;
        }
    }

    // Usual column positions, used when a header text is not found
    private static final int DEFAULT_NAME = 0;
    private static final int DEFAULT_LOCATION = 1;
    private static final int DEFAULT_RATING = 2;
    private static final int DEFAULT_REVIEW_LABEL = 3;
    private static final int DEFAULT_REVIEW_COUNT = 4;
    private static final int DEFAULT_ROOM_SCORE = 5;
    private static final int DEFAULT_ROOM_TYPE = 6;
    private static final int DEFAULT_BED_TYPE = 7;
    private static final int DEFAULT_PRICE = 8;

    // "8.2"  or  "Exceptional 10"  (a label followed by the number)
    private static final Pattern RATING_PATTERN =
            Pattern.compile("^(?:(\\D+?)\\s+)?(\\d+(?:\\.\\d+)?)$");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("^\\d+(?:\\.\\d+)?$");

    /** The first row must be the header row. */
    public static ParseResult parse(List<List<String>> rows) {
        List<Hotel> noHotels = new ArrayList<>();
        if (rows == null || rows.size() < 2) {
            return new ParseResult(noHotels, 0, 0, 0);
        }

        List<String> header = new ArrayList<>();
        for (String headerText : rows.get(0)) {
            header.add(TextNormalizer.normalize(headerText));
        }

        int nameColumn = pick(indexOfExact(header, "hotel name"), DEFAULT_NAME);
        int locationColumn = pick(indexOfExact(header, "location"), DEFAULT_LOCATION);
        int ratingColumn = pick(indexOfExact(header, "rating"), DEFAULT_RATING);
        int reviewLabelColumn = pick(indexOfExact(header, "review score"), DEFAULT_REVIEW_LABEL);
        int reviewCountColumn = pick(indexOfStartingWith(header, "number of"), DEFAULT_REVIEW_COUNT);
        int roomScoreColumn = pick(indexOfExact(header, "room score"), DEFAULT_ROOM_SCORE);
        int roomTypeColumn = pick(indexOfExact(header, "room type"), DEFAULT_ROOM_TYPE);
        int bedTypeColumn = pick(indexOfExact(header, "bed type"), DEFAULT_BED_TYPE);
        int priceColumn = pick(indexOfContaining(header, "price"), DEFAULT_PRICE);

        Map<String, HotelBuilder> builders = new LinkedHashMap<>();
        Set<String> seenRows = new HashSet<>();
        int dataRows = 0;
        int duplicateRows = 0;
        int skippedRows = 0;

        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            dataRows++;

            String name = clean(get(row, nameColumn));
            if (name.isEmpty()) {
                skippedRows++;   // a hotel without a name cannot be shown
                continue;
            }

            String location = clean(get(row, locationColumn));
            String ratingText = clean(get(row, ratingColumn));
            String reviewLabelText = clean(get(row, reviewLabelColumn));
            String reviewCountText = clean(get(row, reviewCountColumn));
            String roomScoreText = clean(get(row, roomScoreColumn));
            String roomType = clean(get(row, roomTypeColumn));
            String bedType = clean(get(row, bedTypeColumn));
            String priceText = clean(get(row, priceColumn));

            String rowKey = String.join("\u0001", name, location, ratingText, reviewLabelText,
                    reviewCountText, roomScoreText, roomType, bedType, priceText);
            if (!seenRows.add(rowKey)) {
                duplicateRows++;   // exact copy of an earlier row
                continue;
            }

            // The rating cell can also hold a label, for example "Exceptional 10"
            String labelFromRating = "";
            Double rating = null;
            Matcher ratingMatcher = RATING_PATTERN.matcher(ratingText);
            if (ratingMatcher.matches()) {
                if (ratingMatcher.group(1) != null) labelFromRating = ratingMatcher.group(1).trim();
                rating = toNumber(ratingMatcher.group(2));
                if (rating != null && (rating < 0 || rating > HotelConfig.MAX_RATING)) rating = null;
            }

            String reviewLabel = reviewLabelText;
            if (isPlaceholder(reviewLabel)) reviewLabel = "";
            if (reviewLabel.isEmpty()) reviewLabel = labelFromRating;

            Integer reviewCount = toWholeNumber(reviewCountText);

            Double roomScore = toNumber(roomScoreText);
            if (roomScore != null && (roomScore < 0 || roomScore > HotelConfig.MAX_RATING)) {
                roomScore = null;
            }

            Double price = toNumber(priceText.replace(",", "").replace(" ", ""));
            if (price != null && price <= 0) price = null;

            String hotelKey = TextNormalizer.normalize(name) + "|" + TextNormalizer.normalize(location);
            HotelBuilder builder = builders.get(hotelKey);
            if (builder == null) {
                builder = new HotelBuilder(name, location);
                builders.put(hotelKey, builder);
            }
            builder.addValues(rating, reviewLabel, reviewCount);
            builder.rooms.add(new HotelRoom(roomType, bedType, price, roomScore));
        }

        List<Hotel> hotels = new ArrayList<>();
        for (HotelBuilder builder : builders.values()) {
            hotels.add(builder.build(hotels.size()));
        }
        return new ParseResult(hotels, dataRows, duplicateRows, skippedRows);
    }

    // ---------- Hotel under construction ----------

    private static class HotelBuilder {
        final String name;
        final String location;
        Double rating = null;
        String ratingLabel = "";
        Integer reviewCount = null;
        final List<HotelRoom> rooms = new ArrayList<>();

        HotelBuilder(String name, String location) {
            this.name = name;
            this.location = location;
        }

        // The first row that has a value wins
        void addValues(Double newRating, String newLabel, Integer newCount) {
            if (rating == null) rating = newRating;
            if (ratingLabel.isEmpty()) ratingLabel = newLabel;
            if (reviewCount == null) reviewCount = newCount;
        }

        Hotel build(int id) {
            return new Hotel(id, name, location, rating, ratingLabel, reviewCount, rooms);
        }
    }

    // ---------- Reading single values ----------

    private static String get(List<String> row, int column) {
        return column >= 0 && column < row.size() ? row.get(column) : "";
    }

    /** Removes odd spaces. Texts like "null" or "n/a" count as empty. */
    private static String clean(String text) {
        if (text == null) return "";
        String result = text.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
        String lower = result.toLowerCase(Locale.ROOT);
        if (lower.equals("null") || lower.equals("nan") || lower.equals("n/a") || lower.equals("-")) {
            return "";
        }
        return result;
    }

    // The scraped file contains the words "Review score" where a label should be
    private static boolean isPlaceholder(String label) {
        return label.equalsIgnoreCase("review score");
    }

    private static Double toNumber(String text) {
        if (text == null || !NUMBER_PATTERN.matcher(text).matches()) return null;
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Integer toWholeNumber(String text) {
        String digits = text.replace(",", "").replace(" ", "");
        if (!digits.matches("\\d{1,9}")) return null;
        return Integer.parseInt(digits);
    }

    // ---------- Finding columns ----------

    private static int pick(int foundIndex, int fallbackIndex) {
        return foundIndex >= 0 ? foundIndex : fallbackIndex;
    }

    private static int indexOfExact(List<String> header, String text) {
        for (int i = 0; i < header.size(); i++) {
            if (header.get(i).equals(text)) return i;
        }
        return -1;
    }

    private static int indexOfStartingWith(List<String> header, String text) {
        for (int i = 0; i < header.size(); i++) {
            if (header.get(i).startsWith(text)) return i;
        }
        return -1;
    }

    private static int indexOfContaining(List<String> header, String text) {
        for (int i = 0; i < header.size(); i++) {
            if (header.get(i).contains(text)) return i;
        }
        return -1;
    }
}
