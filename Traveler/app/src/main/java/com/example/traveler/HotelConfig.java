package com.example.traveler;

/**
 * The few settings that change when a verified Dhaka hotel file replaces the current one.
 * Everything else in the hotel feature reads its data from the CSV only.
 */
public class HotelConfig {

    /** The hotel file inside app/src/main/assets. Replace the file (same columns) to change the data. */
    public static final String CSV_FILE_NAME = "booking_hotel.csv";

    /**
     * Set this to true ONLY after the CSV has been checked and contains real hotels in Dhaka.
     * While it is false, the app tells the user that the hotels are sample data.
     */
    public static final boolean DATASET_IS_VERIFIED_DHAKA = false;

    /**
     * The currency of the prices, for example "BDT".
     * Leave it empty while the currency is not verified. Prices are then shown without a currency.
     */
    public static final String PRICE_CURRENCY = "";

    /** Ratings above this number are treated as invalid and ignored. */
    public static final double MAX_RATING = 10;
}