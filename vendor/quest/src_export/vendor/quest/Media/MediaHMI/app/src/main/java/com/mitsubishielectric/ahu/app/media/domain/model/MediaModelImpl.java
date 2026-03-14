/**
 * @file        MediaModelImpl.java
 * @brief       This file contains the media model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.MediaHmiSettingsServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaInitData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaSettingsValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for MediaModelImpl class.
 *          MediaModelImpl contains the implementations required for Media Model.
 */
public class MediaModelImpl extends MediaBaseModelImpl implements IMediaModel {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store object of IMediaPresenter
     */
    private IMediaPresenter mMediaPresenter;
    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**

    /**
     * @brief Constructor of MediaModelImpl
     * @param mediaPresenter : object of MediaPresenter
     */
    public MediaModelImpl(IMediaPresenter mediaPresenter) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mMediaPresenter = mediaPresenter;
        //Initialize media base model class
        initBaseModel(mMediaPresenter);

        //Register the events to be observed
        TraceLog.log(Log.DEBUG, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_LOUDNESS_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_FAVORITE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_BALANCE_FADE_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_EQUALIZER_SETTINGS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_AUX_VOLUME_SETTINGS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CAMERA_STATE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_VOLUME_MUTE_STATE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SCREEN_ON_OFF);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_MSP_LOGO_PATH);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CONTROLLER_CHANGED);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_DOWN_STATE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_UP_STATE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CONFIGURATION_CHANGE);
        TraceLog.log(Log.DEBUG, TAG, "Events add complete");
    }

    /**
     * @brief Method for handling the service events
     * @param event : service event id
     * @param data : service event data
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "event:" + event);
        MediaHmiData mediaHmiData = getMediaHmiData();
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SERVICE_READY:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SERVICE_READY");
                boolean status = (boolean) data;
                String sxmStatus = "";
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MDL_IMPL_SERVICE_READY_STATUS,
                        "MediaModelImpl Application type : "  + getMediaHmiData().getApplicationType()
                                + "status :" + status);
                TraceLog.log(Log.INFO, TAG, "status:" + status);
                if (status) {
                    MediaHmiServiceInterface mediaHmiServiceInterface = getServiceInterfaceManager()
                            .getMediaHmiServiceInterface();
                    if (mediaHmiServiceInterface != null) {
                        VehicleConfig vehicleConfig = mediaHmiServiceInterface.getVehicleConfiguration();
                        if (vehicleConfig != null) {
                            boolean sxmPresence = vehicleConfig.getSiriusxmPresence();
                            if (sxmPresence) {
                                ISiriusxmServiceInterface siriusxmServiceInterface = getServiceInterfaceManager()
                                        .getSiriusxmServiceInterface();
                                if (null != siriusxmServiceInterface) {
                                    serviceReadyActions(mediaHmiData);
                                    sxmStatus = "Service interface is not null";
                                } else {
                                    getServiceInterfaceManager().bindSiriusxmService();
                                    sxmStatus = "Service interface is null";
                                }
                                mLogUtility.info(SiriusxmHmiLogIds.SXM_SERVICE_BIND_STATUS, sxmStatus);
                            } else {
                                serviceReadyActions(mediaHmiData);
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "vehicleConfig is null");
                        }

                    } else {
                        TraceLog.log(Log.INFO, TAG, "mediaHmiServiceInterface is null");
                    }
                } else {
                    mediaHmiData.setServiceReady(status);
                    mMediaPresenter.onMediaInitialize(status);
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SOURCE_STATE_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SOURCE_STATE_CHANGE");
                SourceStateInfo sourceStateInfo = (SourceStateInfo) data;
                SourceStateInfo prevSourceState = mediaHmiData.getCurrentSourceStateData();
                if (sourceStateInfo != null && prevSourceState != null) {
                    TraceLog.log(Log.INFO, TAG,
                            "type : " + sourceStateInfo.getSourceType());
                    TraceLog.log(Log.INFO, TAG,
                            "status : " + sourceStateInfo.getSourceStatus());
                    int sourceType = sourceStateInfo.getSourceType();
                    int deviceType = mediaHmiData.getConnectedDeviceType(sourceType);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_GET_DEVICE_TYPE, deviceType);
                    if ((sourceStateInfo.getSourceStatus() == Constants.SourceState.READY)
                            && ((deviceType == Constants.DeviceType.IPOD)
                            || (deviceType == Constants.DeviceType.MTP))) {
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CRNT_TRACK_INFO,
                                "MediaModelImpl:ipod source state ready");
                        getMediaHmiServiceInterface().getCurrentTrackInfo();

                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MediaModelImpl AIDL_NOTIFY_SOURCE_STATE_CHANGE reset metadata");
                        mediaHmiData.initializeMediaHmiData();
                    }
                    mediaHmiData.setShuffleStatus(getMediaHmiServiceInterface()
                            .getShuffleStatus());
                    mediaHmiData.setRepeatStatus(getMediaHmiServiceInterface()
                            .getRepeatStatus());
                    mediaHmiData.setIndexingStatus(getMediaHmiServiceInterface()
                            .getIndexingStatus());
                    TraceLog.log(Log.INFO, TAG, "SourceType Current : " + sourceStateInfo.getSourceType()
                            + "Previous : " + prevSourceState.getSourceType());
                    if (sourceStateInfo.getSourceType() != prevSourceState.getSourceType()) {
                        getMediaHmiData().setPreviousSourceStateData(prevSourceState);
                    }
                }
                mediaHmiData.setCurrentSourceStateData(sourceStateInfo);
                mMediaPresenter.onNotifySourceStateChange((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TRACK_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_TRACK_CHANGE");
                TrackInfo trackInfo = (TrackInfo) data;
                mediaHmiData.setCurrentTrackData(trackInfo);
                // Get the cover art for the new track received
                String albumArtPath = getMediaHmiServiceInterface().getCurrentAlbumArt();
                mediaHmiData.setAlbumArtData(albumArtPath);
                String mspLogosPath = getMediaHmiServiceInterface().getCurrentMspLogo();
                mediaHmiData.setMspLogoData(mspLogosPath);
                break;


            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PLAY_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_PLAY_STATUS");
                int playStatus = (int) data;
                mediaHmiData.setPlayStatus(playStatus);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_DEVICE_CONNECT");
                DeviceConnectionInfo deviceConnectionInfo = (DeviceConnectionInfo) data;
                if (deviceConnectionInfo == null) {
                    TraceLog.log(Log.ERROR, TAG, "deviceConnectionInfo is null");
                    break;
                }
                int connectedSourceId = deviceConnectionInfo.getSourceType();
                int connectionStatus = deviceConnectionInfo.getConnectionStatus();
                // Cancel fast seek or seek, if USB or AUX is connected while auto play mode is on.
                if ((connectionStatus == Constants.ConnectionStatus.CONNECTED
                        && (connectedSourceId == Constants.SourceType.USB1
                        || connectedSourceId == Constants.SourceType.USB2
                        || connectedSourceId == Constants.SourceType.AUX)) && (getMediaHmiSettingsServiceInterface()
                        .getAutoPlaySettings() == Constants.AutoPlayStatus.AUTO_PLAY_ON)) {
                    if (getRadioHmiData().getSeekProgress()) {
                        getRadioHmiServiceInterface().cancelSeek();
                        getRadioHmiData().setSeekProgress(false);
                    }
                    if (getRadioHmiData().getFastseekProgress()) {
                        getRadioHmiServiceInterface().cancelTuneScan();
                        getRadioHmiData().setFastSeekProgress(false);
                        getRadioHmiData().setCancelSeek(true);
                    }
                }
                // Change the current source state in data class when connection status changes
                SourceStateInfo currentSourceState = mediaHmiData.getCurrentSourceStateData();
                if (currentSourceState != null) {
                    int currentSourceType = currentSourceState.getSourceType();

                    if (connectedSourceId == currentSourceType) {
                        currentSourceState =
                                ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                                        .getCurrentSourceState();
                        mediaHmiData.setCurrentSourceStateData(currentSourceState);
                        if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                            // clear previous track data
                            mediaHmiData.setCurrentTrackData(null);
                            mediaHmiData.setAlbumArtData(MediaConstants.EMPTY_STRING);
                            mediaHmiData.resetMediaProgressTime();
                        }  else if (connectionStatus == Constants.ConnectionStatus.CONNECTED
                                && connectedSourceId == Constants.SourceType.BTA) {
                            mediaHmiData.setShuffleStatus(getMediaHmiServiceInterface()
                                    .getShuffleStatus());
                            mediaHmiData.setRepeatStatus(getMediaHmiServiceInterface()
                                    .getRepeatStatus());
                        } else {
                            TraceLog.log(Log.INFO, TAG, "updateDeviceConnectionInfo : not handled ");
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "currentSourceState is null ");
                }
                mediaHmiData.setConnectionStatusData(deviceConnectionInfo);
                mMediaPresenter.onNotifyDeviceConnection((DeviceConnectionInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FILE_ERROR:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_FILE_ERROR");
                mediaHmiData.setErrorData((int) data);

                int errorType = (int) data;
                if (errorType != Constants.ErrorStatus.NO_ERROR) {
                    mediaHmiData.resetMediaProgressTime();
                }
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CHANGE_WAVE_BAND");
                mediaHmiData.setCurrentSourceStateData((SourceStateInfo) data);
                mMediaPresenter.onWaveBandChanged((SourceStateInfo) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_METADATA:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_METADATA");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SIRIUSXM_CHANNEL_CHANGE");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_FAVORITE_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_FAVORITE_CHANGE");
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SHUFFLE_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SHUFFLE_STATUS");
                int shuffleStatus = (int) data;
                mediaHmiData.setShuffleStatus(shuffleStatus);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_REPEAT_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_REPEAT_STATUS");
                int repeatStatus = (int) data;
                mediaHmiData.setRepeatStatus(repeatStatus);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_INDEXING_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_INDEXING_STATUS");
                MediaIndexingStatus indexingStatus = (MediaIndexingStatus) data;
                mediaHmiData.setIndexingStatus(indexingStatus);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_BALANCE_FADE_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_BALANCE_FADE_CHANGE");
                BalanceFadeValues balanceFadeValues = (BalanceFadeValues) data;
                mediaHmiData.setBalanceFadeSettings(balanceFadeValues);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SPEED_ADJUSTED_VOLUME_CHANGE");
                mediaHmiData.setSpeedAdjustedVolSetting((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SURROUND_SOUND_SETTINGS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SURROUND_SOUND_STATUS_CHANGE");
                mediaHmiData.setSurroundSoundSettings((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_PLAY_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_AUTO_PLAY_STATUS");
                mediaHmiData.setAutoPlaySettings((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_LOUDNESS_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_LOUDNESS_STATUS");
                mediaHmiData.setLoudnessSettings((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUTO_RADIO_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_AUTO_RADIO_STATUS");
                mediaHmiData.setAutoRadioSettings((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_RADIO_OFF_WITH_DOOR_STATUS");
                mediaHmiData.setRadioOffWithDoorSettings((int) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_AUX_VOLUME_SETTINGS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_AUX_VOLUME_SETTINGS");
                int volumeOffset = (int) data;
                mediaHmiData.setAuxVolumeOffset(volumeOffset);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_EQUALIZER_SETTINGS:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_EQUALIZER_SETTINGS");
                EqualizerValues equalizerValues = (EqualizerValues) data;
                mediaHmiData.setEqualizerValues(equalizerValues);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_COVER_ART_PATH:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_COVER_ART_PATH");
                String coverArtPath = (String) data;
                mediaHmiData.setAlbumArtData(coverArtPath);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_MSP_LOGO_PATH:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_MSP_LOGO_CHANGE");
                String mspLogoPath = (String) data;
                mediaHmiData.setMspLogoData(mspLogoPath);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CAMERA_STATE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CAMERA_STATE");
                int cameraState = (int) data;
                mMediaPresenter.onNotifyCameraStatus(cameraState);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SXM_SCREEN_NAVIGATION_EVENT :
                Bundle bundle = ((Bundle) data);
                String screen = bundle.getString(SiriusXmConstants.BUNDLE_SCREEN_NAME_SXM);
                String param = bundle.getString(SiriusXmConstants.BUNDLE_PARAM_SXM);
                TraceLog.log(TAG, "screen value1" + screen);
                TraceLog.log(TAG, "param value1" + param);
                mMediaPresenter.sxmScreenNavigationEvent(screen);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_SCREEN_ON_OFF:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_SCREEN_ON_OFF");
                setScreenStatus((boolean) data);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS:
                TraceLog.log(Log.INFO, TAG, "message Received AIDL_NOTIFY_PROJECTION_SOURCE_ACTIVE_STATUS");
                boolean activeStatus = (boolean) data;
                mMediaPresenter.notifyProjectionSourceActiveStatus(activeStatus);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CONTROLLER_CHANGED:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CONTROLLER_CHANGED");
                ControllerList controllerList = (ControllerList) data;
                mediaHmiData.setControllerList(controllerList);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_DOWN_STATE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_THUMB_DOWN_STATE");
                boolean thumbDownState = (boolean) data;
                mediaHmiData.setThumbDownState(thumbDownState);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_THUMB_UP_STATE:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_THUMB_UP_STATE");
                boolean thumbUpState = (boolean) data;
                mediaHmiData.setThumbUpState(thumbUpState);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_TOP_ACTIVITY_CHANGE:
                String topActivity = (String) data;
                if (!topActivity.equals(Constants.NORMAL_RVC_ACTIVITY_NAME)) {
                    getMediaHmiData().setTopActivity(MediaUtils.getTopActivity(topActivity));
                }
                mMediaPresenter.notifyTopActivityChange(topActivity);
                break;

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CONFIGURATION_CHANGE:
                mLogUtility.info(MediaHmiLogIds.MEDIA_NOTIFY_CONFIGURATION_CHANGE);
                mMediaPresenter.onNotifyConfigurationChanged();
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialise the HMI data class with urgent values
     * @param isMediaInitialized : is media service initialized
     */
    private void initializeHmiData(boolean isMediaInitialized) {
        TraceLog.entryLog();
        if (isMediaInitialized) {
            // Get the urgent status from Service

            AsyncTask.execute(() -> {
                MediaHmiServiceInterface mediaHmiServiceInterface =
                        getServiceInterfaceManager().getMediaHmiServiceInterface();

                if (mediaHmiServiceInterface != null) {
                    VehicleConfig vehicleConfig = mediaHmiServiceInterface.getVehicleConfiguration();
                    if (vehicleConfig != null) {
                        MediaInitData mediaInitData = mediaHmiServiceInterface.getMediaInitData();
                        TraceLog.log(Log.INFO, TAG, "mediaInitData : " + mediaInitData);
                        TraceLog.log(Log.INFO, TAG, "vehicleConfig : " + vehicleConfig);
                    } else {
                        TraceLog.log(Log.WARN, TAG, "vehicleconfiguration is null");
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "mediaHmiServiceInterface is null");
                }

                MediaHmiSettingsServiceInterface mediaHmiSettingsServiceInterface =
                        getServiceInterfaceManager().getMediaHmiSettingsServiceInterface();
                if (mediaHmiSettingsServiceInterface != null) {
                    MediaSettingsValues mediaSettingsValues = mediaHmiSettingsServiceInterface
                            .getCurrentSettings();
                    TraceLog.log(Log.INFO, TAG, "mediaSettingsValues : " + mediaSettingsValues);
                } else {
                    TraceLog.log(Log.ERROR, TAG, "mediaHmiSettingsServiceInterface is null");
                }
            });

        } else {
            TraceLog.log(Log.ERROR, TAG, "Media service is not initialized");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check whether siriusxm service is bound to Hmi.
     * @return boolean : Service bound status.
     */
    @Override
    public boolean isSiriusServiceBound() {
        return getSiriusxmHmiServiceInterface().isSiriusServiceBound();
    }

    /**
     * @brief Method for triggering the action when screen on/off is key is pressed.
     * @param screenStatus : Screen on or off status
     */
    private void setScreenStatus(boolean screenStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getAppActiveStatus : " + getAppActiveStatus());
        if (getAppActiveStatus() == MediaConstants.ActiveTag.ACTIVE) {
            if (screenStatus) {
                ExternalInputKeyServiceManager.getInstance().registerHmiExtKeyInputService();
            } else {
                ExternalInputKeyServiceManager.getInstance().unRegisterHmiExtKeyInputService();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to do the service ready actions.
     * @param mediaHmiData : Object of MediaHmiData.
     */
    private void serviceReadyActions(MediaHmiData mediaHmiData) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MDL_IMPL_SERVICE_READY_ACTIONS,
                "MediaModelImpl Application type : " + getMediaHmiData().getApplicationType());
        initializeHmiData(true);
        mediaHmiData.setServiceReady(true);
        mMediaPresenter.onMediaInitialize(true);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for initialize Context
     * @param context : context.
     * @param applicationType : application type
     */
    @Override
    public void initialize(Context context, int applicationType) {
        TraceLog.entryLog();
        MediaLiveModelImpl.getInstance().startMediaLiveModel(context.getApplicationContext(), applicationType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind service
     */
    @Override
    public void deInitialize() {
        TraceLog.entryLog();
        getServiceInterfaceManager().unbindService();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify when media module in resume state.
     */
    @Override
    public void onMediaResume() {
        TraceLog.entryLog();
        // Register external input key service.
        ExternalInputKeyServiceManager.getInstance().registerHmiExtKeyInputService();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify when media module in pause state.
     */
    @Override
    public void onMediaPause() {
        TraceLog.entryLog();
        // Unregister external input key service.
        ExternalInputKeyServiceManager.getInstance().unRegisterHmiExtKeyInputService();
        ExternalInputKeyServiceManager.getInstance().unRegisterSiriusXmSeekKeys();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check whether radio service is bound to Hmi.
     * @return boolean : Service bound status.
     */
    @Override
    public boolean isRadioServiceBound() {
        return getRadioHmiServiceInterface().isRadioServiceBound();
    }

    /**
     * @brief  Method to get top activity.
     * @return int : returning if current top activity.
     */
    public int getTopActivity() {
        TraceLog.entryLog();
        int topActivity = Constants.ScreenName.HOME;
        MediaHmiData mediaHmiData = getMediaHmiData();
        if (mediaHmiData != null) {
            topActivity = mediaHmiData.getTopActivity();
        } else {
            TraceLog.log(Log.WARN, TAG, "mediaHmiData is null");
        }
        TraceLog.exitLog();
        return topActivity;
    }
}
