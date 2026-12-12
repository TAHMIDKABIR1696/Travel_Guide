package com.example.traveler;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

public class ImageHelper {

    public static void showAttractionImage(Context context, Attraction attraction,
                                           ImageView imageView, TextView noImageText) {
        boolean imageShown = false;

        // 1) A photo saved by the admin
        if (!attraction.imagePath.isEmpty()) {
            File photoFile = new File(attraction.imagePath);
            if (photoFile.exists()) {
                imageView.setImageURI(Uri.fromFile(photoFile));
                imageShown = true;
            }
        }

        // 2) A picture in assets/images (e.g. "Lalbagh Fort.jpg", "Ahsan Manzil.jpg")
        if (!imageShown) {
            Bitmap bitmap = loadFromAssets(context, attraction);
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap);
                imageShown = true;
            }
        }

        // 3) A picture in res/drawable named like "lalbagh_fort"
        if (!imageShown) {
            int drawableId = context.getResources().getIdentifier(
                    attraction.getImageName(), "drawable", context.getPackageName());
            if (drawableId != 0) {
                imageView.setImageResource(drawableId);
                imageShown = true;
            }
        }

        imageView.setVisibility(imageShown ? View.VISIBLE : View.GONE);
        noImageText.setVisibility(imageShown ? View.GONE : View.VISIBLE);
    }

    private static Bitmap loadFromAssets(Context context, Attraction attraction) {
        try {
            AssetManager assets = context.getAssets();
            String[] files = assets.list("images");
            if (files == null) return null;

            String targetSlug = attraction.getImageName();   // e.g. "lalbagh_fort" or "ahsan_manzil"
            for (String file : files) {
                String lower = file.toLowerCase(Locale.ROOT);
                if (lower.startsWith("home")) continue;

                int dotIndex = lower.lastIndexOf('.');
                String nameWithoutExt = dotIndex > 0 ? lower.substring(0, dotIndex) : lower;
                String fileSlug = nameWithoutExt.replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");

                if (targetSlug.equals(fileSlug) || targetSlug.startsWith(fileSlug) || fileSlug.startsWith(targetSlug)) {
                    int targetWidth = context.getResources().getDisplayMetrics().widthPixels;
                    return BitmapLoader.decodeAsset(assets, "images/" + file, targetWidth);
                }
            }
        } catch (IOException e) {
            // ignore
        }
        return null;
    }
}
