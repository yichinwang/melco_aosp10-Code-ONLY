/**
 * @file      RadioHmiServiceInterface.java
 * @brief     This file contains the radio service interface method implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.radio;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests.TAG;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ZERO;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for RadioHmiServiceInterface class.
 *        This class is used as the interface between Radio service and Radio HMI.
 */
public class RadioHmiServiceInterface {

    /**
     * Constant to indicate invalid skip status
     */
    private static final int CONST_INVALID_SKIP_STATUS = -1;

    /**
     * Constant to indicate log string
     */
    private static final String LOG_CONST_STEP_EXCEPTION = "step Exception : ";

    /**
     * Constant to indicate log string confirmation tone
     */
    private static final String LOG_CONST_CONFIRMATION_TONE_EXCEPTION = "confirmationTone Exception: ";

    /**
     * Constant to indicate log string confirmation tone
     */
    private static final String LOG_CONST_SEEK_PROGRESS_EXCEPTION = "Seek progress Exception: : ";

    /**
     * Constant to indicate log RemoteException
     */
    private static final String LOG_CONST_REMOTE_EXCEPTION = "RemoteException";

    /**
     * Constant to store zero value.
     */
    private static final int CONST_ZERO_VALUE = 0;

    /**
     * Static final string variable to store Error Message.
     */
    private static final String ERROR_MESSAGE = "RadioServiceInterface is null";

    /**
     * static final string variable to store AsyncTaskHandler.
     */
    private static final String RADIO_ASYNC_TASK_HANDLER = "RadioAsyncTaskHandler";


    /**
     * Variable to store object of IRadioServiceInterface.
     */
    private IRadioServiceInterface mRadioServiceInterface;

    /**
     * Variable to store object of RadioHmiData
     */
    private RadioHmiData mRadioHmiData;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Async task handler to process hmi async requests to service
     */
    private Handler mAsyncTaskHandler;

    /**
     * Variable to store the status of radio handler thread.
     */
    private boolean mRadioHandlerThreadStarted = false;

