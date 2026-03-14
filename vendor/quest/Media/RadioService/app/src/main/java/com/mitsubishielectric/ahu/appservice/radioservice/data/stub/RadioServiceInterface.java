/**
 * @file      RadioServiceInterface.java
 * @brief     This is the stub implementation for  IRadioServiceInterface.Media HMI calls the
 *            RadioService interface through this class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.IpcRadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioAnnouncementCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioConnectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioDeviceInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioHardwareInspectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioImageInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioMediaCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceDiagCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.VenderInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Stub implementation class for IRadioServiceInterface.aidl.
 *        Media HMI calls the Radio Service API through this class.
 */
public class RadioServiceInterface extends IRadioServiceInterface.Stub {

    /**
     * Constant to keep for logging preset index.
     */
    private static final String LOG_PRESET_INDEX = "presetIndex: ";

    /**
     * Constant to keep for direction.
     */
    private static final String LOG_DIRECTION = " direction: ";

    /**
     * Constant to keep for direction.
     */
    private static final String LOG_MODE = " mode: ";

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private final RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager
     */
    private final ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief This is the default constructor for RadioServiceInterface.
     */
    public RadioServiceInterface() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mRadioServiceManager = RadioServiceManager.getRadioServiceManagerInstance();
        mExternalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
    }

    /**
     * @brief  This method is called to register the callback listener.
     * @param  keyCallback : instance of IExternalInputKeyCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void addExternalInputKeyCallback(IExternalInputKeyCallback keyCallback)
            throws RemoteException {
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "keyCallback: " + keyCallback);
        mExternalInputKeyServiceManager.registerAsyncExternalInputKeyCallBack(keyCallback);
    }

    /**
     * @brief  This method is called to register the callback listener.
     * @param  keyCallback : instance of IExternalInputKeyCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void removeExternalInputKeyCallback(IExternalInputKeyCallback keyCallback)
            throws RemoteException {
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "keyCallback: " + keyCallback);
        mExternalInputKeyServiceManager.unregisterAsyncExternalInputKeyCallBack(keyCallback);
    }

    /**
     * @brief  This method is called to register the callback listener.
     * @param  radioCallback : instance of IRadioServiceCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void addTunerCallback(IRadioServiceCallback radioCallback) throws RemoteException {
        mRadioServiceManager.registerAsyncCallBack(radioCallback);
    }

    /**
     * @brief  This method is called to unregister the callback listener.
     * @param  radioCallback : instance of IRadioServiceCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void removeTunerCallback(IRadioServiceCallback radioCallback) throws RemoteException {
        mRadioServiceManager.unregisterAsyncCallBack(radioCallback);
    }

    /**
     * @brief  This method is called to register the announcement listener.
     * @param  announcementCallback : instance of IRadioAnnouncementCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void addRadioAnnouncementCallback(IRadioAnnouncementCallback announcementCallback) throws RemoteException {
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "announcementCallback: " + announcementCallback);
        mRadioServiceManager.registerAsyncAnnouncementCallBack(announcementCallback);
    }

    /**
     * @brief  This method is called to unregister the announcement listener.
     * @param  announcementCallback : instance of IRadioAnnouncementCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void removeRadioAnnouncementCallback(IRadioAnnouncementCallback announcementCallback)
            throws RemoteException {
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "announcementCallback: " + announcementCallback);
        mRadioServiceManager.unregisterAsyncAnnouncementCallBack(announcementCallback);
    }

    /**
     * @brief  This method is called to cancel the station seek.When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancel seek status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int cancelSeek() throws RemoteException {
        return mRadioServiceManager.cancelSeek();
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *         seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the cancel seek status.
     */
    @Override
    public int stopSeek() throws RemoteException {
        return mRadioServiceManager.stopSeek();
    }

    /**
     * @brief  This method is called to cancel the station fast seek.
     *         When this method is called fast seek will be cancelled and
     *         the station at the start of the fast seek will be tuned.
     * @return int : returns the cancel scan status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int cancelTuneScan() throws RemoteException {
        return mRadioServiceManager.cancelTuneScan();
    }

    /**
     * @brief  This method is called to stop the station fast seek. When this method is called
     *         fast seek will be stopped and the last detected station will be tuned.
     * @return int : returns the stop scan status.
     */
    @Override
    public int stopTuneScan() throws RemoteException {
        return mRadioServiceManager.stopTuneScan();
    }

    /**
     * @brief  This method is called for switching the radio band.
     * @param  band : radio band mode need to switch.
     * @paran  reason: reason for source change.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void changeWaveBand(int band, int reason) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_CHANGE_WAVE_BAND, band);
        mRadioServiceManager.changeWaveBand(band, reason);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the current radio band.
     * @return int : return the current band.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int getCurrentBand() throws RemoteException {
        return mRadioServiceManager.getCurrentBand();
    }

    /**
     * @brief  This method is called for getting the current station details.
     * @return StationInfo : return the current station info.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public StationInfo getCurrentStationInfo() throws RemoteException {
        return mRadioServiceManager.getCurrentStationInfo();
    }

    /**
     * @brief  This method is called for getting the current metadata details.
     * @return MetaInfo : return the current metadata.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public MetaInfo getCurrentMetaData() throws RemoteException {
        return mRadioServiceManager.getCurrentMetaData();
    }

    /**
     * @brief  This method is called to tune a frequency.
     * @param  band      : radio band name.
     * @param  frequency : frequency to which the station to be tuned.
     * @return int : returns the tune call status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int tuneFrequency(int band, int frequency)
            throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_TUNE_FREQ_PARAMS,
                new Integer[]{band, frequency});
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + " frequency: " + frequency);
        return mRadioServiceManager.tuneFrequency(band, frequency);
    }

    /**
     * @brief  This method is called to tune to a preset.
     * @param  presetIndex   : preset index.
     * @param  stationIdInfo : Object of StationIdInfo.
     * @return int : returns the tune call status..
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int tunePreset(int presetIndex, StationIdInfo stationIdInfo) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_TUNE_PRESET_INDEX, presetIndex);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, LOG_PRESET_INDEX + presetIndex);
        if (RadioCommonInfo.getInstance().getSeekProgress()) {
            RadioBandManager.getInstance().cancelSeek();
        } else if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
            RadioBandManager.getInstance().cancelTuneScan();
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "else no seek progress");
        }
        return mRadioServiceManager.tunePreset(presetIndex, stationIdInfo);
    }

    /**
     * @brief  This method is called to tune to a station.
     * @param  stationIdInfo : Instance of StationIdInfo for tuning.
     * @return int : Returns the tuneService call status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int tuneService(StationIdInfo stationIdInfo) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_TUNE_SERVICE,
                stationIdInfo.getBand());
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "StationIdInfo: " + stationIdInfo);
        return mRadioServiceManager.tuneService(stationIdInfo);

    }

    /**
     * @brief  This method is called to fast seek through the band frequency range.
     * @param  direction : direction to which the seek wil be performed either next or previous.
     * @param  mode      : scan mode either through frequency or PI.
     * @param  isDirectTune : Identify whether tune scan from direct tune or not.
     * @return int : returns the scan call status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int tuneScan(int direction, int mode, boolean isDirectTune) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_TUNE_SCAN_PARAMS,
                new Integer[]{direction, mode});
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, LOG_DIRECTION + direction
                + LOG_MODE + mode);
        return mRadioServiceManager.tuneScan(direction, mode, isDirectTune);
    }

    /**
     * @brief  This method is called to seek the next/prev available stations.
     * @param  direction : direction to which the seek wil be performed either next or previous.
     * @param  mode      : seek mode either through frequency  or PI.
     * @return int : returns the seek call status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int seek(int direction, int mode) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_SEEK,
                new Integer[]{direction, mode});
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, LOG_DIRECTION + direction + LOG_MODE + mode);
        return mRadioServiceManager.seek(direction, mode);
    }

    /**
     * @brief  This method is called to step through the stations irrespective of the station
     *         can be played or no reception.
     * @param  direction         : direction to which the seek wil be performed either next or previous
     * @param  mode              : seek mode either through frequency  or PI.
     * @param  startFrequencyKhz : starting frequency from which step need to be start, if HMI screen
     *                          not available  then frequency will set as RadioService.FREQUENCY_MODE_CURRENT
     * @param  stepSize          : value of rotary for next/previous directions
     * @return int : returns the step call status.
     */
    @Override
    public int step(int direction, int mode, int startFrequencyKhz, int stepSize) {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_STEP_PARAMS,
                new Integer[]{direction, mode, startFrequencyKhz, stepSize});
        return mRadioServiceManager.step(direction, mode, startFrequencyKhz, stepSize);
    }

    /**
     * @brief  This method is called request the station list scan.
     * @param  sortMode : sort mode for station list
     * @return int : returns the requestScanStationList call status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestScanStationList(int sortMode) throws RemoteException {
        return mRadioServiceManager.requestScanStationList(sortMode);
    }

    /**
     * @brief  This method is called cancel the station list scan request.
     * @return int : returns the cancelRequestScanStationList call status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int cancelRequestScanStationList() throws RemoteException {
        return mRadioServiceManager.cancelRequestScanStationList();
    }

    /**
     * @brief  This method is called to store the current station as preset.
     * @param  presetIndex : preset number to which the frequency is stored.
     * @param  stationInfo : StationInfo object.
     * @param  stationIcon : Image icon for storing SXM station image.
     * @return int : returns the storePreset call status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int storePreset(int presetIndex, StationInfo stationInfo, String stationIcon)
            throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_STORE_PRESET_INDEX, presetIndex);
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_STORE_PRESET_STATION_ICON,
                stationIcon);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, LOG_PRESET_INDEX + presetIndex
                + " stationInfo: " + stationInfo.toString() + " stationIcon: " + stationIcon);
        int storeResult = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
        if (RadioCommonInfo.getInstance().getSeekProgress()) {
            RadioBandManager.getInstance().cancelSeek();
            storeResult = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        } else if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
            RadioBandManager.getInstance().cancelTuneScan();
            storeResult = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        } else {
            try {
                mRadioServiceManager.storePreset(presetIndex, stationInfo, stationIcon);
            } catch (JSONException e) {
                TraceLog.exceptionLog("JSONException :", e);
            }
        }
        return storeResult;
    }

    /**
     * @brief This method is called to delete the preset.
     * @param  presetIndex : deleted preset number.
     * @return int : returns the deletePreset call status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int deletePreset(int presetIndex) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_DELETE_PRESET_INDEX, presetIndex);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, LOG_PRESET_INDEX + presetIndex);
        int delResult = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        try {
            delResult = mRadioServiceManager.deletePreset(presetIndex);
        } catch (JSONException e) {
            TraceLog.exceptionLog("JSONException :", e);
        }
        return delResult;
    }

    /**
     * @brief  This method is called to get the preset list.
     * @return List : returns the preset list.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public List<PresetInfo> getPresetList() throws RemoteException {
        return mRadioServiceManager.getPresetList();
    }

    /**
     * @brief  This method is called for getting the preset list based on visible item count.
     * @param  visibleItemsCount : Preset list visible item count.
     * @return List : returns preset list.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public List<PresetInfo> getPresetListVisibleItems(int visibleItemsCount)
            throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_GET_PRESET_LIST_VISIBLE_ITEM_COUNT, visibleItemsCount);
        return mRadioServiceManager.getPresetListVisibleItems(visibleItemsCount);
    }

    /**
     * @brief  This method is called to get the station list size by filter.
     * @return int: returns station list size.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int getFilterStationListSize() throws RemoteException {
        return 0;
    }

    /**
     * @brief This method is called to request the station list.
     * @param band  : Band name.
     * @param index : Start index of the list item
     * @param size  : Total list item count required
     */
    @Override
    public void requestGetStationList(int band, int index, int size, int sortMode) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_GET_STATION_LIST_PARAMS,
                new Integer[]{band, index, size});
        TraceLog.log(Log.INFO, RadioConstants.TAG, "requestGetStationList " + band + " " + index + " " + size);
        mRadioServiceManager.requestGetStationList(band, index, size, sortMode);
    }

    /**
     * @brief  This method is called to request to cancel the request to get station list.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void cancelRequestGetStationList() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to request the state of audio ie,Mute On or Mute Off.
     * @return int : Returns the mute state either mute on or mute off.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestRadioMuteState() throws RemoteException {
        return mRadioServiceManager.requestRadioMuteState();
    }

    /**
     * @brief  This method is called to changing the audio mute state.
     * @param  muteState : Mute state either mute on or mute off.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void changeRadioMute(int muteState) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_MUTE_STATUS, muteState);
        mRadioServiceManager.changeRadioMute(muteState);
    }

    /**
     * @brief  Method is called for playing confirmation tone.
     * @param  toneType : Type of tone to be played.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void playConfirmationTone(int toneType) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_TONE_TYPE, toneType);
        mRadioServiceManager.playConfirmationTone(toneType);
    }

    /**
     * @brief  Diag/EngineeringMode/DealerMode Start notification. After receiving a request,
     *         IRadioServiceDiagCallback.onModeStart is notified.
     * @param  diagMode : Mode type.
     * @param  callback : Callback for requests to radio framework.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int startDiagEngineeringMode(int diagMode, IRadioServiceDiagCallback callback)
            throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_START_DIAG_MODE, diagMode);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "diagMode: " + diagMode
                + " callback : " + callback);
        return mRadioServiceManager.startDiagEngineeringMode(diagMode, callback);
    }

    /**
     * @brief  When endDiagEngineeringMode is called, a registered Callback is disabled.
     * @param  diagMode : Mode type.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int endDiagEngineeringMode(int diagMode)
            throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_END_DIAG_MODE, diagMode);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "diagMode: " + diagMode);
        return mRadioServiceManager.endDiagEngineeringMode(diagMode);
    }

    /**
     * @brief  Request to acquire Current Station. After receiving the request, a value acquired
     *         by IRadioServiceDiagCallback.onCurrentStation is notified.
     * @param  diagMode   : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestGetCurrentStation(int diagMode, int sequenceNo) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_GET_CURRENT_STATION_PARAMS,
                new Integer[]{diagMode, sequenceNo});
        return mRadioServiceManager.requestGetCurrentStation(diagMode, sequenceNo);
    }

    /**
     * @brief  Request to acquire AM signal Qualtiy. After receiving a request, the value
     *         acquired by IRadioServiceDiagCallback.onSignalQualityAm is notified.
     * @param  diagMode   : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestGetSignalQualityAm(int diagMode, int sequenceNo) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_GET_SIGNAL_QUALITY_AM_PARAMS,
                new Integer[]{diagMode, sequenceNo});
        return mRadioServiceManager.requestGetSignalQualityAm(diagMode, sequenceNo);
    }

    /**
     * @brief  Request to acquire Antenna Status.After receiving the request, the value acquired
     *         by IRadioServiceDiagCallback.onAntennaStatus is notified.
     * @param  diagMode   : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestGetAntennaStatus(int diagMode, int sequenceNo) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_GET_ANTENNA_STATUS_PARAMS,
                new Integer[]{diagMode, sequenceNo});
        return mRadioServiceManager.requestGetAntennaStatus(diagMode, sequenceNo);
    }

    /**
     * @brief  Request to acquire FM signal Quality. After receiving a request, the value
     *         acquired by IRadioServiceDiagCallback.onSignalQualityFm is notified.
     * @param  diagMode   : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestGetSignalQualityFm(int diagMode, int sequenceNo) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_GET_SIGNAL_QUALITY_FM_PARAMS,
                new Integer[]{diagMode, sequenceNo});
        return mRadioServiceManager.requestGetSignalQualityFm(diagMode, sequenceNo);
    }

    /**
     * @brief  Request to acquire DAB signal Quality. After receiving a request, the value
     *         acquired by IRadioServiceDiagCallback.onSignalQualityDab is notified.
     * @param  diagMode   : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestGetSignalQualityDab(int diagMode, int sequenceNo) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_GET_SIGNAL_QUALITY_DAB_PARAMS,
                new Integer[]{diagMode, sequenceNo});
        return mRadioServiceManager.requestGetSignalQualityDab(diagMode, sequenceNo);
    }

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value related to AF setting(ON/OFF).
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int getAf() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioServiceManager.getAfStatusFromCashe();
    }

    /**
     * @brief  Request to acquire time data receiving signal.
     * @param  diagMode   : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestGetRadioHistoricalData(int diagMode, int sequenceNo) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_GET_RADIO_HISTORICAL_DATA,
                new Integer[]{diagMode, sequenceNo});
        return mRadioServiceManager.requestGetRadioHistoricalData(diagMode, sequenceNo);
    }

    /**
     * @brief  Frequency tuning request for Diag/Engineering mode.
     * @param  band      : Wave band for tuning.
     * @param  tunerType : Tuner for tuning.
     * @param  frequency : frequency for tuning.
     * @return int : Returns status success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestTuneFrequency(int band, int tunerType, int frequency) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_TUNE_FREQ_PARAMS,
                new Integer[]{band, tunerType, frequency});
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + RadioConstants.TAG_TUNER_TYPE + tunerType + " frequency: " + frequency);
        return mRadioServiceManager.requestTuneFrequency(band, tunerType, frequency);
    }

    /**
     * @brief  Step request for Diag/Engineering mode.
     * @param  band      : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Frequency for tuning.
     * @return int:  Returns status success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestStep(int band, int tunerType, int direction) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_STEP_PARAMS,
                new Integer[]{band, tunerType, direction});
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + RadioConstants.TAG_TUNER_TYPE + tunerType + LOG_DIRECTION + direction);
        return mRadioServiceManager.requestStep(band, tunerType, direction);
    }

    /**
     * @brief  Seek Request for Diag/Engineering mode.
     * @param  band      : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Seek direction.
     * @return int : Returns status success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestSeek(int band, int tunerType, int direction) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_SEEK_PARAMS,
                new Integer[]{band, tunerType, direction});
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + RadioConstants.TAG_TUNER_TYPE + tunerType + LOG_DIRECTION + direction);
        return mRadioServiceManager.requestSeek(band, tunerType, direction);
    }

    /**
     * @brief  Seek cancel for Diag/Engineering mode.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestCancelSeek() throws RemoteException {
        return mRadioServiceManager.requestCancelSeek();
    }

    /**
     * @brief  Seek stop for Diag/Engineering mode.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestStopSeek() throws RemoteException {
        return mRadioServiceManager.requestStopSeek();
    }

    /**
     * @brief  Band Switching request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestChangeBand(int band) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_CHANGE_BAND, band);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, RadioConstants.TAG_BAND + band);
        return mRadioServiceManager.requestChangeBand(band);
    }

    /**
     * @brief  Request register Write of Tuner IC device for Diag/Engineering mode.
     * @param  length    : Length of data to be written (maximum size 65535).
     * @param  writeData : Data to be written.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestWriteDevice(int length, String writeData) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_WRITE_DEVICE, length);
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_WRITE_DEVICE_DATA, writeData);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "length: " + length
                + " writeData: " + writeData);
        return mRadioServiceManager.requestWriteDevice(length, writeData);
    }

    /**
     * @brief  Register Read request of Tuner IC device for Diag/Engineering mode.
     * @param  length      : Length of data to be written (maximum size 65535).
     * @param  readAddress : Read Address.
     * @return int : Returns result success or failure.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int requestReadDevice(int length, String readAddress) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_READ_DEVICE, length);
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_REQUEST_READ_DEVICE_ADDRESS,
                readAddress);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "length: " + length
                + " readAddress: " + readAddress);
        return mRadioServiceManager.requestReadDevice(length, readAddress);
    }

    /**
     * @brief  This method used for setting playing preset index.
     * @param  index : index of playing preset item.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void setMixedPresetIndex(int index) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_MIXED_PRESET_INDEX, index);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "index: " + index);
    }

    /**
     * @brief  Method to change the active radio.
     * @param  changeActive : status of the flag to change active radio.
     * @return int : Returns tuner result.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int changeActiveRadio(boolean changeActive) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_CHANGE_ACTIVE_RADIO, changeActive);
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "changeActive: " + changeActive);
        return mRadioServiceManager.changeActiveRadio(changeActive);
    }

    /**
     * @brief  Request to get configured region.
     * @return String : Returns configured region.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public String getConfiguredRegion() throws RemoteException {
        return mRadioServiceManager.getConfiguredRegion();
    }

    /**
     * @brief  Method to set the audio pause/resume status.
     * @param  audioState : Audio state pause or resume.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void setAudioState(int audioState) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_AUDIO_STATE, audioState);
        mRadioServiceManager.setAudioState(audioState);
    }

    /**
     * @brief  Register RadioDeviceInfoCallback for Diag/Engineering mode.
     * @param  diagMode : Mode type(Diag/Eng).
     * @param  callback : DeviceInfoCallback for Diag/Engineering mode
     * @return int: Returns result.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int addRadioDeviceInfoCallback(int diagMode, IRadioDeviceInfoCallback callback)
            throws RemoteException {
        return mRadioServiceManager.addRadioDeviceInfoCallback(diagMode, callback);
    }

    /**
     * @brief  Remove RadioDeviceInfoCallback for Diag/Engineering mode.
     * @param  diagMode : Mode type(Diag/Eng).
     * @param  callback : DeviceInfoCallback for Diag/Engineering mode.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void removeRadioDeviceInfoCallback(int diagMode, IRadioDeviceInfoCallback callback)
            throws RemoteException {
        mRadioServiceManager.removeRadioDeviceInfoCallback(diagMode, callback);
    }

    /**
     * @brief  Aquire the value converted from the Step number into the frequency.
     * @param  band : WaveBand.
     * @param  step : Step size.
     * @return int : Returns frequency/UnitKHz.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int getConvertedStepToFrequency(int band, int step) throws RemoteException {
        return mRadioServiceManager.getConvertedStepToFrequency(band, step);
    }

    /**
     * @brief  Acquiring the value converted from frequency into the Step number .
     * @param  band      : WaveBand.
     * @param  frequency : Frequency/unitKHz.
     * @return int : Returns step.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int getConvertedFrequencyToStep(int band, int frequency) throws RemoteException {
        TraceLog.entryLog();
        return mRadioServiceManager.getConvertedFrequencyToStep(band, frequency);
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int getMarketArea() throws RemoteException {
        return mRadioServiceManager.getMarketArea();
    }

    /**
     * @brief     Method used for getting the Region.
     * @return    int: Returns the Region.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int getRegion() throws RemoteException {
        return mRadioServiceManager.getRegion();
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int getMarketType() throws RemoteException {
        return mRadioServiceManager.getMarketType();
    }

    /**
     * @brief  Method used for getting the seek progress status.
     * @return boolean: Status of seek progress.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public boolean getSeekProgressStatus() throws RemoteException {
        return RadioCommonInfo.getInstance().getSeekProgress();
    }

    /**
     * @brief  This method is to set alternative frequency type
     * @param  afType : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    @Override
    public int setAf(int afType) throws RemoteException {
        return mRadioServiceManager.setAf(afType);
    }

    /**
     * @brief  Method used to get the service link type.
     * @return int: Returns the service link type(ON/OFF).
     */
    @Override
    public int getServiceFollowing() throws RemoteException {
        return mRadioServiceManager.getServiceFollowingFromCache();
    }

    /**
     * @brief  Method used to set service following type.
     * @param  serviceFollowingType : Integer value representing the service link type (ON/OFF).
     * @return int: Returns the service link type.
     */
    @Override
    public int setServiceFollowing(int serviceFollowingType) throws RemoteException {
        return mRadioServiceManager.setServiceFollowing(serviceFollowingType);
    }

    /**
     * @brief  Method used to set announcement type.
     * @param  types : List of announcement setting info.
     * @return int: Returns the integer value representing the announcement type.
     */
    @Override
    public int setAnnouncementType(List<AnnouncementSettingInfo> types) throws RemoteException {
        return mRadioServiceManager.setAnnouncementType(types, RadioConstants.ONE_VALUE);
    }

    /**
     * @brief  Method used to get the announcement setting information.
     * @return List: Returns the list of announcement setting information.
     */
    @Override
    public List<AnnouncementSettingInfo> getAnnouncementType() throws RemoteException {
        return mRadioServiceManager.getAnnouncementStatusFromCache(false);
    }

    /**
     * @brief  Method used for getting the fast seek progress status.
     * @return boolean: Status of fast seek progress.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public boolean getFastSeekProgressStatus() throws RemoteException {
        return RadioCommonInfo.getInstance().getFastSeekProgress();
    }

    /**
     * @brief  Method used for getting current Diag/Eng mode status.
     * @return int: returns the current Diag/Eng mode status.
     */
    @Override
    public int getDiagEngineeringModeStatus() throws RemoteException {
        return RadioCommonInfo.getInstance().getDiagEngModeStatus();
    }

    /**
     * @brief This method is called to register the IRadioMediaCallback.
     * @param radioMediaCallback : instance of IRadioMediaCallback.
     */
    @Override
    public void addRadioMediaCallback(IRadioMediaCallback radioMediaCallback) throws RemoteException {
        mRadioServiceManager.addRadioMediaDiagCallback(radioMediaCallback);
    }

    /**
     * @brief This method is called to unregister the IRadioMediaCallback.
     * @param radioMediaCallback : instance of IRadioMediaCallback.
     */
    @Override
    public void removeRadioMediaCallback(IRadioMediaCallback radioMediaCallback) throws RemoteException {
        mRadioServiceManager.removeRadioMediaDiagCallback(radioMediaCallback);
    }

    /** @brief Method used for getting the current preset index to highlight.
     * @return int : Returns the current preset index.
     */
    @Override
    public int getPresetHighlightIndex() throws RemoteException {
        return RadioCommonInfo.getInstance().getPresetHighlightIndex();
    }

    /**
     * @brief Method used for setting the current preset index to highlight.
     * @param index : Preset Index.
     */
    @Override
    public void setPresetHighlightIndex(int index) throws RemoteException {
        RadioCommonInfo.getInstance().setPresetHighlightIndex(index);
        IpcRadioServiceManager.getInstance().setPresetCount(index);
    }

    /**
     * @brief  This method is called to get AM setting information.
     * @return AmSettingInfo : returns AM setting information.
     */
    @Override
    public AmSettingInfo getAmSettingInfo() throws RemoteException {
        return mRadioServiceManager.getAmSettingInfo();
    }

    /**
     * @brief  This method is called to get FM setting information.
     * @return FmSettingInfo : returns FM setting information.
     */
    @Override
    public FmSettingInfo getFmSettingInfo() throws RemoteException {
        return mRadioServiceManager.getFmSettingInfo();
    }

    /**
     * @brief  Method used for skip next/previous station.
     * @param  direction     : direction to which the seek wil be performed either next or previous
     * @param  startPosition : position of current playings station
     * @param  skipSize      : value of rotary for next/previous directions
     * @return int : skip station status.
     */
    @Override
    public int skipStation(int direction, int startPosition, int skipSize) {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_SKIP_STATION_PARAMS,
                new Integer[]{direction, startPosition, skipSize});
        TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_DIRECTION + direction
                + "startPosition: " + startPosition + "skipSize: " + skipSize);
        if (RadioCommonInfo.getInstance().getCurrentStationInfo() != null
                && RadioCommonInfo.getInstance().getCurrentStationInfo().isFmLink()) {
            if (direction == RadioConstants.Direction.DIRECTION_UP) {
                RadioManager.ProgramInfo programInfo = RadioFrameworkInterface.getInstance()
                        .getLinkProgramInformation();
                startPosition = RadioCommonInfo.getInstance().getCurrentStationIndex(RadioObjectConverter
                        .getInstance().convertToStationInfo(programInfo), RadioConstants.SEEK_UP);
            } else {
                RadioManager.ProgramInfo programInfo = RadioFrameworkInterface.getInstance()
                        .getLinkProgramInformation();
                startPosition = RadioCommonInfo.getInstance().getCurrentStationIndex(RadioObjectConverter
                        .getInstance().convertToStationInfo(programInfo), RadioConstants.SEEK_DOWN);
            }
        }
        return mRadioServiceManager != null ? mRadioServiceManager.skipStation(direction, startPosition,
                skipSize) : RadioConstants.TunerResult.TUNER_RESULT_FAILED;
    }

    /**
     * @brief  Method used for getting ensemble list.
     * @return List : ensemble list.
     */
    @Override
    public List<EnsembleInfo> getEnsembleList() {
        return mRadioServiceManager != null ? mRadioServiceManager.getEnsembleList() : null;
    }

    /**
     * @brief  Method used for getting genre list.
     * @param  band : current active radio band
     * @return List : genre list.
     */
    @Override
    public List<PtyInfo> getGenreList(int band) {
        return mRadioServiceManager != null ? mRadioServiceManager.getGenreList(band) : null;
    }

    /**
     * @brief  Method for getting the sublist of genre.
     * @param  band    : current active radio band
     * @param  ptyList : details of selected genre list item
     * @return int : genre sublist return status.
     */
    @Override
    public int setFilteredStationListByPty(int band, List<PtyInfo> ptyList)
            throws RemoteException {
        int status = RadioConstants.INVALID_VALUE;
        if (ptyList != null && ptyList.size() > RadioConstants.ZERO_VALUE
                && mRadioServiceManager != null) {
            mLogUtility.info(RadioServiceDabLogIds.GENRE_LIST_ID,
                    ptyList.get(RadioConstants.ZERO_VALUE).getGenre());
            status = mRadioServiceManager.setFilteredStationListByPty(band,
                    ptyList.get(RadioConstants.ZERO_VALUE).getGenre(),
                    RadioCommon.SORT_MODE_SERVICENAME,
                    RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING);
        } else {
            mLogUtility.info(RadioServiceDabLogIds.DAB_BROWSE_LIST_NULL,
                    "genre list is null");
        }
        return status;
    }

    /**
     * @brief  Method for getting the sublist of ensemble.
     * @param  band             : current active radio band
     * @param  ensembleInfoList : details of selected ensemble list item
     * @return int : ensemble sublist return status.
     */
    @Override
    public int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembleInfoList)
            throws RemoteException {
        int status = RadioConstants.INVALID_VALUE;
        if (ensembleInfoList != null && ensembleInfoList.size() > RadioConstants.ZERO_VALUE
                && mRadioServiceManager != null) {
            mLogUtility.info(RadioServiceDabLogIds.ENSEMBLE_LIST_ID,
                    ensembleInfoList.get(RadioConstants.ZERO_VALUE).getId());
            status = mRadioServiceManager.setFilteredStationListByEnsemble(band,
                    ensembleInfoList.get(RadioConstants.ZERO_VALUE).getId(),
                    RadioCommon.SORT_MODE_SERVICENAME,
                    RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING);
        } else {
            mLogUtility.info(RadioServiceDabLogIds.DAB_BROWSE_LIST_NULL,
                    "ensemble list is null");
        }
        return status;
    }

    /**
     * @brief  Method to clear DAB genre/ensemble filter
     * @param  band : current active radio band
     * @return int : DAB station list clear filter status.
     */
    @Override
    public int clearFilteredStationList(int band) throws RemoteException {
        TraceLog.entryLog();
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioServiceManager != null) {
            status = mRadioServiceManager.clearFilteredStationList(band);
        } else {
            mLogUtility.info(RadioServiceDabLogIds.DAB_BROWSE_LIST_NULL,
                    "ensemble list is null");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method used for cancelling current announcement.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void cancelCurrentAnnouncement() throws RemoteException {
        TraceLog.entryLog();
        mRadioServiceManager.cancelCurrentAnnouncement();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for cancelling selected announcement.
     * @param  stationId : stationId information.
     * @param  type      : announcement type.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void cancelAnnouncement(StationIdInfo stationId, int type) throws RemoteException {
        TraceLog.entryLog();
        mRadioServiceManager.cancelAnnouncement(stationId, type);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for disable announcement.
     * @param  type : announcement type.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void disableAnnouncement(int type) throws RemoteException {
        TraceLog.entryLog();
        mRadioServiceManager.disableAnnouncement(type);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for playing selected announcement.
     * @param  stationId : stationId information.
     * @param type : announcement type.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void tuneAnnouncement(StationIdInfo stationId, int type) throws RemoteException {
        TraceLog.entryLog();
        mRadioServiceManager.tuneAnnouncement(stationId, type);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting call active status
     * @return boolean : Return call active status
     */
    @Override
    public boolean getCallActiveStatus() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return RadioCommonInfo.getInstance().getCallStatus();

    }

    /**
     * @brief Method to set true for find the lowest preset index.
     * @param presetButtonPressStatus : preset item pressed status.
     */
    @Override
    public void setFindLowestHighlightIndexStatus(boolean presetButtonPressStatus) throws RemoteException {
        RadioCommonInfo.getInstance().setFindLowestHighlightIndexStatus(presetButtonPressStatus);
    }

    /**
     * @brief  Method to get true for find the lowest preset index.
     * @return boolean : preset item pressed status.
     */
    @Override
    public boolean getFindLowestHighlightIndexStatus() throws RemoteException {
        return RadioCommonInfo.getInstance().getFindLowestHighlightIndexStatus();
    }

    /**
     * @brief  Method to find the call status.
     * @return int : call status.
     */
    @Override
    public int getPhoneCallActiveState() throws RemoteException {
        int callStatus = RadioConstants.CallState.NOT_ACTIVE_STATE;
        EPhoneCallState callState = RadioCommonInfo.getInstance().getPhoneCallActiveState();

        TraceLog.log(Log.INFO, RadioConstants.TAG, "callState : " + callState);
        if (callState == EPhoneCallState.ACTIVE) {
            callStatus = RadioConstants.CallState.ACTIVE_STATE;
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_PHONE_CALL_STATE_STATUS, callStatus);
        }
        mLogUtility.info(RadioServiceLogIds.RADIO_PHONE_CALL_STATE_STATUS, callStatus);
        return callStatus;
    }

    /**
     * @brief Method is called to get vehicle model.
     * @return int : Returns vehicle model.
     */
    @Override
    public int getVehicleModel() {
        return mRadioServiceManager.getVehicleModel();
    }

    /**
     * @brief Method to set true for find the band change status.
     * @param bandChange : band change status.
     */
    public void setBandChangeStatus(boolean bandChange) {
        RadioCommonInfo.getInstance().setBandChangeStatus(bandChange);
    }

    /**
     * @brief Method to find the band change status.
     * @return boolean : band change status.
     */
    public boolean getBandChangeStatus() {
        return RadioCommonInfo.getInstance().getBandChangeStatus();
    }

    /**
     * @brief Method for getting announcement active status
     * @return boolean : Return announcement active status.
     */
    @Override
    public boolean getAnnouncementActiveStatus() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return RadioCommonInfo.getInstance().getAnnouncementStatus();
    }

    /**
     * @brief Method for getting mute status
     * @return int : Return Mute state
     */
    @Override
    public int getCurrentMuteStatus() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return RadioCommonInfo.getInstance().getMuteState();
    }

    /**
     * @brief  Method used for getting the fm2 presence.
     * @return int: Returns the presence of fm2.
     */
    @Override
    public int getFm2Presence() throws RemoteException {
        return mRadioServiceManager.getFm2Presence();
    }

    /**
     * @brief  Method used for requesting album art.
     * @param  id : Album art id of current station
     */
    @Override
    public void requestAlbumArt(int id) throws RemoteException {
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_ALBUM_ART_PARAMS,
                new Integer[]{id});
        TraceLog.log(Log.DEBUG, RadioConstants.TAG, "Id: " + id);
        mRadioServiceManager.requestAlbumArt(id);
    }

    /**
     * @brief  This method is called to register the callback listener.
     * @param  radioCallback : instance of IRadioServiceCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void addTunerImageCallback(IRadioImageInfoCallback radioCallback) throws RemoteException {
        mRadioServiceManager.registerAsyncImageCallBack(radioCallback);
    }

    /**
     * @brief  This method is called to unregister the callback listener.
     * @param  radioCallback : instance of IRadioServiceCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void removeTunerImageCallback(IRadioImageInfoCallback radioCallback) throws RemoteException {
        mRadioServiceManager.unregisterAsyncImageCallBack(radioCallback);
    }

    /**
     * @brief  This method is called to setPhaseDiversity.
     * @param  phaseDiversityType : integer value of phaseDiversityType.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int setPhaseDiversity(int phaseDiversityType) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioServiceManager.setPhaseDiversity(phaseDiversityType);
    }

    /**
     * @brief  This method is called to register the callback listener.
     * @param  radioCallback : instance of IRadioServiceCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void addRadioConnectionCallback(IRadioConnectionCallback radioCallback) throws RemoteException {
        mRadioServiceManager.registerConnectionCallBack(radioCallback);
    }

    /**
     * @brief  This method is called to unregister the callback listener.
     * @param  radioCallback : instance of IRadioConnectionCallback.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void removeRadioConnectionCallback(IRadioConnectionCallback radioCallback) throws RemoteException {
        mRadioServiceManager.unregisterConnectionCallBack(radioCallback);
    }

    /**
     * @brief  This method is called to get the  updated station list.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void onRefreshButtonPressed() throws RemoteException {
        RadioFrameworkInterface.getInstance().onStationListUpdated();
    }

    /**
     * @brief: This method is called to acquire the value converted from frequency into the Channel Label.
     * @param band : band value
     * @param frequency : frequency value
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public String getConvertedFrequencyToChannelLabel(int band, int frequency) throws RemoteException {
        TraceLog.entryLog();
        return mRadioServiceManager.getConvertedFrequencyToChannelLabel(band, frequency);
    }

    /**
     * @brief: This method is called to aquire the value converted from the Channel Label into the frequency.
     * @param band : band value
     * @param label : channel label string
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int getConvertedChannelLabelToFrequency(int band, String label) throws RemoteException {
        TraceLog.entryLog();
        return mRadioServiceManager.getConvertedChannelLabelToFrequency(band, label);
    }

    /**
     * @brief This method is called to register the callback listener for HardwareInspectionCallback
     * @param iRadioHardwareInspectionCallback : instance of IRadioHardwareInspectionCallback
     * @return int : Callback register status
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public int addHardwareInspectionCallback(
            IRadioHardwareInspectionCallback iRadioHardwareInspectionCallback) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioServiceManager.addHardwareInspectionCallback(iRadioHardwareInspectionCallback);
    }

    /**
     * @brief This method is called to unregister the callback listener for
     *        HardwareInspectionCallback
     * @param iRadioHardwareInspectionCallback : instance of IRadioHardwareInspectionCallback
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public void removeHardwareInspectionCallback(
            IRadioHardwareInspectionCallback iRadioHardwareInspectionCallback) throws RemoteException {
        TraceLog.entryLog();
        mRadioServiceManager.removeHardwareInspectionCallback(iRadioHardwareInspectionCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get the the Tuner status
     * @return TunerUseStatus : Tuner status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public List<TunerUseStatus> getTunerUseState() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        List<RadioManager.TunerUseStatus> tunerList =
                RadioFrameworkInterface.getInstance().getTunerUseState();
        List<TunerUseStatus> tunerUseStatusList = new ArrayList<>();
        if (tunerList != null) {
            for (int i = RadioConstants.ZERO_VALUE; i < tunerList.size(); i++) {
                TunerUseStatus tunerUseStatus = new TunerUseStatus();
                tunerUseStatus.setBand(tunerList.get(i).getBand());
                tunerUseStatus.setTunerStatusType(tunerList.get(i).getStatus());
                tunerUseStatus.setTunerType(tunerList.get(i).getTuner());
                tunerUseStatusList.add(tunerUseStatus);
            }
        } else {
            mLogUtility.warn(RadioServiceLogIds.TUNER_USE_STATE_LIST_EMPTY, "List empty");
        }
        return tunerUseStatusList;
    }

    /**
     * @brief This method is called to get the the Tuner status
     * @param  type : Vendor status type.
     * @return VendorStatus : Vendor status.
     * @throws RemoteException : Throws when binder remote-invocation fails.
     */
    @Override
    public List<String> getVendorStatus(int type) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return new ArrayList<>(RadioFrameworkInterface.getInstance().getVendorStatus(type));
    }

    /**
     * @brief  This method is called to get DAB setting information.
     * @return FmSettingInfo : returns DAB setting information.
     */
    @Override
    public DabSettingInfo getDabSettingInfo() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioServiceManager.getDabSettingsInfo();
    }

    /**
     * @brief This method is called when media service needs DAB presence.
     */
    @Override
    public void requestDabPresence() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mRadioServiceManager.requestDabPresence();
    }

    /**
     * @brief This method is called to get vendor info.
     */
    @Override
    public VenderInfo getVenderInfo() throws RemoteException {
        return mRadioServiceManager.getVenderInfo();
    }

    /**
     * @brief  Method to get the tuned preset station name.
     * @return String : Returns station name of tuned preset.
     */
    @Override
    public String getTunedPresetStationName() throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_TUNED_PREESET_STATION_NAME,
                RadioCommonInfo.getInstance().getTunedPresetStationName());
        TraceLog.log(Log.INFO, RadioConstants.TAG,
                "getTunedPresetStationName"
                        + RadioCommonInfo.getInstance().getTunedPresetStationName());
        TraceLog.exitLog();
        return RadioCommonInfo.getInstance().getTunedPresetStationName();
    }


    /**
     * @brief  Method to get the tuned preset station shortname.
     * @return String : Returns station short name of tuned preset.
     */
    @Override
    public String getTunedPresetStationShortName() throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_TUNED_PREESET_STATION_NAME,
                RadioCommonInfo.getInstance().getTunedPresetStationShortName());
        TraceLog.log(Log.INFO, RadioConstants.TAG, "getTunedPresetStationShortName"
                        + RadioCommonInfo.getInstance().getTunedPresetStationShortName());
        TraceLog.exitLog();
        return RadioCommonInfo.getInstance().getTunedPresetStationShortName();
    }

    /**
     * @brief  Method to get the country code.
     * @return int : Returns country code.
     */
    @Override
    public int getCountryCode() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return RadioCommonInfo.getInstance().getCountryCode();
    }

    /**
     * @brief  Method used for getting the radio personal account status.
     * @return boolean: Returns the radio personal account status.
     */
    @Override
    public boolean getRadioPersonalAccountStatus() {
        boolean status = RadioCommonInfo.getInstance().getRadioPersonalAccountStatus();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "getRadioPersonalAccountStatus" + status);
        return status;
    }

    /**
     * @brief  Method to get alternative stations for the current broadcasting station
     * @return MetaInfo: Returns the alternative metaInfo for the current broadcasting station.
     */
    @Override
    public MetaInfo getLinkMetadataInfo() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioServiceManager.getLinkMetadataInfo();
    }

    /**
     * @brief Method to set true if hard key is pressed.
     * @param isHardKeyPressed : Boolean to set true if hard key is pressed.
     */
    @Override
    public void setHardKeyPressStatus(boolean isHardKeyPressed) throws RemoteException {
        TraceLog.entryLog();
        RadioCommonInfo.getInstance().setHardKeyPressStatus(isHardKeyPressed);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get status of hard key press.
     * @return boolean: Returns true if hard key is pressed.
     */
    @Override
    public boolean getHardKeyPressStatus() throws RemoteException {
        return RadioCommonInfo.getInstance().getHardKeyPressStatus();
    }


    /**
     * @brief This method is called to register the IRadioMediaCallback.
     * @param radioMediaCallback : instance of IRadioMediaCallback.
     */
    @Override
    public void addRadioMediaDabpresenceCallback(IRadioMediaCallback radioMediaCallback) throws RemoteException {
        mRadioServiceManager.addRadioMediaDabPresenceCallback(radioMediaCallback);
    }


    /**
     * @brief This method is called to unregister the IRadioMediaCallback.
     * @param radioMediaCallback : instance of IRadioMediaCallback.
     */

    @Override
    public void removeRadioMediaDabpresenceCallback(IRadioMediaCallback radioMediaCallback) throws RemoteException {
        mRadioServiceManager.removeRadioMediaDabPresenceCallback(radioMediaCallback);

    }


    /**
     * @brief  This method is called to get the current station EPG info
     * @return EpgInfo : EPG info
     */
    @Override
    public List<EpgInfo> getCurrentStationEpgList() throws RemoteException {
        mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_INTERFACE_EPG_LIST,
                RadioFrameworkInterface.getInstance().getCurrentStationEpgList().size());
        return new ArrayList<>(RadioFrameworkInterface.getInstance().getCurrentStationEpgList());
    }

    /**
     * @brief  This method is called to get the current time format from VF.
     * @return int : current time format.
     */
    @Override
    public int getCurrentTimeFormat() throws RemoteException {
        mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_INTERFACE_CURT_TME,
                VehicleFuncServiceManager.getInstance().getTimeFormat());
        return VehicleFuncServiceManager.getInstance().getTimeFormat();
    }

    /**
     * @brief  Method used to get current dab station index
     * @return int: Returns the current postion of station in DAB all station list
     */
    @Override
    public int getDabCurrentStationPosition() throws RemoteException {
        return RadioCommonInfo.getInstance().getDabCurrentStationPosition();
    }

    /**
     * @brief This method is called to set the next source.
     * @param sourceType : Next source type.
     */
    @Override
    public void setNextSource(int sourceType) throws RemoteException {
        RadioCommonInfo.getInstance().setNextSource(sourceType);
    }

    /**
     * @brief  Method used to get the next source.
     * @return int: Returns the next source.
     */
    @Override
    public int getNextSource() throws RemoteException {
        return RadioCommonInfo.getInstance().getNextSource();
    }

    /**
     * @brief This method is called to set the preset button pressed status.
     * @param status : preset button press status.
     */
    @Override
    public void setPresetButtonPressStatus(boolean status) throws RemoteException {
        RadioCommonInfo.getInstance().setPresetButtonPressStatus(status);
    }

    /**
     * @brief  Method used to get the preset button pressed status.
     * @return boolean: Returns the button press status.
     */
    @Override
    public boolean getPresetButtonPressStatus() throws RemoteException {
        return RadioCommonInfo.getInstance().getPresetButtonPressStatus();
    }

    /**
     * @brief  Method used to get Preset count.
     * @return int: Returns preset count.
     */
    @Override
    public int getMixedPresetCount() throws RemoteException {
        return mRadioServiceManager.getMixedPresetCount();
    }

    /**
     * @brief This method is called to Save preset count.
     * @param mCount : preset Count .
     */
    @Override
    public void savePresetCount(int mCount) {
        mRadioServiceManager.savePresetCount(mCount);
    }

    /**
     * @brief  Method to get the active button action.
     * @return int : Returns the active button action value.
     */
    @Override
    public int getActiveButtonAction() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return RadioCommonInfo.getInstance().getActiveButtonAction();
    }


    /**
     * @brief  Method to get the Slide Show Settings status
     * @return int : Returns the slide Show status
     */
    @Override
    public int getDisplayImageType() throws RemoteException {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioServiceManager.getSlideShowStatusFromCache();
    }

}
