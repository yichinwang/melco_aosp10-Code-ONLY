/**
 * @file      RadioFrameworkDiagEngListener.java
 * @brief     This is the stub class for callbacks from Radio Framework
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTunerDiag;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioDiagEngModeNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Listener class for RadioTunerDiag callbacks.
 */
public class RadioFrameworkDiagEngListener extends RadioTunerDiag.Callback {

    /**
     * Member variable for keeping the instance of RadioFrameworkDiagEngListener
     */
    private static RadioFrameworkDiagEngListener sRadioFrameworkDiagEngListener;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of RadioDiagEngModeNotifications
     */
    private RadioDiagEngModeNotifications mRadioDiagEngModeNotifications;

    /**
     * Member variable for keeping the instance of SourceNotifications
     */
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the station info.
     */
    private StationInfoForDiag mStationInfoForDiag;

    /**
     * Member variable for keeping the the instance of RadioDiagEngModeNotifications.
     */
    private RadioDiagEngModeNotifications mRadioEngModeNotifications;

    /**
     * Variable for keeping ResultIgnoringVolumeChange callback listener.
     */
    private AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange> mResultIgnoringVolumeChangeCallback
            = new AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange>() {

                /**
                 * @brief Response listener of ResultIgnoringVolumeChange.
                 * @param throwable :  throwable exception instance.
                 * @param resultIgnoringVolumeChange : volumeChange information.
                 */
                @Override
                public void onResponse(Throwable throwable, AudioModeManager
                        .ResultIgnoringVolumeChange resultIgnoringVolumeChange) {
                    TraceLog.entryLog();
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "resultIgnoringVolumeChange Status"
                            + resultIgnoringVolumeChange);
                    updateTunerState();

                    TraceLog.exitLog();
                }

