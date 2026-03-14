/**
 * @file        IpodManager.java
 * @brief       This class is responsible for managing Ipod tasks like fetching song details and
 *              playing.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.ipod;

import static android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION;
import static com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaFileProvider.getUriForFile;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_OFF;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_ON;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.VOLUME_GROUP_ENTERTAINMENT;
import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.TAG_IPOD_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.TAG_IPOD_SERVICE_PACKAGE_NAME;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_METADATA_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_SERIAL_NUMBER;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ISourceBase;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaIpcSrvManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaPhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaUtils;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceCallBacks;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceInterface;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class is responsible for managing Ipod tasks like fetching song details and playing.
 */
public class IpodManager implements ISourceBase, ISourceBase.ISourceBrowse  {

    /**
     * Constant for CONNECTION_WAIT_TIMEOUT
     */
    private static final int CONNECTION_WAIT_TIMEOUT = 15000;

    /**
     * Constant for Pop_delay time
     */
    private static final int POP_UP_DELAY = 1000;

    /**
     * Constant for EMPTY_STRING
     */
    private static final String EMPTY_STRING = "";

    /**
     * Member variable for keeping the singleton instance of MediaConnectionManager
     */
    private MediaConnectionManager mMediaConnectionManager = MediaConnectionManager.getInstance();

    /**
     * Member variable for keeping the instance of MediaIpodInterface.
     */
    private MediaIpodInterface mMediaIpodInterface;

    /**
     * Member variable for keeping the instance of ISourceNotifications
     */
    private ISourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of IipodServiceInterface.
     */
    private IipodServiceInterface mIpodServiceInterface;

    /**
     * Member variable for keeping the instance of IipodServiceListener.
     */
    private IipodServiceListener mIpodServiceListener = null;

    /**
     * Member variable for keeping the instance of MediaIpodListener.
     */
    private MediaIpodListener mIpodListener;

    /**
     * Member variable for keeping the instance of IipodServiceCallBacks.
     */
    private IipodServiceCallBacks mIpodServiceCallBacks;

    /**
     * Member variable for keeping the shuffle status.
     */
    private int mShuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;

    /**
     * Member variable for keeping the repeat status.
     */
    private int mRepeatStatus = Constants.RepeatStatus.REPEAT_OFF;

    /**
     * Member variable for keeping the Connection status.
     */
    private int mConnectionStatus = Constants.ConnectionStatus.NOT_AVAILABLE;

    /**
     * Member variable for keeping the play status
     */
    private boolean mPlayStatus = false;

    /**
     * Member variable for keeping the instance of SourceStateInfo.
     */
    private SourceStateInfo mSourceStateInfo;

    /**
     * Member variable for keeping the connected iPod details
     */
    private List<MediaIpodDevice> mIpodList = new ArrayList<>();

    /**
     * Member variable for keeping the instance of Context
     */
    private Context mContext;

    /**
     * Member variable for keeping the instance of service connection.
     */
    private IServiceConnection mMediaServiceConnection;

    /**
     * Member variable to store source Id
     */
    private int mSourceType;

    /**
     * Member variable to store source Id
     */
    private String mUsbPortId;

    /**
     * Member variable to store service type
     */
    private String mServiceType;

    /**
     * Member variable to  hold iPod device ID.
     */
    private int mCurrentIpodId;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable keeping the instance of handler.
     */
    private Handler mStartupDelayHandler = new Handler();

    /**
     * Member variable to hold source is ready for playback.
     */
    private boolean mIsSourceReady = false;

    /**
     * Variable to keep the service initialized state
     */
    private boolean mIsServiceInitialized = false;

    /**
     * Variable to keep the Track information
     */
    private TrackInfo mTrackInfo = null;

    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    private final DatabaseManager mDatabaseManager = DatabaseManager.getDatabaseManager();

    /**
     * Member variable for keeping the singleton instance of MediaConfigManager
     */
    private MediaConfigManager mMediaConfigManager = MediaConfigManager.getInstance();

    /**
     * Member variable for keeping ESystemState.
     */
    private ESystemState mESystemState;

    /**
     * Member variable for keeping device serial number.
     */
    private String mSerialNumber = DEFAULT_SERIAL_NUMBER;

    /**
     * Member variable for keeping device name.
     */
    private String mDeviceName = null;

    /**
     * Member variable to store cover art path
     */
    private String mCoverArtPath;

    /**
     * Member variable for keeping ipod device selection status.
     */
    private boolean mIsIpodDeviceSelected = false;

    /**
     *  Member variable for synchronizing the album art updates.
     */
    private final Object mAlbumArtSyncObject = new Object();

