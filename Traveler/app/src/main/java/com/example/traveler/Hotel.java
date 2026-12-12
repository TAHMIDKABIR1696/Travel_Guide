package com.example.traveler;

import java.util.List;

/** One hotel with its rooms. Missing values are "" or null, never invented. */
public class Hotel {

    public final int id;
    public final String name;
    public final String location;      // "" when missing
    public final Double rating;        // null when missing
    public final String ratingLabel;   // "" when missing, for example "Very Good"
    public final Integer reviewCount;  // null when missing
    public final List<HotelRoom> rooms;

    /** Lower-case name + location without accents. Used by the search. */
    public final String searchKey;
    /** Location without accents and capitals. Used by the location filter. */
    public final String locationKey;

    public Hotel(int id, String name, String location, Double rating, String ratingLabel,
                 Integer reviewCount, List<HotelRoom> rooms) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.rating = rating;
        this.ratingLabel = ratingLabel;
        this.reviewCount = reviewCount;
        this.rooms = rooms;
        this.locationKey = TextNormalizer.normalize(location);
        this.searchKey = TextNormalizer.normalize(name + " " + location);
    }
}
