package com.example.traveler;

/** Chooses the greeting for the time of the day. */
public class GreetingHelper {

    public enum PartOfDay {MORNING, AFTERNOON, EVENING}

    /** 5:00-11:59 morning, 12:00-16:59 afternoon, everything else evening. */
    public static PartOfDay partOfDay(int hourOfDay) {
        if (hourOfDay >= 5 && hourOfDay < 12) return PartOfDay.MORNING;
        if (hourOfDay >= 12 && hourOfDay < 17) return PartOfDay.AFTERNOON;
        return PartOfDay.EVENING;
    }
}