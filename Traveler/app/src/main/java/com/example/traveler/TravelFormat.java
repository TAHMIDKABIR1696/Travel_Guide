package com.example.traveler;

import java.util.Calendar;
import java.util.Locale;

/** Turns travel values into text. */
public class TravelFormat {

    public static String time(int minutes) {
        int m = minutes % 1440;
        return String.format(Locale.ROOT, "%02d:%02d", m / 60, m % 60);
    }

    public static String arrival(TravelOption option) {
        return time(option.arriveMin) + (option.arriveMin >= 1440 ? " (+1)" : "");
    }

    public static String duration(TravelOption option) {
        int minutes = option.arriveMin - option.departMin;
        return (minutes / 60) + "h " + (minutes % 60) + "m";
    }

    public static String price(int amount) {
        return "BDT " + amount;
    }

    public static String dateKey(Calendar date) {
        return String.format(Locale.ROOT, "%04d-%02d-%02d", date.get(Calendar.YEAR),
                date.get(Calendar.MONTH) + 1, date.get(Calendar.DAY_OF_MONTH));
    }

    /** "Cox's Bazar" -> the name in the chosen language. */
    public static String city(String nameEn, boolean bangla) {
        for (TravelPlaces.Place place : TravelPlaces.ALL) {
            if (place.nameEn.equals(nameEn)) return place.getName(bangla);
        }
        return nameEn;
    }

    public static int statusLabelResId(String status) {
        if (Booking.STATUS_CONFIRMED.equals(status)) {
            return R.string.status_confirmed;
        } else if (Booking.STATUS_CANCELLED.equals(status)) {
            return R.string.status_cancelled;
        }
        return R.string.status_pending;
    }

    public static int statusMessageResId(String status) {
        if (Booking.STATUS_CONFIRMED.equals(status)) {
            return R.string.travel_status_confirmed;
        } else if (Booking.STATUS_CANCELLED.equals(status)) {
            return R.string.travel_status_cancelled;
        }
        return R.string.travel_status;
    }
}