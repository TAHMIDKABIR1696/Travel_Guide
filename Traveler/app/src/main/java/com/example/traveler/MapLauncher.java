package com.example.traveler;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

/** Opens a place on the map. Needs no API key: it hands the search to the phone's map app. */
public class MapLauncher {

    public static void openSearch(Context context, String query) {
        // 1) The phone's map app
        if (start(context, Uri.parse("geo:0,0?q=" + Uri.encode(query)))) return;
        // 2) No map app: the same search in the web browser (official Google Maps URL format)
        if (start(context, Uri.parse(
                "https://www.google.com/maps/search/?api=1&query=" + Uri.encode(query)))) return;
        Toast.makeText(context, R.string.map_app_not_found, Toast.LENGTH_LONG).show();
    }

    private static boolean start(Context context, Uri uri) {
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException e) {
            return false;
        }
    }
}