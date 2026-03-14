/**
* @file        ScreenResolution.java
* @brief       This file contains implementation of Screen resolution
* @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
* @author      Sarath
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.resolution;

import android.content.Context;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;

/**
 * @brief Implementation for ScreenResolution class.
 *        ScreenResolution class is related to Screen resolution.
 */
public class ScreenResolution {

    /**
     * Singleton object for screen resolution
     */
    private static ScreenResolution sScreenResolution;

    /**
     * Constant for seven inch
     */
    private static final double SEVEN = 7;

    /**
     * Constant for eight inch
     */
    private static final double EIGHT = 8;

    /**
     * Constant for nine inch
     */
    private static final double NINE = 9;

    /**
     * Constant for ten inch
     */
    private static final double TEN = 10;

    /**
     * Constant for 10.25 inch screen
     */
    private static final double TEN_POINT_TWO_FIVE = 10.25;

    /**
     * Constant for 8.4 inch screen
     */
    private static final double EIGHT_POINT_FOUR = 8.4;

    /**
     * Constant for 10.1 inch screen
     */
    private static final double TEN_POINT_ONE = 10.1;

    /**
     * Constant for Deviation offset
     */
    private static final double DEVIATION_CONSTANT = .1;

    /**
     * Display metrics
     */
    private DisplayMetrics mMetrics;

    /**
     * @brief Constructor.
     * @param context : Application context.
     */
    private ScreenResolution(Context context) {
        WindowManager sWindowManager = (WindowManager) context.getSystemService(Context
                .WINDOW_SERVICE);
        Display display = null;
        if (sWindowManager != null) {
            display = sWindowManager.getDefaultDisplay();
        }
        mMetrics = new DisplayMetrics();
        if (display != null) {
            display.getRealMetrics(mMetrics);
        }
    }

    /**
     * @brief  Static method to create the singleton object.
     * @param  context : Application context.
     * @return ScreenResolution : Screen resolution singleton object.
     */
    public static synchronized ScreenResolution getInstance(Context context) {
        if (context != null && null == sScreenResolution) {
            sScreenResolution = new ScreenResolution(context);
        }
        return sScreenResolution;
    }

    /**
     * @brief  Get Screen Width in pixel.
     * @return int : Return screen width.
     */
    private int getWidth() {
        return mMetrics.widthPixels;
    }

    /**
     * @brief  Get Screen Height in pixel.
     * @return int : Return screen height.
     */
    private int getHeight() {
        return mMetrics.heightPixels;
    }

    /**
     * @brief  Get Screen Width in pixel.
     * @return int : Return pixel per inch for x-axis.
     */
    private float getXPpi() {
        return mMetrics.densityDpi;
    }

    /**
     * @brief  Get Screen Width in pixel.
     * @return int : Return pixel per inch for y-axis.
     */
    private float getYPpi() {
        return mMetrics.densityDpi;
    }

    /**
     * @brief  Method to get Screen resolution as doulble value.
     * @return double : Screen resolution as double.
     */
    private double getDiagonalDimension() {
        double size;
        Double screenWidth = getWidth() / Double.valueOf(getXPpi());
        Double screenHeight = getHeight() / Double.valueOf(getYPpi());
        size = Math.sqrt(Math.pow(screenWidth, 2) + Math.pow(screenHeight, 2));
        return size;
    }

    /**
     * @brief  Method to get screen resolution as String.
     * @return String : Screen resolution as String.
     */
    public int getScreenSize() {
        int screenSize = 0;
        double formattedInch = getDiagonalDimension();
        if (formattedInch >= (SEVEN - DEVIATION_CONSTANT) && formattedInch <= (SEVEN + DEVIATION_CONSTANT)) {
            screenSize = RadioConstants.ScreenSize.SEVEN_INCH;
        } else if (formattedInch >= (EIGHT - DEVIATION_CONSTANT) && formattedInch <= (EIGHT + DEVIATION_CONSTANT)) {
            screenSize = RadioConstants.ScreenSize.EIGHT_INCH;
        } else if (formattedInch >= (NINE - DEVIATION_CONSTANT) && formattedInch <= (NINE + DEVIATION_CONSTANT)) {
            screenSize = RadioConstants.ScreenSize.NINE_INCH;
        } else if (formattedInch >= (TEN - DEVIATION_CONSTANT) && formattedInch <= (TEN + DEVIATION_CONSTANT)) {
            screenSize = RadioConstants.ScreenSize.TEN_INCH;
        } else if (formattedInch >= (TEN_POINT_TWO_FIVE - DEVIATION_CONSTANT) && formattedInch
                <= (TEN_POINT_TWO_FIVE + DEVIATION_CONSTANT)) {
            screenSize = RadioConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH;
        } else if (formattedInch >= (EIGHT_POINT_FOUR - DEVIATION_CONSTANT) && formattedInch
                <= (EIGHT_POINT_FOUR + DEVIATION_CONSTANT)) {
            screenSize = RadioConstants.ScreenSize.EIGHT_POINT_FOUR;
        } else {
            if (formattedInch >= (TEN_POINT_ONE - DEVIATION_CONSTANT) && formattedInch
                    <= (TEN_POINT_ONE + DEVIATION_CONSTANT)) {
                if (getWidth() < getHeight()) {
                    screenSize = RadioConstants.ScreenSize.TEN_POINT_ONE_P;
                } else {
                    screenSize = RadioConstants.ScreenSize.TEN_POINT_ONE;
                }
            }
        }
        return screenSize;
    }

}