    /**
     * Member variable for keeping the media indexing status.
     */
    private MediaIndexingStatus mMediaIndexingStatus = new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE,
            Constants.DEFAULT_INT_VALUE_ZERO);

    /**
     * Variable to define startup delay action
     */
    private Runnable mStartupDelayAction = new Runnable() {
        @Override
        public void run() {
            TraceLog.log(Log.INFO, TAG, "Startdelayaction");
            if (mSourceNotifications != null) {
                notifyReady();
                mMediaIpodInterface.play();
            }
        }
    };

    /**
     * Variable to keep the connection wait timer started state
     */
    private boolean mConnectionWaitTimerStarted = false;

    /**
     * Variable to keep the object of connection wait timeout handler
     */
    private Handler mConnectionWaitTimeoutHandler = new Handler();

    /**
     * Runnable to define the object of connection wait timeout action
     */
    private Runnable mConnectionWaitTimeoutAction = new Runnable() {
        @Override
        public void run() {
            mConnectionWaitTimerStarted = false;
            serviceConnectionInitialize();
        }
    };

    /**
     * Member variable for keeping the instance of ServiceConnection.
     */
    private ServiceConnection mIpodServiceConnection = new ServiceConnection() {

        /**
         * @brief Service connected callback
         * @param name : component name
         * @param service : service
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mIpodServiceCallBacks = IipodServiceCallBacks.Stub.asInterface(service);
            mIpodServiceListener = mIpodListener.getIipodServiceListener();
            try {
                mIpodServiceCallBacks.registerAsyncConnection(mIpodServiceListener);
                mIpodServiceInterface = mIpodServiceCallBacks.getSyncConnection();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_SRV_CONN);
                mMediaIpodInterface.initializeIpodInterface(mIpodServiceInterface);
                checkIpodStatus();
                startConnectionWaitTimer();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_SRV_CONN_EXCEPN, e.getMessage());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Service disconnected callback
         * @param name : component name
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            try {
                mIpodServiceCallBacks.unRegisterAsyncConnection(mIpodServiceListener);
                mIpodServiceInterface = null;
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_SRV_DISCONN);
                if (mMediaServiceConnection != null) {
                    mMediaServiceConnection.onServiceDeinitialized(mServiceType);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_SRV_DISCONN_EXCEPN, e.getMessage());
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief IpodManager constructor
     * @param sourceType : source type
     * @param serviceType : service type
     * @param portId : port id
     */
    public IpodManager(int sourceType, String serviceType, String portId) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mMediaIpodInterface = new MediaIpodInterface();
        mSourceType = sourceType;
        mUsbPortId = portId;
        mSourceStateInfo = new SourceStateInfo(mSourceType);
        mServiceType = serviceType;
        TraceLog.exitLog();
    }

    /**
     * @brief This function will be called for unbinding ipod service.
     */
    @Override
    public void destroy() {
        TraceLog.entryLog();
        if (mContext != null) {
            mMediaIpodInterface.pause();
            mContext.unbindService(mIpodServiceConnection);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "IpodManager destroy mContext");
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
        mConnectionWaitTimeoutHandler.removeCallbacks(mConnectionWaitTimeoutAction);
        mConnectionWaitTimeoutHandler.removeCallbacksAndMessages(null);
        stop();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when source switches to ipod, used for initialization purpose.
     * @param context : Context of application
     * @param serviceConnection : IServiceConnection
     */
    @Override
    public void init(Context context, IServiceConnection serviceConnection) {
        TraceLog.entryLog();
        mContext = context;
        mMediaServiceConnection = serviceConnection;
        mIsServiceInitialized = false;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        if (mIpodListener == null) {
            mIpodListener = new MediaIpodListener(this);
        }
        if (mIpodServiceInterface == null) {
            Intent intent = new Intent(TAG_IPOD_SERVICE_PACKAGE_NAME);
            intent.setClassName(TAG_IPOD_SERVICE_PACKAGE_NAME, TAG_IPOD_SERVICE_CLASS_NAME);
            mContext.startService(intent);
            mContext.bindService(intent, mIpodServiceConnection, Context.BIND_AUTO_CREATE);
        } else {
            startConnectionWaitTimer();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notifies IAP service is initialized
     */
    public void onIpodInitSuccess() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_ON_IPOD_INIT_SUCCESS);
        TraceLog.log(Log.INFO, TAG, "onIpodInitSuccess");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start the service.
     * @param sourceNotifications : interface to notify HMI about service updates.
     */
    @Override
    public void start(ISourceNotifications sourceNotifications) {
        TraceLog.entryLog();
        mSourceNotifications = sourceNotifications;
        MediaCommonData.getMediaCommonData().setCurrentSource(mSourceType);
        TraceLog.log(Log.INFO, TAG, "iPod connection status " + mConnectionStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_START_CONN_STATUS, mConnectionStatus);
        if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL) {
            mSourceStateInfo.setSourceStatus(Constants.SourceState.EIS_STATE_ABNORMAL);
        } else if (mConnectionStatus == IpodServiceConstants.IpodConnectionStatus.CONNECTED) {
            TraceLog.log(Log.INFO, TAG, "iPod Connected ");
            mSourceStateInfo.setSourceStatus(Constants.SourceState.READING);
            TraceLog.log(Log.INFO, TAG, "mIsSourceReady " + mIsSourceReady);
            if (!mIsSourceReady) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_START_SLCT_IPOD_SRC);
                mIsIpodDeviceSelected = selectIpodSource(mCurrentIpodId);
                startReadingTimer();
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_START_SLCT_IPOD_SRC_READY);
                mIsIpodDeviceSelected = selectIpodSource(mCurrentIpodId);
                notifyReady();
            }
        } else {
            mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
            MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON, VOLUME_GROUP_ENTERTAINMENT);
            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
        }
        TraceLog.log(Log.INFO, TAG, "sourceStatus: " + mSourceStateInfo.getSourceStatus());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_DEV_ATTACHED_SRC_STATUS,
                mSourceStateInfo.getSourceStatus());
        if (mSourceNotifications != null) {
            mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
            mSourceNotifications.notifyIndexingStatus(mMediaIndexingStatus);
            //Info code is same for IPOD1 and IPOD2
            showIpcInfo(Constants.IpcNotificationType.IPC_DEFAULT, null);
            // Get the cover art from iPod stack.
            String coverArtPath = mMediaIpodInterface.getCurrentAlbumArt();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_COVER_ART_PATH,
                    coverArtPath);
            notifyArtWorkChange(coverArtPath);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to show EIS State Change
     * @param state : EIS State
     */
    @Override
    public void onEisStateChange(EISState state) {
        TraceLog.log(Log.INFO, TAG, "EIS State : " + state);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_EIS_STATE_CHANGE, state.name());
        if (state == EISState.Abnormal) {
            mSourceStateInfo.setSourceStatus(Constants.SourceState.EIS_STATE_ABNORMAL);
            if (mSourceNotifications != null) {
                mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
            }
        }
        TraceLog.exitLog();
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
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_AUDIO_MODE_CHANGE, audioMode.name());
                if (audioMode == EAudioMode.Off) {
                    MediaIpcSrvManager.getInstance().notifyClearAudio();
                } else if (audioMode == EAudioMode.On && mTrackInfo != null) {
                    showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, mTrackInfo);
                } else {
                    TraceLog.log(Log.INFO, TAG, "onAudioModeChange  invalid audioMode");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "ipodManager onAudioModeChange audioMode is null");
                TraceLog.log(Log.INFO, TAG, "ipodManager onAudioModeChange audioMode is null ");
            }
        } else {
            if (mTrackInfo != null) {
                showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, mTrackInfo);
            }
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
        TraceLog.log(Log.INFO, TAG, "eSystemState : " + eSystemState);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_SYSTM_STATE_CHANGE, eSystemState.name());
        mESystemState = eSystemState;
        if (mSourceNotifications != null && mMediaConfigManager != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels()) && mTrackInfo != null) {
                showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, mTrackInfo);
            } else if (eSystemState == ESystemState.IDLE) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_ON_SYSTM_STATE_CHANGE_IDLE_REQ_AUDIO_CHANGE);
                MediaIpcSrvManager.getInstance().notifyClearAudio();
            } else if ((mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels()) || mMediaConfigManager
                    .validateVehicleModel(Constants.getMcaBaseModels())) && (eSystemState == ESystemState.FULL
                    && getErrorStatus() == Constants.ErrorStatus.STOP_STATE_ERROR)) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_ON_SYSTM_STATE_CHANGE_FULL_CLR_AUDIO);
                MediaIpcSrvManager.getInstance().notifyClearAudio();
            } else if (eSystemState == ESystemState.FULL) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_ON_SYSTM_STATE_CHANGE_FULL_REQ_AUDIO_CHANGE);
                onAudioModeChange(EAudioMode.On);
            } else {
                TraceLog.log(Log.INFO, TAG, "onSystemStateChange  invalid eSystemState");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method pauses the playback of iPod and is used while switching source.
     */
    @Override
    public void stop() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_STOP);
            mSourceNotifications = null;
            executeStopPlaySequence();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when a device is connected
     * @param serialNumber : Serial number of device
     */
    @Override
    public void deviceAttached(String serialNumber) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_DEV_ATTACHED_SRL_NUM, serialNumber);
        mSerialNumber = serialNumber;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.READING);
        TraceLog.log(Log.INFO, TAG,
                "deviceAttached setSourceStatus " + mSourceStateInfo.getSourceStatus());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_DEV_ATTACHED_SRC_STATUS,
                mSourceStateInfo.getSourceStatus());
        serviceConnectionInitialize();
        if (!mConnectionWaitTimerStarted) {
            MediaServiceManager.getMediaServiceManager().onUsbDeviceReady(mServiceType, mUsbPortId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when a device is disconnected
     * @param serialNumber : Serial number of device
     */
    @Override
    public void deviceDetached(String serialNumber) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_DEV_DETACHED_SRL_NUM, serialNumber);
        mSerialNumber = DEFAULT_SERIAL_NUMBER;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        mIsSourceReady = false;
        mIsIpodDeviceSelected = false;
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
            mSourceNotifications.notifyRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
            showIpcInfo(Constants.IpcNotificationType.IPC_DEFAULT, null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod play Api.
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL
                || !mIsSourceReady) {
            TraceLog.log(Log.INFO, TAG, "EIS Abnormal State : " + mSourceStateInfo.getSourceStatus());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_PLAY_EIS_ABNORMAL_STATE,
                    mSourceStateInfo.getSourceStatus());
            return;
        }
        mMediaIpodInterface.play();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod play Api with pressState
     */
    @Override
    public void play(int pressState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRESS_STATUS, pressState);
        if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL
                || mSourceStateInfo.getSourceStatus() == Constants.SourceState.READING) {
            TraceLog.log(Log.INFO, TAG, "EIS Abnormal State");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_PLAY_EIS_ABNORMAL_STATE);
            return;
        }
        mMediaIpodInterface.play(pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod pause Api.
     */
    @Override
    public void pause() {
        TraceLog.entryLog();
        mMediaIpodInterface.pause();
        TraceLog.exitLog();
    }


    /**
     * @brief Method for calling ipod play Api with pressState.
     */
    @Override
    public void pause(int pressState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRESS_STATUS, pressState);
        mMediaIpodInterface.pause(pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get Current Source.
     * @return int : current source
     */
    @Override
    public int getCurrentSource()  {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceType;
    }

    /**
     * @brief API to get device availability status.
     * @return int : availability status
     */
    @Override
    public int getAvailabilityStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return Constants.AvailabilityStatus.AVAILABLE;
    }

    /**
     * @brief Function to get serial number
     * @return String : serial number
     */
    @Override
    public String getSerialNumber() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_SER_NO,
                "getSerialNumber:" + mSerialNumber);
        TraceLog.exitLog();
        return mSerialNumber;
    }

    /**
     * @brief Method for getting the device connection status
     * @param context : Application context
     * @return int : returns the device connection status
     */
    @Override
    public int getConnectionStatus(Context context) {
        TraceLog.entryLog();
        int connectStatus = mapIpodConnectStatus(mConnectionStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_GET_CONN_STATUS,
                connectStatus);
        TraceLog.log(Log.INFO, TAG, "Connection status: " + connectStatus);
        TraceLog.exitLog();
        return connectStatus;
    }

    /**
     * @brief Method to get the device type
     * @return int : device type
     */
    @Override
    public int getDeviceType() {
        return Constants.DeviceType.IPOD;
    }

    /**
     * @brief Method for getting album art
     * @return String : path to album art file
     */
    @Override
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        synchronized (mAlbumArtSyncObject) {
            return mCoverArtPath;
        }
    }

    /**
     * @brief Method to get current playing track info.
     * @return TrackInfo : current playing track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaIpodInterface.getCurrentTrackInfo();
    }

    /**
     * @brief Method for call iPod skip Api.
     * @param direction : Skip direction
     * @param skipCount : Skip count
     */
    @Override
    public void skip(int direction, int skipCount) {
        TraceLog.entryLog();
        AsyncTask.execute(() -> {
            for (int i = 0; i < skipCount; i++) {
                mMediaIpodInterface.skip(direction);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling ipod jumpToPosition Api.
     * @param seekTime : seek time
     */
    @Override
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        mMediaIpodInterface.jumpToPosition(seekTime);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the play status
     * @return boolean : returns the play status
     */
    @Override
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_GET_PLAY_STATUS,
                mPlayStatus);
        TraceLog.log(Log.INFO, TAG, "play status: " + mPlayStatus);
        return mPlayStatus;
    }

    /**
     * @brief Method for get ipod shuffle status.
     * @return int : shuffle status
     */
    @Override
    public int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_GET_SHUFFLE_STATUS,
                mShuffleStatus);
        TraceLog.log(Log.INFO, TAG, "shuffle status: " + mShuffleStatus);
        return mShuffleStatus;
    }

    /**
     * @brief Method for set ipod shuffle status.
     * @param shuffleStatus : shuffle status
     */
    @Override
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mMediaIpodInterface.setShuffleStatus(shuffleStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set ipod shuffle status.
     * @param shuffleStatus : shuffle status
     */
    @Override
    public void setShuffleStatus(int shuffleStatus, int pressState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRESS_STATUS, pressState);
        mMediaIpodInterface.setShuffleStatus(shuffleStatus, pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for getting ipod repeat status.
     * @return int : repeat status
     */
    @Override
    public int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_GET_REPEAT_STATUS,
                mRepeatStatus);
        TraceLog.log(Log.INFO, TAG, "repeat status: " + mRepeatStatus);
        return mRepeatStatus;
    }

    /**
     * @brief Method to get Device name
     * @return String : device name
     */
    @Override
    public String getDeviceName() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_DEVICE_NAME,
                "IPOD getDeviceName: " + mDeviceName);
        TraceLog.exitLog();
        return mDeviceName;
    }

    /**
     * @brief Function to get current source state info.
     * @return SourceStateInfo : Current source state info
     */
    @Override
    public SourceStateInfo getSourceStateInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceStateInfo;
    }

    /**
     * @brief Function to get current error status.
     * @return int : Current error status
     */
    @Override
    public int getErrorStatus() {
        TraceLog.entryLog();
        int errorStatus = Constants.ErrorStatus.NO_ERROR;
        if (mMediaIpodInterface.getErrorStatus() == IpodServiceConstants.IpodErrorStatus.STOP_STATE) {
            errorStatus = Constants.ErrorStatus.STOP_STATE_ERROR;
        }
        TraceLog.exitLog();
        return errorStatus;
    }

    /**
     * @brief Method for set ipod repeat status.
     * @param repeatStatus : repeat status
     */
    @Override
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mMediaIpodInterface.setRepeatStatus(repeatStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set ipod repeat status with pressState.
     * @param repeatStatus : repeat status
     */
    @Override
    public void setRepeatStatus(int repeatStatus, int pressState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRESS_STATUS, pressState);
        mMediaIpodInterface.setRepeatStatus(repeatStatus, pressState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to seek media
     * @param seekInfo : the seek info
     */
    @Override
    public void seek(SeekInfo seekInfo) {
        TraceLog.entryLog();
        if (seekInfo != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                MediaIpcSrvManager.getInstance().setSeekStatus(seekInfo.getSeekStatus());
                if (seekInfo.getSeekStatus() == Constants.SeekStatus.SEEK_STOP && mTrackInfo != null) {
                    showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, mTrackInfo);
                } else {
                    TraceLog.log(Log.INFO, TAG, "seeking is ongoing");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "Invalid vehicle model");
            }
            mMediaIpodInterface.seekMedia(seekInfo);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "IpodManager seekInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to 15 sec forward and rewind skip.
     * @param skipDirection : skip direction.
     */
    @Override
    public void forwardRewindSkip(int skipDirection) {
        TraceLog.entryLog();
        mMediaIpodInterface.forwardRewindSkip(skipDirection);
        TraceLog.exitLog();
    }

    /**
     * @brief Gets the source browse instance.
     * @return ISourceBrowse : Instance of ISourceBrowse
     */
    @Nullable
    @Override
    public ISourceBrowse getSourceBrowse() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return this;
    }

    /**
     * @brief Method which is used to update the elapsed time to DB
     * @return int : elapsed time
     */
    @Override
    public float updateElapsedTimeToDb() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDatabaseManager.getDeviceElapsedTime(mSourceType);
    }

    /**
     * @brief Function to get current indexing status
     * @return MediaIndexingStatus : Current indexing status
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaIndexingStatus;
    }

    /**
     * @brief Function to get browse list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of the browse list
     */
    @Override
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.exitLog();
        TraceLog.exitLog();
        return mMediaIpodInterface.getCategoryListSize(browseContext);
    }

    /**
     * @brief Function to get folder list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of folder list
     */
    @Override
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        // Interface used only for usb browse
        TraceLog.exitLog();
        return 0;
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    @Override
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        // need to be implemented
        TraceLog.exitLog();
        return mMediaIpodInterface.getCurrentTrackListSize();
    }

    /**
     * @brief This function is to get category list item
     * @param browseFilter : Filter for browse list
     */
    @Override
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mMediaIpodInterface.getCategoryList(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get folder list item
     * @param browseFilter : Filter for browse list
     */
    @Override
    public void getFolderItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        // Interface used only for usb browse
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    @Override
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        mMediaIpodInterface.getCurrentTrackListItems(startIndex, count);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to play browse context song
     * @param itemContext : Object containing detail of selected browse item
     */
    @Override
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        mMediaIpodInterface.playCurrentSelection(itemContext);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get search items
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : Size of search item
     */
    @Override
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaIpodInterface.searchDbRecord(searchString, categoryType);
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    @Override
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaIpodInterface.getSearchCharacterCandidates();
    }

    /**
     * @brief Function to get ABC index
     * @return List<AbcSectionIndex/> : List of ABC index
     */
    @Override
    public List<AbcSectionIndex> getAbcIndexTable() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaIpodInterface.getAbcIndexTable();
    }

    /**
     * @brief Function which informs service the browse has exited
     */
    @Override
    public void exitBrowse() {
        TraceLog.entryLog();
        mMediaIpodInterface.exitBrowse();
        TraceLog.exitLog();
    }

    /**
     * @brief Function which informs service the list has exited
     */
    @Override
    public void exitList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get root folder size based on number of partitions
     * @return int : partition size
     */
    @Override
    public int getRootFolderListSize() {
        //getRootFolderListSize API is not supported for Ipod.
        return 0;
    }

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    @Override
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        //selectRootFolderItem API is not supported for Ipod.
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    @Override
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        //isCurrentPlayingList API is not supported for Ipod.
        return true;
    }

    /**
     * @brief Method to get the usb port id
     * @return String : port id
     */
    @Override
    public String getUsbPortId() {
        return mUsbPortId;
    }

    /**
     * @brief Function to specify device language changed
     */
    @Override
    public void deviceLanguageChanged() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, mTrackInfo);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "deviceLanguageChange mSourceNotifications is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for iPod Start Play Sequence.
     * @param ipodDeviceId : device id
     */
    public void executeStartPlaySequence(int ipodDeviceId) {
        TraceLog.entryLog();
        mMediaIpodInterface.executeStartPlaySequence(ipodDeviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for iPod Stop Play Sequence.
     */
    public void executeStopPlaySequence() {
        TraceLog.entryLog();
        mMediaIpodInterface.executeStopPlaySequence();
        TraceLog.exitLog();
    }

    /**
     * @brief Method is for selecting an ipodDevice.
     * @param ipodDeviceId : device id
     * @return boolean : status of select call.
     */
    public boolean selectIpodSource(int ipodDeviceId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaIpodInterface.selectIpodSource(ipodDeviceId);
    }

    /**
     * @brief Method to pass connection notification to client.
     * @param ipodDevice : Ipod device
     */
    public void notifyConnectionStatus(MediaIpodDevice ipodDevice) {
        TraceLog.entryLog();
        if (ipodDevice != null
                && mUsbPortId.equals(String.valueOf(ipodDevice.getIpodPort()))
                && mSourceType == mMediaConnectionManager.getSourceType(String.valueOf(ipodDevice.getIpodPort()))) {
            TraceLog.log(Log.INFO, Constants.TAG, "notifyConnectionStatus:"
                    + ipodDevice.getConnectionStatus());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_CONN_STATUS,
                    ipodDevice.getConnectionStatus());
            TraceLog.log(Log.INFO, Constants.TAG, "port matching" + mSourceType + ipodDevice.getIpodPort());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_CONN_STATUS_PORT_MATCH,
                    new Integer[]{mSourceType, ipodDevice.getIpodPort()});
            mConnectionStatus = ipodDevice.getConnectionStatus();
            DeviceConnectionInfo deviceConnectionInfo = new DeviceConnectionInfo(mSourceType);
            deviceConnectionInfo.setDeviceType(Constants.DeviceType.IPOD);
            deviceConnectionInfo.setSerialNumber(ipodDevice.getIpodSerialNo());
            deviceConnectionInfo.setDeviceName(ipodDevice.getIpodName());
            deviceConnectionInfo.setServiceType(mServiceType);
            deviceConnectionInfo.setPortId(mUsbPortId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_SER_NO,
                    "notifyConnectionStatus:" + ipodDevice.getIpodSerialNo());
            if (ipodDevice.getConnectionStatus() == IpodServiceConstants.IpodConnectionStatus.CONNECTED) {
                mDeviceName = ipodDevice.getIpodName();
                MediaServiceManager.getMediaServiceManager().deviceAttached(deviceConnectionInfo);
                mCurrentIpodId = ipodDevice.getIpodDeviceId();
                if (mSourceNotifications != null) {
                    mStartupDelayHandler.post(() -> {
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NTFY_CONN_SLT_IPOD);
                        mIsIpodDeviceSelected = selectIpodSource(mCurrentIpodId);
                    });
                    startReadingTimer();
                }
                TraceLog.log(Log.INFO, Constants.TAG, "mCurrentIpodId:" + mCurrentIpodId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_CONN_STATUS_CUR_PORT_ID,
                        mCurrentIpodId);
            } else {
                int ipodA2dpConnectionStatus = MediaCommonData.getMediaCommonData()
                        .getIpodA2dpConnectionStatus(mUsbPortId);
                TraceLog.log(Log.INFO, Constants.TAG, "ipodA2dpConnectionStatus:" + ipodA2dpConnectionStatus);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_CONN_STATUS_IPOD_A2DP_STATUS,
                        mCurrentIpodId);
                if (ipodA2dpConnectionStatus == Constants.IpodA2DpConnectionStatus.CONNECTED) {
                    MediaServiceManager.getMediaServiceManager().notifyA2dpConnectionStatus(mUsbPortId,
                            Constants.IpodA2DpConnectionStatus.DISCONNECTED);
                }
                requestIndexingStatus(mUsbPortId, Constants.IndexingRequest.REQ_INDEX_SET);
                MediaServiceManager.getMediaServiceManager().deviceDetached(deviceConnectionInfo);
                mDeviceName = null;
                if (mSourceNotifications != null) {
                    MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON, VOLUME_GROUP_ENTERTAINMENT);
                    MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
                }
                mCurrentIpodId = 0;
                TraceLog.log(Log.INFO, Constants.TAG, "mCurrentIpodId reset");
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_DEVICE_NAME,
                    "notifyConnectionStatus: " + mDeviceName);
        } else {
            if (ipodDevice != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_CONN_STATUS_PORT_NOT_MATCH,
                        new Integer[]{mSourceType, ipodDevice.getIpodPort()});
            } else {
                TraceLog.log(Log.INFO, TAG, "notifyConnectionStatus ipodDevice is null");
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method request indexing status
     * @param portNo : port information
     * @param requestType : get or set indexing status
     */
    private void requestIndexingStatus(String portNo, int requestType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_REQ_INDX_STS,
                "portNo:" + portNo + "requestType:" + requestType);
        if (!TextUtils.isEmpty(portNo)) {
            mMediaIpodInterface.requestIndexingStatus(portNo, requestType);
        } else {
            TraceLog.log(Log.WARN, TAG, "requestIndexingStatus port number is empty ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass play status notification to client.
     * @param playStatus : play status
     * @param usbPort : usb port number
     */
    public void notifyPlayStatus(int playStatus, int usbPort) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_PLAY_STATUS,
                playStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_PLAY_PORT,
                usbPort);
        TraceLog.log(Log.INFO, TAG, "Notify play status: " + playStatus);
        boolean isKeySenseEntertainmentMuted
                = MediaServiceManager.getMediaServiceManager().isKeySenseEntertainmentMuted();
        int currentPlayStatus = Constants.PlayStatus.PAUSE;
        if (playStatus == Constants.PlayStatus.PLAY) {
            if (isKeySenseEntertainmentMuted) {
                mPlayStatus = false;
                pause();
            } else {
                currentPlayStatus = Constants.PlayStatus.PLAY;
                mPlayStatus = true;
            }
        } else {
            mPlayStatus = false;
        }
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyPlayStatus(currentPlayStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "Siri eye free mode");
            String activeUsbPortInMedia = MediaCommonData.getMediaCommonData().getCurrentActiveUsbPortId(mSourceType);
            String activeDevicePortInPlatform = String.valueOf(usbPort);
            boolean siriActivatedForDevice = isSiriActivatedForSource();
            if (TextUtils.equals(activeUsbPortInMedia, mUsbPortId)
                    && TextUtils.equals(activeUsbPortInMedia, activeDevicePortInPlatform)
                    && mSourceType == mMediaConnectionManager.getSourceType(activeDevicePortInPlatform)
                    && mPlayStatus && siriActivatedForDevice) {
                MediaServiceManager.getMediaServiceManager().switchSource(mSourceType);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_SIRI_EYES_FREE_MODE_REQUESTED_SOURCE,
                        mSourceType);
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid port number");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_CONN_STATUS_PORT_NOT_MATCH,
                        new Integer[]{playStatus, usbPort});
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass repeat status notification to client.
     * @param repeatStatus : repeat status
     */
    public void notifyRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_REPEAT_STATUS,
                repeatStatus);
        TraceLog.log(Log.INFO, TAG, "Notify repeat status: " + repeatStatus);
        mRepeatStatus = repeatStatus;
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyRepeatStatus(mRepeatStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass progress info  notification to client.
     * @param trackMSoffset : track progress.
     * @param trackDuration : track duration.
     */
    public void notifySeekChange(int trackMSoffset, int trackDuration) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            TraceLog.log(Log.INFO, TAG, "notifySeekChange"
                    + trackMSoffset + ":" + trackDuration);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_SEEK_CHANGE,
                    new Integer[]{trackMSoffset, trackDuration});
            mSourceNotifications.notifyProgressUpdate(trackMSoffset, trackDuration);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass shuffle status notification to client.
     * @param shuffleStatus : shuffle status
     */
    public void notifyShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_SHUFFLE_STATUS,
                shuffleStatus);
        TraceLog.log(Log.INFO, TAG, "Notify shuffle status: " + shuffleStatus);
        mShuffleStatus = shuffleStatus;
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyShuffleStatus(mShuffleStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass ipod media list notification to client.
     * @param browseList : media list
     */
    public void notifyOnGettingListSuccess(BrowseList browseList) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyCategoryListItems(browseList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass search list notification to client.
     * @param searchList : search list data
     */
    public void notifyOnGettingSearchListSuccess(BrowseList searchList) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyCategoryListItems(searchList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass error notification to client.
     * @param ipodErrorStatus : error status
     */
    public void notifyError(int ipodErrorStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_ERR, ipodErrorStatus);
        if (mSourceNotifications != null) {
            switch (ipodErrorStatus) {
                case IpodServiceConstants.IpodErrorStatus.STOP_STATE:
                    mSourceNotifications.notifyError(Constants.ErrorStatus.STOP_STATE_ERROR);
                    clearIpcAudioOnError();
                    break;
                case IpodServiceConstants.IpodErrorStatus.NO_ERROR:
                    TraceLog.log(Log.INFO, Constants.TAG, "NO_ERROR");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_NO_ERR);
                    mSourceNotifications.notifyError(Constants.ErrorStatus.NO_ERROR);
                    break;
                case IpodServiceConstants.IpodErrorStatus.UNKNOWN_ERROR:
                case IpodServiceConstants.IpodErrorStatus.CONNECT_ERROR:
                    mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_ERROR);
                    mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
                    break;
                default:
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NOTIFY_ERR_DEFAULT);
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass track changes notification to client.
     * @param ipodTrackInfo : ipod Track Info
     */
    public void notifyTrackChange(TrackInfo ipodTrackInfo) {
        TraceLog.entryLog();
        mTrackInfo = ipodTrackInfo;
        if (mSourceNotifications != null) {
            if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.READING
                    && mIsSourceReady) {
                mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
                MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_OFF,
                        VOLUME_GROUP_ENTERTAINMENT);
                MediaAudioManager.getInstance().requestChangeMuteState(MUTE_OFF);
                mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
                mSourceNotifications.notifyShuffleStatus(mShuffleStatus);
                mSourceNotifications.notifyRepeatStatus(mRepeatStatus);
                TraceLog.log(Log.INFO, TAG, "notifySourceStateInfo: " + mSourceStateInfo.getSourceStatus());
            }
            mSourceNotifications.notifyTrackChange(ipodTrackInfo);
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                MediaIpcSrvManager.getInstance().setSeekStatus(Constants.SeekStatus.SEEK_STOP);
            }
            showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, ipodTrackInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass indexing notification.
     * @param status : indexing status
     */
    public void notifyIndexingStatus(MediaIndexingStatus status) {
        TraceLog.entryLog();
        if (status != null && mMediaConnectionManager
                .getSourceType(String.valueOf(status.getPort())) == mSourceType) {
            mMediaIndexingStatus = status;
            if (mSourceNotifications != null) {
                mSourceNotifications.notifyIndexingStatus(status);
            }
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "notifyIndexingStatus port not matching" + mSourceType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass cover art notification.
     * @param coverArtPath : Cover art path.
     */
    public void notifyArtWorkChange(String coverArtPath) {
        TraceLog.entryLog();
        synchronized (mAlbumArtSyncObject) {
            if (mSourceNotifications != null) {
                TraceLog.log(Log.INFO, TAG, "artWorkPath:" + coverArtPath);
                mCoverArtPath = null;
                if (coverArtPath != null) {
                    Bitmap bitmap = BitmapFactory.decodeFile(coverArtPath);
                    if (bitmap != null) {
                        TraceLog.log(Log.INFO, TAG, "Writing Album Art iPod");
                        mCoverArtPath = saveImage(bitmap);
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "IpodManager coverArtPath is null");
                }
                TraceLog.log(Log.INFO, TAG, "Album Art path" + mCoverArtPath);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_SAVE_IMG_ALBUM_ART_PATH,
                        mCoverArtPath);
                mSourceNotifications.notifyArtWorkChange(mCoverArtPath);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify A2dp connection status
     * @param status : A2dp connection status
     * @param usbPort : A2dp connected usb port
     */
    public void notifyA2dpConnectionStatusChange(int status, int usbPort) {
        TraceLog.entryLog();
        //Handle A2dp connection status in any one ipod manager object
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NTFY_A2DP_CONN_STATUS, status);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_NTFY_A2DP_CONN_PORT, usbPort);
        String portId = Constants.EMPTY_STRING;
        if (usbPort != Constants.INVALID_VALUE) {
            portId = String.valueOf(usbPort);
        }
        TraceLog.log(Log.INFO, Constants.TAG, "A2dpconnection status : " + status);
        TraceLog.log(Log.INFO, Constants.TAG, "A2dpconnection usb port : " + usbPort);
        if (TextUtils.equals(mUsbPortId, portId)
                && mSourceType == mMediaConnectionManager.getSourceType(portId)) {
            MediaServiceManager.getMediaServiceManager().notifyA2dpConnectionStatus(portId, status);
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "notifyA2dpConnectionStatusChange"
                    + " port not matching" + mSourceType + usbPort);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the current track list items
     * @param browseList : Browse list
     */
    public void notifyCurrentTrackListItems(BrowseList browseList) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyCurrentTrackListItems(browseList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify that the current play list is changed
     */
    public void notifyCurrentPlayListChanged() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyCurrentPlayListChanged();
            TraceLog.log(Log.INFO, TAG, "notifyCurrentPlayListChanged");
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "SourceNotifications is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle resume action from AMM
     */
    @Override
    public void resume() {
        TraceLog.entryLog();
        if (mConnectionStatus != IpodServiceConstants.IpodConnectionStatus.CONNECTED) {
            MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON,
                    VOLUME_GROUP_ENTERTAINMENT);
            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method checks current connection status of iPod
     */
    private void checkIpodStatus() {
        TraceLog.entryLog();
        mConnectionStatus = IpodServiceConstants.IpodConnectionStatus.DISCONNECT;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        mIpodList = mMediaIpodInterface.getIpodDeviceList();
        if (!mIpodList.isEmpty()) {
            TraceLog.log(Log.INFO, TAG, "iPod: iPod is connected" + mIpodList.toString());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_CHK_IPOD_LIST, mIpodList.size());
            for (MediaIpodDevice ipodDevice : mIpodList) {
                String portId = String.valueOf(ipodDevice.getIpodPort());
                if (mUsbPortId.equals(portId)
                        && mSourceType == mMediaConnectionManager.getSourceType(portId)) {
                    mConnectionStatus = IpodServiceConstants.IpodConnectionStatus.CONNECTED;
                    mSourceStateInfo.setSourceStatus(Constants.SourceState.READING);
                    TraceLog.log(Log.INFO, TAG, "checkIpodStatus setSourceStatus: "
                            + mSourceStateInfo.getSourceStatus());
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_CHK_IPOD_STATUS_SRC_STATUS,
                            mSourceStateInfo.getSourceStatus());
                    mCurrentIpodId = ipodDevice.getIpodDeviceId();
                    break;
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Ipod list empty");
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_CHK_IPOD_LIST_EMPTY, "Ipod list empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method maps ipod connect status to HMI connect status.
     * @param connectionStatus : iPod Connection status
     * @return int : Connection status.
     */
    private int mapIpodConnectStatus(int connectionStatus) {
        TraceLog.entryLog();
        int ipodConnectStatus = Constants.ConnectionStatus.DISCONNECTED;
        switch (connectionStatus) {
            case IpodServiceConstants.IpodConnectionStatus.CONNECTED:
            case IpodServiceConstants.IpodConnectionStatus.CONNECTED_DB_EMPTY:
                ipodConnectStatus = Constants.ConnectionStatus.CONNECTED;
                break;
            case IpodServiceConstants.IpodConnectionStatus.DISCONNECT:
            case IpodServiceConstants.IpodConnectionStatus.CONNECT_FAIL:
            case IpodServiceConstants.IpodConnectionStatus.UNINITIALISED:
                ipodConnectStatus = Constants.ConnectionStatus.DISCONNECTED;
                break;
            default:
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_MAP_IPOD_CONN_STATUS_DEFAULT);
                break;
        }
        TraceLog.exitLog();
        return ipodConnectStatus;

    }

    /**
     * @brief Method to start play after delay
     */
    private void notifyReady() {
        TraceLog.entryLog();
        mIsSourceReady = true;
        mIsIpodDeviceSelected = selectIpodSource(mCurrentIpodId);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_START_IPOD_SRC_READY, mIsIpodDeviceSelected);
        if (mIsIpodDeviceSelected) {
            executeStartPlaySequence(mCurrentIpodId);
        }
        mMediaIpodInterface.getCurrentTrackInfo();
        mRepeatStatus = mMediaIpodInterface.getRepeatStatus();
        mShuffleStatus = mMediaIpodInterface.getShuffleStatus();
        mPlayStatus = mMediaIpodInterface.getPlayStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Function that saves image on the file system
     * @param bitmap : generated bitmap
     * @return String: image path
     * @exception FileNotFoundException : If file/directory creation is not successful
     *                                    then this exception is thrown.
     * @exception IOException           : If there was an error in streaming to a file
     *                                    this exception is thrown.
     */
    private String saveImage(Bitmap bitmap) {
        TraceLog.entryLog();
        String coverArtPath = null;
        if (bitmap != null) {
            Bitmap lowBitmap = bitmap;
            File directory = new File(mContext.getFilesDir().getPath()
                    + Constants.PATH_DELIMITER + Constants.MEDIA_COVER_ART_DIR);
            if (!directory.exists()) {
                TraceLog.log(Log.INFO, TAG, "creating new directory iPod");
                directory.mkdirs();
            }
            File tempMediaFile = new File(directory, Constants.MEDIA_COVER_ART_TEMP);
            File mediaFile = new File(directory, Constants.MEDIA_COVER_ART);
            try (FileOutputStream stream = new FileOutputStream(tempMediaFile)) {
                lowBitmap.compress(Bitmap.CompressFormat.JPEG, Constants.ALBUM_ART_QUALITY,
                        stream);
            } catch (FileNotFoundException e) {
                TraceLog.exceptionLog("FileNotFoundException", e);
            } catch (IOException e) {
                TraceLog.exceptionLog("IOException", e);
            }
            try {
                Files.move(tempMediaFile.toPath(), mediaFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                TraceLog.exceptionLog("IOException", e);
            }
            //changing to uri for sharing the internal file
            Uri contentUri = getUriForFile(mContext, Constants.MEDIA_AUTHORITY_FILE_PROVIDER, mediaFile);
            coverArtPath = getAlbumArtUriPath(mContext, contentUri);
            TraceLog.log(Log.INFO, TAG, "Album Art path iPod" + coverArtPath);
        } else {
            TraceLog.log(Log.INFO, TAG, "Error creating bitmap");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "IpodManager saveImage bitmap");
        }
        TraceLog.exitLog();
        return coverArtPath;
    }

    /**
     * @brief Method to album art uri path.
     * @param context : current context.
     * @param uri : file uri.
     * @return album art uri path of the current song.
     */
    private String getAlbumArtUriPath(Context context, Uri uri) {
        TraceLog.entryLog();
        String coverArtUriPath = null;
        if (context != null && uri != null) {
            context.grantUriPermission(Constants.MEDIA_PACKAGE_NAME, uri,
                    FLAG_GRANT_READ_URI_PERMISSION);
            context.grantUriPermission(Constants.MEDIA_WIDGET_PACKAGE_NAME,
                    uri, FLAG_GRANT_READ_URI_PERMISSION);
            coverArtUriPath = uri.toString();
        }
        TraceLog.exitLog();
        return coverArtUriPath;
    }

    /**
     * @brief Method to start connection wait timer
     */
    private void startConnectionWaitTimer() {
        TraceLog.entryLog();
        if (mConnectionStatus != IpodServiceConstants.IpodConnectionStatus.CONNECTED) {
            mConnectionWaitTimerStarted = true;
            mConnectionWaitTimeoutHandler.removeCallbacks(mConnectionWaitTimeoutAction);
            mConnectionWaitTimeoutHandler.postDelayed(mConnectionWaitTimeoutAction, CONNECTION_WAIT_TIMEOUT);
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Ipod connection status connected");
            serviceConnectionInitialize();
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize service connection
     */
    private void serviceConnectionInitialize() {
        TraceLog.entryLog();
        if (mMediaServiceConnection != null && !mIsServiceInitialized) {
            mIsServiceInitialized = true;
            mMediaServiceConnection.onServiceInitialized(mServiceType);
            TraceLog.log(Log.INFO, Constants.TAG, "Service connection initialized");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start Reading timer
     */
    private void startReadingTimer() {
        TraceLog.entryLog();
        mStartupDelayHandler.removeCallbacks(mStartupDelayAction);
        mStartupDelayHandler.postDelayed(mStartupDelayAction, POP_UP_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the track name according to the metadata information
     * @param trackInfo : Current Track information
     * @return String : Track name of playing song.
     */
    private String getTrackName(TrackInfo trackInfo) {
        TraceLog.entryLog();
        String trackName = null;
        if (trackInfo != null && trackInfo.getMediaMetaData() != null) {
            trackName = trackInfo.getMediaMetaData().getAlbumSongName();
            TraceLog.log(Log.INFO, TAG, "trackName BEFORE  : " + trackName);
            if (trackName == null || trackName.equals(DEFAULT_METADATA_VALUE) || trackName.equals(EMPTY_STRING)) {
                trackName = handleIpcSongTitleNotAvailable(trackName);
            }
        }
        TraceLog.log(Log.INFO, TAG, " AFTER  trackName :" + trackName);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_GET_TRACK_NAME, trackName);
        TraceLog.exitLog();
        return trackName;
    }

    /**
     * @brief Method to get the artist name according to the metadata information
     * @param trackInfo : Current Track information
     * @return String : Artist name of playing song.
     */
    private String getArtistName(TrackInfo trackInfo) {
        TraceLog.entryLog();
        String artistName = null;
        if (trackInfo != null && trackInfo.getMediaMetaData() != null) {
            artistName = trackInfo.getMediaMetaData().getArtist();
            TraceLog.log(Log.INFO, TAG, "artistName BEFORE  : " + artistName);
            if (artistName == null
                    || artistName.equals(DEFAULT_METADATA_VALUE)
                    || artistName.equals(EMPTY_STRING)) {
                if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                    artistName = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.cluster_unknown_text);
                    TraceLog.log(Log.INFO, TAG, "artistName " + artistName);
                } else {
                    artistName = DEFAULT_METADATA_VALUE;
                }
            }
        }
        TraceLog.log(Log.INFO, TAG, " AFTER  artistName :" + artistName);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_GET_ARTIST_NAME, artistName);
        TraceLog.exitLog();
        return artistName;
    }

    /**
     * @brief Function to get info code
     * @return int : info code
     */
    private int getInfoCode() {
        TraceLog.entryLog();
        int infoCode = IpcManagerConstants.MediaInfoCode.IPOD;
        if (mMediaConfigManager != null && mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
            infoCode = (mSourceType == Constants.SourceType.USB1)
                    ? IpcManagerConstants.MediaInfoCode.USB1
                    : IpcManagerConstants.MediaInfoCode.USB2;
        }
        TraceLog.log(Log.INFO, TAG, "infoCode--->  : " + infoCode);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_GET_INFOCODE, infoCode);
        TraceLog.exitLog();
        return infoCode;
    }

    /**
     * @brief Function to show Ipc information
     * @param notificationType : notification type
     * @param trackInfo : track info
     */
    private void showIpcInfo(int notificationType, TrackInfo trackInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_SHOW_IPC_INFO_CALLED);
        if (mSourceNotifications != null && mMediaConfigManager != null) {
            int infoCode = getInfoCode();
            int sourceStatus = getSourceStateInfo().getSourceStatus();
            if (sourceStatus == Constants.SourceState.DEVICE_DISCONNECTED) {
                if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                    String noDevice = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.cluster_no_device_text);
                    MediaIpcSrvManager.getInstance().notifyAudioStatus(infoCode, noDevice);
                } else {
                    MediaIpcSrvManager.getInstance().notifyAudioStatus(infoCode);
                }
            } else if (getSourceStateInfo().getSourceStatus() == Constants.SourceState.NO_MEDIA_FILES) {
                if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                    String noFile = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.cluster_no_file_text);
                    MediaIpcSrvManager.getInstance().notifyAudioStatus(infoCode, noFile);
                } else {
                    MediaIpcSrvManager.getInstance().notifyAudioStatus(infoCode);
                }
            } else if (notificationType == Constants.IpcNotificationType.IPC_TRACK) {
                sendIpcTrackInfoForVehicleModel(infoCode, trackInfo);
            } else {
                MediaIpcSrvManager.getInstance().notifyAudioStatus(infoCode);
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_SHOW_IPC_INFO,
                    new Integer[]{sourceStatus, infoCode, notificationType});
            TraceLog.log(Log.INFO, TAG, "getSourceStatus()-->"
                    + sourceStatus + "notificationType-->"
                    + notificationType + "infoCode-->"
                    + infoCode);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to send track info for different vehicle model
     * @param infoCode : info code of bt
     * @param trackInfo : trackinfo
     */
    private void sendIpcTrackInfoForVehicleModel(int infoCode, TrackInfo trackInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_SND_IPC_TRACK_INFO);
        if (mSourceNotifications != null && mMediaConfigManager != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                String sourceName = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.cluster_ipod_text);
                MediaIpcSrvManager.getInstance().notifyAudioStatus(infoCode, sourceName,
                        getArtistName(trackInfo), getTrackName(trackInfo));
            } else {
                MediaIpcSrvManager.getInstance().notifyAudioStatus(infoCode, getTrackName(trackInfo));
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to handle ipc song title not available
     * @param trackName : track name
     * @return string : track name based on vehicle model
     */
    private String handleIpcSongTitleNotAvailable(String trackName) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_HNL_IPC_TRACK_TLE_NOT_AVL);
        if (mMediaConfigManager != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                trackName = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.cluster_unknown_text);
                TraceLog.log(Log.INFO, TAG, "trackName " + trackName);
            } else {
                trackName = null;
            }
        }
        TraceLog.exitLog();
        return trackName;
    }

    /**
     * Method to clear ipc audio in error state
     */
    private void clearIpcAudioOnError() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_IPOD_MGR_CLR_IPC_AUDIO);
        if (mMediaConfigManager != null && mSourceNotifications != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels()) && mESystemState != null
                    && mESystemState == ESystemState.FULL) {
                MediaIpcSrvManager.getInstance().notifyClearAudio();
            } else if (!mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                MediaIpcSrvManager.getInstance().notifyClearAudio();
            } else {
                TraceLog.log(Log.INFO, TAG, "clearIpcAudioOnError else case not handled");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if siri activated for the current device.
     * @return true if activated else returns false.
     */
    public boolean isSiriActivatedForSource() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return MediaPhoneServiceManager.getInstance()
                .isSiriActivatedForDevice(mSourceType);
    }
}