package com.example.traveler;

import android.content.Context;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

/** Turns hotel numbers into texts. Numbers use normal digits in both languages, like in the data. */
public class HotelFormatter {

    /** Example: 8.2 */
    public static String formatRating(double rating) {
        return String.format(Locale.US, "%.1f", rating);
    }

    /**
     * Example: "146,026". If a currency is set in HotelConfig, it is added in front: "BDT 146,026".
     * Without a verified currency, only the number is shown.
     */
    public static String formatPrice(double price) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        String pattern = (price == Math.floor(price)) ? "#,##0" : "#,##0.00";
        String number = new DecimalFormat(pattern, symbols).format(price);

        String currency = HotelConfig.PRICE_CURRENCY.trim();
        return currency.isEmpty() ? number : currency + " " + number;
    }

    /** Example: "1,304 reviews" or "1 review" (in the current language). */
    public static String formatReviews(Context context, int count) {
        String number = NumberFormat.getIntegerInstance(Locale.US).format(count);
        return context.getResources().getQuantityString(R.plurals.hotel_reviews, count, number);
    }

    /** The small text under the price. It says when the currency is not known. */
    public static String getPriceCaption(Context context) {
        boolean currencyKnown = !HotelConfig.PRICE_CURRENCY.trim().isEmpty();
        return context.getString(currencyKnown
                ? R.string.hotel_price_caption
                : R.string.hotel_price_caption_unknown_currency);
    }

    /** Example: "1,204" */
    public static String formatNumber(int number) {
        return NumberFormat.getIntegerInstance(Locale.US).format(number);
    }
}