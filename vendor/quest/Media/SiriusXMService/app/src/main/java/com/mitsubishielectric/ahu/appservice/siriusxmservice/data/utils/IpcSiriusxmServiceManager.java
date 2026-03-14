/**
 * @file      IpcSiriusxmServiceManager.java
 * @brief     Class for communicating with the IPC service manager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhijith
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.MetaDataInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Optional;

/**
 * @brief This will connect to IPC service for passing audio information.
 */
public class IpcSiriusxmServiceManager {

    /**
     * Constant for logging Remote exception
     */
    private static final String REMOTE_EXCEPTION = "Remote Exception";

    /**
     * Member variable for keeping the instance of IpcSiriusxmServiceManager.
     */
    private static IpcSiriusxmServiceManager sIpcSiriusxmServiceManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of IpcManagerService.
     */
    private IpcManager mIpcManager;

    /**
     * Variable to store object of MetadataInfo.
     */
    private MetadataInfo mMetadataInfo;

    /**
     * Variable to store object of ChannelInfo.
     */
    private ChannelInfo mChannelInfo;

    /**
     * Member variable for keeping the instance of Context
     */
    private Context mContext;

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    private IipcManagerTelematicRequestInterface mIpcServiceCallback = null;

    /**
     * Variable to store currently highlighted Preset Count.
     */
    private int mPresetIndex = SiriusxmConstants.ZERO_VALUE;

