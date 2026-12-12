package com.example.traveler;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;

/**
 * A comic speech bubble that pops up, writes its text letter by letter,
 * and then keeps floating up and down.
 */
public class ComicBubble {

    private static final long POP_DURATION_MS = 450;
    private static final long TYPING_MS_PER_LETTER = 65;
    private static final long FLOAT_DURATION_MS = 1400;
    private static final float FLOAT_DISTANCE_DP = 6;
    private static final float WOBBLE_DEGREES = 1.5f;

    private final View bubbleGroup;
    private final TextView typedText;
    private final TextView sizerText;

    private ValueAnimator typingAnimator;
    private ObjectAnimator floatAnimator;
    private ObjectAnimator wobbleAnimator;

    public ComicBubble(View bubbleGroup, TextView typedText, TextView sizerText) {
        this.bubbleGroup = bubbleGroup;
        this.typedText = typedText;
        this.sizerText = sizerText;

        // Tapping the bubble closes it
        bubbleGroup.setOnClickListener(v -> dismiss());
    }

    /** Pops the bubble up, then types the message and starts floating. */
    public void start(String message) {
        sizerText.setText(message);   // invisible copy that reserves the final size
        typedText.setText("");

        bubbleGroup.setAlpha(0f);
        bubbleGroup.setScaleX(0.5f);
        bubbleGroup.setScaleY(0.5f);

        bubbleGroup.post(() -> {
            // The bubble grows out of the side that points at the logo
            bubbleGroup.setPivotX(0f);
            bubbleGroup.setPivotY(bubbleGroup.getHeight() / 2f);

            bubbleGroup.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(POP_DURATION_MS)
                    .setInterpolator(new OvershootInterpolator(1.5f))
                    .withEndAction(() -> {
                        startTyping(message);
                        startFloating();
                    })
                    .start();
        });
    }

    /** Pauses the animations while the screen is not visible. */
    public void pause() {
        pauseAnimator(typingAnimator);
        pauseAnimator(floatAnimator);
        pauseAnimator(wobbleAnimator);
    }

    public void resume() {
        resumeAnimator(typingAnimator);
        resumeAnimator(floatAnimator);
        resumeAnimator(wobbleAnimator);
    }

    /** Stops everything. Call from onDestroy, so the endless animation cannot leak. */
    public void release() {
        bubbleGroup.animate().cancel();
        cancelAnimator(typingAnimator);
        cancelAnimator(floatAnimator);
        cancelAnimator(wobbleAnimator);
    }

    // ---------- Inside ----------

    private void startTyping(String message) {
        // Count whole letters, so Bangla letters with vowel signs are not cut in half
        final List<Integer> letterEnds = new ArrayList<>();
        BreakIterator iterator = BreakIterator.getCharacterInstance();
        iterator.setText(message);
        int end = iterator.next();
        while (end != BreakIterator.DONE) {
            letterEnds.add(end);
            end = iterator.next();
        }

        typingAnimator = ValueAnimator.ofInt(0, letterEnds.size());
        typingAnimator.setDuration(letterEnds.size() * TYPING_MS_PER_LETTER);
        typingAnimator.setInterpolator(new LinearInterpolator());
        typingAnimator.addUpdateListener(animation -> {
            int letters = (int) animation.getAnimatedValue();
            typedText.setText(letters == 0 ? "" : message.substring(0, letterEnds.get(letters - 1)));
        });
        typingAnimator.start();
    }

    private void startFloating() {
        float distancePx = FLOAT_DISTANCE_DP * bubbleGroup.getResources().getDisplayMetrics().density;

        floatAnimator = ObjectAnimator.ofFloat(bubbleGroup, View.TRANSLATION_Y, 0f, -distancePx);
        floatAnimator.setDuration(FLOAT_DURATION_MS);
        floatAnimator.setRepeatCount(ValueAnimator.INFINITE);
        floatAnimator.setRepeatMode(ValueAnimator.REVERSE);
        floatAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        floatAnimator.start();

        // A tiny tilt makes it feel hand-drawn
        wobbleAnimator = ObjectAnimator.ofFloat(bubbleGroup, View.ROTATION, -WOBBLE_DEGREES, WOBBLE_DEGREES);
        wobbleAnimator.setDuration(FLOAT_DURATION_MS * 2);
        wobbleAnimator.setRepeatCount(ValueAnimator.INFINITE);
        wobbleAnimator.setRepeatMode(ValueAnimator.REVERSE);
        wobbleAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        wobbleAnimator.start();
    }

    private void dismiss() {
        cancelAnimator(typingAnimator);
        cancelAnimator(floatAnimator);
        cancelAnimator(wobbleAnimator);

        bubbleGroup.animate()
                .alpha(0f)
                .scaleX(0.5f)
                .scaleY(0.5f)
                .setDuration(250)
                .withEndAction(() -> bubbleGroup.setVisibility(View.GONE))
                .start();
    }

    private static void pauseAnimator(Animator animator) {
        if (animator != null && animator.isRunning()) animator.pause();
    }

    private static void resumeAnimator(Animator animator) {
        if (animator != null && animator.isPaused()) animator.resume();
    }

    private static void cancelAnimator(Animator animator) {
        if (animator != null) animator.cancel();
    }
}