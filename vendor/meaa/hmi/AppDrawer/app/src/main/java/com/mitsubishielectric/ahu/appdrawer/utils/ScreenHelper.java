/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.utils;

import android.content.Context;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import com.mitsubishielectric.ahu.appdrawer.R;

/**
 * Created by Mykhailo Dubrovskyi (mykhailo.dubrovskyi@globallogic.com)
 */
public final class ScreenHelper {
    public static final String RES10_1 = "10.1_inches";
    public static final String RES10_25 = "10.25_inches";
    public static final String RES8_4 = "8.4_inches";
    public static final String RES7 = "7_inches";


    private static ScreenHelper screenHelper;

    private double xInches;
    private double yInches;
    private double diagonalInches;
    private DisplayMetrics displayMetrics;
    private String diagonalValue;

    public static ScreenHelper getInstance(Context context) {
        if(screenHelper == null) {
            screenHelper = new ScreenHelper(context);
        }

        return screenHelper;
    }

    public boolean isResolution7() { return diagonalValue.equals(RES7); }

    public boolean isResolution8_4() { return diagonalValue.equals(RES8_4); }

    public boolean isResolution10_1() { return diagonalValue.equals(RES10_1); }

    public boolean isResolution10_25() {
        return diagonalValue.equals(RES10_25);
    }

    private boolean compareValues(double v1, double v2) {
        return Math.abs(v1 - v2) < 0.00001;
    }

    private ScreenHelper(Context context) {
        displayMetrics = new DisplayMetrics();
        WindowManager windowManager = (WindowManager)context.getSystemService(Context.WINDOW_SERVICE);
        windowManager.getDefaultDisplay().getRealMetrics(displayMetrics);
        diagonalValue = context.getApplicationContext().getResources().getString(R.string.screen_diagonal);
    }
}
