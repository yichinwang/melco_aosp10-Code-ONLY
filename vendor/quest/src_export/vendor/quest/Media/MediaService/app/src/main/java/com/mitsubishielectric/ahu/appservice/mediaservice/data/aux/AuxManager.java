/**
 * @file            AuxManager.java
 * @brief           This class is responsible for managing Aux audio tasks like fetching song
 *                  details and playing.
 * @copyright       COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *                  ALL RIGHTS RESERVED
 * @author          Archana
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.aux;

import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_OFF;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_ON;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.VOLUME_GROUP_ENTERTAINMENT;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.CONVERT_EPOC_TO_SECONDS;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE_FLOAT;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.MAX_ELAPSED_TIME;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ISourceBase;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.CpuComServiceListener.ICpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCpuComManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaIpcSrvManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaUtils;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for media Aux source.
 *        AuxManager class contains the implementations for the playing functionalities of media Aux
 *        and it extends ISourceBase class.
 */
public class AuxManager implements ISourceBase  {

    /**
     * Created SourceStateInfo object
     */
    private SourceStateInfo mSourceStateInfo;

    /**
     * Variable to keep Aux connection status
     */
    private int mConnectionStatus;

    /**
     * Member variable for keeping the instance of ISourceNotifications.
     */
    private @Nullable ISourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of IServiceConnection.
     */
    private IServiceConnection mServiceConnection;

    /**
     * Member variable for keeping the start epoc time in seconds.
     */
    private double mStartEpoc = INVALID_VALUE_FLOAT;

    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    private final DatabaseManager mDatabaseManager = DatabaseManager.getDatabaseManager();

    /**
     * Member variable for keeping the singleton instance of MediaConfigManager
     */
    private MediaConfigManager mMediaConfigManager = MediaConfigManager.getInstance();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of Context
     */
    private Context mContext;

    /**
     * Variable to keep the service initialized state
     */
    private boolean mIsServiceInitialized = false;

    /**
     * Variable that keeps the command information to be send to VCPU for Aux DetectionInfo.
     */
    private CpuCommand mAuxDetectionInfoNotification;

    /**
     * Variable that keeps the command information to be send to VCPU for Aux DetectionInfo Response.
     */
    private CpuCommand mAuxDetectionInfoResponse;

    /**
     * Variable that keeps the command information to be send to VCPU for Aux DetectionInfo Request.
     */
    private CpuCommand mAuxDetectionInfoRequest;

    /**
     * Variable that keeps the instance of MediaCpuComManager.
     */
    private MediaCpuComManager mMediaCpuComManager;

    /**
     *  Member variable for synchronizing the mStartTimer variable accessing.
     */
    private final Object mStartTimerSyncObject = new Object();

    /**
     *  Member variable for keeping the listener object of CpuComServiceListener
     */
    private CpuComServiceListener mCpuComServiceListener;

