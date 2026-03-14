/**
 * @file        DisplayUtils.java
 * @brief       This file contains the common utility functions for Siriusxm
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for DisplayUtils class.
 *        DisplayUtils class contains the common utility functions applicable for Display.
 */
public class DisplayUtils {

    /**
     * @brief DisplayUtils Constructor
     */
    private DisplayUtils() {
        // Empty constructor.
    }

    /**
     * @brief Method to get the current screen size.
     * @param context : Current context.
     * @return int : current screen size.
     */
    private static int getScreenSize(Context context) {
        TraceLog.entryLog();
        ScreenResolution screenResolution = ScreenResolution.getInstance(context);
        int screenSize = SiriusxmConstants.ZERO_VALUE;
        if (screenResolution != null) {
            screenSize = screenResolution.getScreenSize();
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen Resolution object is null");
        }
        TraceLog.log(Log.INFO, TAG, "screenSize: " + screenSize);
        TraceLog.exitLog();
        return screenSize;
    }

    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isSeven(Context context) {
        TraceLog.entryLog();
        int screenSize = getScreenSize(context);
        TraceLog.exitLog();
        return screenSize == SxmConstants.ScreenSize.SEVEN_INCH;
    }

    /**
     * @brief  Method to check the current screen size.
     * @param  context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isTenPointTwoFive(Context context) {
        TraceLog.entryLog();
        int screenSize = getScreenSize(context);
        TraceLog.exitLog();
        return screenSize == SxmConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH;
    }

    /**
     * @brief  Method to check the current screen size.
     * @param  context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isEightPointFour(Context context) {
        TraceLog.entryLog();
        int screenSize = getScreenSize(context);
        TraceLog.exitLog();
        return screenSize == SxmConstants.ScreenSize.EIGHT_POINT_FOUR;
    }

    /**
     * @brief  Method to check the current screen size.
     * @param  context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isTenPointOneP(Context context) {
        TraceLog.entryLog();
        int screenSize = getScreenSize(context);
        TraceLog.exitLog();
        return screenSize == SxmConstants.ScreenSize.TEN_POINT_ONE_P;
    }

    /**
     * @brief  Method to check the current screen size.
     * @param  context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isTenPointOneL(Context context) {
        TraceLog.entryLog();
        int screenSize = getScreenSize(context);
        TraceLog.exitLog();
        return screenSize == SxmConstants.ScreenSize.TEN_POINT_ONE;
    }

    /**
     * @brief  Method to get the preset item count.
     * @param  context : instance of application context.
     * @return int : total preset item count need to show.
     */
    public static int getTotalPresetCount(Context context) {
        int totalPresetCount;
        if (isTenPointOneL(context)) {
            totalPresetCount = SiriusxmConstants.SXM_PRESET_TOTAL_ITEM_NAFTA_10P1L;
        } else {
            totalPresetCount = SiriusxmConstants.SXM_PRESET_TOTAL_ITEM_NAFTA;
        }
        TraceLog.log(Log.INFO, TAG, " totalPresetCount: " + totalPresetCount);
        return totalPresetCount;
    }

}