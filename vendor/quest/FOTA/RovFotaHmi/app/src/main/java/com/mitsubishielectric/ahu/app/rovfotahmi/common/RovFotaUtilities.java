/**
 * @file RovFotaUtilities.java
 * @brief Class for storing common functions.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Krishnendhu
 */

package com.mitsubishielectric.ahu.app.rovfotahmi.common;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Map;


/**
 * Class for storing common functions
 */
public final class RovFotaUtilities {

    /**
     * String constant hmi resources project.
     */
    public static final String STRING_HMI_COMMON_RESOURCE = "hmi.common.resources";

    /**
     * int constant zero.
     */
    public static final int DEFAULT_INT_ZERO = 0;

    /**
     * String constant for string.
     */
    public static final String DEFAULT_STRING = "string";

    /**
     * Instance of ScreenResolution.
     */
    private static ScreenResolution sScreenResolution;

    private static Map<Integer, String> sBrandMap = new HashMap<Integer, String>();

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID);

    /**
     * @brief Default constructor of the class RovFotaUtilities.
     */
    private RovFotaUtilities() {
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
        if (resourceName != null && context != null) {
            int resourceId = context.getResources().getIdentifier(resourceName, DEFAULT_STRING,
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
        if (context != null && resourceName != null) {
            try {
                output = ResourceHandler.getDrawableImage(context, resourceName);
            } catch (PackageManager.NameNotFoundException nameNotFoundException) {
                sLogUtility.error(RovFotaHmiLogIds.FOTAUTILITIES_GETRESOURCEDRAWABLE_EXCEPTION,
                        nameNotFoundException.getMessage());
                TraceLog.exceptionLog(RovFotaHmiConstants.NAME_NOT_FOUND_EXCEPTION,
                        nameNotFoundException);
            }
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
        int screenSize = CommonControlConstants.ScreenSize.SEVEN_INCH;
        if (context != null) {
            sScreenResolution = ScreenResolution.getInstance(context);
            if (sScreenResolution != null) {
                screenSize = sScreenResolution.getScreenSize();
                sLogUtility.info(RovFotaHmiLogIds.FOTA_SCREEN_RESOLUTION,
                        screenSize,
                        " Screen size " + screenSize);
            } else {
                sLogUtility.warn(RovFotaHmiLogIds.FOTA_SCREEN_RESOLUTION_NULL);
            }
        } else {
            sLogUtility.warn(RovFotaHmiLogIds.FOTA_SCREEN_RESOLUTION_CONTEXT_NULL);
        }

        TraceLog.exitLog();
        return screenSize;

    }

    /**
     * @brief This method used to get the brand text
     * @param context : Instance of Context.
     * @return int: Return the BrandText
     */
    public static String getBrandText(Context context, int brandValue) {
        TraceLog.entryLog();
        if (sBrandMap.isEmpty()) {
            setBrandNames();
        }
        String mapValue = null;
        if (sBrandMap.containsKey(brandValue)) {
            mapValue = sBrandMap.get(brandValue);
            sLogUtility.info(RovFotaHmiLogIds.FOTAUTILITIES_BRAND_TEXT,
                    " getmapvalue " + mapValue,
                    " getmapvalue " + mapValue);
        }
        String mbrandText = RovFotaUtilities.getResourceString(context, mapValue);
        sLogUtility.info(RovFotaHmiLogIds.FOTAUTILITIES_BRAND_TEXT,
                "brand text " + mbrandText,
                " mbrandText " + mbrandText);
        TraceLog.exitLog();
        return mbrandText;

    }

    /**
     * @brief This method used to set the brandmap values
     */
    public static void setBrandNames() {
        TraceLog.entryLog();
        sBrandMap.put(0, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_UNBRANDED);
        sBrandMap.put(1, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_FIAT);
        sBrandMap.put(2, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_LANCIA);
        sBrandMap.put(3, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_ALFA_ROMEO);
        sBrandMap.put(4, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_FIAT_PROFESSIONAL);
        sBrandMap.put(5, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_ABARTH);
        sBrandMap.put(6, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_MASERATI);
        sBrandMap.put(7, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_FERRARI);
        sBrandMap.put(8, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_CHRYSLER);
        sBrandMap.put(9, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_DODGE);
        sBrandMap.put(10, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_JEEP);
        sBrandMap.put(11, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_RAM);
        sBrandMap.put(12, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_SRT);
        sBrandMap.put(13, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_PSA_CITROEN);
        sBrandMap.put(14, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_PSA_PEUGEOT);
        sBrandMap.put(15, RovFotaStringConstants.SoftwareUpdateRov.ROV_FOTA_UPDATE_BRAND_FORD);
        sLogUtility.info(RovFotaHmiLogIds.FOTAUTILITIES_SET_BRANDNAMES,
                sBrandMap.size(),
                " sBrandMap size " + sBrandMap.size());
        TraceLog.entryLog();
    }
}
