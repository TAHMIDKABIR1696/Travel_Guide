package com.example.traveler;

/** A trip made by the admin. It is shown on the Travel screen next to the sample trips. */
public class AdminTrip {
    public int id;                       // 0 = not saved yet
    public String mode = TravelMode.BUS.name();
    public String fromEn = "";
    public String toEn = "";
    public String operator = "";
    public String className = "";
    public int departMin;
    public int arriveMin;                // 1440 or more = next day
    public int price;                    // per person
    public String dateKey = "";          // yyyy-MM-dd, or "" for every day
}