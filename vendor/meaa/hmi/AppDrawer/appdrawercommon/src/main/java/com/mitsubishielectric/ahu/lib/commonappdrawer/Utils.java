/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Locale;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class Utils {
    private final static double KILOMETERS_IN_MILE = 0.621371d;
    private final static String TAG = Utils.class.getSimpleName();
    private static final String HMI_RESOURCES_PACKAGE_NAME = "hmi.common.resources";
    private static final String PROXI_COUNTRY_CODE = "PROXI_COUNTRY_CODE";
    private static final int HONG_KONG_COUNTRY_CODE = 91;

    /**
     * Provide resId by name of drawable
     *
     * @param context
     * @param drawableResName
     * @return
     */
    @Deprecated
    public static final int findDrawableResourceByName(@NonNull Context context, @NonNull String drawableResName) {
        return context.getResources().getIdentifier(drawableResName, "drawable",
                HMI_RESOURCES_PACKAGE_NAME);
    }

    /**
     * Provide Drawable resource by its name
     *
     * @param context         {@link Context}
     * @param drawableResName name of {@link Drawable} resource
     * @return {@link Drawable} with given name or null if nothing has been found
     */
    @Nullable
    public static final Drawable findDrawableByName(@NonNull Context context, @NonNull String drawableResName) {
        Drawable result = null;
        Resources resources = context.getResources();
        final int resId = resources.getIdentifier(drawableResName, "drawable",
                HMI_RESOURCES_PACKAGE_NAME);
        if (resId != 0) {
            result = resources.getDrawable(resId, context.getTheme());
        }

        return result;
    }

    public static boolean isDebug(String tag) {
        return Constants.DEBUG || Log.isLoggable(tag, Log.DEBUG);
    }

    /**
     * Provide String resource by its name
     *
     * @param context       {@link Context}
     * @param stringResName name of string resource
     * @return string with given name or null if nothing has been found
     */
    @Nullable
    public static String findCommonStringByName(Context context, String stringResName) {
        String result = null;
        if (stringResName != null) {
            Resources resources = context.getResources();
            final int resId = resources.getIdentifier(stringResName, "string", HMI_RESOURCES_PACKAGE_NAME);
            if (resId != 0) {
                result = resources.getString(resId);
            } else {
                GLog.d(TAG, "findCommonStringByName: stringResName = " + stringResName + ", id not found");
            }
        }
        return result;
    }

    /**
     * Copies your database from your local assets-folder to the just created
     * empty database in the system folder, from where it can be accessed and
     * handled. This is done by transfering bytestream.
     */
    public static final void copyFromAssets(@NonNull Context context, @NonNull String fileName, @NonNull String databasePath) throws IOException {
        // Open your local db as the input stream
        InputStream input = context.getAssets().open(fileName);
        // Try to open the empty db as the output stream
        try (OutputStream output = new FileOutputStream(databasePath)) {
            // transfer bytes from the input file to the output file
            byte[] buffer = new byte[1024];
            int length;
            while ((length = input.read(buffer)) > 0) {
                output.write(buffer, 0, length);
            }
            // Close the streams
            output.flush();
            output.close();
            input.close();
        }
    }

    /**
     * This method converts dp unit to equivalent pixels, depending on device density.
     *
     * @param dp      A value in dp (density independent pixels) unit. Which we need to convert into pixels
     * @param context Context to get resources and device specific display metrics
     * @return A float value to represent px equivalent to dp depending on device density
     */
    public static float convertDpToPixel(float dp, @NonNull Context context) {
        final Resources resources = context.getResources();
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, resources.getDisplayMetrics());
    }

    /**
     * This method converts device specific pixels to density independent pixels.
     *
     * @param px      A value in px (pixels) unit. Which we need to convert into db
     * @param context Context to get resources and device specific display metrics
     * @return A float value to represent dp equivalent to px value
     */
    public static float convertPixelsToDp(float px, @NonNull Context context) {
        final Resources resources = context.getResources();
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_PX, px, resources.getDisplayMetrics());
    }

    /**
     * Converts kilometers to miles
     *
     * @param kilometers
     * @return miles
     */
    public static int convertKmToMiles(int kilometers) {
        return (int) (kilometers * KILOMETERS_IN_MILE);
    }

    /**
     * Calculates a sample size value of {@link BitmapFactory.Options#inSampleSize}
     * that is a power of two based on a target width and height. It is used when Bitmap
     * is bigger then needed and we want to decode smaller version.
     *
     * @param options   which was decoded with original Bitmap and set value inJustDecodeBounds = true.
     * @param reqWidth  desired Bitmap width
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

    public static Icon convertDrawableToIcon(Context c, Drawable drawable) {
        if (drawable == null) {
            return Icon.createWithResource(c, R.drawable.ic_default_app);
        }
        if (drawable.getIntrinsicWidth() <= 0 || drawable.getIntrinsicHeight() <= 0) {
            GLog.i(TAG, "convertDrawableToBitmap:" + "drawable has inappropriate size!");
            return Icon.createWithResource(c, R.drawable.ic_default_app);
        }

        if (drawable instanceof BitmapDrawable) {
            BitmapDrawable bitmapDrawable = (BitmapDrawable) drawable;
            return Icon.createWithBitmap(bitmapDrawable.getBitmap());
        } else {
            Bitmap bitmap = createBitmapFromDrawable(drawable);
            return Icon.createWithBitmap(bitmap);
        }
    }

    public static Bitmap createBitmapFromDrawable(Drawable drawable) {
        Bitmap result = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return result;
    }

    public static byte[] convertBitmapToByteArray(Bitmap bmp) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 100, bos);
        return bos.toByteArray();
    }

    public static Bitmap decodeBitmapFromByteArray(byte[] bitmapData) {
        Bitmap result;
        result = BitmapFactory.decodeByteArray(bitmapData, 0, bitmapData.length);
        return result;
    }

    public static Drawable getDisabledDrawable(Drawable drawable) {
        if (drawable != null && drawable.isStateful()) {
            Drawable tempDrawable = drawable.getConstantState().newDrawable().mutate();
            int[] drawableState = new int[]{-android.R.attr.state_enabled};
            tempDrawable.setState(drawableState);
            return tempDrawable.getCurrent();
        } else {
            return drawable;
        }
    }

    /**
     * Calculates and returns the rectangle from the provided view
     * in absolute coordinates on the screen
     *
     * @param view - View to calculate rectangle from. Can not be null
     * @return Rect - Rectangle in absolute coordinates on the screen. Can not be null
     */
    public final @NonNull
    Rect getRectOnScreen(@NonNull final View view) {
        int[] locationOnScreen = new int[2];
        Rect rect = new Rect();
        view.getLocationOnScreen(locationOnScreen);
        view.getGlobalVisibleRect(rect);
        rect.offsetTo(locationOnScreen[0], locationOnScreen[1]);

        String logString = String.format(Locale.US, "getRectOnScreen(%s) => %s", view, rect);
        GLog.d(TAG, logString);
        return rect;
    }

    public static boolean isLocaleRtL() {
        return TextUtils.getLayoutDirectionFromLocale(Locale.getDefault())
                == View.LAYOUT_DIRECTION_RTL;
    }

    public static String getApplicationUniqueNameByPackage(
            List<R1LApplication> allApps, String appPackage) {
        final StringBuilder name = new StringBuilder();
        allApps.stream()
            .filter(application -> application.getPackageName().equals(appPackage))
            .findFirst()
            .ifPresent(application -> name.append(application.getUniqueName()));

        return name.length() == 0 ? null : name.toString();
    }

    public static String getApplicationPackageByUniqueName(
            List<R1LApplication> allApps, String appUniqueName) {
        final StringBuilder appPackage = new StringBuilder();
        allApps.stream()
            .filter(application -> application.getUniqueName().equals(appUniqueName))
            .findFirst()
            .ifPresent(application -> appPackage.append(application.getPackageName()));

        return appPackage.length() == 0 ? null : appPackage.toString();
    }
}
