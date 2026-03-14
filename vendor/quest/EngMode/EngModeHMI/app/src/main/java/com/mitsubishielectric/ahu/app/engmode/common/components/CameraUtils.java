/**
 * @file        CameraUtils.java
 * @brief       This file contains the common utility functions for Normal rvc
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode.common.components;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants.NAME_NOT_FOUND_EXCEPTION;
import static com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants.TAG;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   Implementation for CameraUtils class.
 *          CameraUtils class contains the common utility functions applicable for all
 *          normal rvc screens.
 */

public class CameraUtils {


    private static CameraUtils sCameraUtils = null;
    /**
     * LogUtility Instance
     */
    private static LogUtility  sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    /**
     * Instance to store the Top and bottom Pixel cut value
     */
    private int mPixelTopBottomMaxValue;

    /**
     * Instance to store the Right and Left Pixel cut value
     */
    private int mPixelLeftRightMaxValue;

    /**
     * Instance to store the Start Position X value
     */
    private int mStartPositionX;

    /**
     * Instance to store the Start Position Y value
     */
    private int mStartPositionY;

    /**
     * @brief CameraUtils Constructor
     */
    private CameraUtils() {

    }

    /**
     * @brief Method to get instance of EngModePropertyPool Class.
     * @return CameraUtils instance.
     */
    public static CameraUtils getInstance() {
        if (sCameraUtils == null) {
            sCameraUtils = new CameraUtils();
        }
        return sCameraUtils;
    }

    /**
     * @brief  Method to get string resource from ResourceHandler class.
     * @param  context : instance of application context.
     * @param  resourceValue : value of resource defined in CameraConstants.
     * @return String: string resource from resource handler class.
     */
    @NonNull
    public static String getStringResource(Context context, String resourceValue) {
        TraceLog.entryLog();
        String stringResource = "";
        try {
            stringResource = ResourceHandler.getString(context, resourceValue);
        } catch (PackageManager.NameNotFoundException exception) {
            TraceLog.exceptionLog(TAG, exception);
            sLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_REMOTE_EXCEPTION, exception.toString());
        }
        TraceLog.exitLog();
        return stringResource;
    }

    /**
     * @brief  Method to get the value from ResourceHandler.
     * @param  context : context.
     * @param  resourceImage : resource image.
     * @return Drawable : resource image.
     */
    @Nullable
    public static Drawable getResourceImage(Context context, String resourceImage) {
        TraceLog.entryLog();
        Drawable drawable = null;
        try {
            drawable = ResourceHandler.getDrawableImage(context,
                    resourceImage);
        } catch (PackageManager.NameNotFoundException nameException) {
            TraceLog.exceptionLog(NAME_NOT_FOUND_EXCEPTION, nameException);
            sLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_REMOTE_EXCEPTION, nameException.toString());
        }
        TraceLog.exitLog();
        return drawable;
    }

    /**
     * @brief Method to get the  Start Position X value.
     * @return Pixel cut value.
     */
    public int getStartPositionX() {
        return mStartPositionX;
    }

    /**
     * @brief Method to set the  Start Position X value.
     * @param startPositionX : Start Position X value
     */
    public void setStartPositionX(int startPositionX) {
        this.mStartPositionX = startPositionX;
    }

    /**
     * @brief Method to get the  Start Position Y value.
     * @return Pixel cut value.
     */
    public int getStartPositionY() {
        return mStartPositionY;
    }

    /**
     * @brief Method to set the  Start Position Y value.
     * @param startPositionY : Start Position Y value
     */
    public void setStartPositionY(int startPositionY) {
        this.mStartPositionY = startPositionY;
    }

    /**
     * @brief Method to get the Top and bottom Pixel cut value.
     * @return Pixel cut value.
     */
    public int getPixelTopBottomMaxValue() {
        return mPixelTopBottomMaxValue;
    }

    /**
     * @brief Method to set the Top and bottom Pixel cut value.
     * @param pixelTopBottomMaxValue : Pixel cut value.
     */
    public void setPixelTopBottomMaxValue(int pixelTopBottomMaxValue) {
        this.mPixelTopBottomMaxValue = pixelTopBottomMaxValue;
    }

    /**
     * @brief Method to get the Right and left Pixel cut value.
     * @return Pixel cut value.
     */
    public int getPixelLeftRightMaxValue() {
        return mPixelLeftRightMaxValue;
    }

    /**
     * @brief Method to set the Top and bottom Pixel cut value.
     * @param pixelLeftRightMaxValue : Pixel cut value.
     */
    public void setPixelLeftRightMaxValue(int pixelLeftRightMaxValue) {
        this.mPixelLeftRightMaxValue = pixelLeftRightMaxValue;
    }
}
