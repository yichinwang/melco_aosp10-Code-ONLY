/**
 * @file        MtpManager.java
 * @brief       This file contains the implementation of MtpManager.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi TM
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.mtp;

import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_OFF;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_ON;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.VOLUME_GROUP_ENTERTAINMENT;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_METADATA_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_SERIAL_NUMBER;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.TAG_MTP_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.lib.mtpserviceinterface.constants.MtpServiceConstants.TAG_MTP_SERVICE_PACKAGE_NAME;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ISourceBase;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaIpcSrvManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaUtils;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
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
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceCallBacks;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceInterface;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.IMtpServiceListener;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.MtpDeviceStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Class for handling MtpManger functionality.
 */
public class MtpManager implements ISourceBase, ISourceBase.ISourceBrowse  {

    /**
     * Constant for CONNECTION_WAIT_TIMEOUT
     */
    private static final int CONNECTION_WAIT_TIMEOUT = 15000;

    /**
     * Constant for EMPTY_STRING
     */
    private static final String EMPTY_STRING = "";

    /**
     * Member variable for keeping the last time position
     */
    private int mLastTimePosition;

    /**
     * Member variable for keeping the total time position
     */
    private int mTotalTimeDuration;

    /**
     * Member variable for storing instance of MtpInterface.
     */
    private MtpInterface mMtpInterface;

    /**
     * Member variable for storing context.
     */
    private Context mContext;

    /**
     * Member variable for keeping instance of ISourceNotifications.
     */
    private ISourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of IMtpServiceInterface.
     */
    private IMtpServiceInterface mIMtpServiceInterface;

    /**
     * Member variable for keeping the instance of IMtpServiceListener.
     */
    private IMtpServiceListener mIMtpServiceListener = null;

    /**
     * Member variable for keeping the instance of MtpListener.
     */
    private MtpListener mMtpListener;

    /**
     * Member variable for keeping the instance of IMtpServiceCallBacks.
     */
    private IMtpServiceCallBacks mIMtpServiceCallBacks;

    /**
     * Member variable for keeping the instance of SourceStateInfo.
     */
    private SourceStateInfo mSourceStateInfo;

    /**
     * Member variable for keeping the current source type.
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
     * Member variable for keeping device serial number.
     */
    private String mSerialNumber = DEFAULT_SERIAL_NUMBER;

    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    private final DatabaseManager mDatabaseManager = DatabaseManager.getDatabaseManager();

