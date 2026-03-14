/**
 * @file      TbmFotaHmiUtilities.java
 * @brief     Class for storing common functions.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.app.tbmfotahmi.common;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.widget.RemoteViews;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.reflect.Method;

/**
 * Class for storing common functions
 */
public final class TbmFotaHmiUtilities {

    /**
     * String constant hmi resources project.
     */
    public static final String STRING_HMI_COMMON_RESOURCE = "hmi.common.resources";

    /**
     * int constant zero.
     */
    public static final int DEFAULT_INT_ZERO = 0;

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID);

    /**
     * @brief Default constructor of the class TbmFotaHmiUtilities.
     */
    private TbmFotaHmiUtilities() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief method which used to get the string value from ResourceHandler.
     * @param context : Instance of Context.
     * @param resourceName : value of string resource
     */
    @NonNull
    public static String getResourceString(final Context context, final String resourceName) {
        TraceLog.entryLog();
        String output = "";
        if (resourceName != null) {
            int resourceId =  context.getResources().getIdentifier(resourceName, "string",
                    STRING_HMI_COMMON_RESOURCE);
            if (resourceId != DEFAULT_INT_ZERO) {
                output = context.getString(resourceId);
            }
        }
        TraceLog.exitLog();
        return output;
    }


    /**
     * @brief Get drawable from common package with given resource name.
     * @param context : Instance of Context.
     * @param resourceName the resource name.
     */
    public static Drawable getResourceDrawable(final Context context, final String resourceName) {
        TraceLog.entryLog();
        Drawable output = null;
        try {
            output = ResourceHandler.getDrawableImage(context, resourceName);
        } catch (PackageManager.NameNotFoundException nameNotFoundException) {
            sLogUtility.error(TbmFotaHmiLogIds.FOTAUTILITIES_GETRESOURCEDRAWABLE_EXCEPTION,
                    nameNotFoundException.getMessage());
            TraceLog.exceptionLog(TbmFotaHmiConstants.NAME_NOT_FOUND_EXCEPTION,
                    nameNotFoundException);
        }
        TraceLog.exitLog();
        return output;
    }

    /**
     * @brief This method creates the instance for screen resolution
     * @param context : Instance of Context.
     * @return int: Return the screen size
     */
    public static int getScreenSize(Context context) {
        TraceLog.entryLog();
        ScreenResolution screenResolution = ScreenResolution.getInstance(context);
        int screenSize = CommonControlConstants.ScreenSize.SEVEN_INCH;
        if (screenResolution != null) {
            screenSize = screenResolution.getScreenSize();
            sLogUtility.info(TbmFotaHmiLogIds.TBM_FOTA_HMI_SCREEN_RESOLUTION,
                    " Screen size " + screenSize);
        } else {
            sLogUtility.warn(TbmFotaHmiLogIds.TBM_FOTA_HMI_SCREEN_RESOLUTION_NULL);
        }
        TraceLog.exitLog();
        return screenSize;

    }

    /**
     * @brief Method to get Remote view progress bar color change .
     * @param methodName : method from Remote View class to change progress color.
     * @return Method : method for change progress bar color.
     */
    public static Method getMethodForProgressBarColourChange(String methodName) {
        TraceLog.entryLog();
        Method setTintMethod = null;
        try {
            setTintMethod = RemoteViews.class.getMethod(methodName,
                    int.class, ColorStateList.class);
        } catch (SecurityException exception) {
            sLogUtility.error(TbmFotaHmiLogIds.TBM_FOTA_HMI_SHOWPOPUP_TINT_METHOD_EXCEPTION,
                    exception.getMessage() + " " + exception);
        } catch (NoSuchMethodException exception) {
            sLogUtility.error(TbmFotaHmiLogIds.TBM_FOTA_HMI_SHOWPOPUP_TINT_METHOD_EXCEPTION,
                    exception.getMessage() + " " + exception);
        }
        TraceLog.exitLog();
        return setTintMethod;
    }

    /**
     * @brief : Method to check the display is 8.4 variant or 10.1 variant,
     *          (8.4 Variant includes 8.4 and 10.1)
     * @return Boolean : true if display is 8.4 or 10.1 else false.
     */
    public static boolean isEightPointFourOrTenPointOneVariant(Context context) {
        TraceLog.entryLog();
        ScreenResolution mScreenResolution = ScreenResolution.getInstance(context);
        boolean isEightPointFourOrTenPointOne = false;
        if (mScreenResolution != null) {
            int mScreenSize = mScreenResolution.getScreenSize();
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                isEightPointFourOrTenPointOne = true;
            }
        } else {
            sLogUtility.warn(TbmFotaHmiLogIds.FOTAHMI_EIGHT_POINT_FOUR_SCREEN_RESOLUTION_NULL);
        }
        TraceLog.exitLog();

        return isEightPointFourOrTenPointOne;
    }
}
