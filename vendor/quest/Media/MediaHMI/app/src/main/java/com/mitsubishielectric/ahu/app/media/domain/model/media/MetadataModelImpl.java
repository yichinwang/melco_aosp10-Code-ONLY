/**
 * @file        MetadataModelImpl.java
 * @brief       This file contains the metadata model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model.media;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IMetadataPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
* @brief   Implementation for MetadataModelImpl class.
*          MetadataModelImpl contains the implementations required Metadata Model.
*/
public class MetadataModelImpl extends MediaBaseModelImpl implements IMetadataModel {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store object of IMetadataPresenter
     */
    private IMetadataPresenter mMetadataPresenter;

    /**
     * @brief MetadataModelImpl class Constructor
     * @param metadataPresenter : object of IMetadataPresenter
     */
    public MetadataModelImpl(IMetadataPresenter metadataPresenter) {
        mMetadataPresenter = metadataPresenter;
        //Initialize media base model class
        initBaseModel(mMetadataPresenter);

        //Register the events to be observed
        TraceLog.log(Log.DEBUG, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_MSP_LOGO_PATH);
        TraceLog.log(Log.DEBUG, TAG, "Events add complete");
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
                mMetadataPresenter.onNotifyTrackChange((TrackInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DEVICE_CONNECT");
                mMetadataPresenter.onNotifyDeviceConnection((DeviceConnectionInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_FILE_ERROR");
                mMetadataPresenter.onNotifyFileError((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_INDEXING_STATUS");
                mMetadataPresenter.onNotifyIndexingStatus((MediaIndexingStatus) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_COVER_ART_PATH");
                mMetadataPresenter.onNotifyCoverArtPath((String) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TOP_ACTIVITY_CHANGE");
                mMetadataPresenter.notifyTopActivityChange((String) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_MSP_LOGO_PATH:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_MSP_LOGO_PATH");
                mMetadataPresenter.onNotifyMspLogoPath((String) data);
                break;

            default:
                TraceLog.log(Log.ERROR, TAG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get current metadata Information
     * @return TrackInfo : current metadata info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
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

    /**
     * @brief Method for get current album art Information
     * @return String : current album art info
     */
    @Override
    public String getCurrentAlbumArtPath() {
        return getMediaHmiData().getAlbumArtData();
    }

    /**
     * @brief Method for get current file error status
     * @return int : file error type
     */
    @Override
    public int getErrorStatus() {
        return getMediaHmiServiceInterface().getErrorStatus();
    }

    /**
     * @brief Method for getting indexing status
     * @return IndexingStatus : indexing status
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        return getMediaHmiData().getIndexingStatus();
    }

    /**
     * @brief Method for get current msp logo Information
     * @return String : current msp logo info
     */
    @Override
    public String getCurrentMspLogoPath() {
        return getMediaHmiData().getMspLogoData();
    }
}
