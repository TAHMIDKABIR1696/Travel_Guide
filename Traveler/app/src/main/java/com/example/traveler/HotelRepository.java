package com.example.traveler;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Loads the hotels from the CSV in assets (once) and keeps them in memory.
 * All screens use this class to get hotels, so the CSV is read only one time.
 * Call everything from the screen thread.
 */
public class HotelRepository {

    public enum LoadError {FILE_MISSING, NO_HOTELS, READ_FAILED}

    public interface Callback {
        void onLoaded(List<Hotel> hotels);

        void onError(LoadError error);
    }

    private static final String TAG = "HotelRepository";
    private static HotelRepository instance;

    private final Context appContext;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<Callback> waitingCallbacks = new ArrayList<>();

    private List<Hotel> hotels = null;                       // null until the file is loaded
    private final Map<Integer, Hotel> hotelsById = new HashMap<>();
    private List<String> locations = new ArrayList<>();
    private boolean loading = false;

    public static synchronized HotelRepository getInstance(Context context) {
        if (instance == null) {
            instance = new HotelRepository(context.getApplicationContext());
        }
        return instance;
    }

    private HotelRepository(Context appContext) {
        this.appContext = appContext;
    }

    /** Gives the hotels to the callback, right away if they are already loaded. */
    public void load(Callback callback) {
        if (hotels != null) {
            callback.onLoaded(hotels);
            return;
        }
        waitingCallbacks.add(callback);
        if (!loading) {
            loading = true;
            executor.execute(this::readFile);
        }
    }

    /** A screen that closes before the loading ends must call this, so it is not kept in memory. */
    public void cancel(Callback callback) {
        waitingCallbacks.remove(callback);
    }

    /** Returns null if the hotels are not loaded yet or the id does not exist. */
    /** The admin changed the hotels: the next load() reads everything again. */
    public void invalidate() {
        hotels = null;
        hotelsById.clear();
    }
    public Hotel getHotel(int id) {
        return hotelsById.get(id);
    }

    /** Every location of the data, most common first. Used for the suggestions of the location filter. */
    public List<String> getLocations() {
        return locations;
    }

    // ---------- Inside ----------

    // Runs in the background
    private void readFile() {
        HotelCsvParser.ParseResult result = null;
        LoadError error = null;

        try {
            List<List<String>> rows = CsvReader.readRows(
                    appContext.getAssets().open(HotelConfig.CSV_FILE_NAME));
            result = HotelCsvParser.parse(rows);
            result = AdminHotelRepository.apply(appContext, result);   // the admin's changes
            if (result.hotels.isEmpty()) {
                error = LoadError.NO_HOTELS;
            }
        } catch (FileNotFoundException e) {
            error = LoadError.FILE_MISSING;
        } catch (IOException | RuntimeException e) {
            Log.e(TAG, "Could not read " + HotelConfig.CSV_FILE_NAME, e);
            error = LoadError.READ_FAILED;
        }

        final HotelCsvParser.ParseResult finalResult = result;
        final LoadError finalError = error;
        mainHandler.post(() -> onReadFinished(finalResult, finalError));
    }

    // Runs on the screen thread
    private void onReadFinished(HotelCsvParser.ParseResult result, LoadError error) {
        loading = false;
        List<Callback> callbacks = new ArrayList<>(waitingCallbacks);
        waitingCallbacks.clear();

        if (error != null) {
            for (Callback callback : callbacks) callback.onError(error);
            return;
        }

        hotels = result.hotels;
        hotelsById.clear();
        for (Hotel hotel : hotels) hotelsById.put(hotel.id, hotel);
        locations = collectLocations(hotels);

        Log.i(TAG, "Loaded " + hotels.size() + " hotels from " + result.dataRows
                + " rows (duplicates skipped: " + result.duplicateRows
                + ", rows without a name skipped: " + result.skippedRows + ")");

        for (Callback callback : callbacks) callback.onLoaded(hotels);
    }

    private static List<String> collectLocations(List<Hotel> hotels) {
        final Map<String, Integer> counts = new LinkedHashMap<>();
        for (Hotel hotel : hotels) {
            if (hotel.location.isEmpty()) continue;
            Integer old = counts.get(hotel.location);
            counts.put(hotel.location, old == null ? 1 : old + 1);
        }

        List<String> result = new ArrayList<>(counts.keySet());
        Collections.sort(result, (a, b) -> {
            int byCount = Integer.compare(counts.get(b), counts.get(a));
            return byCount != 0 ? byCount : a.compareToIgnoreCase(b);
        });
        return result;
    }
}