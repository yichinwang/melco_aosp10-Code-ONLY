/**
 * @file       MediaConfigManager.java
 * @brief      MediaConfigManager class interacts with VehicleConfigManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Syamlal
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.MetaDataInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Media Ipc manager is common interface for interacting with Ipc service
 */
public class MediaIpcSrvManager {

    /**
     * Member variable for keeping total time in seconds
     */
    private static final int TIME_IN_SECONDS = 60;
    /**
     * Member variable for keeping maximum current time minutes
     */
    private static final int MAX_CURRENT_TIME_MIN = 254;
    /**
     * Member variable for keeping maximum percentage
     */
    private static final int MAX_PERCENTAGE = 100;

    /**
     * Singleton instance of MediaIpcSrvManager
     */
    private static MediaIpcSrvManager sInstance;

    /**
     * Member variable for storing context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of IpcManager.
     */
    private IpcManager mIpcManager;

    /**
     * Variable to represents the seek status.
     */
    private int mSeekStatus = Constants.SeekStatus.SEEK_STOP;

    /**
     * Member variable for keeping the singleton instance of MediaConfigManager
     */
    private MediaConfigManager mMediaConfigManager = MediaConfigManager.getInstance();

    /**
     * Variable to store object of IMediaIpcServiceListener.
     */
    private IMediaIpcServiceListener mMediaIpcServiceListener;

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    private IipcManagerTelematicRequestInterface mIipcManagerTelematicRequestInterface = null;

