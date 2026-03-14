/**
 * @file        CameraRvcPresenterImpl.java
 * @brief       This file contains the camera rvc presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

import android.content.Context;
import android.view.Surface;

import com.mitsubishielectric.ahu.app.engmode.domain.model.cameramode.CameraRvcModel;
import com.mitsubishielectric.ahu.app.engmode.domain.model.cameramode.ICameraRvcModel;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.ICameraRvcView;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigListInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation of CameraRvcPresenterImpl class.
 *        CameraRvcPresenterImpl class contain implementation for Camera rvc presenter class.
 */
public class CameraRvcPresenterImpl implements ICameraRvcPresenter {
    /**
     * variable store object of ICameraRvcView
     */
    private ICameraRvcView mCameraRvcView;

    /**
     * variable store object of ICameraRvcModel
     */
    private ICameraRvcModel mCameraRvcModel;

    /**
     * @brief CameraRvcPresenterImpl constructor
     * @param cameraRvcView : object of ICameraRvcView.
     */
    public CameraRvcPresenterImpl(ICameraRvcView cameraRvcView) {
        mCameraRvcModel = new CameraRvcModel(this);
        mCameraRvcView = cameraRvcView;
    }

    /**
     * @brief Method to initialize Context
     * @param context : context
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mCameraRvcModel.initialize(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get bind status
     * @param bindStatus : bind status returned from service
     */
    @Override
    public void updateBindStatus(int bindStatus) {
        TraceLog.entryLog();
        mCameraRvcView.updateBindStatus(bindStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get surface to draw text and close button
     * @return Surface: surface returned from service
     */
    @Override
    public Surface getSurface() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getSurface();
    }

    /**
     * @brief Method to notify camera status.
     * @param status : status of camera.
     */
    @Override
    public void notifyCameraStatus(int status) {
        TraceLog.entryLog();
        mCameraRvcView.notifyCameraStatus(status);
        TraceLog.entryLog();
    }

    /**
     * @brief Method to stop camera
     */
    @Override
    public void endConfig(boolean status) {
        TraceLog.entryLog();
        mCameraRvcModel.endConfig(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to de-initialize Context
     */
    @Override
    public void deInitialize() {
        TraceLog.entryLog();
        mCameraRvcModel.deInitialize();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the Camera Settings value
     * @param propertyId : property name of the settings
     */
    public void setCameraModeInfo(int propertyId, int value) {
        mCameraRvcModel.setCameraModeInfo(propertyId, value);
    }

    /**
     * @brief Method to get the Camera Settings value
     * @param propertyId : unique identity of the settings
     */
    @Override
    public String getCameraModeInfo(int propertyId) {
        return  mCameraRvcModel.getCameraModeInfo(propertyId);
    }

    /**
     * @brief Method to set the Camera Settings toggle status
     * @param isChecked : checked status of the toggle button
     * @param context : Context of Fragment
     */
    @Override
    public boolean setEngModeStatus(Context context, boolean isChecked) {
        return mCameraRvcModel.setEngModeStatus(context, isChecked);
    }

    /**
     * @brief Method to export the cameramode data
     * @return : return result of export action
     */
    @Override
    public boolean exportCameraConfiguration(Context context) {
        return mCameraRvcModel.exportCameraConfiguration(context);
    }

    /**
     * @brief Method to get EngMode Status
     */
    @Override
    public Boolean getEngModeStatus() {
        return mCameraRvcModel.getEngModeStatus();
    }

    /**
     * @brief Method to get Camera Config List
     * @return return camera config list
     */
    @Override
    public IEMCameraConfigListInterface getCameraConfigList(boolean isExternal) {
        return mCameraRvcModel.getCameraConfigList(isExternal);
    }

    /**
     * Method to setSaturation
     * @param camerainfoSaturation : property id
     * @param value : value to set saturation level
     */
    @Override
    public void setSaturation(int camerainfoSaturation, float value) {
        mCameraRvcModel.setSaturation(camerainfoSaturation, value);
    }

}
