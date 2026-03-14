/**
 * @file      RadioFrameworkInterface.java
 * @brief     This is the class which interact with the Radio Framework.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.TAG;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ZERO_VALUE;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.util.ArrayMap;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.ProgramInfo;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager.TunerUseStatus;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTunerDiag;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.preset.ProfileManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.DabManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioDiagEngModeNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioLogoManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SettingsValueConstants;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DeviceReadData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.VenderInfo;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

/**
 * @brief This class contains all the API of RadioFramework. All the communication with
 *        RadioFramework will be happened through this class.
 */
public class RadioFrameworkInterface implements IRadioFrameworkInterface,
        RadioAnnouncement.onAnnouncementUpdatedListener {

    /**
     * Constant for error message if RadioManger or RadioTunerDiag instance is null.
     */
    private static final String RADIO_DIAG_ERROR_MSG = "RadioManager and RadioTunerDiag null";

    /**
     * Constant for error message if RadioTuner .
     */
    private static final String LOG_CONSTANT_RADIO_TUNER = "mRadioTuner";

    /**
     * Constant for error message  Not Null .
     */
    private static final String LOG_CONSTANT_NOT_NULL = "Not Null";

    /**
     * Constant for error message RadioTuner is null.
     */
    private static final String LOG_CONSTANT_RADIO_TUNER_NULL = "mRadioTuner is null";

    /**
     * Constant for error message if RadioManger or RadioTunerDiag object is null.
     */
    private static final String RADIO_DIAG_OBJECT_ERROR_MSG = "mRadioManager and mRadioTunerDiag";

    /**
     * Constant for error message if RadioManger or RadioTuner instance is null.
     */
    private static final String RADIO_MANAGER_ERROR_MSG = "RadioManager and RadioTuner null";

    /**
     * Constant for error message if RadioManger or RadioTuner object is null.
     */
    private static final String RADIO_MANAGER_OBJECT_ERROR_MSG = "mRadioManager and mRadioTuner";

    /**
     * Constant for error message for unspecified region.
     */
    private static final String UNSPECIFIED_REGION_ERROR_MESSAGE = "Unspecified region, else case";

    /**
     * Constant for error message if RadioManger or RadioTuner object is null.
     */
    private static final String LOG_FREQUENCY = " frequency: ";

    /**
     * Constant for error message if Invalid announcementList size.
     */
    private static final String LOG_INVALID_ANNOUNCEMENT_LIST_SIZE = "Invalid announcementList size";


    /**
     * Constant for Log string.
     */
    private static final String LOG_COMBINED_STATUS = "combineStatus: ";


    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    private static RadioFrameworkInterface sRadioFrameWorkInstance;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of RadioTuner.
     */
    private RadioTuner mRadioTuner;

    /**
     * Member variable for keeping the instance of RadioTunerDiag.
     */
    private RadioTunerDiag mRadioTunerDiag;

    /**
     * Member variable for keeping the instance of Handler for openSession() API.
     */
    private final Handler mRadioHandler = new Handler();

    /**
     * Member variable for keeping the instance of Handler for openDiagSession() API.
     */
    private final Handler mRadioDiagHandler = new Handler();

    /**
     * Member variable for keeping the instance of Handler Thread.
     */
    private HandlerThread mRadioConfigHandlerThread
            = new HandlerThread(RadioConstants.RADIO_CONFIG_HANDLER_THREAD_NAME);

    /**
     * Handler to control radio tuner value configuration.
     */
    private Handler mRadioConfigHandler;

    /**
     * Member variable for keeping the instance of RadioManager.
     */
    private RadioManager mRadioManager;

    /**
     * Member variable for keeping the station list.
     */
    private List<RadioManager.ProgramInfo> mStationList;

    /**
     * Member variable for keeping the instance of SourceNotifications
     */
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of ServiceId.
     */
    private RadioManager.ServiceId mServiceId;

    /**
     * Member variable for keeping the status of announcement type.
     */
    private int mAnnouncementType = RadioConstants.INVALID_VALUE;

    /**
     * Member variable for keeping the instance of context.
     */
    private Context mContext;

    /**
     * Member variable for keeping status of playing announcement.
     */
    private boolean mIsAnnouncementPlaying;

    /**
     * Member variable for keeping status of pending announcement.
     */
    private boolean mIsAnnouncementPending;

    /**
     * Member variable for keeping the last playing announcement info.
     */
    private AnnouncementInfo mPlayingAnnouncement;

    /**
     * Member variable for keeping the last pending announcement info.
     */
    private AnnouncementInfo mPendingAnnouncement;

    /**
     * Member variable for keeping the instance of RadioDiagEngModeNotifications
     */
    private RadioDiagEngModeNotifications mRadioEngModeNotifications;

    /**
     * Member variable for keeping the list of ignored announcements
     */
    private List<AnnouncementInfo> mIgnoredAnnouncementList = new ArrayList<>();

    /**
     * Member variable for synchronous processing
     */
    private final Object mLock = new Object();

    /**
     * @brief Service connection object for RadioTuner.
     */
    private ServiceConnection mRadioTunerConnection = new ServiceConnection() {

        /**
         * @brief Service connected callback from RadioFramework.
         * @param name : Name of the component.
         * @param service : Service object.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            RadioCommonInfo.getInstance().setServiceConnectionStatus(true);
            int bindStatus = mRadioManager.setBinder(service);
            int setBroadcastPropertyStatus = mRadioManager.setBroadcastProperties(getBroadcastProperties());
            TraceLog.log(Log.INFO, RadioConstants.TAG, "bindStatus: " + bindStatus);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SERVICE_CONNECTED,
                    new Integer[]{bindStatus, setBroadcastPropertyStatus});
            connectToTuner();
            TraceLog.exitLog();
        }

        /**
         * @brief Service disconnected callback for RadioFramework.
         * @param name : Name of the component.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "onServiceDisconnected: " + name);
            if (mContext != null && mRadioTunerConnection != null) {
                mContext.unbindService(mRadioTunerConnection);
            }
            if (mRadioEngModeNotifications != null) {
                mRadioEngModeNotifications.onRadioDisconnected();
            }
            RadioCommonInfo.getInstance().setServiceConnectionStatus(false);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SERVICE_DISCONNECTED);
        }
    };

    /**
     * @brief This is the default constructor for RadioFrameworkInterface.
     */
    private RadioFrameworkInterface() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method is called to get the RadioFrameworkInterface instance
     * @return RadioFrameworkInterface : Returns the RadioFrameworkInterface instance
     */
    public static synchronized RadioFrameworkInterface getInstance() {
        TraceLog.entryLog();
        if (sRadioFrameWorkInstance == null) {
            synchronized (RadioFrameworkInterface.class) {
                if (sRadioFrameWorkInstance == null) {
                    sRadioFrameWorkInstance = new RadioFrameworkInterface();
                }
            }
        }
        TraceLog.exitLog();
        return sRadioFrameWorkInstance;
    }

    /**
     * @brief This method is called to Radio Framework when the MelcoTuner is not needed to make
     *         hardware resources available to others.
     */
    @Override
    public void close() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.TUNER_CLOSE_BEFORE_SYNC);
        synchronized (mLock) {
            mLogUtility.info(RadioServiceDabLogIds.TUNER_CLOSE_INSIDE_SYNC);
            if (RadioCommonInfo.getInstance().getDiagEngModeStatus()
                    != RadioConstants.DiagMode.DIAG_MODE_OFF) {
                int status = endDiagEngineeringMode(RadioCommonInfo.getInstance().getDiagEngModeStatus());
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_END_DIAG_ENG_MODE, status);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "RADIO_FW_END_DIAG_ENG_MODE: " + status);
                RadioCommonInfo.getInstance().setDiagEngModeStatus(RadioConstants.DiagMode.DIAG_MODE_OFF);
            }
            if (RadioCommonInfo.getInstance().getPhaseDiversityStatus()
                    == RadioConstants.PhaseDiversityType.PHASEDIVERSITY_TYPE_OFF) {
                int status = setPhaseDiversity(RadioConstants.PhaseDiversityType.PHASEDIVERSITY_TYPE_AUTO);
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_PHASE_DIVERSITY_AUTO, status);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "RADIO_FW_PHASE_DIVERSITY_AUTO: " + status);
            }
            if (mRadioTuner != null) {
                mRadioTuner.close();
                mRadioTuner = null;
            }

            if (mRadioTunerDiag != null) {
                mRadioTunerDiag.close();
                mRadioTunerDiag = null;
            }

            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INF_CLOSE, "RadioFW interface closed");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to change the radio wave band.
     * @param  band : band name
     * @return int : returns the set band status.
     */
    @Override
    public int setBand(int band) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_BAND, band);
        int status = RadioConstants.INVALID_VALUE;
        if (mRadioManager != null && mRadioTuner != null) {
            // Set the interface id for identifying the last API called.
            RadioCommonInfo.getInstance().setFrameworkInterfaceId(
                    RadioConstants.INTERFACE_ID.SET_BAND);
            RadioCommonInfo.getInstance().setBandChangeStatus(true);
            if (!RadioCommonInfo.getInstance().getLinkStatus()) {
                status = mRadioTuner.setBand(band);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Linking");
            }
            RadioCommonInfo.getInstance().setLinkStatus(false);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_BAND_STATUS, status);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is called to tune a frequency
     * @param  band : radio band name
     * @param  frequency : frequency to which the station to be tuned
     * @param  muteType : mute type on/off
     * @return int : returns the tune call status
     */
    @Override
    public int tune(int band, int frequency, int muteType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + LOG_FREQUENCY + frequency + " muteType : " + muteType);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_PARAMS,
                new Integer[]{band, frequency, muteType});
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioManager != null && mRadioTuner != null) {
            if (RadioCommonInfo.getInstance().getAnnouncementStatus()) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "tune getAnnouncementStatus");
                if (frequency != RadioCommonInfo.getInstance().getPsFrequency()) {
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "tune requestChangeBand");
                    RadioServiceManager.getRadioServiceManagerInstance().announcementBandChange(band);
                }
                RadioCommonInfo.getInstance().setPsServiceId(null);
                RadioCommonInfo.getInstance().setPsFrequency(frequency);
                RadioCommonInfo.getInstance().setPsBand(band);
                status = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
            } else {
                status = mRadioTuner.tune(band, frequency, muteType);
                int currentBand = RadioCommonInfo.getInstance().getSourceType();
                int previousBand = RadioCommonInfo.getInstance().getPreviousRadioBand();
                TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status
                        + "currentBand: " + currentBand);
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_STATUS_BAND,
                        new Integer[]{status, currentBand});
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_PREVIOUS_BAND, previousBand);
                // tune() API is called while tap on the preset button and tune button in direct tune.
                // Callbacks triggered to HMI are different in these use cases.
                // So different ids are set to identify the callback need to be triggered to HMI.
                if ((currentBand == band) && (previousBand != currentBand)) {
                    RadioCommonInfo.getInstance().setFrameworkInterfaceId(
                            RadioConstants.INTERFACE_ID.PRESET_TUNE);
                    RadioCommonInfo.getInstance().setPreviousRadioBand(currentBand);
                } else if (RadioCommonInfo.getInstance().getFrameworkInterfaceId()
                        != RadioConstants.INTERFACE_ID.PRESET_TUNE) {
                    RadioCommonInfo.getInstance().setFrameworkInterfaceId(
                            RadioConstants.INTERFACE_ID.TUNE);
                } else {
                    mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_INTERFACE_ID_NOT_SET);
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is called to tune a service id.
     * @param  stationIdInfo : stationIdInfo id for tuning.
     * @param  muteType : mute type on/off.
     * @return int : returns the tune call status.
     */
    @Override
    public int tune(StationIdInfo stationIdInfo, int muteType) {
        TraceLog.entryLog();
        int status = RadioCommon.STATUS_NO_INIT;
        if (mRadioManager != null && mRadioTuner != null && stationIdInfo != null) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "stationIdInfo info  latest : "
                    + stationIdInfo + " muteType: " + muteType);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_STATION_ID, stationIdInfo.toString());
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_MUTE_TYPE, muteType);
            int band = stationIdInfo.getBand();
            long logicalId = stationIdInfo.getLogicalid();
            int logicalIdType = stationIdInfo.getLogicalidtype();
            long physicalId = stationIdInfo.getPhysicalid();
            int physicalIdType = stationIdInfo.getPhysicalidtype();
            RadioManager.ServiceId serviceId = new RadioManager.ServiceId(
                    band, logicalId, logicalIdType, physicalId, physicalIdType);
            int currentBand = RadioCommonInfo.getInstance().getSourceType();
            int previousBand = RadioCommonInfo.getInstance().getPreviousRadioBand();
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_CURRENT_BAND_PREVIOUS_BAND,
                    new Integer[]{currentBand, previousBand});
            if ((currentBand == band) && (previousBand != currentBand)) {
                RadioCommonInfo.getInstance().setFrameworkInterfaceId(
                        RadioConstants.INTERFACE_ID.PRESET_TUNE);
                RadioCommonInfo.getInstance().setPreviousRadioBand(currentBand);
            } else if (RadioCommonInfo.getInstance().getFrameworkInterfaceId()
                    != RadioConstants.INTERFACE_ID.PRESET_TUNE) {
                RadioCommonInfo.getInstance().setFrameworkInterfaceId(
                        RadioConstants.INTERFACE_ID.TUNE);
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_INTERFACE_ID_NOT_SET);
            }
            // tune() API is called while tap on the preset button and tune button in direct tune.
            // Callbacks triggered to HMI are different in these use cases.
            // So different ids are set to identify the callback need to be triggered to HMI.
            status = tune(serviceId, muteType);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                    + " logicalId : " + logicalId + " physicalId" + physicalId
                    + " logicalIdType :" + logicalIdType
                    + " physicalIdType :" + physicalIdType + RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_INFO,
                    new Integer[]{band, logicalIdType, physicalIdType, status});
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_INFO_ID,
                    new Double[]{(double) logicalId, (double) physicalId});
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to tune a service id.
     * @param  serviceId : serviceId id for tuning.
     * @param  muteType : mute type on/off.
     * @return int : returns the tune call status.
     */
    @Override
    public int tune(RadioManager.ServiceId serviceId, int muteType) {
        int status = RadioCommon.STATUS_NO_INIT;
        if (mRadioManager != null && mRadioTuner != null) {
            if (RadioCommonInfo.getInstance().getAnnouncementStatus()) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "tune getAnnouncementStatus");
                if (!RadioCommonInfo.getInstance().isSameStation(serviceId,
                        RadioCommonInfo.getInstance().getPsServiceId())) {
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "tune requestChangeBand");
                    RadioServiceManager.getRadioServiceManagerInstance().announcementBandChange(serviceId.getBand());
                }
                RadioCommonInfo.getInstance().setPsServiceId(serviceId);
                RadioCommonInfo.getInstance().setPsFrequency(RadioConstants.INVALID_VALUE);
                RadioCommonInfo.getInstance().setPsBand(serviceId.getBand());
                status = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
            } else {
                mLogUtility.info(RadioServiceLogIds.TUNE_API_PARAMETERS,
                        serviceId + " " + muteType);
                status = mRadioTuner.tune(serviceId, muteType);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "tune status: " + status);
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SERVICE_ID_TUNE_STATUS, status);
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        return status;
    }

    /**
     * @brief This method is called to tune a program
     * @param  selector : instance of MelcoProgramSelector
     * @return int : returns the tune call status
     */
    @Override
    public int tune(int selector) {
        return 0;
    }

    /**
     * @brief This method is called to seek the next/prev available stations
     * @param  direction : direction to which the seek wil be performed either next or previous
     * @param  skipSubChannel : skip sub channels when the configuration currently selected
     *                         supports sub channel (e.g HD Radio). N/A otherwise
     * @param  startFrequencyKhz : starting frequency for seeking
     * @return int : returns the seek call status
     */
    @Override
    public int seek(int direction, boolean skipSubChannel, int startFrequencyKhz) {
        TraceLog.log(Log.INFO, RadioConstants.TAG, "direction: " + direction + " skipSubChannel: "
                + skipSubChannel + " startFrequencyKhz: " + startFrequencyKhz);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SEEK_PARAMS,
                new Integer[]{direction, startFrequencyKhz});
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SEEK_SKIP_SUB_CHANNEL, skipSubChannel);
        int status = RadioCommon.STATUS_NO_INIT;
        if (mRadioManager != null && mRadioTuner != null) {
            status = mRadioTuner.seek(direction, skipSubChannel, startFrequencyKhz);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SEEK_STATUS, status);
            RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants.INTERFACE_ID.SEEK);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        return status;
    }

    /**
     * @brief This method is called to scan through the stations until the user stop the scanning
     * @param  band : radio band
     * @param  tunerType : tuner scan type
     * @return int : returns the scan call status
     */
    @Override
    public int scan(int band, int tunerType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + RadioConstants.TAG_TUNER_TYPE + tunerType);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SCAN_PARAMS, new Integer[]{band, tunerType});
        int status = RadioCommon.STATUS_NO_INIT;
        if (mRadioManager != null && mRadioTuner != null) {
            status = mRadioTuner.scan(band, tunerType);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SCAN_STATUS, status);
            RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants.INTERFACE_ID.SCAN);
            RadioCommonInfo.getInstance().setStationList(null, band);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is called to step through the stations irrespective of the station
     *         can be played or no reception
     * @param  direction : direction to which the seek wil be performed either next or previous
     * @param  skipSubChannel : skip sub channels when the configuration currently selected
     *                         supports sub channel (e.g HD Radio). N/A otherwise
     * @param  startFrequencyKhz : starting frequency for skipping
     * @param  stepSize : value of rotary for next/previous directions
     * @return int : returns the step call status
     */
    @Override
    public int step(int direction, boolean skipSubChannel, int startFrequencyKhz, int stepSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "direction: " + direction + " skipSubChannel: "
                + skipSubChannel + " startFrequencyKhz: " + startFrequencyKhz + " stepSize :" + stepSize);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_STEP_PARAMS,
                new Integer[]{direction, startFrequencyKhz, stepSize});
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_STEP_SKIP_SUB_CHANNEL, skipSubChannel);
        int status = RadioCommon.STATUS_NO_INIT;
        if (mRadioManager != null && mRadioTuner != null) {
            status = mRadioTuner.step(direction, skipSubChannel, startFrequencyKhz, stepSize);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_STEP_STATUS, status);
            RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants.INTERFACE_ID.STEP);
            RadioCommonInfo.getInstance().setFindLowestHighlightIndexStatus(true);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *          seeking will be cancelled and the station at the start of the seek will be tuned
     * @param  cancelType : Type of seek cancel, two types are:
     *                       CANCEL_TYPE_CANCEL: station at the start of the seek will be tuned.
     *                       CANCEL_TYPE_STOP: last detected station will be tuned.
     * @return int : returns the cancel seek status.
     */
    @Override
    public int cancelSeek(int cancelType) {
        TraceLog.entryLog();
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        // Disabling swc long press.
        RadioCommonInfo.getInstance().setSwcFastSeekStatus(false);
        RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants.ActiveButtonAction.NO_ACTION);
        if (mRadioManager != null && mRadioTuner != null) {
            status = mRadioTuner.cancel(cancelType);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_CANCEL_SEEK, status);
            if (cancelType == RadioConstants.CancelType.CANCEL_TYPE_CANCEL) {
                RadioCommonInfo.getInstance()
                        .setFrameworkInterfaceId(RadioConstants.INTERFACE_ID.SEEK_CANCEL);
            } else {
                RadioCommonInfo.getInstance()
                        .setFrameworkInterfaceId(RadioConstants.INTERFACE_ID.SEEK_STOP);
            }

        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Radio Manager and RadioTuner null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to cancel the station scan and when this method is called
     *          scanning will be cancelled and the station tuned after scan cancel depends on the
     *          parameter passed.
     * @param  cancelType : Type of scan cancel, two types are:
     *                       CANCEL_TYPE_CANCEL: station at the start of the scan will be tuned
     *                       CANCEL_TYPE_STOP: last detected station will be tuned
     *
     * @return int : returns the cancel scan status
     */
    @Override
    public int cancelScan(int cancelType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "cancelType : " + cancelType);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_CANCEL_SCAN_TYPE, cancelType);
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioManager != null && mRadioTuner != null) {
            status = mRadioTuner.cancel(cancelType);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_CANCEL_SCAN, status);
            if (status == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                RadioCommonInfo.getInstance().setScanProgress(RadioConstants.ZERO_VALUE);
                mSourceNotifications.onRequestScanStationListCancel();
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  This method is called to get the program list.
     * @param  band : Band name.
     * @param  sortMode : List sorting mode. sorting can be based on frequency,pty code, service id
     *                   and service name.
     * @param  orderMode : List sorting order,the order are ascending and descending.
     * @param  isSortOrderChanged : status of sort order change.
     * @return List : Returns the station list.
     */
    @Override
    public synchronized List<StationInfo> getStationList(int band, int sortMode,
                                                         int orderMode, boolean isSortOrderChanged) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + " sortMode: " + sortMode + " orderMode: " + orderMode);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_STATION_LIST_BAND,
                new Integer[]{band, sortMode, orderMode});
        ArrayList<StationInfo> stationInfoList = null;

        stationInfoList = new ArrayList<>();
        if (mRadioManager != null && mRadioTuner != null) {
            if (mStationList != null && !mStationList.isEmpty()) {
                mStationList.clear();
            }
            boolean combineStatus = isCombine(band);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND
                    + LOG_COMBINED_STATUS + combineStatus);
            List<ProgramInfo> mFwStationList = RadioCommonInfo.getInstance().getFwStationList();
            mLogUtility.info(RadioServiceDabLogIds.RSM_FW_LISNER_GET_STATION_LIST_SORT_ORDER, isSortOrderChanged);
            if (isSortOrderChanged && mFwStationList != null) {
                mStationList = sortStationList(mFwStationList, band, sortMode, orderMode, combineStatus);
            } else {
                mStationList = getStationListFromFramework(band, sortMode, orderMode, combineStatus);
            }
            if (mStationList != null) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "mStationListSize: " + mStationList.size());
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_GET_STATION_LIST_SIZE, mStationList.size());
                for (RadioManager.ProgramInfo programInfo : mStationList) {
                    RadioManager.ServiceId serviceId = programInfo.getServiceId();
                    int serviceIdBand = serviceId.getBand();
                    long logicalId = serviceId.getLogicalId();
                    int logicalIdType = serviceId.getLogicalIdType();
                    long physicalId = serviceId.getPhysicalId();
                    int physicalIdType = serviceId.getPhysicalIdType();
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "serviceIdBand: " + serviceIdBand
                            + " logicalId: " + logicalId + " physicalId:" + physicalId
                            + " logicalIdType:" + logicalIdType
                            + " physicalIdType:" + physicalIdType);
                    StationIdInfo stationIdInfo = new StationIdInfo();
                    stationIdInfo.setBand(serviceIdBand);
                    stationIdInfo.setLogicalid(logicalId);
                    stationIdInfo.setLogicalidtype(logicalIdType);
                    stationIdInfo.setPhysicalid(physicalId);
                    stationIdInfo.setPhysicalidtype(physicalIdType);
                    int bandMode = programInfo.getBand();
                    int stationComponentType = programInfo.getDabSCIdSType();
                    String componentShortLabel = programInfo.getMetadata()
                            .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT);
                    String componentLabel = programInfo.getMetadata()
                            .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME);
                    int dabServiceId = programInfo.getBroadcastId();
                    String serviceName = programInfo.getServiceName();
                    String serviceShortName = programInfo.getServiceShortName();

                    TraceLog.log(Log.INFO, RadioConstants.TAG, "dab_station_info : "
                            + "serviceName: " + serviceName + "stationComponentType: "
                            + stationComponentType + "ComponentLabel : " + componentLabel
                            + "ComponentShortLabel: " + componentShortLabel + "dabServiceId"
                            + dabServiceId + "serviceShortName" + serviceShortName);
                    StationIdInfo stationIdInfoForDab = new StationIdInfo();
                    if (bandMode == RadioConstants.Band.BAND_DAB) {
                        RadioManager.ServiceId primaryServiceId = programInfo.getPrimaryServiceId();
                        stationIdInfoForDab.setBand(primaryServiceId.getBand());
                        stationIdInfoForDab.setLogicalid(primaryServiceId.getLogicalId());
                        stationIdInfoForDab.setLogicalidtype(primaryServiceId.getLogicalIdType());
                        stationIdInfoForDab.setPhysicalid(primaryServiceId.getPhysicalId());
                        stationIdInfoForDab.setPhysicalidtype(primaryServiceId.getPhysicalIdType());
                    }
                    DabComponentInfo dabComponentInfo = new DabComponentInfo();
                    dabComponentInfo.setSCIdSType(stationComponentType);
                    dabComponentInfo.setLabel(componentLabel);
                    dabComponentInfo.setShortLabel(componentShortLabel);
                    dabComponentInfo.setPrimaryId(stationIdInfoForDab);
                    DabServiceInfo dabServiceInfo = new DabServiceInfo();
                    dabServiceInfo.setId(dabServiceId);
                    dabServiceInfo.setLabel(serviceName);
                    dabServiceInfo.setShortLabel(serviceShortName);
                    EnsembleInfo ensembleInfo = new EnsembleInfo();
                    ensembleInfo.setName(programInfo.getEnsembleName());
                    ensembleInfo.setId(programInfo.getEnsembleId());
                    String genreName = DatabaseManager.getDatabaseManagerInstance()
                            .getPtyInfo(programInfo.getPtyCode()).getGenre();
                    int frequency = programInfo.getFrequency();
                    int signalStrength = programInfo.getSignalStrength();
                    boolean trafficProgram = programInfo.isTrafficProgram();
                    boolean trafficAnnouncementActive = programInfo.isTrafficAnnouncementActive();
                    TraceLog.log(Log.INFO, RadioConstants.TAG, " bandMode: " + bandMode
                            + "frequency: " + frequency + " genreName: " + genreName
                            + " signalStrength: " + signalStrength + "trafficProgram: " + trafficProgram
                            + "trafficAnnouncement: " + trafficAnnouncementActive);
                    StationInfo stationInfo = new StationInfo();
                    stationInfo.setBandMode(bandMode);
                    stationInfo.setFrequency(frequency);
                    stationInfo.setStationName(serviceName);
                    stationInfo.setStationShortName(serviceShortName);
                    stationInfo.setGenreName(genreName);
                    stationInfo.setId(stationIdInfo);
                    stationInfo.setSignalStrength(signalStrength);
                    stationInfo.setTp(trafficProgram);
                    stationInfo.setTa(trafficAnnouncementActive);
                    stationInfo.setEnsembleInfo(ensembleInfo);
                    stationInfo.setDabComponentInfo(dabComponentInfo);
                    stationInfo.setDabServiceInfo(dabServiceInfo);
                    stationInfoList.add(stationInfo);
                    mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_STATION_INFO,
                            stationInfo.getStationName());

                }

                TraceLog.log(Log.INFO, RadioConstants.TAG, "stationInfoList size : "
                        + stationInfoList.size());
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_STATION_INFO_LIST_SIZE,
                        stationInfoList.size());
                RadioCommonInfo.getInstance().setStationList(stationInfoList, band);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Station list is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mStationList");
            }

        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }


        TraceLog.log(Log.INFO, RadioConstants.TAG, "stationInfoList: " + stationInfoList.toString());
        TraceLog.exitLog();

        return stationInfoList;
    }

    /**
     * @brief  This method gets whether to combine the station list.
     * @param  band : Band type.
     * @return int  : Returns the combine status.
     */
    public boolean isCombine(int band) {
        TraceLog.entryLog();
        boolean combineStatus = false;
        switch (band) {
            case RadioConstants.Band.BAND_FM:
                if ((mRadioTuner != null)
                        && ((mRadioTuner.getAf() & RadioStandard.AF_TYPE_AF) != RadioConstants.ZERO_VALUE)) {
                    combineStatus = true;
                }
                break;
            case RadioConstants.Band.BAND_DAB:
                if ((mRadioTuner != null)
                        && (mRadioTuner.getServiceLink() == RadioStandard.SERVICELINK_TYPE_ON)) {
                    combineStatus = true;
                }
                break;
            default:
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_IS_COMBINE_INVALID_BAND);
                break;
        }
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_COMBINE_STATUS, combineStatus);
        TraceLog.exitLog();
        return combineStatus;
    }

    /**
     * @brief  This is a method to get StationList from RadioFramework.
     * @param  band      : Band type
     * @param  sortMode  : SortMode
     * @param  orderMode : OrderMode
     * @param  combine   : Combine status
     * @return List      : Returns the station list.
     */
    public List<RadioManager.ProgramInfo> getStationListFromFramework(int band, int sortMode,
                                                                       int orderMode, boolean combine) {
        TraceLog.entryLog();
        List<ProgramInfo> stationList = null;
        if (mRadioTuner != null && mRadioTuner.hasControl()) {
            // Apply alphabetical sort when sorting by service name is required
            List<ProgramInfo> listFw = mRadioTuner.getStationList(band, sortMode, orderMode, false);
            RadioCommonInfo.getInstance().setFwStationList(listFw);
            mLogUtility.info(RadioServiceDabLogIds.LIST_FROM_FW_SIZE, listFw.size());
            if (band == RadioStandard.BAND_DAB) {
                DabManager.getInstance().createGenreList(listFw);
                DabManager.getInstance().createEnsembleList(listFw);
            }
            mLogUtility.info(RadioServiceDabLogIds.RSM_FW_STATN_LIST, listFw.size());
            stationList = sortStationList(listFw, band, sortMode, orderMode, combine);
            mLogUtility.info(RadioServiceDabLogIds.RSM_FW_STATN_LIST_AFTR_SORT, stationList.size());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mRadioTuner is null");
        }
        TraceLog.exitLog();
        return stationList;
    }

    /**
     * @brief  This method sorts the station list
     * @param  listFw    : StationList
     * @param  band      : Band
     * @param  sortMode  : SortMode
     * @param  orderMode : OrderMode
     * @param  combine   : Combine
     * @return List : Returns the station list after sorting.
     */
    public List<ProgramInfo> sortStationList(List<ProgramInfo> listFw,
                                             int band, int sortMode,
                                             int orderMode, boolean combine) {
        TraceLog.entryLog();
        List<ProgramInfo> stationList = null;

        // If combine is enabled, filter the same station
        List<ProgramInfo> filteredServiceLinkList = null;
        if (combine) {
            filteredServiceLinkList = RadioStationListSortCommon.createFilteredServiceLinkList(listFw);
        } else {
            filteredServiceLinkList = listFw;
        }
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_FILTERED_SERVICE_LIST,
                filteredServiceLinkList.size());
        // Filter to displayable number using signal strength
        List<ProgramInfo> filteredSignalStrengthList = null;
        switch (band) {
            case RadioStandard.BAND_FM:
                filteredSignalStrengthList = RadioStationListSortCommon
                        .createFilteredSignalStrengthList(filteredServiceLinkList,
                                RadioConstants.MAX_FM_STATION_COUNT);
                break;
            case RadioStandard.BAND_DAB:
                filteredSignalStrengthList = RadioStationListSortCommon
                        .createFilteredSignalStrengthList(filteredServiceLinkList,
                                RadioConstants.MAX_DAB_STATION_COUNT);
                break;
            case RadioStandard.BAND_AM:
            default:
                filteredSignalStrengthList = RadioStationListSortCommon
                        .createFilteredSignalStrengthList(filteredServiceLinkList,
                                RadioConstants.MAX_AM_STATION_COUNT);
                break;
        }
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_FILTERED_SIGNAL_STRENGTH_LIST,
                filteredSignalStrengthList.size());
        // Sort list
        int region = RadioCommonInfo.getInstance()
                .getRegionFromProxiCountryCode();
        if (region == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA && RadioCommonInfo.getInstance()
                .getSortMode() != RadioConstants.DEFAULT_INT) {
            sortMode = RadioCommonInfo.getInstance().getSortMode();
        }
        mLogUtility.info(RadioServiceLogIds.RADIO_BAND_MANAGER_REQUEST_GET_STATION_LIST,
                    new Integer[]{region, RadioCommonInfo.getInstance().getSortMode(), sortMode});
        if (sortMode == RadioCommon.SORT_MODE_FREQUENCY) {
            // Sort by frequency
            Collections.sort(filteredSignalStrengthList, new RadioStationListSortCommon.CompFrequency());
            stationList = filteredSignalStrengthList;
        } else if (sortMode == RadioCommon.SORT_MODE_SIGNALSTRENGTH) {

            // Sort by Signal Strength

            Collections.sort(filteredSignalStrengthList, new RadioStationListSortCommon.CompSignalStrength());

            stationList = filteredSignalStrengthList;

        } else {
            // Sort by alphabet
            // If you need a list of DABs, sort the SecondaryComponent after the PrimaryService
            if (band == RadioStandard.BAND_DAB) {
                stationList = sortSecondaryComponentAfterPrimaryService(filteredSignalStrengthList);
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SORT_SECONDARY_LIST_SIZE,
                        stationList.size());
            } else {
                // Sort PrimaryService alphabetically
                ArrayList<RadioStationListSortCommon.ServiceNameSort> sortList = new ArrayList<>();
                for (ProgramInfo station : filteredSignalStrengthList) {
                    sortList.add(new RadioStationListSortCommon.ServiceNameSort(station));
                }
                Collections.sort(sortList, new RadioStationListSortCommon.CompServiceName());
                ArrayList<ProgramInfo> newList = new ArrayList<>();
                for (RadioStationListSortCommon.ServiceNameSort item : sortList) {
                    newList.add(item.getInfo());
                }
                stationList = newList;
            }
        }

        TraceLog.exitLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SORT_FINAL_LIST,
                stationList.size());
        return stationList;
    }

    /**
     * @brief This method will be received when an announcement update from RadioFramework.
     * @param collection : Collection of radio announcements.
     */
    @Override
    public void onAnnouncementUpdated(Collection<RadioAnnouncement> collection) {
        TraceLog.entryLog();
        List<AnnouncementInfo> announcementList = RadioCommonInfo.getInstance().storeAnnouncements(collection);
        int listSize = announcementList.size();

        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_ANNOUNCEMENT_UPDATE, listSize);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "onAnnouncementUpdated size:" + listSize
                + " pending:" + mIsAnnouncementPending + " playing:" + mIsAnnouncementPlaying);

        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_ANNOUNCEMENT_IS_PENDING, mIsAnnouncementPending);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_ANNOUNCEMENT_IS_PLAYING, mIsAnnouncementPlaying);


        //Updating ignore list
        updateIgnoredList(announcementList);

        //Filter new announcements
        List<AnnouncementInfo> newAnnouncements = filterNewAnnouncements(announcementList);

        synchronized (mLock) {
            if (!mIsAnnouncementPlaying) {
                if (!mIsAnnouncementPending) {
                    // Manage new announcement notified
                    manageNewAnnouncement(newAnnouncements);
                } else {
                    // Manage currently pending announcement
                    managePendingAnnouncement(newAnnouncements);
                }
            } else {
                if (!mIsAnnouncementPending) {
                    // Manage currently playing announcement
                    managePlayingAnnouncement(newAnnouncements);
                } else {
                    // Manage currently pending and playing announcement
                    managePendingAndPlayingAnnouncement(newAnnouncements);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Diag/EngineeringMode/DealerMode Start notification.
     * @param  diagMode : Mode type.
     * @return int : returns status.
     */
    @Override
    public int startDiagEngineeringMode(int diagMode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "diagMode: " + diagMode);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_START_ENGINEERING_MODE, diagMode);

        int status;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            status = RadioCommonInfo.getInstance()
                    .convertToRadioServiceReturnValue(mRadioTunerDiag.startDiagEngineeringMode(diagMode));
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_START_DIAG_STATUS, status);
        } else {
            //For error status
            status = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT;
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  When endDiagEngineeringMode is called, a registered Callback is disabled.
     * @param  diagMode : Mode type.
     * @return int : returns status.
     */
    @Override
    public int endDiagEngineeringMode(int diagMode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "diagMode: " + diagMode);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_END_DIAG_MODE, diagMode);
        int status;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            status = RadioCommonInfo.getInstance()
                    .convertToRadioServiceReturnValue(mRadioTunerDiag.endDiagEngineeringMode(diagMode));
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_END_DIAG_STATUS, status);
        } else {
            //For error status
            status = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT;
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Request to acquire Current Station. After receiving the request, a value acquired
     *         by IRadioServiceDiagCallback.onCurrentStation is notified.
     * @return StationInfoForDiag : returns stations info.
     */
    @Override
    public StationInfoForDiag requestGetCurrentStation() {
        TraceLog.entryLog();
        StationInfoForDiag stationInfo = null;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            RadioManager.ProgramInfo programInfo = mRadioTunerDiag.getProgramInformation();
            if (programInfo != null) {
                stationInfo = RadioObjectConverter.getInstance().convertToStationInfoForDiag(programInfo);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "programInfo is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "programInfo");
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return stationInfo;
    }

    /**
     * @brief  Request to acquire AM signal Qualtiy. After receiving a request, the value acquired
     *         by IRadioServiceDiagCallback.onSignalQualityAm is notified.
     * @return List : returns list of signal quality.
     */
    @Override
    public List<DiagAmSignalQuality> requestGetSignalQualityAm() {
        TraceLog.entryLog();
        List<DiagAmSignalQuality> signalQualities = null;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            List<RadioManager.DiagAmSignalQuality> diagAmSignalQualities;
            diagAmSignalQualities = mRadioTunerDiag.getSignalQualityAm();
            if (diagAmSignalQualities != null) {
                signalQualities = new ArrayList<>();
                for (RadioManager.DiagAmSignalQuality amSignalQuality : diagAmSignalQualities) {
                    DiagAmSignalQuality quality = new DiagAmSignalQuality();
                    quality.setAdjacent(amSignalQuality.getAdjacent());
                    quality.setCoChannel(amSignalQuality.getCoChannel());
                    quality.setFeadbackAgc(amSignalQuality.getFeadbackAgc());
                    quality.setIfKHz(amSignalQuality.getIfKHz());
                    quality.setInputAgc(amSignalQuality.getInputAgc());
                    quality.setLevel(amSignalQuality.getLevel());
                    quality.setFrequency(amSignalQuality.getFrequency());
                    signalQualities.add(quality);
                    mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_DIAG_AM_SIG, quality.getLevel());
                }
                TraceLog.log(Log.INFO, RadioConstants.TAG, "diagAmSignalQualities: "
                        + diagAmSignalQualities + " signalQualities: " + signalQualities);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "diagAmSignalQualities is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "diagAmSignalQualities");
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return signalQualities;
    }

    /**
     * @brief  Request to acquire Antenna Status.After receiving the request, the value acquired
     *         by IRadioServiceDiagCallback.onAntennaStatus is notified.
     * @return List : returns list of antenna status.
     */
    @Override
    public List<DiagAntennaStatus> requestGetAntennaStatus() {
        TraceLog.entryLog();
        List<DiagAntennaStatus> antennaStatuses = null;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            List<RadioManager.DiagAntennaStatus> antennaStatusList = mRadioTunerDiag.getAntennaStatus();
            if (antennaStatusList != null) {
                antennaStatuses = new ArrayList<>();
                for (RadioManager.DiagAntennaStatus status : antennaStatusList) {
                    int antenna = status.getAntenna();
                    int antennaStatus = status.getAntennaStatus();
                    int phantomSupplyCurrent = status.getPhantomSupplyCurrent();
                    int phantomSupplyVoltage = status.getPhantomSupplyVoltage();
                    DiagAntennaStatus diagAntennaStatus = new DiagAntennaStatus(antenna,
                            antennaStatus, phantomSupplyCurrent, phantomSupplyVoltage);
                    antennaStatuses.add(diagAntennaStatus);
                    mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_DIAG_ANTENNA_STATUS,
                            diagAntennaStatus.getAntennaStatus());
                }
                TraceLog.log(Log.INFO, RadioConstants.TAG, "antennaStatuses: " + antennaStatuses);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "antennaStatusList is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "antennaStatusList");

            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return antennaStatuses;
    }

    /**
     * @brief  Request to acquire FM signal Quality. After receiving a request, the value acquired
     *         by IRadioServiceDiagCallback.onSignalQualityFm is notified.
     * @return List : returns list of signal quality.
     */
    @Override
    public List<DiagFmSignalQuality> requestGetSignalQualityFm() {
        TraceLog.entryLog();
        List<DiagFmSignalQuality> diagFmSignalQualities = null;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            List<RadioManager.DiagFmSignalQuality> fmSignalQualities = mRadioTunerDiag
                    .getSignalQualityFm();
            if (fmSignalQualities != null) {
                diagFmSignalQualities = new ArrayList<>();
                for (RadioManager.DiagFmSignalQuality quality : fmSignalQualities) {
                    DiagFmSignalQuality fmSignalQuality = new DiagFmSignalQuality();
                    fmSignalQuality.setBw(quality.getBw());
                    fmSignalQuality.setFeadbackAgc(quality.getFeadbackAgc());
                    fmSignalQuality.setIfKHz(quality.getIfKHz());
                    fmSignalQuality.setInputAgc(quality.getInputAgc());
                    fmSignalQuality.setLevel(quality.getLevel());
                    fmSignalQuality.setMultipath(quality.getMutipath());
                    fmSignalQuality.setTypeTuner(quality.getTypeTuner());
                    fmSignalQuality.setUsn(quality.getUsn());
                    fmSignalQuality.setFrequency(quality.getFrequency());
                    diagFmSignalQualities.add(fmSignalQuality);
                    mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_DIAG_FM_SIG, fmSignalQuality.getLevel());

                }
                TraceLog.log(Log.INFO, RadioConstants.TAG, "fmSignalQualities: "
                        + fmSignalQualities + " diagFmSignalQualities: " + diagFmSignalQualities);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "fmSignalQualities is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "fmSignalQualities");

            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return diagFmSignalQualities;
    }

    /**
     * @brief  Request to acquire DAB signal Quality. After receiving a request, the value acquired
     *         by IRadioServiceDiagCallback.onSignalQualityDab is notified.
     * @return List : returns list of signal quality.
     */
    @Override
    public List<DiagDabSignalQuality> requestGetSignalQualityDab() {
        TraceLog.entryLog();
        List<DiagDabSignalQuality> diagDabSignalQualities = null;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            List<RadioManager.DiagDabSignalQuality> dabSignalQualities = mRadioTunerDiag
                    .getSignalQualityDab();
            if (dabSignalQualities != null) {
                diagDabSignalQualities = new ArrayList<>();
                for (RadioManager.DiagDabSignalQuality quality : dabSignalQualities) {
                    DiagDabSignalQuality dabSignalQuality = new DiagDabSignalQuality();
                    dabSignalQuality.setTypeTuner(quality.getTypeTuner());
                    dabSignalQuality.setFrequency(quality.getFrequency());
                    dabSignalQuality.setLevel(quality.getLevel());
                    dabSignalQuality.setSn(quality.getSn());
                    dabSignalQuality.setBerSignificant(quality.getBerSignificant());
                    dabSignalQuality.setBerExponent(quality.getBerExponent());
                    dabSignalQuality.setLeveldbm(quality.getLeveldbm());
                    dabSignalQuality.setEnsembleId(quality.getEnsembleId());
                    dabSignalQuality.setEcc(quality.getEcc());
                    dabSignalQuality.setSid(quality.getSid());
                    dabSignalQuality.setDecodingStatus(quality.getDecodingStatus());
                    dabSignalQuality.setAudioTuner(quality.getAudioTuner());
                    diagDabSignalQualities.add(dabSignalQuality);
                    mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_DIAG_FM_SIG,
                            dabSignalQuality.getLevel());

                }
                TraceLog.log(Log.INFO, RadioConstants.TAG, "dabSignalQualities: "
                        + dabSignalQualities + " diagDabSignalQualities: " + diagDabSignalQualities);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "dabSignalQualities is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "dabSignalQualities");

            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return diagDabSignalQualities;
    }

    /**
     * @brief  Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    @Override
    public int getAf() {
        TraceLog.entryLog();
        int afSetting = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT;
        if (mRadioManager != null && mRadioTuner != null) {
            afSetting = mRadioTuner.getAf();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "afSetting: " + afSetting);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_AF, afSetting);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return afSetting;
    }

    /**
     * @brief This method is to set alternative frequency type
     * @param afType : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    @Override
    public int setAf(int afType) {
        TraceLog.entryLog();
        int result = RadioCommon.STATUS_ERROR;
        if (mRadioManager != null && mRadioTuner != null) {
            result = mRadioTuner.setAf(afType);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        mLogUtility.info(RadioServiceLogIds.SET_AF_STATUS, result);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Get Radio reception time.
     * @return List : Returns radio reception time or null.
     */
    @Override
    public List<DiagHistoricalData> requestGetRadioHistoricalData() {
        TraceLog.entryLog();
        List<DiagHistoricalData> diagHistoricalDataList = null;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            List<RadioManager.DiagHistoricalData> historicalData =
                    mRadioTunerDiag.getRadioHistoricalData();
            if (historicalData != null) {
                diagHistoricalDataList = new ArrayList<>();
                for (RadioManager.DiagHistoricalData data : historicalData) {
                    int band = data.getBand();
                    int useTime = data.getTotalusagetime();
                    DiagHistoricalData diagHistoricalData = new DiagHistoricalData(band, useTime);
                    diagHistoricalDataList.add(diagHistoricalData);
                    mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_DIAG_HIST_DATA,
                            diagHistoricalData.getBand());
                }
                TraceLog.log(Log.INFO, RadioConstants.TAG,
                        "historicalData: " + historicalData
                                + " diagHistoricalDataList: " + diagHistoricalDataList);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "historicalData is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "historicalData");

            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return diagHistoricalDataList;
    }

    /**
     * @brief  Frequency tuning request for Diag/Engineering mode.
     * @param  band : Wave band for tuning.
     * @param  tunerType : Tuner for tuning.
     * @param  frequency : frequency for tuning.
     * @return int : Returns status.
     */
    @Override
    public int requestTuneFrequency(int band, int tunerType, int frequency) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + RadioConstants.TAG_TUNER_TYPE + tunerType + LOG_FREQUENCY + frequency);
        int status;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            status = RadioCommonInfo.getInstance()
                    .convertToRadioServiceReturnValue(mRadioTunerDiag.tune(band, tunerType, frequency,
                            RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF));
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_REQUEST_TUNE_FREQUENCY, status);
            RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants.INTERFACE_ID.TUNE);
            if (mRadioEngModeNotifications != null) {
                mRadioEngModeNotifications.onDiagRequestResult(status,
                        RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_TUNE_FREQUENCY);
                if (tunerType == RadioConstants.TunerType.TUNER_TYPE_SUB
                        && status == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                    mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_REQUEST_TUNE_FREQUENCY,
                            "condition success");
                    StationInfoForDiag stationInfo
                            = (StationInfoForDiag) RadioCommonInfo.getInstance().getCurrentStationInfo();
                    mRadioEngModeNotifications.onTuneComplete(stationInfo);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
            }
        } else {
            //For error status
            status = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT;
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Step request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Frequency for tuning.
     * @return int : Returns status.
     */
    @Override
    public int requestStep(int band, int tunerType, int direction) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + RadioConstants.TAG_TUNER_TYPE + tunerType + " direction: " + direction);
        int status;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            status = RadioCommonInfo.getInstance()
                    .convertToRadioServiceReturnValue(mRadioTunerDiag.step(band, tunerType, direction));
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_REQUEST_STEP, status);
            RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants.INTERFACE_ID.STEP);
        } else {
            //For error status
            status = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT;
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Seek Request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Seek direction.
     * @return int : Return status.
     */
    @Override
    public int requestSeek(int band, int tunerType, int direction) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + RadioConstants.TAG_TUNER_TYPE + tunerType + " direction: " + direction);
        StationInfo stationInfo = RadioCommonInfo.getInstance().getCurrentStationInfo();
        int status;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            RadioAudioManager.getRadioAudioManagerInstance().disableVolumeChange();
            RadioCommonInfo.getInstance().setStationInfoForDiag(stationInfo);
            status = RadioCommonInfo.getInstance()
                    .convertToRadioServiceReturnValue(mRadioTunerDiag.seek(band, tunerType, direction));
            RadioCommonInfo.getInstance().setSeekProgress(true);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_REQUEST_SEEK, status);
            RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants.INTERFACE_ID.SEEK);
        } else {
            //For error status
            status = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT;
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Seek cancel for Diag/Engineering mode.
     * @return int : Returns result.
     */
    @Override
    public int requestCancelSeek() {
        TraceLog.entryLog();
        int result;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            result = RadioCommonInfo.getInstance()
                    .convertToRadioServiceReturnValue(mRadioTunerDiag.cancelSeek());
            RadioCommonInfo.getInstance().setSeekProgress(false);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_REQUEST_CANCEL_SEEK, result);
            RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants.INTERFACE_ID.SEEK_CANCEL);
        } else {
            //For error status
            result = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT;
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Seek stop for Diag/Engineering mode.
     * @return int : Returns result.
     */
    @Override
    public int requestStopSeek() {
        TraceLog.entryLog();
        int result;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            result = RadioCommonInfo.getInstance()
                    .convertToRadioServiceReturnValue(mRadioTunerDiag.stopSeek());
            RadioCommonInfo.getInstance().setSeekProgress(false);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_STOP_SEEK, result);
            RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants.INTERFACE_ID.SEEK_STOP);
        } else {
            //For error status
            result = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT;
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Band Switching request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @return int : Returns result.
     */
    @Override
    public int requestChangeBand(int band) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band);
        int result;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            result = RadioCommonInfo.getInstance()
                    .convertToRadioServiceReturnValue(mRadioTunerDiag.setBand(band));
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_REQUEST_CHANGE_BAND, result);
            RadioCommonInfo.getInstance().setFrameworkInterfaceId(RadioConstants.INTERFACE_ID.SET_BAND);
        } else {
            //For error status
            result = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT;
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Request register Write of Tuner IC device for Diag/Engineering mode.
     * @param  length : Length of data to be written (maximum size 65535).
     * @param  writeData : Data to be written.
     * @return int : Returns result.
     */
    @Override
    public int requestWriteDevice(int length, String writeData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "length: " + length + " writeData: "
                + writeData);
        int result = RadioConstants.DiagRequestResult.DIAG_REQUEST_RESULT_ERR_INIT;
        if (mRadioManager != null && mRadioTunerDiag != null) {
            result = RadioCommonInfo.getInstance()
                    .convertToRadioServiceReturnValue(mRadioTunerDiag.writeDevice(length, writeData));
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_REQUEST_WRITE_DEVICE, result);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Register Read request of Tuner IC device for Diag/Engineering mode.
     * @param  length : Length of data to be written (maximum size 65535).
     * @param  readAddress : Read Address.
     * @return int : Returns result.
     */
    @Override
    public DeviceReadData requestReadDevice(int length, String readAddress) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "length: " + length + " readAddress: "
                + readAddress);
        DeviceReadData diagDeviceReadData = new DeviceReadData();
        if (mRadioManager != null && mRadioTunerDiag != null) {
            RadioManager.DeviceReadData deviceReadData =
                    mRadioTunerDiag.readDevice(length, readAddress);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "deviceReadData: " + deviceReadData);
            diagDeviceReadData.setLength(deviceReadData.getLength());
            diagDeviceReadData.setReadData(deviceReadData.getReadData());
            diagDeviceReadData.setResult(deviceReadData.getResult());

            TraceLog.log(Log.INFO, RadioConstants.TAG, "diagDeviceReadData: " + diagDeviceReadData);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_REQUEST_READ_DEVICE,
                    diagDeviceReadData.getReadData());
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_DIAG_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_DIAG_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return diagDeviceReadData;
    }

    /**
     * @brief Method used to get the service link type.
     * @return int: Returns the service link type(ON/OFF).
     */
    @Override
    public int getServiceFollowing() {
        TraceLog.entryLog();
        int result = RadioCommon.STATUS_NO_INIT;
        if (mRadioTuner != null) {
            result = mRadioTuner.getServiceLink();
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_CONSTANT_RADIO_TUNER);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Method used to set service following type.
     * @param  serviceFollowingType  : Integer value representing the service link type (ON/OFF).
     * @return int: Returns the service link type.
     */
    @Override
    public int setServiceFollowing(int serviceFollowingType) {
        TraceLog.entryLog();
        int result = RadioCommon.STATUS_NO_INIT;
        if (mRadioTuner != null) {
            result = mRadioTuner.setServiceLink(serviceFollowingType);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_CONSTANT_RADIO_TUNER);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Method used to set announcement type.
     * @param  types  : List of announcement setting info.
     * @return int: Returns the integer value representing the announcement type.
     */
    @Override
    public int setAnnouncementType(List<AnnouncementSettingInfo> types) {
        TraceLog.entryLog();
        int result = RadioCommon.STATUS_NO_INIT;
        if (mRadioManager != null) {
            Set<Integer> announcementType = new HashSet<>();
            for (AnnouncementSettingInfo settingsInfo : types) {
                announcementType.add(settingsInfo.getType());
            }
            result = mRadioManager.setAnnouncementListener(announcementType, this);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Set Announcement type is NULL");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Method used to get the list announcement setting info .
     * @return List: Returns the list of announcement setting information.
     */
    @Override
    public List<AnnouncementSettingInfo> getAnnouncementType() {
        TraceLog.entryLog();
        List<AnnouncementSettingInfo> announcementInfo = new ArrayList<>();
        if (mRadioManager != null) {
            Set<Integer> announcementType = mRadioManager.getAnnouncementType();
            announcementInfo =
                    RadioObjectConverter.getInstance().convertToAnnouncementSettingInfoList(announcementType);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "get Announcement type is NULL");
        }
        TraceLog.exitLog();
        return announcementInfo;
    }

    /**
     * @brief This method used for cancel the current announcement.
     */
    @Override
    public void cancelCurrentAnnouncement() {
        TraceLog.entryLog();
        if (mRadioTuner != null) {
            int result = mRadioTuner.cancelAnnouncement(mServiceId, mAnnouncementType);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "cancelCurrentAnnouncement result:"
                    + result);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TA_CANCEL_CURRENT, mAnnouncementType);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_CONSTANT_RADIO_TUNER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used for cancel the selected announcement.
     * @param stationId : stationId information.
     * @param type : announcement type.
     */
    @Override
    public void cancelAnnouncement(StationIdInfo stationId, int type) {
        TraceLog.entryLog();
        RadioManager.ServiceId serviceId = RadioObjectConverter.getInstance().convertToServiceIdInfo(stationId);
        if (mRadioTuner != null) {
            int result = mRadioTuner.cancelAnnouncement(serviceId, type);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "cancelAnnouncement result:"
                    + result + " serviceId:" + mServiceId);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TA_CANCEL, type);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_CONSTANT_RADIO_TUNER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used for disable the announcement.
     * @param type : announcement type.
     */
    @Override
    public void disableAnnouncement(int type) {
        TraceLog.entryLog();
        List<AnnouncementSettingInfo> announcementTypes = RadioServiceManager.getRadioServiceManagerInstance()
                .getAnnouncementStatusFromCache(false);
        if (announcementTypes != null && !announcementTypes.isEmpty()) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "disableAnnouncement type:" + type
                    + " listSize:" + announcementTypes.size());
            for (int position = RadioConstants.ZERO_VALUE; position < announcementTypes.size(); position++) {
                if (type == announcementTypes.get(position).getType()) {
                    announcementTypes.remove(position);
                    break;
                }
            }
            int result = RadioServiceManager.getRadioServiceManagerInstance().setAnnouncementType(announcementTypes,
                    RadioConstants.ONE_VALUE);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "disableAnnouncement result:"
                    + result  + " list:" + announcementTypes);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TA_DISABLE, result, "disableAnnouncement");
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "disableAnnouncement type:" + type
                    + " listSize: 0");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for playing selected announcement.
     * @param stationId : stationId information.
     * @param type : announcement type.
     */
    @Override
    public void tuneAnnouncement(StationIdInfo stationId, int type) {
        TraceLog.entryLog();
        // Adding pending announcement to playing announcement list.
        AnnouncementInfo announcementInfo = new AnnouncementInfo();
        StationInfo stationInfo = new StationInfo();
        stationInfo.setId(stationId);
        announcementInfo.setStationInfo(stationInfo);
        announcementInfo.setType(type);
        mLogUtility.info(RadioServiceDabLogIds.TUNE_ANNOUNCEMENT, announcementInfo.getType());
        TraceLog.log(Log.INFO, RadioConstants.TAG, "Tune Announcement: " + announcementInfo.getType());
        if (RadioCommonInfo.getInstance().getAnnouncementStatus()
                && RadioCommonInfo.getInstance().getAnnouncementPlayStatus() != AudioModeManager.ACTION_STOP) {
            changeAnnouncement(announcementInfo);
        } else {
            startAnnouncement(announcementInfo);
        }
        // Clear pending announcement
        onAnnouncementPending(new ArrayList<AnnouncementInfo>());
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to bind with RadioFramework.
     * @param context : Instance of context.
     */
    public void initialize(Context context) {
        TraceLog.entryLog();
        mContext = context;
        mRadioManager = RadioManager.getInstance();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "mRadioManager: " + mRadioManager
                + " mContext: " + mContext + " mRadioTunerConnection: "
                + mRadioTunerConnection);
        if (mRadioManager != null) {
            int radioTunerBindStatus = mRadioManager.bindService(mContext, mRadioTunerConnection);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_RADIO_INIT_STATUS, radioTunerBindStatus);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioManager is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mRadioManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to start the radio tuner session.
     */
    private void startRadioSession() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.START_RADIO_TUNER_SESSION);
        RadioCommonInfo.getInstance().setIsLastModeRestored(false);
        mRadioTuner = mRadioManager.openSession(RadioFrameworkListener.getInstance(),
                mRadioHandler);
        TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_RADIO_TUNER + mRadioTuner);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to start the radio tuner diag session.
     */
    private void startRadioDiagSession() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.START_RADIO_TUNER_DIAG_SESSION);
        mRadioTunerDiag = mRadioManager.openDiagSession(RadioFrameworkDiagEngListener.getInstance(),
                mRadioDiagHandler);
        TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_RADIO_TUNER + mRadioTuner);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to fetch dab presence and notify to media service.
     */
    private void fetchDabPresence() {
        //Update DAB presence status to media service.
        boolean hasDabPresence = getDabPresence() == RadioConstants.ONE_VALUE;
        RadioServiceManager.getRadioServiceManagerInstance()
                .updateDabPresence(hasDabPresence);
        RadioCommonInfo.getInstance().setDabPresence(hasDabPresence);
        RadioCommonInfo.getInstance().setDabPresenceUpdateStatusCheck(true);
        mLogUtility.info(RadioServiceDabLogIds.DAB_PRESENCE_STATUS,
                RadioCommonInfo.getInstance().getDabPresence());
    }

    /**
     * Method to Initialize the services
     */
    private void setRadioConfigurations() {
        TraceLog.entryLog();
        synchronized (mLock) {
            mLogUtility.info(RadioServiceDabLogIds.SET_RADIO_CONFIG_INSIDE_SYNC);
            if (mRadioTuner != null) {
                RadioCommonInfo.getInstance().setFrameworkInterfaceId(
                        RadioConstants.INTERFACE_ID.INIT);
                boolean linkStatus = RadioCommonInfo.getInstance().getLinkStatus();
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_LINK_STATUS, linkStatus);
                int lastCountry = getLastMarket();
                int currentCountry = RadioCommonInfo.getInstance().getCountryCode();
                TraceLog.log(Log.INFO, RadioConstants.TAG, "lastCountry : " + lastCountry);
                TraceLog.log(Log.INFO, RadioConstants.TAG,
                        "currentCountry : " + currentCountry);
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_RADIO_MARKET_VALUES,
                        new Integer[]{lastCountry, currentCountry});
                if (lastCountry == RadioConstants.INVALID_VALUE
                        || lastCountry != currentCountry) {
                    saveLastMarket(currentCountry);
                    setRegionConfig(true);
                    setRadioTunerValues();
                    TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_RADIO_TUNER + mRadioTuner);
                } else {
                    setRegionConfig(false);
                    setRadioTunerValues();
                }

                mStationList = getStationListFromFramework(RadioConstants.Band.BAND_FM, RadioConstants
                        .SORT_MODE.SORT_MODE_FREQUENCY, RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, false);
                if (mStationList != null) {
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "size: " + mStationList.size());
                    mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_STATION_LIST_SIZE, mStationList.size());
                }

                if (RadioServiceManager.getRadioServiceManagerInstance()
                        .getFm2Presence() == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
                    int region = RadioCommonInfo.getInstance()
                            .getRegionFromProxiCountryCode();
                    if (region == RadioConstants.Region.REGION_VENDOR_EUROPE
                            || region == RadioConstants.Region.REGION_VENDOR_AUSTRALIA
                            || ((region == RadioConstants.Region.REGION_VENDOR_ROW)
                            && (getDabPresence() == RadioConstants.ONE_VALUE))) {
                        getStationList(RadioConstants.Band.BAND_FM, RadioConstants.SORT_MODE.SORT_MODE_SERVICENAME,
                                RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, false);
                    }
                }

                boolean combineStatus = false;
                if (mRadioTuner.getServiceLink() == RadioStandard.SERVICELINK_TYPE_ON
                        || ((mRadioTuner.getAf() & RadioStandard.AF_TYPE_AF) != RadioConstants.ZERO_VALUE)) {
                    combineStatus = true;
                }
                TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND
                        + LOG_COMBINED_STATUS + combineStatus);
                List<RadioManager.ProgramInfo> dabStationList
                        = getStationListFromFramework(RadioConstants.Band.BAND_DAB,
                        RadioCommon.SORT_MODE_SERVICENAME,
                        RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, combineStatus);
                DabManager dabManager = DabManager.getInstance();
                dabManager.setStationList(dabStationList);
                dabManager.setRadioFrameworkInterfaceInstance(sRadioFrameWorkInstance);
                dabManager.setRadioTunerInstance(mRadioTuner);
                mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_CONNECTION_COMPLETE);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioTuner is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_CONSTANT_RADIO_TUNER);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop handler.
     */
    public void stopRadioConfigHandler() {
        TraceLog.entryLog();
        if (mRadioConfigHandler != null) {
            mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_REMOVE_HANDLER);
            mRadioConfigHandler.removeCallbacksAndMessages(null);
        }
        TraceLog.log(Log.INFO, TAG, "Quiting mPowerServiceHandlerThread!");
        mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_QUIT_HANDLER_THREAD);
        mRadioConfigHandler = null;
        mRadioConfigHandlerThread.quit();
        mRadioConfigHandlerThread.interrupt();
        mRadioConfigHandlerThread = null;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to start setting the radio configuration values.
     */
    private void startRadioConfigHandler() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_START_RADIO_CONFIGURATION, "Entry");
        if (mRadioConfigHandlerThread == null) {
            mRadioConfigHandlerThread = new HandlerThread(RadioConstants.RADIO_CONFIG_HANDLER_THREAD_NAME);
            mRadioConfigHandlerThread.start();
            mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_START_RADIO_CONFIGURATION, "Creating Thread");
            TraceLog.log(Log.INFO, Constants.TAG, "Creating Thread!");
        } else if (mRadioConfigHandlerThread.getState() == Thread.State.NEW) {
            mRadioConfigHandlerThread.start();
            mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_START_RADIO_CONFIGURATION, "Thread.State.NEW");
            TraceLog.log(Log.INFO, Constants.TAG, "Thread State = NEW");
        } else if (mRadioConfigHandlerThread.getState() == Thread.State.WAITING) {
            TraceLog.log(Log.INFO, Constants.TAG, "Thread State = WAITING");
            mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_START_RADIO_CONFIGURATION, "Thread.State.WAITING");
        } else if (mRadioConfigHandlerThread.getState() == Thread.State.TERMINATED) {
            mRadioConfigHandlerThread = null;
            mRadioConfigHandlerThread = new HandlerThread(RadioConstants.RADIO_CONFIG_HANDLER_THREAD_NAME);
            mRadioConfigHandlerThread.start();
            TraceLog.log(Log.INFO, Constants.TAG, "Thread State = TERMINATED");
            mLogUtility.info(RadioServiceDabLogIds.RADIO_SRV_START_RADIO_CONFIGURATION, "Thread.State.TERMINATED");
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Invalid handler thread state");
        }

        if (mRadioConfigHandler == null) {
            mLogUtility.info(RadioServiceDabLogIds.RADIO_CONFIG_HANDLER_NULL);
            mRadioConfigHandler = new Handler(mRadioConfigHandlerThread.getLooper());
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "mRadioConfigHandler is not null!");
        }
        mRadioConfigHandler.post(new Runnable() {
            @Override
            public void run() {
                setRadioConfigurations();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to connect with RadioTuner and to set radio config values.
     */
    public void connectToTuner() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RADIO_FW_CONNECT_TO_TUNER);
        RadioCommonInfo.getInstance().setTunerInitConnectStatus(true);
        startRadioSession();
        startRadioDiagSession();
        fetchDabPresence();
        startRadioConfigHandler();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save market area information.
     * @param countryCode : country code.
     */
    public void saveLastMarket(int countryCode) {
        TraceLog.entryLog();
        SharedPreferences sharedPreference = mContext.getSharedPreferences(RadioConstants.PREF_RADIO,
                Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreference.edit();
        editor.putInt(RadioConstants.PREF_LAST_MARKET, countryCode);
        editor.commit();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to sort the DAB StationList.
     * @param filteredList : dab station list.
     * @return sorted station list.
     */
    public List<ProgramInfo> sortSecondaryComponentAfterPrimaryService(
            List<ProgramInfo> filteredList) {
        // Separate PrimaryService and SecondaryComponent for faster sorting.
        ArrayList<RadioStationListSortCommon.ServiceNameSort> primaryList = new ArrayList<>();
        ArrayList<RadioStationListSortCommon.ComponentLabelSort> secondaryList = new ArrayList<>();
        for (RadioManager.ProgramInfo station : filteredList) {
            switch (station.getDabSCIdSType()) {
                case RadioStandard.DAB_SCIDS_TYPE_PRIMARY:
                case RadioStandard.DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY:
                    primaryList.add(new RadioStationListSortCommon.ServiceNameSort(station));
                    break;
                default:
                    secondaryList.add(new RadioStationListSortCommon.ComponentLabelSort(station));
                    break;
            }
        }
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_PRIMARY_SECONDARY_LIST_SIZE,
                new Integer[]{primaryList.size(), secondaryList.size()});
        // Sort PrimaryService alphabetically
        Collections.sort(primaryList, new RadioStationListSortCommon.CompServiceName());
        // Sort SecondaryComponent alphabetically
        Collections.sort(secondaryList, new RadioStationListSortCommon.CompComponentLabel());
        // Combine PrimaryComponentService and SecondaryComponentService
        return RadioStationListSortCommon
                .combinePrimaryAndSecondary(primaryList, secondaryList);
    }

    /**
     * @brief Method to set Am Fm region configuration when market is changed.
     * @param isMarketChanged : variable to identify market change
     */
    public void setRegionConfig(boolean isMarketChanged) {
        TraceLog.entryLog();
        if (mRadioTuner != null && mRadioManager != null) {
            if (isMarketChanged || isBandDescriptorChanged()) {
                int amFmRegionConfigStatus = mRadioTuner.setAmFmRegionConfig(getAmBandDescriptor(),
                        getFmBandDescriptor());
                int dabRegionConfigStatus = mRadioTuner.setDabRegionConfig(getDabBandDescriptor());
                TraceLog.log(Log.INFO, RadioConstants.TAG, "amFmRegionConfigStatus: " + amFmRegionConfigStatus);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "dabRegionConfigStatus: " + dabRegionConfigStatus);
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_RADIO_REGION_CONFIG_STATUS, amFmRegionConfigStatus);
                mLogUtility.info(RadioServiceDabLogIds.RADIO_FW_RADIO_DAB_REGION_CONFIG_STATUS,
                        dabRegionConfigStatus);
                if (amFmRegionConfigStatus == RadioCommon.STATUS_OK && dabRegionConfigStatus == RadioCommon.STATUS_OK) {
                    mRadioTuner.close();
                    mRadioTuner = mRadioManager.openSession(RadioFrameworkListener.getInstance(), mRadioHandler);
                }
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Same market");
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SAME_MARKET);
            }
            RadioManager.ModuleProperties moduleProperties = mRadioManager.getProperties();
            if (moduleProperties != null) {
                RadioManager.VariantCoding variantCoding = moduleProperties.getVariantCoding();
                TraceLog.log(Log.INFO, RadioConstants.TAG, "variantCoding : " + variantCoding);
                mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_VARIANT_CODING, variantCoding.toString());
                RadioManager.AmBandDescriptor amBandDescriptor = variantCoding.getAm();
                RadioManager.FmBandDescriptor fmBandDescriptor = variantCoding.getFm();
                RadioManager.DabBandDescriptor dabBandDescriptor = variantCoding.getDab();
                if (amBandDescriptor != null) {
                    mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_AM_BAND_DESCRIPTOR_STATUS, LOG_CONSTANT_NOT_NULL);
                    AmSettingInfo amSettingInfo = new AmSettingInfo();
                    amSettingInfo.setBandSupported(amBandDescriptor.isSupported());
                    amSettingInfo.setHdRadioSupported(amBandDescriptor.isHdRadioSupport());
                    amSettingInfo.setLowerFrequency(amBandDescriptor.getLowerLimit());
                    amSettingInfo.setStep(amBandDescriptor.getSpacing());
                    amSettingInfo.setStepScan(amBandDescriptor.getScanSpacing());
                    amSettingInfo.setUpperFrequency(amBandDescriptor.getUpperLimit());
                    RadioCommonInfo.getInstance().setAmSettingInfo(amSettingInfo);
                } else {
                    mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_AM_BAND_DESCRIPTOR_STATUS, "Null");
                }

                if (fmBandDescriptor != null) {
                    mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_FM_BAND_DESCRIPTOR_STATUS, LOG_CONSTANT_NOT_NULL);
                    FmSettingInfo fmSettingInfo = new FmSettingInfo();
                    fmSettingInfo.setBandSupported(getFm2Presence() == RadioConstants.ONE_VALUE);
                    fmSettingInfo.setDeemphasis(fmBandDescriptor.getDeemphasis());
                    fmSettingInfo.setHdRadioSupported(fmBandDescriptor.isHdRadioSupport());
                    fmSettingInfo.setLowerFrequency(fmBandDescriptor.getLowerLimit());
                    fmSettingInfo.setUpperFrequency(fmBandDescriptor.getUpperLimit());
                    fmSettingInfo.setStep(fmBandDescriptor.getSpacing());
                    fmSettingInfo.setStepScan(fmBandDescriptor.getScanSpacing());
                    RadioCommonInfo.getInstance().setFmSettingInfo(fmSettingInfo);
                } else {
                    mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_FM_BAND_DESCRIPTOR_STATUS, "Null");
                }

                if (dabBandDescriptor != null) {
                    mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_DAB_BAND_DESCRIPTOR_STATUS, LOG_CONSTANT_NOT_NULL);
                    DabSettingInfo dabSettingsInfo = new DabSettingInfo();
                    dabSettingsInfo.setServicelinktypesupported(dabBandDescriptor.getServiceLinkType());
                    dabSettingsInfo.setBandSupported(getDabPresence() == RadioConstants.ONE_VALUE);
                    RadioCommonInfo.getInstance().setDabSettingInfo(dabSettingsInfo);

                } else {
                    mLogUtility.info(RadioServiceLogIds.RADIO_TUNER_DAB_BAND_DESCRIPTOR_STATUS, "Null");
                }
            } else {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "moduleProperties is null for setRegionConfig");
                mLogUtility.info(RadioServiceLogIds.RADIO_FRW_INF_MODULE_PROPERTY_NULL);
            }
            updateSettings(isMarketChanged);
            getVenderInfo();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_CONSTANT_RADIO_TUNER_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if the band descriptor value changed.
     * @return boolean : Returns true if changed and false if not changed.
     */
    private boolean isBandDescriptorChanged() {
        TraceLog.entryLog();
        boolean mIsChanged = false;
        RadioManager.ModuleProperties moduleProperties = mRadioManager.getProperties();
        if (moduleProperties != null) {
            RadioManager.VariantCoding variantCoding = moduleProperties.getVariantCoding();
            RadioManager.AmBandDescriptor amBandDescriptor = variantCoding.getAm();
            RadioManager.FmBandDescriptor fmBandDescriptor = variantCoding.getFm();
            RadioManager.DabBandDescriptor dabBandDescriptor = variantCoding.getDab();
            if (isAmBandDescriptorChanged(amBandDescriptor)
                    || isFmBandDescriptorChanged(fmBandDescriptor)
                    || isDabBandDescriptorChanged(dabBandDescriptor)) {
                mIsChanged = true;
            } else {
                TraceLog.log(RadioConstants.TAG, "Band descriptor value is not changed");
            }
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                    "moduleProperties is null for isBandDescriptorChanged");
            mLogUtility.info(RadioServiceLogIds.RADIO_FRW_INF_MODULE_PROPERTY_NULL);
        }
        TraceLog.exitLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_BAND_DESCRIPTOR_CHANGED, mIsChanged);
        return mIsChanged;
    }

    /**
     * @brief  Method to check if dab band descriptor value changed.
     * @param  fwDabBandDescriptor : Object of framework dab band descriptor.
     * @return boolean             : Returns true if changed and false if not changed.
     */
    private boolean isDabBandDescriptorChanged(RadioManager.DabBandDescriptor fwDabBandDescriptor) {
        TraceLog.entryLog();
        boolean mIsChanged = false;

        RadioManager.DabBandDescriptor dabBandDescriptor = getDabBandDescriptor();

        if ((dabBandDescriptor.getLowerLimit() != fwDabBandDescriptor.getLowerLimit())
                || (dabBandDescriptor.getUpperLimit() != fwDabBandDescriptor.getUpperLimit())
                || (dabBandDescriptor.getScanSpacing() != fwDabBandDescriptor.getScanSpacing())
                || (dabBandDescriptor.getSpacing() != fwDabBandDescriptor.getSpacing())
                || (dabBandDescriptor.getServiceLinkType() != fwDabBandDescriptor.getServiceLinkType())) {
            mIsChanged = true;

        } else {
            TraceLog.log(RadioConstants.TAG, "Dab Band descriptor value is not changed");
        }
        TraceLog.exitLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_DAB_BAND_DESCRIPTOR_CHANGED, mIsChanged);
        return mIsChanged;
    }

    /**
     * @brief  Method to check if fm band descriptor value changed.
     * @param  fwFmBandDescriptor : Object of framework fm band descriptor.
     * @return boolean            : Returns true if changed and false if not changed.
     */
    private boolean isFmBandDescriptorChanged(RadioManager.FmBandDescriptor fwFmBandDescriptor) {
        TraceLog.entryLog();
        boolean mIsChanged = false;
        RadioManager.FmBandDescriptor fmBandDescriptor = getFmBandDescriptor();

        if ((fmBandDescriptor.getLowerLimit() != fwFmBandDescriptor.getLowerLimit())
                || (fmBandDescriptor.getUpperLimit() != fwFmBandDescriptor.getUpperLimit())
                || (fmBandDescriptor.getScanSpacing() != fwFmBandDescriptor.getScanSpacing())
                || (fmBandDescriptor.getSpacing() != fwFmBandDescriptor.getSpacing())
                || (fmBandDescriptor.getDeemphasis() != fwFmBandDescriptor.getDeemphasis())
                || (fmBandDescriptor.getRdsType() != fwFmBandDescriptor.getRdsType())) {

            mIsChanged = true;

        } else {
            TraceLog.log(RadioConstants.TAG, "fm Band descriptor value is not changed");
        }
        TraceLog.exitLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_FM_BAND_DESCRIPTOR_CHANGED, mIsChanged);
        return mIsChanged;
    }

    /**
     * @brief  Method to check if am band descriptor value changed.
     * @param  fwAmBandDescriptor : Object of framework am band descriptor.
     * @return boolean            : Returns true if changed and false if not changed.
     */
    private boolean isAmBandDescriptorChanged(RadioManager.AmBandDescriptor fwAmBandDescriptor) {
        TraceLog.entryLog();
        boolean mIsChanged = false;
        RadioManager.AmBandDescriptor amBandDescriptor = getAmBandDescriptor();

        if ((amBandDescriptor.getLowerLimit() != fwAmBandDescriptor.getLowerLimit())
                || (amBandDescriptor.getUpperLimit() != fwAmBandDescriptor.getUpperLimit())
                || (amBandDescriptor.getScanSpacing() != fwAmBandDescriptor.getScanSpacing())
                || (amBandDescriptor.getSpacing() != fwAmBandDescriptor.getSpacing())) {

            mIsChanged = true;

        } else {
            TraceLog.log(RadioConstants.TAG, "Am Band descriptor value is not changed");
        }
        TraceLog.exitLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_AM_BAND_DESCRIPTOR_CHANGED, mIsChanged);
        return mIsChanged;
    }

    /**
     * @brief Method to update settings value after tuner connection.
     * @param isMarketChanged : Status of market change.
     */
    private void updateSettings(boolean isMarketChanged) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RADIO_FW_INTERFACE_UPDATE_SETTINGS_MARKET,
                isMarketChanged);
        ArrayMap<Integer, Integer> radioSettingsValues;
        if (!RadioCommonInfo.getInstance().getIsRadioSetupSupported()) {
            radioSettingsValues = ProfileManager.getProfileManagerInstance().clearRadioSettingsCache();
        } else if (!RadioCommonInfo.getInstance().getDabPresence()) {
            radioSettingsValues = clearDabSettings(isMarketChanged);
        } else if (isMarketChanged) {
            radioSettingsValues = ProfileManager.getProfileManagerInstance().settingsValueMapConstant();
        } else {
            radioSettingsValues = SettingsValueConstants.getInstance().getSettings();
        }
        RadioServiceManager.getRadioServiceManagerInstance().getAnnouncementType(radioSettingsValues);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set DAB band descriptor values according to region.
     * @return RadioManager.DabBandDescriptor : Instance of  RadioManager.DabBandDescriptor.
     */
    private RadioManager.DabBandDescriptor getDabBandDescriptor() {
        TraceLog.entryLog();
        int region = RadioCommonInfo.getInstance()
                .getRegionFromProxiCountryCode();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "region" + region);
        int serviceLinkType = RadioStandard.SERVICELINK_TYPE_OFF;
        if (region == RadioConstants.Region.REGION_VENDOR_EUROPE
                || region == RadioConstants.Region.REGION_VENDOR_AUSTRALIA) {
            serviceLinkType = RadioStandard.SERVICELINK_TYPE_ON;
        } else {
            TraceLog.log(RadioConstants.TAG, "Default value of service link is off");
        }
        int sourceType = RadioConstants.Band.BAND_DAB;
        int dabLowerLimit = RadioConstants.ZERO_VALUE;
        int dabUpperLimit = RadioConstants.ZERO_VALUE;
        int dabSpacing = RadioConstants.DAB_SPACING;
        int dabScanSpacing = RadioConstants.DAB_SPACING;
        boolean isDabSupported = true;

        LinkedHashMap<String, Integer> channelInfo = new LinkedHashMap<>();
        if (region == RadioConstants.Region.REGION_VENDOR_EUROPE) {
            dabLowerLimit = RadioConstants.DAB_LOWER_FREQUENCY;
            dabUpperLimit = RadioConstants.DAB_UPPER_FREQUENCY_EU;
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_1,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_1);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_2,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_2);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_3,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_3);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_4,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_4);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_5,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_5);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_6,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_6);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_7,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_7);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_8,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_8);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_9,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_9);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_10,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_10);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_11,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_11);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_12,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_12);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_13,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_13);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_14,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_14);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_15,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_15);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_16,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_16);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_17,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_17);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_18,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_18);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_19,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_19);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_20,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_20);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_21,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_21);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_22,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_22);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_23,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_23);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_24,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_24);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_25,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_25);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_26,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_26);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_27,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_27);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_28,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_28);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_29,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_29);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_30,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_30);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_31,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_31);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_32,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_32);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_33,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_33);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_34,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_34);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_35,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_35);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_36,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_36);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_37,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_37);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_38,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_38);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_39,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_39);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_40,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_40);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.EUROPE_CHANNEL_FREQUENCY_LABEL_41,
                    RadioConstants.DabChannelFrequency.EUROPE_CHANNEL_FREQUENCY_41);
        } else if (region == RadioConstants.Region.REGION_VENDOR_AUSTRALIA
                || region == RadioConstants.Region.REGION_VENDOR_ROW) {
            dabLowerLimit = RadioConstants.DAB_LOWER_FREQUENCY;
            dabUpperLimit = RadioConstants.DAB_UPPER_FREQUENCY_AU;
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_1,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_1);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_2,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_2);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_3,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_3);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_4,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_4);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_5,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_5);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_6,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_6);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_7,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_7);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_8,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_8);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_9,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_9);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_10,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_10);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_11,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_11);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_12,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_12);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_13,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_13);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_14,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_14);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_15,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_15);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_16,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_16);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_17,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_17);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_18,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_18);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_19,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_19);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_20,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_20);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_21,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_21);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_22,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_22);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_23,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_23);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_24,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_24);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_25,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_25);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_26,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_26);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_27,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_27);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_28,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_28);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_29,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_29);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_30,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_30);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_31,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_31);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_32,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_32);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_33,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_33);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_34,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_34);
            channelInfo.put(RadioConstants.DabChannelFrequencyLabel.AUSTRALIA_CHANNEL_FREQUENCY_LABEL_35,
                    RadioConstants.DabChannelFrequency.AUSTRALIA_CHANNEL_FREQUENCY_35);
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "In else case,invalid region");
        }

        RadioManager.DabBandDescriptor dabBandDescriptor =
                new RadioManager.DabBandDescriptor(sourceType, dabLowerLimit, dabUpperLimit,
                        dabSpacing, dabScanSpacing, isDabSupported, channelInfo, serviceLinkType);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "channelInfo : " + channelInfo.toString());
        TraceLog.log(Log.INFO, RadioConstants.TAG, "dabBandDescriptor : " + dabBandDescriptor);
        mLogUtility.info(RadioServiceDabLogIds.RADIO_FW_INTERFACE_SET_DAB_BAND_DESCRIPTOR,
                dabBandDescriptor.toString());

        TraceLog.exitLog();
        return dabBandDescriptor;
    }

    /**
     * @brief  Method to set am band descriptor values according to region.
     * @return RadioManager.AmBandDescriptor : Instance of  RadioManager.AmBandDescriptor.
     */
    private RadioManager.AmBandDescriptor getAmBandDescriptor() {
        TraceLog.entryLog();
        int region = RadioCommonInfo.getInstance()
                .getRegionFromProxiCountryCode();
        int amType = RadioConstants.Band.BAND_AM;
        int amLowerLimit = RadioConstants.AM_LOWER_FREQUENCY;
        int amUpperLimit = RadioConstants.AM_UPPER_FREQUENCY;
        int amSpacing = RadioConstants.AM_SPACING;
        int amScanSpacing = RadioConstants.AM_SPACING;
        boolean amHdRadioSupport = false;
        boolean amTiSupport = false;
        boolean amTiAnnouncementSupport = false;
        if (region == RadioConstants.Region.REGION_VENDOR_BRAZIL
                || region == RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA
                || region == RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA) {
            amLowerLimit = RadioConstants.AM_LOWER_FREQUENCY;
            amUpperLimit = RadioConstants.AM_UPPER_FREQUENCY;
            amSpacing = RadioConstants.AM_SPACING;
            amScanSpacing = RadioConstants.AM_SPACING;
        } else if (region == RadioConstants.Region.REGION_VENDOR_EUROPE) {
            amLowerLimit = RadioConstants.AM_LOWER_FREQUENCY_EUROPE;
            amUpperLimit = RadioConstants.AM_UPPER_FREQUENCY_EUROPE;
            amSpacing = RadioConstants.AM_SPACING_EUROPE;
            amScanSpacing = RadioConstants.AM_SPACING_EUROPE;
        } else if (region == RadioConstants.Region.REGION_VENDOR_AUSTRALIA) {
            amLowerLimit = RadioConstants.AM_LOWER_FREQUENCY_AUSTRALIA;
            amUpperLimit = RadioConstants.AM_UPPER_FREQUENCY_AUSTRALIA;
            amSpacing = RadioConstants.AM_SPACING_AUSTALIA;
            amScanSpacing = RadioConstants.AM_SPACING_AUSTALIA;
        } else if (region == RadioConstants.Region.REGION_VENDOR_ROW) {
            amLowerLimit = RadioConstants.AM_LOWER_FREQUENCY_ROW;
            amUpperLimit = RadioConstants.AM_UPPER_FREQUENCY_ROW;
            amSpacing = RadioConstants.AM_SPACING_ROW;
            amScanSpacing = RadioConstants.AM_SPACING_ROW;
        } else if (region == RadioConstants.Region.REGION_VENDOR_JAPAN) {
            amLowerLimit = RadioConstants.AM_LOWER_FREQUENCY_JAPAN;
            amUpperLimit = RadioConstants.AM_UPPER_FREQUENCY_JAPAN;
            amSpacing = RadioConstants.AM_SPACING_JAPAN;
            amScanSpacing = RadioConstants.AM_SPACING_JAPAN;
        } else if (region == RadioConstants.Region.REGION_VENDOR_CHINA) {
            amLowerLimit = RadioConstants.AM_LOWER_FREQUENCY_CHINA;
            amUpperLimit = RadioConstants.AM_UPPER_FREQUENCY_CHINA;
            amSpacing = RadioConstants.AM_SPACING_CHINA;
            amScanSpacing = RadioConstants.AM_SPACING_CHINA;
        } else if (region == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA) {
            amLowerLimit = RadioConstants.AM_LOWER_FREQUENCY_SK;
            amUpperLimit = RadioConstants.AM_UPPER_FREQUENCY_SK;
            amSpacing = RadioConstants.AM_SPACING_SK;
            amScanSpacing = RadioConstants.AM_SPACING_SK;
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, UNSPECIFIED_REGION_ERROR_MESSAGE);
        }
        RadioManager.AmBandDescriptor amBandDescriptor = new RadioManager.AmBandDescriptor(amType, amLowerLimit,
                amUpperLimit, amSpacing, amScanSpacing, amHdRadioSupport, amTiSupport, amTiAnnouncementSupport);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "amBandDescriptor : " + amBandDescriptor);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SET_AM_BAND_DESCRIPTOR, amBandDescriptor.toString());

        TraceLog.exitLog();
        return amBandDescriptor;
    }

    /**
     * @brief  Method to set fm band descriptor values according to region.
     * @return RadioManager.FmBandDescriptor :  Instance of RadioManager.FmBandDescriptor.
     */
    private RadioManager.FmBandDescriptor getFmBandDescriptor() {
        TraceLog.entryLog();
        int region = RadioCommonInfo.getInstance()
                .getRegionFromProxiCountryCode();
        int fmType = RadioConstants.Band.BAND_FM;
        int fmLowerLimit = RadioConstants.FM_LOWER_FREQUENCY_NA;
        int fmUpperLimit = RadioConstants.FM_UPPER_FREQUENCY_NA;
        int fmSpacing = RadioConstants.FM_SPACING_AMERICA;
        int fmScanSpacing = RadioConstants.FM_SPACING_AMERICA;
        boolean fmHdSupported = false;
        int fmDeemphasis = RadioConstants.Deemphasis.DEEMPHASIS_D75;
        int fmRdsType = RadioConstants.RdsType.RDS_TYPE_RDS;
        if (region == RadioConstants.Region.REGION_VENDOR_BRAZIL) {
            fmLowerLimit = RadioConstants.FM_LOWER_FREQUENCY_BRAZIL;
            fmUpperLimit = RadioConstants.FM_UPPER_FREQUENCY_BRAZIL;
            fmSpacing = RadioConstants.FM_SPACING;
            fmScanSpacing = RadioConstants.FM_SPACING;
            fmDeemphasis = RadioConstants.Deemphasis.DEEMPHASIS_D75;
            fmRdsType = RadioConstants.RdsType.RDS_TYPE_RDS;
        } else if (region == RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA) {
            fmLowerLimit = RadioConstants.FM_LOWER_FREQUENCY_SA;
            fmUpperLimit = RadioConstants.FM_UPPER_FREQUENCY_NA;
            fmSpacing = RadioConstants.FM_SPACING;
            fmScanSpacing = RadioConstants.FM_SPACING_AMERICA;
            fmDeemphasis = RadioConstants.Deemphasis.DEEMPHASIS_D75;
            fmRdsType = RadioConstants.RdsType.RDS_TYPE_RDS;
        } else if (region == RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA) {
            fmLowerLimit = RadioConstants.FM_LOWER_FREQUENCY_NA;
            fmUpperLimit = RadioConstants.FM_UPPER_FREQUENCY_NA;
            fmSpacing = RadioConstants.FM_SPACING_AMERICA;
            fmScanSpacing = RadioConstants.FM_SPACING_AMERICA;
            fmDeemphasis = RadioConstants.Deemphasis.DEEMPHASIS_D75;
            fmRdsType = RadioConstants.RdsType.RDS_TYPE_RBDS;
        } else if (region == RadioConstants.Region.REGION_VENDOR_EUROPE) {
            fmLowerLimit = RadioConstants.FM_LOWER_FREQUENCY_EU;
            fmUpperLimit = RadioConstants.FM_UPPER_FREQUENCY_EU;
            fmSpacing = RadioConstants.FM_SPACING_EU;
            fmScanSpacing = RadioConstants.FM_SPACING;
            fmDeemphasis = RadioConstants.Deemphasis.DEEMPHASIS_D50;
            fmRdsType = RadioConstants.RdsType.RDS_TYPE_RDS;
        } else if (region == RadioConstants.Region.REGION_VENDOR_AUSTRALIA
                || region == RadioConstants.Region.REGION_VENDOR_ROW) {
            fmLowerLimit = RadioConstants.FM_LOWER_FREQUENCY_SA;
            fmUpperLimit = RadioConstants.FM_UPPER_FREQUENCY_SA;
            fmSpacing = RadioConstants.FM_SPACING;
            fmScanSpacing = RadioConstants.FM_SPACING;
            fmDeemphasis = RadioConstants.Deemphasis.DEEMPHASIS_D50;
            fmRdsType = RadioConstants.RdsType.RDS_TYPE_RDS;
        } else if (region == RadioConstants.Region.REGION_VENDOR_JAPAN) {
            fmLowerLimit = RadioConstants.FM_LOWER_FREQUENCY_JAPAN;
            fmUpperLimit = RadioConstants.FM_UPPER_FREQUENCY_JAPAN;
            fmSpacing = RadioConstants.FM_SPACING;
            fmScanSpacing = RadioConstants.FM_SPACING;
            fmDeemphasis = RadioConstants.Deemphasis.DEEMPHASIS_D50;
            fmRdsType = RadioConstants.RdsType.RDS_TYPE_NONE;
        } else if (region == RadioConstants.Region.REGION_VENDOR_CHINA) {
            fmLowerLimit = RadioConstants.FM_LOWER_FREQUENCY_SA;
            fmUpperLimit = RadioConstants.FM_UPPER_FREQUENCY_SA;
            fmSpacing = RadioConstants.FM_SPACING;
            fmScanSpacing = RadioConstants.FM_SPACING;
            fmDeemphasis = RadioConstants.Deemphasis.DEEMPHASIS_D50;
            fmRdsType = RadioConstants.RdsType.RDS_TYPE_NONE;
        } else if (region == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA) {
            fmLowerLimit = RadioConstants.FM_LOWER_FREQUENCY_SA;
            fmUpperLimit = RadioConstants.FM_UPPER_FREQUENCY_SA;
            fmSpacing = RadioConstants.FM_SPACING;
            fmScanSpacing = RadioConstants.FM_SPACING;
            fmDeemphasis = RadioConstants.Deemphasis.DEEMPHASIS_D75;
            fmRdsType = RadioConstants.RdsType.RDS_TYPE_NONE;
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, UNSPECIFIED_REGION_ERROR_MESSAGE);
        }
        RadioManager.FmBandDescriptor fmBandDescriptor =  new RadioManager.FmBandDescriptor(
                fmType, fmLowerLimit, fmUpperLimit, fmSpacing, fmScanSpacing, fmHdSupported, fmDeemphasis, fmRdsType);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "fmBandDescriptor : " + fmBandDescriptor);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SET_FM_BAND_DESCRIPTOR, fmBandDescriptor.toString());

        TraceLog.exitLog();
        return fmBandDescriptor;
    }

    /**
     * @brief Method to set values to Radio tuner instance.
     */
    public void setRadioTunerValues() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_META_DATA_FILTER_STATUS,
                " dabPresenceUpdateStatusCheck status" + RadioCommonInfo.getInstance()
                        .getDabPresenceUpdateStatusCheck());
        if (mRadioTuner != null) {
            ArrayList<String> enableMetaData = getEnabledMetaDataValues();
            mRadioTuner.setMetaDataFilter(enableMetaData);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_CONSTANT_RADIO_TUNER_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert clear all dab settings when dab is not present
     * @return ArrayMap         : Converted Setting array
     */
    private ArrayMap<Integer, Integer> clearDabSettings(boolean isMarketChanged) {
        TraceLog.entryLog();

        mLogUtility.info(RadioServiceDabLogIds.DAB_PROFILE_TYPE, "without DAB");
        ArrayMap<Integer, Integer> radioSettingsValues = new ArrayMap<>();
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES));
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY,
                RadioConstants.ONE_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY,
                ZERO_VALUE);
        int countryCode = RadioCommonInfo.getInstance().getCountryCode();
        if (isMarketChanged && countryCode == RadioConstants.ProxiCountryCodeRow.UNITED_ARAB_EMIRATES) {
            radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES, RadioConstants.ZERO_VALUE);
        } else if (isMarketChanged && RadioCommonInfo.getInstance().getIsFmSupportedRegion()) {
            radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES, RadioConstants.ONE_VALUE);
        } else {
            radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES,
                    SettingsValueConstants.getInstance().getSettings()
                    .get(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES));
        }
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY));

        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES,
                RadioConstants.ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_AVAILABILITY,
                ZERO_VALUE);

        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY,
                ZERO_VALUE);
        radioSettingsValues.put(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES,
                ZERO_VALUE);
        TraceLog.exitLog();
        return radioSettingsValues;
    }

    /**
     * @brief  Method to get broadcast properties.
     * @return Set : returns properties.
     */
    private Set<Integer> getBroadcastProperties() {
        TraceLog.entryLog();
        Set<Integer> propertySet = new HashSet<>();
        propertySet.add(RadioConstants.Band.BAND_AM);
        propertySet.add(RadioConstants.Band.BAND_FM);
        if (getDabPresence() == RadioConstants.ONE_VALUE) {
            propertySet.add(RadioConstants.Band.BAND_DAB);
        }
        TraceLog.exitLog();
        return propertySet;
    }

    /**
     * @brief  Method to get enabled meta data values according to region.
     * @return ArrayList : returns list of meta data values.
     */
    private ArrayList<String> getEnabledMetaDataValues() {
        TraceLog.entryLog();
        int region = RadioCommonInfo.getInstance()
                .getRegionFromProxiCountryCode();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "region" + region);
        mLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_METADATA_VALUES, region);
        ArrayList<String> enableMetaData = new ArrayList<>();
        switch (region) {

            case RadioConstants.Region.REGION_VENDOR_BRAZIL:
            case RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA:
            case RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA:
                Collections.addAll(enableMetaData,
                        RadioMetadata.METADATA_KEY_RDS_PS,
                        RadioMetadata.METADATA_KEY_RDS_PTY,
                        RadioMetadata.METADATA_KEY_RBDS_PTY,
                        RadioMetadata.METADATA_KEY_RDS_RT,
                        RadioMetadata.METADATA_KEY_TITLE,
                        RadioMetadata.METADATA_KEY_ARTIST,
                        RadioMetadata.METADATA_KEY_ALBUM,
                        RadioMetadata.METADATA_KEY_STATION_NAME,
                        RadioMetadata.METADATA_KEY_ITEM_TRACKNUMBER,
                        RadioMetadata.METADATA_KEY_ITEM_COMPOSITION,
                        RadioMetadata.METADATA_KEY_ITEM_MOVEMENT,
                        RadioMetadata.METADATA_KEY_ITEM_CONDUCTOR,
                        RadioMetadata.METADATA_KEY_ITEM_COMPOSER,
                        RadioMetadata.METADATA_KEY_ITEM_BAND,
                        RadioMetadata.METADATA_KEY_ITEM_COMMENT,
                        RadioMetadata.METADATA_KEY_ITEM_GENRE
                );
                break;
            case RadioConstants.Region.REGION_VENDOR_EUROPE:
                Collections.addAll(enableMetaData,
                        RadioMetadata.METADATA_KEY_RDS_PS,
                        RadioMetadata.METADATA_KEY_RDS_PTY,
                        RadioMetadata.METADATA_KEY_RBDS_PTY,
                        RadioMetadata.METADATA_KEY_RDS_RT,
                        RadioMetadata.METADATA_KEY_TITLE,
                        RadioMetadata.METADATA_KEY_ARTIST,
                        RadioMetadata.METADATA_KEY_ALBUM,
                        RadioMetadata.METADATA_KEY_DAB_PTY,
                        RadioMetadata.METADATA_KEY_STATION_NAME,
                        RadioMetadata.METADATA_KEY_ITEM_TRACKNUMBER,
                        RadioMetadata.METADATA_KEY_ITEM_COMPOSITION,
                        RadioMetadata.METADATA_KEY_ITEM_MOVEMENT,
                        RadioMetadata.METADATA_KEY_ITEM_CONDUCTOR,
                        RadioMetadata.METADATA_KEY_ITEM_COMPOSER,
                        RadioMetadata.METADATA_KEY_ITEM_BAND,
                        RadioMetadata.METADATA_KEY_ITEM_COMMENT,
                        RadioMetadata.METADATA_KEY_ITEM_GENRE,
                        RadioMetadata.METADATA_KEY_ART
                );

                if (getFm2Presence() == RadioConstants.ONE_VALUE) {
                    Collections.addAll(enableMetaData,
                            RadioMetadata.METADATA_KEY_ART,
                            RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME,
                            RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT,
                            RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME,
                            RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME_SHORT,
                            RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME,
                            RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT);
                }
                break;

            case RadioConstants.Region.REGION_VENDOR_ROW:
            case RadioConstants.Region.REGION_VENDOR_AUSTRALIA:
                if (getDabPresence() == RadioConstants.ONE_VALUE || getFm2Presence() == RadioConstants.ONE_VALUE) {
                    Collections.addAll(enableMetaData,
                            RadioMetadata.METADATA_KEY_RDS_PS,
                            RadioMetadata.METADATA_KEY_RDS_PTY,
                            RadioMetadata.METADATA_KEY_RBDS_PTY,
                            RadioMetadata.METADATA_KEY_RDS_RT,
                            RadioMetadata.METADATA_KEY_TITLE,
                            RadioMetadata.METADATA_KEY_ARTIST,
                            RadioMetadata.METADATA_KEY_ALBUM,
                            RadioMetadata.METADATA_KEY_ART,
                            RadioMetadata.METADATA_KEY_STATION_NAME,
                            RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME,
                            RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT,
                            RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME,
                            RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME_SHORT,
                            RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME,
                            RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT,
                            RadioMetadata.METADATA_KEY_DAB_PTY,
                            RadioMetadata.METADATA_KEY_ITEM_TRACKNUMBER,
                            RadioMetadata.METADATA_KEY_ITEM_COMPOSITION,
                            RadioMetadata.METADATA_KEY_ITEM_MOVEMENT,
                            RadioMetadata.METADATA_KEY_ITEM_CONDUCTOR,
                            RadioMetadata.METADATA_KEY_ITEM_COMPOSER,
                            RadioMetadata.METADATA_KEY_ITEM_BAND,
                            RadioMetadata.METADATA_KEY_ITEM_COMMENT,
                            RadioMetadata.METADATA_KEY_ITEM_GENRE
                    );
                } else {
                    Collections.addAll(enableMetaData,
                            RadioMetadata.METADATA_KEY_RDS_PS,
                            RadioMetadata.METADATA_KEY_RDS_PTY,
                            RadioMetadata.METADATA_KEY_RBDS_PTY,
                            RadioMetadata.METADATA_KEY_RDS_RT,
                            RadioMetadata.METADATA_KEY_TITLE,
                            RadioMetadata.METADATA_KEY_ARTIST,
                            RadioMetadata.METADATA_KEY_ALBUM,
                            RadioMetadata.METADATA_KEY_STATION_NAME,
                            RadioMetadata.METADATA_KEY_ITEM_TRACKNUMBER,
                            RadioMetadata.METADATA_KEY_ITEM_COMPOSITION,
                            RadioMetadata.METADATA_KEY_ITEM_MOVEMENT,
                            RadioMetadata.METADATA_KEY_ITEM_CONDUCTOR,
                            RadioMetadata.METADATA_KEY_ITEM_COMPOSER,
                            RadioMetadata.METADATA_KEY_ITEM_BAND,
                            RadioMetadata.METADATA_KEY_ITEM_COMMENT,
                            RadioMetadata.METADATA_KEY_ITEM_GENRE
                    );
                }
                break;

            default:
                Collections.addAll(enableMetaData,
                        RadioMetadata.METADATA_KEY_RDS_PS,
                        RadioMetadata.METADATA_KEY_RDS_PTY,
                        RadioMetadata.METADATA_KEY_RBDS_PTY,
                        RadioMetadata.METADATA_KEY_RDS_RT,
                        RadioMetadata.METADATA_KEY_TITLE,
                        RadioMetadata.METADATA_KEY_ARTIST,
                        RadioMetadata.METADATA_KEY_ALBUM,
                        RadioMetadata.METADATA_KEY_STATION_NAME,
                        RadioMetadata.METADATA_KEY_ITEM_TRACKNUMBER,
                        RadioMetadata.METADATA_KEY_ITEM_COMPOSITION,
                        RadioMetadata.METADATA_KEY_ITEM_MOVEMENT,
                        RadioMetadata.METADATA_KEY_ITEM_CONDUCTOR,
                        RadioMetadata.METADATA_KEY_ITEM_COMPOSER,
                        RadioMetadata.METADATA_KEY_ITEM_BAND,
                        RadioMetadata.METADATA_KEY_ITEM_COMMENT,
                        RadioMetadata.METADATA_KEY_ITEM_GENRE
                );
                break;
        }
        TraceLog.exitLog();
        return enableMetaData;
    }

    /**
     * @brief  Method to get last market information from shared preference.
     * @return int : Returns last market.
     */
    private int getLastMarket() {
        TraceLog.entryLog();
        SharedPreferences sharedPreferences = mContext.getSharedPreferences(RadioConstants.PREF_RADIO,
                Context.MODE_PRIVATE);
        final int countryCode = sharedPreferences.getInt(RadioConstants.PREF_LAST_MARKET,
                RadioConstants.INVALID_VALUE);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_GET_LAST_MARKET, countryCode);
        TraceLog.exitLog();
        return countryCode;
    }

    /**
     * @brief  This method is called to set sourceNotifications
     * @param  sourceNotifications : instance of SourceNotifications
     */
    public void setSourceNotifications(SourceNotifications sourceNotifications) {
        mSourceNotifications = sourceNotifications;
    }

    /**
     * @brief  This method is called to set sourceNotifications
     */
    public void onStationListUpdated() {
        TraceLog.entryLog();
        RadioCommonInfo.getInstance().setRefreshListStatus(false);
        if (mRadioTuner != null) {
            if (RadioCommonInfo.getInstance().getSourceType() == RadioConstants.Band.BAND_DAB) {
                boolean combineStatus = false;
                if (mRadioTuner.getServiceLink() == RadioStandard.SERVICELINK_TYPE_ON
                        || ((mRadioTuner.getAf() & RadioStandard.AF_TYPE_AF) != RadioConstants.ZERO_VALUE)) {
                    combineStatus = true;
                }
                TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND
                        + LOG_COMBINED_STATUS + combineStatus);
                List<RadioManager.ProgramInfo> dabStationList
                        = getStationListFromFramework(RadioConstants.Band.BAND_DAB,
                        RadioCommon.SORT_MODE_SERVICENAME, RadioConstants.SORT_ORDER
                                .SORT_ORDER_ASCENDING, combineStatus);
                DabManager.getInstance().setStationList(dabStationList);
                mLogUtility.info(RadioServiceDabLogIds.RADIO_FW_DAB_LIST,
                        dabStationList.size());
                mLogUtility.info(RadioServiceDabLogIds.DAB_STATION_LIST, dabStationList.toString());
                mSourceNotifications.onUpdateStationList(dabStationList.size());
            } else if (RadioCommonInfo.getInstance().getSourceType() == RadioConstants.Band.BAND_FM
                    && RadioServiceManager.getRadioServiceManagerInstance()
                    .getFm2Presence() == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
                int sortMode = RadioCommon.SORT_MODE_FREQUENCY;
                int region = RadioCommonInfo.getInstance()
                        .getRegionFromProxiCountryCode();
                if (region == RadioConstants.Region.REGION_VENDOR_EUROPE
                        || region == RadioConstants.Region.REGION_VENDOR_AUSTRALIA
                        || ((region == RadioConstants.Region.REGION_VENDOR_ROW)
                        && (getDabPresence() == RadioConstants.ONE_VALUE))) {
                    sortMode = RadioCommon.SORT_MODE_SERVICENAME;
                }
                getStationList(RadioConstants.Band.BAND_FM,
                        sortMode, RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, false);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "source not dab");
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "RadioTuner is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "onStationListUpdated Tuner object NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This is method is called to get station logo image from dab framework
     * @param  stationLogoId : Current station logo id
     * @return Bitmap        : Bitmap object of station logo
     */
    public Bitmap getStationLogoImage(int stationLogoId) {
        TraceLog.entryLog();
        Bitmap image = null;
        if (mRadioManager != null && mRadioTuner != null) {
            image = mRadioTuner.getStationLogoImage(stationLogoId);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return image;
    }

    /**
     * @brief  This is method is called to get album art image from dab framework
     * @param  albumArtId : Current album art id
     * @return Bitmap     : Bitmap object of album art
     */
    public Bitmap getAlbumArtImage(int albumArtId) {
        TraceLog.entryLog();
        Bitmap image = null;
        if (mRadioManager != null && mRadioTuner != null) {
            image = mRadioTuner.getAlbumArtImage(albumArtId);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "image: " + image);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, RADIO_MANAGER_OBJECT_ERROR_MSG);
        }
        TraceLog.exitLog();
        return image;
    }

    /**
     * @brief This method is used to request album art
     * @param albumArtId : Current album art id
     */
    public void requestAlbumArt(int albumArtId) {
        TraceLog.entryLog();
        MetaInfo metaInfo = RadioCommonInfo.getInstance().getCurrentMetaData();
        Bitmap albumArt;
        Bitmap bitmap = getAlbumArtImage(albumArtId);
        if (bitmap != null) {
            metaInfo.setAlbumArtId(albumArtId);
            RadioLogoManager.getInstance().saveImageLogo(bitmap);
            albumArt = RadioLogoManager.getInstance().getImageBitmap();
            metaInfo.setAlbumArtBitmap(albumArt);
            mSourceNotifications.onRequestAlbumArt(
                    RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, metaInfo);
        } else {
            metaInfo.setAlbumArtId(RadioConstants.ALBUMART_INVALID_IMAGE);
            mSourceNotifications.onRequestAlbumArt(
                    RadioConstants.TunerResult.TUNER_RESULT_FAILED, metaInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This is method is called to set the phaseDiversityType
     * @param  phaseDiversityType : phaseDiversityType to set
     * @return int     : status
     */
    @Override
    public int setPhaseDiversity(int phaseDiversityType) {
        TraceLog.entryLog();
        int  status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioTuner != null) {
            status = mRadioTuner.setPhaseDiversity(phaseDiversityType);
            RadioCommonInfo.getInstance().setPhaseDiversityStatus(phaseDiversityType);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_CONSTANT_RADIO_TUNER);
        }
        TraceLog.log(RadioConstants.TAG, "Phase diversity status " + status);
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_PHASE_DIVERSITY_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Method to check tuner initialization status
     * @return Tuner initialization status
     */
    public boolean isTunerInitialized() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mRadioTuner != null;
    }

    /**
     * @brief  This method is called to set RadioDiagEngModeNotifications
     * @param  radioEngModeNotifications : instance of RadioDiagEngModeNotifications
     */
    public void setDiagNotifications(RadioDiagEngModeNotifications radioEngModeNotifications) {
        mRadioEngModeNotifications = radioEngModeNotifications;
    }

    /**
     * @brief  This method is called to set band off for announcement.
     * @return RadioManager.ServiceId : Return active service id.
     */
    public RadioManager.ServiceId getServiceId() {
        return mServiceId;
    }

    /**
     * @brief This method will forcibly stop the running Announcement and add to ignore list.
     */
    public void stopAnnouncement() {
        synchronized (mLock) {
            announcementBandOff();
            addPlayingAnnouncementToIgnoredList();
            clearAnnouncementPopup();
        }
    }

    /**
     * @brief  This method is called to set band off for announcement.
     * @return int : status of band off.
     */
    public int announcementBandOff() {
        TraceLog.entryLog();
        int status = RadioConstants.INVALID_VALUE;
        if (mRadioManager != null && mRadioTuner != null) {
            status = mRadioTuner.setBand(RadioConstants.Band.BAND_OFF);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TA_BAND_OFF, status, "announcementBandOff");
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_ERROR_MSG);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TA_BAND_OFF_RADIO_MANAGER_NULL,
                    "RadioManager or RadioTuner null");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method is called for tune interrupt announcement.
     */
    public void tuneInterruptAnnouncement() {
        if (mRadioTuner != null) {
            int result = mRadioTuner.tuneInterruptAnnouncement(mServiceId, mAnnouncementType);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_INTERUPT, mAnnouncementType);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Announcement tuneInterruptAnnouncement result:" + result
                    + "serviceId:" + mServiceId);
            if (result == RadioCommon.STATUS_OK) {
                TraceLog.entryLog();
                mSourceNotifications.onAnnouncement(mPlayingAnnouncement);
                TraceLog.exitLog();
            }
        }
    }

    /**
     * @brief Method is called for show announcement in status bar.
     */
    public void showAnnouncementStatusBar() {
        if (mPlayingAnnouncement != null) {
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_SHOW_ANNOUNCEMENT_STATUS_BAR, mAnnouncementType);
            mSourceNotifications.showAnnouncementStatusBar(mPlayingAnnouncement);
        }
    }

    /**
     * @brief Method is called for tune interrupt announcement.
     */
    public void tunePsStation() {
        mLogUtility.info(RadioServiceDabLogIds.ANNOUNCEMENT_TUNE_PS_STATION);
        clearAnnouncementPopup();
        // Setting announcement status as false
        RadioCommonInfo.getInstance().setAnnouncementStatus(false);
        StationIdInfo stationIdInfo = null;
        if (RadioCommonInfo.getInstance().getLinkEnableStatus()) {
            mLogUtility.info(RadioServiceDabLogIds.LINKING_DURING_ANNOUNCEMENT);
            ProgramInfo programInfo = getLinkProgramInformation();
            if (programInfo != null) {
                stationIdInfo = RadioObjectConverter.getInstance()
                        .convertToStationIdInfo(programInfo.getServiceId());
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "programInfo");
            }
        } else {
            mLogUtility.info(RadioServiceDabLogIds.NOT_LINKING_TUNE_PS_STATION);
            stationIdInfo = RadioObjectConverter.getInstance()
                    .convertToStationIdInfo(RadioCommonInfo.getInstance().getPsServiceId());
        }
        int frequency = RadioCommonInfo.getInstance().getPsFrequency();
        int band = RadioCommonInfo.getInstance().getPsBand();
        int result = RadioCommon.STATUS_ERROR;
        if (mRadioTuner != null && stationIdInfo != null
                && (stationIdInfo.getBand() == RadioCommonInfo.getInstance().getSourceType()
                || RadioCommonInfo.getInstance().getLinkEnableStatus())) {
            result = tune(stationIdInfo, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Announcement tunePsStation result:" + result);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_WITH_SERVICE, result, "tuneWithServiceId");
        } else if (mRadioTuner != null && frequency != RadioConstants.INVALID_VALUE
                && (band == RadioCommonInfo.getInstance().getSourceType()
                || RadioCommonInfo.getInstance().getLinkEnableStatus())) {
            result = tune(band, frequency, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Announcement tunePsStation result:" + result);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TUNE_WITH_SERVICE, result, "tuneWithFrequency");
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_IS_NULL, "In else case,Null value");
        }

        if (result == RadioCommon.STATUS_OK
                && RadioCommonInfo.getInstance().getActionDuringAnnouncement() != RadioConstants.INVALID_VALUE) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Action during Announcement: "
                    + RadioCommonInfo.getInstance().getActionDuringAnnouncement() + "band: " + band);
            mLogUtility.info(RadioServiceLogIds.ACTION_DURING_ANNOUNCEMENT,
                    new Integer[]{RadioCommonInfo.getInstance().getActionDuringAnnouncement(), band});
            if (RadioCommonInfo.getInstance().getActionDuringAnnouncement() == RadioConstants.INTERFACE_ID.SEEK
                    && (band == RadioConstants.Band.BAND_AM || band == RadioConstants.Band.BAND_FM)) {
                int[] params = RadioCommonInfo.getInstance().getActionParamsDuringAnnouncement();
                RadioBandManager.getInstance().seek(params[RadioConstants.ZERO_VALUE],
                        params[RadioConstants.ONE_VALUE]);
            } else if (RadioCommonInfo.getInstance().getActionDuringAnnouncement()
                    == RadioConstants.INTERFACE_ID.STEP) {
                int[] params = RadioCommonInfo.getInstance().getActionParamsDuringAnnouncement();
                RadioBandManager.getInstance().step(params[RadioConstants.ZERO_VALUE],
                        params[RadioConstants.ONE_VALUE], params[RadioConstants.TWO_VALUE],
                        params[RadioConstants.THREE_VALUE]);
            } else if (RadioCommonInfo.getInstance().getActionDuringAnnouncement()
                    == RadioConstants.INTERFACE_ID.SCAN) {
                RadioBandManager.getInstance().requestScanStationList();
            } else if (RadioCommonInfo.getInstance().getActionDuringAnnouncement()
                    == RadioConstants.INTERFACE_ID.TUNE_SCAN) {
                int[] params = RadioCommonInfo.getInstance().getActionParamsDuringAnnouncement();
                RadioBandManager.getInstance().tuneScan(params[RadioConstants.ZERO_VALUE],
                        params[RadioConstants.ONE_VALUE], false);
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "In Valid  value");
            }
        }
        RadioCommonInfo.getInstance().setActionDuringAnnouncement(RadioConstants.INVALID_VALUE);
    }

    /**
     * @brief This method is called to clear announcement popup.
     */
    public void clearAnnouncementPopup() {
        if (mSourceNotifications != null) {
            mSourceNotifications.onAnnouncementComplete();
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TA_COMPLETE, "Announcement Complete");
        }
    }

    /**
     * @brief Method is called for adding playing announcement to ignored list.
     */
    public void addPlayingAnnouncementToIgnoredList() {
        TraceLog.entryLog();
        if (mPlayingAnnouncement != null) {
            // Playing announcement ended
            mIsAnnouncementPlaying = false;
            List<AnnouncementInfo> ignoredList = new ArrayList<>();
            ignoredList.add(mPlayingAnnouncement);
            addToIgnoredList(ignoredList);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "addPlayingAnnouncementToIgnoredList");
            mLogUtility.info(RadioServiceLogIds.RADIO_ANNOUNCEMENT_ENDED_BY_AMM, "addPlayingAnnouncementToIgnoredList");
            mServiceId = null;
            mPlayingAnnouncement = null;
            mAnnouncementType = RadioConstants.INVALID_VALUE;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to end of announcement.
     */
    private void announcementComplete() {
        TraceLog.entryLog();
        if (mServiceId != null && mIsAnnouncementPlaying) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "isSameStation: " + RadioCommonInfo.getInstance()
                    .isSameStation(mServiceId, RadioCommonInfo.getInstance().getActiveServiceId())
                    + " serviceId: " + mServiceId + " type: " + mAnnouncementType);
            if (!RadioCommonInfo.getInstance()
                    .isSameStation(mServiceId, RadioCommonInfo.getInstance().getActiveServiceId())) {
                announcementEnd();
            } else {
                int announcementId = RadioCommonInfo.getInstance().getAnnouncementId(mAnnouncementType, mServiceId);
                RadioAudioManager.getRadioAudioManagerInstance().requestTaEnd(announcementId);
                if (RadioCommonInfo.getInstance().getAnnouncementPlayStatus() == AudioModeManager.ACTION_WAIT) {
                    mLogUtility.info(RadioServiceDabLogIds.ANNOUNCEMENT_END_SAME_STATION_IN_WAIT_STATUS);
                    tunePsStation();
                }
            }
            // Playing announcement ended
            mIsAnnouncementPlaying = false;
            mServiceId = null;
            mPlayingAnnouncement = null;
            mAnnouncementType = RadioConstants.INVALID_VALUE;
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "serviceId instance is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to end announcement for other station.
     */
    private void announcementEnd() {
        TraceLog.entryLog();
        int status = announcementBandOff();
        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TA_END, status, "announcementEnd");
        if (status == RadioCommon.STATUS_OK) {
            int announcementId = RadioCommonInfo.getInstance().getAnnouncementId(mAnnouncementType, mServiceId);
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_ANNOUNCEMENT_END_TA_ID,  announcementId);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "announcementEnd Announcement Id" + announcementId);
            RadioAudioManager.getRadioAudioManagerInstance().requestTaEnd(announcementId);
            if (RadioCommonInfo.getInstance().getAnnouncementPlayStatus() == AudioModeManager.ACTION_WAIT) {
                mLogUtility.info(RadioServiceDabLogIds.ANNOUNCEMENT_END_OTHER_STATION_IN_WAIT_STATUS);
                tunePsStation();
            }
        }
        if (!RadioCommonInfo.getInstance().isRadioSource()) {
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TA_ANNOUNCEMENT_END, "Announcement Complete");
            clearAnnouncementPopup();
            // Setting announcement status as false
            RadioCommonInfo.getInstance().setAnnouncementStatus(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for update ignored announcement list.
     * @param announcementList : List of AnnouncementInfo.
     */
    private void updateIgnoredList(List<AnnouncementInfo> announcementList) {
        if (mIgnoredAnnouncementList != null && mIgnoredAnnouncementList.size() > RadioConstants.ZERO_VALUE) {
            for (int position = RadioConstants.ZERO_VALUE; position < mIgnoredAnnouncementList.size(); position++) {
                if (!announcementList.contains(mIgnoredAnnouncementList.get(position))) {
                    //Remove from ignored list
                    mIgnoredAnnouncementList.remove(position);
                }
            }
            mLogUtility.info(RadioServiceDabLogIds.IGNORED_ANNOUNCEMENT_LIST, mIgnoredAnnouncementList.size());
            TraceLog.log(Log.INFO, RadioConstants.TAG, "updateIgnoredList size:" + mIgnoredAnnouncementList.size());
        }
    }

    /**
     * @brief  This method is called for filtering new announcements.
     * @param  announcementList : List of AnnouncementInfo.
     * @return List : Return new AnnouncementInfo list.
     */
    private List<AnnouncementInfo> filterNewAnnouncements(List<AnnouncementInfo> announcementList) {
        List<AnnouncementInfo> newAnnouncements = new ArrayList<>();
        if (mIgnoredAnnouncementList != null) {
            for (int position = RadioConstants.ZERO_VALUE; position < announcementList.size(); position++) {
                AnnouncementInfo announcementInfo = announcementList.get(position);
                mLogUtility.info(RadioServiceDabLogIds.DETECTED_ANNOUNCEMENT, announcementInfo.getType());
                TraceLog.log(Log.INFO, RadioConstants.TAG, "detected announcements: " + announcementInfo.getType());
                if (!mIgnoredAnnouncementList.contains(announcementInfo)) {
                    //Create new announcement list
                    newAnnouncements.add(announcementInfo);
                }
            }
        }
        mLogUtility.info(RadioServiceDabLogIds.FILTER_NEW_ANNOUNCEMENT_LIST, newAnnouncements.size());
        TraceLog.log(Log.INFO, RadioConstants.TAG, "filterNewAnnouncements size:" + newAnnouncements.size());
        return newAnnouncements;
    }

    /**
     * @brief This method is called for adding announcements to ignore list.
     * @param announcementList : List of AnnouncementInfo.
     */
    private void addToIgnoredList(List<AnnouncementInfo> announcementList) {
        if (mIgnoredAnnouncementList != null) {
            for (int position = RadioConstants.ZERO_VALUE; position < announcementList.size(); position++) {
                if (!mIgnoredAnnouncementList.contains(announcementList.get(position))) {
                    //Add to ignored list
                    mIgnoredAnnouncementList.add(announcementList.get(position));
                }
            }
            mLogUtility.info(RadioServiceDabLogIds.ADD_IGNORED_ANNOUNCEMENT, mIgnoredAnnouncementList.size());
            TraceLog.log(Log.INFO, RadioConstants.TAG, "addToIgnoredList size:" + mIgnoredAnnouncementList.size());
        }
    }

    /**
     * @brief This method is called to manage new announcement.
     * @param announcementList : List of AnnouncementInfo.
     */
    private void manageNewAnnouncement(List<AnnouncementInfo> announcementList) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.MANAGE_NEW_ANNOUNCEMENT, announcementList.size());
        TraceLog.log(Log.INFO, RadioConstants.TAG, "manageNewAnnouncement size:" + announcementList.size());
        if (announcementList.size() == RadioConstants.ONE_VALUE) {
            startAnnouncement(announcementList.get(RadioConstants.ZERO_VALUE));
        } else  if (announcementList.size() >= RadioConstants.TWO_VALUE) {
            boolean isAlarmDetected = false;
            for (int position = RadioConstants.ZERO_VALUE; position < announcementList.size(); position++) {
                if (announcementList.get(position).getType() == RadioAnnouncement.TYPE_RDS_PTY_ALARM
                        || announcementList.get(position).getType() == RadioAnnouncement.TYPE_DAB_ALARM) {
                    isAlarmDetected = true;
                    mLogUtility.info(RadioServiceDabLogIds.NEW_ALARM_DETECTED,
                            announcementList.get(position).getType());
                    startAnnouncement(announcementList.get(position));
                    announcementList.remove(position);
                    addToIgnoredList(announcementList);
                    break;
                }
            }
            if (!isAlarmDetected) {
                makePlayAndPendingAnnouncement(announcementList, false);
            }
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, LOG_INVALID_ANNOUNCEMENT_LIST_SIZE);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to manage pending announcement.
     * @param announcementList : List of AnnouncementInfo.
     */
    private void managePendingAnnouncement(List<AnnouncementInfo> announcementList) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.MANAGE_PENDING_ANNOUNCEMENT, announcementList.size());
        TraceLog.log(Log.INFO, RadioConstants.TAG, "managePendingAnnouncement size:" + announcementList.size());
        if (announcementList.size() == RadioConstants.ZERO_VALUE) {
            onAnnouncementPending(new ArrayList<AnnouncementInfo>());
        } else if (announcementList.size() == RadioConstants.ONE_VALUE) {
            startAnnouncement(announcementList.get(RadioConstants.ZERO_VALUE));
            onAnnouncementPending(new ArrayList<AnnouncementInfo>());
        } else  if (announcementList.size() >= RadioConstants.TWO_VALUE) {
            boolean isAlarmDetected = false;
            for (int position = RadioConstants.ZERO_VALUE; position < announcementList.size(); position++) {
                if (announcementList.get(position).getType() == RadioAnnouncement.TYPE_RDS_PTY_ALARM
                        || announcementList.get(position).getType() == RadioAnnouncement.TYPE_DAB_ALARM) {
                    isAlarmDetected = true;
                    mLogUtility.info(RadioServiceDabLogIds.NEW_ALARM_DETECTED,
                            announcementList.get(position).getType());
                    startAnnouncement(announcementList.get(position));
                    announcementList.remove(position);
                    onAnnouncementPending(new ArrayList<AnnouncementInfo>());
                    addToIgnoredList(announcementList);
                    break;
                }
            }
            if (!isAlarmDetected) {
                int lastAnnouncementPosition  = announcementList.size() - RadioConstants.ONE_VALUE;
                boolean isPrevAnnouncementDetected = false;
                for (int position = RadioConstants.ZERO_VALUE; position < announcementList.size(); position++) {
                    if (RadioCommonInfo.getInstance().isSameAnnouncement(
                            mPendingAnnouncement, announcementList.get(position))) {
                        isPrevAnnouncementDetected = true;
                        mLogUtility.info(RadioServiceDabLogIds.PREV_PENDING_DETECTED,
                                announcementList.get(position).getType());
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "prev pending detected");
                        addPendingAnnouncement(announcementList.get(lastAnnouncementPosition));
                        announcementList.remove(announcementList.get(lastAnnouncementPosition));
                        addToIgnoredList(announcementList);
                        break;
                    }
                }
                if (!isPrevAnnouncementDetected) {
                    makePlayAndPendingAnnouncement(announcementList, false);
                }
            }
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, LOG_INVALID_ANNOUNCEMENT_LIST_SIZE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to manage playing announcement.
     * @param announcementList : List of AnnouncementInfo.
     */
    private void managePlayingAnnouncement(List<AnnouncementInfo> announcementList) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.MANAGE_PLAYING_ANNOUNCEMENT, announcementList.size());
        TraceLog.log(Log.INFO, RadioConstants.TAG, "managePlayingAnnouncement size:" + announcementList.size());
        if (announcementList.size() == RadioConstants.ZERO_VALUE) {
            announcementComplete();
        } else if (announcementList.size() == RadioConstants.ONE_VALUE) {
            changeAnnouncement(announcementList.get(RadioConstants.ZERO_VALUE));
        } else  if (announcementList.size() >= RadioConstants.TWO_VALUE) {
            boolean isAlarmDetected = false;
            for (int position = RadioConstants.ZERO_VALUE; position < announcementList.size(); position++) {
                if (announcementList.get(position).getType() == RadioAnnouncement.TYPE_RDS_PTY_ALARM
                        || announcementList.get(position).getType() == RadioAnnouncement.TYPE_DAB_ALARM) {
                    isAlarmDetected = true;
                    if (RadioCommonInfo.getInstance().isSameAnnouncement(
                            mPlayingAnnouncement, announcementList.get(position))) {
                        mLogUtility.info(RadioServiceDabLogIds.PREV_ALARM_DETECTED,
                                announcementList.get(position).getType());
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "prev alarm detected");
                        announcementList.remove(announcementList.get(position));
                        addToIgnoredList(announcementList);
                    } else {
                        mLogUtility.info(RadioServiceDabLogIds.NEW_ALARM_DETECTED,
                                announcementList.get(position).getType());
                        AnnouncementInfo announcementInfo = announcementList.get(position);
                        announcementList.remove(announcementList.get(position));
                        if (announcementList.contains(mPlayingAnnouncement)) {
                            announcementList.remove(mPlayingAnnouncement);
                        }
                        changeAnnouncement(announcementInfo);
                        addToIgnoredList(announcementList);
                    }
                    break;
                }
            }
            if (!isAlarmDetected) {
                int lastAnnouncementPosition  = announcementList.size() - RadioConstants.ONE_VALUE;
                boolean isPrevAnnouncementDetected = false;
                for (int position = RadioConstants.ZERO_VALUE; position < announcementList.size(); position++) {
                    if (RadioCommonInfo.getInstance().isSameAnnouncement(
                            mPlayingAnnouncement, announcementList.get(position))) {
                        isPrevAnnouncementDetected = true;
                        mLogUtility.info(RadioServiceDabLogIds.PREV_PLAYING_DETECTED,
                                announcementList.get(position).getType());
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "prev playing detected");
                        AnnouncementInfo announcementInfo = announcementList.get(lastAnnouncementPosition);
                        announcementList.remove(announcementList.get(lastAnnouncementPosition));
                        if (announcementList.contains(mPlayingAnnouncement)) {
                            announcementList.remove(mPlayingAnnouncement);
                        }
                        addPendingAnnouncement(announcementInfo);
                        addToIgnoredList(announcementList);
                        break;
                    }
                }
                if (!isPrevAnnouncementDetected) {
                    makePlayAndPendingAnnouncement(announcementList, true);
                }
            }
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, LOG_INVALID_ANNOUNCEMENT_LIST_SIZE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to manage pending and playing announcement.
     * @param announcementList : List of AnnouncementInfo.
     */
    private void managePendingAndPlayingAnnouncement(List<AnnouncementInfo> announcementList) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.MANAGE_PLAYING_AND_PENDING_ANNOUNCEMENT, announcementList.size());
        TraceLog.log(Log.INFO, RadioConstants.TAG, "managePendingAndPlayingAnnouncement size:"
                + announcementList.size());
        if (announcementList.size() == RadioConstants.ZERO_VALUE) {
            announcementComplete();
            onAnnouncementPending(new ArrayList<AnnouncementInfo>());
        } else if (announcementList.size() == RadioConstants.ONE_VALUE) {
            if (RadioCommonInfo.getInstance().isSameAnnouncement(
                    mPlayingAnnouncement, announcementList.get(RadioConstants.ZERO_VALUE))) {
                onAnnouncementPending(new ArrayList<AnnouncementInfo>());
            } else if (RadioCommonInfo.getInstance().isSameAnnouncement(
                    mPendingAnnouncement, announcementList.get(RadioConstants.ZERO_VALUE))) {
                announcementComplete();
            } else {
                changeAnnouncement(announcementList.get(RadioConstants.ZERO_VALUE));
                onAnnouncementPending(new ArrayList<AnnouncementInfo>());
            }
        } else  if (announcementList.size() >= RadioConstants.TWO_VALUE) {
            boolean isAlarmDetected = false;
            for (int position = RadioConstants.ZERO_VALUE; position < announcementList.size(); position++) {
                if (announcementList.get(position).getType() == RadioAnnouncement.TYPE_RDS_PTY_ALARM
                        || announcementList.get(position).getType() == RadioAnnouncement.TYPE_DAB_ALARM) {
                    isAlarmDetected = true;
                    mLogUtility.info(RadioServiceDabLogIds.NEW_ALARM_DETECTED,
                            announcementList.get(position).getType());
                    AnnouncementInfo announcementInfo = announcementList.get(position);
                    announcementList.remove(announcementList.get(position));
                    if (announcementList.contains(mPlayingAnnouncement)) {
                        announcementList.remove(mPlayingAnnouncement);
                    }
                    changeAnnouncement(announcementInfo);
                    onAnnouncementPending(new ArrayList<AnnouncementInfo>());
                    addToIgnoredList(announcementList);
                    break;
                }
            }
            if (!isAlarmDetected) {
                int lastAnnouncementPosition  = announcementList.size() - RadioConstants.ONE_VALUE;
                boolean isPrevAnnouncementDetected = false;
                for (int position = RadioConstants.ZERO_VALUE; position < announcementList.size(); position++) {
                    if (RadioCommonInfo.getInstance().isSameAnnouncement(
                            mPlayingAnnouncement, announcementList.get(position))) {
                        isPrevAnnouncementDetected = true;
                        mLogUtility.info(RadioServiceDabLogIds.PREV_PLAYING_DETECTED,
                                announcementList.get(position).getType());
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "prev playing detected");
                        AnnouncementInfo announcementInfo = announcementList.get(lastAnnouncementPosition);
                        announcementList.remove(announcementList.get(lastAnnouncementPosition));
                        if (announcementList.contains(mPlayingAnnouncement)) {
                            announcementList.remove(mPlayingAnnouncement);
                        }
                        addPendingAnnouncement(announcementInfo);
                        addToIgnoredList(announcementList);
                        break;
                    } else if (RadioCommonInfo.getInstance().isSameAnnouncement(
                            mPendingAnnouncement, announcementList.get(position))) {
                        isPrevAnnouncementDetected = true;
                        mLogUtility.info(RadioServiceDabLogIds.PREV_PENDING_DETECTED,
                                announcementList.get(position).getType());
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "prev pending detected");
                        announcementComplete();
                        addPendingAnnouncement(announcementList.get(lastAnnouncementPosition));
                        announcementList.remove(announcementList.get(lastAnnouncementPosition));
                        addToIgnoredList(announcementList);
                        break;
                    }  else {
                        mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL,
                                "Invalid announcement type");
                    }
                }
                if (!isPrevAnnouncementDetected) {
                    makePlayAndPendingAnnouncement(announcementList, true);
                }
            }
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, LOG_INVALID_ANNOUNCEMENT_LIST_SIZE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to add playing and pending announcement.
     * @param announcementList : List of AnnouncementInfo.
     * @param isChange : Status of change announcement required.
     */
    private void makePlayAndPendingAnnouncement(List<AnnouncementInfo> announcementList, boolean isChange) {
        mLogUtility.info(RadioServiceDabLogIds.PLAY_AND_PENDING_ANNOUNCEMENT, announcementList.size());
        TraceLog.log(Log.INFO, RadioConstants.TAG, "makePlayAndPendingAnnouncement size:" + announcementList.size());
        int lastAnnouncementPosition  = announcementList.size() - RadioConstants.ONE_VALUE;
        if (isChange) {
            changeAnnouncement(announcementList.get(RadioConstants.ZERO_VALUE));
        } else {
            startAnnouncement(announcementList.get(RadioConstants.ZERO_VALUE));
        }
        addPendingAnnouncement(announcementList.get(lastAnnouncementPosition));
        announcementList.remove(announcementList.get(RadioConstants.ZERO_VALUE));
        announcementList.remove(announcementList.get(lastAnnouncementPosition));
        addToIgnoredList(announcementList);
    }

    /**
     * @brief Method is called for add pending announcement.
     * @param announcementInfo : AnnouncementInfo details for pending.
     */
    private void addPendingAnnouncement(AnnouncementInfo announcementInfo) {
        List<AnnouncementInfo> announcementList = new ArrayList<>();
        announcementList.add(announcementInfo);
        onAnnouncementPending(announcementList);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "startAnnouncement pending info:" + announcementInfo);
    }

    /**
     * @brief Method is called for displaying announcement in status bar.
     * @param announcementList : List of AnnouncementInfo.
     */
    private void onAnnouncementPending(List<AnnouncementInfo> announcementList) {
        TraceLog.entryLog();
        if (announcementList != null && !announcementList.isEmpty()) {
            // Storing playing announcement info.
            mPendingAnnouncement = announcementList.get(RadioConstants.ZERO_VALUE);
            int mute = RadioCommonInfo.getInstance().getMuteState();
            if (!(RadioCommonInfo.getInstance().getCallStatus() && mute == Constants.MuteState.ON)) {
                // Play announcement tone
                playAnnouncementAlert(mPendingAnnouncement.getType());
            }
            // Pending announcement added
            mIsAnnouncementPending = true;
            mLogUtility.info(RadioServiceDabLogIds.PENDING_ANNOUNCEMENT, mPendingAnnouncement.getType());
            TraceLog.log(Log.INFO, RadioConstants.TAG, "onAnnouncementPending size:" + announcementList.size());
        } else {
            // Pending announcement ended
            mIsAnnouncementPending = false;
            mPendingAnnouncement = null;
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Clear Announcement");
            mLogUtility.info(RadioServiceDabLogIds.CLEAR_PENDING_ANNOUNCEMENT, RadioConstants.ZERO_VALUE);
        }
        mSourceNotifications.onMultiAnnouncement(announcementList);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for playing new announcement.
     * @param announcementInfo : AnnouncementInfo details for play.
     */
    private void startAnnouncement(AnnouncementInfo announcementInfo) {
        TraceLog.entryLog();
        RadioServiceManager.getRadioServiceManagerInstance().cancelRequestScanStationList();
        if (RadioCommonInfo.getInstance().getSeekProgress()) {
            cancelSeek(RadioConstants.CancelType.CANCEL_TYPE_CANCEL);
        } else if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
            RadioBandManager.getInstance().cancelTuneScan();
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "Invalid Value");
        }
        // Set playing announcement details
        StationIdInfo stationId = announcementInfo.getStationInfo().getId();
        mServiceId = RadioObjectConverter.getInstance().convertToServiceIdInfo(stationId);
        mAnnouncementType = announcementInfo.getType();
        // Playing announcement added
        mIsAnnouncementPlaying = true;
        // Play announcement tone
        playAnnouncementAlert(mAnnouncementType);
        int announcementId = RadioCommonInfo.getInstance().getAnnouncementId(mAnnouncementType, mServiceId);
        // Setting announcement status as true
        RadioCommonInfo.getInstance().setAnnouncementStatus(true);
        RadioCommonInfo.getInstance().setAnnouncementType(mAnnouncementType);
        // Play announcement
        RadioAudioManager.getRadioAudioManagerInstance().requestTaStart(announcementId);
        mLogUtility.info(RadioServiceDabLogIds.PLAY_ANNOUNCEMENT, announcementInfo.getType());
        TraceLog.log(Log.INFO, RadioConstants.TAG, "startAnnouncement play info:" + announcementInfo);
        // Storing playing announcement info.
        mPlayingAnnouncement = announcementInfo;
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for change announcement.
     * @param announcementInfo : AnnouncementInfo details for play.
     */
    private void changeAnnouncement(AnnouncementInfo announcementInfo) {
        TraceLog.entryLog();
        if (mPlayingAnnouncement != null && !mPlayingAnnouncement.equals(announcementInfo)) {
            RadioServiceManager.getRadioServiceManagerInstance().cancelRequestScanStationList();
            if (RadioCommonInfo.getInstance().getSeekProgress()) {
                cancelSeek(RadioConstants.CancelType.CANCEL_TYPE_CANCEL);
            } else if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
                RadioBandManager.getInstance().cancelTuneScan();
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "In else case invalid type");
            }
            // Set playing announcement details
            StationIdInfo stationId = announcementInfo.getStationInfo().getId();
            mServiceId = RadioObjectConverter.getInstance().convertToServiceIdInfo(stationId);
            mAnnouncementType = announcementInfo.getType();
            // Playing announcement added
            mIsAnnouncementPlaying = true;
            // Play announcement tone
            playAnnouncementAlert(mAnnouncementType);
            int announcementId = RadioCommonInfo.getInstance().getAnnouncementId(mAnnouncementType, mServiceId);
            // Setting announcement status as true
            RadioCommonInfo.getInstance().setAnnouncementStatus(true);
            RadioCommonInfo.getInstance().setAnnouncementType(mAnnouncementType);
            if (announcementInfo.getType() == mPlayingAnnouncement.getType()
                    && !RadioCommonInfo.getInstance().getCallStatus()) {
                tuneInterruptAnnouncement();
            } else {
                int status = announcementBandOff();
                if (status == RadioCommon.STATUS_OK) {
                    // Play announcement
                    RadioAudioManager.getRadioAudioManagerInstance().requestTaStart(announcementId);
                }
            }
            mLogUtility.info(RadioServiceDabLogIds.CHANGE_ANNOUNCEMENT, announcementInfo.getType());
            TraceLog.log(Log.INFO, RadioConstants.TAG, "changeAnnouncement play info:" + announcementInfo);
            // Storing playing announcement info.
            mPlayingAnnouncement = announcementInfo;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called for selecting announcement alert tone.
     * @param type : Type of playing announcement.
     */
    private void playAnnouncementAlert(int type) {
        TraceLog.entryLog();
        int announcementType;
        switch (type) {
            case RadioAnnouncement.TYPE_RDS_TRAFFIC:
            case RadioAnnouncement.TYPE_DAB_ROAD_TRAFFIC_FLASH:
                announcementType = AudioModeManager.ALERT_TYPE_3;
                break;

            case RadioAnnouncement.TYPE_RDS_PTY_SPORTS:
            case RadioAnnouncement.TYPE_DAB_SPORT_REPORT:
                announcementType = AudioModeManager.ALERT_TYPE_1;
                break;

            case RadioAnnouncement.TYPE_RDS_PTY_WEATHER:
            case RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH:
                announcementType = AudioModeManager.ALERT_TYPE_4;
                break;

            default:
                announcementType = AudioModeManager.ALERT_TYPE_5;
                break;
        }
        // Play announcement tone
        RadioAudioManager.getRadioAudioManagerInstance().playAlert(announcementType);
        TraceLog.entryLog();
    }

    @Override
    public List<TunerUseStatus> getTunerUseState() {
        TraceLog.entryLog();
        List<TunerUseStatus> tunerUseStatuses = null;
        if (mRadioTunerDiag != null) {
            tunerUseStatuses = mRadioTunerDiag.getTunerUseState();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mRadioTunerDiag is null");
        }
        TraceLog.exitLog();
        return tunerUseStatuses;
    }

    /**
    * @brief This method is called to get the the Tuner status
    * @param  type : Vendor status type.
    * @return VendorStatus : Vendor status.
    */
    @Override
    public List<String> getVendorStatus(int type) {
        TraceLog.entryLog();
        List<String> vendorStatus = null;
        if (mRadioTunerDiag != null) {
            vendorStatus = mRadioTunerDiag.getVendorStatus(type);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mRadioTunerDiag is null");
        }
        TraceLog.exitLog();
        return vendorStatus;
    }

    /**
     * @brief  This method is called to get the current station EPG info
     * @return EpgInfo : EPG info
     */
    @Override
    public List<EpgInfo> getCurrentStationEpgList() {
        List<EpgInfo> epgList = new ArrayList<>();
        mLogUtility.info(RadioServiceDabLogIds.RADIO_FW_INF_EPG_LIST_SIZE,
                RadioCommonInfo.getInstance().getEpgList().size());
        if (mRadioTuner != null && RadioCommonInfo.getInstance().getEpgList().size() == RadioConstants.ZERO_VALUE) {
            RadioManager.EpgList epgInfoList = mRadioTuner.getCurrentEpgList();
            if (epgInfoList != null) {
                List<RadioManager.EpgInfo> epgInfo = epgInfoList.getEpgList();
                RadioCommonInfo.getInstance().convertEpgList(epgInfo);
                RadioManager.ServiceId serviceId = RadioManager.ServiceId
                        .createSelectorServiceId(epgInfoList.getSelector());
                RadioManager.ServiceId currentServiceId = RadioCommonInfo
                        .getInstance().getActiveServiceId();
                if (RadioCommonInfo.getInstance().isSameStation(serviceId, currentServiceId)) {
                    epgList = RadioCommonInfo.getInstance().getEpgList();
                } else {
                    RadioCommonInfo.getInstance().getEpgList().clear();
                }
                RadioCommonInfo.getInstance().setEpgServiceId(serviceId);
            }
        } else {
            epgList = RadioCommonInfo.getInstance().getEpgList();
        }
        mLogUtility.info(RadioServiceDabLogIds.RADIO_CNRT_EPG_LIST, epgList.toString());
        return epgList;
    }

    /**
     * Method to get alternative stations for the current broadcasting station
     * @return RadioManager.ProgramInfo : alternative stations for the current broadcasting station
     */
    public ProgramInfo getLinkProgramInformation() {
        TraceLog.entryLog();
        ProgramInfo programInfo = null;
        if (mRadioTuner != null) {
            programInfo = mRadioTuner.getLinkProgramInformation();
            if (programInfo != null) {
                TraceLog.log(Log.INFO, RadioConstants.TAG,
                        "programInfo: " + programInfo.getServiceName());
                mLogUtility.info(RadioServiceLogIds.GET_LINK_PROGRAM_INFORMATION,
                        "info" + programInfo.toString());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, LOG_CONSTANT_RADIO_TUNER_NULL);
        }
        TraceLog.exitLog();
        return programInfo;
    }

    /**
     * @brief Method to update station list item.
     * @param list : Updated list item.
     */
    public void onStationListUpdatedItem(List<RadioManager.ProgramInfo> list) {
        StationInfo currentStationInfo = RadioCommonInfo.getInstance().getCurrentStationInfo();
        if (currentStationInfo != null) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "current station band" + currentStationInfo.getBandMode()
                    + "current station name" + currentStationInfo.getStationName());
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_ON_STATION_UPDATE_ITEM_BAND,
                    currentStationInfo.getBandMode());
            mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_ON_STATION_UPDATE_ITEM_FREQ,
                    currentStationInfo.getFrequency());
            if ((currentStationInfo.getBandMode() == RadioConstants.Band.BAND_FM)
                    && (currentStationInfo.getStationName() != null
                    && currentStationInfo.getStationName().isEmpty())) {
                for (RadioManager.ProgramInfo programInfo : list) {
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "current station frequency"
                            + currentStationInfo.getFrequency()
                            + "programInfo frequency" + programInfo.getFrequency());
                    mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_ON_STATION_UPDATE_ITEM_RECEIVED_FREQ,
                            programInfo.getFrequency());
                    if ((currentStationInfo.getFrequency() == programInfo.getFrequency())
                            && (currentStationInfo.getStationName() != programInfo.getServiceName())
                            && mRadioTuner != null) {
                        int region = RadioCommonInfo.getInstance().getRegionFromProxiCountryCode();
                        int sortMode = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;
                        if (region == RadioConstants.Region.REGION_VENDOR_EUROPE
                                || region == RadioConstants.Region.REGION_VENDOR_AUSTRALIA
                                || ((region == RadioConstants.Region.REGION_VENDOR_ROW)
                                && (getDabPresence() == RadioConstants.ONE_VALUE))) {
                            sortMode = RadioCommon.SORT_MODE_SERVICENAME;
                        } else if (region == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA) {
                            sortMode = RadioCommon.SORT_MODE_FREQUENCYORSIGNALSTRENGTH;
                        } else {
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "On onStationListUpdatedItem Else,"
                                    + " Sort Mode: Frequency");
                        }
                        mLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_ON_STATION_UPDATE_ITEM_SORT_MODE,
                                sortMode);
                        List<RadioManager.ProgramInfo> updatedStationList
                                = getStationListFromFramework(RadioConstants.Band.BAND_FM, sortMode,
                                RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, false);
                        mSourceNotifications.onUpdateStationList(updatedStationList.size());
                    }
                }
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "currentStationInfo is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get VenderInfo form framework and set in RadioCommon class.
     */
    public void getVenderInfo() {
        TraceLog.entryLog();
        if (mRadioManager != null) {
            RadioManager.ModuleProperties moduleProperties = mRadioManager.getProperties();
            if (moduleProperties != null) {
                VenderInfo venderInfo = new VenderInfo();
                venderInfo.setMaker(moduleProperties.getImplementor());
                venderInfo.setProduct(moduleProperties.getProduct());
                venderInfo.setSerial(moduleProperties.getSerial());
                venderInfo.setVersion(moduleProperties.getVersion());
                RadioCommonInfo.getInstance().setVenderInfo(venderInfo);
                TraceLog.log(Log.INFO, RadioConstants.TAG,
                        "venderInfo: " + venderInfo.toString());
            } else {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "moduleProperties is null for vendor info");
                mLogUtility.info(RadioServiceLogIds.RADIO_FRW_INF_MODULE_PROPERTY_NULL);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "getVenderInfo mRadioManager NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting DAB presence.
     * @return int: Returns DAB presence.
     */
    public int getDabPresence() {
        TraceLog.entryLog();
        int presence = RadioConstants.DEFAULT_VALUE;
        if (mRadioManager != null) {
            boolean isDab = false;
            RadioManager.ModuleProperties properties = mRadioManager.getProperties();
            if (properties != null) {
                RadioManager.VariantCoding variantCoding = properties.getVariantCoding();
                isDab = variantCoding.isSupportedBand(RadioConstants.Band.BAND_DAB);
                TraceLog.log(Log.INFO, TAG, "Proxi DAB presence: " + isDab);
                mLogUtility.info(RadioServiceDabLogIds.RADIO_FRW_INF_DAB_PRESENCE, isDab);
            } else {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "moduleProperties is null for DAB presence");
                mLogUtility.info(RadioServiceLogIds.RADIO_FRW_INF_MODULE_PROPERTY_NULL);
            }
            TraceLog.exitLog();
            presence = isDab ? RadioConstants.ONE_VALUE : RadioConstants.ZERO_VALUE;
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_IS_NULL,
                    "Radio manager instance is NULL");
        }
        return presence;
    }

    /**
     * @brief  Method used for getting FM2 presence.
     * @return int: Returns FM2 presence.
     */
    public int getFm2Presence() {
        TraceLog.entryLog();
        int fm2Presence = RadioConstants.DEFAULT_VALUE;
        if (mRadioManager != null) {
            RadioManager.ModuleProperties moduleProperties = RadioManager.getInstance().getProperties();
            if (moduleProperties != null) {
                List<RadioManager.TunerProperties> prop = moduleProperties.getTunerProperties();
                //As per CACAQ-7747, we have to filter the tuner properties list for checking FM2 presence
                for (int i = RadioConstants.ONE_VALUE; i < prop.size(); i++) {
                    RadioManager.TunerProperties properties = prop.get(i);
                    if (properties.getBand() == RadioStandard.BAND_FM && properties.getType()
                            == RadioCommon.TUNER_TYPE_SUB) {
                        fm2Presence = RadioConstants.ONE_VALUE;
                        break;
                    }
                }
            } else {
                mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "moduleProperties is null for FM2 presence");
                mLogUtility.info(RadioServiceLogIds.RADIO_FRW_INF_MODULE_PROPERTY_NULL);
            }
            TraceLog.log(Log.INFO, TAG, "Proxi FM2 presence: " + fm2Presence);
            mLogUtility.info(RadioServiceLogIds.RADIO_FRW_INF_FM2_PRESENCE, fm2Presence);
            TraceLog.exitLog();
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_IS_NULL,
                    "Radio manager instance is NULL");
        }
        return fm2Presence;
    }


}
