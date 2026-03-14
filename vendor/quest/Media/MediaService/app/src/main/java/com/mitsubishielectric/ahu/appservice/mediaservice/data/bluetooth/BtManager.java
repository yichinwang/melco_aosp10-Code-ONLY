/**
 * @file        BtManager.java
 * @brief       This file contains the implementation of BtManager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.bluetooth;

import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_OFF;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_ON;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.VOLUME_GROUP_ENTERTAINMENT;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.CONVERT_EPOC_TO_SECONDS;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_METADATA_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE_FLOAT;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.MAX_ELAPSED_TIME;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.SystemClock;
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
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.lib.btserviceinterface.BtDeviceStatus;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceCallBacks;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceInterface;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Collections;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief Class for handling BtManger functionalities.
 */
public class BtManager implements ISourceBase, ISourceBase.ISourceBrowse {

    /**
     * BTA service package name
     */
    private static final String
            TAG_BT_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.btservice";

    /**
     * BTA service class name
     */
    private static final String TAG_BT_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.btservice.BtService";

    /**
     * Constant for EMPTY_STRING
     */
    private static final String EMPTY_STRING = "";

    /**
     * Constant for A2DP profile
     */
    private static final int BT_PROFILE_A2DP = 0x08;

    /**
     * Constant for HFP profile
     */
    private static final int BT_PROFILE_HFP = 0x01;

    /**
     * Member variable for storing instance of MediaBtInterface.
     */
    private MediaBtInterface mBtInterface;

    /**
     * Member variable for storing context.
     */
    private Context mContext;

    /**
     * Member variable for keeping the instance of intent.
     */
    private Intent mIntent;

    /**
     * Member variable for keeping instance of ISourceNotifications.
     */
    private ISourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of IBtServiceInterface.
     */
    private IBtServiceInterface mIBtServiceInterface;

    /**
     * Member variable for keeping the instance of IBtServiceListener.
     */
    private IBtServiceListener mIBtServiceListener;

    /**
     * Member variable for keeping the instance of IBtServiceCallBacks.
     */
    private IBtServiceCallBacks mIBtServiceCallBacks;

    /**
     * Member variable for keeping the instance of SourceStateInfo.
     */
    private SourceStateInfo mSourceStateInfo;

    /**
     * Member variable for keeping the instance of IServiceConnection.
     */
    @Nullable
    private IServiceConnection mServiceConnection;

    /**
     * Member variable for keeping the timer object.
     */
    private Timer mTimer;

    /**
     * Member variable for keeping the timer task object.
     */
    private TimerTask mTimerTask;

    /**
     * Member variable for keeping the timer task handler object.
     */
    private Handler mTimerTaskHandler = new Handler();

    /**
     * Handler object for requesting play method after receiving device connected.
     */
    private Handler mBtConnectionHandler = new Handler();

    /**
     * Member variable for keeping the BT source switch status.
     */
    private boolean mBtSource = false;

    /**
     * Member variable for keeping the track change event.
     */
    private boolean mShowPressPlayMessage = false;

    /**
     * Member variable for keeping the BTA device connection status.
     */
    private int mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;

    /**
     * Member variable to set the Btservice init status
     */
    private boolean mIsBtSeviceInitialized = false;

    /**
     * Member variable for keeping the device connection info.
     */
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the start epoc time in seconds.
     */
    private double mStartEpoc = INVALID_VALUE_FLOAT;

    /**
     * Member variable for keeping the play status.
     */
    private int mPlayStatus = Constants.PlayStatus.STOP;

    /**
     * Member variable for keeping the emergency call status.
     */
    private int mEmergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;

    /**
     * Member variable to keep seek info.
     */
    private SeekInfo mSeekInfo = null;

    /**
     *  Member variable for Bt Play.
     */
    private boolean mBtPlay = false;

    /**
     *  Member variable for Bt Play.
     */
    private boolean mBtPlayStarted = false;

    /**
     * Member variable for keeping ESystemState.
     */
    private ESystemState mESystemState;

    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    private final DatabaseManager mDatabaseManager = DatabaseManager.getDatabaseManager();

    /**
     * Member variable for keeping the singleton instance of MediaConfigManager
     */
    private MediaConfigManager mMediaConfigManager = MediaConfigManager.getInstance();

    /**
     *  Member variable for synchronizing the mStartEpoc variable accessing.
     */
    private final Object mStartEpocSyncObject = new Object();

    /**
     * Variable to store the bt play timer
     */
    private Timer mBtPlayTimer = null;

    /**
     * Variable to keep the Track information
     */
    private TrackInfo mTrackInfo = null;

    /**
     * Source source info.
     */
    private boolean mIsBtForceChangeRequested = false;

    /**
     * @brief Service connected callback
     */
    private ServiceConnection mBtServiceConnection = new ServiceConnection() {
        /**
         * @brief Call back method onServiceConnected, for bind service call
         * @param name component name
         * @param service service
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.log(TAG, "onServiceConnected: Service connection success ");
            mIBtServiceCallBacks = IBtServiceCallBacks.Stub.asInterface(service);
            try {
                mIBtServiceCallBacks.registerAsyncConnection(mIBtServiceListener);
                mIBtServiceInterface = mIBtServiceCallBacks.getSyncConnection();
                TraceLog.log(TAG, "onServiceConnected: Service connection success ");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_ON_SRV_CNCT_SRV_SUCCESS);
                mBtInterface.initializeBtInterface(mIBtServiceInterface);
                if (mIBtServiceInterface.isBtServiceReady()) {
                    notifyBtServiceReady();
                } else {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_ON_SRV_CNCT_SRV_NOT_READY);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("onServiceConnected RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_MGR_ON_SRV_CNCT_RUNTIME_EXCEPTION, e.getMessage());
            }
        }

        /**
         * @brief Call back method onServiceDisconnected
         * @param name : component name
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(TAG, "onServiceDisconnected: Service disconnection success ");
            try {
                mIBtServiceCallBacks.unRegisterAsyncConnection(mIBtServiceListener);
                mIBtServiceInterface = null;
                TraceLog.log(TAG, "onServiceDisconnected: Service disconnection success ");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_SRV_ON_SRV_DCNCT_DISCONN_SUCCESS);
                if (mServiceConnection != null) {
                    mServiceConnection.onServiceDeinitialized(Constants.ServiceType.BTA);
                    mIsBtSeviceInitialized = false;
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("onServiceDisconnected RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_MGR_ON_SRV_DCNCT_RUNTIME_EXCEPTION, e.getMessage());
            }
        }
    };

    /**
     * Variable to store the current device id.
     */
    private String mDeviceId = Constants.EMPTY_STRING;

    /**
     * Variable to store the current activedevice id.
     */
    private String mActiveDeviceId;

    /**
     * Variable to define bt device connection auto play action.
     */
    private final Runnable mBtConnectionPlayAction = () -> {
        if (mIsBtForceChangeRequested) {
            mActiveDeviceId = mDeviceId;
            mIsBtForceChangeRequested = false;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_BT_CONNECTION_HANDLER_PLAY,
                "activeDeviceId :" + mActiveDeviceId + " deviceId :"
                        + mDeviceId + " connectionStatus :" + mConnectionStatus);
        mBtSource = true;
        play();
    };

    /**
     * @brief BtManager constructor.
     */
    public BtManager() {
        mSourceStateInfo = new SourceStateInfo(Constants.SourceType.BTA);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mBtInterface = new MediaBtInterface();
        mIBtServiceListener = new MediaBtListener(this);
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
     * @brief API to get BT connection status
     * @param context : application context
     * @return int : current connection status
     */
    @Override
    public int getConnectionStatus(Context context) {
        TraceLog.entryLog();
        mConnectionStatus = mBtInterface.getConnectionStatus();
        TraceLog.exitLog();
        return mConnectionStatus;
    }

    /**
     * @brief Function to get album art path
     * @return String : Album art path
     */
    @Override
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtInterface.getCurrentAlbumArt();
    }

    /**
     * @brief Function to get category list size.
     * @param browseContext : Browse context
     * @return int : Number of songs.
     */
    @Override
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtInterface.getCategoryListSize(browseContext);
    }

