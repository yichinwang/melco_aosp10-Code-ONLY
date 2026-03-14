/**
 * @file        ICameraRvcPresenter.java
 * @brief       This file contains the camera rvc presenter methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

import android.content.Context;
import android.view.Surface;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigListInterface;

public interface ICameraRvcPresenter {
    /**
     * @brief Method to initialize this class.
     * @param context : context
     */
    void initialize(Context context);

    /**
     * @brief Method for get bind status.
     * @param bindStatus : bind status
     */
    void updateBindStatus(int bindStatus);

    /**
     * @brief Method to get Surface for drawing icon and text.
     * @return Surface : surface to draw text and icon.
     */
    Surface getSurface();

    /**
     * @brief Method to notify camera status.
     * @param status : status of camera.
     */
    void notifyCameraStatus(int status);

    /**
     * @brief Method to stop camera.
     * @param status : engmode status.
     */
    void endConfig(boolean status);

    /**
     * Method to de-initialize this class.
     */
    void deInitialize();

    /**
     * @brief Method for onNumberPicker Click.
     * @param propertyId : Item propertyId.
     * @param value : value of Number picker
     */
    void setCameraModeInfo(int propertyId, int value);

    /**
     * @brief Method for getCameraModeInfo.
     * @param propertyId : Item propertyId.
     */
    String getCameraModeInfo(int propertyId);

    /**
     * Method to setEngModeStatus
     * @param isChecked : checked state.
     * @param context : Context of Fragment
     */
    boolean setEngModeStatus(Context context, boolean isChecked);

    /**
     * Method to exportCameraConfiguration
     */
    boolean exportCameraConfiguration(Context context);

    /**
     * Method to getEngModeStatus
     */
    Boolean getEngModeStatus();

    /**
     * Method to getCameraConfigList
     */
    IEMCameraConfigListInterface getCameraConfigList(boolean isExternal);

    /**
     * Method to setSaturation
     * @param camerainfoSaturation : property id
     * @param value : value to set saturation level
     */
    void setSaturation(int camerainfoSaturation, float value);
}