                /**
                 * @brief  This method notified whenever Tuner's status is updated, such as when seek, scan,etc.
                 *         are requested to HAL or completed.
                 */
                private void updateTunerState() {
                    TraceLog.entryLog();
                    mLogUtility.info(RadioServiceLogIds
                            .RADIO_FW_DIAG_LISTENER_UPDATE_TUNER_INTERFACE_ID,
                            RadioCommonInfo.getInstance().getFrameworkInterfaceId());
                    switch (RadioCommonInfo.getInstance().getFrameworkInterfaceId()) {
                        case RadioConstants.INTERFACE_ID.SEEK:
                            if (mStationInfoForDiag.getFrequency()
                                    != RadioCommonInfo.getInstance().getStationInfoForDiag().getFrequency()) {
                                mRadioDiagEngModeNotifications.onSeekComplete(RadioConstants
                                        .SeekResult.SEEK_RESULT_SUCCESS, mStationInfoForDiag);
                            } else {
                                mRadioDiagEngModeNotifications.onSeekComplete(RadioConstants
                                        .SeekResult.SEEK_RESULT_FAILED, mStationInfoForDiag);
                            }
                            RadioCommonInfo.getInstance().setSeekProgress(false);
                            break;

                        case RadioConstants.INTERFACE_ID.SEEK_CANCEL:
                            mRadioDiagEngModeNotifications.onSeekComplete(RadioConstants
                                    .SeekResult.SEEK_RESULT_CANCEL, mStationInfoForDiag);
                            RadioCommonInfo.getInstance().setSeekProgress(false);
                            break;

                        case RadioConstants.INTERFACE_ID.SEEK_STOP:
                            mRadioDiagEngModeNotifications.onSeekComplete(RadioConstants
                                    .SeekResult.SEEK_RESULT_STOP, mStationInfoForDiag);
                            RadioCommonInfo.getInstance().setSeekProgress(false);
                            break;

                        default:
                            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "DiaEngInterfaceId not handled: "
                                    + RadioCommonInfo.getInstance().getFrameworkInterfaceId());
                            break;
                    }
                    TraceLog.exitLog();
                }
            };

    /**
     * @brief This is the default constructor for RadioFrameworkDiagEngListener.
     */
    private RadioFrameworkDiagEngListener() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method is called to get the RadioFrameworkListener instance
     * @return RadioFrameworkListener : returns the RadioFrameworkListener instance
     */
    public static synchronized RadioFrameworkDiagEngListener getInstance() {
        TraceLog.entryLog();
        if (sRadioFrameworkDiagEngListener == null) {
            synchronized (RadioFrameworkListener.class) {
                if (sRadioFrameworkDiagEngListener == null) {
                    sRadioFrameworkDiagEngListener = new RadioFrameworkDiagEngListener();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG,
                    "RadioFrameworkDiagEngListener instance is not null");
        }
        TraceLog.exitLog();
        return sRadioFrameworkDiagEngListener;
    }

    /**
     * @brief  This method is called to set diag/engmode notifications
     * @param  radioDiagEngModeNotifications : instance of RadioDiagEngModeNotifications
     */
    public void setRadioDiagEngModeNotifications(RadioDiagEngModeNotifications
                                                         radioDiagEngModeNotifications) {
        mRadioDiagEngModeNotifications = radioDiagEngModeNotifications;
    }

    /**
     * @brief  This method is called to set sourceNotifications
     * @param  sourceNotifications : instance of SourceNotifications
     */
    public void setSourceNotifications(SourceNotifications sourceNotifications) {
        mSourceNotifications = sourceNotifications;
    }

    /**
     * @brief  This method notified when program info for the current program has changed.
     * @param  programInfo : current station details
     */
    @Override
    public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo programInfo) {
        TraceLog.entryLog();
        super.onCurrentProgramInfoChanged(programInfo);
        boolean initStatus = RadioCommonInfo.getInstance().isTunerInitConnectStatus();
        mLogUtility.info(RadioServiceLogIds.RADIO_DIAG_FW_CURRENT_STATION_CHANGED, initStatus);
        if (initStatus) {
            mSourceNotifications.onTunerInitialize();
            mRadioEngModeNotifications.onRadioConnected();
            RadioCommonInfo.getInstance().setTunerInitConnectStatus(false);
        }

        if (programInfo != null) {
            StationInfoForDiag stationInfo =
                    RadioObjectConverter.getInstance().convertToStationInfoForDiag(programInfo);
            MetaInfo metaInfo = RadioObjectConverter.getInstance()
                    .convertToRadioMetaInfo(programInfo);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_DIAG_LISTENER_CURRENT_PROGRAM_INFO, stationInfo.toString());
            mStationInfoForDiag = stationInfo;
            int interfaceId = RadioCommonInfo.getInstance().getFrameworkInterfaceId();
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_DIAG_LISTENER_INTERFACE_ID, interfaceId);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "DiaEngInterfaceId: " + interfaceId);
            switch (interfaceId) {
                case RadioConstants.INTERFACE_ID.TUNE:
                    mRadioDiagEngModeNotifications.onTuneComplete(stationInfo);
                    mSourceNotifications.onCurrentStationChanged(stationInfo);
                    mSourceNotifications.onMetaDataChanged(metaInfo);
                    RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants
                            .INTERFACE_ID.INVALID);
                    break;

                case RadioConstants.INTERFACE_ID.STEP:
                    mRadioDiagEngModeNotifications.onStepComplete(stationInfo);
                    mSourceNotifications.onCurrentStationChanged(stationInfo);
                    mSourceNotifications.onMetaDataChanged(metaInfo);
                    RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants
                            .INTERFACE_ID.INVALID);
                    break;

                case RadioConstants.INTERFACE_ID.SEEK:
                case RadioConstants.INTERFACE_ID.SEEK_CANCEL:
                case RadioConstants.INTERFACE_ID.SEEK_STOP:
                    mSourceNotifications.onCurrentStationChanged(stationInfo);
                    mSourceNotifications.onMetaDataChanged(metaInfo);
                    break;

                case RadioConstants.INTERFACE_ID.SET_BAND:
                    mRadioDiagEngModeNotifications.onChangeBandComplete(stationInfo);
                    mSourceNotifications.onCurrentStationChanged(stationInfo);
                    mSourceNotifications.onWaveBandChanged(stationInfo);
                    mSourceNotifications.onMetaDataChanged(metaInfo);
                    RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants
                            .INTERFACE_ID.INVALID);
                    break;

                default:
                    mSourceNotifications.onCurrentStationChanged(stationInfo);
                    mSourceNotifications.onMetaDataChanged(metaInfo);
                    mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "invalid DiaEngInterfaceId");
                    break;
            }
            RadioCommonInfo.getInstance().setCurrentStationInfo(stationInfo);
            RadioCommonInfo.getInstance().setCurrentMetaData(metaInfo);
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "programInfo is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method notified whenever Tuner's status is updated, such as when seek, scan,etc.
     *         are requested to HAL or completed.
     * @param  tunerState : tuner state change.
     */
    @Override
    public void onTunerStateChanged(int tunerState) {
        TraceLog.entryLog();
        super.onTunerStateChanged(tunerState);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "tunerState : " + tunerState);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_DIAG_LISTENER_TUNER_STATE_CHANGED, tunerState);
        if  (tunerState == RadioManager.TUNER_STATUS_IDLE) {
            RadioAudioManager.getRadioAudioManagerInstance()
                    .requestIgnoringVolumeChange(AudioModeManager.MUTE_OFF, mResultIgnoringVolumeChangeCallback);
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_FW_DIAG_LISTENER_TUNER_STATE_CHANGED_INVALID,
                    "invalid tuner diag status");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method notified whenever Tuner's use status is updated
     * @param  list : tuner use status.
     */
    @Override
    public void onTunerUseStateChanged(List<RadioManager.TunerUseStatus> list) {
        TraceLog.entryLog();
        super.onTunerUseStateChanged(list);
        List<TunerUseStatus> tunerUseStatusList = new ArrayList<>();
        for (RadioManager.TunerUseStatus tunerStatus : list) {
            tunerUseStatusList.add(RadioObjectConverter.getInstance().convertToTunerUseStatus(tunerStatus));
        }
        mLogUtility.info(RadioServiceDabLogIds.RADIO_FW_DIAG_LISTENER_TUNER_USE_STATE_CHANGED,
                tunerUseStatusList.size());
        mRadioDiagEngModeNotifications.onTunerUseStateChanged(tunerUseStatusList);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when vendor status changed.
     * @param type : vendor status type
     * @param params : vendor status params
     */
    @Override
    public void onVendorStatusChanged(int type, List<String> params) {
        TraceLog.entryLog();
        super.onVendorStatusChanged(type, params);
        List<String> vendorStatusList = new ArrayList<>(params);
        mLogUtility.info(RadioServiceDabLogIds.RADIO_FW_DIAG_LISTENER_TUNER_USE_STATE_CHANGED, vendorStatusList.size());
        mRadioDiagEngModeNotifications.onVendorStatusChanged(type, vendorStatusList);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to set RadioEngModeNotifications
     * @param  radioEngModeNotifications : instance of RadioEngModeNotifications
     */
    public void setRadioEngModeNotifications(RadioDiagEngModeNotifications radioEngModeNotifications) {
        mRadioEngModeNotifications = radioEngModeNotifications;
    }
}
