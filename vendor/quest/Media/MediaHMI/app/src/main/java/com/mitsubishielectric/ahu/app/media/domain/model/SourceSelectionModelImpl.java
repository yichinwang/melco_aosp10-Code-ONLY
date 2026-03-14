/**
 * @file SourceSelectionModelImpl.java
 * @brief This file contains the source selection model implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISourceSelectionPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for SourceSelectionModelImpl class.
 *        SourceSelectionModelImpl contains the implementations required for Source Selection Model.
 */
public class SourceSelectionModelImpl extends MediaBaseModelImpl implements ISourceSelectionModel {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store object of ISourceSelectionPresenter
     */
    private ISourceSelectionPresenter mSourceSelectionPresenter;

    /**
     * @brief SourceSelectionModelImpl constructor
     * @param sourceSelectionPresenter : object of ISourceSelectionPresenter
     */
    public SourceSelectionModelImpl(ISourceSelectionPresenter sourceSelectionPresenter) {
        mSourceSelectionPresenter = sourceSelectionPresenter;
        //Initialize media base model class
        initBaseModel(mSourceSelectionPresenter);

        //Register the events to be observed
        TraceLog.log(Log.INFO, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_ACTIVE_CHANGED);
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
        TraceLog.log(Log.INFO, TAG, "event:" + event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SOURCE_STATE_CHANGE");
                mSourceSelectionPresenter.onNotifySourceStateChange((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DEVICE_CONNECT");
                mSourceSelectionPresenter.onNotifyDeviceConnection((DeviceConnectionInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CHANGE_WAVE_BAND");
                mSourceSelectionPresenter.onWaveBandChanged((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_ACTIVE_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Received onRadioActiveChange");
                break;
            default:
                TraceLog.log(Log.ERROR, TAG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief call to change radio/media source
     * @param sourceType : represent type of source
     */
    @Override
    public void switchSource(int sourceType) {
        TraceLog.entryLog();
        if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            getRadioHmiData().setLowestIndexPreset(true);
            getRadioHmiServiceInterface().setFindLowestHighlightIndexStatus(true);
            getRadioHmiData().setTouchedPresetItemPosition(MediaConstants.INVALID_POSITION);
            getRadioHmiServiceInterface().setPresetHighlightIndex(MediaConstants.INVALID_POSITION);
            getMediaHmiServiceInterface().switchSource(sourceType);
        } else {
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the seek progress.
     * @return boolean : returns the status of the seek.
     */
    @Override
    public boolean getSeekProgress() {
        return getRadioHmiServiceInterface().getSeekProgressStatus();
    }


    /**
     * @brief  Method to set the seek progress.
     * @param  seekProgress : status of the seek progress.
     */
    @Override
    public void setSeekProgress(boolean seekProgress) {
        getRadioHmiData().setSeekProgress(seekProgress);
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    @Override
    public int cancelSeek() {
        return getRadioHmiServiceInterface().cancelSeek();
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
     * @brief  Method to set the seek progress.
     * @param  fastSeekProgress : status of the fast seek progress.
     */
    @Override
    public void setFastSeekProgress(boolean fastSeekProgress) {
        getRadioHmiData().setFastSeekProgress(fastSeekProgress);
    }

    /**
     * @brief Method to cancel fast seek.
     */
    @Override
    public void cancelTuneScan() {
        getRadioHmiServiceInterface().cancelTuneScan();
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

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *         seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    @Override
    public int stopSeek() {
        return getRadioHmiServiceInterface().stopSeek();
    }

    /**
     * @brief Method to get A2DP Connection status.
     * @param sourceType : Source type for which connection status to be fetched.
     */
    @Override
    public int getA2dpConnectionStatus(int sourceType) {
        return ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface().getA2dpConnectionStatus(sourceType);
    }

    /**
     * @def Method to show projection.
     */
    @Override
    public void showProjection() {
        TraceLog.entryLog();
        MediaHmiServiceInterface mediaHmiServiceInstance = ServiceInterfaceManager
                .getInstance().getMediaHmiServiceInterface();
        if (mediaHmiServiceInstance != null) {
            ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface().showProjection();
        } else {
            TraceLog.log(Log.WARN, TAG, "MediaHmiServiceInterface instance is null");
        }
        TraceLog.exitLog();
    }
}
