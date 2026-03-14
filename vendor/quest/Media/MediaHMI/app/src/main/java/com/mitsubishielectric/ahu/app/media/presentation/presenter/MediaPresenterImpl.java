/**
 * @file        MediaPresenterImpl.java
 * @brief       This file contains the media presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.domain.model.IMediaModel;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation of MediaPresenter class.MediaPresenterImpl class contain implementation
 *          for Media Presenter which act as a interface between View and Model
 */
public class MediaPresenterImpl extends MediaBasePresenterImpl implements IMediaPresenter {

    /**
     * variable store object of IMediaView
     */
    private IMediaView mMediaView;
    /**
     * variable store object of IMediaModel
     */
    private IMediaModel mMediaModel;

    /**
     * @brief MediaPresenterImpl constructor
     * @param mediaView : object of IMediaView
     */
    public MediaPresenterImpl(IMediaView mediaView) {
        mMediaView = mediaView;
        mMediaModel = new MediaModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mMediaView, mMediaModel);
    }

    /**
     * @brief Method to initialize media presenter
     * @param context : context
     * @param applicationType : application type for identifying if it's widget or not.
     */
    @Override
    public void initialize(Context context, int applicationType) {
        TraceLog.entryLog();
        mMediaModel.initialize(context, applicationType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to de initialize media presenter
     */
    @Override
    public void deInitialize() {
        TraceLog.entryLog();
        mMediaModel.deInitialize();
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify media initialize
     * @param status : media initialize status
     */
    @Override
    public void onMediaInitialize(boolean status) {
        TraceLog.entryLog();
        mMediaView.onMediaInitialize(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify when media module in resume state.
     */
    @Override
    public void onMediaResume() {
        TraceLog.entryLog();
        mMediaModel.onMediaResume();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify when media module in pause state.
     */
    @Override
    public void onMediaPause() {
        TraceLog.entryLog();
        mMediaModel.onMediaPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change
     * @param sourceStateInfo : current source state
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mMediaView.onNotifySourceStateChange(sourceStateInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify wave band change.
     * @param sourceStateInfo : source state info.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mMediaView.onWaveBandChanged(sourceStateInfo);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        mMediaView.sxmScreenNavigationEvent(screen);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify usb connect status
     * @param deviceConnectionInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        mMediaView.onNotifyDeviceConnection(deviceConnectionInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check whether siriusxm service is bound to Hmi.
     * @return boolean : Service bound status.
     */
    @Override
    public boolean isSiriusServiceBound() {
        return mMediaModel.isSiriusServiceBound();
    }

    /**
     * @brief  Method to check whether radio service is bound to Hmi.
     * @return boolean : Service bound status.
     */
    @Override
    public boolean isRadioServiceBound() {
        return mMediaModel.isRadioServiceBound();
    }

    /**
     * @brief Funtion to notify the camera state
     * @param cameraState : camera State
     */
    @Override
    public void onNotifyCameraStatus(int cameraState) {
        TraceLog.entryLog();
        mMediaView.onNotifyCameraStatus(cameraState);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify the projection source activated status
     * @param activeStatus : projection source activated status
     */
    @Override
    public void notifyProjectionSourceActiveStatus(boolean activeStatus) {
        TraceLog.entryLog();
        mMediaView.notifyProjectionSourceActiveStatus(activeStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get top activity.
     * @return int : returning if current top activity.
     */
    public int getTopActivity() {
        return mMediaModel.getTopActivity();
    }

    /**
     * @brief Method to notify ui mode change
     */
    @Override
    public void onNotifyConfigurationChanged() {
        TraceLog.entryLog();
        mMediaView.onNotifyConfigurationChanged();
        TraceLog.exitLog();
    }

}
