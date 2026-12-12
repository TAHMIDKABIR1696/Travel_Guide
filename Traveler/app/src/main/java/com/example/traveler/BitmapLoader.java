package com.example.traveler;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.IOException;
import java.io.InputStream;

/** Loads a picture from the assets folder in a smaller size, so big photos cannot fill the memory. */
public class BitmapLoader {

    /** Returns null if the picture cannot be read. Call it away from the screen thread. */
    public static Bitmap decodeAsset(AssetManager assets, String path, int targetWidth) {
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
}