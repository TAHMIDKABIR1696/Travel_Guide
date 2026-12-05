package com.example.traveler;

import android.content.Context;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;

public class ImageHelper {

    public static void showAttractionImage(Context context, Attraction attraction,
                                           ImageView imageView, TextView noImageText) {
        boolean imageShown = false;

        // 1) A photo saved by the admin (Part 3)
        if (!attraction.imagePath.isEmpty()) {
            File photoFile = new File(attraction.imagePath);
            if (photoFile.exists()) {
                imageView.setImageURI(Uri.fromFile(photoFile));
                imageShown = true;
            }
        }

        // 2) A picture in res/drawable named like "lalbagh_fort"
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
}