    /**
     *  Member variable to store instance of Cpu Com Service Listener.
     */
    private ICpuComServiceListener mIcpuComServiceListener = new ICpuComServiceListener() {

        /**
         * @brief Callback from CpuComService
         * @param cpuCommand : cpu com command
         */
        @Override
        public void onReceiveCmd(CpuCommand cpuCommand) {
            TraceLog.entryLog();
            if (cpuCommand != null) {
                int cmd = cpuCommand.cmd;
                int subCmd = cpuCommand.subCmd;
                int data = (int) cpuCommand.data[0];
                TraceLog.log(Log.INFO, AuxConstants.TAG, "cmd :" + cmd + " subCmd :" + subCmd
                        + " data :" + data);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_ICPU_SRV_LSNR_STUB_CPU_COM,
                        new Integer[]{cmd, subCmd, data});
                if ((cmd == VCpuCommands.CMD_AUX) && ((subCmd == VCpuCommands.SUBCMD_AUX_DETECTION_INFO_NOTIFICATION)
                        || (subCmd == VCpuCommands.SUBCMD_AUX_DETECTION_INFO_RESPONSE))) {
                        TraceLog.log(Log.INFO, AuxConstants.TAG, "Aux connection status :"
                                + data);
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_ICPU_SRV_LSNR_STUB_CONN_STATUS,
                                data);
                        DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(
                                Constants.SourceType.AUX);
                        deviceConnectionInfo.setServiceType(Constants.ServiceType.AUX);
                        if (data == AuxConstants.VcpuConnectionStatus.CONNECTED) {
                            mConnectionStatus = Constants.ConnectionStatus.CONNECTED;
                            mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
                            if (mSourceNotifications != null) {
                                MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_OFF,
                                        VOLUME_GROUP_ENTERTAINMENT);
                                MediaAudioManager.getInstance().requestChangeMuteState(MUTE_OFF);
                            }
                            if (subCmd == VCpuCommands.SUBCMD_AUX_DETECTION_INFO_NOTIFICATION) {
                                MediaServiceManager.getMediaServiceManager().deviceAttached(
                                        deviceConnectionInfo);
                                showIpcInfo();
                            }
                            if (MediaServiceManager.getMediaServiceManager().getCurrentSource()
                                    == Constants.SourceType.AUX) {
                                startEpocTimer();
                            } else {
                                mLogUtility.info(MediaServiceLogIds
                                        .MEDIA_SRV_AUX_MGR_ICPU_SRV_LSNR_STUB_STS_CNCT_NOT_AUX);
                            }
                        } else if (data == AuxConstants.VcpuConnectionStatus.DISCONNECTED) {
                            mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;
                            mSourceStateInfo.setSourceStatus(
                                    Constants.SourceState.DEVICE_DISCONNECTED);
                            showIpcInfo();
                            MediaServiceManager.getMediaServiceManager().deviceDetached(
                                    deviceConnectionInfo);
                            if (MediaServiceManager.getMediaServiceManager().getCurrentSource()
                                    == Constants.SourceType.AUX) {
                                stopEpocTimer();
                            } else {
                                mLogUtility.info(MediaServiceLogIds
                                        .MEDIA_SRV_AUX_MGR_ICPU_SRV_LSNR_STUB_STS_DCNCT_NOT_AUX);
                            }
                        } else {
                            TraceLog.log(Log.ERROR, TAG, "Invalid Connection status");
                        }
                        if (subCmd == VCpuCommands.SUBCMD_AUX_DETECTION_INFO_RESPONSE) {
                            mLogUtility.info(MediaServiceLogIds
                                    .MEDIA_SRV_AUX_MGR_IS_SERVICE_INITIALIZED, mIsServiceInitialized);
                            if (mServiceConnection != null && !mIsServiceInitialized) {
                                mIsServiceInitialized = true;
                                mServiceConnection.onServiceInitialized(Constants.ServiceType.AUX);
                            }
                        }
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Default constructor
     */
    public AuxManager() {
        mSourceStateInfo = new SourceStateInfo(Constants.SourceType.AUX);
        mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * method to start epoc timer
     */
    private void startEpocTimer() {
        TraceLog.entryLog();
        synchronized (mStartTimerSyncObject) {
            if (mStartEpoc == INVALID_VALUE_FLOAT) {
                mStartEpoc = (SystemClock.uptimeMillis()) / CONVERT_EPOC_TO_SECONDS;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * method to stop epoc timer
     */
    private void stopEpocTimer() {
        TraceLog.entryLog();
        synchronized (mStartTimerSyncObject) {
            if (mStartEpoc != INVALID_VALUE_FLOAT) {
                int sourceType = getCurrentSource();
                double endEpoc = (SystemClock.uptimeMillis()) / CONVERT_EPOC_TO_SECONDS;
                double dbElapsedTime = mDatabaseManager.getDeviceElapsedTime(sourceType);
                double calculatedElapsedTime = endEpoc - mStartEpoc;
                double elapsedTime = dbElapsedTime + calculatedElapsedTime;
                TraceLog.log(Log.INFO, TAG, "endEpoc : " + endEpoc + " mStartEpoc : " + mStartEpoc
                        + " calculatedElapsedTime : " + calculatedElapsedTime + " dbElapsedTime : "
                        + dbElapsedTime);
                TraceLog.log(Log.INFO, TAG, "elapsedTime : " + elapsedTime);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_EPOC_TIME, (int) elapsedTime);
                if (elapsedTime <= MAX_ELAPSED_TIME) {
                    mDatabaseManager.setDeviceElapsedTime(sourceType, (float) elapsedTime);
                } else {
                    mDatabaseManager.setDeviceElapsedTime(sourceType, MAX_ELAPSED_TIME);
                }
                //change start epoc time to invalid
                mStartEpoc = INVALID_VALUE_FLOAT;
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_INVALID_EPOC_TIME);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief AUXManager class initialization logic will be handled here
     * @param context : Application context
     * @param serviceConnection : IServiceConnection interface.
     */
    @Override
    public void init(Context context, IServiceConnection serviceConnection) {
        TraceLog.entryLog();
        mContext = context;
        TraceLog.log(Log.INFO, AuxConstants.TAG, "Aux manager initialized ");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_INIT);
        mServiceConnection = serviceConnection;
        mIsServiceInitialized = false;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);

        //Create and register CpuComService Callback listener once.
        if (mCpuComServiceListener == null) {
            mCpuComServiceListener = new CpuComServiceListener();
            mCpuComServiceListener.register(mIcpuComServiceListener);
        }

        //Create command once to be send to VCPU for AUX Detection Info.
        if (mAuxDetectionInfoNotification == null) {
            mAuxDetectionInfoNotification = new CpuCommand();
            mAuxDetectionInfoNotification.cmd = VCpuCommands.CMD_AUX;
            mAuxDetectionInfoNotification.subCmd = VCpuCommands.SUBCMD_AUX_DETECTION_INFO_NOTIFICATION;
        }

        //Create command once to be send to VCPU for AUX Detection Info response.
        if (mAuxDetectionInfoResponse == null) {
            mAuxDetectionInfoResponse = new CpuCommand();
            mAuxDetectionInfoResponse.cmd = VCpuCommands.CMD_AUX;
            mAuxDetectionInfoResponse.subCmd = VCpuCommands.SUBCMD_AUX_DETECTION_INFO_RESPONSE;
        }

        //Subscribe callbacks always when init service
        mMediaCpuComManager = MediaCpuComManager.getInstance();
        mMediaCpuComManager.subscribe(mAuxDetectionInfoNotification, mCpuComServiceListener);
        mMediaCpuComManager.subscribe(mAuxDetectionInfoResponse, mCpuComServiceListener);

        //Create command once to be send to VCPU for AUX Detection Info request.
        if (mAuxDetectionInfoRequest == null) {
            mAuxDetectionInfoRequest = new CpuCommand();
            mAuxDetectionInfoRequest.cmd = VCpuCommands.CMD_AUX;
            mAuxDetectionInfoRequest.subCmd = VCpuCommands.SUBCMD_AUX_DETECTION_INFO_REQ;
        }

        //Send connection request always when init service
        mMediaCpuComManager.sendCmd(mAuxDetectionInfoRequest);

        TraceLog.exitLog();
    }

    /**
     * @brief Source start logic will be handled here
     * @param sourceNotifications : interface to notify HMI about service updates.
     */
    @Override
    public void start(ISourceNotifications sourceNotifications) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_START);
        mSourceNotifications = sourceNotifications;
        MediaCommonData.getMediaCommonData().setCurrentSource(Constants.SourceType.AUX);
        if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL) {
            TraceLog.log(Log.INFO, TAG, "EIS Abnormal State");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_START_EIS_STATE_ABNORMAL);
        } else if (mConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
            startEpocTimer();
        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_START_CONN_STS_DISCONNECTED);
        }
        if (mSourceStateInfo.getSourceStatus() != Constants.SourceState.READY) {
            MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON, VOLUME_GROUP_ENTERTAINMENT);
            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
        }
        sourceNotifications.notifySourceStateInfo(mSourceStateInfo);
        showIpcInfo();
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to show EIS State Change
     * @param state : EIS State
     */
    @Override
    public void onEisStateChange(EISState state) {
        TraceLog.log(Log.INFO, TAG, "EIS State : " + state);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_ON_EIS_STATE_CHANGE_EIS_STATE,
                state.name());
        if (state == EISState.Abnormal) {
            mSourceStateInfo.setSourceStatus(Constants.SourceState.EIS_STATE_ABNORMAL);
            if (mSourceNotifications != null) {
                mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
            }
        }
    }

    /**
     * @brief This function is to show Audio Mode Change
     * @param audioMode : Audio Mode
     */
    @Override
    public void onAudioModeChange(EAudioMode audioMode) {
        TraceLog.entryLog();
        if (!mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
            if (audioMode != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_AUDIO_MODE_CHANGE, audioMode.name());
                if (audioMode == EAudioMode.Off) {
                    MediaIpcSrvManager.getInstance().notifyClearAudio();
                } else if (audioMode == EAudioMode.On) {
                    showIpcInfo();
                } else {
                    TraceLog.log(Log.WARN, TAG, "Invalid audio mode");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "AuxManager onAudioModeChange audioMode is null");
                TraceLog.log(Log.INFO, TAG, "AuxManager onAudioModeChange audioMode is null ");
            }
        } else {
            showIpcInfo();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to provide system state Change
     * @param eSystemState : system state
     */
    @Override
    public void onSystemStateChange(ESystemState eSystemState) {
        TraceLog.entryLog();
        if (mSourceNotifications != null && mMediaConfigManager != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                showIpcInfo();
            } else if (eSystemState == ESystemState.IDLE) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_ON_SYSTM_STATE_CHANGE_IDLE_REQ_AUDIO_CHANGE);
                MediaIpcSrvManager.getInstance().notifyClearAudio();
            } else if (eSystemState == ESystemState.FULL) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_ON_SYSTM_STATE_CHANGE_FULL_REQ_AUDIO_CHANGE);
                onAudioModeChange(EAudioMode.On);
            } else {
                TraceLog.log(Log.WARN, TAG, "Invalid system state");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method will be called before switching to other source for stopping the aux source.
     */
    @Override
    public void stop() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_STOP);
            stopEpocTimer();
            mSourceNotifications = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief API to get device availability status.
     * @return int : availability status
     */
    @Override
    public int getAvailabilityStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return AuxConstants.AUX_AVAILABILITY_STATUS;
    }

    /**
     * @brief API to get device connection status.
     * @return int : connection status
     */
    @Override
    public int getConnectionStatus(Context context) {
        TraceLog.entryLog();

        //AUX connection status not received from platform.
        //So connection status will always return as "Connected".

        TraceLog.exitLog();
        return mConnectionStatus;
    }

    /**
     * @brief Method for getting album art.
     * @return String : path to album art file
     */
    @Override
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        //This method is not used in AUX.
        //Since there is no platform support for getting AUX album art.

        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Method to get current playing track info.
     * @return TrackInfo : current playing track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        //getCurrentTrackInfo method is not used in AUX.
        //Since there is no platform support for getting AUX track info.
        TraceLog.log(Log.INFO, TAG, "getCurrentTrackInfo API is not supported in AUX");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Method to get current  source info.
     * @return SourceStateInfo : current source info
     */
    @Override
    public SourceStateInfo getSourceStateInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceStateInfo;
    }

    /**
     * @brief Method to get error status.
     * @return SourceStateInfo : current error status
     */
    @Override
    public int getErrorStatus() {
        TraceLog.entryLog();

        //This method is not used in AUX.
        //Since there is no platform support for getting AUX error status.

        TraceLog.exitLog();
        return Constants.ErrorStatus.NO_ERROR;
    }

    /**
     * @brief Function to seek player
     * @param seekInfo : the seek info
     */
    @Override
    public void seek(SeekInfo seekInfo) {
        TraceLog.entryLog();

        //This method is not used in AUX.
        //Since there is no platform support for AUX shuffle.

        TraceLog.exitLog();
    }

    /**
     * @brief Function to get shuffle status
     * @return int : shuffle status
     */
    @Override
    public int getShuffleStatus() {
        TraceLog.entryLog();

        //getShuffleStatus method is not used in AUX.
        //Since there is no platform support for AUX shuffle.
        TraceLog.log(Log.INFO, TAG, "getShuffleStatus API is not supported in AUX");
        TraceLog.exitLog();
        return 0;
    }

    /**
     * @brief Function to set shuffle status
     * @param shuffleStatus : Shuffle status
     */
    @Override
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();

        //This method is not used in AUX.
        //Since there is no platform support for AUX shuffle.

        TraceLog.exitLog();
    }

    /**
     * @brief Function to get repeat status
     * @return int : Repeat status
     */
    @Override
    public int getRepeatStatus() {
        TraceLog.entryLog();

        //getRepeatStatus method is not used in AUX.
        //Since there is no platform support for AUX repeat.
        TraceLog.log(Log.INFO, TAG, "getRepeatStatus API is not supported in AUX");
        TraceLog.exitLog();
        return 0;
    }

    /**
     * @brief Method to get Device name
     * @return String : device name
     */
    @Override
    public String getDeviceName() {
        TraceLog.entryLog();

        //getDeviceName method is not used in AUX.
        //Since there is no platform support for AUX repeat.
        TraceLog.log(Log.INFO, TAG, "getDeviceName API is not supported in AUX");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    @Override
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();

        //This method is not used in AUX.
        //Since there is no platform support for AUX repeat.

        TraceLog.exitLog();
    }

    /**
     * @brief Function to get current indexing status
     * @return MediaIndexingStatus : Current indexing status object
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        //getIndexingStatus method is not used in AUX.
        //Since there is no platform support for AUX indexing.
        TraceLog.log(Log.INFO, TAG, "getIndexingStatus API is not supported in AUX");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Function to get ISourceBrowse interface
     * @return ISourceBrowse : Instance of ISourceBrowse
     */
    @Nullable
    @Override
    public ISourceBrowse getSourceBrowse() {
        TraceLog.entryLog();
        // getSourceBrowse function is for browse so return null
        TraceLog.log(Log.INFO, TAG, "getSourceBrowse API is not supported in AUX");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Method which is used to update the elapsed time to DB
     */
    @Override
    public float updateElapsedTimeToDb() {
        TraceLog.entryLog();
        float elapsedTime;
        synchronized (mStartTimerSyncObject) {
            int sourceType = getCurrentSource();
            double dbElapsedTime = mDatabaseManager.getDeviceElapsedTime(sourceType);
            if (mStartEpoc != INVALID_VALUE_FLOAT) {
                double endEpoc = (SystemClock.uptimeMillis()) / CONVERT_EPOC_TO_SECONDS;
                double calculatedElapsedTime = endEpoc - mStartEpoc;
                elapsedTime = (float) (dbElapsedTime + calculatedElapsedTime);
                TraceLog.log(Log.INFO, TAG, "endEpoc : " + endEpoc + " mStartEpoc : " + mStartEpoc
                        + " calculatedElapsedTime : " + calculatedElapsedTime + " dbElapsedTime : "
                        + dbElapsedTime);
                TraceLog.log(Log.INFO, TAG, "elapsedTime : " + elapsedTime);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_STOP_EPOC_TIMER_ELAPSED_TIME,
                        (int) elapsedTime);
                if (elapsedTime <= MAX_ELAPSED_TIME) {
                    mDatabaseManager.setDeviceElapsedTime(sourceType, elapsedTime);
                } else {
                    elapsedTime = MAX_ELAPSED_TIME;
                    mDatabaseManager.setDeviceElapsedTime(sourceType, MAX_ELAPSED_TIME);
                }
                mStartEpoc = endEpoc;
            } else {
                elapsedTime = (float) dbElapsedTime;
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_TOP_EPOC_TIMER_INVALD_EPOC_TIME);
            }
        }
        TraceLog.exitLog();
        return elapsedTime;
    }

    /**
     * @brief This method is called when an AUX device is connected.
     * @param serialNumber : Serial number of device
     */
    @Override
    public void deviceAttached(String serialNumber) {
        TraceLog.entryLog();
        //This method is not used in AUX.
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when when an AUX is disconnected
     * @param serialNumber : Serial number of device
     */
    @Override
    public void deviceDetached(String serialNumber) {
        TraceLog.entryLog();
        //deviceDetached method is not used in AUX.
        TraceLog.log(Log.INFO, TAG, "deviceDetached API is not supported in AUX");
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play the AUX source
     */
    @Override
    public void play() {
        TraceLog.entryLog();

        //This method is not used in AUX.
        //Since there is no platform support for changing AUX play.

        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to pause the AUX source
     */
    @Override
    public void pause() {
        TraceLog.entryLog();

        //pause method is not used in AUX.
        //Since there is no platform support for changing AUX pause.
        TraceLog.log(Log.INFO, TAG, "pause API is not supported in AUX");
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play next or previous song
     * @param direction : skip direction either backward of forward
     * @param skipCount : skip count
     */
    @Override
    public void skip(int direction, int skipCount) {
        TraceLog.entryLog();

        //This method is not used in AUX.
        //Since there is no platform support for changing AUX Next/Previous.

        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to jump to a particular position
     * @param seekTime : position to which the song to be seek
     */
    @Override
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();

        //This method is not used in AUX.
        //Since there is no platform support for changing AUX seekbar position.

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the aux source play status
     * @return boolean : returns the play status
     */
    @Override
    public boolean getPlayStatus() {
        TraceLog.entryLog();

        //This method is not used in AUX.
        //Since there is no platform support for getting AUX play status.

        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Method to get the current active source
     * @return int : current active source
     */
    @Override
    public int getCurrentSource() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return Constants.SourceType.AUX;
    }

    /**
     * @brief This function will be called when service stop
     */
    @Override
    public void destroy() {
        TraceLog.entryLog();
        if (mServiceConnection != null) {
            mServiceConnection.onServiceDeinitialized(Constants.ServiceType.AUX);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will get invoked when service need to force stopped in cases like IGN_OFF.
     */
    @Override
    public void forceStopService() {
        TraceLog.entryLog();
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        //unregister from inter-CPU communication which is responsible for AUX detection.
        if (mCpuComServiceListener != null) {
            if (mAuxDetectionInfoNotification != null) {
                mMediaCpuComManager.unSubscribe(mAuxDetectionInfoNotification, mCpuComServiceListener);
            }
            if (mAuxDetectionInfoResponse != null) {
                mMediaCpuComManager.unSubscribe(mAuxDetectionInfoResponse, mCpuComServiceListener);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to specify device language changed
     */
    @Override
    public void deviceLanguageChanged() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            showIpcInfo();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "deviceLanguageChange mSourceNotifications is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle resume action from AMM
     */
    @Override
    public void resume() {
        TraceLog.entryLog();
        if (mConnectionStatus != Constants.ConnectionStatus.CONNECTED
                || (mSourceStateInfo != null && mSourceStateInfo.getSourceStatus()
                != Constants.SourceState.READY)) {
            MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON,
                    VOLUME_GROUP_ENTERTAINMENT);
            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to show Ipc information
     */
    private void showIpcInfo() {
        TraceLog.entryLog();
        if (mSourceNotifications != null && mMediaConfigManager != null) {
            int infoCode = IpcManagerConstants.MediaInfoCode.AUX;
            int sourceStatus = getSourceStateInfo().getSourceStatus();
            if (sourceStatus == Constants.SourceState.DEVICE_DISCONNECTED) {
                if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                    String noDevice = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.cluster_no_device_text);
                    MediaIpcSrvManager.getInstance().notifyAudioStatus(
                            infoCode, noDevice);
                } else {
                    MediaIpcSrvManager.getInstance().notifyAudioStatus(infoCode);
                }
            } else {
                if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                    String sourceName = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.cluster_aux_text);
                    MediaIpcSrvManager.getInstance().notifyAudioStatus(infoCode, sourceName);
                } else {
                    MediaIpcSrvManager.getInstance().notifyAudioStatus(
                            infoCode);
                }
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_AUX_MGR_SHOW_IPC_INFO,
                    new Integer[]{sourceStatus, infoCode});
            TraceLog.log(Log.INFO, TAG, "getSourceStatus()-->"
                    + sourceStatus + "infoCode-->"
                    + infoCode);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AuxManager showIpcInfo mSourceNotifications is null ");
        }
        TraceLog.exitLog();
    }
}
