/**
 * @file      IpcRadioServiceManager.java
 * @brief     Class for communicating with the IPC service manager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.REMOTE_EXCEPTION;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.ArrayMap;
import android.util.Log;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.MetaDataInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.MetaDataRadioAndDlsData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Objects;



/**
 * @brief This will connect to IPC service for passing audio information.
 */
public class IpcRadioServiceManager {

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility;
    /**
     * Member variable for keeping the instance of IpcRadioServiceManager.
     */
    private static IpcRadioServiceManager sIpcRadioServiceManager;

    /**
     * Variable to store object of IpcManagerService.
     */
    private IpcManager mIpcManager;

    /**
     * Variable to store object of StationInfo.
     */
    private StationInfo mStationInfo;

    /**
     * Variable to store object of MetaInfo.
     */
    private MetaInfo mMetaInfo;

    /**
     * Variable to store current vehicle model.
     */
    private String mVehicleModel = Constants.VehicleModelString.UNKNOWN;

    /**
     * Variable to store currently highlighted Preset Count.
     */
    private int mPresetCount = RadioConstants.ZERO_VALUE;

    /**
     * Variable to store the status of linking to different source.
     */
    private boolean mLinkToDiffSource = false;

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    private IipcManagerTelematicRequestInterface mIpcServiceCallback = null;

