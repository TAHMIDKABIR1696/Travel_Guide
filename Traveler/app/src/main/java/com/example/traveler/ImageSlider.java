package com.example.traveler;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ViewFlipper;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Slides the pictures of the folder app/src/main/assets/images from right to left,
 * one after the other. If the folder has no pictures, the whole slider is hidden.
 */
public class ImageSlider {

    private static final String TAG = "ImageSlider";
    private static final String IMAGE_FOLDER = "images";
    private static final long SLIDE_DELAY_MS = 3500;

    private final Context context;
    private final View sliderCard;
    private final ViewFlipper flipper;
    private final LinearLayout dotsLayout;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private int imageCount = 0;
    private boolean running = false;
    private boolean released = false;

    private final Runnable slideRunnable = new Runnable() {
        @Override
        public void run() {
            if (!running || imageCount < 2) return;
            flipper.showNext();
            updateDots();
            handler.postDelayed(this, SLIDE_DELAY_MS);
        }
    };

    public ImageSlider(Context context, View sliderCard, ViewFlipper flipper, LinearLayout dotsLayout) {
        this.context = context;
        this.sliderCard = sliderCard;
        this.flipper = flipper;
        this.dotsLayout = dotsLayout;

        flipper.setInAnimation(AnimationUtils.loadAnimation(context, R.anim.slide_in_right));
        flipper.setOutAnimation(AnimationUtils.loadAnimation(context, R.anim.slide_out_left));
    }

    /** Reads the pictures in the background, then shows them. */
    public void load() {
        final int targetWidth = context.getResources().getDisplayMetrics().widthPixels;

        executor.execute(() -> {
            List<Bitmap> bitmaps = readBitmaps(targetWidth);
            handler.post(() -> {
                if (!released) showBitmaps(bitmaps);
            });
        });
    }

    /** Starts (or continues) sliding. Call from onStart. */
    public void start() {
        running = true;
        handler.removeCallbacks(slideRunnable);
        if (imageCount > 1) {
            handler.postDelayed(slideRunnable, SLIDE_DELAY_MS);
        }
    }

    /** Pauses sliding. Call from onStop. */
    public void stop() {
        running = false;
        handler.removeCallbacks(slideRunnable);
    }

    /** Call from onDestroy. */
    public void release() {
        released = true;
        stop();
        executor.shutdownNow();
    }

    // ---------- Inside ----------

    private static final List<String> HOME_IMAGES = Arrays.asList("home.jpg", "home1.jpg", "home2.jpg");

    private List<Bitmap> readBitmaps(int targetWidth) {
        List<Bitmap> bitmaps = new ArrayList<>();
        AssetManager assets = context.getAssets();

        for (String fileName : HOME_IMAGES) {
            Bitmap bitmap = decodeAsset(assets, IMAGE_FOLDER + "/" + fileName, targetWidth);
            if (bitmap != null) bitmaps.add(bitmap);
        }
        return bitmaps;
    }

    // Loads a picture in a smaller size, so big photos cannot use up the phone's memory
    private static Bitmap decodeAsset(AssetManager assets, String path, int targetWidth) {
        try {
            BitmapFactory.Options sizeOnly = new BitmapFactory.Options();
            sizeOnly.inJustDecodeBounds = true;
            try (InputStream stream = assets.open(path)) {
                BitmapFactory.decodeStream(stream, null, sizeOnly);
            }

            int sampleSize = 1;
            while (sizeOnly.outWidth / (sampleSize * 2) >= targetWidth) {
                sampleSize *= 2;
            }

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize;
            try (InputStream stream = assets.open(path)) {
                return BitmapFactory.decodeStream(stream, null, options);
            }
        } catch (IOException e) {
            return null;
        }
    }

    private void showBitmaps(List<Bitmap> bitmaps) {
        imageCount = bitmaps.size();

        if (imageCount == 0) {
            Log.w(TAG, "No pictures found in assets/" + IMAGE_FOLDER + " - slider hidden");
            sliderCard.setVisibility(View.GONE);
            return;
        }

        for (Bitmap bitmap : bitmaps) {
            ImageView imageView = new ImageView(context);
            imageView.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setImageBitmap(bitmap);
            imageView.setContentDescription(context.getString(R.string.slider_image_description));
            flipper.addView(imageView);
        }

        buildDots();
        updateDots();

        if (running) {
            start();   // the screen was already visible while the pictures were loading
        }
    }

    private void buildDots() {
        dotsLayout.removeAllViews();
        if (imageCount < 2) return;   // one picture needs no dots

        float density = context.getResources().getDisplayMetrics().density;
        int dotSize = (int) (8 * density);
        int dotMargin = (int) (4 * density);

        for (int i = 0; i < imageCount; i++) {
            View dot = new View(context);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dotSize, dotSize);
            params.setMargins(dotMargin, 0, dotMargin, 0);
            dot.setLayoutParams(params);
            dotsLayout.addView(dot);
        }
    }

    private void updateDots() {
        int current = flipper.getDisplayedChild();
        for (int i = 0; i < dotsLayout.getChildCount(); i++) {
            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.OVAL);
            shape.setColor(i == current ? 0xFFFFFFFF : 0x88FFFFFF);
            dotsLayout.getChildAt(i).setBackground(shape);
        }
    }
}