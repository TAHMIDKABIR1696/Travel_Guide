package com.example.traveler;

/** A saved booking REQUEST. The admin can change its status; no transport company is involved. */
public class Booking {

    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_CONFIRMED = "confirmed";
    public static final String STATUS_CANCELLED = "cancelled";

    public int id;
    public String mode = "";
    public String fromEn = "";
    public String toEn = "";
    public String dateKey = "";
    public String operator = "";
    public String className = "";
    public int departMin;
    public int arriveMin;
    public int passengers;
    public int totalPrice;
    public String status = STATUS_PENDING;
    public String userEmail = "";   // only filled for the admin
}