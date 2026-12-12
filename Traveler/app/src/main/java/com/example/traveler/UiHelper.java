package com.example.traveler;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Small helpers used by many screens. */
public class UiHelper {

    /**
     * Keeps a view clear of the status bar (top) and the navigation bar (bottom)
     * by adding their height to the view's padding.
     */
    public static void applyInsets(View view, boolean addTop, boolean addBottom) {
        applyInsets(view, addTop, addBottom, false);
    }

    /** includeKeyboard: also keep the view above the on-screen keyboard. */
    public static void applyInsets(View view, boolean addTop, boolean addBottom,
                                   boolean includeKeyboard) {
        final int startLeft = view.getPaddingLeft();
        final int startTop = view.getPaddingTop();
        final int startRight = view.getPaddingRight();
        final int startBottom = view.getPaddingBottom();
        final int types = WindowInsetsCompat.Type.systemBars()
                | WindowInsetsCompat.Type.displayCutout()
                | (includeKeyboard ? WindowInsetsCompat.Type.ime() : 0);

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(types);
            v.setPadding(startLeft,
                    startTop + (addTop ? bars.top : 0),
                    startRight,
                    startBottom + (addBottom ? bars.bottom : 0));
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(view);
    }

    /** Turns a TextView into a rounded, coloured label (white text). */
    public static void styleCategoryChip(TextView chip, int backgroundColor) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(backgroundColor);
        background.setCornerRadius(chip.getResources().getDisplayMetrics().density * 14);
        chip.setBackground(background);
        chip.setTextColor(Color.WHITE);
    }
    /** The short status word: Pending, Confirmed or Cancelled. */
    public static int statusLabelResId(String status) {
        if (Booking.STATUS_CONFIRMED.equals(status)) return R.string.status_confirmed;
        if (Booking.STATUS_CANCELLED.equals(status)) return R.string.status_cancelled;
        return R.string.status_pending;
    }

    /** The sentence that explains the status to the traveler. */
    public static int statusMessageResId(String status) {
        if (Booking.STATUS_CONFIRMED.equals(status)) return R.string.travel_status_confirmed;
        if (Booking.STATUS_CANCELLED.equals(status)) return R.string.travel_status_cancelled;
        return R.string.travel_status;
    }
}