    /**
     * Variable to store value of VehicleSetupAudioRepetition.
     */
    private int mVehicleSetupAudioRepetition = Constants.INVALID_VALUE;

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
            TraceLog.log(Log.INFO, TAG, "IPC service connected");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_MGR_CONNECTD);
            IpcManager.setBinder(service);
            mIpcManager = IpcManager.getInstance();
            if (mMediaIpcServiceListener != null) {
                mMediaIpcServiceListener.notifyServiceConnected();
            }
            bindTelematicRequest(service);
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the IPC service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "IPC service disconnected");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_MGR_DISCONNECTD);
            unSubscribeTelematicListener();
            unBindService();
            mIpcManager = null;
            TraceLog.exitLog();
        }

        /**
         * @brief Function to unSubscribe telematic listener
         */
        private void unSubscribeTelematicListener() {
            TraceLog.entryLog();
            try {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_UN_SUB_TELEMATIC_LISTENER);
                if (mIipcManagerTelematicRequestInterface != null) {
                    mIipcManagerTelematicRequestInterface.unsubscribe(mIpcMangerServiceListener);
                    mIipcManagerTelematicRequestInterface = null;
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("unSubscribeTelematicListener service interface not found", e);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_IPC_SRV_DISCONNECTED_EXCEPTION,
                        "mIipcManagerTelematicRequestInterface service interface not found");
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable to hold the instance on IipcMangerServiceListener.
     */
    private IipcMangerServiceListener.Stub mIpcMangerServiceListener = new IipcMangerServiceListener.Stub() {

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : Telematic data.
         * @throws RemoteException : Handles remote exception
         */
        @Override
        public void notifyStatus(int kind, int value) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "notify status kind--->" + kind + "value-->" + value);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_MGR_NOTIFY_STATUS, new Integer[]{kind, value});
            updateNotifyAudioStatus(kind, value);
            TraceLog.exitLog();
        }

        /**
         * @brief Interface to notify data.
         * @param telematicSettingRequest : Telematic data
         * @throws RemoteException : Handles remote exception
         */
        @Override
        public void notifyAllStatus(TelematicSettingRequest telematicSettingRequest) throws RemoteException {
            TraceLog.exitLog();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_MGR_NOTIFY_ALL_STATUS);
            TraceLog.log(Log.INFO, TAG, "TelematicSettingRequest notifyAllStatus");
            TraceLog.exitLog();
        }

        /**
         * @brief Interface to notify RequestResponse.
         * @param kind          : request kind
         * @param value         : request value
         * @param requestResult : request result status
         * @throws RemoteException : Handles remote exception
         */
        @Override
        public void notifyStatusWithRequestRes(int kind, int value, int requestResult) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_MGR_NOTIFY_STATUS_WITH_REQUEST_RES,
                    "msg: kind:" + kind + "value:" + value + "requestResult:" + requestResult);
            TraceLog.log(Log.INFO, TAG, "TelematicSettingRequest notifyStatusWithRequestRes");
            if (requestResult == IpcManagerConstants.IpcRequestResult.SUCCESS) {
                updateNotifyAudioStatus(kind, value);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief MediaIpcSrvManager constructor
     */
    private MediaIpcSrvManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of MediaIpcSrvManager with parameter
     * @return MediaIpcSrvManager : MediaIpcSrvManager instance
     */
    public static synchronized MediaIpcSrvManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new MediaIpcSrvManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Class initialisation logic will be handled here.
     * @param context : application context
     * @param mediaIpcServiceListener : IPC service callback listener
     */
    public void init(Context context, IMediaIpcServiceListener mediaIpcServiceListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "IpcManagerService service init");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_INIT);
        mMediaIpcServiceListener = mediaIpcServiceListener;
        mContext = context;
        if (mIpcManager == null) {
            bindService();
        } else {
            if (mMediaIpcServiceListener != null) {
                mMediaIpcServiceListener.notifyServiceConnected();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify audio status to IPC service when track change/seeking
     * @param infoCode : Info code
     * @param sourceName : Source name
     * @param artistName : Artist name
     * @param trackName : Track name
     */
    public void notifyAudioStatus(int infoCode, String sourceName, String artistName, String trackName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "seekStatus: " + mSeekStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_MGR_SEEK_STATUS_NOTIFY_AUDIO_1, mSeekStatus);
        if (mMediaConfigManager != null) {
            if ((mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())
                    && mSeekStatus == Constants.SeekStatus.SEEK_STOP)
                    || infoCode == IpcManagerConstants.MediaInfoCode.SEEKING
                    || !mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                int audioRepetitionProxy = mMediaConfigManager.getVehicleConfiguration().getAudioRepetition();
                TraceLog.log(Log.INFO, TAG, "notifyAudioStatus AR_PROXI_3 : " + audioRepetitionProxy
                        + " Vehicle_AR_3 : " + mVehicleSetupAudioRepetition);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS_3_AUDIO_REPETITION_VALUES,
                        new Integer[]{audioRepetitionProxy, mVehicleSetupAudioRepetition});
                boolean isGen3Model = mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels());
                boolean isGen5Model = mMediaConfigManager.validateVehicleModel(Constants.getGen5BaseModels());
                int modelYear = mMediaConfigManager.getVehicleConfiguration().getModelYear();
                if (audioRepetitionProxy == Constants.AudioRepetition.PRESENT || isGen3Model) {
                    if (mIpcManager != null) {
                        if (((isGen3Model || !mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels()))
                                && modelYear < Constants.MY25_MODEL_YEAR)
                                || (isGen5Model && modelYear >= Constants.MY25_MODEL_YEAR
                                && audioRepetitionProxy == Constants.AudioRepetition.PRESENT)) {
                            mIpcManager.notifyAudioStatus(infoCode, sourceName, artistName, trackName);
                            TraceLog.log(Log.INFO, TAG, "notifyAudioStatus infoCode : " + infoCode);
                            TraceLog.log(Log.INFO, TAG, "UTF_Text1 : " + sourceName);
                            TraceLog.log(Log.INFO, TAG, "UTF_Text2 : " + artistName);
                            TraceLog.log(Log.INFO, TAG, "UTF_Text3 : " + trackName);
                            TraceLog.log(Log.INFO, TAG, "Model_Year : " + modelYear);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_INFO_CODE,
                                    infoCode);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_UTF_TEXT1,
                                    sourceName);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_UTF_TEXT2,
                                    artistName);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_UTF_TEXT3,
                                    trackName);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_MODEL_YEAR,
                                    modelYear);
                        } else if (mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())
                                && mVehicleSetupAudioRepetition == Constants.IpcAudioRepetition.ON) {
                            MetaDataInformation metaDataInformation = new MetaDataInformation();
                            metaDataInformation.setTotalDurMin(0);
                            metaDataInformation.setTotalDurMin(0);
                            metaDataInformation.setTotalDurSec(0);
                            metaDataInformation.setCurrentTimeMin(0);
                            metaDataInformation.setCurrentTimeSec(0);
                            metaDataInformation.setProgressBarPerc(0);
                            mIpcManager.notifyCurrentTimeMetaData(metaDataInformation);
                            mIpcManager.notifyMetaDataInformation(infoCode, sourceName, artistName,
                                    trackName, metaDataInformation);
                            TraceLog.log(Log.INFO, TAG, "notifyMetaDataInformation info_Code_3 : "
                                    + infoCode + " UTF_Text1 :" + null + " UTF_Text2 :" + null
                                    + " UTF_Text3 : " + null + " metaDataInformation : " + metaDataInformation);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS3_INFO_CODE,
                                    infoCode);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS3_UTF_TEXT1,
                                    sourceName);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS3_UTF_TEXT2,
                                    artistName);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS3_UTF_TEXT3,
                                    trackName);
                        } else {
                            TraceLog.log(Log.WARN, TAG, "invalid model Not handled");
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "notifyAudioStatus mIpcManager_3 is null");
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Audio_Repetition_PROXI Flag is ABSENT");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "notifyAudioStatus invalid condition");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "notifyAudioStatus_3 mMediaConfigManager is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mMediaConfigManager_3 is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify audio status to IPC service when track change/seeking
     * @param infoCode : Info code
     * @param trackName : Track name
     */
    public void notifyAudioStatus(int infoCode, String trackName) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "seekStatus: " + mSeekStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_MGR_SEEK_STATUS_NOTIFY_AUDIO_2, mSeekStatus);
        if (mMediaConfigManager != null) {
            if ((mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())
                    && mSeekStatus == Constants.SeekStatus.SEEK_STOP)
                    || !mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                int audioRepetitionProxy = mMediaConfigManager.getVehicleConfiguration().getAudioRepetition();
                TraceLog.log(Log.INFO, TAG, "notifyAudioStatus AR_PROXI_2 : " + audioRepetitionProxy
                        + " Vehicle_AR_2 : " + mVehicleSetupAudioRepetition);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS_2_AUDIO_REPETITION_VALUES,
                        new Integer[]{audioRepetitionProxy, mVehicleSetupAudioRepetition});
                boolean isGen3Model = mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels());
                boolean isGen5Model = mMediaConfigManager.validateVehicleModel(Constants.getGen5BaseModels());
                int modelYear = mMediaConfigManager.getVehicleConfiguration().getModelYear();
                if (audioRepetitionProxy == Constants.AudioRepetition.PRESENT || isGen3Model) {
                    if (!isGen3Model && !mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels())
                            && (trackName == null || trackName.isEmpty())) {
                        notifyClearAudio();
                    }
                    if (mIpcManager != null) {
                        if (((isGen3Model || !mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels()))
                                && modelYear < Constants.MY25_MODEL_YEAR)
                                || (isGen5Model && modelYear >= Constants.MY25_MODEL_YEAR
                                && audioRepetitionProxy == Constants.AudioRepetition.PRESENT)) {
                            mIpcManager.notifyAudioStatus(infoCode, trackName,
                                    null, null);
                            TraceLog.log(Log.INFO, TAG, "infoCode : " + infoCode);
                            TraceLog.log(Log.INFO, TAG, "UTF_Text1 : " + trackName);
                            TraceLog.log(Log.INFO, TAG, "UTF_Text2 : null");
                            TraceLog.log(Log.INFO, TAG, "UTF_Text3 : null");
                            TraceLog.log(Log.INFO, TAG, "Model_Year : " + modelYear);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_INFO_CODE,
                                    infoCode);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_UTF_TEXT1,
                                    trackName);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_MODEL_YEAR,
                                    modelYear);
                        } else if (mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())
                                && mVehicleSetupAudioRepetition == Constants.IpcAudioRepetition.ON) {
                            MetaDataInformation metaDataInformation = new MetaDataInformation();
                            metaDataInformation.setTotalDurMin(0);
                            metaDataInformation.setTotalDurMin(0);
                            metaDataInformation.setTotalDurSec(0);
                            metaDataInformation.setCurrentTimeMin(0);
                            metaDataInformation.setCurrentTimeSec(0);
                            metaDataInformation.setProgressBarPerc(0);
                            mIpcManager.notifyCurrentTimeMetaData(metaDataInformation);
                            mIpcManager.notifyMetaDataInformation(infoCode, trackName, null,
                                    null, metaDataInformation);
                            TraceLog.log(Log.INFO, TAG, "notifyMetaDataInformation info_Code_2 : "
                                    + infoCode + " UTF_Text1 :" + null + " UTF_Text2 :" + null
                                    + " UTF_Text3 : " + null + " metaDataInformation : " + metaDataInformation);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS2_INFO_CODE,
                                    infoCode);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS2_UTF_TEXT1,
                                    trackName);
                        } else {
                            TraceLog.log(Log.WARN, TAG, "invalid model Not handled");
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "notifyAudioStatus mIpcManager_2 is null");
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "notifyAudioStatus Audio_Repetition_PROXI Flag is ABSENT");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "notifyAudioStatus invalid condition");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "notifyAudioStatus_2 mMediaConfigManager is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mMediaConfigManager_2 is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify audio status to IPC service when source changes
     * @param infoCode : Info code
     */
    public void notifyAudioStatus(int infoCode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "seekStatus: " + mSeekStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_MGR_SEEK_STATUS_NOTIFY_AUDIO_3, mSeekStatus);
        if (mMediaConfigManager != null) {
            if ((mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())
                    && mSeekStatus == Constants.SeekStatus.SEEK_STOP)
                    || !mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                //Notify clear audio before AUX source change notification
                int audioRepetitionProxy = mMediaConfigManager.getVehicleConfiguration().getAudioRepetition();
                TraceLog.log(Log.INFO, TAG, "notifyAudioStatus AR_PROXI : " + audioRepetitionProxy
                        + " Vehicle_AR : " + mVehicleSetupAudioRepetition);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS_AUDIO_REPETITION_VALUES,
                        new Integer[]{audioRepetitionProxy, mVehicleSetupAudioRepetition});
                boolean isGen3Model = mMediaConfigManager.validateVehicleModel(Constants.getGen3BaseModels());
                boolean isGen5Model = mMediaConfigManager.validateVehicleModel(Constants.getGen5BaseModels());
                int modelYear = mMediaConfigManager.getVehicleConfiguration().getModelYear();
                if (audioRepetitionProxy == Constants.AudioRepetition.PRESENT || isGen3Model) {
                    if (infoCode == IpcManagerConstants.MediaInfoCode.AUX && !isGen3Model
                            && !mMediaConfigManager.validateVehicleModel(Constants.getGen2BaseModels())) {
                        notifyClearAudio();
                    }
                    if (mIpcManager != null) {
                        if (((isGen3Model || !mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels()))
                                && modelYear < Constants.MY25_MODEL_YEAR)
                                || (isGen5Model && modelYear >= Constants.MY25_MODEL_YEAR
                                && audioRepetitionProxy == Constants.AudioRepetition.PRESENT)) {
                            mIpcManager.notifyAudioStatus(infoCode, null,
                                    null, null);
                            TraceLog.log(Log.INFO, TAG, "notifyAudioStatus info_Code : " + infoCode);
                            TraceLog.log(Log.INFO, TAG, "UTF_Text1 : null");
                            TraceLog.log(Log.INFO, TAG, "UTF_Text2 : null");
                            TraceLog.log(Log.INFO, TAG, "UTF_Text3 : null");
                            TraceLog.log(Log.INFO, TAG, "Model_Year : " + modelYear);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS1_INFO_CODE,
                                    infoCode);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_AUDIO_STATUS2_MODEL_YEAR,
                                    modelYear);
                        } else if (mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())
                                && mVehicleSetupAudioRepetition == Constants.IpcAudioRepetition.ON) {
                            MetaDataInformation metaDataInformation = new MetaDataInformation();
                            metaDataInformation.setTotalDurMin(0);
                            metaDataInformation.setTotalDurMin(0);
                            metaDataInformation.setTotalDurSec(0);
                            metaDataInformation.setCurrentTimeMin(0);
                            metaDataInformation.setCurrentTimeSec(0);
                            metaDataInformation.setProgressBarPerc(0);
                            mIpcManager.notifyCurrentTimeMetaData(metaDataInformation);
                            mIpcManager.notifyMetaDataInformation(infoCode, null, null,
                                    null, metaDataInformation);
                            TraceLog.log(Log.INFO, TAG, "notifyMetaDataInformation info_Code_1 : "
                                    + infoCode + " UTF_Text1_1 :" + null + " UTF_Text2_1 :" + null
                                    + " UTF_Text3_1 : " + null + " metaDataInformation_1 : " + metaDataInformation);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_BEV_AUDIO_STATUS1_INFO_CODE,
                                    infoCode);
                        } else {
                            TraceLog.log(Log.WARN, TAG, "invalid model Not handled");
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "notifyAudioStatus mIpcManager is null");
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "notifyAudioStatus AudioRepetition_PROXI Flag is ABSENT");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "notifyAudioStatus invalid condition");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "notifyAudioStatus mMediaConfigManager is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mMediaConfigManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify current time metadata to IPC service
     * @param totalDuration : totalduration
     * @param currentDuration : currentduration
     */
    public void notifyCurrentTimeMetaData(int totalDuration, int currentDuration) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "seekStatus: " + mSeekStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_MGR_SEEK_STATUS_NOTIFY_CRNT_META, mSeekStatus);
        if (mMediaConfigManager != null && mIpcManager != null
                && mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())
                && mVehicleSetupAudioRepetition == Constants.IpcAudioRepetition.ON) {
            int audioRepetitionProxy = mMediaConfigManager.getVehicleConfiguration().getAudioRepetition();
            TraceLog.log(Log.INFO, TAG, "notifyCurrentTimeMetaData AR_PROXI : " + audioRepetitionProxy
                    + " Vehicle_AR : " + mVehicleSetupAudioRepetition);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_CURRENT_TIME_AUDIO_REPETITION_VALUES,
                    new Integer[]{audioRepetitionProxy, mVehicleSetupAudioRepetition});
            if (audioRepetitionProxy == Constants.AudioRepetition.PRESENT) {
                if (currentDuration > totalDuration) {
                    currentDuration = totalDuration;
                } else if (currentDuration < 0) {
                    currentDuration = 0;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Not handled " + currentDuration);
                }
                int totalDurationSec = totalDuration / Constants.CONVERT_TO_SECOND;
                int totalDurationMin = totalDurationSec / TIME_IN_SECONDS;
                totalDurationSec = totalDurationSec % TIME_IN_SECONDS;

                int currentDurationSec = currentDuration / Constants.CONVERT_TO_SECOND;
                int currentDurationMin = currentDurationSec / TIME_IN_SECONDS;
                currentDurationSec = currentDurationSec % TIME_IN_SECONDS;


                int progressPercentage = MediaUtils.getProgressPercentage(totalDuration, currentDuration);
                if (totalDurationMin > MAX_CURRENT_TIME_MIN) {
                    totalDurationMin = MAX_CURRENT_TIME_MIN;
                }
                if (currentDurationMin > MAX_CURRENT_TIME_MIN) {
                    currentDurationMin = MAX_CURRENT_TIME_MIN;
                }
                if (progressPercentage > MAX_PERCENTAGE) {
                    progressPercentage = MAX_PERCENTAGE;
                }
                MetaDataInformation metaDataInformation = new MetaDataInformation();
                metaDataInformation.setTotalDurMin(totalDurationMin);
                metaDataInformation.setTotalDurSec(totalDurationSec);
                metaDataInformation.setCurrentTimeMin(currentDurationMin);
                metaDataInformation.setCurrentTimeSec(currentDurationSec);
                metaDataInformation.setProgressBarPerc(progressPercentage);
                mIpcManager.notifyCurrentTimeMetaData(metaDataInformation);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_MGR_NOTIFY_CURRENT_TIME_METADATA,
                        new Integer[]{totalDurationSec, currentDurationMin, currentDurationSec, progressPercentage});
                TraceLog.log(Log.INFO, TAG, "totalDurationMin: " + totalDurationMin + "totalDurationSec: "
                        + totalDurationSec + "currentDurationMin: " + currentDurationMin + "currentDurationSec: "
                        + currentDurationSec + "progressPercentage" + progressPercentage);
            } else {
                TraceLog.log(Log.INFO, TAG, "notifyCurrentTimeMetaData AudioRepetition_PROXI Flag is ABSENT");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "notifyCurrentTimeMetaData mMediaConfigManager is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mMediaConfigManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify clear audio
     */
    public void notifyClearAudio() {
        TraceLog.entryLog();
        int audioRepetitionProxy = MediaConfigManager.getInstance()
                .getVehicleConfiguration()
                .getAudioRepetition();

        TraceLog.log(Log.INFO, TAG, "notifyClearAudio Audio_Repetition_PROXI : " + audioRepetitionProxy);
        if (audioRepetitionProxy == Constants.AudioRepetition.PRESENT) {
            if (!mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels()) && mIpcManager != null) {
                mIpcManager.notifyAudioStatus(
                        IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                        null, null, null);
                TraceLog.log(Log.INFO, TAG, "Clear Audio triggered...");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_CLEAR_AUDIO);
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_NOTIFY_CLEAR_AUDIO_NOT_CALLED);
                TraceLog.log(Log.INFO, TAG, "vehicle model is Wl or Mx ");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "notifyClearAudio Audio_Repetition_PROXI Flag is ABSENT");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify ipc manager when audio repetition value changes.
     * @param kind : Kind Constant
     * @param value : Telematic data.
     */
    private void updateNotifyAudioStatus(int kind, int value) {
        TraceLog.entryLog();
        if (kind == IpcManagerConstants.Kind.AUDIO_REPETITION
                && mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())) {
            mVehicleSetupAudioRepetition = value;
            if (value == Constants.IpcAudioRepetition.OFF) {
                notifyClearAudio();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for binding IPC service.
     */
    private void bindService() {
        TraceLog.entryLog();
        Intent intentIpcService = new Intent(IpcManagerConstants.ServiceInfo.PACKAGE_NAME);
        intentIpcService.setClassName(IpcManagerConstants.ServiceInfo.PACKAGE_NAME,
                IpcManagerConstants.ServiceInfo.CLASS_NAME);
        if (mContext.bindService(intentIpcService, mServiceConnection, Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Log.INFO, TAG, "IpcManagerService service binding success");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_BIND_SUCCESS);
        } else {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_BIND_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to bind telematic request
     * @param service : binder service.
     */
    private void bindTelematicRequest(IBinder service) {
        TraceLog.entryLog();
        if (service != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_BIND_TELEMATIC_REQUEST);
            Iipcmanagerserviceinterface iipcmanagerserviceinterface = Iipcmanagerserviceinterface.Stub
                    .asInterface(service);
            try {
                if (iipcmanagerserviceinterface != null) {
                    mIipcManagerTelematicRequestInterface = iipcmanagerserviceinterface.getBinderForTelematicRequest();
                    if (mIipcManagerTelematicRequestInterface != null) {
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_BIND_TELEMATIC_REQUEST_INTERFACE_SUBS);
                        mIipcManagerTelematicRequestInterface.subscribe(mIpcMangerServiceListener);
                        mVehicleSetupAudioRepetition = mIipcManagerTelematicRequestInterface
                                .getStatus(IpcManagerConstants.Kind.AUDIO_REPETITION);
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "iipcmanagerserviceinterface is null");
                    TraceLog.log(Log.INFO, TAG, "iipcmanagerserviceinterface is null");
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("bindTelematicRequest service interface not found", remoteException);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_IPC_SRV_CONNECTED_EXCEPTION,
                        "IBinder service interface not found");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind IPC service.
     */
    private void unBindService() {
        TraceLog.entryLog();
        mContext.unbindService(mServiceConnection);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set seek status
     * @param seekStatus Integer seek status
     */
    public void setSeekStatus(int seekStatus) {
        TraceLog.entryLog();
        mSeekStatus = seekStatus;
        TraceLog.log(Log.INFO, TAG, "setSeekStatus : " + mSeekStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPC_SRV_MGR_SEEK_STATUS, seekStatus);
        if (mSeekStatus == Constants.SeekStatus.SEEK_START) {
            notifyAudioStatus(IpcManagerConstants.MediaInfoCode.SEEKING,
                    null, null, null);
        }
        TraceLog.exitLog();
    }

    /**
     * Listener interface to be implemented for IPC service connection callbacks
     */
    public interface IMediaIpcServiceListener {
        /**
         * @brief Function which will be invoked when service is connected
         */
        void notifyServiceConnected();
    }
}
