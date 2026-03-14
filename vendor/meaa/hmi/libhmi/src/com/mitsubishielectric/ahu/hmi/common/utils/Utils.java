package com.mitsubishielectric.ahu.hmi.common.utils;

import android.graphics.BitmapFactory;
import android.util.Log;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class Utils {
    private static final boolean DEBUG = false;

    /**
     * Calculates a sample size value of {@link android.graphics.BitmapFactory.Options#inSampleSize}
     * that is a power of two based on a target width and height. It is used when Bitmap
     * is bigger then needed and we want to decode smaller version.
     *
     * @param options which was decoded with original Bitmap and set value inJustDecodeBounds = true.
     * @param reqWidth desired Bitmap width
     * @param reqHeight desired Bitmap height
     * @return inSampleSize value
     */
    public static int calculateInSampleSize(
            BitmapFactory.Options options, int reqWidth, int reqHeight) {
        // Raw height and width of image
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {

            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            // Calculate the largest inSampleSize value that is a power of 2 and keeps both
            // height and width larger than the requested height and width.
            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }

        return inSampleSize;
    }

    public static boolean isDebug(String tag) {
        return DEBUG || Log.isLoggable(tag, Log.DEBUG);
    }
}
