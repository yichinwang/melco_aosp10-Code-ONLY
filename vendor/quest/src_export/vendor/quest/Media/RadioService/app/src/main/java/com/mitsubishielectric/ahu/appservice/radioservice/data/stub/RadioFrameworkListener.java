/**
 * @file      RadioFrameworkListener.java
 * @brief     This is the stub class for callbacks from Radio Framework
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.preset.ProfileManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioDiagEngModeNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioLogoManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

/**
 * @brief Stub implementation class for callbacks from Radio Framework
 */
public class RadioFrameworkListener extends RadioTuner.Callback {

    /**
     * Member variable for keeping the instance of RadioFrameworkListener
     */
    private static RadioFrameworkListener sRadioFrameWorkListener;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;
    /**
     * Member variable for keeping the instance of SourceNotifications
     */
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the the instance of RadioDiagEngModeNotifications.
     */
    private RadioDiagEngModeNotifications mRadioEngModeNotifications;

    /**
     * Member variable for keeping the last mode in shared preference.
     */
    private SharedPreferences mLastModeSharedPref;

    /**
     * Member variable to store object of application context.
     */
    private Context mContext;

    /**
     * Member variable to store tunerStatus from onTunerStateChanged method.
     */
    private int mTunerStatus = RadioConstants.INVALID_VALUE;

    /**
     * Member variable to store seek progress status.
     */
    private int mTunerState = RadioManager.TUNER_STATUS_IDLE;

    /**
     * Member variable for keeping the instance of Handler
     */
    private Handler mRestoreHandler;

    /**
     * @brief This is the default constructor for RadioFrameworkListener.
     */
    private RadioFrameworkListener() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mRestoreHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * @brief  This method is called to get the RadioFrameworkListener instance
     * @return RadioFrameworkListener : returns the RadioFrameworkListener instance
     */
    public static synchronized RadioFrameworkListener getInstance() {
        TraceLog.entryLog();
        if (sRadioFrameWorkListener == null) {
            synchronized (RadioFrameworkListener.class) {
                if (sRadioFrameWorkListener == null) {
                    sRadioFrameWorkListener = new RadioFrameworkListener();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioFrameworkListener instance is not null");
        }
        TraceLog.exitLog();
        return sRadioFrameWorkListener;
    }

    /**
     * @brief  This method notified when the antenna is connected or disconnected.
     * @param  connected : antenna connection status
     */
    @Override
    public void onAntennaStateChange(boolean connected) {
        super.onAntennaStateChange(connected);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "onAntennaStateChange : " + connected);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_ANTENNA_CONNECTED, connected);
    }

