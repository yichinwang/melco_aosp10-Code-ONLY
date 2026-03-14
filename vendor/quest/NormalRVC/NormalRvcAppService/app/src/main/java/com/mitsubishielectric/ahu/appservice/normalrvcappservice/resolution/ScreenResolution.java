/**
 * @file ScreenResolution.java
 * @brief This file contains implementation of Screen resolutioutilityn
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suhail KK
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.resolution;

import android.content.Context;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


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
     * Constant for seven inch
     */
    private static final double EIGHT = 8;

    /**
     * Constant for seven inch
     */
    private static final double NINE = 9;

    /**
     * Constant for seven inch
     */
    private static final double TEN = 10;

    /**
     * Constant for seven inch
     */
    private static final double TEN_POINT_TWO_FIVE = 10.25;

    /**
     * Comstant for 8.4 screen
     */
    private static final double EIGHT_POINT_FOUR = 8.4;

    /**
     * Comstant for 10.1 screen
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
     * Constructor
     *
     * @param context : Application context
     */
    private ScreenResolution(Context context) {
        WindowManager sWindowManager = (WindowManager) context.getSystemService(Context
                .WINDOW_SERVICE);
        Display display = sWindowManager.getDefaultDisplay();
        mMetrics = new DisplayMetrics();
        display.getRealMetrics(mMetrics);
    }

    /**
     * @param context : Application context
     * @return : ScreenResolution : Screen resolution singleton object
     * @brief : Static method to create the singleton object
     */
    public static synchronized ScreenResolution getInstance(Context context) {
        if (context != null && null == sScreenResolution) {
            sScreenResolution = new ScreenResolution(context);
        }
        return sScreenResolution;
    }

    /**
     * @return : int - Return screen width
     * @brief : Get Screen Width in pixel
     */
    private double getWidth() {
        return mMetrics.widthPixels;
    }

    /**
     * @return : int - Return screen height
     * @brief : Get Screen Height in pixel
     */
    private double getHeight() {
        return mMetrics.heightPixels;
    }

    /**
     * @return : int - Return pixel per inch for x-axis
     * @brief : Get Screen Width in pixel
     */
    private float getXPpi() {
        return mMetrics.densityDpi;
    }

    /**
     * @return : int - Return pixel per inch for y-axis
     * @brief : Get Screen Width in pixel
     */
    private float getYPpi() {
        return mMetrics.densityDpi;
    }

    /**
     * @return : double - Screen resolution as double
     * @brief : Method to get Screen resolution as doulble value
     */
    private double getDiagonalDimension() {
        double size;
        double screenWidth = getWidth() / getXPpi();
        double screenHeight = getHeight() / getYPpi();
        size = Math.sqrt(Math.pow(screenWidth, 2) + Math.pow(screenHeight, 2));
        return size;
    }

    /**
     * @return : String - Screen resolution as String
     * @brief : Method to get screen resolution as String
     */
    public int getScreenSize() {
        int screenSize = 0;
        double formattedInch = getDiagonalDimension();
        if (formattedInch >= (SEVEN - DEVIATION_CONSTANT) && formattedInch <= (SEVEN + DEVIATION_CONSTANT)) {
            screenSize = NormalRvcAppServiceConstants.ScreenSize.SEVEN_INCH;
        } else if (formattedInch >= (EIGHT - DEVIATION_CONSTANT) && formattedInch <= (EIGHT + DEVIATION_CONSTANT)) {
            screenSize = NormalRvcAppServiceConstants.ScreenSize.EIGHT_INCH;
        } else if (formattedInch >= (NINE - DEVIATION_CONSTANT) && formattedInch <= (NINE + DEVIATION_CONSTANT)) {
            screenSize = NormalRvcAppServiceConstants.ScreenSize.NINE_INCH;
        } else if (formattedInch >= (TEN - DEVIATION_CONSTANT) && formattedInch <= (TEN + DEVIATION_CONSTANT)) {
            screenSize = NormalRvcAppServiceConstants.ScreenSize.TEN_INCH;
        } else if (formattedInch >= (TEN_POINT_TWO_FIVE - DEVIATION_CONSTANT) && formattedInch
                <= (TEN_POINT_TWO_FIVE + DEVIATION_CONSTANT)) {
            screenSize = NormalRvcAppServiceConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH;
        } else if (formattedInch >= (EIGHT_POINT_FOUR - DEVIATION_CONSTANT) && formattedInch
                <= (EIGHT_POINT_FOUR + DEVIATION_CONSTANT)) {
            screenSize = NormalRvcAppServiceConstants.ScreenSize.EIGHT_POINT_FOUR;
        } else if (formattedInch >= (TEN_POINT_ONE - DEVIATION_CONSTANT) && formattedInch
                <= (TEN_POINT_ONE + DEVIATION_CONSTANT)) {
            if (getWidth() < getHeight()) {
                screenSize = NormalRvcAppServiceConstants.ScreenSize.TEN_POINT_ONE_P;
            } else {
                screenSize = NormalRvcAppServiceConstants.ScreenSize.TEN_POINT_ONE;
            }

        } else {
            TraceLog.log(Log.INFO, NormalRvcAppServiceConstants.TAG, "screen size zero");
        }
        return screenSize;
    }

}