    /**
     * Member variable for keeping the instance of Indexing Status.
     */
    private final MediaIndexingStatus mMediaIndexingStatus
            = new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE, 0);

    /**
     * Member variable for keeping the instance of IServiceConnection.
     */
    private IServiceConnection mServiceConnection;

    /**
     * Member variable for keeping the Connection status.
     */
    private int mConnectionStatus = Constants.ConnectionStatus.NOT_AVAILABLE;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to keep the connection wait timer started state
     */
    private boolean mConnectionWaitTimerStarted = false;

    /**
     * Variable to keep the service initialized state
     */
    private boolean mIsServiceInitialized = false;

    /**
     * Variable to keep the object of connection wait timeout handler
     */
    private Handler mConnectionWaitTimeoutHandler = new Handler();

    /**
     * Member variable for keeping the singleton instance of MediaConfigManager
     */
    private MediaConfigManager mMediaConfigManager = MediaConfigManager.getInstance();

    /**
     * Member variable for keeping ESystemState.
     */
    private ESystemState mESystemState;

    /**
     * Variable to keep the Track information
     */
    private TrackInfo mTrackInfo = null;

    /**
     * Member variable for keeping device name.
     */
    private String mDeviceName = null;

    /**
     * Runnable to define the object of connection wait timeout action
     */
    private Runnable mConnectionWaitTimeoutAction = new Runnable() {
        @Override
        public void run() {
            mConnectionWaitTimerStarted = false;
            updateServiceInitStatus();
        }
    };

    /**
     * Member variable for keeping the instance of ServiceConnection.
     */
    private ServiceConnection mMtpServiceConnection = new ServiceConnection() {

        /**
         * @brief Service connected callback
         * @param name :    component name
         * @param service : service
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mIMtpServiceCallBacks = IMtpServiceCallBacks.Stub.asInterface(service);
            mIMtpServiceListener = mMtpListener.getMtpServiceListener();
            try {
                mIMtpServiceCallBacks.registerAsyncConnection(mIMtpServiceListener);
                mIMtpServiceInterface = mIMtpServiceCallBacks.getSyncConnection();
                TraceLog.log(Log.INFO, TAG, "onServiceConnected: Service connection success ");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_CONN);
                mMtpInterface.initializeMtpInterface(mIMtpServiceInterface);
                TraceLog.log(Log.INFO, TAG, "setUsbPortList");
                setUsbPortList(mMediaConfigManager.getValidUsbPorts(mSourceType), mSourceType);

                updateMtpSourceConnectionStatus();
                startConnectionWaitTimer();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("onServiceConnected RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_CONN_EXCEPTN);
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
                mIMtpServiceCallBacks.unRegisterAsyncConnection(mIMtpServiceListener);
                mIMtpServiceInterface = null;
                TraceLog.log(Log.INFO, TAG, "onServiceDisconnected: connection disconnected ");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_DISCONN);
                if (mServiceConnection != null) {
                    mServiceConnection.onServiceDeinitialized(mServiceType);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("onServiceDisconnected RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_DISCONN_EXCEPTN);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief MtpManager constructor
     * @param sourceType : source type
     * @param serviceType : service type
     * @param portId : port id
     */
    public MtpManager(int sourceType, String serviceType, String portId) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mSourceStateInfo = new SourceStateInfo(sourceType);
        mMtpInterface = new MtpInterface();
        mSourceType = sourceType;
        mUsbPortId = portId;
        mServiceType = serviceType;
    }

    /**
     * @brief API to get device availability status.
     * @return int : availability status
     */
    @Override
    public int getAvailabilityStatus() {
        TraceLog.entryLog();
        //getAvailabilityStatus API is not implemented for MTP.
        TraceLog.exitLog();
        return Constants.AvailabilityStatus.AVAILABLE;
    }

    /**
     * @brief API to get Mtp connection status
     * @param context : application context
     * @return int : current connection status
     */
    @Override
    public int getConnectionStatus(Context context) {
        TraceLog.entryLog();
        int connectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        if (mMtpInterface != null) {
            connectionStatus = mConnectionStatus;
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_GET_CON_STAT, mConnectionStatus);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager getConnectionStatus mMtpInterface");
        }
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Function to get serial number
     * @return String : serial number
     */
    @Override
    public String getSerialNumber() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_SER_NO,
                "getSerialNumber:" + mSerialNumber);
        TraceLog.exitLog();
        return mSerialNumber;
    }

    /**
     * @brief Method to get the device type
     * @return int : device type
     */
    @Override
    public int getDeviceType() {
        return Constants.DeviceType.MTP;
    }

    /**
     * @brief Function to get album art path
     * @return String : Album art path
     */
    @Override
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        String currentAlbumArt = null;
        if (mMtpInterface != null) {
            currentAlbumArt = mMtpInterface.getCurrentAlbumArt();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager getCurrentAlbumArt mMtpInterface");
        }

        TraceLog.exitLog();
        return currentAlbumArt;
    }

    /**
     * @brief Function to get category list size.
     * @param browseContext : Browse context
     * @returns int : Number of songs.
     */
    @Override
    public int getCategoryListSize(BrowseContext browseContext)  {
        TraceLog.entryLog();
        int categoryListSize = 0;
        if (mMtpInterface != null) {
            categoryListSize = mMtpInterface.getCategoryListSize(browseContext);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager getCategoryListSize mMtpInterface");
        }
        TraceLog.exitLog();
        return categoryListSize;
    }

    /**
     * @brief Function to get folder list size.
     * @param browseContext : Browse context
     * @returns int : Number of songs.
     */
    @Override
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        int folderListSize = 0;
        if (mMtpInterface != null) {
            folderListSize = mMtpInterface.getFolderListSize(browseContext);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager getFolderListSize mMtpInterface");
        }
        TraceLog.exitLog();
        return folderListSize;
    }

    /**
     * @brief Function to get category list item
     * @param browseFilter : Browse filter
     */
    @Override
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        if (mMtpInterface != null) {
            mMtpInterface.getCategoryListItems(browseFilter);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager getCategoryListItems mMtpInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    @Override
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        int trackListSize = 0;
        if (mMtpInterface != null) {
            trackListSize = mMtpInterface.getCurrentTrackListSize();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager getCurrentTrackListSize mMtpInterface");
        }
        TraceLog.exitLog();
        return trackListSize;
    }

    /**
     * @brief Function to get folder list item
     * @param browseFilter Browse filter
     */
    @Override
    public void getFolderItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        if (mMtpInterface != null) {
            mMtpInterface.getFolderItems(browseFilter);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager getFolderItems mMtpInterface");
        }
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
        if (mMtpInterface != null) {
            mMtpInterface.getCurrentTrackListItems(startIndex, count);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager getCurrentTrackListItems mMtpInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play track selected from browse list.
     * @param itemContext  Browse context
     */
    @Override
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        if (mMtpInterface != null) {
            mMtpInterface.playUsingContext(itemContext);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager playUsingContext mMtpInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get search list items size
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : search list size
     */
    @Override
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        int searchListSize = 0;
        if (mMtpInterface != null) {
            searchListSize = mMtpInterface.getSearchItemSize(searchString, categoryType);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager getSearchItemSize mMtpInterface");
        }
        TraceLog.exitLog();
        return searchListSize;
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    @Override
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        String searchCandidates = Constants.CHARACTERS;
        if (mMtpInterface != null) {
            searchCandidates = mMtpInterface.getSearchCharacterCandidates();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager getSearchCharacterCandidates mMtpInterface");
        }
        TraceLog.exitLog();
        return searchCandidates;
    }

    /**
     * @brief Method to perform Abc jump
     * @return AbcSectionIndex : Abc jump list
     */
    @Override
    public List<AbcSectionIndex> getAbcIndexTable() {
        List<AbcSectionIndex> abcSectionIndices = null;

        if (mMtpInterface != null) {
            abcSectionIndices = mMtpInterface.getAbcIndexTable();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL);
        }
        return abcSectionIndices;
    }

    /**
     *  @brief Method to implement exit browse sequence
     */
    @Override
    public void exitBrowse() {
        //exitBrowse API is not implemented for MTP.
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
        //getRootFolderListSize API is not implemented for MTP.
        return 0;
    }

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    @Override
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        //selectRootFolderItem API is not implemented for MTP.
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    @Override
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        boolean isCurrentPlayList = false;
        TraceLog.entryLog();
        if (mMtpInterface != null) {
            isCurrentPlayList = mMtpInterface.isCurrentPlayingList(browseContext);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager isCurrentPlayingList mMtpInterface");
        }
        TraceLog.exitLog();
        return isCurrentPlayList;
    }

    /**
     * @brief This function is called when a USB is attached
     * @param serialNumber  Serial number of device
     */
    @Override
    public void deviceAttached(String serialNumber) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_DEV_ATCH,
                "deviceAttached:" + mSerialNumber);
        mSerialNumber = serialNumber;
        mConnectionStatus = Constants.ConnectionStatus.CONNECTED;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.READING);
        TraceLog.log(Log.INFO, TAG,
                "deviceAttached setSourceStatus " + mSourceStateInfo.getSourceStatus());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_DEV_ATTACHED_SRC_STATUS,
                mSourceStateInfo.getSourceStatus());
        updateServiceInitStatus();
        if (!mConnectionWaitTimerStarted) {
            MediaServiceManager.getMediaServiceManager().onUsbDeviceReady(mServiceType, mUsbPortId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when a device is detached
     * @param serialNumber  Serial number of device
     */
    @Override
    public void deviceDetached(String serialNumber) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_DEV_DETCH,
                "deviceDetached:" + mSerialNumber);
        mSerialNumber = DEFAULT_SERIAL_NUMBER;
        mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        mMtpInterface.mtpDeviceConnectionStatus(false);
        mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.NOT_AVAILABLE);
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyIndexingStatus(mMediaIndexingStatus);
            showIpcInfo(Constants.IpcNotificationType.IPC_DEFAULT, null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play media files from MTP.
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL) {
            TraceLog.log(Log.INFO, TAG, "EIS Abnormal State");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_PLAY_EIS_ABNORMAL_STATE);
            return;
        }

        if (mMtpInterface != null) {
            mMtpInterface.play();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager play mMtpInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to pause currently playing media
     */
    @Override
    public void pause() {
        TraceLog.entryLog();
        if (mMtpInterface != null) {
            mMtpInterface.pause(false);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager pause mMtpInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to skip media
     * @param skipDirection : Direction to skip
     * @param skipCount : Skip count
     */
    @Override
    public void skip(int skipDirection, int skipCount) {
        TraceLog.entryLog();
        if (mMtpInterface != null) {
            AsyncTask.execute(() -> {
                for (int i = 0; i < skipCount; i++) {
                    mMtpInterface.skip(skipDirection);
                }
            });
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager skip mMtpInterface");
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
        if (mMtpInterface != null) {
            mMtpInterface.jumpToPosition(seekTime);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager jumpToPosition mMtpInterface");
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
        boolean playStatus = false;
        if (mMtpInterface != null
                && !MediaServiceManager.getMediaServiceManager().isKeySenseEntertainmentMuted()) {
            playStatus = mMtpInterface.getPlayStatus();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager getPlayStatus mMtpInterface");
        }

        TraceLog.exitLog();
        return playStatus;
    }

    /**
     * @brief API to get current source like RADIO_FM, USB, BTA, AUX
     * @return int : current source ID
     */
    @Override
    public int getCurrentSource() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceType;
    }

    /**
     * @brief Method will be called before switching to other source
     *        for stopping the mtp source
     */
    @Override
    public void destroy() {
        TraceLog.entryLog();
        if (mContext != null) {
            mContext.unbindService(mMtpServiceConnection);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager destroy mContext");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will get invoked when service need to force stopped in cases like IGN_OFF.
     */
    @Override
    public void forceStopService() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_FORCE_STOP);
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        mConnectionWaitTimeoutHandler.removeCallbacks(mConnectionWaitTimeoutAction);
        mConnectionWaitTimeoutHandler.removeCallbacksAndMessages(null);
        stop();
        TraceLog.exitLog();
    }

    /**
     * @brief Class initialisation logic will be handled here.
     * @param context : Context of application
     */
    @Override
    public void init(Context context, IServiceConnection serviceConnection) {
        TraceLog.entryLog();
        mContext = context;
        mServiceConnection = serviceConnection;
        mIsServiceInitialized = false;
        mConnectionStatus = Constants.SourceState.DEVICE_DISCONNECTED;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_INIT);
        if (mMtpListener == null) {
            mMtpListener = new MtpListener(this);
        }

        if (mIMtpServiceInterface == null) {
            Intent intent = new Intent(TAG_MTP_SERVICE_PACKAGE_NAME);
            intent.setClassName(TAG_MTP_SERVICE_PACKAGE_NAME, TAG_MTP_SERVICE_CLASS_NAME);
            mMtpInterface.startService(mContext, intent);
            mContext.bindService(intent, mMtpServiceConnection, Context.BIND_AUTO_CREATE);
        } else {
            startConnectionWaitTimer();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Source start logic will be handled here.
     * @param sourceNotifications : interface to notify
     *        {@link com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager}
     *        class
     */
    @Override
    public void start(ISourceNotifications sourceNotifications) {
        TraceLog.entryLog();
        mSourceNotifications = sourceNotifications;
        MediaCommonData.getMediaCommonData().setCurrentSource(mSourceType);
        int indexingStatus = mMediaIndexingStatus.getIndexingProgress();
        TraceLog.log(Log.INFO, TAG, "indexingStatus: " + indexingStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_START_INDEX_STATUS, indexingStatus);
        int sourceStatus = mSourceStateInfo.getSourceStatus();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_START_SRC_STATUS, sourceStatus);
        if (sourceStatus != Constants.SourceState.READY) {
            MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON, VOLUME_GROUP_ENTERTAINMENT);
            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
        }
        if (mSourceNotifications != null) {
            mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
            showIpcInfo(Constants.IpcNotificationType.IPC_DEFAULT, null);
            mSourceNotifications.notifyIndexingStatus(mMediaIndexingStatus);
        }
        try {
            if (mIMtpServiceInterface != null) {
                mIMtpServiceInterface.usbSourceChanged(mSourceType, mUsbPortId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_START_SRC_TYPE_CHANGD, mSourceType);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_START_SRC_TYPE_CHANGD_PORT, mUsbPortId);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager start mIMtpServiceInterface");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("start RemoteException: ", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_START_EXCEPTN);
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_ESTATE_CHNG,
                "EIS State : " + state);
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
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_AUDIO_MODE_CHANGE, audioMode.name());
                if (audioMode == EAudioMode.Off) {
                    MediaIpcSrvManager.getInstance().notifyClearAudio();
                } else if (audioMode == EAudioMode.On && mTrackInfo != null) {
                    showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, mTrackInfo);
                } else {
                    TraceLog.log(Log.INFO, TAG, "MTPManager onAudioModeChange invalid audioMode ");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MTPManager onAudioModeChange audioMode is null");
                TraceLog.log(Log.INFO, TAG, "MTPManager onAudioModeChange audioMode is null ");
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
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_ON_SYSTM_STATE_CHANGE_IDLE_REQ_AUDIO_CHANGE);
                MediaIpcSrvManager.getInstance().notifyClearAudio();
            } else if (mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())
                    && eSystemState == ESystemState.FULL
                    && getErrorStatus() == Constants.ErrorStatus.FILE_READING_ERROR) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_ON_SYSTM_STATE_CHANGE_FULL_CLR_AUDIO);
                MediaIpcSrvManager.getInstance().notifyClearAudio();
            } else if (eSystemState == ESystemState.FULL) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_ON_SYSTM_STATE_CHANGE_FULL_REQ_AUDIO_CHANGE);
                onAudioModeChange(EAudioMode.On);
            } else {
                TraceLog.log(Log.INFO, TAG, "MTPManager onSystemStateChange invalid eSystemState ");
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
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_STOP);
            mSourceNotifications = null;
            if (mMtpInterface != null) {
                mMtpInterface.pause(true);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager stop mMtpInterface");
            }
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
        int shuffleStatus = Constants.ShuffleStatus.SHUFFLE_OFF;
        if (mMtpInterface != null) {
            shuffleStatus = mMtpInterface.getShuffleStatus();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager getShuffleStatus mMtpInterface");
        }
        TraceLog.exitLog();
        return shuffleStatus;
    }

    /**
     * @brief Function to set shuffle status.
     * @param shuffleStatus : Shuffle status
     */
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        if (mMtpInterface != null) {
            mMtpInterface.setShuffleStatus(shuffleStatus);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager setShuffleStatus mMtpInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get repeat status.
     * @return int : Repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        int repeatStatus = Constants.RepeatStatus.REPEAT_OFF;
        if (mMtpInterface != null) {
            repeatStatus = mMtpInterface.getRepeatStatus();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager getRepeatStatus MtpInterface");
        }
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief Method to get Device name
     * @return String : device name
     */
    @Override
    public String getDeviceName() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MNGR_DEVICE_NAME,
                "MTP getDeviceName: " + mDeviceName);
        TraceLog.exitLog();
        return mDeviceName;
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        if (mMtpInterface != null) {
            mMtpInterface.setRepeatStatus(repeatStatus);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager setRepeatStatus mMtpInterface");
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
                TraceLog.log(Log.WARN, TAG, "Invald vehicle model");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager seekInfo");
        }
        if (mMtpInterface != null) {
            mMtpInterface.seek(seekInfo);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager seek mMtpInterface");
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
     * @brief Function to get indexing status.
     * @return int : Indexing status.
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mMediaIndexingStatus;
    }

    /**
     * @brief Function to determine which volume source should be act.
     */
    public void audioFocusGain() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "audioFocusGain API is not handled in MtpManager");
        TraceLog.exitLog();
    }

    /**
     * @brief Function triggered when audio focus is lost.
     */
    public void audioFocusLoss() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "audioFocusLoss API is not handled in MtpManager");
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current playing track info.
     * @return MtpTrackInfo : current playing track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TrackInfo trackInfo = null;
        if (mMtpInterface != null) {
            trackInfo = mMtpInterface.getCurrentTrackInfo();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager getCurrentTrackInfo mMtpInterface");
        }
        TraceLog.exitLog();
        return trackInfo;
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
        int errorStatus = Constants.ErrorStatus.NO_ERROR;
        if (mMtpInterface != null) {
            errorStatus = mMtpInterface.getErrorStatus();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager getErrorStatus mMtpInterface");
        }
        TraceLog.exitLog();
        return errorStatus;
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
     * @brief API to switch to a new source.
     * @param newSource : int
     */
    public void switchSource(int newSource) {
        TraceLog.entryLog();
        //switchSource API is not implemented for MTP.
        TraceLog.exitLog();
    }

    /**
     * @brief API to get audio focus.
     * @return int  focus state
     */
    public int getAudioFocus() {
        TraceLog.entryLog();
        //getAudioFocus API is not implemented for MTP.
        TraceLog.exitLog();
        return 0;
    }

    /**
     * @brief API to get last browse context.
     * @return int  browse context
     */
    public BrowseContext getLastBrowseContext() {
        TraceLog.entryLog();
        //getLastBrowseContext API is not implemented for MTP.
        TraceLog.log(Log.INFO, TAG, "getLastBrowseContext API is not implemented for MTP");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Function to get connected mtp details.
     */
    public void updateMtpSourceConnectionStatus()  {
        TraceLog.entryLog();
        MtpDeviceStatus mtpDeviceStatus;
        mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        if (mMtpInterface != null) {
            mtpDeviceStatus = mMtpInterface.getMtpDeviceStatus(mSourceType, mUsbPortId);
            if (mtpDeviceStatus != null) {
                if (mtpDeviceStatus.getConnectionStatus() == Constants.ConnectionStatus.CONNECTED) {
                    mConnectionStatus = Constants.ConnectionStatus.CONNECTED;
                    mSourceStateInfo.setSourceStatus(Constants.SourceState.READING);
                    TraceLog.log(Log.INFO, TAG, "updateMtpSourceConnectionStatus setSourceStatus: "
                            + mSourceStateInfo.getSourceStatus());
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_CHK_MTP_STATUS_SRC_STATUS,
                            mSourceStateInfo.getSourceStatus());
                } else {
                    mLogUtility.info(
                            MediaServiceLogIds.MEDIA_SRV_MTP_MGR_MTP_DEVICE_NOT_CONNECTED_IN_THIS_SOURCE);
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager  mMtpInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get size of search list.
     * @param keyword  Search keyword
     * @return int  Size of search list
     */
    public int searchMedia(String keyword) {
        TraceLog.entryLog();
        int size = 0;
        if (mMtpInterface != null) {
            size =  mMtpInterface.searchMedia(keyword);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MtpManager searchMedia mMtpInterface");
        }
        TraceLog.exitLog();
        return size;
    }

    /**
     * @brief Function to notify indexing status.
     */
    public void notifyIndexingStatus(MediaIndexingStatus status) {
        TraceLog.entryLog();
        if (status != null) {
            TraceLog.log(Log.INFO, TAG, "notifyIndexingStatus port" + status.getPort()
                    + "mUsbPortId:" + mUsbPortId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_NTFY_INDEX_STATUS,
                    "port" + status.getPort() + "mUsbPortId:" + mUsbPortId);
            if (mUsbPortId.equals(String.valueOf(status.getPort()))) {
                int indexingStatus = status.getIndexingProgress();
                mMediaIndexingStatus.setIndexingProgress(indexingStatus);
                int sourceStatus;
                switch (indexingStatus) {
                    case Constants.IndexingStatus.IN_PROGRESS:
                        sourceStatus = Constants.SourceState.READING;
                        break;
                    case Constants.IndexingStatus.COMPLETED:
                        sourceStatus = Constants.SourceState.READY;
                        break;
                    // Bug fix for matrix ticket 44900
                    case Constants.IndexingStatus.NOT_AVAILABLE:
                        sourceStatus = Constants.SourceState.NO_MEDIA_FILES;
                        break;
                    case Constants.IndexingStatus.FAILED:
                        sourceStatus = Constants.SourceState.DEVICE_ERROR;
                        break;
                    default:
                        sourceStatus = Constants.SourceState.DEVICE_ERROR;
                        break;
                }
                int prevSourceStatus = mSourceStateInfo.getSourceStatus();
                mSourceStateInfo.setSourceStatus(sourceStatus);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_NTFY_INDEX_STATUS,
                        "indexingStatus:" + indexingStatus + "prevSourceStatus:" + prevSourceStatus
                                + "Current sourceStatus:" + sourceStatus);
                if (mSourceNotifications != null) {
                    if (prevSourceStatus != sourceStatus) {
                        mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
                    }
                    mSourceNotifications.notifyIndexingStatus(mMediaIndexingStatus);
                    if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())
                            && (mSourceStateInfo.getSourceStatus()
                            == Constants.SourceState.NO_MEDIA_FILES)) {
                        showIpcInfo(Constants.IpcNotificationType.IPC_DEFAULT, null);
                    }
                    if (sourceStatus == Constants.SourceState.READY) {
                        TrackInfo trackInfo = getCurrentTrackInfo();
                        MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_OFF,
                                VOLUME_GROUP_ENTERTAINMENT);
                        MediaAudioManager.getInstance().requestChangeMuteState(MUTE_OFF);
                        if (trackInfo != null) {
                            mSourceNotifications.notifyError(getErrorStatus());
                            mSourceNotifications.notifyTrackChange(trackInfo);
                            showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, trackInfo);
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "MtpManager notifyIndexingStatus trackInfo");
                        }
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MtpManager notifyIndexingStatus SourceNotifications");
                }
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_NTFY_INDEX_STATUS_NOT_HANDLED);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifyIndexingStatus MediaIndexingStatus");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify play status with HMI apps
     * @param playStatus  play status
     */
    public void notifyPlayStatus(int playStatus) {
        TraceLog.entryLog();
        int currentPlayStatus;
        if (playStatus == Constants.PlayStatus.PLAY
                && MediaServiceManager.getMediaServiceManager().isKeySenseEntertainmentMuted()) {
            currentPlayStatus = Constants.PlayStatus.PAUSE;
            pause();
        } else {
            currentPlayStatus = playStatus;
        }
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyPlayStatus(currentPlayStatus);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifyPlayStatus SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify track change with HMI apps
     * @param trackInfo  track info.
     */
    public void notifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        mTrackInfo = trackInfo;
        if (mSourceNotifications != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                MediaIpcSrvManager.getInstance().setSeekStatus(Constants.SeekStatus.SEEK_STOP);
            }
            // If playback starts before scan complete is receives
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_NTFY_TRK_CHNG,
                    mSourceStateInfo.getSourceStatus());
            if (mSourceStateInfo.getSourceStatus() != Constants.SourceState.READY) {
                mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
                mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
                TraceLog.log(Log.INFO, TAG, "notifySourceStateInfo: " + mSourceStateInfo.getSourceStatus());
            }
            mSourceNotifications.notifyTrackChange(trackInfo);
            int fileError = getErrorStatus();
            TraceLog.log(Log.INFO, TAG, "fileError : " + fileError);
            if (fileError != Constants.ErrorStatus.FILE_READING_ERROR) {
                if (MediaSettingsManager.getMediaSettingsManager().getMuteState()
                        != AudioModeManager.MUTE_OFF) {
                    MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_OFF,
                            VOLUME_GROUP_ENTERTAINMENT);
                    MediaAudioManager.getInstance().requestChangeMuteState(MUTE_OFF);
                }
                showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, trackInfo);
            } else {
                showIpcInfo(Constants.IpcNotificationType.IPC_DEFAULT, null);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifyTrackChange SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify shuffle status change with HMI apps
     * @param status  shuffle status
     */
    public void notifyShuffleStatus(int status) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyShuffleStatus(status);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifyShuffleStatus SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify repeat status change with HMI apps
     * @param status  repeat status
     */
    public void notifyRepeatStatus(int status) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyRepeatStatus(status);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifyRepeatStatus SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify category list items.
     * @param browseItems  List of browse items.
     */
    public void notifyCategoryListItems(BrowseList browseItems) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyCategoryListItems(browseItems);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifyCategoryListItems SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify folder list items.
     * @param browseItems List of browse items.
     */
    public void notifyFolderListItems(BrowseList browseItems) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyCategoryListItems(browseItems);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifyFolderListItems SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify connection status
     * @param deviceConnectionInfo  Device connection info.
     */
    public void notifyConnectionStatus(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        if (deviceConnectionInfo != null && mSourceType == deviceConnectionInfo.getSourceType()) {
            deviceConnectionInfo.setServiceType(mServiceType);
            int connectionStatus = deviceConnectionInfo.getConnectionStatus();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_NTFY_CON_STATUS, connectionStatus);
            switch (connectionStatus) {
                case Constants.ConnectionStatus.DISCONNECTED:
                    mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;
                    mSourceStateInfo.setSourceType(mSourceType);
                    mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
                    mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.NOT_AVAILABLE);
                    MediaServiceManager.getMediaServiceManager().deviceDetached(deviceConnectionInfo);
                    mDeviceName = null;
                    mLastTimePosition = Constants.INVALID_VALUE;
                    mTotalTimeDuration = Constants.INVALID_VALUE;
                    break;
                case Constants.ConnectionStatus.CONNECTED:
                    mConnectionStatus = Constants.ConnectionStatus.CONNECTED;
                    mSourceStateInfo.setSourceType(mSourceType);
                    mSourceStateInfo.setSourceStatus(Constants.SourceState.READING);
                    mDeviceName = deviceConnectionInfo.getDeviceName();
                    MediaServiceManager.getMediaServiceManager().deviceAttached(deviceConnectionInfo);
                    break;
                default:
                    mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_ERROR);
                    break;
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_SER_NO,
                    "notifyConnectionStatus:" + deviceConnectionInfo.getSerialNumber());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MNGR_DEVICE_NAME,
                    "notifyConnectionStatus: " + mDeviceName);
            if (mSourceNotifications != null) {
                mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MtpManager notifyConnectionStatus SourceNotifications");
            }
        } else {
            TraceLog.qLog(Log.WARN, TAG, "deviceConnectionInfo null or not for current source : "
                    + mSourceType);
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifyConnectionStatus deviceConnectionInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify track change with HMI apps
     * @param elapsedTime : Elapsed time.
     * @param totalDuration : Total duration.
     */
    public void notifySeekChange(int elapsedTime, int totalDuration) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_NOTIFY_SEEK_CHANGE,
                    new Integer[]{elapsedTime, totalDuration});
            mLastTimePosition = elapsedTime;
            mTotalTimeDuration = totalDuration;
            mSourceNotifications.notifyProgressUpdate(elapsedTime, totalDuration);
            MediaIpcSrvManager.getInstance().notifyCurrentTimeMetaData(totalDuration, elapsedTime);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifySeekChange SourceNotifications");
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
                    "MtpManager notifyDbError SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify file Error.
     * @param errorType : Error type
     */
    public void notifyError(int errorType) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            if (errorType == Constants.ErrorStatus.FILE_READING_ERROR) {
                MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON, VOLUME_GROUP_ENTERTAINMENT);
                MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
                clearIpcAudioOnError();
            }
            mSourceNotifications.notifyError(errorType);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifyError SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Service callback method to notify mtp browse category list size.
     * @param listSize : browse list size
     */
    public void notifyBrowseCategoryListSize(int listSize) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyBrowseCategoryListSize(listSize);
            TraceLog.log(Log.WARN, TAG, "notifyBrowseCategoryListSize: " + listSize);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "notifyBrowseCategoryListSize"
                    + " SourceNotifications is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify current play list items.
     * @param browseItems  List of browse items.
     */
    public void notifyCurrentTrackListItems(BrowseList browseItems) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyCurrentTrackListItems(browseItems);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifyCurrentTrackListItems SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify the available character candidates.
     * @param characterCandidates : Available character Candidate String.
     */
    public void notifyAvailSearchCandicates(String characterCandidates) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyAvailSearchCandicates(characterCandidates);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager notifyCurrentTrackListItems SourceNotifications");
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
            TraceLog.log(Log.WARN, TAG, "notifyCurrentPlayListChanged");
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
     * @brief Method to set usb port list.
     * @param usbPortList : sub port list
     * @param sourceType : source type
     */
    private void setUsbPortList(List<String> usbPortList, int sourceType) {
        TraceLog.entryLog();
        if (mMtpInterface != null) {
            if (usbPortList != null) {
                TraceLog.log(Log.INFO, TAG, "setUsbPortList : " + usbPortList.toString()
                        + " source: " + sourceType);
                mMtpInterface.setUsbPortList(usbPortList, sourceType);
            } else {
                TraceLog.log(Log.INFO, TAG, "usbPortList is null");
            }
        }  else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MtpManager setUsbPortList mMtpInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start connection wait timer
     */
    private void startConnectionWaitTimer() {
        TraceLog.entryLog();
        if (mConnectionStatus != Constants.ConnectionStatus.CONNECTED) {
            mConnectionWaitTimerStarted = true;
            mConnectionWaitTimeoutHandler.removeCallbacks(mConnectionWaitTimeoutAction);
            mConnectionWaitTimeoutHandler.postDelayed(mConnectionWaitTimeoutAction, CONNECTION_WAIT_TIMEOUT);
        } else {
            updateServiceInitStatus();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To update service initialization status
     */
    private void updateServiceInitStatus() {
        TraceLog.entryLog();
        if (mServiceConnection != null && !mIsServiceInitialized) {
            mIsServiceInitialized = true;
            mServiceConnection.onServiceInitialized(mServiceType);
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
            if (trackName == null
                    || trackName.equals(DEFAULT_METADATA_VALUE)
                    || trackName.equals(EMPTY_STRING)) {
                trackName = handleIpcSongTitleNotAvailable(trackName);
            }
        }
        TraceLog.log(Log.INFO, TAG, " AFTER  trackName :" + trackName);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_GET_TRACK_NAME, trackName);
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_GET_ARTIST_NAME, artistName);
        TraceLog.exitLog();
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_GET_ALBUM_NAME, albumName);
        TraceLog.exitLog();
        return albumName;
    }

    /**
     * @brief Function to get info code
     * @return int : info code
     */
    private int getInfoCode() {
        TraceLog.entryLog();
        int infoCode = (mSourceType == Constants.SourceType.USB1)
                ? IpcManagerConstants.MediaInfoCode.USB1
                : IpcManagerConstants.MediaInfoCode.USB2;
        TraceLog.log(Log.INFO, TAG, "infoCode--->  : " + infoCode);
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_SHOW_IPC_INFO_CALLED);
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
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_SHOW_IPC_INFO,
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_SND_IPC_TRACK_INFO);
        if (mSourceNotifications != null && mMediaConfigManager != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                String sourceName = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.cluster_usb_text);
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_HNL_IPC_TRACK_TLE_NOT_AVL);
        if (mMediaConfigManager != null) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())
                    || mMediaConfigManager.validateVehicleModel(Constants.getBevBaseModels())) {
                if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                    trackName = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.cluster_unknown_text);
                    TraceLog.log(Log.INFO, TAG, "trackName " + trackName);
                } else {
                    trackName = DEFAULT_METADATA_VALUE;
                }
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MTP_MGR_CLR_IPC_AUDIO);
        if (mMediaConfigManager != null && mSourceNotifications != null
                && mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels()) && mESystemState != null
                && mESystemState == ESystemState.FULL) {
            MediaIpcSrvManager.getInstance().notifyClearAudio();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to send last seek position
     */
    public void notifyLastSeekProgress() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB_NOTIFY_LAST_SEEK_PROGRESS,
                    new Integer[] {mLastTimePosition, mTotalTimeDuration});
            mSourceNotifications.notifyProgressUpdate(mLastTimePosition, mTotalTimeDuration);
        }
        TraceLog.exitLog();
    }
}