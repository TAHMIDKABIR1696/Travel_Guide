package com.example.traveler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * SAMPLE trips made by a formula, not real schedules or prices. There is no real transport
 * service behind it. The same search always gives the same list, so the screen is stable.
 * To use a real service later, replace this class and keep the search() method.
 */
public class SampleTravelProvider {

    // Approximate city centres (latitude, longitude)
    private static final Map<String, double[]> CITY = new HashMap<>();

    static {
        CITY.put("Dhaka", new double[]{23.8103, 90.4125});
        CITY.put("Chattogram", new double[]{22.3569, 91.7832});
        CITY.put("Sylhet", new double[]{24.8949, 91.8687});
        CITY.put("Cox's Bazar", new double[]{21.4272, 91.9702});
        CITY.put("Rajshahi", new double[]{24.3745, 88.6042});
        CITY.put("Khulna", new double[]{22.8456, 89.5403});
        CITY.put("Barishal", new double[]{22.7010, 90.3535});
        CITY.put("Rangpur", new double[]{25.7439, 89.2752});
        CITY.put("Mymensingh", new double[]{24.7471, 90.4203});
    }

    // ASSUMPTION, please verify: cities left out here get no sample trips for that mode
    private static final String[] NO_TRAIN = {"Barishal"};
    private static final String[] NO_AIR = {"Khulna", "Rangpur", "Mymensingh"};

    private static final int[] BUS_TIMES = {360, 420, 540, 780, 1260, 1320, 1380};
    private static final int[] TRAIN_TIMES = {390, 480, 600, 840, 1200, 1350};
    private static final int[] AIR_TIMES = {420, 540, 660, 840, 1080, 1230};

    public static boolean isServed(TravelMode mode, String cityEn) {
        if (!CITY.containsKey(cityEn)) return false;
        String[] excluded = mode == TravelMode.TRAIN ? NO_TRAIN
                : mode == TravelMode.AIR ? NO_AIR : new String[0];
        for (String name : excluded) {
            if (name.equals(cityEn)) return false;
        }
        return true;
    }

    /** Empty if the two cities are the same or the mode does not serve one of them. */
    public static List<TravelOption> search(TravelMode mode, String fromEn, String toEn,
                                            String dateKey) {
        List<TravelOption> result = new ArrayList<>();
        if (fromEn.equals(toEn) || !isServed(mode, fromEn) || !isServed(mode, toEn)) {
            return result;
        }

        double km = straightLineKm(CITY.get(fromEn), CITY.get(toEn));
        Random random = new Random((mode.name() + fromEn + toEn + dateKey).hashCode());

        int[] slots = mode == TravelMode.BUS ? BUS_TIMES
                : mode == TravelMode.TRAIN ? TRAIN_TIMES : AIR_TIMES;
        List<Integer> times = new ArrayList<>();
        for (int time : slots) times.add(time);
        Collections.shuffle(times, random);
        int count = Math.min(5, times.size());

        for (int i = 0; i < count; i++) {
            int depart = times.get(i);
            int duration;
            int price;
            String className;
            String operator;

            if (mode == TravelMode.BUS) {
                duration = (int) Math.round(km * 1.3 / 50 * 60 * (0.9 + random.nextDouble() * 0.2));
                String[] classes = {"Non-AC", "AC", "Sleeper"};
                double[] factor = {1.0, 1.4, 1.8};
                int c = random.nextInt(classes.length);
                className = classes[c];
                price = (int) Math.round(km * 1.3 * 2.0 * factor[c] / 10) * 10;
                operator = "Sample bus " + (char) ('A' + random.nextInt(4));
            } else if (mode == TravelMode.TRAIN) {
                duration = (int) Math.round(km * 1.25 / 55 * 60 * (0.9 + random.nextDouble() * 0.2));
                String[] classes = {"Standard", "Chair car", "AC"};
                double[] factor = {1.0, 1.5, 2.2};
                int c = random.nextInt(classes.length);
                className = classes[c];
                price = (int) Math.round(km * 1.25 * 1.6 * factor[c] / 10) * 10;
                operator = "Sample train " + (char) ('A' + random.nextInt(4));
            } else {
                duration = (int) Math.round(km / 650 * 60) + 40;   // flight time plus taxi
                boolean business = random.nextInt(4) == 0;
                className = business ? "Business" : "Economy";
                price = (int) Math.round((1500 + km * 12) * (business ? 2.0 : 1.0) / 10) * 10;
                operator = "Sample airline " + (char) ('A' + random.nextInt(3));
            }
            duration = Math.max(duration, 30);
            result.add(new TravelOption(mode, fromEn, toEn, dateKey, operator, className,
                    depart, depart + duration, Math.max(price, 10)));
        }

        Collections.sort(result, new Comparator<TravelOption>() {
            @Override
            public int compare(TravelOption a, TravelOption b) {
                return Integer.compare(a.departMin, b.departMin);
            }
        });
        return result;
    }

    // Haversine distance
    static double straightLineKm(double[] a, double[] b) {
        double dLat = Math.toRadians(b[0] - a[0]);
        double dLon = Math.toRadians(b[1] - a[1]);
        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(a[0])) * Math.cos(Math.toRadians(b[0]))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 6371 * 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h));
    }
}