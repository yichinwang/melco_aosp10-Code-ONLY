/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */

package com.android.systemui.service.statusbar.utils;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Base64;

import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.android.systemui.service.statusbar.meaastatusbarservice.TempInfoResolver;

import java.io.ByteArrayOutputStream;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 */
public final class GraphicUtils {
    private static final String TAG = GraphicUtils.class.getSimpleName();

    private GraphicUtils() {
    }

    public static RoundedBitmapDrawable createRoundedBitmapDrawable(Resources resources, Bitmap bitmap) {
        final int bitmapWidth = bitmap.getWidth();
        final int bitmapHeight = bitmap.getHeight();

        // Calculate the bitmap radius
        final int bitmapRadius = Math.min(bitmapWidth, bitmapHeight) / 2;
        final int bitmapSquareWidth = Math.min(bitmapWidth, bitmapHeight);

        /*
            Initializing a new empty bitmap.
            Set the bitmap size from source bitmap
        */
        final Bitmap roundedBitmap = Bitmap.createBitmap(bitmapSquareWidth, bitmapSquareWidth, Bitmap.Config.ARGB_8888);

        // Initialize a new Canvas to draw empty bitmap
        final Canvas canvas = new Canvas(roundedBitmap);

        // Calculation to draw bitmap at the circular bitmap center position
        int x = (bitmapSquareWidth - bitmapWidth) / 2;
        int y = (bitmapSquareWidth - bitmapHeight) / 2;

        canvas.drawBitmap(bitmap, x, y, null);

        final RoundedBitmapDrawable roundedBitmapDrawable = RoundedBitmapDrawableFactory.create(resources, roundedBitmap);
        roundedBitmapDrawable.setCornerRadius(bitmapRadius);
        roundedBitmapDrawable.setAntiAlias(true);

        return roundedBitmapDrawable;
    }

    public static BitmapDrawable createBitmapDrawable(Resources resources, Bitmap bitmap) {
        final int bitmapWidth = bitmap.getWidth();
        final int bitmapHeight = bitmap.getHeight();
        final int bitmapSquareWidth = Math.min(bitmapWidth, bitmapHeight);
        final Bitmap sizedBitmap = Bitmap.createBitmap(bitmapSquareWidth, bitmapSquareWidth, Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(sizedBitmap);
        int x = (bitmapSquareWidth - bitmapWidth) / 2;
        int y = (bitmapSquareWidth - bitmapHeight) / 2;
        canvas.drawBitmap(bitmap, x, y, null);
        final BitmapDrawable bitmapDrawable = new BitmapDrawable(sizedBitmap);
        bitmapDrawable.setAntiAlias(true);
        return bitmapDrawable;
    }

    public static Bitmap createBitmapFromDrawable(Drawable drawable, int defaultH, int defaultW) {
        if (drawable instanceof BitmapDrawable) {
            BitmapDrawable bitmapDrawable = (BitmapDrawable) drawable;
            if (bitmapDrawable.getBitmap() != null) {
                return bitmapDrawable.getBitmap();
            }
        }

        int h = drawable.getIntrinsicHeight();
        int w = drawable.getIntrinsicWidth();

        if (h == -1) {
            h = defaultH;
        }

        if (w == -1) {
            w = defaultW;
        }

        final Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, w, h);
        drawable.draw(canvas);

        return bitmap;
    }

    static Bitmap createBitmapFromDrawable(Drawable drawable) {
        Bitmap result = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return result;
    }

    public static Bitmap decodeSampledBitmapFromResource(Resources res, int resId,
                                                         int reqWidth, int reqHeight) {

        // First decode with inJustDecodeBounds=true to check dimensions
        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(res, resId, options);

        // Calculate inSampleSize
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);

