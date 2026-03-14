/**
 * @file Util.java
 * @brief Util class provides general functionality.
 * @copyright COPYRIGHT (C) 201`8 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan and Kavya
 */

package com.mitsubishielectric.ahu.app.antitheft.common.components;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.util.TypedValue;

import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Util class provides general functionality.
 */
public class Util implements IUtil {

    private static final String LOGMSG = "No such field";
    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor for util class.
     */
    public Util() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
        mLogerInstance.debug(AntiTheftLogIds.UTIL_PACKAGE);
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
        Drawable drawable;
        try {
            drawable = context.getResources().getDrawable(resourceImage, null);
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(LOGMSG, noSuchFieldError);
            mLogerInstance.debug(AntiTheftLogIds.UTIL_RESOURCE_IMAGE_NO_SUCH_FIELD_ERROR,
                    noSuchFieldError.getMessage());
            drawable = null;
        }
        TraceLog.exitLog();
        return drawable;
    }

    /**
     * @brief Method to get the name of the string from resource.
     * @param context : context of the class
     * @param resourceValue   checkbox state
     * @return string: Name of the constant.
     */
    @Override
    public String getStringResource(Context context, int resourceValue) {
        TraceLog.entryLog();
        String stringResource = "";
        try {
            stringResource =  context.getResources().getString(resourceValue);
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(LOGMSG, noSuchFieldError);
            mLogerInstance.debug(AntiTheftLogIds.UTIL_RESOURCE_STRING_NO_SUCH_FIELD_ERROR,
                    noSuchFieldError.getMessage());
        }
        TraceLog.exitLog();
        return stringResource;
    }


    /**
     * @brief This method creates the instance for screen resolution
     * @param context : Instance of Context.
     * @return int: Returns the screen size
     */
    public static int getScreenSize(Context context) {
        TraceLog.entryLog();
        ScreenResolution screenResolution = ScreenResolution.getInstance(context);
        int screenSize = CommonControlConstants.ScreenSize.SEVEN_INCH;
        if (screenResolution != null) {
            TraceLog.log(Log.INFO, AntiTheftConstants.TAG, "Screen Resolution is not null");
            screenSize = screenResolution.getScreenSize();
        } else {
            TraceLog.log(Log.INFO, AntiTheftConstants.TAG, "Screen Resolution is null");
        }
        TraceLog.exitLog();
        return screenSize;
    }

    public float getFloatFromId(final Context context, final int id) {
        TypedValue typedValue = new TypedValue();
        if (context != null) {
            context.getResources().getValue(id, typedValue, true);
        } else {
            mLogerInstance.debug(AntiTheftLogIds.UTIL_RESOURCE);
        }
        return typedValue.getFloat();
    }
    /**
     * @brief Method to get the color from resource.
     * @param context : context of the class
     * @param resourceValue   checkbox state
     * @return int: Name of the constant.
     */
    public int getColor(Context context, int resourceValue) {
        TraceLog.entryLog();
        int stringResource;
        try {
            stringResource =  context.getResources().getColor(resourceValue, context.getTheme());
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(LOGMSG, noSuchFieldError);
            mLogerInstance.debug(AntiTheftLogIds.UTIL_RESOURCE_STRING_NO_SUCH_FIELD_ERROR,
                    noSuchFieldError.getMessage());
            stringResource = Color.TRANSPARENT;
        }
        TraceLog.exitLog();
        return stringResource;
    }

}
