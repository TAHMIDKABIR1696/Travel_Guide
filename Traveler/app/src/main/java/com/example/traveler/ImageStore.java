package com.example.traveler;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Copies a picked photo into the app, made smaller and turned the right way up. */
public class ImageStore {

    private static final int MAX_SIDE = 1600;

    /** Returns the path of the saved copy, or null if it failed. Run it in the background. */
    public static String importPhoto(Context context, Uri uri) {
        File temp = new File(context.getCacheDir(), "picked_photo");
        try {
            try (InputStream in = context.getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(temp)) {
                if (in == null) return null;
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            }

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(temp.getPath(), options);
            options.inSampleSize = 1;
            while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > MAX_SIDE) {
                options.inSampleSize *= 2;
            }
            options.inJustDecodeBounds = false;
            Bitmap bitmap = BitmapFactory.decodeFile(temp.getPath(), options);
            if (bitmap == null) return null;

            Matrix turn = new Matrix();
            int orientation = new ExifInterface(temp.getPath())
                    .getAttributeInt(ExifInterface.TAG_ORIENTATION, 1);
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) turn.postRotate(90);
            if (orientation == ExifInterface.ORIENTATION_ROTATE_180) turn.postRotate(180);
            if (orientation == ExifInterface.ORIENTATION_ROTATE_270) turn.postRotate(270);
            bitmap = Bitmap.createBitmap(bitmap, 0, 0,
                    bitmap.getWidth(), bitmap.getHeight(), turn, true);

            File folder = new File(context.getFilesDir(), "attraction_images");
            if (!folder.exists() && !folder.mkdirs()) return null;
            File result = new File(folder, "photo_" + System.currentTimeMillis() + ".jpg");
            try (OutputStream out = new FileOutputStream(result)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
            }
            return result.getPath();
        } catch (IOException | SecurityException e) {
            return null;
        } finally {
            temp.delete();
        }
    }

    public static void delete(String path) {
        if (path != null && !path.isEmpty()) new File(path).delete();
    }
}