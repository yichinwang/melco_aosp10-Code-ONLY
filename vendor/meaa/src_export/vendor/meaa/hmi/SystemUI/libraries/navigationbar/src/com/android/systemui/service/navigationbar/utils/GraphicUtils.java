/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */

package com.android.systemui.service.navigationbar.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.Base64;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import android.content.Context;
import android.graphics.Point;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;


import java.io.ByteArrayOutputStream;

/**
 * Created by Oleksandr Stetsko (oleksandr.strelchuk@globallogic.com)
 */
public final class GraphicUtils {
    private static final String TAG = GraphicUtils.class.getSimpleName();

    private GraphicUtils() {
    }

    public static String drawableToString(Drawable drawable) {

        int[] state = new int[] {android.R.attr.state_enabled};
        drawable.setState(state);

        Bitmap bitmap = null;
        if (drawable instanceof BitmapDrawable) {
            BitmapDrawable bitmapDrawable = (BitmapDrawable) drawable;
            if (bitmapDrawable.getBitmap() != null) {
                bitmap = bitmapDrawable.getBitmap();
            }
        }

        if (bitmap == null) {
            int h = drawable.getIntrinsicHeight();
            int w = drawable.getIntrinsicWidth();
            bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            final Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, w, h);
            drawable.draw(canvas);
        }

        return bitmapToString(bitmap);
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


    public static String bitmapToString(Bitmap bitmap) {
        if (bitmap != null) {
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
                final byte[] b = baos.toByteArray();

                return Base64.encodeToString(b, Base64.DEFAULT);
            } catch (Exception e) {
                GLog.w(TAG, "BitmapToString() problem while encoding bitmap = [" + bitmap + "]");
            }
        }

        return null;
    }

    public static Bitmap stringToBitmap(String encodedBase64String) {
        if (!TextUtils.isEmpty(encodedBase64String)) {
            try {
                final byte[] encodeByte = Base64.decode(encodedBase64String, Base64.DEFAULT);
                return BitmapFactory.decodeByteArray(encodeByte, 0, encodeByte.length);
            } catch (Exception e) {
                GLog.w(TAG, "StringToBitmap() problem while retrieving bitmap");
            }
        }

        return null;
    }

    /**
     * Compare physical width of screen and windows manager screen
     * equal if navigation bar located horizontal
     * @param context of application
     * @return true if physical and windows manager screen is the same
     */
    public static boolean isHorizontalNavigationBar(Context context) {
        final DisplayMetrics dm = context.getResources().getDisplayMetrics();
        final WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        final Display display = windowManager.getDefaultDisplay();
        final Point size = new Point();
        display.getRealSize(size);
        return dm.widthPixels == size.x;
    }

}