    /**
     * Member variable to hold the instance on IipcMangerServiceListener.
     */
    private IipcMangerServiceListener.Stub mIpcMangerServiceListener = new IipcMangerServiceListener.Stub() {

        /**
         * @brief method to notify status.
         * @param kind : Kind Constant
         * @param value : Telematic data.
         */
        @Override
        public void notifyStatus(int kind, int value) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "notifyStatus : kind : " + kind
                    + " value : " + value);
            sLogUtility.warn(RadioServiceLogIds.RADIO_SERVICE_NOTIFY_STATUS_IPC_RADIO_SRV_MNG,
                    new Integer[]{kind, value});
            updateNotifyAudioStatus(kind, value);
            TraceLog.exitLog();
        }

        /**
         * @brief Interface to notify data.
         * @param telematicSettingRequest : Telematic data
         */
        @Override
        public void notifyAllStatus(TelematicSettingRequest telematicSettingRequest) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant.
         * @param value : Telematic data.
         * @param requestResult : Request result.
         */
        @Override
        public void notifyStatusWithRequestRes(int kind, int value, int requestResult) throws RemoteException {
            TraceLog.entryLog();
            sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_STATUS_WITH_REQUEST_RES_KIND,
                    new Integer[]{kind, value, requestResult});
            if (requestResult == IpcManagerConstants.IpcRequestResult.SUCCESS) {
                updateNotifyAudioStatus(kind, value);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Member variable for the instance of IPC service connection.
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * @brief This method is called when the the IPC service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            if (service != null) {
                Iipcmanagerserviceinterface ipcService = Iipcmanagerserviceinterface.Stub.asInterface(service);
                try {
                    mIpcServiceCallback = ipcService.getBinderForTelematicRequest();
                    mIpcServiceCallback.subscribe(mIpcMangerServiceListener);
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog(REMOTE_EXCEPTION, remoteException);
                    sLogUtility.warn(RadioServiceLogIds
                                    .RADIO_SERVICE_ON_SERVICE_CONNECTED_IPC_SRV_DISCONNECTED_EXCEPTION,
                            "Service interface not found");
                }
            }
            TraceLog.log(Log.INFO, RadioConstants.TAG, "IPC service connected");
            sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_ON_SERVICE_CONNECTED_IPC_RADIO_SRV_MNG);
            IpcManager.setBinder(service);
            mIpcManager = IpcManager.getInstance();
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the IPC service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, RadioConstants.TAG, "IPC service disconnected");
            sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_ON_SERVICE_DISCONNECTED_IPC_RADIO_SRV_MNG);
            try {
                if (mIpcServiceCallback != null) {
                    mIpcServiceCallback.unsubscribe(mIpcMangerServiceListener);
                    mIpcServiceCallback = null;
                } else {
                    sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mIpcServiceCallback");
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
                sLogUtility.warn(RadioServiceLogIds
                                .RADIO_SERVICE_ON_SERVICE_DISCONNECTED_IPC_SRV_DISCONNECTED_EXCEPTION,
                        "Service interface not found.");
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief This is the default constructor for IpcRadioServiceManager.
     */
    private IpcRadioServiceManager() {
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method is called to get the IpcRadioServiceManager instance.
     * @return IpcRadioServiceManager : returns the IpcRadioServiceManager instance.
     */
    public static synchronized IpcRadioServiceManager getInstance() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "getInstance");
        sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        if (sIpcRadioServiceManager == null) {
            synchronized (IpcRadioServiceManager.class) {
                if (sIpcRadioServiceManager == null) {
                    sIpcRadioServiceManager = new IpcRadioServiceManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "IpcRadioServiceManager instance is not null");
        }
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_GET_INSTANCE_IPC_RADIO_SRV_MNG);
        TraceLog.exitLog();
        return sIpcRadioServiceManager;
    }

    /**
     * @brief Method to notify ipc manager when audio repetition value changes.
     * @param kind : Kind Constant
     * @param value : Telematic data.
     */
    private void updateNotifyAudioStatus(int kind, int value) {
        if (kind == RadioConstants.IpcInterfaceKind.AUDIO_REPETITION && isVehicleModelBevDucatoPromaster()) {
            if (value == Constants.IpcAudioRepetition.OFF) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "AudioRepetition Value OFF");
                if (mIpcManager != null) {
                    mIpcManager.notifyAudioStatus(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                            null, null, null);
                } else {
                    sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mIpcManager is null");
                }
                RadioCommonInfo.getInstance().setAudioRepetition(RadioConstants.PROXI_ABSENT);
            } else if (value == Constants.IpcAudioRepetition.ON) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "AudioRepetition Value PRESENT");
                RadioCommonInfo.getInstance().setAudioRepetition(RadioConstants.PROXI_PRESENT);
                notifyAudioStatustoIpc();
            } else {
                sLogUtility.warn(RadioServiceLogIds.RADIO_SERVICE_NOTIFY_STATUS_INVALID_VALUE_IPC_RADIO_SRV_MNG);
            }
        } else {
            sLogUtility.warn(RadioServiceLogIds.RADIO_SERVICE_NOTIFY_STATUS_INVALID_KIND_IPC_RADIO_SRV_MNG, kind);
        }
    }

    /**
     * @brief Method to bind IpcManagerService.
     * @param context : passing the radio service context.
     */
    public void registerIpcService(Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "registerIpcService method entry");
        Intent intentIpcService = new Intent(RadioConstants.IPC_SERVICE_PACKAGE_NAME);
        intentIpcService.setClassName(RadioConstants.IPC_SERVICE_PACKAGE_NAME, RadioConstants.IPC_SERVICE_CLASS_NAME);

        if (context.bindService(intentIpcService, mServiceConnection, Context.BIND_AUTO_CREATE)) {
            sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_SERVICE_BINDING_SUCCESS);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "IpcManagerService service binding success");

        } else {
            sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_SERVICE_BINDING_FAILED);
            sLogUtility.error(RadioServiceLogIds.RADIO_SRV_ERROR_LOG, "IpcManagerService service binding failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to receive station info for ipc update.
     * @param stationInfo : Selected station info.
     * @param newStationUsedStatus : status is false if using old StationInfo.
     */
    public void notifyStationInfoStatus(StationInfo stationInfo, boolean newStationUsedStatus) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_IPC_STATION_INFO_STATUS);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "newStationUsedStatus : " + newStationUsedStatus);
        if (stationInfo != null) {
            if (stationInfo.isServiceLink()
                    && (stationInfo.getBandMode() != RadioCommonInfo.getInstance().getSourceType())) {
                mLinkToDiffSource = true;
            } else {
                mLinkToDiffSource = false;
            }
            sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_LINK_TO_DIFF_SOURCE, mLinkToDiffSource);
            if (!RadioCommonInfo.getInstance().getSeekProgress()
                    && !RadioCommonInfo.getInstance().getFastSeekProgress()
                    && stationInfo.getBandMode() == RadioCommonInfo.getInstance().getSourceType()) {
                if ((stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB
                        || stationInfo.getBandMode() == RadioConstants.Band.BAND_AM
                        || stationInfo.getBandMode() == RadioConstants.Band.BAND_FM)
                        && (!newStationUsedStatus || !checkStationInfo(stationInfo))) {
                    mStationInfo = stationInfo;
                    notifyAudioStatustoIpc();
                }
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "StationInfoStatus Seek Progress Ongoing");
                sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_STATION_INFO_SEEK_PROGRESS);
            }
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to receive metadata info for ipc update.
     */
    public void notifyMetaInfoStatus(MetaInfo metaInfo) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_IPC_META_INFO_STATUS);
        if (!RadioCommonInfo.getInstance().getSeekProgress()
                && !RadioCommonInfo.getInstance().getFastSeekProgress() && metaInfo != null) {
            if ((metaInfo.getStationInfo().getBandMode() == RadioConstants.Band.BAND_DAB)
                    || ((metaInfo.getStationInfo().getBandMode() == RadioConstants.Band.BAND_AM
                    || metaInfo.getStationInfo().getBandMode() == RadioConstants.Band.BAND_FM)
                    && !checkMetaInfo(metaInfo))) {
                if (!mLinkToDiffSource) {
                    mMetaInfo = metaInfo;
                } else {
                    sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_METAINFO_NOT_UPDATED);
                }
                int clusterDisplayType = RadioCommonInfo.getInstance().getClusterDisplayType();
                if (!RadioCommonInfo.getInstance().getVehicleModelString()
                        .equals(Constants.VehicleModelString.TORO_MCA)
                        && !(RadioCommonInfo.getInstance().isRenegadeMca()
                        && clusterDisplayType == RadioConstants.ClusterDisplayType.TFT_COLOR_DISPLAY)
                        && !RadioCommonInfo.getInstance().is363Or376WithTftDisplay()) {
                    notifyAudioStatustoIpc();
                } else {
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "MetaInfoStatus TORO MCA");
                }
            }
        } else {
            sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "MetaInfoStatus Seek Progress Ongoing");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to notify AudioStatus to IPC.
     * @param infoCode : info code for notify metadata information.
     * @param firstRowText : first row text.
     * @param secondRowText : second row text.
     * @param thirdRowText : third row text.
     */
    private void notifyAudioStatus(int infoCode, String firstRowText, String secondRowText,
                                   String thirdRowText) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_INFO_CODE, infoCode);
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_FIRST_ROW_TEXT, firstRowText);
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_SECOND_ROW_TEXT, secondRowText);
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_THIRD_ROW_TEXT, thirdRowText);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "notifyAudioStatus IPC INFO: infoCode:"
                + infoCode + " firstRowText : " + firstRowText + " secondRowText : "
                + secondRowText + " thirdRowText : " + thirdRowText);
        int trafficAnnouncement = RadioConstants.DEFAULT_VALUE;
        ArrayMap<Integer, Integer> settingsList = SettingsValueConstants.getInstance().getSettings();
        if (settingsList != null
                && infoCode == IpcManagerConstants.MediaInfoCode.FM) {
            trafficAnnouncement = settingsList.get(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "settingsList is null");
        }
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_TA, trafficAnnouncement);
        if (mVehicleModel.equals(Constants.VehicleModelString.BEV)
                || mVehicleModel.equals(Constants.VehicleModelString.DUCATO)
                || mVehicleModel.equals(Constants.VehicleModelString.TIPO)
                || mVehicleModel.equals(Constants.VehicleModelString.PROMASTER)) {
            if (mStationInfo != null) {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "notifyAudioStatus trafficAnnouncement: "
                        + trafficAnnouncement);
                int trafficAnnouncementStatus;
                if (!mVehicleModel.equals(Constants.VehicleModelString.BEV)
                        && trafficAnnouncement == RadioConstants.ONE_VALUE) {
                    if (mStationInfo.getTp() && RadioCommonInfo.getInstance().getAnnouncementStatus()
                            && RadioCommonInfo.getInstance().getAnnouncementType()
                            == RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC) {
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "Traffic Announcement Active");
                        trafficAnnouncementStatus = RadioConstants.TrafficAnnouncement.ACTIVE;
                    } else {
                        trafficAnnouncementStatus = RadioConstants.TrafficAnnouncement.ENABLED;
                    }
                } else if (!mVehicleModel.equals(Constants.VehicleModelString.BEV)
                        && trafficAnnouncement != RadioConstants.ONE_VALUE) {
                    trafficAnnouncementStatus = RadioConstants.TrafficAnnouncement.DISABLED;
                } else {
                    trafficAnnouncementStatus = RadioConstants.TrafficAnnouncement.NO_INFO;
                }


                notifyTaMetaData(infoCode, firstRowText, secondRowText, thirdRowText,
                        trafficAnnouncementStatus);
                notifyMetaDataInformation(infoCode, firstRowText, secondRowText, thirdRowText,
                        trafficAnnouncementStatus);
            } else {
                sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mStationInfo");
            }
        } else if (!mVehicleModel.equals(Constants.VehicleModelString.UNKNOWN)) {
            if (mVehicleModel.equals(Constants.VehicleModelString.COMPASS)
                    || mVehicleModel.equals(Constants.VehicleModelString.G_CHEROKEE)
                    || mVehicleModel.equals(Constants.VehicleModelString.DUV)) {
                if (mStationInfo != null && mStationInfo.getTp()
                        && RadioCommonInfo.getInstance().getAnnouncementStatus()
                        && RadioCommonInfo.getInstance().getAnnouncementType()
                        == RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC) {
                    //Notify IPC if TA is active notify as unknown source
                    String taText = getStringResource(RadioCommonInfo.getInstance().getContext(),
                            String.valueOf(RadioConstants.SOURCE_RADIO_TA_TEXT));
                    notifyAudioStatusDirectly(IpcManagerConstants.MediaInfoCode.UNKNOWN_SOURCE,
                            taText, null, null);
                    sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_FIRST_ROW_TEXT,
                            taText);
                } else {
                    notifyAudioStatusDirectly(infoCode, firstRowText, secondRowText, thirdRowText);
                }
            } else {
                notifyAudioStatusDirectly(infoCode, firstRowText, secondRowText, thirdRowText);
            }
        } else {
            sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Vehicle model is UNLNOWN");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to notify AudioStatus via IpcManager directly.
     * @param infoCode : info code for notify metadata information.
     * @param firstRowText : first row text.
     * @param secondRowText : second row text.
     * @param thirdRowText : third row text.
     */
    private void notifyAudioStatusDirectly(int infoCode, String firstRowText, String secondRowText,
                                   String thirdRowText) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "notifyAudioStatusDirectly IPC INFO: infoCode:"
                + infoCode);
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_INFO_CODE, infoCode);
        if (mIpcManager != null) {
            if (infoCode == IpcManagerConstants.MediaInfoCode.SEEKING) {
                mIpcManager.notifyAudioStatus(infoCode, null, null, null);
            } else {
                mIpcManager.notifyAudioStatus(infoCode, firstRowText, secondRowText, thirdRowText);
            }
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mIpcManager object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to receive value from radio station changes.
     */
    public void notifyAudioStatustoIpc() {
        TraceLog.entryLog();
        if ((RadioCommonInfo.getInstance().isGen3BaseModel(Constants.getGen3BaseModels()))
                || (RadioCommonInfo.getInstance().isVehicleDT25()
                && (RadioCommonInfo.getInstance().getAudioRepetition() == RadioConstants.PROXI_PRESENT))
                || (RadioCommonInfo.getInstance().getAudioRepetition() == RadioConstants.PROXI_PRESENT)) {
            if (RadioCommonInfo.getInstance().getSystemState() != ESystemState.STANDBY
                    && RadioCommonInfo.getInstance().getSystemState() != ESystemState.IDLE) {
                mVehicleModel = RadioCommonInfo.getInstance().getVehicleModelString();
                TraceLog.log(Log.INFO, RadioConstants.TAG, "notifyAudioStatustoIpc vehicleModelString : "
                        + mVehicleModel);
                int scanProgress = RadioCommonInfo.getInstance().getScanProgress();
                boolean seekProgress = RadioCommonInfo.getInstance().getSeekProgress();
                boolean fastSeekProgress = RadioCommonInfo.getInstance().getFastSeekProgress();
                TraceLog.log(Log.INFO, RadioConstants.TAG, "IPC getScanProgress() : "
                        + scanProgress + " getSeekProgress() : " + seekProgress + " getFastSeekProgress() : "
                        + fastSeekProgress);
                sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_SEEK_PROGRESS,
                        seekProgress);
                sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_FAST_SEEK_PROGRESS,
                        fastSeekProgress);
                sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_AUDIO_STATUS_IPC_SCAN_PROGRESS,
                        scanProgress);
                if (seekProgress || fastSeekProgress
                        || (scanProgress > RadioConstants.CONST_ZERO
                        && scanProgress < RadioConstants.MAX_SCAN_PROGRESS_COUNT)) {
                    notifyAudioStatus(IpcManagerConstants.MediaInfoCode.SEEKING,
                            null, null, null);
                    clearStationInfo();
                    clearMetaInfo();
                } else {
                    if (mStationInfo != null) {
                        switch (mStationInfo.getBandMode()) {
                            case RadioConstants.Band.BAND_AM:
                                amAudioStatusInit(mVehicleModel);
                                break;
                            case RadioConstants.Band.BAND_DAB:
                                dabAudioStatusInit(mVehicleModel);
                                break;
                            case RadioConstants.Band.BAND_FM:
                                fmAudioStatusInit(mVehicleModel);
                                break;
                            default:
                                notifyAudioStatus(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                                        null, null, null);
                                break;
                        }
                    } else {
                        sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo notifyAudioStatustoIpc");
                    }
                }
            } else {
                sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_SYSTEM_STATE_STANDBY);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "SYSTEM STATE STANDBY");
            }
        } else {
            sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_IPC_AUDIO_REPETITION_ABSENT,
                    RadioCommonInfo.getInstance().getAudioRepetition());
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Proxi Audio Repetition absent");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to check station info and meta info is of same station.
     * @return boolean : returns result
     */
    public boolean checkMetaStationInfo() {
        TraceLog.entryLog();
        boolean result = false;
        if (mStationInfo != null && mMetaInfo != null) {
            if (mStationInfo.getBandMode() == RadioConstants.Band.BAND_DAB) {
                int stationPhysicalid =  (int)  mStationInfo.getId().getPhysicalid();
                int metaphysicalid =  (int) mMetaInfo.getStationInfo().getId().getPhysicalid();
                int stationlogicalid =  (int) mStationInfo.getId().getLogicalid();
                int metalogicalid =  (int) mMetaInfo.getStationInfo().getId().getLogicalid();
                sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_CHECK_SAME_STATION,
                        new Integer[]{stationPhysicalid, metaphysicalid, stationlogicalid, metalogicalid});
                if (mStationInfo.getId().getPhysicalid() == mMetaInfo.getStationInfo().getId().getPhysicalid()
                        && mStationInfo.getId().getLogicalid() == mMetaInfo.getStationInfo().getId().getLogicalid()) {
                    result = true;
                }
            } else {
                String stationFrequency = String.valueOf(mMetaInfo.getStationInfo().getFrequency());
                String metaFrequency = String.valueOf(mStationInfo.getFrequency());
                sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_CHECK_SAME_STATION_FM,
                        stationFrequency + RadioConstants.STRING_SPACE + metaFrequency);
                if (Objects.hash(stationFrequency)
                        == Objects.hash(metaFrequency)) {
                    result = true;
                }
            }
        }
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_CHECK_META_STATION_INFO, result);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "Result : " + result);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method to check the received StationInfo with playing StationInfo.
     * @param stationInfo : Selected station info.
     * @return boolean : returns result
     */
    public boolean checkStationInfo(StationInfo stationInfo) {
        TraceLog.entryLog();
        boolean result = false;
        if (mStationInfo != null && stationInfo != null) {
            sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_CHECK_STATION_INFO_ENTRY);
            String vehicleModel = RadioCommonInfo.getInstance().getVehicleModelString();
            boolean isNafta;
            if (RadioCommonInfo.getInstance().getMarketArea() == RadioConstants.MarketType.MARKET_TYPE_NAFTA
                    && (vehicleModel.equals(Constants.VehicleModelString.DT)
                    || vehicleModel.equals(Constants.VehicleModelString.HDCC)
                    || vehicleModel.equals(Constants.VehicleModelString.RU))) {
                isNafta = true;
            } else {
                isNafta = false;
            }
            if (stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB) {
                long newPhysicalId = stationInfo.getId().getPhysicalid();
                long oldPhysicalId = mStationInfo.getId().getPhysicalid();
                long newlogicalId = stationInfo.getId().getLogicalid();
                long oldlogicalId = mStationInfo.getId().getLogicalid();
                if (Objects.hash(oldPhysicalId, oldlogicalId)
                        == Objects.hash(newPhysicalId, newlogicalId)) {
                    result = true;
                }
            } else {
                int clusterDisplayType = RadioCommonInfo.getInstance().getClusterDisplayType();
                if (!RadioCommonInfo.getInstance().getVehicleModelString()
                        .equals(Constants.VehicleModelString.TORO_MCA)
                        && !(RadioCommonInfo.getInstance().isRenegadeMca()
                        && clusterDisplayType == RadioConstants.ClusterDisplayType.TFT_COLOR_DISPLAY)
                        && !RadioCommonInfo.getInstance().is363Or376WithTftDisplay()) {
                    String newStationName = stationInfo.getStationName();
                    String newStationfrequency = String.valueOf(stationInfo.getFrequency());
                    String oldStationName = mStationInfo.getStationName();
                    String oldStationfrequency = String.valueOf(mStationInfo.getFrequency());
                    if (isNafta) {
                        String newGenre = String.valueOf(stationInfo.getGenreName());
                        String oldGenre = String.valueOf(mStationInfo.getGenreName());
                        if (Objects.hash(oldStationName, oldStationfrequency, oldGenre)
                                == Objects.hash(newStationName, newStationfrequency, newGenre)) {
                            result = true;
                        }
                    } else {
                        if (Objects.hash(oldStationName, oldStationfrequency)
                                == Objects.hash(newStationName, newStationfrequency)) {
                            result = true;
                        }
                    }

                } else {
                    String newStationFrequency = String.valueOf(stationInfo.getFrequency());
                    String oldStationFrequency = String.valueOf(mStationInfo.getFrequency());
                    if (isNafta) {
                        String newGenre = String.valueOf(stationInfo.getGenreName());
                        String oldGenre = String.valueOf(mStationInfo.getGenreName());
                        if (Objects.hash(oldStationFrequency, oldGenre)
                                == Objects.hash(newStationFrequency, newGenre)) {
                            result = true;
                        }
                    } else {
                        if (Objects.hash(oldStationFrequency)
                                == Objects.hash(newStationFrequency)) {
                            result = true;
                        }
                    }

                }

            }
        }
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_CHECK_STATION_INFO, result);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "Result : " + result);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method to check the received MetaInfo with playing MetaInfo.
     * @param metaInfo : metadata info.
     * @return boolean : returns result
     */
    public boolean checkMetaInfo(MetaInfo metaInfo) {
        TraceLog.entryLog();
        boolean result = false;
        String vehicleModel = RadioCommonInfo.getInstance().getVehicleModelString();
        boolean isNafta;
        if (RadioCommonInfo.getInstance().getMarketArea() == RadioConstants.MarketType.MARKET_TYPE_NAFTA
                && (vehicleModel.equals(Constants.VehicleModelString.DT)
                || vehicleModel.equals(Constants.VehicleModelString.HDCC)
                || vehicleModel.equals(Constants.VehicleModelString.RU))) {
            isNafta = true;
        } else {
            isNafta = false;
        }
        if (mMetaInfo != null && metaInfo != null && checkMetaStationInfo()) {
            StationInfo stationInfo = mMetaInfo.getStationInfo();
            if (stationInfo != null && stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB
                    && mStationInfo != null) {
                DabComponentInfo oldDabComponentInfo = mStationInfo.getDabComponentInfo();
                DabServiceInfo oldDabServiceInfo = mStationInfo.getDabServiceInfo();
                String oldServiceLabel = oldDabServiceInfo.getLabel();
                String oldComponentLabel = oldDabComponentInfo.getLabel();
                String oldComponentShortLabel = oldDabComponentInfo.getShortLabel();

                DabComponentInfo newDabComponentInfo = stationInfo.getDabComponentInfo();
                DabServiceInfo newDabServiceInfo = stationInfo.getDabServiceInfo();
                String newServiceLabel = newDabServiceInfo.getLabel();
                String newComponentLabel = newDabComponentInfo.getLabel();
                String newComponentShortLabel = newDabComponentInfo.getShortLabel();
                if (Objects.hash(oldServiceLabel, oldComponentLabel, oldComponentShortLabel)
                        == Objects.hash(newServiceLabel, newComponentLabel, newComponentShortLabel)) {
                    result = true;
                }


            } else {
                if (RadioCommonInfo.getInstance().isRenegadeMca()
                    || RadioCommonInfo.getInstance().is363Or376WithTftDisplay()) {
                    String newStationName = metaInfo.getProgramName();
                    String newStationfrequency = String.valueOf(metaInfo.getStationInfo().getFrequency());
                    String oldStationName = mMetaInfo.getProgramName();
                    String oldStationfrequency = String.valueOf(mMetaInfo.getStationInfo().getFrequency());
                    if (isNafta) {
                        String newGenreName = String.valueOf(metaInfo.getStationInfo().getGenreName());
                        String oldGenreName = String.valueOf(mMetaInfo.getStationInfo().getGenreName());
                        if (Objects.hash(oldStationName, oldStationfrequency, oldGenreName)
                                == Objects.hash(newStationName, newStationfrequency, newGenreName)) {
                            result = true;
                        }
                    } else {
                        if (Objects.hash(oldStationName, oldStationfrequency)
                                == Objects.hash(newStationName, newStationfrequency)) {
                            result = true;
                        }
                    }

                } else {
                    String newStationName = metaInfo.getProgramName();
                    String newStationfrequency = String.valueOf(metaInfo.getStationInfo().getFrequency());
                    String newArtistName = metaInfo.getArtist();
                    String newTitleName = metaInfo.getTitle();
                    String newRadioText = metaInfo.getRadioText();
                    String oldStationName = mMetaInfo.getProgramName();
                    String oldStationfrequency = String.valueOf(mMetaInfo.getStationInfo().getFrequency());
                    String oldArtistName = mMetaInfo.getArtist();
                    String oldTitleName = mMetaInfo.getTitle();
                    String oldRadioText = mMetaInfo.getRadioText();
                    if (isNafta) {
                        String newGenreName = String.valueOf(metaInfo.getStationInfo().getGenreName());
                        String oldGenreName = String.valueOf(mMetaInfo.getStationInfo().getGenreName());
                        if (Objects.hash(oldStationName, oldStationfrequency, oldArtistName, oldTitleName,
                                oldRadioText, oldGenreName)
                                == Objects.hash(newStationName, newStationfrequency, newArtistName,
                                newTitleName, newRadioText, newGenreName)) {
                            result = true;
                        }
                    } else {
                        if (Objects.hash(oldStationName, oldStationfrequency, oldArtistName,
                                oldTitleName, oldRadioText)
                                == Objects.hash(newStationName, newStationfrequency, newArtistName,
                                newTitleName, newRadioText)) {
                            result = true;
                        }
                    }
                }
            }
        }
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_CHECK_META_INFO, result);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "Result : " + result);
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method to initialise AM AudioStatus variables.
     * @param vehicleModel : vehicle model info.
     */
    public void amAudioStatusInit(String vehicleModel) {
        TraceLog.entryLog();
        if (mStationInfo != null) {
            int infoCode = IpcManagerConstants.MediaInfoCode.AM;
            String frequency = String.valueOf(mStationInfo.getFrequency());
            String firstRowText = null;
            String metadataAm = getStringResource(RadioCommonInfo.getInstance().getContext(),
                    String.valueOf(RadioConstants.SOURCE_RADIO_AM_SHORT_NAME))
                    .concat(RadioConstants.STRING_SPACE);
            switch (vehicleModel) {
                case Constants.VehicleModelString.TORO :
                case Constants.VehicleModelString.STRADA :
                case Constants.VehicleModelString.RENEGADE :
                case Constants.VehicleModelString.TORO_MCA :
                case Constants.VehicleModelString.BEV :
                case Constants.VehicleModelString.BUV :
                case Constants.VehicleModelString.FASTBACK :
                    firstRowText = frequency;
                    break;
                case Constants.VehicleModelString.DUCATO :
                case Constants.VehicleModelString.TIPO :
                case Constants.VehicleModelString.PROMASTER :
                    firstRowText = frequency;
                    break;
                case Constants.VehicleModelString.G_CHEROKEE :
                case Constants.VehicleModelString.COMPASS :
                case Constants.VehicleModelString.DUV:
                case Constants.VehicleModelString.DT:
                case Constants.VehicleModelString.HDCC:
                case Constants.VehicleModelString.DS:
                case Constants.VehicleModelString.RU:
                    firstRowText = metadataAm.concat(frequency);
                    break;
                default :
                    sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Vehicle Model Invalid");
            }
            if (firstRowText != null) {
                notifyAudioStatus(infoCode, firstRowText, null, null);
            } else {
                sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "firstRowText is null");
            }
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to initialise Fm AudioStatus variables.
     * @param vehicleModel : vehicle model info.
     */
    public void fmAudioStatusInit(String vehicleModel) {
        TraceLog.entryLog();
        if (mStationInfo != null) {
            int infoCode = IpcManagerConstants.MediaInfoCode.FM;
            String frequency = String.valueOf((double) mStationInfo
                    .getFrequency() / RadioConstants.FM_FREQUENCY_DIVISION);
            int clusterDisplayType = RadioCommonInfo.getInstance().getClusterDisplayType();
            sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_CLUSTER_TYPE, clusterDisplayType);
            if ((vehicleModel.equals(Constants.VehicleModelString.TORO_MCA))
                    || (RadioCommonInfo.getInstance().isRenegadeMca()
                    && clusterDisplayType == RadioConstants.ClusterDisplayType.TFT_COLOR_DISPLAY)
                    || (RadioCommonInfo.getInstance().is363Or376WithTftDisplay())) {
                notifyAudioStatus(infoCode, frequency, null, null);
            } else if (mMetaInfo != null && checkMetaStationInfo()) {
                String stationName = null;
                String programName = mMetaInfo.getProgramName();

                if (programName != null && !programName.isEmpty()) {
                    stationName = String.valueOf(programName);
                }
                String genreName = mMetaInfo.getStationInfo().getGenreName() == null ? null
                        : getStringResource(RadioCommonInfo.getInstance().getContext(),
                        String.valueOf(mMetaInfo.getStationInfo().getGenreName()));
                String metadataFm = getStringResource(RadioCommonInfo.getInstance().getContext(),
                        String.valueOf(RadioConstants.SOURCE_RADIO_FM_SHORT_NAME))
                        .concat(RadioConstants.STRING_SPACE);
                String firstRowText;
                String secondRowText;
                String thirdRowText;
                switch (vehicleModel) {
                    case Constants.VehicleModelString.TORO:
                    case Constants.VehicleModelString.STRADA:
                    case Constants.VehicleModelString.RENEGADE:
                    case Constants.VehicleModelString.BEV:
                        if (!RadioCommonInfo.getInstance().isRenegadeMca()) {
                            firstRowText = stationName;
                            secondRowText = frequency;
                            notifyAudioStatus(infoCode, firstRowText, secondRowText, null);
                        }
                        break;
                    case Constants.VehicleModelString.TIPO:
                    case Constants.VehicleModelString.DUCATO:
                    case Constants.VehicleModelString.PROMASTER:
                        firstRowText = stationName;
                        secondRowText = frequency;
                        notifyAudioStatus(infoCode, firstRowText, secondRowText, null);
                        break;
                    case Constants.VehicleModelString.G_CHEROKEE:
                    case Constants.VehicleModelString.COMPASS:
                    case Constants.VehicleModelString.DUV:
                    case Constants.VehicleModelString.DT:
                    case Constants.VehicleModelString.HDCC:
                    case Constants.VehicleModelString.DS:
                    case Constants.VehicleModelString.RU:
                        int marketArea = RadioCommonInfo.getInstance().getMarketArea();
                        if (marketArea == RadioConstants.MarketType.MARKET_TYPE_NAFTA) {
                            firstRowText = metadataFm.concat(frequency);
                            secondRowText = genreName;
                            thirdRowText = stationName;
                            notifyAudioStatus(infoCode, firstRowText, secondRowText, thirdRowText);
                        } else {
                            //if station name is null return frequency concat string
                            firstRowText = getStationName(stationName, frequency, metadataFm);
                            Pair<String, Boolean> artistName = getArtistName();
                            if (artistName != null) {
                                secondRowText = artistName.first;
                            } else if (mMetaInfo != null) {
                                secondRowText = mMetaInfo.getRadioText();
                            } else {
                                secondRowText = null;
                            }
                            thirdRowText = getSongName();
                            if (mLinkToDiffSource) {
                                notifyAudioStatus(infoCode, firstRowText, null, null);
                            } else {
                                notifyAudioStatus(infoCode, firstRowText, secondRowText, thirdRowText);
                            }
                        }
                        break;
                    case Constants.VehicleModelString.BUV:
                    case Constants.VehicleModelString.FASTBACK:
                        if (clusterDisplayType != RadioConstants.ClusterDisplayType.TFT_COLOR_DISPLAY) {
                            if (stationName == null) {
                                firstRowText = frequency;
                                secondRowText = null;
                            } else {
                                firstRowText = stationName;
                                secondRowText = frequency;
                            }
                            notifyAudioStatus(infoCode, firstRowText, secondRowText, null);
                        } else {
                            notifyAudioStatus(infoCode, frequency, null, null);
                        }
                        break;
                    default:
                        sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Invalid Vehicle Model");
                }

                if (RadioCommonInfo.getInstance().isRenegadeMca()
                        && clusterDisplayType != RadioConstants.ClusterDisplayType.TFT_COLOR_DISPLAY) {
                    sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_RENEGADE_MCA_CLUSTER_TYPE_NOT_TFT);
                    if (stationName == null) {
                        firstRowText = frequency;
                        secondRowText = null;
                    } else {
                        firstRowText = stationName;
                        secondRowText = frequency;
                    }
                    notifyAudioStatus(infoCode, firstRowText, secondRowText, null);
                }
            } else {
                sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "fmAudioStatusInit mMetaInfo");
            }

        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "fmAudioStatusInit mStationInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : method to find the string from hmi.common.resource
     * @param context : Context
     * @param stringName : string resource name
     * @return : String -string value
     */
    public static String getStringResource(Context context, String stringName) {
        TraceLog.entryLog();
        String resourceString = "";
        if (stringName != null) {
            int resourceId = context.getResources()
                    .getIdentifier(stringName, RadioConstants.RESOURSE_TYPE_STRING,
                            RadioConstants.RESOURSE_PACKAGE_NAME);
            if (resourceId != 0) {
                resourceString = context.getString(resourceId);
            }
        }
        TraceLog.exitLog();
        return resourceString;
    }

    /**
     * @brief This method to initialise Fm AudioStatus variables.
     * @param vehicleModel : vehicle model info.
     */
    public void dabAudioStatusInit(String vehicleModel) {
        TraceLog.entryLog();
        if (mStationInfo != null && mMetaInfo != null && checkMetaStationInfo()) {
            int infoCode = IpcManagerConstants.MediaInfoCode.DAB;
            String stationName = getDabStationName();
            String firstRowText;
            String metadataDab = getStringResource(RadioCommonInfo.getInstance().getContext(),
                    String.valueOf(RadioConstants.SOURCE_RADIO_DAB_SHORT_NAME))
                    .concat(RadioConstants.STRING_SPACE);
            switch (vehicleModel) {
                case Constants.VehicleModelString.BEV :
                    firstRowText = stationName;
                    notifyAudioStatus(infoCode, firstRowText, null, null);
                    break;
                case Constants.VehicleModelString.DUCATO :
                case Constants.VehicleModelString.TIPO :
                case Constants.VehicleModelString.PROMASTER :
                    firstRowText = stationName;
                    notifyAudioStatus(infoCode, firstRowText, null, null);
                    break;
                case Constants.VehicleModelString.G_CHEROKEE:
                case Constants.VehicleModelString.COMPASS:
                case Constants.VehicleModelString.DUV:
                case Constants.VehicleModelString.DT:
                case Constants.VehicleModelString.HDCC:
                case Constants.VehicleModelString.DS:
                case Constants.VehicleModelString.RU:
                    if (stationName != null) {
                        firstRowText = metadataDab.concat(stationName);
                    } else {
                        firstRowText = null;
                    }
                    if (mLinkToDiffSource) {
                        notifyAudioStatus(infoCode, firstRowText, null, null);
                    } else {
                        Pair<String, Boolean> artistNamePair = getArtistName();
                        String artistName = null;
                        String songName;
                        if (artistNamePair != null) {
                            artistName = artistNamePair.first;
                            if (artistNamePair.second) {
                                songName = RadioConstants.EMPTY_STRING;
                            } else {
                                songName = getSongName();
                            }
                        } else {
                            artistName = mMetaInfo.getRadioText();
                            songName = getSongName();
                        }
                        notifyAudioStatus(infoCode, firstRowText, artistName, songName);
                    }
                    break;
                default :
                    sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Invalid Vehicle Model");
            }
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo or metaInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to return station name for DAB.
     * @return String : returns station name for DAB.
     */
    private String getDabStationName() {
        TraceLog.entryLog();
        String stationName = null;
        if (mStationInfo != null) {
            DabComponentInfo dabComponentInfo = mStationInfo.getDabComponentInfo();
            DabServiceInfo dabServiceInfo = mStationInfo.getDabServiceInfo();
            if (dabServiceInfo != null && dabComponentInfo != null) {
                String serviceLabel = dabServiceInfo.getLabel();
                String componentShortLabel = dabComponentInfo.getShortLabel();
                int stationComponentType = dabComponentInfo.getSCIdSType();
                TraceLog.log(Log.INFO, RadioConstants.TAG, "DAB_STATION_TYPE : "
                        + "serviceLabel: " + serviceLabel + "stationComponentType: "
                        + stationComponentType + "ComponentShortLabel: " + componentShortLabel);
                if ((stationComponentType == RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARY)
                        && (serviceLabel != null) && (!serviceLabel.isEmpty())) {
                    stationName = serviceLabel;
                } else {
                    if (stationComponentType == RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_SECONDARY_1
                            || stationComponentType == RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_SECONDARY_2
                            || stationComponentType == RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_SECONDARY_3
                            || stationComponentType == RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_SECONDARY_4
                            || stationComponentType
                            == RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY) {
                        if (serviceLabel != null && !serviceLabel.isEmpty() && componentShortLabel != null
                                && !componentShortLabel.isEmpty()) {
                            stationName = serviceLabel + RadioConstants.HYPHEN_STRING_SPACE + componentShortLabel;
                        } else {
                            if (serviceLabel != null && !serviceLabel.isEmpty()) {
                                stationName = serviceLabel;
                            }
                        }
                    }
                }
            }
        }
        TraceLog.exitLog();
        return stationName;
    }

    /**
     * @brief This method to return station name. If null return frequency.
     * @param stationName : station name string.
     * @param frequency : frequency string.
     * @param metadataFm : concat fm string.
     * @return String : returns station name
     */
    private String getStationName(String stationName, String frequency, String metadataFm) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (stationName != null && stationName != RadioConstants.STRING_NULL) ? metadataFm.concat(stationName)
                : metadataFm.concat(frequency);
    }

    /**
     * @brief This method to get song name through Metadata Info.
     * @return String : returns song name
     */
    private String getSongName() {
        TraceLog.entryLog();
        String songName = null;
        if (mMetaInfo != null) {
            if (mMetaInfo.getTitle() != null) {
                songName = mMetaInfo.getTitle();
            } else if (mMetaInfo.getComposition() != null) {
                songName = mMetaInfo.getComposition();
            } else if (mMetaInfo.getMovement() != null) {
                songName = mMetaInfo.getMovement();
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "mMetaInfo is not valid");
            }
            TraceLog.log(Log.INFO, RadioConstants.TAG, "songName : " + songName);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mMetaInfo");
        }
        TraceLog.exitLog();
        return songName;
    }

    /**
     * @brief This method to get artist name through Metadata Info.
     * @return String : returns artist name
     */
    private Pair<String, Boolean> getArtistName() {
        TraceLog.entryLog();
        Pair<String, Boolean> namePair = null;
        if (mMetaInfo != null) {
            if (mMetaInfo.getArtist() != null) {
                namePair = new Pair<>(mMetaInfo.getArtist(), false);
            } else if (mMetaInfo.getComposer() != null) {
                namePair = new Pair<>(mMetaInfo.getComposer(), false);
            } else if (mMetaInfo.getConductor() != null) {
                namePair = new Pair<>(mMetaInfo.getConductor(), false);
            } else if (mMetaInfo.getComment() != null) {
                namePair = new Pair<>(mMetaInfo.getComment(), true);
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "mMetaInfo object is invalid");
            }
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mMetaInfo");
        }
        TraceLog.exitLog();
        return namePair;
    }

    /**
     * @brief This method to receive value from radio station changes and notify metadata information to IPC.
     * @param infoCode : info code for notify metadata information.
     * @param firstRowText : first row text.
     * @param secondRowText : second row text.
     * @param thirdRowText : third row text.
     * @param trafficAnnouncementStatus : traffic Announcement status.
     */
    public void notifyMetaDataInformation(int infoCode, String firstRowText, String secondRowText,
                                          String thirdRowText, int trafficAnnouncementStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "notifyMetaDataInformation IPC INFO: infoCode:"
                + infoCode + " trafficAnnouncementStatus : " + trafficAnnouncementStatus
                + " mPresetCount : " + mPresetCount);
        MetaDataInformation metaDataInformation = new MetaDataInformation();
        int presetPresence = RadioConstants.ZERO_VALUE;
        if (infoCode != IpcManagerConstants.MediaInfoCode.SEEKING) {
            metaDataInformation.setPresetNumber(mPresetCount);
            presetPresence = mPresetCount == RadioConstants.ZERO_VALUE ? RadioConstants.ZERO_VALUE
                    : RadioConstants.ONE_VALUE;
            metaDataInformation.setPreset(presetPresence);
            ArrayList<MetaDataRadioAndDlsData> radioTextList = getDlsInfoList();
            TraceLog.log(Log.INFO, RadioConstants.TAG, " radioTextList size : "
                    + radioTextList.isEmpty());
            sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_METADATA_INFO_IPC_DLS_STATUS,
                    radioTextList.isEmpty());
            if (!radioTextList.isEmpty()) {
                if (infoCode == IpcManagerConstants.MediaInfoCode.DAB) {
                    metaDataInformation.setDlsList(radioTextList);
                } else {
                    metaDataInformation.setRadioTextList(radioTextList);
                }
            }
            if (mStationInfo != null) {
                PtyInfo ptyInfo = mStationInfo.getPty();
                if (ptyInfo != null) {
                    int ptyCode = ptyInfo.getCode();
                    sLogUtility.info(RadioServiceLogIds.PTY_CODE_IPC, ptyCode);
                    metaDataInformation.setPty(ptyCode);
                } else {
                    sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "ptyInfo");
                }
            } else {
                sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                      "mStationInfo null in notifyMetaDataInformation");
            }
            metaDataInformation.setTrafficAnnouncement(trafficAnnouncementStatus);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "IPC Seeking");
        }
        IpcManager.getInstance().notifyMetaDataInformation(infoCode,
                firstRowText, secondRowText, thirdRowText, metaDataInformation);
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_METADATA_INFO_IPC_TA_STATUS,
                new Integer[]{trafficAnnouncementStatus, mPresetCount, presetPresence});
        TraceLog.exitLog();
    }

    /**
     * @brief This method to notify TA metadata information to IPC.
     * @param infoCode : info code for notify metadata information.
     * @param firstRowText : first row text.
     * @param secondRowText : second row text.
     * @param thirdRowText : third row text.
     * @param trafficAnnouncementStatus : traffic Announcement status.
     */
    public void notifyTaMetaData(int infoCode, String firstRowText, String secondRowText,
                                 String thirdRowText, int trafficAnnouncementStatus) {

        MetaDataInformation metaDataInformation = new MetaDataInformation();

        metaDataInformation.setPresetNumber(mPresetCount);
        int presetPresence = mPresetCount == RadioConstants.ZERO_VALUE ? RadioConstants.ZERO_VALUE
                : RadioConstants.ONE_VALUE;
        metaDataInformation.setPreset(presetPresence);
        ArrayList<MetaDataRadioAndDlsData> radioTextList = getDlsInfoList();
        TraceLog.log(Log.INFO, RadioConstants.TAG, " radioTextList size : "
                + radioTextList.isEmpty());
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_METADATA_INFO_IPC_DLS_STATUS,
                radioTextList.isEmpty());
        if (!radioTextList.isEmpty()) {
            metaDataInformation.setRadioTextList(radioTextList);
        }
        metaDataInformation.setTrafficAnnouncement(trafficAnnouncementStatus);

        IpcManager.getInstance().notifyTrafficAnnouncementMetaData(metaDataInformation);

        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_NOTIFY_TA_METADATA_INFO_IPC_TA_STATUS,
                new Integer[]{infoCode, trafficAnnouncementStatus, mPresetCount, presetPresence});
    }

    /**
     * @brief This method is to get DLS info arraylist of MetaDataRadioAndDlsData.
     * @return ArrayList : returns DLS info arraylist.
     */
    public ArrayList<MetaDataRadioAndDlsData> getDlsInfoList() {
        TraceLog.entryLog();
        ArrayList<MetaDataRadioAndDlsData> radioTextList = new ArrayList<>();
        if (mStationInfo != null && mMetaInfo != null) {
            String artist = (mMetaInfo != null && mMetaInfo.getArtist() != null)
                    ? mMetaInfo.getArtist() : Constants.EMPTY_STRING;
            addDlsInfo(radioTextList, RadioConstants.RadioText.ARTIST, artist);
            String composer = (mMetaInfo != null && mMetaInfo.getComposer() != null)
                    ? mMetaInfo.getComposer() : Constants.EMPTY_STRING;
            addDlsInfo(radioTextList, RadioConstants.RadioText.COMPOSER, composer);
            String coductor = (mMetaInfo != null && mMetaInfo.getConductor() != null)
                    ? mMetaInfo.getConductor() : Constants.EMPTY_STRING;
            addDlsInfo(radioTextList, RadioConstants.RadioText.CONDUCTER, coductor);
            String band = (mMetaInfo != null && mMetaInfo.getBand() != null)
                    ? mMetaInfo.getBand() : Constants.EMPTY_STRING;
            addDlsInfo(radioTextList, RadioConstants.RadioText.BAND, band);
            String comment = (mMetaInfo != null && mMetaInfo.getComment() != null)
                    ? mMetaInfo.getComment() : Constants.EMPTY_STRING;
            addDlsInfo(radioTextList, RadioConstants.RadioText.COMMENT, comment);
            String title = (mMetaInfo != null && mMetaInfo.getTitle() != null)
                    ? mMetaInfo.getTitle() : Constants.EMPTY_STRING;
            addDlsInfo(radioTextList, RadioConstants.RadioText.TITLE, title);
            String composition = (mMetaInfo != null && mMetaInfo.getComposition() != null)
                    ? mMetaInfo.getComposition() : Constants.EMPTY_STRING;
            addDlsInfo(radioTextList, RadioConstants.RadioText.COMPOSITION, composition);
            String movement = (mMetaInfo != null && mMetaInfo.getMovement() != null)
                    ? mMetaInfo.getMovement() : Constants.EMPTY_STRING;
            addDlsInfo(radioTextList, RadioConstants.RadioText.MOVEMENT, movement);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mStationInfo or mMetaInfo");
        }
        TraceLog.exitLog();
        return radioTextList;
    }

    /**
     * @brief This method is to add dls info in MetaDataRadioAndDlsData array list.
     * @param radioTextList : Array list of dls MetaData.
     * @param dlsType : DLS type.
     * @param dlsText : DLS text.
     */
    public void addDlsInfo(ArrayList<MetaDataRadioAndDlsData> radioTextList, int dlsType, String dlsText) {
        TraceLog.entryLog();
        if (dlsText != null && !dlsText.isEmpty() && !dlsText.equalsIgnoreCase(RadioConstants.STRING_NULL)) {
            MetaDataRadioAndDlsData dlsData = new MetaDataRadioAndDlsData();
            dlsData.setRadioOrDlsType(dlsType);
            dlsData.setRadioOrDlsText(dlsText);
            radioTextList.add(dlsData);
            TraceLog.log(Log.INFO, RadioConstants.TAG, " dlsType : "
                    + dlsType + " dlsText : " + dlsText);
            sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_ADD_DLS_INFO,
                    dlsData.getRadioOrDlsText());
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "dlsText is null or empty, type :" + dlsType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to clear station info when source is changed.
     */
    public void clearStationInfo() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_CLEAR_STATION_INFO);
        mStationInfo = null;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to clear meta info when source is changed.
     */
    public void clearMetaInfo() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_CLEAR_META_INFO);
        mMetaInfo = null;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to clear station info when source is changed.
     * @param presetCount : Preset count.
     */
    public void setPresetCount(int presetCount) {
        TraceLog.entryLog();
        //Increment preset count by 1 digit as preset count is from 0 to 29
        presetCount++;
        if (mPresetCount != presetCount) {
            mPresetCount = presetCount;
            if (mVehicleModel.equals(Constants.VehicleModelString.BEV)
                    || mVehicleModel.equals(Constants.VehicleModelString.DUCATO)
                    || mVehicleModel.equals(Constants.VehicleModelString.TIPO)
                    || mVehicleModel.equals(Constants.VehicleModelString.PROMASTER)) {
                notifyAudioStatustoIpc();
            } else {
                sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "Vehicle model is UNLNOWN");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check 500BEV/Ducato/Promaster vehicle model
     * @return boolean : 500BEV/Ducato/Promaster vehicle model status
     */
    public boolean isVehicleModelBevDucatoPromaster() {
        TraceLog.entryLog();
        boolean vehicleModelStatus = false;
        String vehicleModel = RadioCommonInfo.getInstance().getVehicleModelString();
        if (vehicleModel != null) {
            sLogUtility.info(RadioServiceLogIds.IPC_RADIO_SRV_MNGR_VEHICLE_CONFIG_MNGR_VEHICLE_MODEL_500BEV_DUCATO,
                    vehicleModel);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "getVehicleModelBEV/Ducato/Promaster: " + vehicleModel);
            vehicleModelStatus = (vehicleModel.equals(Constants.VehicleModelString.BEV)
                    || vehicleModel.equals(Constants.VehicleModelString.DUCATO)
                    || vehicleModel.equals(Constants.VehicleModelString.PROMASTER));
        }
        TraceLog.exitLog();
        return vehicleModelStatus;
    }
}