    /**
     * @brief Function to get category list item
     * @param browseFilter : Filter for browse list
     */
    @Override
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mBtInterface.getCategoryListItems(browseFilter);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get folder list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of folder list
     */
    @Override
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        // Interface only for Usb browse
        TraceLog.exitLog();
        return Constants.DEFAULT_INT_VALUE_ZERO;
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    @Override
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return Constants.DEFAULT_INT_VALUE_ZERO;
    }

    /**
     * @brief Function to get folder list
     * @param browseFilter : Filter for browse list
     */
    @Override
    public void getFolderItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        // Interface only for Usb browse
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
        mBtInterface.getCurrentTrackListItems(startIndex, count);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get search items
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : item size
     */
    @Override
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtInterface.getSearchItemSize(searchString, categoryType);
    }

    /**
     * @brief This function is to get search character candidates
     * @return String :  search character candidates
     */
    @Override
    public String getSearchCharacterCandidates() {
        return Constants.CHARACTERS;
    }

    /**
     * @brief Function to get ABC index
     * @return List : List of ABC index
     */
    @Override
    public List<AbcSectionIndex> getAbcIndexTable() {
        TraceLog.entryLog();
        // Interface only for Usb browse
        TraceLog.exitLog();
        return Collections.emptyList();
    }

    /**
     * @brief Function which informs service the browse has exited
     */
    @Override
    public void exitBrowse() {
        TraceLog.entryLog();
        mBtInterface.exitBrowse();
        TraceLog.exitLog();
    }

    /**
     * @brief Function which informs service the list has exited
     */
    @Override
    public void exitList() {
        TraceLog.entryLog();
        mBtInterface.exitList();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get root folder size based on number of partitions
     * @return int : partition size
     */
    @Override
    public int getRootFolderListSize() {
        //getRootFolderListSize API is not supported for BT.
        return 0;
    }

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    @Override
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        //selectRootFolderItem API is not supported for BT.
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    @Override
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        //isCurrentPlayingList API is not supported for BT.
        return true;
    }

    /**
     * @brief function to forcestop Sources.
     */
    @Override
    public void forceStopService() {
        TraceLog.entryLog();
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        mBtInterface.forceStopService();
        mIsBtSeviceInitialized = false;
        mBtConnectionHandler.removeCallbacks(mBtConnectionPlayAction);
        mIsBtForceChangeRequested = MediaServiceManager.getMediaServiceManager()
                .getLastSourceOnServiceInit() == Constants.SourceType.BTA;
        TraceLog.exitLog();
    }

    /**
     * @brief Method which is used to update the elapsed time to DB
     */
    @Override
    public float updateElapsedTimeToDb() {
        TraceLog.entryLog();
        float elapsedTime;
        synchronized (mStartEpocSyncObject) {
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
                        new Integer[]{(int) endEpoc, (int) mStartEpoc, (int) dbElapsedTime, (int) elapsedTime});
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
     * @brief Function to play track selected from browse list.
     * @param itemContext : Browse context
     */
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        if (mBtInterface != null) {
            mBtInterface.playUsingContext(itemContext);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager playUsingContext MediaBtInterface ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when a USB is attached
     * @param serialNumber : Serial number of device
     */
    @Override
    public void deviceAttached(String serialNumber) {
        TraceLog.entryLog();
        //deviceAttached API is not supported for BT.
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when a device is detached
     * @param serialNumber : Serial number of device
     */
    @Override
    public void deviceDetached(String serialNumber) {
        TraceLog.entryLog();
        int currentSource = MediaCommonData.getMediaCommonData().getCurrentSource();
        if (currentSource == Constants.SourceType.BTA && mSourceNotifications != null) {
            showIpcInfo(Constants.IpcNotificationType.IPC_DEFAULT, null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to execute press play message task.
     */
    private void taskExecution() {
        TraceLog.entryLog();
        if (mConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
            if (mBtSource) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_TASK_EXE_START);
                stopTimer();
                startTimer();
                mBtSource = false;
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_TASK_EXE_NOT_ON_SRC_SWITCH);
            }
        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_TASK_EXE_CONN_STS_DISCONN);
        }
        TraceLog.exitLog();
    }

    /**
     * Method is used to stop the timer task.
     */
    private void stopTimer() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_STOP_TMR);
        mShowPressPlayMessage = false;
        if (mTimerTaskHandler != null) {
            mTimerTaskHandler.removeCallbacks(null);
        }
        if (mTimer != null) {
            mTimerTask.cancel();
            mTimer.cancel();
            mTimer.purge();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "BtManager stopTimer timer ");
        }
        TraceLog.exitLog();
    }

    /**
     * Method is used to start the timer task.
     */
    private void startTimer() {
        TraceLog.entryLog();
        mTimer = new Timer();
        mTimerTask = new TimerTask() {
            public void run() {
                mTimerTaskHandler.post(() -> {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_START_TMR_PRESS_PLAY,
                            "mShowPressPlayMessage " + mShowPressPlayMessage + "mPlayStatus " + mPlayStatus);
                    if (mConnectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                        cancel();
                        stopTimer();
                    } else if (!mShowPressPlayMessage && mPlayStatus != Constants.PlayStatus.PLAY) {
                        mShowPressPlayMessage = true;
                        notifyError(Constants.ErrorStatus.PRESS_PLAY_MESSAGE);
                    } else {
                        cancel();
                        stopTimer();
                        int errorStatus = getErrorStatus();
                        notifyError(errorStatus);
                        if (errorStatus == Constants.ErrorStatus.NO_ERROR
                                && mPlayStatus != Constants.PlayStatus.PLAY) {
                            TrackInfo trackInfo = getCurrentTrackInfo();
                            showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, trackInfo);
                        }
                    }
                });
            }
        };
        mTimer.schedule(mTimerTask, 2000, 5000);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play media files from BT.
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        if ((mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL)
                || (mSourceStateInfo.getSourceStatus() == Constants.SourceState.A2DP_CONNECTION_ERROR)
                || (mSourceStateInfo.getSourceStatus() == Constants.SourceState.DEVICE_DISCONNECTED)) {
            TraceLog.log(Log.INFO, TAG, "EIS Abnormal State or A2dp error");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_PLAY_EIS_STATE_ABNORMAL);
            return;
        }
        if (mBtInterface != null) {
            if (TextUtils.equals(mDeviceId, mActiveDeviceId)
                    && (!mBtConnectionHandler.hasCallbacks(mBtConnectionPlayAction))) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_PLAY);
                mBtPlay = true;
                mBtPlayStarted = true;
                mBtInterface.play();
                mBtPlayTimer = new Timer();
                mBtPlayTimer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        mBtPlay = false;
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_BTPLAY);
                    }
                }, Constants.BT_DELAY_ON_PLAY);
                taskExecution();
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_PLAY_NOT_READY,
                        "DeviceId: " + mDeviceId + "ActiveDeviceId: " + mActiveDeviceId);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager play MediaBtInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to pause currently playing media
     */
    @Override
    public void pause() {
        TraceLog.entryLog();
        if (MediaCommonData.getMediaCommonData().getCurrentActiveAudioSourceId()
                != AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_PAUSE_CALL_ON_NO_CARPLAY);
            if (mBtInterface != null) {
                boolean playStatus = getPlayStatus();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_PAUSE_GET_PLAY_STATUS, playStatus);
                if (playStatus) {
                    mBtConnectionHandler.removeCallbacks(mBtConnectionPlayAction);
                    mBtInterface.pause();
                    stopTimer();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BtManager pause MediaBtInterface ");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, " Current active entertaiment is CarPlay pause not called");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to skip media
     * @param skipDirection : Direction to skip
     * @param skipCount : skip count
     */
    @Override
    public void skip(int skipDirection, int skipCount) {
        TraceLog.entryLog();
        if (mBtInterface != null) {
            AsyncTask.execute(() -> {
                for (int i = 0; i < skipCount; i++) {
                    mBtInterface.skip(skipDirection);
                }
            });
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager skip MediaBtInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : Required seek time
     */
    @Override
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        if (mBtInterface != null) {
            mBtInterface.jumpToPosition(seekTime);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager jumpToPosition MediaBtInterface ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current play status
     * @return boolean : current play status
     */
    @Override
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtInterface.getPlayStatus();
    }

    /**
     * @brief API to get current playback stop status
     * @return boolean : current playback stop status
     */
    @Override
    public boolean getPlaybackStopStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtInterface.getPlaybackStopStatus();
    }

    /**
     * @brief Function to get bt browse list completion status.
     * @return boolean : browse list completion status
     */
    @Override
    public boolean getBtBrowseListCompletionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtInterface.getBtBrowseListCompletionStatus();
    }

    /**
     * @brief API to get current source like RADIO_FM, USB, BTA, , AUX
     * @return int : current source ID
     */
    @Override
    public int getCurrentSource() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return Constants.SourceType.BTA;
    }

    /**
     * @brief Method will be called before switching to other source
     *        for stopping the BT source
     */
    @Override
    public void destroy() {
        TraceLog.entryLog();
        unBindService();
        mDeviceId = null;
        mActiveDeviceId = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Class initialisation logic will be handled here.
     * @param context : Context of application
     * @param serviceConnection : IServiceConnection interface.
     */
    @Override
    public void init(Context context, IServiceConnection serviceConnection) {
        TraceLog.entryLog();
        mContext = context;
        mServiceConnection = serviceConnection;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        if (mIBtServiceInterface == null) {
            startService();
            bindService();
        } else {
            mBtInterface.initBtServiceCallBacks();
            try {
                if (mIBtServiceInterface.isBtServiceReady()) {
                    notifyBtServiceReady();
                } else {
                    TraceLog.log(Log.INFO, TAG, "BtService is not ready");
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("init RemoteException: ", e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show function not available popup during emergency call.
     * @param moduleType : moduleType
     */
    @Override
    public void showEmergencyCallActivePopup(int moduleType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "showEmergencyCallActivePopup" + moduleType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_SHOW_EMERGENCY_CALL_POPUP, moduleType);
        if (mBtInterface != null) {
            mBtInterface.showEmergencyCallActivePopup(moduleType);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager showEmergencyCallActivePopup MediaBtInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for starting BT service.
     */
    public void startService() {
        TraceLog.entryLog();
        mIntent = new Intent(TAG_BT_SERVICE_PACKAGE_NAME);
        mIntent.setClassName(TAG_BT_SERVICE_PACKAGE_NAME, TAG_BT_SERVICE_CLASS_NAME);
        mContext.startService(mIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for binding BT service.
     */
    public void bindService() {
        TraceLog.entryLog();
        //Intent is created and then bind to the Bt service.
        TraceLog.log(Log.INFO, TAG, "binding to Bt service");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_SRV_BIND);
        mContext.bindService(mIntent, mBtServiceConnection, Context.BIND_AUTO_CREATE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind BT service.
     */
    public void unBindService() {
        TraceLog.entryLog();
        mContext.unbindService(mBtServiceConnection);
        mIsBtSeviceInitialized = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Source start logic will be handled here.
     * @param sourceNotifications : interface to notify class
     *        {@link com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager}
     */
    @Override
    public void start(ISourceNotifications sourceNotifications) {
        TraceLog.entryLog();
        mSourceNotifications = sourceNotifications;
        mBtSource = true;
        MediaCommonData.getMediaCommonData().setCurrentSource(Constants.SourceType.BTA);
        if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL) {
            TraceLog.log(Log.INFO, TAG, "EIS Abnormal State");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_START_EIS_STATE_ABNORMAL);
        }
        if (mSourceNotifications != null) {
            TraceLog.log(Log.INFO, TAG, "source status" + mSourceStateInfo.getSourceStatus());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_START_BTA_SOURCE_STATUS,
                    mSourceStateInfo.getSourceStatus());
            mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
        }
        MediaIndexingStatus indexingStatus = mBtInterface.getIndexingStatus();
        if (mSourceNotifications != null) {
            notifyIndexingStatus(indexingStatus);
        }
        if (mConnectionStatus == Constants.ConnectionStatus.CONNECTED
                && mSourceStateInfo.getSourceStatus() != Constants.SourceState.EIS_STATE_ABNORMAL
                && mSourceStateInfo.getSourceStatus() != Constants.SourceState.A2DP_CONNECTION_ERROR
                && mSourceStateInfo.getSourceStatus() != Constants.SourceState.DEVICE_DISCONNECTED) {
            TrackInfo trackInfo = getCurrentTrackInfo();
            notifyTrackChange(trackInfo);
        } else {
            showIpcInfo(Constants.IpcNotificationType.IPC_DEFAULT, null);
        }

        if (mSourceStateInfo.getSourceStatus() != Constants.SourceState.READY) {
            MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON, VOLUME_GROUP_ENTERTAINMENT);
            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
        } else {
            MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_OFF, VOLUME_GROUP_ENTERTAINMENT);
            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_OFF);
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
        if (state == EISState.Abnormal) {
            TraceLog.log(Log.INFO, TAG, "EIS Abnormal State");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_ON_EIS_STATE_CHANGE_EIS_STATE_ABNORMAL);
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
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_AUDIO_MODE_CHANGE, audioMode.name());
                if (audioMode == EAudioMode.Off) {
                    MediaIpcSrvManager.getInstance().notifyClearAudio();
                } else if (audioMode == EAudioMode.On && mTrackInfo != null) {
                    showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, mTrackInfo);
                } else {
                    TraceLog.log(Log.INFO, TAG, "onAudioModeChange invalid audioMode");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BtManager onAudioModeChange audioMode is null");
                TraceLog.log(Log.INFO, TAG, "BtManager onAudioModeChange audioMode is null ");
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
        mESystemState = eSystemState;
        TraceLog.log(Log.INFO, TAG, "eSystemState : " + eSystemState);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_SYSTM_STATE_CHANGE, eSystemState.name());
        if (mSourceNotifications != null && mMediaConfigManager != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels()) && mTrackInfo != null) {
                showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, mTrackInfo);
            } else if (eSystemState == ESystemState.IDLE) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_ON_SYSTM_STATE_CHANGE_IDLE_REQ_AUDIO_CHANGE);
                MediaIpcSrvManager.getInstance().notifyClearAudio();
            } else if ((mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())
                    || mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels()))
                    && (eSystemState == ESystemState.FULL && getPlaybackStopStatus())) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_ON_SYSTM_STATE_CHANGE_FULL_CLR_AUDIO);
                MediaIpcSrvManager.getInstance().notifyClearAudio();
            } else if (eSystemState == ESystemState.FULL) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_ON_SYSTM_STATE_CHANGE_FULL_REQ_AUDIO_CHANGE);
                onAudioModeChange(EAudioMode.On);
            } else {
                TraceLog.log(Log.INFO, TAG, "onSystemStateChange invalid eSystemState");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function will be called for stopping USB source
     */
    @Override
    public void stop() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_STOP);
            mSourceNotifications = null;
            mSeekInfo = null;
            pause();
            stopTimer();
            stopEpocTimer();
            mBtSource = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get shuffle status
     * @return int : shuffle status
     */
    @Override
    public int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtInterface.getShuffleStatus();
    }

    /**
     * @brief Function to set shuffle status.
     * @param shuffleStatus : Shuffle status
     */
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        if (mBtInterface != null) {
            mBtInterface.setShuffleStatus(shuffleStatus);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager setShuffleStatus MediaBtInterface ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get repeat status.
     * @return int : Repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtInterface.getRepeatStatus();
    }

    /**
     * @brief Method to get Device name
     * @return String : device name
     */
    @Override
    public String getDeviceName() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getDeviceName ");
        String deviceName = "";
        if (mDeviceConnectionInfo != null) {
            deviceName = mDeviceConnectionInfo.getDeviceName();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager getDeviceName mDeviceConnectionInfo ");
        }
        TraceLog.log(Log.INFO, TAG, "device name " + deviceName);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_GET_DEVICE_NAME_DEVICE_NAME,
                deviceName);
        TraceLog.exitLog();
        return deviceName;
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        if (mBtInterface != null) {
            mBtInterface.setRepeatStatus(repeatStatus);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager setRepeatStatus MediaBtInterface ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function that provides seek info
     * @param  seekInfo : the seek info
     */
    @Override
    public void seek(SeekInfo seekInfo) {
        TraceLog.entryLog();
        mSeekInfo = seekInfo;
        if (seekInfo != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                MediaIpcSrvManager.getInstance().setSeekStatus(seekInfo.getSeekStatus());
                if (seekInfo.getSeekStatus() == Constants.SeekStatus.SEEK_STOP) {
                    if (mTrackInfo != null) {
                        showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, mTrackInfo);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "seeking is ongoing");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "Invalid vehicle model");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager seekInfo");
        }
        if (mBtInterface != null) {
            mBtInterface.seek(seekInfo);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager seek MediaBtInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to cancel seek on call.
     */
    @Override
    public void cancelSeek() {
        TraceLog.entryLog();
        if (mSeekInfo != null && mSeekInfo.getSeekStatus() == Constants.SeekStatus.SEEK_START) {
            TraceLog.log(Log.WARN, TAG, "cancelSeek SeekStatus:" + mSeekInfo.getSeekStatus());
            TraceLog.log(Log.WARN, TAG, "cancelSeek SeekDirection:" + mSeekInfo.getSeekDirection());
            mSeekInfo.setSeekStatus(Constants.SeekStatus.SEEK_STOP);
            seek(mSeekInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get ISourceBrowse interface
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
     * @brief Function to get indexing status.
     * @return MediaIndexingStatus : Indexing status.
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtInterface.getIndexingStatus();
    }

    /**
     * @brief Method to get emergency call status.
     */
    @Override
    public int getEmergencyCallStatus() {
        TraceLog.entryLog();
        if (mBtInterface != null) {
            mEmergencyCallStatus = mBtInterface.getEmergencyCallStatus();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager getEmergencyCallStatus mBtInterface is null");
            TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus mBtInterface is null");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_GET_EMGNCY_CALL_STATUS, mEmergencyCallStatus);
        TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus" + mEmergencyCallStatus);
        TraceLog.exitLog();
        return mEmergencyCallStatus;
    }

    /**
     * @brief Function to get emergency call instant status
     */
    @Override
    public int getEmergencyCallInstantStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getEmergencyCallCurrentStatus" + mEmergencyCallStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_GET_EMGNCY_CALL_INSTANT_STATUS, mEmergencyCallStatus);
        TraceLog.exitLog();
        return mEmergencyCallStatus;
    }

    /**
     * @brief Function to determine which volume source should be act.
     */
    public void audioFocusGain() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "audioFocusGain API is not handled in BTManager");
        TraceLog.exitLog();
    }

    /**
     * @brief Function triggered when audio focus is lost.
     */
    public void audioFocusLoss() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "audioFocusLoss API is not handled in BTManager");
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current playing track info.
     * @return TrackInfo : current playing track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtInterface.getCurrentTrackInfo();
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
     * @brief Function to get current source state info
     * @return SourceStateInfo : Current source state info
     */
    @Override
    public SourceStateInfo getSourceStateInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceStateInfo;
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    @Override
    public int getErrorStatus() {
        TraceLog.entryLog();
        int errorType;
        if (mShowPressPlayMessage && mPlayStatus != Constants.PlayStatus.PLAY) {
            errorType = Constants.ErrorStatus.PRESS_PLAY_MESSAGE;
        } else {
            errorType = mBtInterface.getErrorStatus();
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_GET_EROOR_STATUS_PRESS_PLAY,
                "mShowPressPlayMessage " + mShowPressPlayMessage + "mPlayStatus"
                        + mPlayStatus + "errorType" + errorType);
        TraceLog.exitLog();
        return errorType;
    }

    /**
     * @brief API to get audio focus.
     * @return int : focus state
     */
    public int getAudioFocus() {
        TraceLog.entryLog();
        //getAudioFocus API is not implemented for BT.
        TraceLog.exitLog();
        return 0;
    }

    /**
     * @brief API to get last browse context.
     * @return int : browse context
     */
    public BrowseContext getLastBrowseContext() {
        TraceLog.entryLog();
        //getLastBrowseContext API is not implemented for BT.
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Function to get connected BT details.
     * @return BTDeviceStatus : BT device status.
     */
    public BtDeviceStatus getBtInitStatus()  {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtInterface.getBtDeviceStatus();
    }

    /**
     * @brief Function to notify indexing status.
     * @param status : indexing status
     */
    public void notifyIndexingStatus(MediaIndexingStatus status) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyIndexingStatus(status);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyIndexingStatus SourceNotifications ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify BtService is ready.
     */
    public void notifyBtServiceReady() {
        TraceLog.entryLog();
        if (mServiceConnection != null) {
            mConnectionStatus = getConnectionStatus(mContext);
            if (mConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
                mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
            }
            if (!mIsBtSeviceInitialized) {
                mIsBtSeviceInitialized = true;
                getEmergencyCallStatus();
                mServiceConnection.onServiceInitialized(Constants.ServiceType.BTA);
            } else {
                TraceLog.log(Log.INFO, TAG, "Bt sevice initialization already notified:" + mIsBtSeviceInitialized);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify Bt Now playing changed.
     */
    public void notifyBtNowPlayingChange() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyBtNowPlayingChange();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyBtNowPlayingChange SourceNotifications ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify emergency call
     * @param emergencyCallStatus : Status of emergecy call
     */
    public void notifyEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.entryLog();
        mEmergencyCallStatus = emergencyCallStatus;
        TraceLog.log(Log.INFO, TAG, "notifyEmergencyCallStatus" + emergencyCallStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NOTIFY_EMERGENCY_CALL_STATUS, emergencyCallStatus);
        MediaServiceManager.getMediaServiceManager().notifyEmergencyCallStatus(emergencyCallStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify play status with HMI apps
     * @param playStatus : play status
     */
    public void notifyPlayStatus(int playStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NTFY_PLY_STS, "playStatus " + playStatus
                + "mShowPressPlayMessage" + mShowPressPlayMessage);
        if (mShowPressPlayMessage && playStatus == Constants.PlayStatus.PLAY) {
            stopTimer();
            int errorStatus = getErrorStatus();
            notifyError(errorStatus);
            if (errorStatus == Constants.ErrorStatus.NO_ERROR) {
                TrackInfo trackInfo = getCurrentTrackInfo();
                showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, trackInfo);
            }
        }
        calculateElapsedTime(playStatus);
        if (mSourceNotifications != null) {
            if (playStatus == Constants.PlayStatus.PLAY
                    && MediaServiceManager.getMediaServiceManager().isKeySenseEntertainmentMuted()) {
                mPlayStatus = Constants.PlayStatus.PAUSE;
                pause();
            } else {
                mPlayStatus = playStatus;
            }
            mSourceNotifications.notifyPlayStatus(mPlayStatus);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyPlayStatus SourceNotifications ");
        }

        int currentSource = MediaCommonData.getMediaCommonData().getCurrentSource();
        boolean isCarlifeDeviceConnected = isCarLifeDeviceConnected();
        boolean isA2dpConnected = MediaCommonData.getMediaCommonData().isA2dpConnected();
        boolean isSiriSessionActive = isSiriActivatedForSource();
        TraceLog.log(Log.INFO, TAG, "notifyPlayStatus()  mBtPlay" + mBtPlay);
        if (((currentSource != Constants.SourceType.BTA || mSourceNotifications == null)
                && playStatus == Constants.PlayStatus.PLAY && !isA2dpConnected)
                && !isCarlifeDeviceConnected) {
            if (!mBtPlay) {
                if (isSiriSessionActive) {
                    MediaServiceManager.getMediaServiceManager().switchSource(Constants.SourceType.BTA);
                    TraceLog.log(Log.INFO, TAG, "Siri eyes free mode" + Constants.SourceType.BTA);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_SIRI_EYES_FREE_MODE_REQUESTED_SOURCE,
                            Constants.SourceType.BTA);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Siri eyes free mode not switched" + Constants.SourceType.BTA);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_SIRI_EYES_FREE_NOT_SWITCHED);
            }
        } else {
            TraceLog.qLog(Log.WARN, TAG, "Current source is BTA or carlife device is connected"
                    + isCarlifeDeviceConnected);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NTFY_PLAY_STS_CUR_SRC_BTA);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify track change with HMI apps
     * @param trackInfo : track info.
     */
    public void notifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        mTrackInfo = trackInfo;
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyTrackChange(trackInfo);
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                MediaIpcSrvManager.getInstance().setSeekStatus(Constants.SeekStatus.SEEK_STOP);
            }
            showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyTrackChange SourceNotifications ");
        }
        int currentSource = MediaCommonData.getMediaCommonData().getCurrentSource();
        boolean isCarlifeDeviceConnected = isCarLifeDeviceConnected();
        boolean isA2dpConnected = MediaCommonData.getMediaCommonData().isA2dpConnected();
        if (((currentSource != Constants.SourceType.BTA || mSourceNotifications == null)
               && getPlayStatus() && mPlayStatus != Constants.PlayStatus.PLAY
                && !isA2dpConnected)
                && !isCarlifeDeviceConnected) {
            if (!mBtPlay) {
                if (isSiriActivatedForSource()) {
                    MediaServiceManager.getMediaServiceManager().switchSource(Constants.SourceType.BTA);
                    TraceLog.log(TAG, "Siri eyes free mode" + Constants.SourceType.BTA);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_SIRI_EYES_FREE_MODE_REQUESTED_SOURCE,
                            Constants.SourceType.BTA);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Siri eyes free mode not worked" + Constants.SourceType.BTA);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_SIRI_EYES_FREE_NOT_WORKED);
            }

        } else {
            TraceLog.qLog(Log.WARN, TAG, "Current source is BTA or carlife device is connected"
                    + isCarlifeDeviceConnected);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NTFY_TRACK_CHANGE_CUR_SRC_BTA);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify shuffle status change with HMI apps
     * @param status : shuffle status
     */
    public void notifyShuffleStatus(int status) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyShuffleStatus(status);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyShuffleStatus SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify repeat status change with HMI apps
     * @param status : repeat status
     */
    public void notifyRepeatStatus(int status) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyRepeatStatus(status);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyRepeatStatus SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify category list items.
     * @param browseList : List of browse items.
     */
    public void notifyCategoryListItems(BrowseList browseList) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyCategoryListItems(browseList);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyCategoryListItems SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function notifies track list items
     * @param browseList : Browse list items
     */
    public void notifyCurrentTrackListItems(BrowseList browseList) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyCurrentTrackListItems(browseList);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyCategoryListItems SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify folder list items.
     * @param browseItems : List of browse items.
     */
    public void notifyFolderListItems(List<BrowseItem> browseItems) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            //notifyFolderListItems API is not implemented for BT.
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyFolderListItems SourceNotifications");
        }
        TraceLog.exitLog();
    }


    /**
     * Notify load initial browse screen
     */
    public void notifyLoadInitialBrowseScreen() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyLoadInitialBrowseScreen();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyBtNowPlayingChange SourceNotifications ");
        }
        TraceLog.exitLog();
    }

    /**
     * Notify load initial browse screen
     */
    public void notifyActiveDeviceChange(String activeDeviceId) {
        TraceLog.entryLog();
        mActiveDeviceId = activeDeviceId;
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NTFY_ACTV_DEV_CHNG_ID,
                "activeDeviceId:" + mActiveDeviceId + " mBtPlayStarted : " + mBtPlayStarted);
        if (mSourceNotifications != null && mConnectionStatus == Constants.ConnectionStatus.CONNECTED
                && TextUtils.equals(mDeviceId, mActiveDeviceId) && !mBtPlayStarted) {
            mBtConnectionHandler.removeCallbacks(mBtConnectionPlayAction);
            MediaAudioManager.getInstance().requestIgnoringVolumeChange(
                    MUTE_OFF, VOLUME_GROUP_ENTERTAINMENT);
            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_OFF);
            mBtSource = true;
            play();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyActiveDeviceChange SourceNotifications ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify connection status
     * @param deviceConnectionInfo : Device connection info.
     */
    public void notifyConnectionStatus(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        if (deviceConnectionInfo != null) {
            mDeviceConnectionInfo = deviceConnectionInfo;
            deviceConnectionInfo.setSourceType(Constants.SourceType.BTA);
            deviceConnectionInfo.setDeviceType(Constants.DeviceType.NONE);
            deviceConnectionInfo.setServiceType(Constants.ServiceType.BTA);
            mConnectionStatus = deviceConnectionInfo.getConnectionStatus();
            String deviceName = deviceConnectionInfo.getDeviceName();
            TraceLog.log(Log.INFO, TAG, "Device Name **" + deviceName);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NTFY_CONN_STS_DEV_NAME,
                    "deviceName: " + deviceName + "ConnectionStatus: " + mConnectionStatus);
            if (mConnectionStatus
                    == Constants.ConnectionStatus.CONNECTED) {
                mDeviceId = deviceConnectionInfo.getSerialNumber();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NTFY_CONN_STS_DEV_ID, mDeviceId);
                if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.A2DP_CONNECTION_ERROR) {
                    MediaServiceManager.getMediaServiceManager().deviceAttached(deviceConnectionInfo);
                    TraceLog.log(Log.INFO, TAG, "A2dp connection error");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NOTIFY_CONN_BTA_SOURCE_STATUS,
                            mSourceStateInfo.getSourceStatus());
                } else {
                    mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NTFY_CONN_STS_PLAY_STATUS, mPlayStatus);
                    MediaServiceManager.getMediaServiceManager().deviceAttached(deviceConnectionInfo);
                    if (mSourceNotifications != null) {
                        if (mPlayStatus != Constants.PlayStatus.PAUSE
                                || TextUtils.equals(mDeviceId, mActiveDeviceId)
                                || mActiveDeviceId == null || mActiveDeviceId.isEmpty()) {
                            MediaAudioManager.getInstance().requestIgnoringVolumeChange(
                                    MUTE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_OFF);
                            mBtSource = true;
                            mBtConnectionHandler.removeCallbacks(mBtConnectionPlayAction);
                            mBtConnectionHandler.postDelayed(mBtConnectionPlayAction,
                                    Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
                            TraceLog.log(Log.INFO, TAG, "Play on connection change **");
                        } else {
                            MediaAudioManager.getInstance().requestIgnoringVolumeChange(
                                    MUTE_ON, VOLUME_GROUP_ENTERTAINMENT);
                            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
                        }
                    } else {
                        mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NTFY_CONN_STS_CUR_SRC_NOT_BTA);
                    }
                }
            } else {
                mDeviceId = null;
                mActiveDeviceId = null;
                int currentSource = MediaCommonData.getMediaCommonData().getCurrentSource();
                if (currentSource == Constants.SourceType.BTA && mSourceNotifications != null) {
                    MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON, VOLUME_GROUP_ENTERTAINMENT);
                    MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
                }
                mBtConnectionHandler.removeCallbacks(mBtConnectionPlayAction);
                mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
                stopEpocTimer();
                stopTimer();
                mBtPlayStarted = false;
                mIsBtForceChangeRequested = false;
                MediaServiceManager.getMediaServiceManager().deviceDetached(deviceConnectionInfo);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyConnectionStatus deviceConnectionInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify seek change with HMI apps
     * @param elapsedTime : Elapsed time.
     * @param totalDuration : Total duration.
     */
    public void notifySeekChange(int elapsedTime, int totalDuration) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NOTIFY_SEEK_CHANGE,
                    new Integer[]{elapsedTime, totalDuration});
            mSourceNotifications.notifyProgressUpdate(elapsedTime, totalDuration);
            MediaIpcSrvManager.getInstance().notifyCurrentTimeMetaData(totalDuration, elapsedTime);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyConnectionStatus SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify DB Error.
     */
    public void notifyDbError() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyDbError();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyDbError SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify A2dp connection status
     * @param usbPort : A2dp connected USb port
     * @param status : A2dp connection status
     */
    @Override
    public void notifyA2dpConnectionStatus(String usbPort, int status) {
        TraceLog.entryLog();
        int a2dpConnStatus;
        int hfpConnStatus;
        int a2dpConnectionResult = status & BT_PROFILE_A2DP;
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_A2DP_CONNECTION_STATUS,
                new Integer[]{status, a2dpConnectionResult});
        TraceLog.log(Log.INFO, TAG, "status : " + status);
        TraceLog.log(Log.INFO, TAG, "result : " + a2dpConnectionResult);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NTFY_A2DP_CONN_STATUS, status);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NTFY_A2DP_CONN_RESULT, a2dpConnectionResult);
        if (a2dpConnectionResult == BT_PROFILE_A2DP) {
            a2dpConnStatus = Constants.IpodA2DpConnectionStatus.CONNECTED;
        } else {
            a2dpConnStatus = Constants.IpodA2DpConnectionStatus.DISCONNECTED;
        }
        //HFP connection status used for SIRI eyes free mode.
        int hfpConnectionResult = status & BT_PROFILE_HFP;
        if (hfpConnectionResult == BT_PROFILE_HFP) {
            hfpConnStatus = Constants.IpodHfpConnectionStatus.CONNECTED;
        } else {
            hfpConnStatus = Constants.IpodHfpConnectionStatus.DISCONNECTED;
        }
        int prevA2dpConnStatus = MediaCommonData.getMediaCommonData().getIpodA2dpConnectionStatus(usbPort);
        int sourceType = MediaConnectionManager.getInstance().getSourceType(usbPort);
        String currentActivePort = MediaCommonData.getMediaCommonData().getCurrentActiveUsbPortId(sourceType);
        if (prevA2dpConnStatus != a2dpConnStatus
                && TextUtils.equals(currentActivePort, usbPort)) {
            if (a2dpConnStatus == Constants.IpodA2DpConnectionStatus.CONNECTED) {
                mSourceStateInfo.setSourceStatus(Constants.SourceState.A2DP_CONNECTION_ERROR);
            } else {
                if (mConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
                    mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
                } else {
                    mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
                }
            }
            if (mSourceNotifications != null) {
                mSourceNotifications.notifyA2dpChange(a2dpConnStatus, sourceType);
                mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
                if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.READY) {
                    play();
                    notifyTrackChange(getCurrentTrackInfo());
                    MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                    MediaAudioManager.getInstance().requestChangeMuteState(MUTE_OFF);
                } else {
                    MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON, VOLUME_GROUP_ENTERTAINMENT);
                    MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
                }
                if (a2dpConnStatus == Constants.IpodA2DpConnectionStatus.CONNECTED) {
                    pause();
                }
            } else {
                MediaServiceManager.getMediaServiceManager().notifyA2dpStatusToHmi(a2dpConnStatus, sourceType);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "prevA2dpConnStatus and new status are same: " + prevA2dpConnStatus);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NTFY_A2DP_CONN_SAME_STATUS, prevA2dpConnStatus);
        }
        MediaCommonData.getMediaCommonData().setIpodA2dpConnectionStatus(usbPort, a2dpConnStatus);
        MediaCommonData.getMediaCommonData().setIpodHfpConnectionStatus(usbPort, hfpConnStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify file Error.
     * @param errorType : Error type
     */
    public void notifyError(int errorType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_NOTIFY_ERROR, errorType);
        if (mSourceNotifications != null) {
            if (errorType == Constants.ErrorStatus.STOP_STATE_ERROR) {
                mSourceStateInfo.setSourceStatus(Constants.SourceState.NO_MEDIA_FILES);
                mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
                clearIpcAudioOnError();
            } else {
                mSourceNotifications.notifyError(errorType);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyError SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle resume action from AMM
     */
    @Override
    public void resume() {
        TraceLog.entryLog();
        if (mConnectionStatus != Constants.ConnectionStatus.CONNECTED) {
            MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON,
                    VOLUME_GROUP_ENTERTAINMENT);
            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to calculate elapsed time
     * @param playStatus : Play status
     */
    private void calculateElapsedTime(int playStatus) {
        TraceLog.entryLog();
        if (mPlayStatus != playStatus) {
            if (playStatus == Constants.PlayStatus.PLAY) {
                startEpocTimer();
            } else {
                stopEpocTimer();
                TraceLog.log(Log.INFO, TAG, "Stopping epoc timer");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_CALCULATE_ELAP_TIME_STOP_EPOC_TIMER);
            }
        }
        mPlayStatus = playStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief method to start epoc timer
     */
    private void startEpocTimer() {
        TraceLog.entryLog();
        synchronized (mStartEpocSyncObject) {
            if (mStartEpoc == INVALID_VALUE_FLOAT) {
                mStartEpoc = (SystemClock.uptimeMillis()) / CONVERT_EPOC_TO_SECONDS;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to stop epoc timer
     */
    private void stopEpocTimer() {
        TraceLog.entryLog();
        synchronized (mStartEpocSyncObject) {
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
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_STOP_EPOC_TIMER_ELAPSED_TIME,
                        new Integer[]{(int) endEpoc, (int) mStartEpoc, (int) dbElapsedTime, (int) elapsedTime});
                if (elapsedTime <= MAX_ELAPSED_TIME) {
                    mDatabaseManager.setDeviceElapsedTime(sourceType, (float) elapsedTime);
                } else {
                    mDatabaseManager.setDeviceElapsedTime(sourceType, MAX_ELAPSED_TIME);
                }
                //change start epoc time to invalid
                mStartEpoc = INVALID_VALUE_FLOAT;
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_TOP_EPOC_TIMER_INVALD_EPOC_TIME);
            }
        }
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_GET_TRACK_NAME, trackName);
        TraceLog.log(Log.INFO, TAG, " AFTER  trackName :" + trackName);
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
                    TraceLog.log(Log.INFO, TAG, "artistName" + artistName);
                } else {
                    artistName = DEFAULT_METADATA_VALUE;
                }
            }
        }
        TraceLog.log(Log.INFO, TAG, " AFTER  artistName :" + artistName);
        TraceLog.exitLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_GET_ARTIST_NAME, artistName);
        return artistName;
    }

    /**
     * @brief Method to get the album name according to the metadata information
     * @param trackInfo : Current Track information
     * @return String : Album name of playing song.
     */
    private String getAlbumName(TrackInfo trackInfo) {
        TraceLog.entryLog();
        String albumName = null;
        if (trackInfo != null && trackInfo.getMediaMetaData() != null) {
            albumName = trackInfo.getMediaMetaData().getAlbumName();
        }
        TraceLog.log(Log.INFO, TAG, "albumName BEFORE  : " + albumName);
        if (albumName == null
                || albumName.equals(DEFAULT_METADATA_VALUE)
                || albumName.equals(EMPTY_STRING)) {
            albumName = DEFAULT_METADATA_VALUE;
        }
        TraceLog.log(Log.INFO, TAG, " AFTER  albumName :" + albumName);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_GET_ALBUM_NAME, albumName);
        TraceLog.exitLog();
        return albumName;
    }

    /**
     * @brief Function to show Ipc information
     * @param notificationType : notification type
     * @param trackInfo : track info
     */
    private void showIpcInfo(int notificationType, TrackInfo trackInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_SHOW_IPC_INFO_CALLED);
        if (mSourceNotifications != null && mMediaConfigManager != null) {
            int infoCode = IpcManagerConstants.MediaInfoCode.BLUETOOTH;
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
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_SHOW_IPC_INFO,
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_SND_IPC_TRACK_INFO);
        if (mSourceNotifications != null && mMediaConfigManager != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                String sourceName = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.cluster_bluetooth_text);
                MediaIpcSrvManager.getInstance().notifyAudioStatus(infoCode, sourceName,
                        getArtistName(trackInfo), getTrackName(trackInfo));
            } else if (mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())) {
                MediaIpcSrvManager.getInstance().notifyAudioStatus(infoCode, getArtistName(trackInfo),
                        getAlbumName(trackInfo), getTrackName(trackInfo));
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_HNL_IPC_TRACK_TLE_NOT_AVL);
        if (mMediaConfigManager != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())) {
                trackName = null;
            } else if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())
                    || mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())) {
                if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                    trackName = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.cluster_unknown_text);
                    TraceLog.log(Log.INFO, TAG, "artistName " + trackName);
                } else {
                    trackName = DEFAULT_METADATA_VALUE;
                }
            } else if (mDeviceConnectionInfo != null) {
                SourceStateInfo sourceState = getSourceStateInfo();
                String btDeviceName = mDeviceConnectionInfo.getDeviceName();
                if (sourceState != null && btDeviceName != null &&  !btDeviceName.equals(Constants.DEFAULT_DEVICE_NAME)
                        && !btDeviceName.isEmpty()) {
                    trackName = btDeviceName;
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "handleIpcSongTitleNotAvailable else case not handled");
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_CLR_IPC_AUDIO);
        if (mMediaConfigManager != null && mSourceNotifications != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())
                    && mESystemState != null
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
     * @brief Method to check connection status carlife device
     * @return boolean : true/false
     */
    private boolean isCarLifeDeviceConnected() {
        TraceLog.entryLog();
        boolean isCarLifeDeviceConnected = false;
        MediaCommonData mediaCommonData = MediaCommonData.getMediaCommonData();
        int usb1DeviceType = mediaCommonData.getUsbDeviceType(Constants.SourceType.USB1);
        int usb2DeviceType = mediaCommonData.getUsbDeviceType(Constants.SourceType.USB2);

        if (usb1DeviceType == Constants.DeviceType.PROJECTION_WIRED_CL
                || usb2DeviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
            isCarLifeDeviceConnected = true;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_IS_CL_DEVICE_CONNECTED, isCarLifeDeviceConnected);
        TraceLog.log(Log.INFO, TAG, "isCarLifeDeviceConnected: " + isCarLifeDeviceConnected
                + " usb1DeviceType: " + usb1DeviceType
                + " usb2DeviceType: " + usb2DeviceType);
        TraceLog.exitLog();
        return isCarLifeDeviceConnected;
    }

    /**
     * @brief Method to check if siri activated for the current device.
     * @return true if activated else returns false.
     */
    public boolean isSiriActivatedForSource() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return MediaPhoneServiceManager.getInstance()
                .isSiriActivatedForDevice(Constants.SourceType.BTA, mDeviceId);
    }

    /**
     * @brief Method to check if btsa supported devices present
     * @return boolean: true if btsa supported devices present else false
     */
    public boolean isBtPairedDeviceAvailable() {
        TraceLog.entryLog();
        boolean isBtPairedDeviceAvailable = Constants.CONST_FALSE;
        if (mBtInterface != null) {
            isBtPairedDeviceAvailable = mBtInterface.isBtPairedDeviceAvailable();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_BT_MGR_IS_BT_PAIRED_DEVICE_AVAILABLE,
                    isBtPairedDeviceAvailable);
            TraceLog.log(Log.INFO, TAG, " BtMgr: isBtPairedDeviceAvailable : " + isBtPairedDeviceAvailable);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtMgr: isBtPairedDeviceAvailable mBtInterface is null");
            TraceLog.log(Log.INFO, TAG, "BtManager: isBtPairedDeviceAvailable mBtInterface null");
        }
        TraceLog.exitLog();
        return isBtPairedDeviceAvailable;
    }

    /**
     * @brief Function to launch device manager
     */
    public void launchDeviceManager(String packageName) {
        TraceLog.entryLog();
        if (mBtInterface != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_LAUNCH_BT,
                    "launchDeviceManager BTMANAGER");
            mBtInterface.launchDeviceManager(packageName);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager launchDeviceManager MediaBtInterface ");
        }
        TraceLog.exitLog();
    }
}