package com.example.traveler;

/** One sample trip. Times are minutes after midnight; arriveMin of 1440 or more means next day. */
public class TravelOption {

    public final TravelMode mode;
    public final String fromEn;
    public final String toEn;
    public final String dateKey;      // yyyy-MM-dd
    public final String operator;
    public final String className;
    public final int departMin;
    public final int arriveMin;
    public final int pricePerPerson;

    public TravelOption(TravelMode mode, String fromEn, String toEn, String dateKey,
                        String operator, String className, int departMin, int arriveMin,
                        int pricePerPerson) {
        this.mode = mode;
        this.fromEn = fromEn;
        this.toEn = toEn;
        this.dateKey = dateKey;
        this.operator = operator;
        this.className = className;
        this.departMin = departMin;
        this.arriveMin = arriveMin;
        this.pricePerPerson = pricePerPerson;
    }
}