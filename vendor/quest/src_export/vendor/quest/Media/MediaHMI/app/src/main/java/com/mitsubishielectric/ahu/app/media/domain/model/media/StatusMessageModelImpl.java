/**
 * @file        StatusMessageModelImpl.java
 * @brief       This file contains the status message model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IStatusMessagePresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for StatusMessageModelImpl class.
 *          StatusMessageModelImpl contains the implementations required StatusMessage Model.
 */
public class StatusMessageModelImpl extends MediaBaseModelImpl implements IStatusMessageModel {

    /**
     * Variable to store object of IStatusMessagePresenter
     */
    private IStatusMessagePresenter mStatusMessagePresenter;

    /**
     * @brief StatusMessageModelImpl class Constructor
     * @param statusMessagePresenter : object of IStatusMessagePresenter
     */
    public StatusMessageModelImpl(IStatusMessagePresenter statusMessagePresenter) {
        mStatusMessagePresenter = statusMessagePresenter;
        //Initialize media base model class
        initBaseModel(mStatusMessagePresenter);
        //Register the events to be observed
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE);
    }

    /**
     * @brief Method to handle notification from service
     * @param event : service event id
     * @param data : service event data
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "event: " + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TRACK_CHANGE");
                mStatusMessagePresenter.onNotifyTrackChange((TrackInfo) data);
                break;
            default:
                TraceLog.log(Log.ERROR, TAG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current metadata Information
     * @return TrackInfo: current metadata info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiData().getCurrentTrackData();
    }

    /**
     * @brief  Method to get Device Name.
     * @param  sourceType : source type.
     * @return String : string value of the device name.
     */
    @Override
    public String getDeviceName(int sourceType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiData().getDeviceName(sourceType);
    }
}
