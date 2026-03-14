/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Locale;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 07.07.20
 */
public final class Utils {

    private static final String TAG = Utils.class.getSimpleName();

    /**
     * Calculates and returns the rectangle from the provided view
     * in absolute coordinates on the screen
     */
    public final Rect getRectOnScreen(final View view) {
        int[] locationOnScreen = new int[2];
        Rect rect = new Rect();
        view.getLocationOnScreen(locationOnScreen);
        view.getGlobalVisibleRect(rect);
        rect.offsetTo(locationOnScreen[0], locationOnScreen[1]);

        String logString = String.format(Locale.US, "getRectOnScreen(%s) => %s", view, rect);
        GLog.d(TAG, logString);
        return rect;
    }

    /**
     * Provides bitmap from drawable
     * @param drawable
     * @return
     */
    public final Bitmap drawableToBitmap(Drawable drawable) {
        Bitmap bitmap = null;
        if (drawable == null) {
            return null;
        }

        if (drawable instanceof BitmapDrawable) {
            BitmapDrawable bitmapDrawable = (BitmapDrawable) drawable;
            if (bitmapDrawable.getBitmap() != null) {
                return bitmapDrawable.getBitmap();
            }
        }

        if (drawable.getIntrinsicWidth() <= 0 || drawable.getIntrinsicHeight() <= 0) {
            bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888); // Single color bitmap will be created of 1x1 pixel
        } else {
            bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        }

        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }


}