        // Decode bitmap with inSampleSize set
        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeResource(res, resId, options);
    }

    private static int calculateInSampleSize(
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

    public static String BitmapToString(Bitmap bitmap) {
        if (bitmap != null) {
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
                final byte[] b = baos.toByteArray();

                return Base64.encodeToString(b, Base64.DEFAULT);
            } catch (Exception e) {
                GLog.w(TAG, "BitmapToString() problem while encoding bitmap = [" + bitmap + "]", e);
            }
        }

        return null;
    }

    public static Bitmap StringToBitmap(String encodedBase64String) {
        if (!TextUtils.isEmpty(encodedBase64String)) {
            try {
                final byte[] encodeByte = Base64.decode(encodedBase64String, Base64.DEFAULT);
                return BitmapFactory.decodeByteArray(encodeByte, 0, encodeByte.length);
            } catch (Exception e) {
                GLog.w(TAG, "StringToBitmap() problem while retrieving bitmap", e);
            }
        }

        return null;
    }

    /**
     * @param bitmap                the Bitmap to be scaled
     * @param threshold             the maximum dimension (either width or height) of the scaled bitmap
     * @param isNecessaryToKeepOrig is it necessary to keep the original bitmap? If not recycle the original bitmap to prevent memory leak.
     */
    public static Bitmap getScaledDownBitmap(Bitmap bitmap, int threshold, boolean isNecessaryToKeepOrig) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int newWidth = width;
        int newHeight = height;

        if (width > height && width > threshold) {
            newWidth = threshold;
            newHeight = (int) (height * (double) newWidth / width);
        }

        if (width > height && width <= threshold) {
            //the bitmap is already smaller than our required dimension, no need to resize it
            return bitmap;
        }

        if (width < height && height > threshold) {
            newHeight = threshold;
            newWidth = (int) (width * (double) newHeight / height);
        }

        if (width < height && height <= threshold) {
            //the bitmap is already smaller than our required dimension, no need to resize it
            return bitmap;
        }

        if (width == height && width > threshold) {
            newWidth = threshold;
            newHeight = newWidth;
        }

        if (width == height && width <= threshold) {
            //the bitmap is already smaller than our required dimension, no need to resize it
            return bitmap;
        }

        return getResizedBitmap(bitmap, newWidth, newHeight, isNecessaryToKeepOrig);
    }

    private static Bitmap getResizedBitmap(Bitmap bm, int newWidth, int newHeight, boolean isNecessaryToKeepOrig) {
        final int width = bm.getWidth();
        final int height = bm.getHeight();
        final double scaleWidth = ((double) newWidth) / width;
        final double scaleHeight = ((double) newHeight) / height;
        // CREATE A MATRIX FOR THE MANIPULATION
        final Matrix matrix = new Matrix();
        // RESIZE THE BIT MAP
        matrix.postScale((float) scaleWidth, (float) scaleHeight);

        // "RECREATE" THE NEW BITMAP
        final Bitmap resizedBitmap = Bitmap.createBitmap(bm, 0, 0, width, height, matrix, false);
        if (!isNecessaryToKeepOrig) {
            bm.recycle();
        }
        return resizedBitmap;
    }

    public static Icon drawExtTempToIcon(Context context, String text, boolean isFavoritesIcon,
                                         boolean drawTempUnit) {
        int size = context.getResources().getDimensionPixelSize(R.dimen.expanded_item_image_size);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(context.getResources()
                .getColor(hmi.common.resources.R.color.transparent));

        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        int shortcutColor;
        if (isFavoritesIcon) {
            shortcutColor = context.getResources().getColor(
                    hmi.common.resources.R.color.color_status_bar_alert_box_active_fg_text_color_1);
        } else {
            shortcutColor = context.getResources().getColor(
                    hmi.common.resources.R.color.color_status_bar_app_shortcut_fg_text_color_1);
        }
        paint.setColor(shortcutColor);
        int sizeValue = context.getResources().getDimensionPixelSize(R.dimen.ext_temp_shortcut_value_text_size);
        paint.setTextSize(sizeValue);
        paint.setTypeface(context.getResources().getFont(hmi.common.resources.R.font.base_bk));
        paint.setTextAlign(Paint.Align.LEFT);

        Rect r = new Rect();
        canvas.getClipBounds(r);
        int cWidth = r.width();

        paint.getTextBounds(text, 0, text.length(), r);

        double x = cWidth / 2d - r.width() / 2d - r.left;
        double y = drawTempUnit ? (paint.descent() - paint.ascent()) :
                canvas.getHeight() / 2d - (paint.descent() + paint.ascent()) / 2;
        canvas.drawText(text, (float) x, (float) y, paint);

        if (drawTempUnit) {
            text = context.getString(hmi.common.resources.R.string.vf_service_ext_text);
            y += paint.descent() - paint.ascent();
            int sizeDesc = context.getResources().getDimensionPixelSize(R.dimen.ext_temp_shortcut_desc_text_size);
            paint.setTextSize(sizeDesc);

            paint.getTextBounds(text, 0, text.length(), r);
            x = cWidth / 2d - r.width() / 2d - r.left;

            canvas.drawText(text, (float) x, (float) y, paint);
        }

        return Icon.createWithBitmap(bitmap);
    }
}