    /**
     * @brief Constructor for RadioHmiServiceInterface.
     * @param radioHmiData : Object of RadioHmiData.
     */
    public RadioHmiServiceInterface(RadioHmiData radioHmiData) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        this.mRadioHmiData = radioHmiData;
    }

    /**
     * @brief Method for initialize RadioHmiServiceInterface Object.
     * @param radioServiceInterface : Object of IRadioServiceInterface.
     */
    public void initialize(IRadioServiceInterface radioServiceInterface) {
        TraceLog.entryLog();
        mRadioServiceInterface = radioServiceInterface;
        if (!mRadioHandlerThreadStarted) {
            startAsyncTaskHandler();
        } else {
            mLogUtility.info(MediaHmiLogIds.RADIO_HMI_SRV_INTERFACE_HANDLER_ALREADY_STARTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify radio service that band is changing.
     * @param sourceType : Wave band source type.
     */
    public void changeWaveBand(int sourceType) {
        TraceLog.entryLog();
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND, sourceType);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     Method radio seek station to NEXT/PREV.
     * @param     direction : Seek next/previous station.
     * @param     mode : Seek mode frequency or pi.
     * @return    int : status of seek api.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int seek(int direction, int mode) {
        TraceLog.entryLog();
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.SEEK, direction, mode);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
        return RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
    }

    /**
     * @brief Method for doing fast seek.
     * @param direction : Previous or next direction.
     * @param mode :Seek mode frequency or pi.
     * @param isDirectTune : Identify whether tune scan from direct tune or not.
     */
    public void tuneScan(int direction, int mode, boolean isDirectTune) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG,
                "seek:direction : " + direction + "seek:mode : " + mode);
        Bundle bundle = new Bundle();
        bundle.putInt("BUNDLE_EXTRA_DIRECTION", direction);
        bundle.putInt("BUNDLE_EXTRA_MODE", mode);
        bundle.putBoolean("BUNDLE_EXTRA_IS_DIRECT_TUNE", isDirectTune);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.TUNE_SCAN, bundle);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel fast seek.
     */
    public void cancelTuneScan() {
        TraceLog.entryLog();
        Message msg = mAsyncTaskHandler.obtainMessage(MediaConstants.RadioHmiRequest.CANCEL_TUNE_SCAN);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop fast seek.
     */
    public int stopTuneScan() {
        TraceLog.entryLog();
        int stopTuneScan = MediaConstants.INVALID_POSITION;
        try {
            if (mRadioServiceInterface != null) {
                stopTuneScan = mRadioServiceInterface.stopTuneScan();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("stopTuneScan Exception: ", e);
        }
        mLogUtility.info(MediaHmiLogIds.RADIO_HMI_SRV_STOP_TUNE_SCAN, stopTuneScan);
        TraceLog.exitLog();
        return stopTuneScan;
    }


    /**
     * @brief     Method to get next valid frequency on step.
     * @param     direction : Seek next/previous station.
     * @param     mode : seek mode either through frequency  or PI
     * @param     startFrequencyKhz : Starting frequency from which step need to be start.
     * @param     stepSize : value of rotary for next/previous directions
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void step(int direction, int mode, int startFrequencyKhz, int stepSize) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt("BUNDLE_EXTRA_DIRECTION", direction);
        bundle.putInt("BUNDLE_EXTRA_MODE", mode);
        bundle.putInt("BUNDLE_EXTRA_START_FREQ", startFrequencyKhz);
        bundle.putInt("BUNDLE_EXTRA_STEP_SIZE", stepSize);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.STEP, bundle);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     Method to tune to new frequency.
     * @param     band : Radio band AM/FM.
     * @param     frequency : Current frequency.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void tuneFrequency(int band, int frequency) {
        TraceLog.entryLog();
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.TUNE_FREQUENCY, band, frequency);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief     Method to get radio station information.
     * @return    stationInfo : Object of StationInfo class.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public StationInfo getCurrentStationInfo() {
        TraceLog.entryLog();
        StationInfo stationInfo = null;
        try {
            if (mRadioServiceInterface != null) {
                stationInfo = mRadioServiceInterface.getCurrentStationInfo();
                mRadioHmiData.setRadioStationInfo(stationInfo);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentStationInfo Exception: ", e);
        }
        TraceLog.exitLog();
        return stationInfo;
    }

    /**
     * @brief     Method to get radio meta data.
     * @return    metaInfo : Object of MetaInfo class.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public MetaInfo getCurrentMetadata() {
        TraceLog.entryLog();
        MetaInfo metaInfo = null;
        try {
            if (mRadioServiceInterface != null) {
                metaInfo = mRadioServiceInterface.getCurrentMetaData();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentMetadata Exception: ", e);
        }
        TraceLog.exitLog();
        return metaInfo;
    }

    /**
     * @brief     Method to get PresetCount
     * @return    mPresetCount: Preset count .
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int getPresetCount() {
        int mPresetCont = RadioConstants.ZERO_VALUE;
        try {
            if (mRadioServiceInterface != null) {
                mPresetCont = mRadioServiceInterface.getMixedPresetCount();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getPresetCount Exception: ", e);
        }
        return mPresetCont;
    }


    /**
     * @brief     Method to get preset list info.
     * @return    List<PresetInfo/> : Return List of type PresetInfo.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public List<PresetInfo> getPresetList() {
        TraceLog.entryLog();
        List<PresetInfo> presetManagerInfoList = new ArrayList<>();
        try {
            if (mRadioServiceInterface != null) {
                presetManagerInfoList = mRadioServiceInterface.getPresetList();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getPresetList Exception: ", e);
        }
        if (presetManagerInfoList != null) {
            for (int i = 0; i < presetManagerInfoList.size(); i++) {
                if (presetManagerInfoList.get(i).getStationName() != null) {
                    TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, " Station names "
                            + presetManagerInfoList.get(i).getStationName());
                }
            }
        }
        TraceLog.exitLog();
        return presetManagerInfoList;
    }

    /**
     * @brief  Method to get preset list based on visible item count.
     * @param  visibleItemCount : Preset items visible count.
     * @return List <PresetInfo/> : return List of type PresetInfo.
     * @throws RemoteException : remote exception.
     */
    public List<PresetInfo> getPresetListVisibleItems(int visibleItemCount) {
        TraceLog.entryLog();
        List<PresetInfo> presetManagerInfoList = new ArrayList<>();
        try {
            if (mRadioServiceInterface != null) {
                presetManagerInfoList = mRadioServiceInterface
                        .getPresetListVisibleItems(visibleItemCount);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getPresetList Exception: ", e);
        }
        TraceLog.exitLog();
        return presetManagerInfoList;
    }

    /**
     * @brief     This method is called request the station list scan.
     * @param  sortMode : Sort mode of station list
     * @return    int : Request station list status.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int requestScanStationList(int sortMode) {
        TraceLog.entryLog();
        int statusRequest = 0;
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.REQUEST_SCAN_STATION_LIST, sortMode);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
        return statusRequest;
    }

    /**
     * @brief     This method is called cancel the station list scan request.
     * @return    int : Cancel request scan station list call status.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int cancelRequestScanStationList() {
        TraceLog.entryLog();
        int cancelStatus = 0;
        try {
            if (mRadioServiceInterface != null) {
                cancelStatus = mRadioServiceInterface.cancelRequestScanStationList();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("cancelRequestScanStationList Exception: ", e);
        }
        TraceLog.exitLog();
        return cancelStatus;
    }

    /**
     * @brief     Method to store preset on preset button long press.
     * @param     presetIndex : Preset number to which the frequency is stored.
     * @param     stationInfo : StationInfo object.
     * @param     stationIcon : Display image.
     * @return    int : Store preset call status.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int storePreset(int presetIndex, StationInfo stationInfo, String stationIcon) {
        TraceLog.entryLog();
        int storeStatus = 0;
        try {
            if (mRadioServiceInterface != null) {
                storeStatus = mRadioServiceInterface.storePreset(
                        presetIndex, stationInfo, stationIcon);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("storePreset Exception : ", e);
        }
        TraceLog.log(Log.INFO, TAG, "onLongClick: index : " + presetIndex + " Station info "
                + stationInfo.getStationName() + " "
                + stationInfo.getStationShortName());
        TraceLog.exitLog();
        return storeStatus;
    }

    /**
     * @brief     This method is called to delete the preset.
     * @param     presetIndex : deleted preset info based on index.
     * @return    int : delete preset call status.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int deletePreset(int presetIndex) {
        TraceLog.entryLog();
        int presetDeleteStatus = 0;
        try {
            if (mRadioServiceInterface != null) {
                presetDeleteStatus = mRadioServiceInterface.deletePreset(presetIndex);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("deletePreset Exception: ", e);
        }
        TraceLog.exitLog();
        return presetDeleteStatus;
    }

    /**
     * @brief     This method is called to tune to a preset.
     * @param     presetIndex : Preset index.
     * @param     stationIdInfo : Object of StationIdInfo.
     * @return    int : Tune preset call status.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int tunePreset(int presetIndex, StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        int tunePresetStatus = RadioConstants.INVALID_VALUE;
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.setMixedPresetIndex(presetIndex);
                tunePresetStatus = mRadioServiceInterface.tunePreset(presetIndex, stationIdInfo);

            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("tunePreset Exception: ", e);
        }
        if (mRadioHmiData != null && stationIdInfo != null
                && stationIdInfo.getBand() == RadioConstants.Band.BAND_DAB) {
            mRadioHmiData.setStationTunedStatus(true);
        }
        TraceLog.exitLog();
        return tunePresetStatus;
    }

    /**
     * @brief     This method is called to tune to a station.
     * @param     stationIdInfo : Instance of StationIdInfo for tuning.
     * @return    int : Tune station call status.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int tuneService(StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        int tuneStationStatus = MediaConstants.CONST_ZERO;
        try {
            if (mRadioServiceInterface != null) {
                tuneStationStatus =
                        mRadioServiceInterface.tuneService(stationIdInfo);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("tuneService Exception:  ", e);
        }
        if (mRadioHmiData != null && stationIdInfo != null
                && stationIdInfo.getBand() == RadioConstants.Band.BAND_DAB) {
            mRadioHmiData.setStationTunedStatus(true);
        }
        TraceLog.exitLog();
        return tuneStationStatus;
    }

    /**
     * @brief     Method to request the state of audio ie,mute on or mute off.
     * @return    int : Returns the mute state either mute on or mute off.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int requestRadioMuteState() {
        TraceLog.entryLog();
        int muteState = 0;
        try {
            if (mRadioServiceInterface != null) {
                muteState = mRadioServiceInterface.requestRadioMuteState();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("requestRadioMuteState Exception: ", e);
        }
        TraceLog.exitLog();

        return muteState;
    }

    /**
     * @brief     Method for changing the audio mute state.
     * @param     state : Mute state either mute on or mute off.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void changeRadioMute(int state) {
        TraceLog.entryLog();
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.CHANGE_RADIO_MUTE, state);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to start async task processing.
     */
    private void startAsyncTaskHandler() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_HMI_SRV_INTERFACE_RADIO_ASYNC_HANDLER_STARTED);
        HandlerThread radioHandlerThread = new HandlerThread(RADIO_ASYNC_TASK_HANDLER);
        radioHandlerThread.start();
        mRadioHandlerThreadStarted = true;
        mAsyncTaskHandler = new Handler(radioHandlerThread.getLooper()) {
            /**
             * @brief Message handler method
             * @param msg : Object of Message
             */
            @Override
            public void handleMessage(Message msg) {
                TraceLog.entryLog();
                if (mRadioServiceInterface == null) {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
                    return;
                } else {
                    switch (msg.what) {
                        case MediaConstants.RadioHmiRequest.CHANGE_WAVE_BAND:
                            int sourceType = (int) msg.obj;
                            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG,
                                    "HMI_REQUEST_CHANGE_WAVE_BAND:sourceType : " + sourceType);
                            try {
                                mRadioServiceInterface.changeWaveBand(sourceType,
                                        AudioModeManager.REASON_SOURCE_CHANGE);
                            } catch (RemoteException e) {
                                TraceLog.exceptionLog("changeWaveBand Exception: ", e);
                            }
                            break;

                        case MediaConstants.RadioHmiRequest.CANCEL_TUNE_SCAN:
                            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG,
                                    "Sent: HMI_REQUEST_CANCEL_TUNE_SCAN");
                            try {
                                mRadioServiceInterface.cancelTuneScan();
                            } catch (RemoteException e) {
                                TraceLog.exceptionLog("cancelTuneScan exception: ", e);
                            }
                            break;

                        case MediaConstants.RadioHmiRequest.SEEK:
                            try {
                                int status = mRadioServiceInterface.seek(msg.arg1, msg.arg2);
                                TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "status: " + status);
                            } catch (RemoteException e) {
                                TraceLog.exceptionLog("seek Exception: ", e);
                            }
                            break;

                        case MediaConstants.RadioHmiRequest.TUNE_SCAN:
                            try {
                                Bundle bundle = (Bundle) msg.obj;
                                if (bundle != null) {
                                    int direction = bundle.getInt("BUNDLE_EXTRA_DIRECTION");
                                    int mode = bundle.getInt("BUNDLE_EXTRA_MODE");
                                    boolean isDirectTune = bundle.getBoolean("BUNDLE_EXTRA_IS_DIRECT_TUNE");
                                    mRadioServiceInterface.tuneScan(direction, mode, isDirectTune);
                                }
                            } catch (RemoteException e) {
                                TraceLog.exceptionLog("tuneScan exception: ", e);
                            }
                            break;
                        case MediaConstants.RadioHmiRequest.STEP:
                            try {
                                Bundle bundle = (Bundle) msg.obj;
                                if (bundle != null) {
                                    int direction = bundle.getInt("BUNDLE_EXTRA_DIRECTION");
                                    int mode = bundle.getInt("BUNDLE_EXTRA_MODE");
                                    int startFrequencyKhz = bundle.getInt("BUNDLE_EXTRA_START_FREQ");
                                    int stepSize = bundle.getInt("BUNDLE_EXTRA_STEP_SIZE");
                                    mRadioServiceInterface.step(direction, mode, startFrequencyKhz, stepSize);
                                }
                            } catch (RemoteException e) {
                                TraceLog.exceptionLog(LOG_CONST_STEP_EXCEPTION, e);
                            }
                            break;
                        case MediaConstants.RadioHmiRequest.TUNE_FREQUENCY:
                            try {
                                mRadioServiceInterface.tuneFrequency(msg.arg1, msg.arg2);
                            } catch (RemoteException e) {
                                TraceLog.exceptionLog("tuneFrequency Exception: ", e);
                            }
                            break;
                        case MediaConstants.RadioHmiRequest.REQUEST_SCAN_STATION_LIST:
                            try {
                                int sortMode = (int) msg.obj;
                                int statusRequest = mRadioServiceInterface.requestScanStationList(sortMode);
                                TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "status: "
                                        + statusRequest);
                            } catch (RemoteException e) {
                                TraceLog.exceptionLog("requestScanStationList Exception: ", e);
                            }
                            break;
                        case MediaConstants.RadioHmiRequest.CHANGE_RADIO_MUTE:
                            try {
                                mRadioServiceInterface.changeRadioMute((int) msg.obj);
                            } catch (RemoteException e) {
                                TraceLog.exceptionLog("changeRadioMute Exception: ", e);
                            }
                            break;
                        case MediaConstants.RadioHmiRequest.PLAY_CONF_TUNE:
                            try {
                                mRadioServiceInterface.playConfirmationTone((int) msg.obj);
                            } catch (RemoteException e) {
                                TraceLog.exceptionLog(LOG_CONST_CONFIRMATION_TONE_EXCEPTION, e);
                            }
                            break;
                        case MediaConstants.RadioHmiRequest.REQUEST_GET_STATION_LIST:
                            try {
                                Bundle bundle = (Bundle) msg.obj;
                                if (bundle != null) {
                                    int band = bundle.getInt("BUNDLE_EXTRA_BAND");
                                    int index = bundle.getInt("BUNDLE_EXTRA_INDEX");
                                    int size = bundle.getInt("BUNDLE_EXTRA_SIZE");
                                    int sortMode = bundle.getInt("BUNDLE_EXTRA_SORT_MODE");
                                    mRadioServiceInterface.requestGetStationList(band, index, size, sortMode);
                                }
                            } catch (RemoteException e) {
                                TraceLog.exceptionLog(LOG_CONST_CONFIRMATION_TONE_EXCEPTION, e);
                            }
                            break;
                        case MediaConstants.RadioHmiRequest.SKIP_STATION:
                            try {
                                Bundle bundle = (Bundle) msg.obj;
                                if (bundle != null) {
                                    int direction = bundle.getInt("BUNDLE_EXTRA_DIRECTION");
                                    int startPosition = bundle.getInt("BUNDLE_EXTRA_POSITION");
                                    int skipSize = bundle.getInt("BUNDLE_EXTRA_SIZE");
                                    mRadioServiceInterface.skipStation(direction, startPosition, skipSize);
                                }
                            } catch (RemoteException e) {
                                TraceLog.exceptionLog(LOG_CONST_CONFIRMATION_TONE_EXCEPTION, e);
                            }
                            break;
                        default:
                            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid RadioHmiRequest");
                            break;
                    }
                }
                TraceLog.exitLog();
            }
        };
    }

    /**
     * @brief     This method is called to play confirmation tone.
     * @param     toneType : Type of tone to be played.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.PLAY_CONF_TUNE, toneType);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to request the station list.
     * @param  band : Band name.
     * @param  index : Start index of the list item
     * @param  size : Total list item count required
     * @param  sortMode : Sort mode of station list
     */
    public void requestGetStationList(int band, int index, int size, int sortMode) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt("BUNDLE_EXTRA_BAND", band);
        bundle.putInt("BUNDLE_EXTRA_INDEX", index);
        bundle.putInt("BUNDLE_EXTRA_SIZE", size);
        bundle.putInt("BUNDLE_EXTRA_SORT_MODE", sortMode);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.REQUEST_GET_STATION_LIST, bundle);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method to filter station list.
     * @param  band : Band name.
     * @return int  : Response value.
     */
    public int clearFilteredStationList(int band) {
        TraceLog.entryLog();
        int response = RadioConstants.ONE_VALUE;
        try {
            if (mRadioServiceInterface != null) {
                response = mRadioServiceInterface.clearFilteredStationList(band);
                TraceLog.log(Log.INFO, TAG, "List Size : " + response);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_CONFIRMATION_TONE_EXCEPTION, e);
        }
        TraceLog.exitLog();
        return response;
    }

    /**
     * @brief     Method to get current radio waveband type.
     * @return    int : Radio waveband type.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int getCurrentBand() {
        TraceLog.entryLog();
        int currentBand = DEFAULT_INT_VALUE_ZERO;
        try {
            if (mRadioServiceInterface != null) {
                currentBand = mRadioServiceInterface.getCurrentBand();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentBand Exception: ", e);
        }
        TraceLog.exitLog();
        return currentBand;
    }


    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    public int cancelSeek() {
        TraceLog.entryLog();
        int cancelSeek = -1;
        try {
            if (mRadioServiceInterface != null) {
                cancelSeek = mRadioServiceInterface.cancelSeek();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("cancelSeek Exception: ", e);
        }
        TraceLog.exitLog();

        return cancelSeek;
    }


    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *         seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    public int stopSeek() {
        TraceLog.entryLog();
        int stopSeek = -1;
        try {
            if (mRadioServiceInterface != null) {
                stopSeek = mRadioServiceInterface.stopSeek();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("stopSeek Exception: ", e);
        }
        TraceLog.exitLog();

        return stopSeek;
    }

    /**
     * @brief  Method to check whether radio service is bound to Hmi.
     * @return boolean : Service bound status.
     */
    public boolean isRadioServiceBound() {
        TraceLog.entryLog();
        boolean status;
        if (mRadioServiceInterface != null) {
            status = true;
        } else {
            status = false;
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used for getting the seek progress status.
     * @return boolean: Status of seek progress.
     */
    public boolean getSeekProgressStatus() {
        TraceLog.entryLog();
        boolean seekProgressStatus = false;
        try {
            if (mRadioServiceInterface != null) {
                seekProgressStatus = mRadioServiceInterface.getSeekProgressStatus();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
        TraceLog.exitLog();

        return seekProgressStatus;
    }

    /**
     * @brief  Method used for getting the fast seek progress status.
     * @return boolean: Status of fast seek progress.
     */
    public boolean getFastSeekProgressStatus() {
        TraceLog.entryLog();
        boolean seekProgressStatus = false;
        try {
            if (mRadioServiceInterface != null) {
                seekProgressStatus = mRadioServiceInterface.getFastSeekProgressStatus();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
        TraceLog.exitLog();

        return seekProgressStatus;
    }

    /**
     * @brief Method to set highlight index.
     * @param index : int
     */
    public void setPresetHighlightIndex(int index) {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null && mRadioHmiData != null) {
                mRadioServiceInterface.setPresetHighlightIndex(index);
                mRadioHmiData.setHighlightedIndex(index);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Set all preset highlight index Exception ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Preset Count.
     * @param mCount : Preset Count
     */
    public void savePresetCount(int mCount) {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.savePresetCount(mCount);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Set preset count ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get preset highlight index.
     * @return presetHighlightIndex: int
     */
    public int getPresetHighlightIndex() {
        TraceLog.entryLog();
        int presetHighlightIndex = -1;
        try {
            if (mRadioServiceInterface != null) {
                presetHighlightIndex = mRadioServiceInterface.getPresetHighlightIndex();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("preset highlight index Exception", e);
        }
        TraceLog.exitLog();
        return presetHighlightIndex;
    }

    /**
     * @brief  This method is called to get AM setting information.
     * @return AmSettingInfo : returns AM setting information.
     */
    public AmSettingInfo getAmSettingInfo() {
        TraceLog.entryLog();
        AmSettingInfo amSettingInfo = null;
        try {
            if (mRadioServiceInterface != null) {
                amSettingInfo = mRadioServiceInterface.getAmSettingInfo();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getAmSettingInfo Exception: ", e);
        }
        TraceLog.exitLog();
        return amSettingInfo;
    }

    /**
     * @brief  This method is called to get FM setting information.
     * @return FmSettingInfo : returns FM setting information.
     */
    public FmSettingInfo getFmSettingInfo() {
        TraceLog.entryLog();
        FmSettingInfo fmSettingInfo = null;
        try {
            if (mRadioServiceInterface != null) {
                fmSettingInfo = mRadioServiceInterface.getFmSettingInfo();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getFmSettingInfo Exception: ", e);
        }
        TraceLog.exitLog();
        return fmSettingInfo;
    }

    /**
     * @brief  Method used for get Genre List.
     * @param  band     : Band Id.
     * @return List     : Genre list.
     */
    public List<PtyInfo> getGenreList(int band) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "band" + band);
        List<PtyInfo> ptyInfoList = new ArrayList<>();
        try {
            if (mRadioServiceInterface != null) {
                ptyInfoList = mRadioServiceInterface.getGenreList(band);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("getGenreList Exception:  ", exception);
        }
        TraceLog.log(Log.INFO, TAG, "ptyInfoList" + ptyInfoList.size());
        mLogUtility.info(DabHmiLogIds.DAB_GET_GENRE_LIST, band, ptyInfoList.toString());
        TraceLog.exitLog();
        return ptyInfoList;
    }

    /**
     * @brief  Method used for get Ensemble List.
     * @return List     : Ensemble list.
     */
    public List<EnsembleInfo> getEnsembleList() {
        TraceLog.entryLog();
        List<EnsembleInfo> ensembleInfoList = new ArrayList<>();
        try {
            if (mRadioServiceInterface != null) {
                ensembleInfoList = mRadioServiceInterface.getEnsembleList();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("getEnsembleList Exception:  ", exception);
        }
        TraceLog.log(Log.INFO, TAG, "ensembleInfoList" + ensembleInfoList.size());
        mLogUtility.info(DabHmiLogIds.DAB_GET_ENSEMBLE_LIST, ensembleInfoList.toString());
        TraceLog.exitLog();
        return ensembleInfoList;
    }

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble.
     * @return Int         : Response value.
     */
    public int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG,
                "band:" + band + "UserClickedListSize:" + ensembles.size());
        int value = CONST_ZERO_VALUE;
        try {
            if (mRadioServiceInterface != null) {
                value = mRadioServiceInterface.setFilteredStationListByEnsemble(band, ensembles);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("setFilteredStationListByEnsemble Exception:  ", exception);
        }
        mLogUtility.info(DabHmiLogIds.DAB_GET_FILTRED_STATION_LIST, band, ensembles.toString());
        TraceLog.log(Log.INFO, TAG, "value" + value);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    public int setFilteredStationListByPty(int band, List<PtyInfo> ptyList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "band " + band + "ptyList " + ptyList.size());
        int value = CONST_ZERO_VALUE;
        try {
            if (mRadioServiceInterface != null) {
                value = mRadioServiceInterface.setFilteredStationListByPty(band, ptyList);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("setFilteredStationListByPty Exception:  ", exception);
        }
        TraceLog.log(Log.INFO, TAG, "value" + value);
        mLogUtility.info(DabHmiLogIds.DAB_GET_FILTRED_GENRE_LIST_PTY, band, ptyList.toString());
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief  Method used for skip next/previous station.
     * @param  direction     : Direction to which the seek wil be performed either next or previous
     * @param  startPosition : Position of current playings station
     * @param  skipSize      : Value of rotary for next/previous directions
     * @return int           : Skip station status.
     */
    public int skipStation(int direction, int startPosition, int skipSize) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt("BUNDLE_EXTRA_DIRECTION", direction);
        bundle.putInt("BUNDLE_EXTRA_POSITION", startPosition);
        bundle.putInt("BUNDLE_EXTRA_SIZE", skipSize);
        Message msg = mAsyncTaskHandler.obtainMessage(
                MediaConstants.RadioHmiRequest.SKIP_STATION, bundle);
        mAsyncTaskHandler.sendMessage(msg);
        TraceLog.exitLog();
        return RadioConstants.ZERO_VALUE;
    }

    /**
     * @brief     This method used for cancel the current announcement.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void cancelCurrentAnnouncement() {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "ANNOUNCEMENT:cancelCurrentAnnouncement");
                mLogUtility.info(DabHmiLogIds.DAB_CANCEL_CURRENT_ANNOUNCEMENT, "cancelCurrentAnnouncement");
                mRadioServiceInterface.cancelCurrentAnnouncement();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("cancelCurrentAnnouncement Exception:  ", exception);
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_SRV_CANCEL_REMOTE_EXCEPTION,
                    exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief     This method used for cancel the selected announcement.
     * @param     stationId : selected station id.
     * @param     type : announcement type.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void cancelAnnouncement(StationIdInfo stationId, int type) {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "ANNOUNCEMENT:cancelAnnouncement");
                mLogUtility.info(DabHmiLogIds.DAB_CANCEL_ANNOUNCEMENT, "cancelAnnouncement");
                mRadioServiceInterface.cancelAnnouncement(stationId, type);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("cancelAnnouncement Exception:  ", exception);
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_SRV_CANCEL_ANNOUNCEMENT_REMOTE_EXCEPTION,
                    "cancelAnnouncement Exception: ", exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief     This method used for disable the current announcement.
     * @param     type : announcement type.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public void disableAnnouncement(int type) {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "ANNOUNCEMENT:disableAnnouncement");
                mLogUtility.info(DabHmiLogIds.DAB_DISABLE_ANNOUNCEMENT, "cancelCurrentAnnouncement");
                mRadioServiceInterface.disableAnnouncement(type);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("disableAnnouncement Exception:  ", exception);
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_SRV_DISABLE_ANNOUNCEMENT_REMOTE_EXCEPTION,
                    "disableAnnouncement Exception: ", exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /** @brief  Method used for getting the fm2 presence.
     * @return int: Returns the presence of fm2.
     */
    public int getFm2Presence() {
        TraceLog.entryLog();
        int fm2Presence = RadioConstants.fm2Proxy.FM2_PROXY_ABSENT;
        try {
            if (mRadioServiceInterface != null) {
                fm2Presence = mRadioServiceInterface.getFm2Presence();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getFm2Presence Exception: ", e);
        }
        TraceLog.exitLog();
        return fm2Presence;
    }

    /**
     * @brief Method used for getting the AlbumArt.
     * @param  albumArtId : AlbumArt id.
     */
    public void requestAlbumArt(int albumArtId) {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "RadioHmiServiceInterface requestAlbumArt");
                mRadioServiceInterface.requestAlbumArt(albumArtId);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getFm2Presence Exception: ", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        int marketType = RadioConstants.MarketType.MARKET_TYPE_LATAM;
        try {
            if (mRadioServiceInterface != null) {
                marketType = mRadioServiceInterface.getMarketArea();
                TraceLog.log(Log.INFO, TAG, "Market type is : " + marketType);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_STEP_EXCEPTION, e);
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_SRV_INTERFACE_MARKET_AREA_EXCEP, LOG_CONST_REMOTE_EXCEPTION);
        }
        TraceLog.exitLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_HMI_SRV_INTERFACE_MARKET_TYPE, marketType);
        return marketType;
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    public int getMarketType() {
        TraceLog.entryLog();
        int marketType = RadioConstants.MarketType.MARKET_TYPE_LATAM;
        try {
            if (mRadioServiceInterface != null) {
                marketType = mRadioServiceInterface.getMarketType();
                TraceLog.log(Log.INFO, TAG, "getMarketType : " + marketType);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_STEP_EXCEPTION, e);
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_SRV_INTERFACE_MARKET_AREA_EXCEP, LOG_CONST_REMOTE_EXCEPTION);
        }
        TraceLog.exitLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_HMI_SRV_INTERFACE_MARKET_TYPE, marketType);
        return marketType;
    }

    /**
     * @brief  Method used for getting call active status
     * @return int: Returns the call status.
     */
    public boolean getCallActiveStatus() {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (mRadioServiceInterface != null) {
                status = mRadioServiceInterface.getCallActiveStatus();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_STEP_EXCEPTION, e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used for getting announcement active status
     * @return int: Returns the announcement status.
     */
    public boolean getAnnouncementActiveStatus() {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (mRadioServiceInterface != null) {
                status = mRadioServiceInterface.getAnnouncementActiveStatus();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_STEP_EXCEPTION, e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used for playing the announcement audio.
     * @param stationInfo : station info
     * @param type : station type.
     */
    public void playAnnouncement(StationInfo stationInfo, int type) {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.changeRadioMute(Constants.MuteState.OFF);
                mRadioServiceInterface.tuneAnnouncement(stationInfo.getId(), type);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_STEP_EXCEPTION, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting current mute status
     * @return int : mute state
     */
    public int getMuteCurrentMuteState() {
        TraceLog.entryLog();
        int state = -1;
        try {
            if (mRadioServiceInterface != null) {
                state = mRadioServiceInterface.getCurrentMuteStatus();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_STEP_EXCEPTION, e);
        }
        TraceLog.exitLog();
        return state;
    }

    /**
     * @brief  Method to find the call status whether active or not.
     * @return EPhoneCallState : status of call.
     */
    public int getPhoneCallActiveState() {
        TraceLog.entryLog();
        int callStatus = RadioConstants.CallState.INVALID_CALL_STATE;
        try {
            if (mRadioServiceInterface != null) {
                callStatus = mRadioServiceInterface.getPhoneCallActiveState();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getPhoneCallActiveState Exception: ", e);
        }
        TraceLog.exitLog();
        return callStatus;
    }

    /**
     * @brief  Method to get true for find the lowest preset index.
     * @return boolean : preset item pressed status.
     */
    public boolean getFindLowestHighlightIndexStatus() {
        TraceLog.entryLog();
        boolean findLowestIndexStatus = false;
        try {
            if (mRadioServiceInterface != null) {
                findLowestIndexStatus = mRadioServiceInterface.getFindLowestHighlightIndexStatus();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
        TraceLog.exitLog();
        return findLowestIndexStatus;
    }

    /**
     * @brief Method to set true for find the band change status.
     * @param bandChange : band change status.
     */
    public void setBandChangeStatus(boolean bandChange) {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.setBandChangeStatus(bandChange);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find the band change status.
     * @return boolean : band change status.
     */
    public boolean getBandChangeStatus() {
        TraceLog.entryLog();
        boolean bandChangeStatus = false;
        try {
            if (mRadioServiceInterface != null) {
                bandChangeStatus = mRadioServiceInterface.getBandChangeStatus();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
        TraceLog.exitLog();

        return bandChangeStatus;
    }

    /**
     * @brief  Method to get true for find the lowest preset index.
     * @param  status : preset item pressed status.
     */
    public void setFindLowestHighlightIndexStatus(boolean status) {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.setFindLowestHighlightIndexStatus(status);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to get the announcement type.
     * @return List: Returns the list of announcement types.
     */
    public List<AnnouncementSettingInfo> getAnnouncementType() {
        TraceLog.entryLog();
        List<AnnouncementSettingInfo> announcementSettingInfoList = new ArrayList<>();
        if (mRadioServiceInterface != null) {
            try {
                announcementSettingInfoList = mRadioServiceInterface.getAnnouncementType();
            } catch (RemoteException e) {
                TraceLog.exceptionLog(LOG_CONST_REMOTE_EXCEPTION, e);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
        }
        TraceLog.log(Log.INFO, TAG, "getAnnouncementType : " + announcementSettingInfoList.size());
        mLogUtility.info(DabHmiLogIds.DAB_GET_ANNOUNCMENT, announcementSettingInfoList.size(),
                announcementSettingInfoList.toString());
        TraceLog.exitLog();
        return announcementSettingInfoList;
    }

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    public int getAfStatus() {
        TraceLog.entryLog();
        int status = RadioConstants.DEFAULT_INT;
        if (mRadioServiceInterface != null) {
            try {
                status = mRadioServiceInterface.getAf();
            } catch (RemoteException e) {
                TraceLog.exceptionLog(LOG_CONST_REMOTE_EXCEPTION, e);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
        }
        TraceLog.log(Log.INFO, TAG, "getAfStatus : " + status);
        mLogUtility.info(DabHmiLogIds.DAB_GET_AF, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is to set alternative frequency type
     * @param afStatus : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    public int setAfType(int afStatus) {
        TraceLog.entryLog();
        int status = RadioConstants.DEFAULT_INT;
        if (mRadioServiceInterface != null) {
            try {
                status = mRadioServiceInterface.setAf(afStatus);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(LOG_CONST_REMOTE_EXCEPTION, e);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
        }
        mLogUtility.info(DabHmiLogIds.DAB_SET_AF, afStatus);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used to get current dab station index
     * @return int: Returns the current postion of station in DAB all station list
     */
    public int getDabCurrentStationPosition() {
        int currentPosition = RadioConstants.DEFAULT_INT;
        if (mRadioServiceInterface != null) {
            try {
                currentPosition = mRadioServiceInterface.getDabCurrentStationPosition();
            } catch (RemoteException e) {
                TraceLog.exceptionLog(LOG_CONST_REMOTE_EXCEPTION, e);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
        }
        TraceLog.exitLog();
        return currentPosition;
    }

    /**
     * @brief  Method used to set service following type.
     * @param  serviceFollowingType : Integer value representing the service link type (ON/OFF).
     * @return int: Returns the service link type.
     */
    public int setServiceFollowing(int serviceFollowingType) {
        TraceLog.entryLog();
        int status = RadioConstants.DEFAULT_INT;
        if (mRadioServiceInterface != null) {
            try {
                status = mRadioServiceInterface.setServiceFollowing(serviceFollowingType);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(LOG_CONST_REMOTE_EXCEPTION, e);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
        }
        mLogUtility.info(DabHmiLogIds.DAB_SET_SERV_FLOWING, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used to get the service link type.
     * @return int: Returns the service link type(ON/OFF).
     */
    public int getServiceFollowing() {
        TraceLog.entryLog();
        int status = RadioConstants.DEFAULT_INT;
        if (mRadioServiceInterface != null) {
            try {
                status = mRadioServiceInterface.getServiceFollowing();
            } catch (RemoteException e) {
                TraceLog.exceptionLog(LOG_CONST_REMOTE_EXCEPTION, e);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
        }
        mLogUtility.info(DabHmiLogIds.DAB_GET_SERV_FLOWING, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used to set announcement type.
     * @param  announcementSettingInfoList  : List of announcement setting info.
     * @return int: Returns the integer value representing the announcement type.
     */
    public int setAnnouncementType(List<AnnouncementSettingInfo> announcementSettingInfoList) {
        TraceLog.entryLog();
        int status = RadioConstants.DEFAULT_INT;
        if (mRadioServiceInterface != null) {
            try {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG,
                        "announcementSettingInfoList size :" + announcementSettingInfoList.size());
                status = mRadioServiceInterface.setAnnouncementType(announcementSettingInfoList);
            } catch (RemoteException e) {
                TraceLog.exceptionLog(LOG_CONST_REMOTE_EXCEPTION, e);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
        }
        mLogUtility.info(DabHmiLogIds.DAB_SET_ANNOUNCMENT, status,
                announcementSettingInfoList.toString());
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used for getting the region configuration type.
     * @return int: Returns the current region configured.
     */
    public int getRegion() {
        TraceLog.entryLog();
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        try {
            if (mRadioServiceInterface != null) {
                status = mRadioServiceInterface.getRegion();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(LOG_CONST_STEP_EXCEPTION, exception);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method called when refresh button pressed
     */
    public void onRefreshButtonPressed() {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.onRefreshButtonPressed();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog(LOG_CONST_REMOTE_EXCEPTION, exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the tuned preset station name.
     * @return String : Returns station name of tuned preset.
     */
    public String getTunedPresetStationName() {
        TraceLog.entryLog();
        String tunedPresetStationName = null;
        try {
            if (mRadioServiceInterface != null) {
                tunedPresetStationName = mRadioServiceInterface.getTunedPresetStationName();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("RemoteException : ", exception);
        }
        mLogUtility.info(DabHmiLogIds.RADIO_HMI_SERVICE_TUNED_PRESET_NAME,
                tunedPresetStationName);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "getTunedPresetStationName" + tunedPresetStationName);
        TraceLog.exitLog();
        return tunedPresetStationName;
    }

    /**
     * @brief Method to get the tuned preset station short name.
     * @return String : Returns station name of tuned preset.
     */
    public String getTunedPresetStationShortName() {
        TraceLog.entryLog();
        String tunedPresetStationShortName = null;
        try {
            if (mRadioServiceInterface != null) {
                tunedPresetStationShortName = mRadioServiceInterface.getTunedPresetStationShortName();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("RemoteException : ", exception);
        }
        mLogUtility.info(DabHmiLogIds.RADIO_HMI_SERVICE_TUNED_PRESET_SHORT_NAME,
                tunedPresetStationShortName);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "getTunedPresetStationShortName" + tunedPresetStationShortName);
        TraceLog.exitLog();
        return tunedPresetStationShortName;
    }

    /**
     * @brief Method to get the country code.
     * @return String : Returns country code.
     */
    public int getCountryCode() {
        TraceLog.entryLog();
        int countryCode = RadioConstants.INVALID_VALUE;
        try {
            if (mRadioServiceInterface != null) {
                countryCode = mRadioServiceInterface.getCountryCode();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("RemoteException : ", exception);
        }
        mLogUtility.info(DabHmiLogIds.RADIO_HMI_SERVICE_GET_COUNTRY_CODE, countryCode);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "getCountryCode" + countryCode);
        TraceLog.exitLog();
        return countryCode;
    }

    /**
     * @brief  Method used for getting the radio personal account status.
     * @return boolean: Returns the radio personal account status.
     */
    public boolean getRadioPersonalAccountStatus() {
        TraceLog.entryLog();
        boolean personalAccountStatus = false;
        try {
            if (mRadioServiceInterface != null) {
                personalAccountStatus = mRadioServiceInterface.getRadioPersonalAccountStatus();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getRadioPersonalAccountStatus Exception: ", e);
        }
        TraceLog.exitLog();
        return personalAccountStatus;
    }

    /**
     * @brief  Method to get alternative stations for the current broadcasting station
     * @return MetaInfo: Returns the alternative metaInfo for the current broadcasting station.
     */
    public MetaInfo getLinkMetadataInfo() {
        TraceLog.entryLog();
        MetaInfo metaInfo = null;
        try {
            if (mRadioServiceInterface != null) {
                metaInfo = mRadioServiceInterface.getLinkMetadataInfo();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getLinkMetadataInfo Exception: ", e);
        }
        TraceLog.exitLog();
        return metaInfo;
    }

    /**
     * @brief Method to set true if hard key is pressed.
     * @param isHardKeyPressed : Boolean to set true if hard key is pressed.
     */
    public void setHardKeyPressStatus(boolean isHardKeyPressed) {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.setHardKeyPressStatus(isHardKeyPressed);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get status of hard key press. Used to not set lowest index as true
     *        when hard key pressed.
     * @return boolean: Returns true if hard key is pressed.
     */
    public boolean getHardKeyPressStatus() {
        TraceLog.entryLog();
        boolean isHardKeyPressStatus = false;
        try {
            if (mRadioServiceInterface != null) {
                isHardKeyPressStatus = mRadioServiceInterface.getHardKeyPressStatus();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
        TraceLog.exitLog();
        return isHardKeyPressStatus;
    }

    /**
     * @brief This method is called to get the current station EPG info
     * @return List : EPG info
     */
    public List<EpgInfo> getCurrentStationEpgList() {
        TraceLog.entryLog();
        List<EpgInfo> epgList = new ArrayList<>();
        try {
            if (mRadioServiceInterface != null) {
                epgList = mRadioServiceInterface.getCurrentStationEpgList();
                mLogUtility.info(DabHmiLogIds.DAB_HMI_RADIO_HMI_SRV_EPG_LIST,
                        epgList.size());
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getCurrentStationEpgList Exception: ", e);
        }
        TraceLog.exitLog();
        return epgList;
    }

    /**
     * @brief This method is called to get the current time format from VF.
     * @return int : current time format.
     */
    public int getCurrentTimeFormat() {
        TraceLog.entryLog();
        int timeFormat = MediaConstants.TimeFormat.TIME_FORMAT_12;
        try {
            if (mRadioServiceInterface != null) {
                timeFormat = mRadioServiceInterface.getCurrentTimeFormat();
                mLogUtility.info(DabHmiLogIds.RADIO_HSM_CURRENT_TIME_FORMAT, timeFormat);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mRadioServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("timeFormat Exception: ", e);
        }
        TraceLog.exitLog();
        return timeFormat;
    }

    /**
     * @brief This method is used to set the source type.
     * @param type : Next switched source type.
     */
    public void setNextSourceType(int type) {
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.setNextSource(type);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
    }

    /**
     * @brief  This method is used to get the next source type.
     * @return int : Next source type.
     */
    public int getNextSourceType() {
        TraceLog.entryLog();
        int sourceType = MediaConstants.CONST_ZERO;
        try {
            if (mRadioServiceInterface != null) {
                sourceType = mRadioServiceInterface.getNextSource();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
        TraceLog.exitLog();
        return sourceType;
    }

    /**
     * @brief Method to set preset pressed button status
     * @param status : preset button press status.
     */
    public void setPresetButtonPressStatus(boolean status) {
        TraceLog.entryLog();
        try {
            if (mRadioServiceInterface != null) {
                mRadioServiceInterface.setPresetButtonPressStatus(status);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get preset pressed button status.
     * @return boolean: Returns preset button press status.
     */
    public boolean getPresetButtonPressStatus() {
        TraceLog.entryLog();
        boolean status = false;
        try {
            if (mRadioServiceInterface != null) {
                status = mRadioServiceInterface.getPresetButtonPressStatus();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(LOG_CONST_SEEK_PROGRESS_EXCEPTION, e);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to get the active button action.
     * @return int : Returns the active button action value.
     */
    public int getActiveButtonAction() {
        TraceLog.entryLog();
        int activeButtonAction = MediaConstants.INVALID_POSITION;
        try {
            if (mRadioServiceInterface != null) {
                activeButtonAction = mRadioServiceInterface.getActiveButtonAction();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        MediaConstants.RADIO_TAG, ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getActiveButtonAction Exception:", e);
        }
        TraceLog.exitLog();
        return activeButtonAction;
    }

    /**
     * @brief   Method to get the SlideShow display type getting
     * @return  int Returns the Slide Show state
     */
    public int getDisplayImageType() {
        TraceLog.entryLog();
        int type = RadioConstants.DEFAULT_INT;
        if (mRadioServiceInterface != null) {
            try {
                type = mRadioServiceInterface.getDisplayImageType();
            } catch (RemoteException e) {
                TraceLog.exceptionLog(LOG_CONST_REMOTE_EXCEPTION, e);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE);
        }
        TraceLog.log(Log.INFO, TAG, "getDisplayImageType : " + type);
        mLogUtility.info(DabHmiLogIds.DAB_SLIDE_SHOW_DISPLAY_STATUS, type);
        TraceLog.exitLog();
        return type;
    }

}
