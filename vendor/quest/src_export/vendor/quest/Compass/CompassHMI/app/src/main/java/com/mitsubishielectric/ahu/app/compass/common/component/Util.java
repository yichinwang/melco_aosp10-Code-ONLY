/**
 * @file       Util.java
 * @brief      Util class provides general functionality.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.common.component;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.app.compass.common.constant.CompassHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Util class provides general functionality.
 */
public class Util implements IUtil {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor for util class.
     */
    public Util() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to get drawable of the given resource name
     * @param context : application property
     * @param resourceImage : Name of the drawable
     * @return Drawable : Drawable resource.
     */
    @Override
    public Drawable getImageResource(Context context, int resourceImage) {
        TraceLog.entryLog();
        Drawable drawable = null;
        try {
            if (context != null) {
                drawable = context.getResources().getDrawable(resourceImage, null);
            }
        } catch (NoSuchFieldError noSuchFieldError) {
            mLogUtility.debug(CompassHmiLogIds.COMPASS_HMI_COMPASS_UTIL_IMAGE_EXCEPTION,
                    "Exception UTIL_RESOURCE_IMAGE_NO_SUCH_FIELD_ERROR " + noSuchFieldError);

        }
        TraceLog.exitLog();
        return drawable;
    }

    /**
     * @brief Method to get the name of the string from resource.
     * @param context : context of the class
     * @param resourceValue   id of resource
     * @return string: Name of the constant.
     */
    @Override
    public String getStringResource(Context context, int resourceValue) {
        TraceLog.entryLog();
        String stringResource = "";
        try {
            stringResource =  context.getResources().getString(resourceValue);
        } catch (NoSuchFieldError noSuchFieldError) {
            mLogUtility.debug(CompassHmiLogIds.COMPASS_HMI_COMPASS_UTIL_STRING_EXCEPTION,
                    "No such field " + noSuchFieldError);
        }
        TraceLog.exitLog();
        return stringResource;
    }

    /**
     * @brief Method to get the name of the color from resource.
     * @param context : context of the class
     * @param colorCont   id of color
     * @return color: Name of the color.
     */
    @Override
    public int getColorResource(Context context, int colorCont) {
        TraceLog.entryLog();
        int color;
        try {
            color =  context.getResources().getColor(colorCont, context.getTheme());
        } catch (NoSuchFieldError noSuchFieldError) {
            color = Color.TRANSPARENT;
        }
        TraceLog.exitLog();
        return color;
    }
}
