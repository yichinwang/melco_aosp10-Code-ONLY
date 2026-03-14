/**
 * @file       MediaHmiServiceInterface.java
 * @brief      This file contains the media service interface method implementation
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Syamlal
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.media;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaServiceInterface;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaInitData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @brief Implementation for MediaHmiServiceInterface class.
 *          MediaHmiServiceInterface contains the implementations required for the communication
 *          with service.
 */
public class MediaHmiServiceInterface {
    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * static final string variable to store media AsyncTaskHandler name.
     */
    private static final String MEDIA_ASYNC_TASK_HANDLER = "MediaAsyncTaskHandler";

    /**
     * Variable to store object of IMediaServiceInterface.
     */
    private IMediaServiceInterface mMediaServiceInterface;
    /**
     * Variable to store object of MediaHmiData
     */
    private MediaHmiData mMediaHmiData;
    /**
     * Async task handler to process hmi async requests to service
     */
    private Handler mAsyncTaskHandler;

    /**
     * Boolean  is Handler thread Started or not
     */
    private boolean mMediaHandlerThreadStarted = false;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of ScreenResolution.
     */
    private ScreenResolution mScreenResolution;

    /**
     * @brief MediaHmiServiceInterface constructor
     * @param mediaHmiData  : object of MediaHmiData
     */
    public MediaHmiServiceInterface(MediaHmiData mediaHmiData) {
        mMediaHmiData = mediaHmiData;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method for initialize MediaHmiServiceInterface Object.
     * @param mediaServiceInterface   : Object of IMediaServiceInterface
     */
    public void initialize(IMediaServiceInterface mediaServiceInterface) {
        mMediaServiceInterface = mediaServiceInterface;
        if (!mMediaHandlerThreadStarted) {
            startAsyncTaskHandler();
            TraceLog.log(Log.INFO, TAG, "initialize media handler started");
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_INTERFACE_HANDLER_ALREADY_STARTED);
        }
    }

    /**
     * @brief Method for getting media service ready status
     * @return boolean: service ready status
     */
    public boolean isMediaServiceReady() {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (mMediaServiceInterface != null) {
                status = mMediaServiceInterface.isMediaServiceReady();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "isMediaServiceReady mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("isMediaServiceReady  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "status  :" + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to context
     * @param context   : Context of application
     */
    public void setContext(Context context) {
        mScreenResolution = ScreenResolution.getInstance(context);
    }

    /**
     * @brief Method to get current source
     * @return int  : currentSource
     * @exception RemoteException  : remote exception
     */
    public int getCurrentSource() {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CRNT_SRC);
        int currentSource = Constants.SourceType.NONE;
        try {
            if (mMediaServiceInterface != null) {
                currentSource = mMediaServiceInterface.getCurrentSource();
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getCurrentSource  : mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentSource  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "currentSource  :" + currentSource);
        return currentSource;
    }

    /**
     * @brief Method to get current source state
     * @return SourceStateInfo  : current Source state
     * @exception RemoteException  : remote exception
     */
    public SourceStateInfo getCurrentSourceState() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CRNT_SRC_STATE);
        SourceStateInfo sourceStateInfo = null;
        try {
            if (mMediaServiceInterface != null) {
                sourceStateInfo = mMediaServiceInterface.getSourceStateInfo();
                mMediaHmiData.setCurrentSourceStateData(sourceStateInfo);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "getCurrentSourceState mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSourceStateInfo  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "sourceStateInfo  :" + sourceStateInfo);
        TraceLog.exitLog();
        return sourceStateInfo;
    }

    /**
     * @brief Method to get current play status
     * @return int  : playStatus
     * @exception RemoteException  : remote exception
     */
    public int getCurrentPlayStatus() {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CRNT_PLAY_STAT);
        int playStatus = Constants.PlayStatus.PLAY;
        try {
            if (mMediaServiceInterface != null) {
                playStatus = (mMediaServiceInterface.getCurrentPlayStatus())
                        ? Constants.PlayStatus.PLAY   : Constants.PlayStatus.PAUSE;
                mMediaHmiData.setPlayStatus(playStatus);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "getCurrentPlayStatus mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentPlayStatus  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "playStatus  :" + playStatus);
        return playStatus;
    }

    /**
     * @brief Method to get recent source list.
     * @return int  : screen size.
     * @exception RemoteException  : remote exception
     */
    public int[] getRecentSources(int screenSize) {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CRNT_REC_SOURCE);
        int[] arraySource = null;
        try {
            if (mMediaServiceInterface != null) {
                arraySource = mMediaServiceInterface.getRecentSourceList(screenSize);
                mMediaHmiData.setRecentSourceList(arraySource);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getRecentSources  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "recent sources  :" + Arrays.toString(arraySource));
        return arraySource;
    }

    /**
     * @brief Method to get connection status
     * @param source   : source Type
     * @return int  : connectionStatus
     * @exception RemoteException  : remote exception
     */
    public int getConnectionStatus(int source) {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CNCTN_STAT, source);
        int connectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        try {
            if (mMediaServiceInterface != null) {
                connectionStatus = mMediaServiceInterface.getConnectionStatus(source);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "getConnectionStatus mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getConnectionStatus  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "connectionStatus  :" + connectionStatus);
        return connectionStatus;
    }

    /**
     * @brief Method for get repeat status
     * @return int  : repeatStatus
     * @exception RemoteException  : remote exception
     */
    public int getRepeatStatus() {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_RPT_STAT);
        int repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        try {
            if (mMediaServiceInterface != null) {
                repeatStatus = mMediaServiceInterface.getRepeatStatus();
                mMediaHmiData.setRepeatStatus(repeatStatus);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "getRepeatStatus mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getRepeatStatus: ", e);
        }
        TraceLog.log(Log.DEBUG, TAG, "RepeatStatus:" + repeatStatus);
        return repeatStatus;
    }

    /**
     * @brief Method for get shuffle status
     * @return int  : shuffleStatus
     * @exception RemoteException  : remote exception
     */
    public int getShuffleStatus() {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_SHUFFLE_STAT);
        int shuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
        try {
            if (mMediaServiceInterface != null) {
                shuffleStatus = mMediaServiceInterface.getShuffleStatus();
                mMediaHmiData.setShuffleStatus(shuffleStatus);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "getShuffleStatus  mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getShuffleStatus: ", e);
        }
        TraceLog.log(Log.DEBUG, TAG, "shuffleStatus:" + shuffleStatus);
        return shuffleStatus;
    }

    /**
     * @brief Method for get indexing status
     * @return MediaIndexingStatus  : indexingStatus
     * @exception RemoteException  : remote exception
     */
    public MediaIndexingStatus getIndexingStatus() {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_INDX_STAT);
        MediaIndexingStatus indexingStatus = null;

        try {
            if (mMediaServiceInterface != null) {
                indexingStatus = mMediaServiceInterface.getIndexingStatus();
                mMediaHmiData.setIndexingStatus(indexingStatus);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "getIndexingStatus  mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getIndexingStatus: ", e);
        }
        TraceLog.log(Log.DEBUG, TAG, "getIndexingStatus:" + indexingStatus);
        return indexingStatus;
    }

    /**
     * @brief Method to get the vehicle configuration
     */
    public VehicleConfig getVehicleConfiguration() {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_VHCL_CONF);
        VehicleConfig vehicleConfig = null;
        try {
            if (mMediaServiceInterface != null) {
                vehicleConfig = mMediaServiceInterface.getVehicleConfiguration();
                TraceLog.log(Log.INFO, TAG,
                        "getVehicleConfiguration: " + vehicleConfig);
                mMediaHmiData.setVehicleConfig(vehicleConfig);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "getVehicleConfiguration  mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getVehicleConfiguration: ", e);
        }
        return vehicleConfig;
    }

