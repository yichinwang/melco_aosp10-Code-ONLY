/**
 * @file      FotaUtilities.java
 * @brief     Class for storing common functions.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Binet B
 */

package com.mitsubishielectric.ahu.app.fotahmi.common;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.widget.RemoteViews;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.reflect.Method;

/**
 * Class for storing common functions
 */
public final class FotaUtilities {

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
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID);

    /**
     * @brief Default constructor of the class FotaUtilities.
     */
    private FotaUtilities() {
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
            sLogUtility.error(FotaHmiLogIds.FOTAUTILITIES_GETRESOURCEDRAWABLE_EXCEPTION,
                    nameNotFoundException.getMessage());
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
            sLogUtility.info(FotaHmiLogIds.FOTA_SCREEN_RESOLUTION,
                    screenSize,
                    " Screen size " + screenSize);
        } else {
            sLogUtility.warn(FotaHmiLogIds.FOTA_SCREEN_RESOLUTION_NULL);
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
            sLogUtility.error(FotaHmiLogIds.USBSWPROGRESSPOPUP_SHOWPOPUP_TINT_METHOD_EXCEPTION,
                    exception.getMessage() + " " + exception);
        } catch (NoSuchMethodException exception) {
            sLogUtility.error(FotaHmiLogIds.USBSWPROGRESSPOPUP_SHOWPOPUP_TINT_METHOD_EXCEPTION,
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
            sLogUtility.warn(FotaHmiLogIds.FOTAHMI_EIGHT_POINT_FOUR_SCREEN_RESOLUTION_NULL);
        }
        TraceLog.exitLog();

        return isEightPointFourOrTenPointOne;
    }

    /**
     * @brief  Method used for getting the CAN architecture code.
     * @return int: Returns country code.
     */
    public static int getCanArchitecture() {
        TraceLog.entryLog();
        VCByte canArch = new VCByte();
        int canArchitecture = FotaHmiConstants.DEFAULT_ARCHITECTURE_VALUE;
        int result = VehicleConfigManager.getInstance().getByte(
                FotaHmiConstants.PROXI_CAN_ARCHI_CODE, canArch);
        if (result == Error.ERR_SUCCESS) {
            canArchitecture = canArch.value & 0xFF;
        }
        TraceLog.log(Log.INFO,  FotaHmiConstants.TAG, "CAN Architecture value: " + canArchitecture);
        TraceLog.exitLog();
        return canArchitecture;
    }

    /**
     * @brief  Method used for getting the country code for PNet Architecture.
     * @return int: Returns country code.
     */
    public static int getCountryCodeForPNetArch() {
        TraceLog.entryLog();
        VCByte mCountryCode = new VCByte();
        int countryCode = FotaHmiConstants.DEFAULT_COUNTRY_CODE;
        int countryReturn = VehicleConfigManager.getInstance().getByte(
                FotaHmiConstants.PNET_PROXI_COUNTRY_CODE, mCountryCode);
        if (countryReturn == Error.ERR_SUCCESS) {
            countryCode = mCountryCode.value & 0xFF;
        }
        sLogUtility.info(FotaHmiLogIds.FOTA_PNET_COUNTRY_CODE,
                "PNet Country code:mCountryCode.value" + mCountryCode.value,
                FotaHmiConstants.TAG + " PNet Country code: " + mCountryCode.value);
        sLogUtility.info(FotaHmiLogIds.FOTA_PNET_COUNTRY_CODE,
                "PNet Country code:" + countryCode,
                FotaHmiConstants.TAG + " PNet Country code: " + countryCode);
        TraceLog.exitLog();
        return countryCode;
    }
}