    /**
     * Member variable to hold the instance on IipcMangerServiceListener.
     */
    private IipcMangerServiceListener mIpcMangerServiceListener = new IipcMangerServiceListener.Stub() {

        /**
         * @brief Method to notify status.
         * @param kind : Kind Constant
         * @param value : Telematic data.
         */
        @Override
        public void notifyStatus(int kind, int value) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifyStatus : kind : " + kind
                    + " value : " + value);
            mLogUtility.info(SiriusServiceLogIds.NOTIFY_STATUS_IPC_SXM_SRV_MNG,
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
            mLogUtility.info(SiriusServiceLogIds.SXM_IPC_NOTIFY_STATUS_WITH_REQUEST_RES_KIND, kind);
            mLogUtility.info(SiriusServiceLogIds.SXM_IPC_NOTIFY_STATUS_WITH_REQUEST_RES_VALUE, value);
            mLogUtility.info(SiriusServiceLogIds.SXM_IPC_NOTIFY_STATUS_WITH_REQUEST_RES_REQUEST_RESULT, requestResult);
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
         * @param name : Component name.
         * @param service : Binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "IPC service connected");
            mLogUtility.info(SiriusServiceLogIds.SXM_SERVICE_ON_SERVICE_CONNECTED_IPC_SXM_SRV_MNG);
            IpcManager.setBinder(service);
            mIpcManager = IpcManager.getInstance();
            if (service != null) {
                Iipcmanagerserviceinterface ipcService = Iipcmanagerserviceinterface.Stub.asInterface(service);
                try {
                    mIpcServiceCallback = ipcService.getBinderForTelematicRequest();
                    mIpcServiceCallback.subscribe(mIpcMangerServiceListener);
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog(REMOTE_EXCEPTION, remoteException);
                    mLogUtility.warn(SiriusServiceLogIds
                                    .SXM_ON_SERVICE_CONNECTED_IPC_SRV_DISCONNECTED_EXCEPTION,
                            "Service interface not found");
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the IPC service is disconnected.
         * @param name : Component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "IPC service disconnected");
            mLogUtility.info(SiriusServiceLogIds.SXM_SERVICE_ON_SERVICE_DISCONNECTED_IPC_SXM_SRV_MNG);
            try {
                if (null != mIpcServiceCallback) {
                    mIpcServiceCallback.unsubscribe(mIpcMangerServiceListener);
                    mIpcServiceCallback = null;
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "mIpcServiceCallback is null");
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
                mLogUtility.warn(SiriusServiceLogIds
                                .SXM_ON_SERVICE_DISCONNECTED_IPC_SRV_DISCONNECTED_EXCEPTION,
                        "Service interface not found.");
            }
        }
    };

    /**
     * @brief This is the default constructor for IpcSiriusxmServiceManager.
     */
    private IpcSiriusxmServiceManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method is called to get the IpcSiriusxmServiceManager instance.
     * @return IpcSiriusxmServiceManager : Returns the IpcSiriusxmServiceManager instance.
     */
    public static synchronized IpcSiriusxmServiceManager getInstance() {
        TraceLog.entryLog();
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        if (sIpcSiriusxmServiceManager == null) {
            synchronized (IpcSiriusxmServiceManager.class) {
                if (sIpcSiriusxmServiceManager == null) {
                    sIpcSiriusxmServiceManager = new IpcSiriusxmServiceManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "IpcSiriusxmServiceManager instance is not null");
        }
        logUtility.info(SiriusServiceLogIds.SXM_SERVICE_GET_INSTANCE_IPC_SXM_SRV_MNG);
        TraceLog.exitLog();
        return sIpcSiriusxmServiceManager;
    }

    /**
     * @brief Method to notify ipc manager when audio repetition value changes.
     * @param kind : Kind Constant
     * @param value : Telematic data.
     */
    private void updateNotifyAudioStatus(int kind, int value) {
        if ((kind == IpcManagerConstants.Kind.AUDIO_REPETITION) && (isVehicleModelPromaster() || isVehicleDT25())) {
            if (value == Constants.IpcAudioRepetition.OFF) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "AudioRepetition Value OFF");
                mLogUtility.info(SiriusServiceLogIds.IPC_SXM_NOTIFY_STATUS_AUDIO_REPETITION_OFF);
                notifyAudioStatus(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO, null,
                        null, null);
                SiriusxmCommonInfo.getInstance().setAudioRepetition(SiriusxmConstants.AudioRepetition.ABSENT);
            } else if (value == Constants.IpcAudioRepetition.ON) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "AudioRepetition Value PRESENT");
                mLogUtility.info(SiriusServiceLogIds.IPC_SXM_NOTIFY_STATUS_AUDIO_REPETITION_ON);
                SiriusxmCommonInfo.getInstance().setAudioRepetition(SiriusxmConstants.AudioRepetition.PRESENT);
                notifyAudioInfoToIpc();
            } else {
                mLogUtility.warn(SiriusServiceLogIds.NOTIFY_STATUS_INVALID_VALUE_IPC_SXM_SRV_MNG);
            }
        } else {
            mLogUtility.info(SiriusServiceLogIds.NOTIFY_STATUS_INVALID_KIND_IPC_SXM_SRV_MNG, kind);
        }
    }

    /**
     * @brief Method to bind IpcManagerService.
     * @param context : Passing the siriusxm service context.
     */
    public void registerIpcService(Context context) {
        TraceLog.entryLog();
        mContext = context;

        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        Intent intentIpcService = new Intent(SiriusxmConstants.IPC_SERVICE_PACKAGE_NAME);
        intentIpcService.setClassName(SiriusxmConstants.IPC_SERVICE_PACKAGE_NAME,
                SiriusxmConstants.IPC_SERVICE_CLASS_NAME);

        if (context.bindService(intentIpcService, mServiceConnection, Context.BIND_AUTO_CREATE)) {
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MNGR_SERVICE_BINDING_SUCCESS);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "IpcManagerService service binding success");
        } else {
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MNGR_SERVICE_BINDING_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to receive channel info for ipc update.
     * @param channelInfo : Selected channel info.
     */
    public void notifyChannelInfoStatus(ChannelInfo channelInfo) {
        mChannelInfo = channelInfo;
        mMetadataInfo = null;
        // CACSS-3683, CACSS-2161
        int audioRepetitionProxy = SiriusxmCommonInfo.getInstance().getAudioRepetition();
        mLogUtility.info(SiriusServiceLogIds.IPC_AUDIO_REPETITION_PROXY,
                audioRepetitionProxy + "channelInfo:" + channelInfo);
        if (SiriusxmCommonInfo.getInstance().getIsVehicleModelAvailable()) {
            if (isVehicleModelPromaster()) {
                mLogUtility.info(SiriusServiceLogIds.IPC_SYSTEM_IDLE, isSystemStateNotIdle());
                if (isSystemStateNotIdle()
                        && audioRepetitionProxy == SiriusxmConstants.AudioRepetition.PRESENT) {
                    String firstRow = getChannelInfo();
                    notifyMetaDataInformation(firstRow);
                } else {
                    // AudioRepetition not present. System state idle
                    mLogUtility.info(SiriusServiceLogIds.SXM_IPC_SRV_AUDIO_REPETITION_NOT_PRESENT,
                            "notifyChannelInfo");
                }
            } else if (!isVehicleDT25()
                    || (isVehicleDT25() && audioRepetitionProxy == SiriusxmConstants.AudioRepetition.PRESENT)) {
                populateAudioStatus(SiriusxmConstants.IpcAudioStatusType.CHANNEL);
                mLogUtility.info(SiriusServiceLogIds.IPC_SXM_VEHICLE_MODEL,
                        "isVehicleDT25_populateAudioStatus" + isVehicleDT25());
            } else {
                mLogUtility.info(SiriusServiceLogIds.IPC_SXM_VEHICLE_MODEL_NOT_SUPPORTED, "notifyChannelInfoStatus()");
            }
        } else {
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_VEHICLE_MODEL_NOT_SUPPORTED, "notifyChannelInfoStatus()");
        }
    }

    /**
     * @brief This method to receive channel info for ipc update error case.
     */
    public void notifyChannelInfoErrorStatus() {
        String sxm = getStringResource(mContext, hmi.common.resources.R.string.cluster_sxm_text);
        notifyMetaDataInformation(sxm);
        mLogUtility.info(SiriusServiceLogIds.IPC_AUDIO_REPETITION_PROXY, "notifyChannelInfoErrorStatus");
    }

    /**
     * @brief This method to check if the vehicle model is DT(MY25)
     * @return boolean : return true if vehicle model is DT25.
     */
    public boolean isVehicleDT25() {
        boolean isDt = false;
        if ((SiriusxmCommonInfo.getInstance().getVehicleModelString()
                .equals(SiriusxmConstants.VehicleModelYearText.DT))
                && (SiriusxmCommonInfo.getInstance().getVehicleModelYear()
                >= SiriusxmConstants.VehicleModelYear.DTMY25)) {
            isDt = true;
        }
        mLogUtility.info(SiriusServiceLogIds.IPC_SXM_VEHICLE_MODEL, "isVehicleDT25()" + isDt);
        return isDt;
    }

    /**
     * @brief This method to receive metadata info for ipc update.
     * @param metaInfo : Selected channel metadata info.
     */
    public void notifyMetadataInfoStatus(MetadataInfo metaInfo) {
        mMetadataInfo = metaInfo;
        // CACSS-3683, CACSS-2161
        int audioRepetitionProxy = SiriusxmCommonInfo.getInstance().getAudioRepetition();
        mLogUtility.info(SiriusServiceLogIds.IPC_AUDIO_REPETITION_PROXY,
                audioRepetitionProxy + "metadataInfo: " + mMetadataInfo);
        if (SiriusxmCommonInfo.getInstance().getIsVehicleModelAvailable()) {
            if (!isVehicleModelPromaster() || !isVehicleDT25()) {
                mLogUtility.info(SiriusServiceLogIds.IPC_AUDIO_REPETITION_PROXY,
                        "audioRepetitionProxy :" + audioRepetitionProxy);
                if (isSystemStateNotIdle()
                        && audioRepetitionProxy == SiriusxmConstants.AudioRepetition.PRESENT) {
                    populateAudioStatus(SiriusxmConstants.IpcAudioStatusType.METADATA);
                } else {
                    mLogUtility.info(SiriusServiceLogIds.SXM_IPC_SRV_AUDIO_REPETITION_NOT_PRESENT,
                            "notifyMetadataInfoStatus");
                }
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "No metadata for Promaster");
            }
        } else {
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_VEHICLE_MODEL_NOT_SUPPORTED, "notifyMetadataInfoStatus()");
        }
    }

    /**
     * @brief Method to show 'SEEKING' text in cluster device on fast forward/rewind/seek operation.
     */
    public void notifySeekStatus() {
        TraceLog.entryLog();
        // CACSS-3683, CACSS-2161
        int audioRepetitionProxy = SiriusxmCommonInfo.getInstance().getAudioRepetition();
        mLogUtility.info(SiriusServiceLogIds.IPC_AUDIO_REPETITION_PROXY, "notifySeekStatus()" + audioRepetitionProxy);
        if (SiriusxmCommonInfo.getInstance().getIsVehicleModelAvailable()) {
            if (isVehicleModelPromaster() || isVehicleDT25()) {
                mLogUtility.info(SiriusServiceLogIds.IPC_SYSTEM_IDLE, isSystemStateNotIdle());
                if (isSystemStateNotIdle()
                        && audioRepetitionProxy == SiriusxmConstants.AudioRepetition.PRESENT) {
                    notifyAudioStatus(SiriusxmConstants.IpcAudioStatusType.SEEK, null, null, null);
                } else {
                    // AudioRepetition not present. System state idle
                    mLogUtility.info(SiriusServiceLogIds.SXM_IPC_SRV_AUDIO_REPETITION_NOT_PRESENT,
                            "notifySeekStatus");
                }
            }
        } else {
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_VEHICLE_MODEL_NOT_SUPPORTED, "notifySeekStatus()");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to receive value from siriusxm channel changes.
     * @param type : Type of audio status. (Seek/metadata change/channelinfo change).
     */
    private void populateAudioStatus(int type) {
        TraceLog.entryLog();
        int channelType = SiriusxmConstants.ZERO_VALUE;
        String var2 = SxmConstants.EMPTY_STRING;
        String var3 = SxmConstants.EMPTY_STRING;
        String var4 = SxmConstants.EMPTY_STRING;
        String channelName = SxmConstants.EMPTY_STRING;
        // For channel info change/metadata change.
        if (mChannelInfo != null) {
            channelName = mChannelInfo.getDisplayChannelName();
            long channelNumber = mChannelInfo.getChannelNumber();
            channelType = mChannelInfo.getChannelType();
            String sxm = getStringResource(mContext,
                    hmi.common.resources.R.string.cluster_sxm_text);
            var2 = sxm + SxmConstants.BLANK_SPACE + SxmConstants.IPC_CHANNEL_PREFIX + channelNumber
                    + SxmConstants.IPC_HYPHEN_STRING_SPACE
                    + Optional.ofNullable(channelName)
                    .orElse(SxmConstants.EMPTY_STRING);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "channel Number " + var2);

        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "channelinfo");
        }
        if (TextUtils.isEmpty(var2)) {
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MGR_METADATA_INFO, "emptytext" + var2);
            String sxm = getStringResource(mContext,
                    hmi.common.resources.R.string.cluster_sxm_text);
            var2 = sxm;
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MGR_METADATA_INFO, "sxmtext" + var2);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "channelinfo");
        }
        if (mMetadataInfo != null) {
            String artistName = mMetadataInfo.getArtistName();
            String trackName = mMetadataInfo.getTrackName();
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MGR_METADATA_INFO, artistName + " " + trackName);
            if (channelType == SiriusxmConstants.ChannelType.LIVE) {
                var3 = Optional.ofNullable(artistName).orElse(channelName);
                var4 = Optional.ofNullable(trackName).orElse(SxmConstants.EMPTY_STRING);
            } else if (channelType == SiriusxmConstants.ChannelType.SPORTS) {
                var3 = (Optional.ofNullable(mMetadataInfo.getGameVisitorScore())
                        .orElse(SxmConstants.EMPTY_STRING) + SxmConstants.IPC_HYPHEN_STRING_SPACE
                        + Optional.ofNullable(mMetadataInfo.getGameHomeScore())
                        .orElse(SxmConstants.EMPTY_STRING));
                var4 = Optional.ofNullable(mMetadataInfo.getGameTime())
                        .orElse(SxmConstants.EMPTY_STRING);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Channel type unknown");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "metadataInfo");
        }
        notifyAudioStatus(type, var2, var3, var4);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call notifyAudioStatus API.
     * @param type : Type of audio status(Seek/metadata change/channel change).
     * @param var2 : Channel info.
     * @param var3 : Metadata info artist name/visitor score.
     * @param var4 : Metadata info track name/home score.
     */
    private void notifyAudioStatus(int type, String var2, String var3, String var4) {
        if (mIpcManager != null) {
            if (type == SiriusxmConstants.IpcAudioStatusType.SEEK) {
                // For fast forward/rewind/seek
                mIpcManager.notifyAudioStatus(IpcManagerConstants.MediaInfoCode.SEEKING, var2, var3, var4);
                mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MNGR_IPC_SEEK_INFO_CODE,
                        IpcManagerConstants.MediaInfoCode.SEEKING);
            } else if (type == SiriusxmConstants.IpcAudioStatusType.CLEAR_AUDIO) {
                mIpcManager.notifyAudioStatus(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO, var2, var3, var4);
                mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MNGR_IPC_CLEAR_AUDIO_INFO_CODE,
                        IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO);
            } else {
                mIpcManager.notifyAudioStatus(IpcManagerConstants.MediaInfoCode.SAT, var2, var3, var4);
                mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MNGR_IPC_VALUES_INFO_CODE,
                        IpcManagerConstants.MediaInfoCode.SAT);
            }
            mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MNGR_IPC_VALUES,
                    "var2[" + var2 + "],var3[" + var3 + "],var4[" + var4 + "]");
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "IPC INFO: infoCode:"
                    + type + " var2:" + var2 + " var3:" + var3 + " var4:" + var4);
        }
    }

    /**
     * @brief  Method to get string resource.
     * @param  context : instance of application context.
     * @param  resourceValue : value of string resource.
     * @return String: string resource from resource manager class.
     */
    @NonNull
    public static String getStringResource(Context context, int resourceValue) {
        TraceLog.entryLog();
        String stringResource = "";
        if (context != null) {
            try {
                stringResource = context.getResources().getString(resourceValue);
            } catch (NoSuchFieldError noSuchFieldError) {
                TraceLog.exceptionLog("NO_SUCH_FIELD_ERROR", noSuchFieldError);
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "CONTEXT_STATUS_NULL");
        }
        TraceLog.exitLog();
        return stringResource;
    }

    /**
     * @brief Method to notify audio to IPC manager.
     */
    public void notifyAudioInfoToIpc() {
        TraceLog.entryLog();
        notifySeekStatus();
        if (mChannelInfo != null) {
            notifyChannelInfoStatus(mChannelInfo);
        }
        if (mMetadataInfo != null) {
            notifyMetadataInfoStatus(mMetadataInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check if vehicle model is Promaster (637).
     * @return boolean : Returns true if vehicle model is Promaster.
     */
    private boolean isVehicleModelPromaster() {
        boolean isPromaster = false;
        if (SiriusxmCommonInfo.getInstance().getVehicleModelString()
                .equals(Constants.VehicleModelString.PROMASTER)) {
            isPromaster = true;
        }
        return isPromaster;
    }

    /**
     * @brief  Method to check if system state is idle or full operational.
     * @return boolean : Returns false if system state is idle; otherwise returns true.
     */
    private boolean isSystemStateNotIdle() {
        boolean isSystemStateNotIdle = false;
        if (SiriusxmCommonInfo.getInstance().getSystemState() != ESystemState.STANDBY
                && SiriusxmCommonInfo.getInstance().getSystemState() != ESystemState.IDLE) {
            isSystemStateNotIdle = true;
        }
        return isSystemStateNotIdle;
    }

    /**
     * @brief Method to notify metadata information to IPC.
     * @param firstRowText : First row value.
     */
    private void notifyMetaDataInformation(String firstRowText) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "notifyMetaDataInformation mPresetIndex : "
                + mPresetIndex);
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_SET_PRESET_INDEX,
                "notifyMetaDataInformation:" + mPresetIndex);
        MetaDataInformation metaDataInformation = new MetaDataInformation();
        int presetPresence;
        metaDataInformation.setPresetNumber(mPresetIndex);
        presetPresence = mPresetIndex == SiriusxmConstants.ZERO_VALUE ? SiriusxmConstants.ZERO_VALUE
                : SiriusxmConstants.ONE_VALUE;
        metaDataInformation.setPreset(presetPresence);
        metaDataInformation.setDlsList(null);
        metaDataInformation.setPty(SiriusxmConstants.ZERO_VALUE);
        mIpcManager.notifyMetaDataInformation(IpcManagerConstants.MediaInfoCode.SAT,
                firstRowText, null, null, metaDataInformation);
        mLogUtility.info(SiriusServiceLogIds.IPC_SXM_SRV_MNGR_NOTIFY_METADATA_INFO,
                new Integer[]{mPresetIndex, presetPresence});
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is to get station details to pass as first row to IPCManager.
     * @return String : Station name.
     */
    private String getChannelInfo() {
        String channelName;
        String firstRow = null;
        if (mChannelInfo != null) {
            channelName = mChannelInfo.getDisplayChannelName();
            long channelNumber = mChannelInfo.getChannelNumber();
            firstRow = SxmConstants.IPC_CHANNEL_PREFIX + channelNumber
                    + SxmConstants.IPC_HYPHEN_STRING_SPACE
                    + Optional.ofNullable(channelName)
                    .orElse(SxmConstants.EMPTY_STRING);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "channel Number " + firstRow);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "channelinfo");
        }
        return firstRow;
    }

    /**
     * @brief This method is to set preset index.
     * @param presetIndex : Preset index.
     */
    public void setPresetIndex(int presetIndex) {
        TraceLog.entryLog();
        //Increment preset index by 1 digit as preset index is from 0 to 29
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_SET_PRESET_INDEX, "setPresetIndex:" + presetIndex);
        presetIndex++;
        if (mPresetIndex != presetIndex) {
            mPresetIndex = presetIndex;
            mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_SET_PRESET_INDEX, mPresetIndex);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to set current station preset index.
     * @param presetIndex : Preset index.
     */
    public void setCurrentStationPresetIndex(int presetIndex) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_SET_PRESET_INDEX,
                "setCurrentStationPresetIndex:" + presetIndex);
        mPresetIndex = presetIndex;
        TraceLog.exitLog();
    }
}
