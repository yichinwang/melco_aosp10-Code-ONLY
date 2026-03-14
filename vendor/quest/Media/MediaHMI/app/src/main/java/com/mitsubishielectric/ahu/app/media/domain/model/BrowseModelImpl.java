/**
 * @file        BrowseModelImpl.java
 * @brief       This file contains the browse model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IBrowsePresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for BrowseModelImpl class.
 *        BrowseModelImpl contains the implementations required for browse Model.
 */
public class BrowseModelImpl extends MediaBaseModelImpl implements IBrowseModel {

    /**
     * variable to store object of IBrowsePresenter
     */
    private IBrowsePresenter mBrowsePresenter;

    /**
     * @brief BrowseModelImpl constructor
     * @param browsePresenter : object of IBrowsePresenter
     */
    public BrowseModelImpl(IBrowsePresenter browsePresenter) {
        mBrowsePresenter = browsePresenter;
        //Initialize media base model class
        initBaseModel(mBrowsePresenter);
        //Register the events to be observed
        TraceLog.log(Log.INFO, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN);
        TraceLog.log(Log.INFO, TAG, "Events add complete");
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
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SOURCE_STATE_CHANGE");
                mBrowsePresenter.onNotifySourceStateChange((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DEVICE_CONNECT");
                mBrowsePresenter.onNotifyDeviceConnection((DeviceConnectionInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CHANGE_WAVE_BAND");
                mBrowsePresenter.onWaveBandChanged((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_INDEXING_STATUS");
                mBrowsePresenter.onNotifyIndexingStatus((MediaIndexingStatus) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN:
                TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_LOAD_INITIAL_BROWSE_SCREEN");
                mBrowsePresenter.notifyLoadInitialBrowseScreen();
                break;

            default:
                TraceLog.log(Log.WARN, TAG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get source indexing status
     * @return IndexingStatus : indexing status
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return getMediaHmiData().getIndexingStatus();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .playConfirmationTone(toneType);
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *          seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        return getRadioHmiServiceInterface().stopSeek();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        return getRadioHmiServiceInterface().getSeekProgressStatus();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : status of the fast seek.
     */
    @Override
    public boolean getFastSeekProgress() {
        return getRadioHmiServiceInterface().getFastSeekProgressStatus();
    }

    /**
     * @brief Method to stop fast seek
     */
    @Override
    public void stopTuneScan() {
        TraceLog.entryLog();
        getRadioHmiServiceInterface().stopTuneScan();
        TraceLog.exitLog();
    }
}
