package com.example.traveler;

/** One room offer of a hotel, exactly as listed in the data. Missing values are "" or null. */
public class HotelRoom {

    public final String roomType;    // "" when missing
    public final String bedType;     // "" when missing
    public final Double price;       // null when missing (currency and period are not in the data)
    public final Double roomScore;   // null when missing

    public HotelRoom(String roomType, String bedType, Double price, Double roomScore) {
        this.roomType = roomType;
        this.bedType = bedType;
        this.price = price;
        this.roomScore = roomScore;
    }
}