    /**
     * @brief  This method notified when program info for the current program has changed.
     * @param  programInfo : current station details
     */
    @Override
    public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo programInfo) {
        TraceLog.entryLog();
        super.onCurrentProgramInfoChanged(programInfo);
        TraceLog.log(Log.INFO, RadioConstants.TAG, " onCurrentProgramInfoChanged");
        boolean initStatus = RadioCommonInfo.getInstance().isTunerInitConnectStatus();
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_CURRENT_STATION_CHANGED, initStatus);
        if (initStatus) {
            mSourceNotifications.onTunerInitialize();
            mRadioEngModeNotifications.onRadioConnected();
            if (programInfo != null
                    && (RadioCommonInfo.getInstance().getBandAmm() == RadioConstants.BAND_FM_AMM
                    || RadioCommonInfo.getInstance().getBandAmm() == RadioConstants.BAND_DAB_AMM)) {
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_LINK_STATUS);
                RadioCommonInfo.getInstance().setLinkStatus(programInfo.isServiceLink());
            }
            RadioCommonInfo.getInstance().setTunerInitConnectStatus(false);
        }
        if (RadioCommonInfo.getInstance().getSourceType() != RadioConstants.Band.NONE) {
            int interfaceId = RadioCommonInfo.getInstance().getFrameworkInterfaceId();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "interfaceId: " + interfaceId);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_INTERFACE_ID, interfaceId);
            if ((programInfo != null && RadioCommonInfo.getInstance().getSourceType() == programInfo.getBand())
                    || (programInfo != null && programInfo.isServiceLink()
                    && !RadioCommonInfo.getInstance().getAnnouncementStatus())) {
                int receptionStatus = RadioObjectConverter.getInstance().getReceptionStatus(programInfo);
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_RECEPTION_STATUS, receptionStatus);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "receptionStatus: " + receptionStatus);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "muteStatusFw: " + programInfo.isMuted()
                        + " tuneStatusFw: " + programInfo.isTuned() + "metadataFw: " + programInfo.getMetadata()
                        + " Service name " + programInfo.getServiceName());
                TraceLog.log(Log.INFO, RadioConstants.TAG, " programInfo: " + programInfo.toString());
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_CURRENT_PROGRAM_INFO, programInfo.toString());
                StationInfo stationInfo =
                        RadioObjectConverter.getInstance().convertToStationInfo(programInfo);
                stationInfo.setReception(receptionStatus);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "stationInfo : " + stationInfo.toString());
                mLogUtility.info(RadioServiceDabLogIds.FW_STATION_INFO, stationInfo.toString());
                StationInfo previousStationInfo = ProfileManager
                        .getProfileManagerInstance().getLastSavedStationInfo();
                TraceLog.log(Log.INFO, RadioConstants.TAG, "outside saving");
                if (previousStationInfo != null) {
                    if (stationInfo != null
                            && !RadioCommonInfo.getInstance().getSeekProgress()
                            && !RadioCommonInfo.getInstance().getFastSeekProgress()
                            && (stationInfo.getBandMode() != previousStationInfo.getBandMode()
                            || stationInfo.getFrequency() != previousStationInfo.getFrequency())
                            && !RadioCommonInfo.getInstance().getProfileSwitchedStatus()) {
                        //saving StationInfo to Profile.
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "saving new station info");
                        ProfileManager.getProfileManagerInstance().saveRadioStationInfo(stationInfo);
                    } else {
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "stationInfo is not Different");
                    }
                } else {
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "saving new station info for first time");
                    ProfileManager.getProfileManagerInstance().saveRadioStationInfo(stationInfo);
                }
                switch (interfaceId) {
                    case RadioConstants.INTERFACE_ID.SET_BAND:
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "getSourceType: "
                                + RadioCommonInfo.getInstance().getSourceType());
                        if ((RadioCommonInfo.getInstance().getSourceType() == stationInfo.getBandMode()
                                || stationInfo.isServiceLink())
                                && !RadioCommonInfo.getInstance().getAnnouncementStatus()) {
                            StationInfo waveBandStationInfo = stationInfo;
                            if (stationInfo.isServiceLink()) {
                                waveBandStationInfo.setBandMode(RadioCommonInfo.getInstance()
                                        .getSourceType());
                            }
                            mSourceNotifications.onWaveBandChanged(waveBandStationInfo);
                            mSourceNotifications.onCurrentStationChanged(stationInfo);
                            RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants
                                    .INTERFACE_ID.INVALID);
                        } else {
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "Band not changed");
                        }
                        break;

                    case RadioConstants.INTERFACE_ID.TUNE:
                    case RadioConstants.INTERFACE_ID.STEP:
                        mSourceNotifications.onCurrentStationChanged(stationInfo);
                        mSourceNotifications.onTuneComplete(stationInfo);
                        RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants
                                .INTERFACE_ID.INVALID);
                        break;

                    case RadioConstants.INTERFACE_ID.PRESET_TUNE:
                        mSourceNotifications.onWaveBandChanged(stationInfo);
                        mSourceNotifications.onCurrentStationChanged(stationInfo);
                        mSourceNotifications.onTuneComplete(stationInfo);
                        RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants
                                .INTERFACE_ID.INVALID);
                        break;

                    case RadioConstants.INTERFACE_ID.SEEK:
                    case RadioConstants.INTERFACE_ID.SCAN:
                    case RadioConstants.INTERFACE_ID.INIT:
                    case RadioConstants.INTERFACE_ID.SEEK_CANCEL:
                    case RadioConstants.INTERFACE_ID.SEEK_STOP:
                        mSourceNotifications.onCurrentStationChanged(stationInfo);
                        break;

                    default:
                        mSourceNotifications.onCurrentStationChanged(stationInfo);
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "invalid interface id");
                        mLogUtility.warn(RadioServiceLogIds.RADIO_FW_LISTENER_INVALID_INTERFACE_ID);
                        break;
                }
                if (stationInfo.isDabLink() || stationInfo.isFmLink()) {
                    mSourceNotifications.onCurrentStationChanged(stationInfo);
                }
                if (RadioCommonInfo.getInstance().getCurrentStationInfo() != null) {
                    int previousStationId = RadioCommonInfo.getInstance().getCurrentStationInfo()
                            .getStationLogoId();
                    if (stationInfo.getStationLogoId() != previousStationId) {
                        updateStationLogoImage(stationInfo);
                    }
                }
                mRestoreHandler.post(new RestoreRetryAtion(stationInfo));
                RadioCommonInfo.getInstance().setCurrentStationInfo(stationInfo);

            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "programInfo is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "RadioFrameworkListener onCurrentProgramInfoChanged programInfo");
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Invalid source type");
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_INVALID_SOURCE_TYPE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method notified when a station that can be switched by alternative station
     *         can not be found
     */
    @Override
    public void onFailedServiceChanged() {
        super.onFailedServiceChanged();
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "onFailedServiceChanged");
        if ((RadioServiceManager.getRadioServiceManagerInstance().getFm2Presence()
                != RadioConstants.fm2Proxy.FM2_PROXY_PRESENT)
                && (RadioCommonInfo.getInstance().isRadioSource())) {
            RadioBandManager.getInstance().requestScanStationList();
        }
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_SERVICE_CHANGE_FAILED);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method notified when metadata is updated for the current program.
     * @param  programInfo : current station metadata
     */
    @Override
    public void onMetadataChanged(RadioManager.ProgramInfo programInfo) {
        TraceLog.entryLog();
        super.onMetadataChanged(programInfo);
        if ((programInfo != null && RadioCommonInfo.getInstance().getSourceType() == programInfo.getBand())
                || (programInfo != null && programInfo.isServiceLink()
                && !RadioCommonInfo.getInstance().getAnnouncementStatus())) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "programInfo: " + programInfo.toString());
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_META_DATA_CHANGED_PROGRAM_INFO,
                    programInfo.toString());
            RadioMetadata radioMetadata = programInfo.getMetadata();
            if (radioMetadata != null) {
                MetaInfo metaInfo = RadioObjectConverter.getInstance()
                        .convertToRadioMetaInfo(programInfo);
                mSourceNotifications.onMetaDataChanged(metaInfo);
                RadioServiceManager.getRadioServiceManagerInstance()
                        .getPresetManagerInstance().updatePresetItem(metaInfo);
                if (RadioCommonInfo.getInstance().getCurrentMetaData() != null) {
                    int previousAlbumArtId = RadioCommonInfo.getInstance()
                            .getCurrentMetaData().getAlbumArtId();
                    if (metaInfo != null && metaInfo.getAlbumArtId() != previousAlbumArtId) {
                        updateAlbumArtImage(metaInfo);
                    }
                }
                RadioCommonInfo.getInstance().setCurrentMetaData(metaInfo);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "radioMetadata is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "RadioFrameworkListener onMetadataChanged radioMetadata");
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "programInfo is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioFrameworkListener onMetadataChanged programInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method notified for scan progress
     * @param  progress : scan progress status
     */
    @Override
    public void onScanProgress(int progress) {
        super.onScanProgress(progress);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "onScanProgress: " + progress);
        RadioCommonInfo.getInstance().setScanProgress(progress);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_SCAN_PROGRESS, progress);
        mSourceNotifications.onNotifyScanProgress(progress);
    }

    /**
     * @brief  This method notified when a station that can be switched by the alternative
     *         station is found
     * @param  programInfo : Current station metadata
     */
    @Override
    public void onServiceChanged(RadioManager.ProgramInfo programInfo) {
        super.onServiceChanged(programInfo);
        TraceLog.entryLog();
        if (programInfo != null) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "onServiceChanged : " + programInfo.toString());
            if (RadioCommonInfo.getInstance().getAnnouncementStatus()
                    && RadioCommonInfo.getInstance().getCurrentStationInfo().getId().getPhysicalid()
                    != RadioObjectConverter.getInstance().convertToStationInfo(programInfo).getId().getPhysicalid()) {
                RadioCommonInfo.getInstance().setCurrentStationInfo(RadioObjectConverter.getInstance()
                        .convertToStationInfo(programInfo));
            } else if (!RadioCommonInfo.getInstance().getAnnouncementStatus()) {
                mSourceNotifications.onCurrentStationChanged(RadioObjectConverter.getInstance()
                        .convertToStationInfo(programInfo));
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "In else case,Invalid value");
            }
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_SERVICE_CHANGE, programInfo.toString());
            TraceLog.entryLog();
        }
    }

    /**
     * @brief  This method notified while the station list scanning is completed.
     */
    @Override
    public void onStationListUpdated() {
        super.onStationListUpdated();
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_STATION_LIST_UPDATED);
        RadioFrameworkInterface.getInstance().onStationListUpdated();
    }

    /**
     * @brief  This method notified when the station list is updated
     * @param  list : updated station list
     */
    @Override
    public void onStationListUpdatedItem(List<RadioManager.ProgramInfo> list) {
        super.onStationListUpdatedItem(list);
        if (list != null) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "onStationListUpdatedItem : " + list.size());
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_STATION_LIST_UPDATED_ITEM, list.size());
            RadioFrameworkInterface.getInstance().onStationListUpdatedItem(list);
        } else {
            mLogUtility.info(mLogUtility.OBJECT_REFERENCE_IS_NULL,
                    "onStationListUpdatedItem list is null");
        }
    }

    /**
     * @brief  This method notified whenever Tuner's status is updated, such as when seek, scan,etc.
     *         are requested to HAL or completed
     * @param  tunerStatus : tuner status change
     */
    @Override
    public void onTunerStateChanged(int tunerStatus) {
        super.onTunerStateChanged(tunerStatus);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "tunerStatus : " + tunerStatus);
        mTunerStatus = tunerStatus;
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_TUNER_STATE_CHANGE, tunerStatus);
        int frameworkInterfaceId = RadioCommonInfo.getInstance().getFrameworkInterfaceId();
        switch (tunerStatus) {
            case RadioManager.TUNER_STATUS_IDLE:
                if (mTunerState == RadioManager.TUNER_STATUS_SEEK) {
                    RadioCommonInfo.getInstance().setSeekProgress(false);
                    RadioCommonInfo.getInstance().setFastSeekProgress(false);
                    //Seek Complete event
                    RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants
                            .ActiveButtonAction.NO_ACTION);
                    mTunerState = RadioManager.TUNER_STATUS_IDLE;
                }
                updateTunerState(frameworkInterfaceId);
                RadioCommonInfo.getInstance().setScanProgress(RadioConstants.ZERO_VALUE);
                break;

            case RadioManager.TUNER_STATUS_SEEK:
                mTunerState = RadioManager.TUNER_STATUS_SEEK;
                mSourceNotifications.onSeekComplete(RadioConstants.RequestResult
                        .REQUEST_RESULT_COMPLETE, RadioCommonInfo.getInstance()
                        .getCurrentStationInfo());
                break;

            default:
                TraceLog.log(Log.INFO, RadioConstants.TAG, "invalid tunerstatus");
                mLogUtility.warn(RadioServiceLogIds.RADIO_FW_LISTENER_TUNER_STATE_INVALID);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method notified whenever Tuner's getting error.
     * @param  error : Tuner error status
     */
    @Override
    public void onError(int error) {
        super.onError(error);
        if (error == RadioTuner.ERROR_HARDWARE_FAILURE) {
            mLogUtility.error(RadioServiceLogIds.RADIO_ERROR_HARDWARE_FAILURE, "RADIO_ERROR_HARDWARE_FAILURE " + error);
            mSourceNotifications.onRadioDisconnected();
        } else if (error == RadioTuner.ERROR_HARDWARE_RESTART) {
            mLogUtility.error(RadioServiceLogIds.RADIO_ERROR_HARDWARE_RESTART, "RADIO_ERROR_HARDWARE_RESTART " + error);
            // initialization with RadioFramework.
            RadioFrameworkInterface.getInstance().connectToTuner();
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "In else case,invalid value");
        }
    }

    /**
     * @brief  This method notified whenever Tuner's getting error.
     * @param  programSelector : Selected epg program
     * @param  list : EPG list info
     */
    @Override
    public void onCurrentEpgChanged(ProgramSelector programSelector, List<RadioManager.EpgInfo> list) {
        super.onCurrentEpgChanged(programSelector, list);
        mLogUtility.info(RadioServiceDabLogIds.RADIO_FWL_CRRNT_EPG_CHNGD);
        if (programSelector != null) {
            List<EpgInfo> epgList = RadioCommonInfo.getInstance().convertEpgList(list);
            RadioManager.ServiceId serviceId = RadioManager.ServiceId.createSelectorServiceId(programSelector);
            RadioManager.ServiceId currentServiceId = RadioCommonInfo.getInstance().getEpgServiceId();
            int reason = RadioCommonInfo.getInstance().isSameStation(serviceId, currentServiceId)
                    ? RadioConstants.EpgReason.EPG_UPDATE_REASON_EPG_INFOMATION :
                    RadioConstants.EpgReason.EPG_UPDATE_REASON_CURRENT_STATION;
            RadioCommonInfo.getInstance().setEpgServiceId(serviceId);
            mLogUtility.info(RadioServiceDabLogIds.RADIO_FWL_CRRNT_EPG_CHNGD_REASON, reason);
            mSourceNotifications.onCurrentEpgChanged(reason,
                    RadioCommonInfo.getInstance().getActiveStationInfo().getId(), epgList);
        }
    }

    /**
     * @brief  This method notified whenever Tuner's status is updated, such as when seek, scan,etc.
     *         are requested to HAL or completed
     * @param  frameworkInterfaceId : interface id.
     */
    private void updateTunerState(int frameworkInterfaceId) {
        TraceLog.entryLog();
        int seekResult = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_UPDATE_TUNER_STATE, frameworkInterfaceId);
        TraceLog.log(Log.INFO, RadioConstants.TAG,
                "updateTunerState frameworkInterfaceId " + frameworkInterfaceId);

        // Enable volume
        RadioAudioManager.getRadioAudioManagerInstance().enableVolumeChange();
        switch (frameworkInterfaceId) {

            case RadioConstants.INTERFACE_ID.SEEK:
                seekResult = RadioConstants.SeekResult.SEEK_RESULT_SUCCESS;
                break;

            case RadioConstants.INTERFACE_ID.SEEK_STOP:
                seekResult = RadioConstants.SeekResult.SEEK_RESULT_STOP;
                RadioCommonInfo.getInstance().setSeekProgress(false);
                RadioCommonInfo.getInstance().setFastSeekProgress(false);
                break;

            case RadioConstants.INTERFACE_ID.SEEK_CANCEL:
                seekResult = RadioConstants.SeekResult.SEEK_RESULT_CANCEL;
                RadioCommonInfo.getInstance().setSeekProgress(false);
                RadioCommonInfo.getInstance().setFastSeekProgress(false);
                break;

            case RadioConstants.INTERFACE_ID.SCAN:
                mSourceNotifications.onRequestScanStationListComplete(RadioConstants
                        .RequestResult.REQUEST_RESULT_COMPLETE, RadioConstants.DEFAULT_VALUE);
                int currentBand = RadioCommonInfo.getInstance().getCurrentStationInfo().getBandMode();
                int sortMode = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;
                if (currentBand == RadioConstants.Band.BAND_FM || currentBand == RadioConstants.Band
                        .BAND_AM) {
                    int region = RadioCommonInfo.getInstance()
                            .getRegionFromProxiCountryCode();
                    if (region == RadioConstants.Region.REGION_VENDOR_EUROPE
                            || region == RadioConstants.Region.REGION_VENDOR_AUSTRALIA) {
                        sortMode = RadioCommon.SORT_MODE_SERVICENAME;
                    } else {
                        mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL,
                                "In else case,invalid region");
                    }
                    mLogUtility.info(RadioServiceDabLogIds.RSM_FWL_UP_TUNE_STE, new Integer[]{region, sortMode});

                }
                List<StationInfo> stationInfoList = RadioFrameworkInterface.getInstance().getStationList(currentBand,
                        sortMode, RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, false);
                RadioCommonInfo.getInstance().setSortMode(RadioConstants.DEFAULT_INT);
                if (stationInfoList != null) {
                    mSourceNotifications.onUpdateStationList(stationInfoList.size());
                    mLogUtility.info(RadioServiceDabLogIds.RSM_FW_LISNER_UPDATE_STATION_LIST, stationInfoList.size());
                }
                break;

            default:
                TraceLog.log(Log.INFO, RadioConstants.TAG, "invalid frameworkInterfaceId");
                mLogUtility.warn(RadioServiceLogIds.RADIO_FW_LISTENER_FW_INTERFACE_ID_INVALID);
                break;
        }

        if (frameworkInterfaceId != RadioConstants.INTERFACE_ID.SCAN) {
            mSourceNotifications.onSeekComplete(seekResult, RadioCommonInfo.getInstance()
                    .getCurrentStationInfo());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to set sourceNotifications
     * @param  sourceNotifications : instance of SourceNotifications
     */
    public void setSourceNotifications(SourceNotifications sourceNotifications) {
        mSourceNotifications = sourceNotifications;
    }

    /**
     * @brief  This method is called to set RadioEngModeNotifications
     * @param  radioEngModeNotifications : instance of RadioEngModeNotifications
     */
    public void setRadioEngModeNotifications(RadioDiagEngModeNotifications radioEngModeNotifications) {
        mRadioEngModeNotifications = radioEngModeNotifications;
    }

    /**
     * @brief Method to analyse last mode and current station.
     * @param stationInfo : Instance of StationInfo.
     */
    private void restoreLastMode(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null) {
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_RESTORE_LAST_MODE,
                    stationInfo.getBandMode());
            mLastModeSharedPref = mContext.getSharedPreferences(RadioConstants.PREF_RADIO,
                    Context.MODE_PRIVATE);
            int lastFrequency = mLastModeSharedPref.getInt(RadioConstants.RADIO_KEY_FREQUENCY,
                    RadioConstants.DEFAULT_INT);
            int lastBand = mLastModeSharedPref.getInt(RadioConstants.RADIO_KEY_BAND,
                    RadioConstants.DEFAULT_INT);
            boolean isServiceLink = RadioCommonInfo.getInstance().getLinkStatus();
            String stationIdInfoString = mLastModeSharedPref
                    .getString(RadioConstants.RADIO_KEY_STATION_ID_INFO, RadioConstants.DEFAULT_STRING);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_RESTORE_LAST_MODE_LAST_FREQ_AND_BAND,
                    new Integer[]{lastFrequency, lastBand});
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_RESTORE_LAST_MODE_LINKING_STATUS,
                    isServiceLink);
            if (lastFrequency != RadioConstants.DEFAULT_INT || lastBand != RadioConstants.DEFAULT_INT
                    || !stationIdInfoString.equals(RadioConstants.DEFAULT_STRING)) {

                if (!RadioCommonInfo.getInstance().getIsLastModeRestored()) {
                    if (stationInfo.getBandMode() == lastBand) {
                        if (stationInfo.getBandMode() == RadioConstants.Band.BAND_AM
                                && RadioCommonInfo.getInstance().getAmSettingInfo() != null) {
                            if (stationInfo.getFrequency()
                                    < RadioCommonInfo.getInstance().getAmSettingInfo().getLowerFrequency()
                                    || stationInfo.getFrequency()
                                    > RadioCommonInfo.getInstance().getAmSettingInfo().getUpperFrequency()) {
                                //For correcting frequency if FW notifies frequency outside of range of current region.
                                RadioFrameworkInterface.getInstance()
                                        .tune(RadioConstants.Band.BAND_AM,
                                                RadioCommonInfo.getInstance().getAmSettingInfo().getLowerFrequency(),
                                                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
                            } else if (stationInfo.getFrequency() != lastFrequency) {
                                RadioFrameworkInterface.getInstance()
                                        .tune(RadioConstants.Band.BAND_AM,
                                                lastFrequency,
                                                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
                            } else {
                                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "last frequency is not same");
                            }
                        } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_FM
                                && RadioCommonInfo.getInstance().getFmSettingInfo() != null) {
                            if (stationInfo.getFrequency()
                                    < RadioCommonInfo.getInstance().getFmSettingInfo().getLowerFrequency()
                                    || stationInfo.getFrequency()
                                    > RadioCommonInfo.getInstance().getFmSettingInfo().getUpperFrequency()) {
                                //For correcting frequency if FW notifies frequency outside of range of current region.
                                RadioFrameworkInterface.getInstance()
                                        .tune(RadioConstants.Band.BAND_FM,
                                                RadioCommonInfo.getInstance().getFmSettingInfo().getLowerFrequency(),
                                                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
                            } else if (stationInfo.getFrequency() != lastFrequency) {
                                RadioFrameworkInterface.getInstance()
                                        .tune(RadioConstants.Band.BAND_FM,
                                                lastFrequency,
                                                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
                            } else {
                                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "last frequency is not same");
                            }
                        } else if ((stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB)
                                && (!stationIdInfoString.equals(convertStationIdInfoToJson(stationInfo
                                .getId()))) && (RadioCommonInfo.getInstance().getFrameworkInterfaceId()
                                != RadioConstants.INTERFACE_ID.PRESET_TUNE)
                                && (RadioCommonInfo.getInstance().getFrameworkInterfaceId() != RadioConstants
                                .INTERFACE_ID.TUNE) && !isServiceLink) {
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "tune last dab station");
                            stationIdInfoString = mLastModeSharedPref
                                    .getString(RadioConstants.RADIO_KEY_STATION_ID_INFO, RadioConstants.DEFAULT_STRING);
                            StationIdInfo stationIdInfo = convertJsonToStationIdInfo(stationIdInfoString);
                            RadioFrameworkInterface.getInstance().tune(stationIdInfo,
                                    RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
                        } else {
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "Last mode matches current station");
                            mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_LAST_MODE_MATCH);
                        }
                    } else {
                        //AMM is used to identify last source.
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "Last mode different lastBand - AMM_BAND_CHANGE");
                        saveLastMode(stationInfo);
                        mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_DIFFERENT_BAND_INTERFACE_SETBAND);
                    }
                } else {
                    mLogUtility.info(RadioServiceLogIds.RADIO_FWL_LAST_SAVED_STATION_ID, stationIdInfoString);
                    if ((lastFrequency != stationInfo.getFrequency()
                            || lastBand != stationInfo.getBandMode()
                            || !stationIdInfoString.equals(convertStationIdInfoToJson(stationInfo
                            .getId()))) && mTunerStatus != RadioManager.TUNER_STATUS_SEEK) {
                        saveLastMode(stationInfo);
                    } else {
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "Same station");
                        mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_SAME_STATION);
                    }
                }
            } else {
                if (stationInfo.getBandMode() == RadioConstants.Band.BAND_AM) {
                    if (RadioCommonInfo.getInstance().getAmSettingInfo().getLowerFrequency()
                            > stationInfo.getFrequency()) {
                        RadioFrameworkInterface.getInstance().tune(stationInfo.getBandMode(),
                                RadioCommonInfo.getInstance().getAmSettingInfo().getLowerFrequency(),
                                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
                    } else {
                        saveLastMode(stationInfo);
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "Valid station");
                    }
                } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_FM) {
                    if (RadioCommonInfo.getInstance().getFmSettingInfo().getLowerFrequency()
                            > stationInfo.getFrequency()) {
                        RadioFrameworkInterface.getInstance().tune(stationInfo.getBandMode(),
                                RadioCommonInfo.getInstance().getFmSettingInfo().getLowerFrequency(),
                                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
                    } else {
                        saveLastMode(stationInfo);
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "Valid station");
                    }
                } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB) {
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "saveLastMode DAB");
                    mLogUtility.info(RadioServiceLogIds.RESTORE_LAST_MODE_INITIAL_DAB_STATION_SAVE);
                    saveLastMode(stationInfo);
                } else {
                    mLogUtility.info(RadioServiceLogIds.RADIO_FW_LISTENER_RESTORE_LAST_MODE_INITIAL_INVALID_BAND);
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "Invalid lastBand");
                }
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo is null");
        }
        RadioCommonInfo.getInstance().setIsLastModeRestored(true);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save last playing information in DB.
     * @param stationInfo : Instance of StationInfo.
     */
    private void saveLastMode(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_SAVE_LAST_MODE, stationInfo.toString());
        SharedPreferences.Editor editor;
        editor = mLastModeSharedPref.edit();
        editor.putInt(RadioConstants.RADIO_KEY_FREQUENCY, stationInfo.getFrequency());
        editor.putInt(RadioConstants.RADIO_KEY_BAND, stationInfo.getBandMode());
        editor.putString(RadioConstants.RADIO_KEY_STATION_ID_INFO, convertStationIdInfoToJson(stationInfo.getId()));
        editor.apply();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to save the context.
     */
    public void setContext(Context context) {
        mContext = context;
    }

    /**
     * @brief  Method to convert json string into StationIdInfo.
     * @param  stationIdInfoString : Json string.
     * @return StationIdInfo : Instance of StationIdInfo.
     */
    private StationIdInfo convertJsonToStationIdInfo(String stationIdInfoString) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_JSON_TO_STATIONID, stationIdInfoString);
        StationIdInfo stationIdInfo = null;
        if (stationIdInfoString != null) {
            try {
                JSONObject jsonObject = new JSONObject(stationIdInfoString);
                stationIdInfo = new StationIdInfo();
                stationIdInfo.setBand(jsonObject.getInt(RadioConstants.RADIO_KEY_BAND));
                stationIdInfo.setLogicalid(jsonObject.getLong(RadioConstants.RADIO_KEY_LOGICAL_ID));
                stationIdInfo.setLogicalidtype(jsonObject.getInt(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE));
                stationIdInfo.setPhysicalid(jsonObject.getLong(RadioConstants.RADIO_KEY_PHYSICAL_ID));
                stationIdInfo.setPhysicalidtype(jsonObject.getInt(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE));
            } catch (JSONException e) {
                TraceLog.exceptionLog("JSONException : ", e);
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Null stationIdInfoString");
        }
        TraceLog.exitLog();
        return stationIdInfo;
    }

    /**
     * @brief  Method to convert StationIdInfo to json string.
     * @param  stationIdInfo : Instance of StationIdInfo.
     * @return String : Json string.
     */
    private String convertStationIdInfoToJson(StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_STATIONID_TO_JSON, stationIdInfo.toString());
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(RadioConstants.RADIO_KEY_BAND, stationIdInfo.getBand());
            jsonObject.put(RadioConstants.RADIO_KEY_LOGICAL_ID, stationIdInfo.getLogicalid());
            jsonObject.put(RadioConstants.RADIO_KEY_LOGICAL_ID_TYPE, stationIdInfo.getLogicalidtype());
            jsonObject.put(RadioConstants.RADIO_KEY_PHYSICAL_ID, stationIdInfo.getPhysicalid());
            jsonObject.put(RadioConstants.RADIO_KEY_PHYSICAL_ID_TYPE, stationIdInfo.getPhysicalidtype());
        } catch (JSONException e) {
            TraceLog.exceptionLog("JSONException : ", e);
        }
        TraceLog.exitLog();
        return jsonObject.toString();
    }

    /**
     * @brief Method used to update station logo image of current station
     * @param stationInfo : Current station info
     */
    private void updateStationLogoImage(StationInfo stationInfo) {
        TraceLog.entryLog();
        int stationLogoId = stationInfo.getStationLogoId();
        mLogUtility.warn(RadioServiceLogIds.STATION_LOGO_ID,
                "updateAlbumArtImage:" + stationLogoId);
        Bitmap stationLogo = RadioFrameworkInterface.getInstance()
                .getStationLogoImage(stationLogoId);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "stationLogo" + stationLogo);
        if (stationLogo != null) {
            RadioLogoManager.getInstance().saveImageLogo(stationLogo);
            Bitmap albumArt = RadioLogoManager.getInstance().getImageBitmap();
            if (albumArt != null) {
                stationInfo.setStationLogoBitmap(albumArt);
                mSourceNotifications.onStationLogoChanged(stationInfo);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update album art of current station
     * @param metaInfo : Current metadata info
     */
    private void updateAlbumArtImage(MetaInfo metaInfo) {
        TraceLog.entryLog();
        int albumArtId = metaInfo.getAlbumArtId();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "getAlbumArtId: " + metaInfo.getAlbumArtId());
        String fileName =
                RadioConstants.DAB_ALBUM_ART_NAME + albumArtId + RadioConstants.FORMAT_JPG;
        mLogUtility.warn(RadioServiceLogIds.ALBUM_ART_ID, "updateAlbumArtImage:" + albumArtId);
        if (albumArtId >= 1) {
            Bitmap albumArt = RadioFrameworkInterface.getInstance()
                    .getAlbumArtImage(albumArtId);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "albumArt: " + albumArt);
            if (albumArt != null) {
                RadioLogoManager.getInstance().saveImageLogo(albumArt);
                Bitmap albumArtBitmap = RadioLogoManager.getInstance().getImageBitmap();
                if (albumArtBitmap != null) {
                    metaInfo.setAlbumArtBitmap(albumArtBitmap);
                }
            } else {
                albumArtId = RadioConstants.ALBUMART_INVALID_IMAGE;
                RadioLogoManager.getInstance().deleteImageLogo(fileName);
            }
        } else {
            albumArtId = RadioConstants.ALBUMART_INVALID_IMAGE;
            RadioLogoManager.getInstance().deleteImageLogo(fileName);
        }
        metaInfo.setAlbumArtId(albumArtId);
        mSourceNotifications.onAlbumArtChanged(metaInfo);
        TraceLog.exitLog();
    }


    /**
     * @brief Class for handling runnable method.
     */
    private class RestoreRetryAtion implements Runnable {

        /**
         * Member to store Stationinfo.
         */
        private StationInfo mStationinfo;

        /**
         * Member variable for keeping the retry count.
         */
        private int mRetryCount;

        /**
         * Member variable for keeping the delay time.
         */
        private int mDelay = 1000;


        /**
         * @brief This is the default constructor for KeyRetryAction.
         */
        public RestoreRetryAtion(StationInfo stationInfo) {
            mStationinfo = stationInfo;
            mRetryCount = RadioConstants.ZERO_VALUE;
        }

        /**
         * @brief This method is called when the handler is started.
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            if (RadioCommonInfo.getInstance().getAmSettingInfo() == null
                    && RadioCommonInfo.getInstance().getFmSettingInfo() == null
                    && mRetryCount < RadioConstants.THREE_VALUE) {
                mRestoreHandler.postDelayed(RestoreRetryAtion.this, mDelay);
                mRetryCount++;
                mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_RETRY_COUNT, mRetryCount);
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_RESTORE_LAST_MODE);
                restoreLastMode(mStationinfo);
            }
            TraceLog.exitLog();
        }
    }
}