    /**
     * @brief Method to set MediaHmi alive or not
     */
    public void setMediaHmiAlive() {
        TraceLog.entryLog();
        try {
            if (mMediaServiceInterface != null) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SET_MEDIA_HMI_ALIVE);
                mMediaServiceInterface.setMediaHmiAlive();
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "setMediaHmiAlive  mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setMediaHmiAlive: ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set MediaHmi is ready
     */
    public void setMediaHmiReady() {
        TraceLog.entryLog();
        try {
            if (mMediaServiceInterface != null) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SET_MEDIA_HMI_READY);
                mMediaServiceInterface.setMediaHmiReady();
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "setMediaHmiReady  mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setMediaHmiReady: ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the media source
     * @param sourceType : Source type
     */
    public void switchSource(int sourceType) {
        TraceLog.entryLog();
        MediaLiveModelImpl.getInstance().setRequestedSourceType(sourceType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SWTCH_SRC, sourceType);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SWITCH_SOURCE,
                sourceType
        );
        mAsyncTaskHandler.removeMessages(MediaConstants.MediaRequest.HMI_REQUEST_SWITCH_SOURCE);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play media
     */
    void play() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_PLAY);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_PLAY,
                null
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to request play with touch action.
     * @param pressAction : touch action.
     */
    void playPressAction(int pressAction) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_PLAY);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_PLAY_WITH_PRESS_ACTION,
                pressAction
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pause media
     */
    void pause() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_PAUSE);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_PAUSE,
                null
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }


    /**
     * @breif Method to request pause with touch action.
     * @param pressAction : touch action.
     */
    void pausePressAction(int pressAction) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_PAUSE);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_PAUSE_WITH_PRESS_ACTION,
                pressAction
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to skip media
     * @param direction : skip direction
     * @param skipCount : skip count
     */
    void skip(int direction, int skipCount) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SKIP, "Direction = "
                + direction + " skipCount = " + skipCount);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SKIP,
                direction, skipCount
        );
        mAsyncTaskHandler.removeMessages(MediaConstants.MediaRequest.HMI_REQUEST_SKIP);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to 15 sec forward/Rewind Skip
     * @param direction : skip direction
     */
    void forwardRewindSkip(int direction) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_FWD_REW_SKIP,
                "forwardRewindSkip Direction = " + direction);
        TraceLog.log(Log.INFO, TAG, "forwardRewindSkip Direction  :" + direction);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_REWIND_FORWARD_SKIP,
                direction
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request next/fastforward with press status
     * @param pressAction : touch action
     */
    void nextPressAction(int pressAction) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SKIP);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_NEXT_WITH_PRESS_ACTION,
                pressAction
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to request previous/fastrewind with press status
     * @param pressAction : touch action
     */
    void previousPressAction(int pressAction) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SKIP);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_PREVIOUS_WITH_PRESS_ACTION,
                pressAction
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to jumpToPosition
     * @param seekTime : seek time
     */
    void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_JUMP_TO_POS, seekTime);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_JUMP_TO_POSITION,
                seekTime);
        mAsyncTaskHandler.removeMessages(MediaConstants.MediaRequest.HMI_REQUEST_JUMP_TO_POSITION);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set repeat status
     * @param repeatStatus : repeat Status
     */
    void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SET_RPT_STAT, repeatStatus);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_REPEAT,
                repeatStatus
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set repeat status with touch action.
     * @param repeatStatus : repeat status.
     * @param pressAction : touch action.
     */
    void setRepeatStatusPressAction(int repeatStatus, int pressAction) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SET_RPT_STAT, repeatStatus);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_REPEAT_WITH_PRESS_ACTION,
                repeatStatus, pressAction
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set shuffleStatus
     * @param shuffleStatus : shuffle status
     * @exception RemoteException  : remote exception
     */
    void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SET_SHUFFLE_STAT, shuffleStatus);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_SHUFFLE,
                shuffleStatus
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set shuffle status with touch action.
     * @param shuffleStatus : shuffle status.
     * @param pressAction : touch action.
     */
    void setShuffleStatusPressAction(int shuffleStatus, int pressAction) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SET_SHUFFLE_STAT, shuffleStatus);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_SHUFFLE_WITH_PRESS_ACTION,
                shuffleStatus, pressAction
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show projection
     */
    public void showProjection() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SHOW_PROJECTION);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SHOW_PROJECTION,
                null
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch the current Album art.
     * @return String  : Current album art path
     * @throws RemoteException  : Remote exception from the media service.
     */
    public String getCurrentAlbumArt() {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_ALBM_ART);

        String currentAlbumArtPath = MediaConstants.EMPTY_STRING;
        try {
            if (mMediaServiceInterface != null) {
                currentAlbumArtPath = mMediaServiceInterface.getCurrentAlbumArt();
                mMediaHmiData.setAlbumArtData(currentAlbumArtPath);
                TraceLog.log(Log.INFO, TAG, "getCurrentAlbumArt: currentAlbumArtPath: "
                        + currentAlbumArtPath);
            } else {
                TraceLog.log(Log.INFO, TAG,
                        "getCurrentAlbumArt: mMediaServiceInterface is null");
                TraceLog.log(Log.INFO, TAG, "getCurrentAlbumArt: currentAlbumArtPath: "
                        + currentAlbumArtPath);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Album art: ", e);
        }
        return currentAlbumArtPath;
    }

    /**
     * @brief Method to fetch the current Msp Logo.
     * @return String  : Current msp logo path
     * @throws RemoteException  : Remote exception from the media service.
     */
    public String getCurrentMspLogo() {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_MSP_LOGO);
        String currentMspLogoPath = MediaConstants.EMPTY_STRING;
        try {
            if (mMediaServiceInterface != null) {
                currentMspLogoPath = mMediaServiceInterface.getCurrentMspLogo();
                mMediaHmiData.setMspLogoData(currentMspLogoPath);
                TraceLog.log(Log.INFO, TAG, "getCurrentMspLogo: CurrentMspLogoPath: "
                        + currentMspLogoPath);
            } else {
                TraceLog.log(Log.INFO, TAG,
                        "getCurrentMspLogo: mMediaServiceInterface is null");
                TraceLog.log(Log.INFO, TAG, "getCurrentMspLogo: CurrentMspLogoPath: "
                        + currentMspLogoPath);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Msp Logo: ", e);
        }
        return currentMspLogoPath;
    }

    /**
     * @brief Method for retrieving current track info from service
     * @return TrackInfo  : mediaTrackInfo
     * @exception RemoteException  : Remote exception from the media service.
     */
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CRNT_TRACK_INFO);
        TrackInfo mediaTrackInfo = null;
        try {
            if (mMediaServiceInterface != null) {
                mediaTrackInfo = mMediaServiceInterface.getCurrentTrackInfo();
                mMediaHmiData.setCurrentTrackData(mediaTrackInfo);
                TraceLog.log(Log.INFO, TAG, "Track info received");
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "getCurrentTrackInfo"
                        + " mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentTrackInfo  : ", e);
        }
        TraceLog.exitLog();
        return mediaTrackInfo;
    }

    /**
     * @brief Method for retrieving current file error type
     * @return int  : error status
     * @exception RemoteException  : Remote exception from the media service.
     */
    public int getErrorStatus() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_ERR_STAT);
        int errorStatus = Constants.ErrorStatus.NO_ERROR;
        try {
            if (mMediaServiceInterface != null) {
                errorStatus = mMediaServiceInterface.getErrorStatus();
                mMediaHmiData.setErrorData(errorStatus);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "getErrorStatus mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getErrorStatus  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "errorStatus  :" + errorStatus);
        TraceLog.exitLog();
        return errorStatus;
    }

    /**
     * @brief Method for retrieving current sbr mute status
     * @return int  : mute status
     * @exception RemoteException  : Remote exception from the media service.
     */
    public int getKeySenseMuteStatus() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_GET_KEYSENSE_MUTE_STAT);
        int muteStatus = Constants.MuteState.OFF;
        try {
            if (mMediaServiceInterface != null) {
                muteStatus = mMediaServiceInterface.getKeySenseMuteStatus();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "getKeySenseMuteStatus mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getKeySenseMuteStatus  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "muteStatus  :" + muteStatus);
        TraceLog.exitLog();
        return muteStatus;
    }

    /**
     * @brief Method for retrieving source items list.
     * @return int[]  : Source list.
     */
    public int[] getSourceItems() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_SRC_ITEMS);
        // Default source list, If remote exception occurs.
        VehicleConfig vehicleConfig = mMediaHmiData.getVehicleConfig();
        List<Integer> sources = new ArrayList<>();
        sources.add(Constants.SourceType.RADIO_FM);
        if (vehicleConfig != null) {
            int marketArea = vehicleConfig.getMarketArea();
            int usbPresence = vehicleConfig.getUsbPresence();
            int auxPresence = vehicleConfig.getAuxPresence();
            TraceLog.log(Log.INFO, TAG, "getSourceItems Market Area " + marketArea);
            TraceLog.log(Log.INFO, TAG, "Usb Presence " + usbPresence);
            TraceLog.log(Log.INFO, TAG, "Aux Presence " + auxPresence);


            boolean siriusxmPresence = vehicleConfig.getSiriusxmPresence();
            TraceLog.log(Log.INFO, TAG, "siriusxmPresence " + siriusxmPresence);

            boolean dabPresence = vehicleConfig.getDabPresence();
            TraceLog.log(Log.INFO, TAG, "dabPresence " + dabPresence);

            int alexaPresence = vehicleConfig.getAlexaPresence();
            TraceLog.log(Log.INFO, TAG, "alexaPresence " + alexaPresence);


            if (siriusxmPresence) {
                sources.add(Constants.SourceType.SIRIUS_XM);
            }

            if (dabPresence) {
                sources.add(Constants.SourceType.DAB);
            }

            sources.add(Constants.SourceType.BTA);
            if (usbPresence == Constants.UsbPresence.USB_1
                    || usbPresence == Constants.UsbPresence.USB_2) {
                sources.add(Constants.SourceType.USB1);
            }
            sources.add(Constants.SourceType.RADIO_AM);
            if (auxPresence == Constants.AuxPresence.PRESENT) {
                sources.add(Constants.SourceType.AUX);
            }
            if (usbPresence == Constants.UsbPresence.USB_2) {
                sources.add(Constants.SourceType.USB2);
            }
            if (alexaPresence == Constants.AlexaPresence.PRESENT) {
                sources.add(Constants.SourceType.ALEXA);
            }

            mLogUtility.info(DabHmiLogIds.DAB_DAB_PRESENCE_STATUS,
                    vehicleConfig.getDabPresence());
            ServiceInterfaceManager.getInstance().getMediaHmiData()
                    .setDabPresence(vehicleConfig.getDabPresence());
        }
        addProjectionSources(sources);


        int[] sourceList = sources.stream().mapToInt(i -> i).toArray();

        try {
            if (mMediaServiceInterface != null) {
                int[] sourceItems = mMediaServiceInterface.getSourceItems();
                if (sourceItems != null && containsProjectionSources(sourceItems)) {
                    TraceLog.log(TAG, "getSourceItems: " + Arrays.toString(sourceItems));
                    sourceList = sourceItems;
                } else {
                    setSourceItems(sourceList);
                }
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getSourceItems  : mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSourceItems  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "sourceList  :" + Arrays.toString(sourceList));
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_SRC_ITEMS_SOURCE_LIST,
                Arrays.toString(sourceList));
        TraceLog.exitLog();
        return sourceList;
    }

    /**
     * @brief Method to check source list has all the projection sources.
     * @param sourceItems : list ot available sources.
     * @return boolean true if the source list has projection sources else false.
     */
    private boolean containsProjectionSources(int[] sourceItems) {
        TraceLog.entryLog();
        boolean hasProjectionSource = false;
        if (sourceItems != null) {
            List<Integer> arrayList = Arrays.stream(sourceItems).boxed().collect(Collectors.toList());
            if (arrayList.contains(Constants.SourceType.CL_PROJECTION)) {
                hasProjectionSource = true;
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "containsProjectionSources sourceItems null");
        }
        TraceLog.exitLog();
        return hasProjectionSource;
    }

    /**
     * @brief Method to add projection sources.
     * @param sources : sources.
     */
    private void addProjectionSources(List<Integer> sources) {
        TraceLog.entryLog();
        if (sources != null && !sources.isEmpty()) {
            int projectionSourceStart;
            int sourceSize = sources.size();
            projectionSourceStart = getProjectionSourceStart(sourceSize);
            TraceLog.log(TAG, "projectionSourceStart :" + projectionSourceStart);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_PROJ_SOURCE_START, projectionSourceStart);
            Integer[] projectionSources = { Constants.SourceType.CP_PROJECTION,
                Constants.SourceType.AA_PROJECTION,
                Constants.SourceType.CL_PROJECTION};
            if (projectionSourceStart < sourceSize || projectionSourceStart > 0) {
                sources.addAll(projectionSourceStart, Arrays.asList(projectionSources));
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "addProjectionSources sources is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get projection source start position.
     * @param sourceSize : sourceList size.
     * @return projection source start position.
     */
    private int getProjectionSourceStart(int sourceSize) {
        TraceLog.entryLog();
        int projectionSourceStart;
        int screenSize = mScreenResolution.getScreenSize();
        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            if (sourceSize <= MediaConstants.DIGIT_SIX) {
                projectionSourceStart = sourceSize;
            } else {
                projectionSourceStart = MediaConstants.DIGIT_SEVEN;
            }
        } else {
            if (sourceSize > MediaConstants.DIGIT_FIVE) {
                projectionSourceStart = MediaConstants.DIGIT_FIVE;
            } else {
                projectionSourceStart = sourceSize;
            }
        }
        TraceLog.log(TAG, "projectionSourceStart : " + projectionSourceStart);
        TraceLog.exitLog();
        return projectionSourceStart;
    }

    /**
     * @brief Method for fast forward/rewind
     * @param seekInfo  : SeekInfo
     */
    public void seekMedia(SeekInfo seekInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SEEK_MEDIA, "Seek Direction = "
                + seekInfo.getSeekDirection() + " Seek Status = " + seekInfo.getSeekStatus());
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SEEK_MEDIA,
                seekInfo
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save the source list.
     * @param sourceOrder  : Source order.
     */
    public void setSourceItems(int[] sourceOrder) {
        TraceLog.entryLog();
        Integer[] arr = Arrays.stream(sourceOrder).boxed().toArray(Integer[]::new);
        TraceLog.log(TAG, "setSourceItems: " + Arrays.toString(sourceOrder));
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SEEK_MEDIA, arr);

        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_SOURCE_ITEMS,
                sourceOrder
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show KeySense Entertainment Mute Popup.
     */
    public void showKeySenseEntertainmentMutePopup() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_SHOW_POPUP);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SHOW_KS_POPUP,
                null
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Gets the Favorites order list.
     * @return int[]  : Favorite order.
     */
    public int[] getFavoriteSources() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_FAV_SRCS);
        int[] favList = getFavoriteListBasedOnMarket();
        try {
            if (mMediaServiceInterface != null) {
                int[] favSources = mMediaServiceInterface.getFavoriteSources();
                int screenSize = getScreenSize();
                if (favSources != null) {
                    TraceLog.log(Log.INFO, TAG,
                            "favSources  : " + favSources.length);
                    if ((favSources.length < favList.length)
                            && (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                        favList = Arrays.copyOf(favSources, MediaConstants.INDEX_FOUR);
                        favList [MediaConstants.INDEX_THREE] = Constants.SourceType.NONE;
                        TraceLog.log(Log.INFO, TAG,
                                "favList  : " + Arrays.toString(favList));
                    } else {
                        favList = favSources;
                    }
                } else {
                    setFavouriteSources(favList);
                    TraceLog.log(Log.ERROR, TAG,
                            "favSources  : favSources is null");
                }
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getFavoriteSources  : mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getFavoriteSources  : ", e);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_FAV_SRCS_FAV_LIST,
                Arrays.toString(favList));
        TraceLog.exitLog();
        return favList;
    }

    /**
     * @brief : Method to get default favorite list based on market area screen size
     * @return int[] :  default favorite array
     */
    private int[] getFavoriteListBasedOnMarket() {
        TraceLog.entryLog();
        int favoriteListSize;
        if (getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            favoriteListSize = MediaConstants.CONST_FOUR;
        } else {
            favoriteListSize = MediaConstants.CONST_THREE;
        }
        int[] favoriteList = new int[favoriteListSize];
        int favArrayIndex = MediaConstants.FavoriteBarIndex.ZERO;
        for (int index = favArrayIndex; index < favoriteListSize; index++) {
            favoriteList[index] = MediaConstants.ITEM_INVALID;
        }

        int marketArea = MediaConstants.ITEM_INVALID;
        boolean sxmAvailable = false;
        boolean dabAvailable = false;
        int usbPresence = Constants.UsbPresence.ABSENT;
        int alexaAvailable;
        if (mMediaHmiData.getVehicleConfig() != null) {
            marketArea = mMediaHmiData.getVehicleConfig().getMarketArea();
            sxmAvailable = mMediaHmiData.getVehicleConfig().getSiriusxmPresence();
            dabAvailable = mMediaHmiData.getVehicleConfig().getDabPresence();
            alexaAvailable = mMediaHmiData.getVehicleConfig().getAlexaPresence();
            usbPresence = mMediaHmiData.getVehicleConfig().getUsbPresence();
            TraceLog.log(Log.INFO, TAG, "getFavoriteListBasedOnMarket Market Area " + marketArea);
            TraceLog.log(Log.INFO, TAG, "siriusxmAvailable " + sxmAvailable);
            TraceLog.log(Log.INFO, TAG, "dabAvailable " + dabAvailable);
            TraceLog.log(Log.INFO, TAG, "Market Area " + marketArea);
            TraceLog.log(Log.INFO, TAG, "USB Presence " + usbPresence);
            TraceLog.log(Log.INFO, TAG, "Alexa Presence " + alexaAvailable);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_FAV_SRCS_MARKET_AREA,
                    new Integer[]{marketArea, usbPresence});
        }

        switch (marketArea) {
            case Constants.MarketArea.NAFTA:
                favoriteList[favArrayIndex] = Constants.SourceType.RADIO_FM;
                favArrayIndex++;
                if (sxmAvailable) {
                    favoriteList[favArrayIndex] = Constants.SourceType.SIRIUS_XM;
                    favArrayIndex++;
                }
                favoriteList[favArrayIndex] = Constants.SourceType.BTA;
                favArrayIndex++;
                if (favArrayIndex < favoriteListSize && usbPresence >= Constants.UsbPresence.USB_1) {
                    favoriteList[favArrayIndex] = Constants.SourceType.USB1;
                    favArrayIndex++;
                }
                if (favArrayIndex < favoriteListSize) {
                    favoriteList[favArrayIndex] = Constants.SourceType.RADIO_AM;
                }
                break;
            case Constants.MarketArea.APAC:
                favoriteList[favArrayIndex] = Constants.SourceType.RADIO_FM;
                favArrayIndex++;
                favoriteList[favArrayIndex] = Constants.SourceType.BTA;
                favArrayIndex++;
                if (usbPresence >= Constants.UsbPresence.USB_1) {
                    favoriteList[favArrayIndex] = Constants.SourceType.USB1;
                    favArrayIndex++;
                }
                if (favArrayIndex < favoriteListSize) {
                    favoriteList[favArrayIndex] = Constants.SourceType.RADIO_AM;
                }
                break;
            case Constants.MarketArea.EMEA:
                favoriteList[favArrayIndex] = Constants.SourceType.RADIO_FM;
                favArrayIndex++;
                if (dabAvailable) {
                    favoriteList[favArrayIndex] = Constants.SourceType.DAB;
                    favArrayIndex++;
                } else {
                    favoriteList[favArrayIndex] = Constants.SourceType.RADIO_AM;
                    favArrayIndex++;
                }
                favoriteList[favArrayIndex] = Constants.SourceType.BTA;
                favArrayIndex++;
                if (favArrayIndex < favoriteListSize && usbPresence >= Constants.UsbPresence.USB_1) {
                    favoriteList[favArrayIndex] = Constants.SourceType.USB1;
                }
                break;
            case Constants.MarketArea.LATAM:
                favoriteList[favArrayIndex] = Constants.SourceType.RADIO_FM;
                favArrayIndex++;
                favoriteList[favArrayIndex] = Constants.SourceType.BTA;
                favArrayIndex++;
                if (usbPresence >= Constants.UsbPresence.USB_1) {
                    favoriteList[favArrayIndex] = Constants.SourceType.USB1;
                    favArrayIndex++;
                    if (favArrayIndex < favoriteListSize && usbPresence >= Constants.UsbPresence.USB_2) {
                        favoriteList[favArrayIndex] = Constants.SourceType.USB2;
                    }
                }
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "Invalid Market Area " + marketArea);
                break;
        }
        TraceLog.log(Log.INFO, TAG, "Default favorite list " + Arrays.toString(favoriteList));
        TraceLog.exitLog();
        return favoriteList;
    }

    /**
     * @brief get screen size
     */
    private int getScreenSize() {
        TraceLog.entryLog();
        int screenSize = 0;
        if (mScreenResolution != null) {
            screenSize = mScreenResolution.getScreenSize();
        }
        TraceLog.log(Log.INFO, TAG, "screenSize= : " + screenSize);
        TraceLog.exitLog();
        return screenSize;
    }

    /**
     * @brief Saves the favorite order.
     * @param favOrder  : Favorite order.
     */
    public void setFavouriteSources(int[] favOrder) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG,
                        "setFavouriteSources  : ");
        Integer[] arrfavOrder = Arrays.stream(favOrder).boxed().toArray(Integer[]::new);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SET_FAV_SRCS, arrfavOrder);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_FAVOURITE_ITEMS,
                favOrder
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for fetching media initialize data from service
     * @return MediaInitData  : media init data
     * @exception RemoteException  : Remote exception from the media service.
     */
    public MediaInitData getMediaInitData() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_MEDIA_INIT_DATA);
        MediaInitData mediaInitData = null;
        try {
            if (mMediaServiceInterface != null) {
                mediaInitData = mMediaServiceInterface.getMediaInitData();
                mMediaHmiData.setMediaInitData(mediaInitData);
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getMediaInitData  : mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getMediaInitData  : ", e);
        }
        TraceLog.exitLog();
        return mediaInitData;
    }

    /**
     * @brief Method to get category list size
     * @param browseContext  : BrowseContext
     * @return int  : browse list size
     * @exception RemoteException  : remote exception
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CATEGRY_LIST_SIZE,  "GCLS browseContext ItemId = "
                + browseContext.getItemId() + "GCLS CategoryType = " + browseContext.getCategoryType());
        int listSize = MediaConstants.CONST_ZERO;
        try {
            if (mMediaServiceInterface != null) {
                listSize = mMediaServiceInterface.getCategoryListSize(browseContext);
            } else {
                TraceLog.log(Log.WARN, TAG,
                        "getCategoryListSize  : mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCategoryListSize  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "getCategoryListSize listSize  :" + listSize);
        TraceLog.exitLog();
        return listSize;
    }

    /**
     * @brief Method to get folder category list size
     * @param browseContext  : BrowseContext
     * @return int  : folder list size
     * @exception RemoteException  : remote exception
     */
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_FOLDER_LIST_SIZE,  "GFLS browseContext ItemId = "
                + browseContext.getItemId() + "GFLS CategoryType = " + browseContext.getCategoryType());
        int listSize = MediaConstants.CONST_ZERO;
        try {
            if (mMediaServiceInterface != null) {
                listSize = mMediaServiceInterface.getFolderListSize(browseContext);
            } else {
                TraceLog.log(Log.ERROR, TAG,
                        "getFolderListSize  : mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getFolderListSize  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "getFolderListSize listSize  :" + listSize);
        TraceLog.exitLog();
        return listSize;
    }

    /**
     * @brief Method to get category list size
     * @return int  : browse list size
     */
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CRNT_TRACK_LIST_SIZE);
        int listSize = MediaConstants.CONST_ZERO;
        try {
            if (mMediaServiceInterface != null) {
                listSize = mMediaServiceInterface.getCurrentTrackListSize();
            } else {
                TraceLog.log(Log.WARN, TAG,
                        "getCurrentTrackListSize  : mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentTrackListSize  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "getCurrentTrackListSize listSize  :" + listSize);
        TraceLog.exitLog();
        return listSize;
    }

    /**
     * @brief Method to get BT Browse list completion status.
     * @return boolean  : BT Browse list completion status.
     */
    public boolean getBtBrowseListCompletionStatus() {
        TraceLog.entryLog();
        boolean btBrowseListCompletionStatus = MediaConstants.CONST_FALSE;
        try {
            if (mMediaServiceInterface != null) {
                btBrowseListCompletionStatus = mMediaServiceInterface.getBtBrowseListCompletionStatus();
            } else {
                TraceLog.log(Log.WARN, TAG,
                        "getBtBrowseListCompletionStatus : mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getBtBrowseListCompletionStatus exception: ", e);
        }
        TraceLog.log(Log.INFO, TAG, "btBrowseListCompletionStatus: " + btBrowseListCompletionStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_BT_BROWSE_LIST_COMPLETION_STATUS,
                btBrowseListCompletionStatus);
        TraceLog.exitLog();
        return btBrowseListCompletionStatus;
    }

    /**
     * @brief Method to get the browse list items
     * @param browseFilter  : BrowseFilter
     * @exception RemoteException  : remote exception
     */
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CATEGRY_LIST_ITEMS, " ItemCount = "
                + browseFilter.getItemCount() + "StartIndex" + browseFilter.getStartIndex());
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_BROWSE_LIST_ITEMS,
                browseFilter
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the folder list items
     * @param browseFilter  : BrowseFilter
     * @exception RemoteException  : remote exception
     */
    public void getFolderItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_FOLDER_ITEMS,  " ItemCount = "
                + browseFilter.getItemCount() + "StartIndex" + browseFilter.getStartIndex());
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_FOLDER_LIST_ITEMS,
                browseFilter
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the folder list items
     * @param startIndex  : startIndex
     * @param count  : item count
     */
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CURNT_TRACK_LIST_ITEMS, "startIndex = "
                + startIndex + " count = " + count);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_TRACK_LIST_ITEMS,
                startIndex, count
        );
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play an item from the browse list
     * @param browseContext  : BrowseContext
     * @exception RemoteException  : remote exception
     */
    public void playUsingContext(BrowseContext browseContext) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_PLAY_USING_CONTEXT,  "PLC browseContext ItemId = "
                + browseContext.getItemId() + "PLC CategoryType = " + browseContext.getCategoryType());
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_PLAY_USING_CONTEXT,
                browseContext
        );

        mAsyncTaskHandler.removeMessages(MediaConstants.MediaRequest.HMI_REQUEST_PLAY_USING_CONTEXT);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start Or Stop Search
     * @param categoryType  : category type
     * @param searchStatus  : search Status
     * @param searchData  : search data
     * @exception RemoteException  : remote exception
     */
    public void startOrStopSearch(int categoryType, int searchStatus, String searchData) {
        TraceLog.entryLog();
        //sync call is required to update search changes in hmi
        TraceLog.log(Log.INFO, TAG, "categoryType:" + categoryType
                + "searchStatus:" + searchStatus + "searchData:" + searchData);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_START_OR_STOP_SEARCH,
                "categoryType:" + categoryType + "searchStatus:" + searchStatus
                        + "searchData:" + searchData);
        try {
            if (mMediaServiceInterface != null) {
                mMediaServiceInterface.startOrStopSearch(categoryType, searchStatus, searchData);
            } else {
                TraceLog.log(Log.WARN, TAG,
                        "startOrStopSearch  : mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("startOrStopSearch  : ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to informs service that browse has exited
     * @exception RemoteException  : Remote exception from the media service.
     */
    public void exitBrowse() {
        TraceLog.entryLog();
        //sync call is required to update exit browse to service
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_EXIT_BROWSE);
        try {
            if (mMediaServiceInterface != null) {
                mMediaServiceInterface.exitBrowse();
            } else {
                TraceLog.log(Log.ERROR, TAG, "exitBrowse mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("exitBrowse  : ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to informs service that browse has exited after track play
     */
    public void exitBrowseOnPlayTrack() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EXIT_BROWSE_ON_PLAY_TRACK);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_EXIT_BROWSE_ON_TRACK_PLAY);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to informs service that exited from browse list
     */
    public void exitList() {
        TraceLog.entryLog();
        //sync call is required to update exit list to service
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_EXIT_LIST);
        try {
            if (mMediaServiceInterface != null) {
                mMediaServiceInterface.exitList();
            } else {
                TraceLog.log(Log.ERROR, TAG, "exitList mMediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("exitList  : ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to search a keyword in browse list and return result list size
     * @param keyword  : keyword
     * @param categoryType  : category Type
     * @return int  : result list size
     * @exception RemoteException  : remote exception
     */
    public int getSearchItemSize(String keyword, int categoryType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_SEARCH_ITEM_SIZE_PARAMS,
                categoryType);
        int searchListSize = MediaConstants.CONST_ZERO;
        try {
            searchListSize = mMediaServiceInterface.getSearchItemSize(keyword, categoryType);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSearchItemSize  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "searchListSize" + searchListSize);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_SEARCH_ITEM_SIZE, searchListSize);
        TraceLog.exitLog();
        return searchListSize;
    }

    /**
     * @brief Method to get the characters which can be applied for search
     * @exception RemoteException  : remote exception
     */
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_SEARCH_CHARA_CANDIDATE);
        String availableCharacters = Constants.CHARACTERS;
        if (mMediaServiceInterface != null) {
            try {
                availableCharacters = mMediaServiceInterface.getSearchCharacterCandidates();
                TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates"
                        + availableCharacters);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getSearchCharacterCandidates  : ", e);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "media service interface is null");
        }
        TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates"
                + availableCharacters);
        TraceLog.exitLog();
        return availableCharacters;
    }

    /**
     * @brief Method to get the characters which can be applied for abc jump
     * @return List : List of SectionIndex
     * @exception RemoteException  : remote exception
     */
    public List<AbcSectionIndex> getAvailableAbcChars() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_AVAIL_ABC_CHARS);
        List<AbcSectionIndex> abcSearchChars = null;
        try {
            abcSearchChars = mMediaServiceInterface.getAbcIndexTable();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getAvailableAbcChars : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "getAvailableAbcChars" + abcSearchChars);
        TraceLog.exitLog();
        return abcSearchChars;
    }

    /**
     * @brief     This method is called to play confirmation tone.
     * @param     toneType : Type of tone to be played.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_PLAY_CNFRM_TONE, toneType);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_PLAY_CONF_TONE, toneType);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SLCT_ROOT_FLDR_ITEM, index);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SELECT_ROOT_FOLDER_ITEM, index);
        mAsyncTaskHandler.removeMessages(MediaConstants.MediaRequest.HMI_REQUEST_SELECT_ROOT_FOLDER_ITEM);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get root folder size based on number of partitions
     * @return int : partition size
     */
    public int getRootFolderListSize() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_ROOT_FLDR_LIST_SIZE);
        int size = 0;
        try {
            if (mMediaServiceInterface != null) {
                size = mMediaServiceInterface.getRootFolderListSize();
                TraceLog.log(Log.INFO, MediaConstants.TAG, "size :" + size);
            } else {
                TraceLog.log(Log.WARN, MediaConstants.TAG, "getRootFolderListSize MediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getRootFolderListSize Exception:  ", e);
        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_IS_CURNT_PLAY_LIST, "ICPL browseContext ItemId = "
                + browseContext.getItemId() + "ICPL CategoryType = " + browseContext.getCategoryType());
        boolean status = false;
        try {
            if (mMediaServiceInterface != null) {
                status = mMediaServiceInterface.isCurrentPlayingList(browseContext);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "status :" + status);
            } else {
                TraceLog.log(Log.WARN, MediaConstants.TAG, "isCurrentPlayingList MediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("isCurrentPlayingList Exception:  ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get the status of last projection source
     * @param sourceType : source type
     * @return boolean : projection source status
     */
    public boolean isProjectionSource(int sourceType) {
        TraceLog.entryLog();
        boolean isProjectionSource = false;
        try {
            if (mMediaServiceInterface != null) {
                isProjectionSource = mMediaServiceInterface.isProjectionSource(sourceType);
            } else {
                TraceLog.log(Log.WARN, MediaConstants.TAG, "isProjectionSource MediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("isProjectionSource  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "isProjectionSource" + isProjectionSource);
        TraceLog.exitLog();
        return isProjectionSource;
    }

    /**
     * @brief Method to get the projection source active status
     * @return boolean : projection source active status
     */
    public boolean isProjectionSourceActive() {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (mMediaServiceInterface != null) {
                status = mMediaServiceInterface.isProjectionSourceActive();
            } else {
                TraceLog.log(Log.WARN, MediaConstants.TAG, "isProjectionSourceActive MediaServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("isProjectionSourceActive  : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "status" + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get selected shortcuts.
     * @return list of added shortcuts
     */
    public List<ShortcutData> getShortcuts() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_SHORT_CUTS);
        List<ShortcutData> data = new ArrayList<>();
        if (mMediaServiceInterface != null) {
            try {
                TraceLog.log(TAG, "getShortcuts() called");
                data = mMediaServiceInterface.getShortcuts();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getShortcuts", e);
            }
        }
        TraceLog.exitLog();
        return data;
    }

    /**
     * @brief Method to remove shortcuts.
     * @param shortcutId : id of shortcut
     */
    public void removeShortcut(String shortcutId) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_RMV_SHORT_CUT, "Shortcut ID = " + shortcutId);
        if (mMediaHandlerThreadStarted) {
            Message msg = mAsyncTaskHandler.obtainMessage(
                    MediaConstants.MediaRequest.HMI_REQUEST_REMOVE_SHORTCUT, shortcutId);
            mAsyncTaskHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.INFO, TAG, "mAsyncTaskHandler not initialized");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add shortcut.
     * @param shortcutId : shortcut id.
     * @param serviceType : service type.
     * @param widgetSize : widgetSize.
     */
    public void addShortcut(String shortcutId, int serviceType, String widgetSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_ADD_SHORT_CUT, "Shortcut ID = "
                + shortcutId + " widgetSize = " + widgetSize + " serviceType = " + serviceType);
        Bundle bundle = new Bundle();
        bundle.putString("BUNDLE_EXTRA_SHORTCUT_ID", shortcutId);
        bundle.putInt("BUNDLE_EXTRA_SRV_TYPE", serviceType);
        bundle.putString("BUNDLE_EXTRA_WIDGET_SIZE", widgetSize);
        if (mMediaHandlerThreadStarted) {
            Message msg = mAsyncTaskHandler.obtainMessage(
                    MediaConstants.MediaRequest.HMI_REQUEST_ADD_SHORTCUT, bundle);
            mAsyncTaskHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.INFO, TAG, "mAsyncTaskHandler not initialized");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method to get parking status.
     * @param  judgementType : type of judgement.
     * @return int : Status of api call.
     */
    public int getParkingStatus(int judgementType) {
        TraceLog.entryLog();
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mMediaServiceInterface != null) {
                status = mMediaServiceInterface.getJudgementState(judgementType);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getParkingStatus : ", e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method to get current judgement state.
     * @param  judgementType : type of judgement.
     * @return int : Status of api call.
     */
    public int getJudgementState(int judgementType) {
        TraceLog.entryLog();
        int status = MediaConstants.INVALID_POSITION;
        try {
            if (mMediaServiceInterface != null) {
                status = mMediaServiceInterface.getJudgementState(judgementType);
                mMediaHmiData.setJudgementState(status, judgementType);
                TraceLog.log(Log.INFO, TAG, "getJudgementState : " + status
                                            + " judgementType : " + judgementType);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getJudgementState : ", e);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_DB_STATE, "getJudgementState" + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get A2DP Connection status.
     * @param sourceType : Source type for which connection status to be fetched.
     */
    public int getA2dpConnectionStatus(int sourceType) {
        TraceLog.entryLog();
        int connectionStatus = mMediaHmiData.getIpodA2dpConnectionStatus(sourceType);
        TraceLog.log(Log.INFO, TAG, "connection status: " + connectionStatus);
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Method to get the top activity from ActivityManager via MediaService.
     */
    public int getTopActivityName() {
        TraceLog.entryLog();
        int activity = 0;
        try {
            activity = mMediaServiceInterface.getTopActivityName();
            TraceLog.log(Log.INFO, TAG, "Received TopActivity : " + activity);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Error in getting TopActivityName", e);
        }
        TraceLog.exitLog();
        return activity;
    }

    /**
     * @brief Method to check if phone call is active or not.
     * @return true if phone call is active else false.
     */
    public boolean isPhoneCallActive() {
        TraceLog.entryLog();
        boolean isPhoneCallActive = false;
        try {
            isPhoneCallActive = mMediaServiceInterface.isPhoneCallActive();
            TraceLog.log(Log.INFO, TAG, "isPhoneCallActive : " + isPhoneCallActive);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Error in getting Phone Call Active status", e);
        }
        TraceLog.exitLog();
        return isPhoneCallActive;
    }

    /**
     * @brief Method to get emergency call status
     */
    public int getEmergencyCallStatus() {
        TraceLog.entryLog();
        int  emergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;
        try {
            if (mMediaServiceInterface != null) {
                emergencyCallStatus = mMediaServiceInterface.getEmergencyCallStatus();
            }
        } catch (RemoteException e) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_EMR_CALL_STATUS_RUN_TM_EXCP);
        }
        TraceLog.exitLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_EMR_CALL_STATUS, emergencyCallStatus);
        TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus : " + emergencyCallStatus);
        return emergencyCallStatus;
    }

    /**
     * @brief method to get the last attached devicetype in specified Source.
     * @param sourceType : Source Type.
     * @return : connected deviceType.
     */
    public int getLastAttachedDeviceType(int sourceType) {
        TraceLog.entryLog();
        int deviceType = Constants.DeviceType.NONE;

        if (mMediaServiceInterface != null) {
            try {
                deviceType = mMediaServiceInterface.getLastAttachedDeviceType(sourceType);
                TraceLog.log(Log.INFO, TAG, "LastAttachedDeviceType: " + deviceType);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Error in getting LastService Type", e);
            }

        }
        TraceLog.exitLog();
        return deviceType;
    }

    /**
     * @brief Method to change to projection source when offline.
     * @param sourceType : source type.
     */
    public void changeAudioSource(int sourceType) {
        TraceLog.entryLog();
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_CHANGE_AUDIO_SOURCE, sourceType);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the last source info.
     * @return : Previous source info.
     */
    public SourceStateInfo getLastSourceInfo() {
        TraceLog.entryLog();
        SourceStateInfo previousInfo;
        previousInfo = mMediaHmiData.getPreviousSourceStateData();
        TraceLog.exitLog();
        return previousInfo;
    }

    /**
     * @brief Method to show energency call active popup
     * @param moduleType : Module type
     */
    public void showEmergencyCallActivePopup(int moduleType) {
        TraceLog.entryLog();
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SHOW_EMERGENCY_CALL_POPUP, moduleType);
        mAsyncTaskHandler.sendMessage(msg);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SHW_EMR_CALL_POPUP, moduleType);
        TraceLog.log(Log.INFO, TAG, "showEmergencyCallActivePopup: " + moduleType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle async tasks
     */
    private void startAsyncTaskHandler() {
        TraceLog.entryLog();
        HandlerThread mediaHandlerThread = new HandlerThread(MEDIA_ASYNC_TASK_HANDLER);
        mediaHandlerThread.start();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRV_INTERFACE_RADIO_ASYNC_HANDLER_STARTED);
        mMediaHandlerThreadStarted = true;
        mAsyncTaskHandler = new Handler(mediaHandlerThread.getLooper()) {
            /**
             * @brief Message handler method
             * @param msg : object of Message
             */
            @Override
            public void handleMessage(Message msg) {
                TraceLog.entryLog();
                BrowseFilter browseFilter;
                int pressAction;
                int repeatStatus;
                int shuffleStatus;
                boolean thumbDownState;
                boolean thumbUpState;
                if (mMediaServiceInterface == null || !mMediaHmiData.isServiceReady()) {
                    TraceLog.log(Log.INFO, TAG,
                            "mMediaServiceInterface is null or Service not ready");
                    if (mMediaServiceInterface != null
                            && msg.what == MediaConstants.MediaRequest.HMI_REQUEST_ADD_SHORTCUT) {
                        //do not block the message handling
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "handleMessage - do not block the message handling");
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "handleMessage - blocked message handling");
                        return;
                    }
                }
                switch (msg.what) {
                    case MediaConstants.MediaRequest.HMI_REQUEST_SWITCH_SOURCE :
                        int sourceType = (int) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_SWITCH_SOURCE");
                        TraceLog.log(Log.INFO, TAG, "sourceType  :" + sourceType);
                        try {
                            mMediaServiceInterface.switchSource(sourceType);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("switchSource : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_PLAY :
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_PLAY");
                        try {
                            mMediaServiceInterface.play();
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("play : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_ALEXA_SESSION:
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_ALEXA_SESSION");
                        try {
                            mMediaServiceInterface.alexaButtonActivated();
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("alexaButtonActivated ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_GET_STARTED:
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_GET_STARTED");
                        try {
                            mMediaServiceInterface.getStartedButtonActivated();
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("getStartedButtonActivated ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SET_THUMB_UP:
                        thumbUpState = (boolean) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_SET_THUMB_UP");
                        TraceLog.log(Log.INFO, TAG, "thumbUpState  :" + thumbUpState);
                        try {
                            mMediaServiceInterface.setThumbUpState(thumbUpState);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setThumbUpState ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SET_THUMB_DOWN:
                        thumbDownState = (boolean) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_SET_THUMB_DOWN");
                        TraceLog.log(Log.INFO, TAG, "thumbDownState  :" + thumbDownState);
                        try {
                            mMediaServiceInterface.setThumbDownState(thumbDownState);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setThumbDownState ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_PLAY_WITH_PRESS_ACTION:
                        pressAction = (int) msg.obj;
                        TraceLog.log(Log.INFO, TAG,
                                "Sent : HMI_REQUEST_PLAY_WITH_PRESS_ACTION");
                        try {
                            mMediaServiceInterface.playPressAction(pressAction);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("play : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_PAUSE :
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_PAUSE");
                        try {
                            mMediaServiceInterface.pause();
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("pause : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_PAUSE_WITH_PRESS_ACTION:
                        pressAction = (int) msg.obj;
                        TraceLog.log(Log.INFO, TAG,
                                "Sent : HMI_REQUEST_PAUSE_WITH_PRESS_ACTION");
                        try {
                            mMediaServiceInterface.pausePressAction(pressAction);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("pause : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SKIP :
                        int direction = msg.arg1;
                        int skipCount = msg.arg2;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_SKIP");
                        TraceLog.log(Log.INFO, TAG, "direction  :" + direction);
                        TraceLog.log(Log.INFO, TAG, "skipCount  :" + skipCount);
                        try {
                            mMediaServiceInterface.skip(direction, skipCount);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("HMI_REQUEST_SKIP skip : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_NEXT_WITH_PRESS_ACTION :
                        pressAction = (int) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_NEXT_WITH_PRESS_ACTION");
                        TraceLog.log(Log.INFO, TAG, "pressAction  :" + pressAction);
                        try {
                            mMediaServiceInterface.nextPressAction(pressAction);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("HMI_REQUEST_NEXT_WITH_PRESS_ACTION skip : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_PREVIOUS_WITH_PRESS_ACTION :
                        pressAction = (int) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_PREVIOUS_WITH_PRESS_ACTION");
                        TraceLog.log(Log.INFO, TAG, "pressAction  :" + pressAction);
                        try {
                            mMediaServiceInterface.previousPressAction(pressAction);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("HMI_REQUEST_PREVIOUS_WITH_PRESS_ACTION skip : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SEEK_MEDIA :
                        SeekInfo seekInfo = (SeekInfo) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_SEEK_MEDIA");
                        TraceLog.log(Log.INFO, TAG, "seekInfo  :" + seekInfo);
                        try {
                            mMediaServiceInterface.seekMedia(seekInfo);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("seekMedia : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SET_SHUFFLE :
                        shuffleStatus = (int) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_SET_SHUFFLE");
                        TraceLog.log(Log.INFO, TAG, "shuffleStatus  :" + shuffleStatus);
                        try {
                            mMediaServiceInterface.setShuffleStatus(shuffleStatus);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setShuffleStatus : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SET_SHUFFLE_WITH_PRESS_ACTION :
                        shuffleStatus = msg.arg1;
                        pressAction = msg.arg2;
                        TraceLog.log(Log.INFO, TAG,
                                "Sent : HMI_REQUEST_SET_SHUFFLE_WITH_PRESS_ACTION");
                        TraceLog.log(Log.INFO, TAG, "shuffleStatus  :" + shuffleStatus);
                        try {
                            mMediaServiceInterface.shufflePressAction(shuffleStatus, pressAction);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setShuffleStatus : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SET_REPEAT :
                        repeatStatus = (int) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_SET_REPEAT");
                        TraceLog.log(Log.INFO, TAG, "repeatStatus  :" + repeatStatus);
                        try {
                            mMediaServiceInterface.setRepeatStatus(repeatStatus);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setRepeatStatus : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SET_REPEAT_WITH_PRESS_ACTION :
                        repeatStatus = msg.arg1;
                        pressAction = msg.arg2;
                        TraceLog.log(Log.INFO, TAG,
                                "Sent : HMI_REQUEST_SET_REPEAT_WITH_PRESS_ACTION");
                        TraceLog.log(Log.INFO, TAG, "repeatStatus  :" + repeatStatus);
                        try {
                            mMediaServiceInterface.repeatPressAction(repeatStatus, pressAction);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setRepeatStatus : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SET_SOURCE_ITEMS :
                        int[] sourceItems = (int[]) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_SET_SOURCE_ITEMS");
                        TraceLog.log(Log.INFO, TAG, "sourceItems  :" + sourceItems);
                        try {
                            mMediaServiceInterface.setSourceItems(sourceItems);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setSourceItems : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SET_FAVOURITE_ITEMS :
                        int[] favoriteItems = (int[]) msg.obj;
                        TraceLog.log(Log.INFO, TAG,
                                "Sent : HMI_REQUEST_SET_FAVOURITE_ITEMS");
                        TraceLog.log(Log.INFO, TAG, "favoriteItems  :" + favoriteItems);
                        try {
                            mMediaServiceInterface.setFavoriteSources(favoriteItems);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("setFavoriteSources : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_JUMP_TO_POSITION :
                        int seekTime = (int) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_JUMP_TO_POSITION");
                        TraceLog.log(Log.INFO, TAG, "seekTime  :" + seekTime);
                        try {
                            mMediaServiceInterface.jumpToPosition(seekTime);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("jumpToPosition : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_BROWSE_LIST_ITEMS :
                        browseFilter = (BrowseFilter) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_BROWSE_LIST_ITEMS");
                        TraceLog.log(Log.INFO, TAG, "browseFilter  :" + browseFilter);
                        try {
                            mMediaServiceInterface.getCategoryListItems(browseFilter);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("getCategoryListItems : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_FOLDER_LIST_ITEMS :
                        browseFilter = (BrowseFilter) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_FOLDER_LIST_ITEMS");
                        TraceLog.log(Log.INFO, TAG, "browseFilter  :" + browseFilter);
                        try {
                            mMediaServiceInterface.getFolderItems(browseFilter);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("getFolderItems : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_TRACK_LIST_ITEMS :
                        int startIndex = msg.arg1;
                        int count = msg.arg2;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_TRACK_LIST_ITEMS");
                        TraceLog.log(Log.INFO, TAG, "HMI_REQUEST_TRACK_LIST_ITEMS  startIndex,count: "
                                + startIndex + " " + count);
                        try {
                            mMediaServiceInterface.getCurrentTrackListItems(startIndex, count);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("getCurrentTrackListItems : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_PLAY_USING_CONTEXT :
                        BrowseContext browseContext = (BrowseContext) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_PLAY_USING_CONTEXT");
                        TraceLog.log(Log.INFO, TAG, "browseContext  :" + browseContext);
                        try {
                            mMediaServiceInterface.playUsingContext(browseContext);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("playUsingContext : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SELECT_ROOT_FOLDER_ITEM :
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_SELECT_ROOT_FOLDER_ITEM");
                        try {
                            mMediaServiceInterface.selectRootFolderItem((int) msg.obj);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("selectRootFolderItem : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SHOW_PROJECTION :
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_SHOW_PROJECTION");
                        try {
                            mMediaServiceInterface.showProjection();
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("showProjection : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_EXIT_BROWSE_ON_TRACK_PLAY :
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_EXIT_BROWSE_ON_TRACK_PLAY");
                        try {
                            mMediaServiceInterface.exitBrowse();
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("exitBrowse : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_REWIND_FORWARD_SKIP :
                        int skipDirection = (int) msg.obj;
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_REWIND_FORWARD_SKIP");
                        try {
                            mMediaServiceInterface.forwardRewindSkip(skipDirection);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("HMI_REQUEST_REWIND_FORWARD_SKIP : ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_ADD_SHORTCUT:
                        try {
                            Bundle bundle = (Bundle) msg.obj;
                            if (bundle != null) {
                                String shortcutId = bundle.getString("BUNDLE_EXTRA_SHORTCUT_ID");
                                String widgetSize = bundle.getString("BUNDLE_EXTRA_WIDGET_SIZE");
                                int serviceType = bundle.getInt("BUNDLE_EXTRA_SRV_TYPE");
                                TraceLog.log(Log.INFO, TAG, "shortcutId = [" + shortcutId
                                        + "], serviceType = [" + serviceType + "]");
                                mMediaServiceInterface.addShortcutId(shortcutId, serviceType, widgetSize);
                            }
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("addShortcut", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_REMOVE_SHORTCUT:
                        try {
                            String shortcutId = (String) msg.obj;
                            TraceLog.log(TAG, "shortcutId = [" + shortcutId + "]");
                            mMediaServiceInterface.removeShortcut(shortcutId);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("removeShortcut", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_CHANGE_AUDIO_SOURCE:
                        try {
                            int source = (int) msg.obj;
                            MediaLiveModelImpl.getInstance().setRequestedSourceType(source);
                            mMediaServiceInterface.changeAudioSource(source);
                            TraceLog.log(Log.INFO, TAG, "changeAudioSource: " + source);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("Error in requesting changeAudioSource.", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SHOW_EMERGENCY_CALL_POPUP:
                        try {
                            int moduleType = (int) msg.obj;
                            mMediaServiceInterface.showEmergencyCallActivePopup(moduleType);
                        } catch (RemoteException e) {
                            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SHW_EMR_CALL_POPUP_RUN_TM_EXCP);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_PLAY_CONF_TONE:
                        try {
                            int toneType = (int) msg.obj;
                            mMediaServiceInterface.playConfirmationTone(toneType);
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("confirmationTone Exception:  ", e);
                        }
                        break;
                    case MediaConstants.MediaRequest.HMI_REQUEST_SHOW_KS_POPUP :
                        TraceLog.log(Log.INFO, TAG, "Sent : HMI_REQUEST_SHOW_KS_POPUP");
                        try {
                            mMediaServiceInterface.showKeysensePopup();
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog("KS popup : ", e);
                        }
                        break;
                    default :
                        TraceLog.log(Log.INFO, TAG, "Event not handled");
                        break;
                }
                TraceLog.exitLog();
            }
        };
    }

    /**
     * @brief Method to check if btsa supported devices present
     * @return boolean: true if btsa supported devices present else false
     */
    public boolean isBtPairedDeviceAvailable() {
        TraceLog.entryLog();
        boolean isBtPairedDeviceAvailable = false;
        if (mMediaServiceInterface != null) {
            try {
                isBtPairedDeviceAvailable = mMediaServiceInterface.isBtPairedDeviceAvailable();
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_IS_BT_PAIRED_DEVICE_AVAILABLE,
                        isBtPairedDeviceAvailable);
                TraceLog.log(Log.INFO, TAG, "MediaHmisrvIntf: isBtPairedDeviceAvailable"
                        + isBtPairedDeviceAvailable);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("isBtPairedDeviceAvailable", e);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_IS_BT_PAIRED_DEVICE_AVAILABLE_EXCP,
                        e.getMessage());
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MedHmiSrvIntf: isBtPairedDeviceAvailable mMediaHmiServiceInterface is null");
        }
        TraceLog.exitLog();
        return isBtPairedDeviceAvailable;
    }

    /**
     * @brief Method to check if alexa linked
     * @return boolean: true if alexa linked else false
     */
    public boolean isAlexaLinked() {
        TraceLog.entryLog();
        boolean isAlexaLinked = false;
        if (mMediaServiceInterface != null) {
            try {
                isAlexaLinked = mMediaServiceInterface.isAlexaLinked();
                mMediaHmiData.setAlexaAuthState(isAlexaLinked);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_ALEXA_AUTH_STATE_AVAILABLE,
                        isAlexaLinked);
                TraceLog.log(Log.INFO, TAG, "MediaHmisrvIntf: isAlexaLinked"
                        + isAlexaLinked);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("isAlexaLinked", e);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_ALEXA_AUTH_STATE_AVAILABLE_EXCP,
                        e.getMessage());
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MedHmiSrvIntf: isAlexaLinked mMediaHmiServiceInterface is null");
        }
        TraceLog.exitLog();
        return isAlexaLinked;
    }

    /**
     * @brief Method to set thumb up state
     * @param thumbUpState : thumbUpState(True/False)
     */
    void setThumbUpState(boolean thumbUpState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SET_THUMB_UP_STATE, thumbUpState);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_THUMB_UP, thumbUpState);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set thumb down state
     * @param thumbDownState : thumbDownState(True/False)
     */
    void setThumbDownState(boolean thumbDownState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SET_THUMB_DOWN_STATE, thumbDownState);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_SET_THUMB_DOWN, thumbDownState);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get thumb up state
     * @return boolean: thumbUpState
     */
    public boolean getThumbUpState() {
        TraceLog.entryLog();
        boolean thumbUpState = false;
        if (mMediaServiceInterface != null) {
            try {
                thumbUpState = mMediaServiceInterface.getThumbUpState();
                mMediaHmiData.setThumbUpState(thumbUpState);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_THUMB_UP_STATE,
                        thumbUpState);
                TraceLog.log(Log.INFO, TAG, "MediaHmisrvIntf: thumbUpState"
                        + thumbUpState);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("thumbUpState", e);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MedHmiSrvIntf: getThumbUpState mMediaHmiServiceInterface is null");
        }
        TraceLog.exitLog();
        return thumbUpState;
    }

    /**
     * @brief  Method to get thumb down state
     * @return boolean: thumbDownState
     */
    public boolean getThumbDownState() {
        TraceLog.entryLog();
        boolean thumbDownState = false;
        if (mMediaServiceInterface != null) {
            try {
                thumbDownState = mMediaServiceInterface.getThumbDownState();
                mMediaHmiData.setThumbDownState(thumbDownState);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_THUMB_DOWN_STATE,
                        thumbDownState);
                TraceLog.log(Log.INFO, TAG, "MediaHmisrvIntf: thumbDown state"
                        + thumbDownState);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("thumbDown state", e);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MedHmiSrvIntf: getThumbDownState mMediaHmiServiceInterface is null");
        }
        TraceLog.exitLog();
        return thumbDownState;
    }

    /**
     * @brief Method to get controller list
     * @return ControllerList: controllerList
     */
    public ControllerList getControllerList() {
        TraceLog.entryLog();
        ControllerList controllerList = null;
        if (mMediaServiceInterface != null) {
            try {
                controllerList = mMediaServiceInterface.getControllerList();
                mMediaHmiData.setControllerList(controllerList);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_GET_CTRL_LIST);
                TraceLog.log(Log.INFO, TAG, "MediaHmisrvIntf: controller list"
                        + controllerList);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("controller list", e);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MedHmiSrvIntf: getControllerList mMediaHmiServiceInterface is null");
        }
        TraceLog.exitLog();
        return controllerList;
    }

    /**
     * @brief Method to open alexa session
     */
    void alexaButtonActivated() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SET_THUMB_DOWN_STATE);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_ALEXA_SESSION);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to getStartedButtonActivated
     */
    void getStartedButtonActivated() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVC_IF_SET_THUMB_DOWN_STATE);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.MediaRequest.HMI_REQUEST_GET_STARTED);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch device manager.
     * @param isFromShortcut : Is source switch from shortcut or not
     */
    public void launchDeviceManager(boolean isFromShortcut) {
        TraceLog.entryLog();
        try {
            if (mMediaServiceInterface != null) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SERVICE_INTERFACE_LAUNCH, "LAUNCH");
                if (isFromShortcut) {
                    mMediaServiceInterface.launchDeviceManager(Constants.LAUNCHER_ACTIVITY_NAME);
                } else {
                    mMediaServiceInterface.launchDeviceManager(Constants.MEDIA_PACKAGE_NAME);
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MedHmiSrvIntf: launchDeviceManager mMediaHmiServiceInterface is null");
            }
        } catch (RemoteException remoteException) {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MedHmiSrvIntf: launchDeviceManager RemoteException");
        } catch (NullPointerException remoteException) {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MedHmiSrvIntf: launchDeviceManager NullPointerException");
        }
        TraceLog.exitLog();
    }
}
