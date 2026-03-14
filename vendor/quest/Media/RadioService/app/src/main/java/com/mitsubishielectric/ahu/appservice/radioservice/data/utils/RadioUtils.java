/**
 * @file        RadioUtils.java
 * @brief       This file contains the common utility functions for Radio
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.TAG;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for RadioUtils class.
 *        RadioUtils class contains the common utility functions applicable for Radio.
 */
public class RadioUtils {

    /**
     * Instance of ScreenResolution.
     */
    private static ScreenResolution sScreenResolution;

    /**
     * @brief RadioUtils Constructor
     */
    private RadioUtils() {
    }

    /**
     * @brief Method to get the current screen size.
     * @param context : Current context.
     * @return int : current screen size.
     */
    private static int getScreenSize(Context context) {
        TraceLog.entryLog();
        sScreenResolution = ScreenResolution.getInstance(context);
        int screenSize = RadioConstants.DEFAULT_VALUE;
        if (sScreenResolution != null) {
            screenSize = sScreenResolution.getScreenSize();
        } else {
            TraceLog.log(Log.INFO, TAG, "MediaUtils ScreenResolution");
        }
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
        return screenSize == RadioConstants.ScreenSize.SEVEN_INCH;
    }

    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isTenPointTwoFive(Context context) {
        TraceLog.entryLog();
        int screenSize = getScreenSize(context);
        TraceLog.exitLog();
        return screenSize == RadioConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH;
    }

    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isEightPointFour(Context context) {
        TraceLog.entryLog();
        int screenSize = getScreenSize(context);
        TraceLog.exitLog();
        return screenSize == RadioConstants.ScreenSize.EIGHT_POINT_FOUR;
    }

    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isTenPointOneP(Context context) {
        TraceLog.entryLog();
        int screenSize = getScreenSize(context);
        TraceLog.exitLog();
        return screenSize == RadioConstants.ScreenSize.TEN_POINT_ONE_P;
    }

    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isTenPointOneL(Context context) {
        TraceLog.entryLog();
        int screenSize = getScreenSize(context);
        TraceLog.exitLog();
        return screenSize == RadioConstants.ScreenSize.TEN_POINT_ONE;
    }

    /**
     * @brief  Method to get the preset count per bank/page.
     * @param  marketType : current market type.
     * @param  context : instance of application context.
     * @return int : preset count need to show.
     */
    public static int getPresetCountPerBank(int marketType, Context context) {
        TraceLog.entryLog();
        int presetCount;
        if (isSeven(context)) {
            presetCount = (marketType == RadioConstants.MarketType.MARKET_TYPE_LATAM)
                    ? RadioConstants.CONST_FOUR : RadioConstants.CONST_FIVE;
        } else if (isTenPointOneL(context) || isTenPointTwoFive(context)) {
            presetCount = RadioConstants.CONST_SIX;
        } else if (isTenPointOneP(context)) {
            presetCount = RadioConstants.CONST_THREE;
        } else {
            presetCount = RadioConstants.CONST_FIVE;
        }
        TraceLog.log(Log.INFO, TAG, " marketType: " + marketType + " presetCount: " + presetCount);
        TraceLog.exitLog();
        return presetCount;
    }

    /**
     * @brief  Method to get the number of banks in mixed presets.
     * @param  context : instance of application context.
     * @return int : number of pages in mixed preset.
     */
    public static int getPresetBankCount(Context context) {
        TraceLog.entryLog();
        int presetPageCount;
        if (isTenPointOneP(context)) {
            presetPageCount = RadioConstants.CONST_EIGHT;
        } else {
            presetPageCount = RadioConstants.CONST_SIX;
        }
        TraceLog.log(Log.INFO, TAG,  " presetPageCount: " + presetPageCount);
        TraceLog.exitLog();
        return presetPageCount;
    }

    /**
     * @brief  Method to get the preset item count.
     * @param  marketType : current market type.
     * @param  context : instance of application context.
     * @return int : total preset item count need to show.
     */
    public static int getTotalPresetCount(int marketType, Context context) {
        TraceLog.entryLog();
        int presetPerBank = getPresetCountPerBank(marketType, context);
        int presetBankCont = getPresetBankCount(context);
        int totalPresetCount = presetPerBank * presetBankCont;
        TraceLog.log(Log.INFO, TAG,  " totalPresetCount: " + totalPresetCount);
        TraceLog.exitLog();
        return totalPresetCount;
    }

    /**
     * @brief Method to check whether the string is null or empty.
     * @param str : String value.
     * @return boolean : Returns true if null or empty.
     */
    public static boolean isNullOrEmpty(String str) {
        TraceLog.entryLog();
        boolean isNull = true;
        if (str != null && !str.isEmpty()) {
            isNull = false;
        }
        TraceLog.exitLog();
        return isNull;
    }
}
