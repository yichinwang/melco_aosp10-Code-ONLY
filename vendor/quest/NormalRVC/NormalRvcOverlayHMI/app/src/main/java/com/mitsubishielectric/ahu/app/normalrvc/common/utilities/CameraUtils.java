/**
 * @file        CameraUtils.java
 * @brief       This file contains the common utility functions for Normal rvc
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.TAG;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief   Implementation for CameraUtils class.
 *          CameraUtils class contains the common utility functions applicable for all
 *          normal rvc screens.
 */

public final class CameraUtils {
    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility;

    /**
     * @brief CameraUtils Constructor
     */
    private CameraUtils() {
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_HMI_FUNCTION_ID);
    }

    /**
     * @brief  Method to get string resource from ResourceManager class.
     * @param  context : instance of application context.
     * @param  resourceValue : value of resource defined in CameraConstants.
     * @return String: string resource from resource manager class.
     */
    @NonNull
    public static String getStringResource(Context context, int resourceValue) {
        TraceLog.entryLog();
        String stringResource = context.getResources().getString(resourceValue);
        TraceLog.exitLog();
        return stringResource;
    }

    /**
     * @brief  Method to get the value from ResourceManager.
     * @param  context : context.
     * @param  resourceImage : resource image.
     * @return Drawable : resource image.
     */
    @Nullable
    public static Drawable getResourceImage(Context context, int resourceImage) {
        TraceLog.entryLog();
        Drawable drawable = context.getResources().getDrawable(resourceImage, null);
        TraceLog.exitLog();
        return drawable;
    }

    /**
     * @brief  Method to get the value from ResourceManager.
     * @param  context : context.
     * @param  resourceColor : resource color.
     * @return color : resource color.
     */
    @Nullable
    public static int getResourceColor(Context context, int resourceColor) {
        TraceLog.entryLog();
        int color = context.getResources().getColor(resourceColor, null);
        TraceLog.exitLog();
        return color;
    }

    /**
     * @brief  Method to get the value of Height in percentage.
     * @param  context : Instance of Context.
     * @return DisplayMetrics : DisplayMetrics.
     */

    @Nullable
    public static DisplayMetrics getDisplayMetrics(Context context) {
        DisplayMetrics displayMetrics = new DisplayMetrics();
        WindowManager windowmanager = (WindowManager)
                context.getSystemService(Context.WINDOW_SERVICE);
        windowmanager.getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics;
    }

    /**
     * @brief  Method to get the value of Height in percentage.
     * @param  percentage : Height value in percentage.
     * @return Float : Percentage value.
     */

    @Nullable
    public static Integer getY(Context context, Integer percentage) {
        int deviceHeight = getDisplayMetrics(context).heightPixels;
        TraceLog.log(Log.INFO, TAG, "deviceHeight: " + deviceHeight);
        return ((deviceHeight / 100) * percentage);
    }

    /**
     * @brief  Method to get the value of Width in percentage.
     * @param  percentage : Width value in percentage..
     * @return Float : Percentage value.
     */
    @Nullable
    public static Integer getX(Context context, Integer percentage) {
        int deviceWidth = getDisplayMetrics(context).widthPixels;
        TraceLog.log(Log.INFO, TAG, "deviceWidth: " + deviceWidth);
        return ((deviceWidth / 100) * percentage);
    }

    /**
     * @brief  Method to get the value of int[].
     * @return int[] : ret.
     */
    public static int[] toIntArray(List<Integer> list)  {
        int[] ret = new int[list.size()];
        int i = 0;
        for (Integer e : list) {
            ret[i] = e;
            i++;
        }
        return ret;
    }
}
