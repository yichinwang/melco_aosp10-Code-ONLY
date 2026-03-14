/**
 * @file WifiClientSettingsUtilities.java
 * @brief Class for storing common functions.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.common;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.SystemProperties;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.IKeyBoardListener;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * Class for storing common functions
 */
public final class WifiClientSettingsUtilities {

    /**
     * int constant zero.
     */
    public static final int DEFAULT_INT_ZERO = 0;
    /**
     * String constant hmi resources project.
     */

    public static final String STRING_HMI_COMMON_RESOURCE = "hmi.common.resources";
    /**
     * Variable to store the product enabled status.
     */
    private static boolean sProductEnabledStatus = false;
    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);

    /**
     * @brief Default constructor of the class WifiClientSettingsUtilities.
     */
    private WifiClientSettingsUtilities() {
    }

    /**
     * @brief method which used to get the string value from ResourceHandler.
     * @param context : Instance of Context.
     * @param resourceName : Lastviewed screen id.
     */
    @NonNull
    public static String getResourceString(final Context context, final String resourceName) {
        TraceLog.entryLog();
        String output = "";
        if (resourceName != null) {
            if (context != null) {
                int resourceId = context.getResources().getIdentifier(resourceName, "string",
                        STRING_HMI_COMMON_RESOURCE);
                if (resourceId != DEFAULT_INT_ZERO) {
                    output = context.getString(resourceId);
                }
            }
        }
        TraceLog.exitLog();
        return output;
    }

    /**
     * @brief Get drawable from common package with given resource name.
     * @param context : given context.
     * @param resourceName : the resource name.
     */
    public static Drawable getResourceDrawable(final Context context, final String resourceName) {
        TraceLog.entryLog();
        Drawable output = null;
        try {
            output = ResourceHandler.getDrawableImage(context, resourceName);
        } catch (PackageManager.NameNotFoundException nameNotFoundException) {
            TraceLog.exceptionLog(WifiClientSettingsHmiConstants.NAME_NOT_FOUND_EXCEPTION,
                    nameNotFoundException);
        }
        TraceLog.exitLog();
        return output;
    }

    /**
     * @brief Method to get the value from ResourceManager.
     * @param  context : context.
     * @param  resourceImage : resource image.
     * @return drawable : resource image.
     */
    @Nullable
    public static Drawable getResourceImageDrawable(Context context, int resourceImage) {
        TraceLog.entryLog();
        Drawable drawable = null;
        if (context != null) {
            drawable = context.getResources().getDrawable(resourceImage, null);
        }
        TraceLog.exitLog();
        return drawable;

    }

    /**
     * @brief Function used to convert value into float from dimension
     * @param value  : Contains the dimension value
     * @return Float : This method return the dimension value in float
     */
    public static Float convertFloatFromDimen(Context currentContext, int value) {
        TypedValue outvalue = new TypedValue();
        if (currentContext != null) {
            currentContext.getResources().getValue(value, outvalue, true);
        } else {
            TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG, "mContext is null!");
        }
        return outvalue.getFloat();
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
        } else {
            // Do Nothing
        }
        TraceLog.exitLog();
        return screenSize;
    }

    /**
     * @brief Method used for getting the country code.
     * @return int: Returns country code.
     */
    public static int getCountryCode() {
        TraceLog.entryLog();
        VCByte mCountryCode = new VCByte();
        int countryCode = WifiClientSettingsHmiConstants.DEFAULT_COUNTRY_CODE;
        int countryReturn = VehicleConfigManager.getInstance().getByte(
                WifiClientSettingsHmiConstants.PROXI_COUNTRY_CODE, mCountryCode);
        if (countryReturn == Error.ERR_SUCCESS) {
            countryCode = mCountryCode.value & 0xFF;
        }
        TraceLog.log(Log.INFO, WifiClientSettingsHmiConstants.TAG, "Proxi country code: " + countryCode);
        sLogUtility.info(WifiClientSettingsLogIds.WC_UTILITIES_PROXI_COUNTRYCODE,
                "Proxi country code: " + countryCode,
                "Proxi country code: " + countryCode);
        TraceLog.exitLog();
        return countryCode;

    }

    /**
     * @brief : Method to check the display is Eight point four variant or 10.1 variant,
     *          (8.4 Variant includes 8.4 and 10.1)
     * @return Boolean : true if display is Eight point four or 10.1 else false.
     */
    public static boolean isEightPointFourOrTenPointOneVariant(Context context) {
        TraceLog.entryLog();
        ScreenResolution mScreenResolution = ScreenResolution.getInstance(context);
        boolean isEightPointFourOrTenPointOne = false;
        if (mScreenResolution != null) {
            int mScreenSize = mScreenResolution.getScreenSize();
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                isEightPointFourOrTenPointOne = true;
            }
        } else {
            // Do Nothing
        }
        TraceLog.exitLog();
        return isEightPointFourOrTenPointOne;
    }


    /**
     * @brief : Method to Check whether PRODUCT_ENABLED build time parameter was set.
     * @return Boolean : true if ro.vendor.product.enabled = true.
     */

    public static boolean isProductEnabled() {
        TraceLog.entryLog();
        try {
            sProductEnabledStatus = Boolean.parseBoolean(SystemProperties.get("ro.vendor.build.product"));
            sLogUtility.info(WifiClientSettingsLogIds.WC_IS_PRODUCT_ENABLED,
                    "IS_PRODUCT_ENABLED_try:" + sProductEnabledStatus);
        } catch (IllegalArgumentException exception) {
            sLogUtility.error(WifiClientSettingsLogIds.WC_PRODUCT_ENABLD_EXCEPTION,
                    exception.getMessage());
        }
        sLogUtility.info(WifiClientSettingsLogIds.WC_IS_PRODUCT_ENABLED,
                "IS_PRODUCT_ENABLED:" + sProductEnabledStatus);
        TraceLog.exitLog();
        return sProductEnabledStatus;
    }

    /**
     * @brief Method to check the current screen size.
     * @param context : Current context.
     * @return boolean : true or false.
     */
    public static boolean isTenPointOneP(Context context) {
        return ScreenResolution.getInstance(context).getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P;
    }

    /**
     * @brief Function to get vehicle model
     * @return String : Vehicle code
     */
    public static String getVehicleModel() {
        TraceLog.entryLog();
        String vehicleModelInfo = WifiClientSettingsHmiConstants.EMPTY_STRING;
        VCString vehicleModelValue = new VCString();
        int status = VehicleConfigManager.getInstance().getString(WifiClientSettingsHmiConstants.PROXY_VEHICLE_MODEL,
                vehicleModelValue);
        TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG,
                "VehicleConfigManager Status" + status);
        if (vehicleModelValue.value != null) {
            vehicleModelInfo = vehicleModelValue.value;
        }
        TraceLog.log(Log.WARN, WifiClientSettingsHmiConstants.TAG,
                "notifyVehicleInfo vehicleModelInfo = " + vehicleModelInfo);
        sLogUtility.info(WifiClientSettingsLogIds.WC_UTILITIES_VEHICLE_MODEL,
                "VehicleModel:" + vehicleModelInfo,
                WifiClientSettingsHmiConstants.TAG + "VehicleModel:" + vehicleModelInfo);
        TraceLog.exitLog();
        return vehicleModelInfo;
    }

    /**
     * @brief Class to handle text changes in password keyboard
     */
    public static class WifiClientSettingsTextWatcher implements TextWatcher {

        /**
         * Constant to represent starting index
         */
        private static final int STARTING_INDEX = 0;

        /**
         * Constant to represent space in keyboard
         */
        private static final String TEXT_SPACE = "";

        /**
         * Storing current status of done button in keyboard.
         */
        private static boolean sIsKeyBoardDoneEnabled = true;

        /**
         * Instance of IKeyBoardListener.
         */
        private IKeyBoardListener mKeyBoardListener;

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle space in keyboard
         * @param editable : Instance of Editable
         */
        @Override
        public void afterTextChanged(Editable editable) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, WifiClientSettingsStringConstants.TAG, "Editable : " + editable);
            int i = STARTING_INDEX;
            //remove at start
            while (i < editable.length() && Character.isWhitespace(editable.charAt(i))) {
                i++;
            }
            editable.replace(STARTING_INDEX, i, TEXT_SPACE);
            TraceLog.log(Log.INFO, WifiClientSettingsStringConstants.TAG, "Editable Last: " + editable);

            if (editable.length() >= WifiClientSettingsHmiConstants.PASSWORD_LENGTH) {
                if (!sIsKeyBoardDoneEnabled) {
                    sIsKeyBoardDoneEnabled = true;
                    TraceLog.log(Log.INFO, WifiClientSettingsStringConstants.TAG,
                            "Is keyboard done enable: " + sIsKeyBoardDoneEnabled);
                    sLogUtility.info(WifiClientSettingsLogIds.WC_SETTINGS_UTILITIES_IS_KEYBOARD_DONE_ENABLED,
                            sIsKeyBoardDoneEnabled);
                    if (mKeyBoardListener != null) {
                        mKeyBoardListener.onDoneKeyEnable(sIsKeyBoardDoneEnabled);
                    }
                }
            } else {
                if (sIsKeyBoardDoneEnabled) {
                    sIsKeyBoardDoneEnabled = false;
                    TraceLog.log(Log.INFO, WifiClientSettingsStringConstants.TAG,
                            "Is keyboard done enable: " + sIsKeyBoardDoneEnabled);
                    sLogUtility.info(
                            WifiClientSettingsLogIds.WC_SETTINGS_UTILITIES_IS_KEYBOARD_DONE_ENABLED,
                            sIsKeyBoardDoneEnabled);
                    if (mKeyBoardListener != null) {
                        mKeyBoardListener.onDoneKeyEnable(sIsKeyBoardDoneEnabled);
                    }
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to set KeyBoard status Listener.
         * @param mKeyBoardListener of type IKeyBoardListener
         */
        public void setmKeyBoardListener(IKeyBoardListener mKeyBoardListener) {
            TraceLog.entryLog();
            this.mKeyBoardListener = mKeyBoardListener;
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method used for getting the CAN architecture code.
     * @return int: Returns country code.
     */
    public static int getCanArchitecture() {
        TraceLog.entryLog();
        VCByte canArch = new VCByte();
        int canArchitecture = WifiClientSettingsHmiConstants.DEFAULT_ARCHITECTURE_VALUE;
        int result = VehicleConfigManager.getInstance().getByte(
                WifiClientSettingsHmiConstants.PROXI_CAN_ARCHI_CODE, canArch);
        if (result == Error.ERR_SUCCESS) {
            canArchitecture = canArch.value & 0xFF;
        }
        TraceLog.log(Log.INFO, WifiClientSettingsHmiConstants.TAG, "CAN Architecture value: " + canArchitecture);
        TraceLog.exitLog();
        return canArchitecture;

    }

    /**
     * @brief Method used for getting the country code for PNet Architecture.
     * @return int: Returns country code.
     */
    public static int getCountryCodeForPNetArch() {
        TraceLog.entryLog();
        VCByte mCountryCode = new VCByte();
        int countryCode = WifiClientSettingsHmiConstants.DEFAULT_COUNTRY_CODE;
        int countryReturn = VehicleConfigManager.getInstance().getByte(
                WifiClientSettingsHmiConstants.PNET_PROXI_COUNTRY_CODE, mCountryCode);
        if (countryReturn == Error.ERR_SUCCESS) {
            countryCode = mCountryCode.value & 0xFF;
        }
        sLogUtility.info(WifiClientSettingsLogIds.WC_PNET_COUNTRY_CODE,
                "countryCode: " + countryCode);
        TraceLog.log(Log.INFO, WifiClientSettingsHmiConstants.TAG, "PNet proxi country code: " + countryCode);
        TraceLog.exitLog();
        return countryCode;

    }
}
