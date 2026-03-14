/**
 * @file        UsbManager.java
 * @brief       This class is responsible for managing USB tasks like fetching song details and
 *              playing.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

import static android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION;
import static com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaFileProvider.getUriForFile;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_OFF;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_ON;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.VOLUME_GROUP_ENTERTAINMENT;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DATABASE_UPDATE_FAILED;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_ONE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_INT_VALUE_TWO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_IN_SAMPLE_SIZE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_METADATA_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_OFFSET;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_SERIAL_NUMBER;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_SONG_ID;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.MAX_ELAPSED_TIME;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.MINIMUM_SECONDS_TO_SKIP_CURRENT_SONG;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SeekDirection.FAST_REWIND;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SeekStatus.SEEK_START;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.UNKNOWN_ERROR;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MountStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ISourceBase;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.mediaplayer.IEventListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.mediaplayer.UsbMusicPlayer;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaIpcSrvManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaUtils;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.usb.MediaListItem;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief This class is responsible for managing USB tasks
 *        like fetching song details and playing.
 */
public class UsbManager implements ISourceBase, ISourceBase.ISourceBrowse, IEventListener,
        IUsbManagerListener {

    /**
     * Constant for PROGRESS_ZERO
     */
    private static final int PROGRESS_ZERO = 0;

    /**
     * Constant for EMPTY_STRING
     */
    private static final String EMPTY_STRING = "";

    /**
     * Constant for CONNECTION_WAIT_TIMEOUT
     */
    private static final int CONNECTION_WAIT_TIMEOUT = 15000;

    /**
     * Constant for Pop_delay time
     */
    private static final int POP_UP_DELAY = 2550;

    /**
     * Member variable for keeping the instance of UsbMusicPlayer.
     */
    private final UsbMusicPlayer mUsbMusicPlayer = new UsbMusicPlayer();

    /**
     * Member variable for keeping the instance of DatabaseManager
     */
    private final DatabaseManager mDatabaseManager = DatabaseManager.getDatabaseManager();

    /**
     * Member variable for keeping the singleton instance of MediaConfigManager
     */
    private MediaConfigManager mMediaConfigManager = MediaConfigManager.getInstance();

    /**
     * Member variable for keeping the media list.
     */
    private List<MediaListItem> mMediaList = new ArrayList<>();

    /**
     * Member variable for keeping the shuffled media list.
     */
    private final List<Integer> mMediaShuffleList = new ArrayList<>();

    /**
     *  Member variable for synchronizing the usb process
     */
    private final Object mUsbConnectSyncObject = new Object();

    /**
     * Member variable for keeping the context.
     */
    private Context mContext;

    /**
     * Member variable for keeping the current song index.
     */
    private int mCurrentSongIndex;

    /**
     * Member variable for keeping the resume song index.
     */
    private int mResumeSongIndex;

    /**
     * Member variable for previous skip direction.
     */
    private int mPreviousSkipDirection = Constants.SkipDirection.NEXT;

    /**
     * Member variable for keeping the instance of Settings Manager
     */
    private MediaSettingsManager mMediaSettingsManager =
            MediaSettingsManager.getMediaSettingsManager();

    /**
     * Member variable for keeping the MediaMetaData.
     */
    private MediaMetaData mMediaMetaData;

    /**
     * Member variable for keeping the Connection status.
     */
    private int mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;

    /**
     * Member variable for keeping the Error status.
     */
    private int mErrorStatus = Constants.ErrorStatus.NO_ERROR;

    /**
     * Member variable for keeping the ShuffledSongIndex.
     */
    private int mShuffledSongIndex;

    /**
     * Member variable for keeping the shuffle status.
     */
    private int mShuffleStatus;

    /**
     * Member variable for keeping the repeat status.
     */
    private int mRepeatStatus;

    /**
     * Member variable for keeping required screen width for cover art scaling.
     */
    private int mRequiredWidth = 1024;
    /**
     * Member variable for keeping required screen height for cover art scaling.
     */
    private int mRequiredHeight = 720;

    /**
     * Member variable for keeping the instance of ISourceNotifications.
     */
    private @Nullable ISourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of SourceStateInfo.
     */
    private SourceStateInfo mSourceStateInfo;

    /**
     * Member variable for keeping the instance of Indexing Status.
     */
    private final MediaIndexingStatus mMediaIndexingStatus
            = new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE, mMediaList.size());

    /**
     * Member variable for keeping the last time position
     */
    private int mLastTimePosition;

    /**
     * Member variable for keeping the total time position
     */
    private int mTotalTimeDuration;

    /**
     * Member variable for keeping the last song Id
     */
    private int mLastSongId = INVALID_VALUE;

    /**
     * Member variable for keeping the last file name
     */
    private String mLastFileName;

    /**
     * Member variable for usb scanner interface object
     */
    private final UsbScannerInterface mUsbScannerInterface = new UsbScannerInterface();

    /**
     *  Member variable for synchronizing the shuffled callbacks
     */
    private final Object mShuffledSyncObject = new Object();

    /**
     * Member function to store cover art path
     */
    private String mCoverArtPath;

    /**
     * Member variable to store source Id
     */
    private int mSourceType;

    /**
     * Member variable to store usb port Id
     */
    private String mUsbPortId;

    /**
     * Member variable to store service type
     */
    private String mServiceType;

    /**
     * Member variable to store playback started state
     */
    private boolean mIsPlaybackStarted;

    /**
     * Member variable to store fast playlist ready state
     */
    private boolean mIsFastPlaylistReady;

    /**
     * Member variable to store unsupported file number
     */
    private int mUnsupportedFileNum = 0;

    /**
     * member variable to keep the current Play status.
     */
    private int mCurrentPlayStatus = Constants.PlayStatus.INVALID;

    /**
     * Member variable for keeping the instance of IServiceConnection.
     */
    @Nullable
    private IServiceConnection mServiceConnection;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store indexing status of each volume
     */
    private List<StorageVolumeInfo.Id> mScanCompletedVolumeList = new ArrayList<>();

    /**
     * Variable to keep the connection wait timer started state
     */
    private boolean mConnectionWaitTimerStarted = false;

    /**
     * Variable to keep the service initialized state
     */
    private boolean mIsServiceInitialized = false;

    /**
     * Variable to hold source is ready for playback.
     */
    private boolean mUsbSourceReady = false;

    /**
     * Runnable to define the Reading pop_up two sec delay
     */
    private Handler mReadyDelayHandler = new Handler();

    /**
     * Variable holding playback handler instance
     * */
    private Handler mPlaybackHandler;

    /**
     * Variable holding playback handler thread instance
     * */
    private HandlerThread mPlaybackHandlerThread;

    /**
     * Variable to keep the object of connection wait timeout handler
     */
    private Handler mConnectionWaitTimeoutHandler = new Handler();

    /**
     * Member variable for keeping ESystemState.
     */
    private ESystemState mESystemState;

    /**
     * Member variable for keeping device serial number.
     */
    private String mSerialNumber = DEFAULT_SERIAL_NUMBER;

    /**
     *  Member variable for synchronizing the play-scan blocks
     */
    private final Object mUsbSyncObject = new Object();

    /**
     * Handler variable.
     */
    private Handler mHandler = new Handler();

    /**
     * Runnable to define the object of connection wait timeout action
     */
    private Runnable mConnectionWaitTimeoutAction = new Runnable() {
        @Override
        public void run() {
            mConnectionWaitTimerStarted = false;
            if (mServiceConnection != null && !mIsServiceInitialized) {
                mIsServiceInitialized = true;
                mServiceConnection.onServiceInitialized(mServiceType);
            }
        }
    };

    /**
     * Variable to define startup delay action
     */
    private Runnable mReadyDelayAction = new Runnable() {
        @Override
        public void run() {
            TraceLog.log(Log.INFO, TAG, "Delay_pop_up_timer");
            if (mSourceNotifications != null) {
                notifyReady();
            }
        }
    };

    /**
     * @brief UsbManager constructor
     * @param sourceType : source type
     * @param serviceType : service type
     * @param portId : port id
     */
    public UsbManager(int sourceType, String serviceType, String portId) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mSourceType = sourceType;
        mUsbPortId = portId;
        mServiceType = serviceType;
        mSourceStateInfo = new SourceStateInfo(mSourceType);
    }

    /**
     * @brief API to get USB connection status
     * @param context : application context
     * @return int : current connection status
     */
    @Override
    public int getConnectionStatus(Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "USB connection status: " + mConnectionStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_CONN_STATUS, mConnectionStatus);
        TraceLog.exitLog();
        return mConnectionStatus;
    }

    /**
     * @brief Method to get the device type
     * @return int : device type
     */
    @Override
    public int getDeviceType() {
        return Constants.DeviceType.MSC;
    }

    /**
     * @brief Class initialisation logic will be handled here.
     * @param context : Context of application
     * @param serviceConnection : IServiceConnection
     */
    @Override
    public void init(Context context, final IServiceConnection serviceConnection) {
        TraceLog.entryLog();
        mContext = context;
        mServiceConnection = serviceConnection;
        mIsServiceInitialized = false;
        mUsbSourceReady = false;
        mConnectionStatus = Constants.SourceState.DEVICE_DISCONNECTED;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        mScanCompletedVolumeList.clear();
        mRepeatStatus = mDatabaseManager.getRepeatStatus(getCurrentSource());
        mShuffleStatus = mDatabaseManager.getShuffleStatus(getCurrentSource());
        mUsbScannerInterface.init(mContext, this, mSourceType, mServiceType, mUsbPortId);
        mLastSongId = mUsbScannerInterface.getLastFileIndex();
        mLastFileName = mUsbScannerInterface.getLastFileName();
        mLastTimePosition = mUsbScannerInterface.getLastTimePosition();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_DEV_ATTACH_RESUME_SONG_INFO1,
                new Integer[]{ mLastSongId, mLastTimePosition});
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_DEV_ATTACH_RESUME_SONG_INFO2,
                mLastFileName);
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
        synchronized (mUsbSyncObject) {
            if (mSourceNotifications != null) {
                TraceLog.log(Log.INFO, TAG, "Player Already available");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_START_NOTIFCTN_AVAIL);
                TraceLog.exitLog();
                return;
            }
            mSourceNotifications = sourceNotifications;
            MediaCommonData.getMediaCommonData().setCurrentSource(mSourceType);
            mUsbMusicPlayer.releasePlayer();
            mUsbMusicPlayer.setPlayer();
            mUsbMusicPlayer.setAudioAttributes(MediaAudioManager.getInstance()
                    .getAudioAttributes(mServiceType));
            mUsbMusicPlayer.setEventListener(this);
            mRepeatStatus = mDatabaseManager.getRepeatStatus(getCurrentSource());
            mShuffleStatus = mDatabaseManager.getShuffleStatus(getCurrentSource());
            int indexingStatus = mMediaIndexingStatus.getIndexingProgress();
            TraceLog.log(Log.INFO, TAG, "indexingStatus: " + indexingStatus);
            int sourceStatus = Constants.SourceState.READING;
            if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL) {
                sourceStatus = Constants.SourceState.EIS_STATE_ABNORMAL;
            } else if (mConnectionStatus != Constants.ConnectionStatus.CONNECTED) {
                sourceStatus = Constants.SourceState.DEVICE_DISCONNECTED;
            } else {
                TraceLog.log(Log.INFO, TAG, "setScanPriority");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SET_SCAN_PRIORITY);
                mUsbScannerInterface.setScanPriority();
                if (!mMediaList.isEmpty()) {
                    if (indexingStatus == Constants.IndexingStatus.COMPLETED) {
                        setShuffledList();
                    }
                    if (!mUsbSourceReady) {
                        TraceLog.log(Log.INFO, TAG, "readyDelayAction on start");
                        popUpTimer();
                    } else {
                        if (mIsFastPlaylistReady) {
                            TraceLog.log(Log.INFO, TAG, "mIsFastPlaylistReady on start");
                            sourceStatus = Constants.SourceState.READY;
                        }

                    }
                } else {
                    if (indexingStatus == Constants.IndexingStatus.COMPLETED) {
                        sourceStatus = Constants.SourceState.NO_MEDIA_FILES;
                    } else {
                        if (!mUsbSourceReady) {
                            TraceLog.log(Log.INFO, TAG, "mediaList empty:  readyDelayAction on start");
                            popUpTimer();
                        }
                    }
                }
            }
            TraceLog.log(Log.INFO, TAG, "sourceStatus: " + sourceStatus);
            if (sourceStatus != Constants.SourceState.READY) {
                MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON, VOLUME_GROUP_ENTERTAINMENT);
                MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
            } else {
                MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_OFF,
                        VOLUME_GROUP_ENTERTAINMENT);
                MediaAudioManager.getInstance().requestChangeMuteState(MUTE_OFF);
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_STATUS_DET,
                    new Integer[]{indexingStatus, sourceStatus});
            if (mSourceNotifications != null) {
                mSourceStateInfo.setSourceStatus(sourceStatus);
                mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
                mSourceNotifications.notifyShuffleStatus(mShuffleStatus);
                mSourceNotifications.notifyRepeatStatus(mRepeatStatus);
                mSourceNotifications.notifyIndexingStatus(mMediaIndexingStatus);
                showIpcInfo(Constants.IpcNotificationType.IPC_DEFAULT, null);
            }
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_EIS_STATE_CHANGE, state.name());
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
        TrackInfo trackInfo = getCurrentTrackInfo();
        if (!mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
            if (audioMode != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_AUDIO_MODE_CHANGE, audioMode.name());
                if (audioMode == EAudioMode.Off) {
                    MediaIpcSrvManager.getInstance().notifyClearAudio();
                } else if (audioMode == EAudioMode.On) {
                    showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, trackInfo);
                } else {
                    TraceLog.log(Log.INFO, TAG, "UsbManager onAudioModeChange invalid audiomode");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbManager onAudioModeChange audioMode is null");
                TraceLog.log(Log.INFO, TAG, "UsbManager onAudioModeChange audioMode is null ");
            }
        } else {
            showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, trackInfo);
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
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                TrackInfo trackInfo = getCurrentTrackInfo();
                showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, trackInfo);
            } else if (eSystemState == ESystemState.IDLE) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_ON_SYSTM_STATE_CHANGE_IDLE_REQ_AUDIO_CHANGE);
                MediaIpcSrvManager.getInstance().notifyClearAudio();
            } else if (mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels())
                    && eSystemState == ESystemState.FULL
                    && getErrorStatus() == Constants.ErrorStatus.FILE_ERROR) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_ON_SYSTM_STATE_CHANGE_FULL_CLR_AUDIO);
                MediaIpcSrvManager.getInstance().notifyClearAudio();
            } else if (eSystemState == ESystemState.FULL) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_ON_SYSTM_STATE_CHANGE_FULL_REQ_AUDIO_CHANGE);
                onAudioModeChange(EAudioMode.On);
            } else {
                TraceLog.log(Log.INFO, TAG, "onSystemStateChange invalid system state");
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
            mSourceNotifications = null;
            mUsbMusicPlayer.pausePlayer();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_STOP);
            if (getConnectionStatus(mContext) == Constants.ConnectionStatus.CONNECTED) {
                saveResumePlaybackInfo();
            }
            mUsbScannerInterface.startOrStopSearch(Constants.BrowseCategory.BROWSE_DEFAULT,
                    Constants.SearchStatus.SEARCH_STOP_CANCEL, Constants.EMPTY_STRING);
            mUsbMusicPlayer.stopPlayer();
            mUsbMusicPlayer.releasePlayer();
            mCurrentPlayStatus = Constants.PlayStatus.INVALID;
            mIsPlaybackStarted = false;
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
        return Constants.AvailabilityStatus.AVAILABLE;
    }

    /**
     * @brief API to get current playing track info.
     * @return TrackInfo : current playing track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TrackInfo currentTrackInfo = null;
        if (!mMediaList.isEmpty()) {
            int songCount;
            if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_OFF) {
                songCount = mCurrentSongIndex;
            } else {
                songCount = mShuffledSongIndex;
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_CUR_TRK_INFO,
                    "songCount : " + songCount + "total track:" + mMediaList.size());
            TraceLog.log(Log.INFO, TAG, "songCount: " + songCount + "total track: :" + mMediaList.size());
            currentTrackInfo = new TrackInfo(mMediaMetaData, songCount + 1, mMediaList.size());
        } else {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_CRNT_TRK_EMPTY_MEDIA_LIST);
        }
        TraceLog.exitLog();
        return currentTrackInfo;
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
     * @brief Function to get album art path
     * @return String : Album art path
     */
    @Override
    public String getCurrentAlbumArt() {
        return mCoverArtPath;
    }

    /**
     * @brief API to play song from USB
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        synchronized (mUsbSyncObject) {
            if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.EIS_STATE_ABNORMAL) {
                TraceLog.log(Log.INFO, TAG, "EIS Abnormal State");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_EIS_ABNORMAL_STATE);
                return;
            }
            if (mSourceNotifications != null) {
                boolean isEmpty = mMediaList.isEmpty();
                TraceLog.log(Log.INFO, TAG, "is empty: " + isEmpty);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_MED_LIST_EMPTY_VALUE, isEmpty);
                boolean isPaused = mUsbMusicPlayer.isSourceSet();
                TraceLog.log(Log.INFO, TAG, "is pause: " + isPaused);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_MUSIC_PLYR_PAUSE_VALUE, isPaused);
                if (isPaused && !isEmpty) {
                    // If UsbMusicPlayer is currently in paused mode, resume play
                    TraceLog.log(Log.INFO, TAG, "play: isPaused true");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_PAUSED);
                    mUsbMusicPlayer.resume();
                } else {
                    // If UsbMusicPlayer is not started, start player with initial song
                    int size = mMediaList.size();
                    TraceLog.log(Log.INFO, TAG, "play: mediaList.size " + size);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_MEDIA_LIST_SIZE, size);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_ISFASTPLAYLIST, mIsFastPlaylistReady);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PLAYBACKSTART, mIsPlaybackStarted);
                    TraceLog.log(Log.INFO, TAG, "play: IsFastPlaylistReady :" + mIsFastPlaylistReady
                            + "IsPlaybackStarted :" + mIsPlaybackStarted);
                    TraceLog.log(Log.INFO, TAG, "mCurrentPlayStatus : " + mCurrentPlayStatus);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_CURR_PLAY_STATUS, mCurrentPlayStatus);
                    if (size > 0 && mIsFastPlaylistReady && !mIsPlaybackStarted && mUsbSourceReady) {
                        TraceLog.log(Log.INFO, TAG, "play()");
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_NORMAL_PLAY);
                        if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.READY) {
                            mIsPlaybackStarted = true;
                            TraceLog.log(Log.INFO, TAG, " mIsPlaybackStarted : " + mIsPlaybackStarted);
                        }
                        handleSongToPlayer(Constants.SongChangeTrigger.NORMAL_PLAY_START);
                    } else if (mCurrentPlayStatus == Constants.PlayStatus.STOP) {
                        TraceLog.log(Log.INFO, TAG, "mCurrentPlayStatus is STOP ...!!! ");
                        mUsbMusicPlayer.setCurrentProgress(PROGRESS_ZERO);
                        handleSongToPlayer(Constants.SongChangeTrigger.NORMAL_PLAY_START);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "play trigger cancelled");
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbManager play mSourceNotifications");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is to play browse context song
     * @param itemContext : Object containing detail of selected browse item
     */
    @Override
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        if (itemContext != null) {
            boolean isCurrentList = itemContext.getIsTrackList();
            BrowseContext activeBrowseContext;
            TraceLog.log(Log.INFO, TAG, "isCurrentList: " + isCurrentList);
            mLogUtility.info(MediaServiceLogIds.MEDIA_USB_MGR_PL_CNTXT_IS_CRNT_LIST, isCurrentList);
            if (isCurrentList) {
                activeBrowseContext = mUsbScannerInterface.getActivePlayingContext();
            } else {
                activeBrowseContext = mUsbScannerInterface.getActiveBrowsingContext();
            }
            String parentId = activeBrowseContext.getItemId();
            TraceLog.log(Log.INFO, TAG, "parentId: " + parentId);
            String selectedSongId = itemContext.getItemId();
            TraceLog.log(Log.INFO, TAG, "selectedSongId: " + selectedSongId);
            int currentSongId = mMediaList.get(mCurrentSongIndex).getId();
            TraceLog.log(Log.INFO, TAG, "currentSongId: " + currentSongId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_CNTXT_PARENT_ID, parentId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_CNTXT_SONG_ID, selectedSongId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_CNTXT_CURR_SONG_ID, currentSongId);
            int categoryType = itemContext.getCategoryType();
            int playlistType = mUsbScannerInterface.getPlayListType(categoryType);
            int newSongIndex;
            boolean isCurrentPlayList = mUsbScannerInterface.isCurrentPlayingList(activeBrowseContext);
            TraceLog.log(Log.INFO, TAG, "isCurrentPlayList: " + isCurrentPlayList);
            if (playlistType == Constants.PlaylistType.CATEGORY) {
                if (!isCurrentList) {
                    CategoryListItem.Id categoryBrowseListItemId
                            = mUsbScannerInterface.getCategoryListItemId(Integer.parseInt(parentId));
                    mMediaList = mUsbScannerInterface.getCategoryPlaylist(categoryBrowseListItemId,
                            categoryType);
                }
                newSongIndex = getSongIndexFromId(Integer.parseInt(selectedSongId));
                //Set active playing context attributes
                BrowseContext activePlayingContext = mUsbScannerInterface.getActivePlayingContext();
                activePlayingContext.setItemId(parentId);
                activePlayingContext.setCategoryType(categoryType);
            } else {
                if (!isCurrentList) {
                    FolderFileListItem.Id folderBrowseItemId
                            = mUsbScannerInterface.getFolderFileListItemId(Integer.parseInt(parentId));
                    mMediaList = mUsbScannerInterface.getFolderPlaylist(folderBrowseItemId,
                            categoryType);
                }
                newSongIndex = getSongIndexFromId(Integer.parseInt(selectedSongId));
                BrowseContext activePlayingContext = mUsbScannerInterface.getActivePlayingContext();
                activePlayingContext.setItemId(parentId);
                activePlayingContext.setCategoryType(categoryType);
                mUsbScannerInterface.onSelectSongFromFolder();
            }
            if ((newSongIndex != INVALID_VALUE && Integer.parseInt(selectedSongId) != currentSongId)
                    || (newSongIndex != INVALID_VALUE && !isCurrentPlayList)) {
                mCurrentSongIndex = newSongIndex;
                mUsbMusicPlayer.setCurrentProgress(PROGRESS_ZERO);
                if (!isCurrentPlayList) {
                    setShuffledList();
                }
                if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_ON) {
                    mShuffledSongIndex = mMediaShuffleList.indexOf(newSongIndex);
                }
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_CNTXT_SHFL_SONG_INDEX, mShuffledSongIndex);
                TraceLog.log(Log.INFO, TAG, "mShuffledSongIndex :" +  mShuffledSongIndex);
                handleSongToPlayer(Constants.SongChangeTrigger.FILE_SELECTION);
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_CNTET_INVALD_INDEX);
            }

            //Notify HMI if current playing context changed
            if ((!itemContext.getIsTrackList() && !isCurrentPlayList) && (mSourceNotifications != null)) {
                TraceLog.log(Log.INFO, TAG, "USB Playing list changed");
                mSourceNotifications.notifyCurrentPlayListChanged();
            }
            int size = mMediaList.size();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_MEDIA_LIST_SIZE, size);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PL_CNTXT_SONG_INDICES,
                    new Integer[]{newSongIndex, mCurrentSongIndex});
            TraceLog.log(Log.INFO, TAG, "mCurrentSongIndex : " + mCurrentSongIndex
                    + "newSongIndex : " + newSongIndex);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbManager playUsingContext BrowseContext");
        }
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
        return mUsbScannerInterface.getSearchItemSize(searchString, categoryType);
    }

    /**
     * @brief This function is to get search character candidates
     * @return String : search character candidates
     */
    @Override
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mUsbScannerInterface.getSearchCharacterCandidates();
    }

    /**
     * @brief Function to get ABC index
     * @return List : List of ABC index
     */
    @Override
    public List<AbcSectionIndex> getAbcIndexTable() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mUsbScannerInterface.getAbcIndexTable();
    }

    /**
     * @brief Function which informs service the browse has exited
     */
    @Override
    public void exitBrowse() {
        TraceLog.entryLog();
        mUsbScannerInterface.exitBrowse();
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
        return mUsbScannerInterface.getRootFolderListSize();
    }

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    @Override
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        mUsbScannerInterface.selectRootFolderItem(index);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    @Override
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        return mUsbScannerInterface.isCurrentPlayingList(browseContext);
    }

    /**
     * @brief API to pause current song
     */
    @Override
    public void pause() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PAUSE, mCurrentPlayStatus);
        mUsbMusicPlayer.pausePlayer();
        if (mSourceNotifications != null) {
            if (isResumePlaybackSupported()) {
                mCurrentPlayStatus = Constants.PlayStatus.PAUSE;
                mSourceNotifications.notifyPlayStatus(mCurrentPlayStatus);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief API to skip  current song to next or previous.
     * @param direction : skip direction
     * @param skipCount : skip count
     */
    @Override
    public void skip(int direction, int skipCount) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "skip: direction " + direction + " mediaList " + mMediaList
                .size());
        TraceLog.log(Log.INFO, TAG, "skip: mCurrentSongIndex before skip: " + mCurrentSongIndex);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SKIP_DETAILS, new Integer[]{direction, mMediaList
                .size(), mCurrentSongIndex});
        if (mPlaybackHandler != null && mPlaybackHandler.hasMessages(Constants.SKIP_ON_COMPLETION)) {
            mPlaybackHandler.removeMessages(Constants.SKIP_ON_COMPLETION);
        }

        for (int i = 0; i < skipCount; i++) {
            if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_OFF) {
                mCurrentSongIndex = getUnShuffledIndex(direction);

            } else if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_ON) {
                mCurrentSongIndex = getShuffledIndex(direction);
            } else {
                TraceLog.log(Log.INFO, TAG, "skip Invalid shuffle status");
            }
            if (i == 0) {
                mUsbMusicPlayer.setCurrentProgress(PROGRESS_ZERO);
            }
        }
        TraceLog.log(Log.INFO, TAG, "skip: mCurrentSongIndex after skip: " + mCurrentSongIndex);
        int songChangeTrigger = (direction == Constants.SkipDirection.NEXT)
                ? Constants.SongChangeTrigger.FILE_SKIP_NEXT
                : Constants.SongChangeTrigger.FILE_SKIP_PREV;
        handleSongToPlayer(songChangeTrigger);
        mPreviousSkipDirection = direction;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : Required seek time
     */
    @Override
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "jumpToPosition: " + seekTime);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_CURR_PLAY_STATUS, mCurrentPlayStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_JUMP_TO_POS_SEEK_TIME, seekTime);
        if (mUsbMusicPlayer.isSourceSet()) {
            mUsbMusicPlayer.seekToValue(seekTime);
        } else if (isLastSong() && (mCurrentPlayStatus == Constants.PlayStatus.STOP)) {
            TraceLog.log(Log.INFO, TAG, "seekTime : " + seekTime);
            mUsbMusicPlayer.setCurrentProgress(seekTime);
            handleSongToPlayer(Constants.SongChangeTrigger.NORMAL_PLAY_START);
        } else {
            TraceLog.log(Log.INFO, TAG, "jumpToPosition cancelled ");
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
        return (mCurrentPlayStatus == Constants.PlayStatus.PLAY);
    }

    /**
     * @brief This function will be called when service stop
     */
    @Override
    public void destroy() {
        TraceLog.entryLog();
        saveResumePlaybackInfo();
        mUsbScannerInterface.destroy();
        if (mServiceConnection != null) {
            mServiceConnection.onServiceDeinitialized(mServiceType);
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
        stopPlaybackHandlerThread();
        mUsbScannerInterface.unRegisterEvents();
        stop();
        TraceLog.exitLog();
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
     * @brief This function is called when a USB is attached
     * @param serialNumber : Serial number of device
     */
    @Override
    public void deviceAttached(String serialNumber) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_DEV_ATTACH_SERIAL_NUM, serialNumber);
        mSerialNumber = serialNumber;
        startPlaybackHandlerThread();
        mConnectionStatus = Constants.ConnectionStatus.CONNECTED;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.READING);
        TraceLog.log(Log.INFO, TAG,
                "deviceAttached setSourceStatus " + mSourceStateInfo.getSourceStatus());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_DEV_ATTACH_SRC_STATUS,
                new Integer[]{mSourceStateInfo.getSourceStatus(),
                        mUsbScannerInterface.isResumePlaybackNeeded() ? 1 : 0});
        int usbAutoPlayStatus = mMediaSettingsManager.getAutoPlaySettings();
        String currentActivePortId = MediaCommonData.getMediaCommonData()
                .getCurrentActiveUsbPortId(mSourceType);
        if (mSourceNotifications != null || (TextUtils.equals(currentActivePortId, mUsbPortId)
                && usbAutoPlayStatus == Constants.AutoPlayStatus.AUTO_PLAY_ON)) {
            mUsbScannerInterface.setScanPriority();
            if (mSourceNotifications != null) {
                TraceLog.log(Log.INFO, TAG, "deviceAttached_delay");
                popUpTimer();
            }
        }
        if (mUsbScannerInterface.isResumePlaybackNeeded()) {
            startResumePlayBack();
            AsyncTask.execute(() -> preparePlayList());
        } else {
            mLastSongId = INVALID_VALUE;
            mLastFileName = EMPTY_STRING;
            mLastTimePosition = 0;
        }

        if (mServiceConnection != null && !mIsServiceInitialized) {
            mIsServiceInitialized = true;
            mServiceConnection.onServiceInitialized(mServiceType);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when a device is detached
     * @param serialNumber : Serial number of device
     */
    @Override
    public void deviceDetached(String serialNumber) {
        TraceLog.entryLog();
        stopPlaybackHandlerThread();
        synchronized (mUsbConnectSyncObject) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_DEV_DETACH_SERIAL_NUM, serialNumber);
            mSerialNumber = DEFAULT_SERIAL_NUMBER;
            mReadyDelayHandler.removeCallbacksAndMessages(null);
            mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;
            mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
            String currentActivePortId = MediaCommonData.getMediaCommonData()
                    .getCurrentActiveUsbPortId(mSourceType);
            if (mSourceNotifications != null && TextUtils.equals(currentActivePortId, mUsbPortId)) {
                if (MediaServiceManager.getMediaServiceManager().isMediaServiceReady()) {
                    setShuffleStatus(Constants.ShuffleStatus.SHUFFLE_OFF);
                    setRepeatStatus(Constants.RepeatStatus.REPEAT_OFF);
                } else {
                    TraceLog.log(Log.INFO, TAG, "MediaService is not Ready");
                }
                saveResumePlaybackInfo();
                //Set Elapsed time in DB
                setElapsedTime();
            }
            mErrorStatus = Constants.ErrorStatus.NO_ERROR;
            mMediaList.clear();
            mCurrentSongIndex = 0;
            mResumeSongIndex = 0;
            mUnsupportedFileNum = 0;
            mTotalTimeDuration = Constants.INVALID_VALUE;
            mUsbMusicPlayer.stopPlayer();
            mUsbMusicPlayer.releasePlayer();
            mMediaIndexingStatus.setCount(0);
            mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.NOT_AVAILABLE);
            if (mSourceNotifications != null) {
                mSourceNotifications.notifyIndexingStatus(mMediaIndexingStatus);
                showIpcInfo(Constants.IpcNotificationType.IPC_DEFAULT, null);
            }
            mIsPlaybackStarted = false;
            mIsFastPlaylistReady = false;
            mUsbSourceReady = false;
            mCurrentPlayStatus = Constants.PlayStatus.INVALID;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    @Override
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mErrorStatus;
    }

    /**
     * @brief Function to get current indexing status
     * @return MediaIndexingStatus : Current indexing status object
     */
    @Override
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_INDEXING_STATUS,
                mMediaIndexingStatus.getIndexingProgress());
        return mMediaIndexingStatus;
    }

    /**
     * @brief Function to start Or Stop Search
     * @param categoryType : category Type
     * @param searchStatus : search Status
     * @param searchData : search data
     */
    @Override
    public void startOrStopSearch(int categoryType, int searchStatus, String searchData) {
        TraceLog.entryLog();
        mUsbScannerInterface.startOrStopSearch(categoryType, searchStatus, searchData);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get browse list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of the browse list
     */
    @Override
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mUsbScannerInterface.getCategoryListSize(browseContext);
    }

    /**
     * @brief Function to get folder list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of folder list
     */
    @Override
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mUsbScannerInterface.getFolderListSize(browseContext);
    }

    /**
     * @brief Function to get current track list size
     * @return int : current track list size
     */
    @Override
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mUsbScannerInterface.getCurrentTrackListSize();
    }

    /**
     * @brief This function is to get category list item
     * @param browseFilter : Filter for browse list
     */
    @Override
    public void getCategoryListItems(final BrowseFilter browseFilter) {
        TraceLog.entryLog();
        AsyncTask.execute(new Runnable() {
            @Override
            public void run() {
                BrowseList browseList = mUsbScannerInterface.getCategoryListItems(browseFilter);
                if (mSourceNotifications != null) {
                    mSourceNotifications.notifyCategoryListItems(browseList);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "UsbManager getCategoryListItems mSourceNotifications");
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get folder list item
     * @param browseFilter : Filter for browse list
     */
    @Override
    public void getFolderItems(final BrowseFilter browseFilter) {
        TraceLog.entryLog();
        AsyncTask.execute(new Runnable() {
            @Override
            public void run() {
                BrowseList browseList =  mUsbScannerInterface.getFolderListItems(browseFilter);
                if (mSourceNotifications != null && browseList != null) {
                    mSourceNotifications.notifyCategoryListItems(browseList);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "UsbManager getFolderItems mSourceNotifications");
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get current track list items
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    @Override
    public void getCurrentTrackListItems(final int startIndex, final int count) {
        TraceLog.entryLog();
        AsyncTask.execute(() -> {
            BrowseList browseList =  mUsbScannerInterface.getCurrentTrackListItems();
            if (mSourceNotifications != null && browseList != null) {
                BrowseList resultBrowseList = new BrowseList(browseList.getListType(),
                        browseList.getCategoryType(), new ArrayList<>());
                TraceLog.log(Log.INFO, TAG, "resultBrowseList initialized with "
                        + resultBrowseList.toString());
                TraceLog.log(Log.INFO, TAG, "getCurrentTrackListItems: "
                        + browseList.getBrowseItemList().size() + " startIndex:"
                        + startIndex + "count: " + count);
                List<BrowseItem> list = browseList.getBrowseItemList();
                mLogUtility.info(MediaServiceLogIds.MEDIA_USB_MGR_CRNT_TRK_INDEX_COUNT,
                        new Integer[]{startIndex, count});
                List<BrowseItem> resultList = new ArrayList<>();
                if (list.size() >= (startIndex + count)) {
                    if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_ON) {
                        TraceLog.log(Log.INFO, TAG, "Preparing Shuffled List");
                        for (int i = startIndex; i < (startIndex + count); i++) {
                            resultList.add(list.get(mMediaShuffleList.get(i)));
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Preparing browse List");
                        for (int i = startIndex; i < (startIndex + count); i++) {
                            resultList.add(browseList.getBrowseItemList().get(i));
                        }
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "List size less than the count");
                }
                resultBrowseList.setBrowseItemList(resultList);
                if (mSourceNotifications != null) {
                    mSourceNotifications.notifyCurrentTrackListItems(resultBrowseList);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbManager getCurrentTrackListItems mSourceNotifications");
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get shuffle status
     * @return int : shuffle status
     */
    @Override
    public int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "USB shuffle status: " + mShuffleStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SHUFFLE_STATUS_TO_HMI, mShuffleStatus);
        TraceLog.exitLog();
        return mShuffleStatus;
    }

    /**
     * @brief Function to set shuffle status
     * @param shuffleStatus : Shuffle status
     */
    @Override
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "USB shuffle status: " + shuffleStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SHUFFLE_STATUS_FROM_HMI, shuffleStatus);
        synchronized (mShuffledSyncObject) {
            mShuffleStatus = shuffleStatus;
            long result = mDatabaseManager.setShuffleStatus(getCurrentSource(), mShuffleStatus);
            setShuffledList();
            if (mSourceNotifications != null) {
                if (result != DATABASE_UPDATE_FAILED) {
                    mSourceNotifications.notifyShuffleStatus(mShuffleStatus);
                } else {
                    mSourceNotifications.notifyDbError();
                }
                if (mConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
                    TrackInfo trackInfo = getCurrentTrackInfo();
                    if (trackInfo != null) {
                        mSourceNotifications.notifyTrackChange(trackInfo);
                    } else {
                        TraceLog.log(Log.WARN, TAG, "USB shuffle status trackInfo is null");
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "Device not connected");
                }
                if (mSourceNotifications != null) {
                    TraceLog.log(Log.INFO, TAG, "notifyCurrentPlayListChanged");
                    mSourceNotifications.notifyCurrentPlayListChanged();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get repeat status
     * @return int : Repeat status
     */
    @Override
    public int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "USB repeat status: " + mRepeatStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_REPEAT_STATUS_TO_HMI, mRepeatStatus);
        TraceLog.exitLog();
        return mRepeatStatus;
    }

    /**
     * @brief Method to get Device name
     * @return String : device name
     */
    @Override
    public String getDeviceName() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mUsbScannerInterface.getDeviceName();
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    @Override
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "USB repeat status: " + repeatStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_REPEAT_STATUS_FROM_HMI, repeatStatus);
        mRepeatStatus = repeatStatus;
        long result = mDatabaseManager.setRepeatStatus(getCurrentSource(), mRepeatStatus);
        if (mSourceNotifications != null) {
            if (result != DATABASE_UPDATE_FAILED) {
                mSourceNotifications.notifyRepeatStatus(mRepeatStatus);
            } else {
                mSourceNotifications.notifyDbError();
            }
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
            }
            if (seekInfo.getSeekStatus() == SEEK_START) {
                if (seekInfo.getSeekDirection() == FAST_REWIND
                        && mUsbMusicPlayer.getCurrentProgress()
                        < MINIMUM_SECONDS_TO_SKIP_CURRENT_SONG) {
                    skip(Constants.SkipDirection.PREV, Constants.DEFAULT_INT_VALUE_ONE);
                } else {
                    mUsbMusicPlayer.setPlayBackSpeed(seekInfo.getSeekDirection());
                }
            } else {
                TrackInfo trackInfo = getCurrentTrackInfo();
                if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                    showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, trackInfo);
                } else {
                    TraceLog.log(Log.WARN, TAG, "Invalid vehicle model ");
                }
                mUsbMusicPlayer.resetSpeed();
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "UsbManager seek seekInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function get invoked when an error occurred at {@link UsbMusicPlayer}
     * @param errorCode : Error code
     */
    @Override
    public void onError(int errorCode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "error code : " + errorCode + "isLastSong : " + isLastSong());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_ERR_TYPE, errorCode);
        if ((errorCode == Constants.FILE_NOT_SUPPORT_ERROR || errorCode == UNKNOWN_ERROR)
                && mConnectionStatus == Constants.ConnectionStatus.CONNECTED && mSourceNotifications != null) {
            mUsbMusicPlayer.releasePlayer();
            mUsbMusicPlayer.setPlayer();
            if (mPlaybackHandler != null) {
                mPlaybackHandler.removeCallbacksAndMessages(null);
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_ON_ERR_IS_LAST_SONG, isLastSong());
            mHandler.removeCallbacksAndMessages(null);
            mUnsupportedFileNum++;
            if (mUnsupportedFileNum >= mMediaList.size()) {
                notifyFileNotSupported();
            } else if (mCurrentSongIndex != mMediaList.size()) {
                TraceLog.log(Log.INFO, TAG, "skipping......");
                skip(mPreviousSkipDirection, Constants.DEFAULT_INT_VALUE_ONE);
            } else {
                TraceLog.log(Log.INFO, TAG, "Error not handled");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get serial number
     * @return String : serial number
     */
    @Override
    public String getSerialNumber() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SER_NO,
                "getSerialNumber:" + mSerialNumber);
        TraceLog.exitLog();
        return mSerialNumber;
    }

    /**
     * @brief This function get triggered when {@link UsbMusicPlayer} is ready for play
     */
    @Override
    public void onPrepared() {
        TraceLog.entryLog();
        resetFileNotSupportError();
        if (mSourceNotifications != null) {
            if (!mUsbMusicPlayer.isPauseActionPending()) {
                mCurrentPlayStatus = Constants.PlayStatus.PLAY;
            } else {
                mCurrentPlayStatus = Constants.PlayStatus.PAUSE;
                mUsbMusicPlayer.pausePlayer();
            }
            int emergencyCallInstantStatus = MediaServiceManager.getMediaServiceManager()
                    .getEmergencyCallInstantStatus();
            boolean keySenseMuteStatus
                    = MediaServiceManager.getMediaServiceManager().isKeySenseEntertainmentMuted();
            if ((emergencyCallInstantStatus == Constants.EPhoneCallStatus.STARTED || keySenseMuteStatus)
                    && mCurrentPlayStatus == Constants.PlayStatus.PLAY) {
                mCurrentPlayStatus = Constants.PlayStatus.PAUSE;
                mUsbMusicPlayer.pausePlayer();
            }
            mSourceNotifications.notifyPlayStatus(mCurrentPlayStatus);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_CURR_PLAY_STATUS, mCurrentPlayStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function get triggered when {@link UsbMusicPlayer} finish playing current song
     */
    @Override
    public void onCompleted() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            int connectionStatus = getConnectionStatus(mContext);
            TraceLog.log(Log.INFO, TAG, "USB connection status: " + connectionStatus);
            TraceLog.log(Log.INFO, TAG, "song error status: " + mErrorStatus);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_STATUS_ON_COMPLETED,
                    new Integer[]{connectionStatus, mErrorStatus});
            boolean lastSongStatus = isLastSong();
            if (connectionStatus == Constants.ConnectionStatus.CONNECTED && mErrorStatus == Constants
                    .ErrorStatus.NO_ERROR) {
                TraceLog.log(Log.INFO, TAG, "isLastSong " + lastSongStatus);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_STATUS_ON_COMPLETED_LAST_SONG_STATUS,
                        lastSongStatus);
                if (mRepeatStatus == Constants.RepeatStatus.REPEAT_OFF && lastSongStatus) {
                    mUsbMusicPlayer.setCurrentProgress(PROGRESS_ZERO);
                    mCurrentPlayStatus = Constants.PlayStatus.STOP;
                    mSourceNotifications.notifyPlayStatus(mCurrentPlayStatus);
                } else if (mRepeatStatus == Constants.RepeatStatus.REPEAT_ONE) {
                    mUsbMusicPlayer.setCurrentProgress(PROGRESS_ZERO);
                    handleSongToPlayer(Constants.SongChangeTrigger.FILE_SKIP_NEXT);
                } else {
                    changeSong(Constants.SkipDirection.NEXT, Constants.SongChangeTrigger.FILE_END);
                }
                mUsbMusicPlayer.resetSpeed();
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "UsbManager onCompleted mSourceNotifications");
        }
        TraceLog.exitLog();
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
     * @brief This method is triggered on current song completion
     * @param direction : skip direction
     * @param songChangeTrigger : song change trigger
     */
    private void changeSong(int direction, int songChangeTrigger) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "skip: direction " + direction + " mediaList " + mMediaList
                .size());
        TraceLog.log(Log.INFO, TAG, "skip: mCurrentSongIndex " + mCurrentSongIndex);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SKIP_DETAILS, new Integer[]{direction, mMediaList
                .size(), mCurrentSongIndex});
        mPreviousSkipDirection = direction;
        if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_OFF) {
            mCurrentSongIndex = getUnShuffledIndex(direction);
        } else if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_ON) {
            mCurrentSongIndex = getShuffledIndex(direction);
        } else {
            TraceLog.log(Log.INFO, TAG, "changeSong Invalid shuffle status");
        }
        mUsbMusicPlayer.setCurrentProgress(PROGRESS_ZERO);
        handleSongToPlayer(songChangeTrigger);
        TraceLog.exitLog();
    }

    /**
     * @brief This function get triggered when {@link UsbMusicPlayer} in interval of one second to
     *        update current progress
     * @param timeInMilliSec : Current progress in millisecond
     */
    @Override
    public void notifySeekChange(int timeInMilliSec) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            int totalDuration = 0;
            if (mMediaMetaData != null) {
                mLastTimePosition = timeInMilliSec;
                String songDuration = mMediaMetaData.getAlbumSongDuration();
                if (songDuration != null && TextUtils.isDigitsOnly(songDuration)) {
                    totalDuration = Integer.parseInt(songDuration);
                    mTotalTimeDuration = totalDuration;
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_NOTIFY_SEEK_CHANGE,
                            new Integer[]{timeInMilliSec, totalDuration});
                } else {
                    timeInMilliSec = 0;
                    totalDuration = 0;
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_NTF_SEEK_CHG_SONG_DRN_NULL);
                }
            } else {
                timeInMilliSec = 0;
            }
            if (mSourceNotifications != null) {
                mSourceNotifications.notifyProgressUpdate(timeInMilliSec, totalDuration);
                MediaIpcSrvManager.getInstance().notifyCurrentTimeMetaData(totalDuration, timeInMilliSec);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get ISourceBrowse interface
     * @return ISourceBrowse : Instance of ISourceBrowse
     */
    @Override
    public ISourceBrowse getSourceBrowse() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return this;
    }

    /**
     * @brief Method which is used to update the elapsed time to DB
     */
    @Override
    public float updateElapsedTimeToDb() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return setElapsedTime();
    }

    /**
     * @brief This method is triggered when scan status is changed
     * @param scanInfo : The object carrying scanning related infos
     */
    @Override
    public void onScanInfoUpdated(final ScanInfo scanInfo) {
        TraceLog.entryLog();
        int scanStatus = scanInfo.getScanStatus();
        TraceLog.log(Log.INFO, TAG, "Scan status: " + scanStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SCAN_STATUS, scanStatus);
        switch (scanStatus) {
            case ScanStatus.FOLDEFFILE:
                TraceLog.log(Log.INFO, TAG, "Folder scan started...");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_FLDR_SCAN);
                mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.IN_PROGRESS);
                break;
            case ScanStatus.METADATA:
                TraceLog.log(Log.INFO, TAG, "Folder scan completed...");
                TraceLog.log(Log.INFO, TAG, "Metadata scan started...");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_METADATA_SCAN);
                mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.IN_PROGRESS);
                preparePlayList();
                break;
            case ScanStatus.COMPLETE:
                TraceLog.log(Log.INFO, TAG, "Metadata scan completed...");
                TraceLog.log(Log.INFO, TAG, "Scan completed...");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_COMPLETE_SCAN);
                mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.COMPLETED);
                AsyncTask.execute(() -> preparePlayList());
                //Set Indexing Count in DB
                setDeviceMemoryIndexing();
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "Scan info not handled");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_DEFAULT_SCAN);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function called when media scanner init completed
     */
    @Override
    public void onScannerInitialized() {
        TraceLog.entryLog();
        startConnectionWaitTimer();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered when scan status of non active volume is changed
     * @param volumeId : Storage volume id
     * @param scanInfo : The object carrying scanning related infos
     */
    @Override
    public void updateIndexingStatus(StorageVolumeInfo.Id volumeId, ScanInfo scanInfo) {
        TraceLog.entryLog();
        boolean isIndexingChanged = false;
        TraceLog.log(Log.INFO, TAG, "scanInfo scan status : " + scanInfo.toString());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_UPDATE_INDEXING_SCAN_STATUS,
                scanInfo.getScanStatus());
        if (scanInfo.getScanStatus() == ScanStatus.FOLDEFFILE) {
            mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.IN_PROGRESS);
            isIndexingChanged = true;
        } else if (scanInfo.getScanStatus() == ScanStatus.COMPLETE) {
            if (!mScanCompletedVolumeList.contains(volumeId)) {
                mScanCompletedVolumeList.add(volumeId);
                TraceLog.log(Log.INFO, TAG, "mScanCompletedVolumeList size : "
                        + mScanCompletedVolumeList.size());
                List<StorageVolumeInfo> storageVolumeInfoList = mUsbScannerInterface
                        .findMountedVolumes();
                if (mScanCompletedVolumeList.size() >= storageVolumeInfoList.size()) {
                    TraceLog.log(Log.INFO, TAG, "Indexing completed...");
                    mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.COMPLETED);
                    isIndexingChanged = true;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Indexing still progressing...");
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid scan status");
        }
        TraceLog.log(Log.INFO, TAG, "current index progress : "
                + mMediaIndexingStatus.getIndexingProgress());
        TraceLog.log(Log.INFO, TAG, "scanInfo isIndexingChanged : " + isIndexingChanged);
        if (isIndexingChanged) {
            mMediaIndexingStatus.setCount(mMediaList.size());
            if (mSourceNotifications != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_INDEXING_STATUS,
                        mMediaIndexingStatus.getIndexingProgress());
                mSourceNotifications.notifyIndexingStatus(mMediaIndexingStatus);
            } else {
                TraceLog.log(Log.INFO, TAG, "Notifier is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "UsbManager onScanInfoUpdated mSourceNotifications");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered when changing mount volume status
     * @param volumeId : Storage volume id
     * @param mountStatus : mount status
     */
    @Override
    public void updateMountStatus(StorageVolumeInfo.Id volumeId, int mountStatus) {
        TraceLog.entryLog();
        if (mountStatus == MountStatus.UNMOUNT) {
            mScanCompletedVolumeList.remove(volumeId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered when usb content is updated
     * @param contentInfo : The object that carries content informations and status
     */
    @Override
    public void onContentUpdate(ContentInfo contentInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onContentUpdate Received content kind" + contentInfo.getContentKind());
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_ON_CNT_UPDATE, contentInfo.getContentKind());
        BrowseContext lastBrowseContext = mUsbScannerInterface.getLastBrowseContext();
        int lastCategoryType = Constants.BrowseCategory.BROWSE_FOLDER_SONG;
        if (lastBrowseContext != null) {
            lastCategoryType = lastBrowseContext.getCategoryType();
        }
        int lastPlaylistType = mUsbScannerInterface.getPlayListType(lastCategoryType);
        if ((lastPlaylistType == Constants.PlaylistType.FOLDER
                && contentInfo.getContentKind() == ContentKind.FOLDERFILE)
                || (lastPlaylistType == Constants.PlaylistType.CATEGORY
                && contentInfo.getContentKind() == ContentKind.METADATA)) {
            int updatedListSize = 0;
            if (lastPlaylistType == Constants.PlaylistType.CATEGORY) {
                CategoryListItem.Id lastCategoryBrowseId = mUsbScannerInterface.getLastCategoryFileListId();
                updatedListSize = mUsbScannerInterface.getCategoryListSize(lastCategoryBrowseId,
                        lastCategoryType);
            } else {
                FolderFileListItem.Id lastFolderBrowseId = mUsbScannerInterface.getLastFolderFileListId();
                updatedListSize = mUsbScannerInterface.getFolderListSize(lastFolderBrowseId,
                        lastCategoryType);
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_ON_CNT_UPDATE_LIST_SIZE,
                    new Integer[]{updatedListSize, mMediaList.size()});
            TraceLog.log(Log.INFO, TAG, "onContentUpdate updatedListSize :"
                    + updatedListSize + "mMediaList.size :" + mMediaList.size());
            if (mMediaList.size() != updatedListSize) {
                preparePlayList();
                if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_ON) {
                    setShuffledList();
                }
            }
            mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.IN_PROGRESS);
            mMediaIndexingStatus.setCount(mMediaList.size());
            if (mSourceNotifications != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_INDEXING_STATUS,
                        mMediaIndexingStatus.getIndexingProgress());
                mSourceNotifications.notifyIndexingStatus(
                        mMediaIndexingStatus);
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
            TrackInfo trackInfo = getCurrentTrackInfo();
            showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, trackInfo);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "deviceLanguageChange mSourceNotifications is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To set device indexing count in DB
     */
    public void setDeviceMemoryIndexing() {
        TraceLog.entryLog();
        int indexingCount = mDatabaseManager.getDeviceMemoryIndexing(mSourceType);
        TraceLog.log(Log.INFO, TAG, "from db indexingCount : " + indexingCount);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SET_DEV_MEMORY_INDEX_COUNT, indexingCount);
        indexingCount += DEFAULT_INT_VALUE_ONE;
        mDatabaseManager.setDeviceMemoryIndexing(mSourceType, indexingCount);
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

    /**
     * This method will check if the song is reached to the end of the playlist.
     * @return true if reached last song and stopped it's playback
     */
    public boolean isResumePlaybackSupported() {
        return (!isLastSong() || mCurrentPlayStatus != Constants.PlayStatus.STOP);
    }

    /**
     * @brief Function that reset the FileNotSupportError veriable.
     */
    private void resetFileNotSupportError() {
        mHandler.postDelayed(() -> {
            TraceLog.log(Log.INFO, TAG, "Reset FileNotSupport: " + mUnsupportedFileNum);
            mUnsupportedFileNum = 0;
        }, Constants.USB_ONERROR_DELAY);
    }

    /**
     * @brief Function that notify the file error.
     */
    private void notifyFileNotSupported() {
        TraceLog.log(Log.INFO, TAG, "mUnsupportedFileNum: " + mUnsupportedFileNum);
        mErrorStatus = Constants.ErrorStatus.FILE_ERROR;
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyError(mErrorStatus);
            MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON,
                    VOLUME_GROUP_ENTERTAINMENT);
            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
            clearIpcAudioOnError();
        }
    }

    /**
     * @brief Function to get shuffled song index.
     * @param direction : skip direction
     * @return int : Shuffled song index
     */
    private int getShuffledIndex(int direction) {
        TraceLog.entryLog();
        synchronized (mShuffledSyncObject) {
            mShuffledSongIndex = mMediaShuffleList.indexOf(mCurrentSongIndex);
            if (direction == Constants.SkipDirection.PREV) {
                if (mUsbMusicPlayer.getCurrentProgress() < MINIMUM_SECONDS_TO_SKIP_CURRENT_SONG) {
                    // Skip to last played song
                    if (mShuffledSongIndex > 0) {
                        mShuffledSongIndex--;
                    } else {
                        mShuffledSongIndex = mMediaList.size() - 1;
                    }
                }
            } else if (direction == Constants.SkipDirection.NEXT) {
                // Skip to next song
                if (mShuffledSongIndex >= mMediaList.size() - 1) {
                    mShuffledSongIndex = 0;
                } else {
                    mShuffledSongIndex++;
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid skip direction");
            }
            if (!mMediaShuffleList.isEmpty()) {
                mCurrentSongIndex = mMediaShuffleList.get(mShuffledSongIndex);
            }
            TraceLog.log(Log.INFO, TAG, "getShuffledIndex : " + mCurrentSongIndex
                    + "mShuffledSongIndex: " + mShuffledSongIndex);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB_GET_SHUFFLED_SONG_INDEX,
                    mShuffledSongIndex);
            TraceLog.exitLog();
            return mCurrentSongIndex;
        }
    }

    /**
     * @brief Function to check current song index is last song index or not.
     * @return boolean : Returns the last song playing status in current media list.
     */
    private boolean isLastSong() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_ON
                && mMediaShuffleList.size() > Constants.DEFAULT_INT_VALUE_ZERO
                && mCurrentSongIndex == mMediaShuffleList.get(mMediaShuffleList.size() - 1))
                || (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_OFF
                && mCurrentSongIndex >= mMediaList.size() - 1);
    }

    /**
     * @brief Function to set elapsed time to database
     */
    private float setElapsedTime() {
        TraceLog.entryLog();
        int sourceType = getCurrentSource();
        double dbElapsedTime = mDatabaseManager.getDeviceElapsedTime(sourceType);
        int newElapsedTime = mUsbMusicPlayer.getTotalElapsedTime();
        mUsbMusicPlayer.resetTotalElapsedTime();
        float elapsedTime = (float) (newElapsedTime + dbElapsedTime);
        if (elapsedTime <= MAX_ELAPSED_TIME) {
            mDatabaseManager.setDeviceElapsedTime(sourceType, elapsedTime);
        } else {
            elapsedTime = MAX_ELAPSED_TIME;
            mDatabaseManager.setDeviceElapsedTime(sourceType, MAX_ELAPSED_TIME);
        }
        TraceLog.exitLog();
        return elapsedTime;
    }


    /**
     * @brief Function to set shuffled list
     */
    private void setShuffledList() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mMediaShuffleList size : "
                + mMediaShuffleList.size() + "shuffle status " + mShuffleStatus
        );
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB_TRACK_SHUFFLE_STATUS, mShuffleStatus);
        if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_ON) {
            mMediaShuffleList.clear();
            for (int index = 0; index <= mMediaList.size() - 1; index++) {
                mMediaShuffleList.add(index);
            }
            Collections.shuffle(mMediaShuffleList);
            if (mCurrentSongIndex < mMediaShuffleList.size()
                    && !mMediaShuffleList.isEmpty()) {
                mMediaShuffleList.set(mMediaShuffleList.indexOf(mCurrentSongIndex),
                        mMediaShuffleList.get(0));
                mMediaShuffleList.set(0, mCurrentSongIndex);
            } else {
                TraceLog.log(Log.INFO, TAG, "mMediaShuffleList size: "
                        + mMediaShuffleList.size());
            }
        } else if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_OFF) {
            mShuffledSongIndex = 0;
            mMediaShuffleList.clear();
        } else {
            TraceLog.log(Log.INFO, TAG, "setShuffledList Invalid shuffle status");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB_TRACK_SHUFFLE_LIST_MEDIA_LIST,
                mMediaShuffleList.size());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set unshuffled song index
     * @param direction : skip direction
     * @return int : Un shuffled song index
     */
    private int getUnShuffledIndex(int direction) {
        TraceLog.entryLog();
        if (direction == Constants.SkipDirection.PREV) {
            if (mUsbMusicPlayer.getCurrentProgress() < MINIMUM_SECONDS_TO_SKIP_CURRENT_SONG) {
                // Skip to last played song
                if (mCurrentSongIndex > 0) {
                    mCurrentSongIndex--;
                } else {
                    mCurrentSongIndex = mMediaList.size() - 1;
                }
            }
        } else if (direction == Constants.SkipDirection.NEXT) {
            // Skip to next song
            if (mCurrentSongIndex >= mMediaList.size() - 1) {
                mCurrentSongIndex = 0;
            } else {
                mCurrentSongIndex++;
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid SkipDirection");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB_GET_UNSHUFFLED_SONG_INDEX,
                mCurrentSongIndex);
        TraceLog.exitLog();
        return mCurrentSongIndex;
    }

    /**
     * @brief This method is to handle song to player
     */
    private void handleSongToPlayer(final int songChangeTrigger) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB_HANDLE_SONG,
                songChangeTrigger);
        if (mPlaybackHandler != null) {
            mPlaybackHandler.removeCallbacksAndMessages(null);
            TraceLog.log(Log.INFO, TAG, "songChangeTrigger : " + songChangeTrigger);
            Message msg = new Message();
            msg.what = Constants.SET_SONG_TO_PLAYER;
            msg.arg1 = songChangeTrigger;
            mPlaybackHandler.sendMessage(msg);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "UsbManager handleSongToPlayer mPlaybackHandler");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to find error when assigning file to the music player
     * @param url : File path of the assigning file
     * @return int : Error status
     */
    private int findErrorStatus(String url) {
        int errorStatus;
        String duration = mMediaMetaData.getAlbumSongDuration();
        TraceLog.log(Log.INFO, TAG, "handleSongToPlayer: duration " + duration);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_FIND_ERR_STATUS_SONG_DUR, duration);
        if (duration.equals(Constants.MEDIA_FILE_ERROR_DURATION)) {
            TraceLog.log(Log.INFO, TAG, "file error due to zero duration");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_FIND_ERR_STATUS_FILE_ERR_ZERO_DUR);
            errorStatus = Constants.ErrorStatus.FILE_ERROR;
            mTotalTimeDuration = INVALID_VALUE;
        } else {
            if (mUsbMusicPlayer.setSourceToPlayer(url)) {
                mUsbMusicPlayer.prepareForPlay();
                errorStatus = Constants.ErrorStatus.NO_ERROR;
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_MGR_FIND_ERR_STATUS_SONG_NOT_SET);
                errorStatus = Constants.ErrorStatus.FILE_ERROR;
                mUsbMusicPlayer.releasePlayer();
                mUsbMusicPlayer.setPlayer();
            }
        }
        return errorStatus;
    }

    /**
     * @brief Function to extract metadata of current track
     * @param songIndex : id of current track
     * @param url : url of current track
     * @return MediaMetaData : metadata of current track
     */
    private MediaMetaData extractMetadata(int songIndex, String url, int songId) {
        TraceLog.entryLog();
        MediaMetaData mediaMetaData;
        MediaMetadataRetriever mediaMetadataRetriever = new MediaMetadataRetriever();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_EXTRACT_METADATA, url);
        try {
            mediaMetadataRetriever.setDataSource(url);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_EXTRACT_METADATA_SET_DATA_SOURCE);
            String albumName = getMetaDataValue(mediaMetadataRetriever,
                    MediaMetadataRetriever.METADATA_KEY_ALBUM);
            String artist = getMetaDataValue(mediaMetadataRetriever,
                    MediaMetadataRetriever.METADATA_KEY_ARTIST);
            String composer = getMetaDataValue(mediaMetadataRetriever,
                    MediaMetadataRetriever.METADATA_KEY_COMPOSER);
            String albumSongDuration = getMetaDataValue(mediaMetadataRetriever,
                    MediaMetadataRetriever.METADATA_KEY_DURATION);
            String albumSongName = getMetaDataValue(mediaMetadataRetriever,
                    MediaMetadataRetriever.METADATA_KEY_TITLE);
            String year = getMetaDataValue(mediaMetadataRetriever,
                    MediaMetadataRetriever.METADATA_KEY_YEAR);
            String genre = getMetaDataValue(mediaMetadataRetriever,
                    MediaMetadataRetriever.METADATA_KEY_GENRE);
            mediaMetaData = new MediaMetaData(String.valueOf(songIndex), albumName, songId,
                    albumSongName, url, albumSongDuration, artist, year, composer, genre);
            mCoverArtPath = getAlbumArtPath(url, mediaMetadataRetriever);
            mediaMetadataRetriever.release();
        } catch (IllegalArgumentException e) {
            TraceLog.exceptionLog("IllegalArgumentException:", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_BT_INTERFACE_GET_SHUFFLE_STS_ILLEGAL_STATE_EXCEPTN,
                    e.getMessage());
            mediaMetaData =  null;
        } catch (RuntimeException e) {
            TraceLog.exceptionLog("Runtime exception:", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_MGR_EXTRACT_METADATA_RUNTIME_EXCEPTN, e.getMessage());
            mediaMetadataRetriever.release();
            mediaMetaData =  null;
        }
        TraceLog.exitLog();
        return mediaMetaData;
    }

    /**
     * @brief Function to  get metadata values of current track
     * @param mediaMetadataRetriever : object of MediaMetadataRetriever
     * @param metadataKey : key of metadata value
     * @return value : metadada value
     */
    private String getMetaDataValue(MediaMetadataRetriever mediaMetadataRetriever,
                                    int metadataKey) {
        TraceLog.entryLog();
        String metadataValue = mediaMetadataRetriever.extractMetadata(metadataKey);
        if (metadataValue != null) {
            metadataValue = metadataValue.trim();
        }
        if (metadataValue == null || metadataValue.equals(EMPTY_STRING)) {
            if (metadataKey != Constants.METADATA_KEY_DURATION) {
                metadataValue = DEFAULT_METADATA_VALUE;
            } else {
                metadataValue = Constants.DEFAULT_SONG_DURATION;
            }
        }
        TraceLog.exitLog();
        return metadataValue;
    }

    /**
     * @brief This method prepares the playlist
     */
    private void preparePlayList() {
        TraceLog.entryLog();
        if (isPlaylistReady()) {
            onPrepareFastPlayList();
        } else {
            TraceLog.log(Log.INFO, TAG,
                    "preparePlayList: playlist not ready : playlist size: "
                            + mMediaList.size());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_NO_READY,
                    mMediaList.size());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to play the Music from USB
     */
    private void playOnStatus() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PLAY_ON_STATUS,
                "mIsFastPlaylistReady : " + mIsFastPlaylistReady + " mIsPlaybackStarted :"
                        + mIsPlaybackStarted + " mUsbSourceReady:" + mUsbSourceReady
                        + " mConnectionStatus : " + mConnectionStatus
                        + " mLastTimePosition : " + mLastTimePosition);
        TraceLog.log(Log.INFO, TAG, "PlayOnStatus_entry");
        if (mIsFastPlaylistReady && !mIsPlaybackStarted && mUsbSourceReady
                && mConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
            mCurrentSongIndex = mResumeSongIndex;
            mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
            TraceLog.log(Log.INFO, TAG, "PlayOnStatus_mIsFastPlaylistReady");
            if (mSourceNotifications != null) {
                mUsbMusicPlayer.setCurrentProgress(mLastTimePosition);
                mIsPlaybackStarted = true;
                setShuffledList();
                MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_OFF,
                        VOLUME_GROUP_ENTERTAINMENT);
                MediaAudioManager.getInstance().requestChangeMuteState(MUTE_OFF);
                handleSongToPlayer(Constants.SongChangeTrigger.AUTO_PLAY_START);
                TraceLog.log(Log.INFO, TAG, "PlayOnStatus_notify_Ready");
                if (mSourceNotifications != null) {
                    mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
                } else {
                    TraceLog.log(Log.INFO, TAG, "PlayOnStatus_Soure_notification_null ");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PLAY_ON_STATUS_NULL_OBJECT,
                            "Sourcenotification");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "PlayOnStatus_Soure_notification_null ");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PLAY_ON_STATUS_NULL_OBJECT,
                        "playOnStatus Sourcenotification");
            }
        } else {
            mLogUtility.info(MediaServiceLogIds
                    .MEDIA_SRV_USB_MGR_PLAY_ON_STATUS_PLAYBACK_NOT_DONE);
            if (mCurrentSongIndex != mResumeSongIndex) {
                mCurrentSongIndex = mResumeSongIndex;
                if (mIsPlaybackStarted && mSourceNotifications != null) {
                    TrackInfo trackInfo = getCurrentTrackInfo();
                    if (trackInfo != null) {
                        mSourceNotifications.notifyTrackChange(trackInfo);
                        TraceLog.log(Log.INFO, TAG, "notifyTrackChange: "
                                + trackInfo.getCurrentTrack() + " of "
                                + trackInfo.getTotalTrack());
                        mSourceNotifications.notifyArtWorkChange(mCoverArtPath);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "PlayOnStatus_Soure_notification_null");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PLAY_ON_STATUS_NULL_OBJECT,
                            "Sourcenotification is null");
                }
            }
            if (mCurrentPlayStatus == Constants.PlayStatus.STOP && mIsPlaybackStarted
                    && !isLastSong() && mRepeatStatus == Constants.RepeatStatus.REPEAT_OFF
                    && mSourceNotifications != null) {
                mCurrentPlayStatus = Constants.PlayStatus.INTERRUPTED;
                TraceLog.log(Log.INFO, TAG, "PlayStatus : " + mCurrentPlayStatus);
                if (mPlaybackHandler != null) {
                    mPlaybackHandler.removeMessages(Constants.SKIP_ON_COMPLETION);
                    Message msg = new Message();
                    msg.what = Constants.SKIP_ON_COMPLETION;
                    mPlaybackHandler.sendMessageDelayed(msg, Constants.SKIP_ON_COMPLETION_DELAY);
                }
            }
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_CURR_PLAY_STATUS, mCurrentPlayStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_DET,
                new Integer[]{mCurrentSongIndex, mMediaList.size(), mResumeSongIndex});
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get song index of the given song Id
     * @param songId : song Id of song to be searched
     * @return int : Index of song in the media list
     */
    private int getSongIndexFromId(int songId) {
        TraceLog.entryLog();
        int returnVal = mUsbScannerInterface.getSongIndexFromId(songId);
        //To validate the received index is matching with Id present in current playlist
        if (returnVal > INVALID_VALUE
                && returnVal < mMediaList.size()
                && songId != mMediaList.get(returnVal).getId()) {
            returnVal = INVALID_VALUE;
        }
        String songIndexLogMsg = "UsbManager getSongIndexFromId songIndex: " + returnVal;
        TraceLog.log(Log.INFO, TAG, songIndexLogMsg);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SONG_INDEX, songIndexLogMsg);
        TraceLog.exitLog();
        return returnVal;
    }

    /**
     * @brief Function to get album art path from media store
     * @param path : song url
     * @param metaRetriever : metadataRetriever object to extract the embedded picture
     * @return String : image path
     */
    private String getAlbumArtPath(String path, MediaMetadataRetriever metaRetriever) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_EMBEDDED_PIC_PATH, path);
        byte[] data = null;
        try {
            data = metaRetriever.getEmbeddedPicture();
        } catch (IllegalArgumentException e) {
            TraceLog.exceptionLog("getAlbumArtPath: IllegalArgumentException ", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_ALBUM_ART_PATH_EXCEPTN, e.getMessage());
        }
        String coverArtPath = null;
        if (data != null) {
            if (data.length <= Constants.MAX_ALBUM_ART_SIZE) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_EMBEDDED_PIC_PATH,
                        "data length " + data.length);
                Bitmap bitmap = getScaledBitmap(data);
                if (bitmap != null) {
                    int height = bitmap.getHeight();
                    int width = bitmap.getWidth();
                    int pixelValue = height * width;
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_ALBUM_ART_PIXEL_VALUE,
                            "AlbumArt Height: " + height + "AlbumArt Width: " + width
                                    + "AlbumArt Pixel: " + pixelValue);
                    if (pixelValue <= Constants.MAX_ALBUM_ART_PIXEL_VAL) {
                        TraceLog.log(Log.INFO, TAG, "Writing Album Art");
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_ALBUM_ART_PATH_SAVE_IMAGE);
                        coverArtPath = saveImage(bitmap);
                    } else {
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_ALBUM_ART_PIXEL_VALUE_EXCEEDS);
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "UsbManager getAlbumArtPath bitmap");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Album art size is greater than 512 KB");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_ALBUM_ART_LIMIT);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Album Art not found");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "UsbManager getAlbumArtPath data");
        }
        TraceLog.entryLog();
        return coverArtPath;
    }

    /**
     * @brief Function that saves image on the file system
     * @param data : byte data
     * @return Bitmap: image path
     */
    private Bitmap getScaledBitmap(byte[] data) {
        TraceLog.entryLog();
        // First decode with inJustDecodeBounds=true to check dimensions
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, DEFAULT_OFFSET, data.length, options);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_SCALED_BITMAP,
                "height: " + options.outHeight + "width:" + options.outWidth);
        // Calculate inSampleSize
        options.inSampleSize = calculateInSampleSize(options);
        // Decode bitmap with inSampleSize set
        options.inJustDecodeBounds = false;
        Bitmap bitmap = BitmapFactory.decodeByteArray(data, DEFAULT_OFFSET, data.length, options);
        if (options.inSampleSize > DEFAULT_IN_SAMPLE_SIZE && bitmap != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_SCALED_BITMAP,
                    "bitmap size: " + bitmap.getByteCount());
            bitmap = Bitmap.createScaledBitmap(bitmap, mRequiredWidth, mRequiredHeight, false);
        } else {
            TraceLog.log(Log.WARN, TAG, "Bitmap not scaled");
        }
        TraceLog.exitLog();
        return bitmap;
    }

    /**
     * @brief Function that saves image on the file system
     * @param options : BitmapFactory.Options options
     * @return int: in sample size
     */
    private int calculateInSampleSize(BitmapFactory.Options options) {
        // Raw height and width of image
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = DEFAULT_IN_SAMPLE_SIZE;
        if (height > mRequiredHeight || width > mRequiredWidth) {
            final int halfHeight = height / DEFAULT_INT_VALUE_TWO;
            final int halfWidth = width / DEFAULT_INT_VALUE_TWO;
            // Calculate the largest inSampleSize value that is a power of 2 and keeps both
            // height and width larger than the requested height and width.
            while ((halfHeight / inSampleSize) >= mRequiredHeight
                    && (halfWidth / inSampleSize) >= mRequiredWidth) {
                inSampleSize *= DEFAULT_INT_VALUE_TWO;
            }
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_SCALED_BITMAP,
                "inSampleSize " + inSampleSize);
        return inSampleSize;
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
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SAVE_IMG_NEW_DIR);
                directory.mkdirs();
            }
            File tempMediaFile = new File(directory, Constants.MEDIA_COVER_ART_TEMP);
            File mediaFile = new File(directory, Constants.MEDIA_COVER_ART);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SAVE_IMAGE, "file created");
            try (FileOutputStream stream = new FileOutputStream(tempMediaFile)) {
                lowBitmap.compress(Bitmap.CompressFormat.PNG, Constants.ALBUM_ART_QUALITY,
                        stream);
            } catch (FileNotFoundException e) {
                TraceLog.exceptionLog("FileNotFoundException", e);
            } catch (IOException e) {
                TraceLog.exceptionLog("IOException", e);
            }
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SAVE_IMAGE, "bitmap compressed");
            try {
                Files.move(tempMediaFile.toPath(), mediaFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                TraceLog.exceptionLog("IOException", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_MGR_REPLACE_IMG_EXCEPTION, e.getMessage());
            }
            //changing to uri for sharing the internal file
            Uri contentUri = getUriForFile(mContext, Constants.MEDIA_AUTHORITY_FILE_PROVIDER, mediaFile);
            coverArtPath = getAlbumArtUriPath(mContext, contentUri);
            TraceLog.log(Log.INFO, TAG, "Album Art path" + coverArtPath);
        } else {
            TraceLog.log(Log.INFO, TAG, "Error creating bitmap");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "UsbManager saveImage bitmap");
        }
        TraceLog.exitLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SAVE_IMAGE, coverArtPath);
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
     * @brief Function to prepare and get the playlist ready status
     * @return boolean : playlist ready status
     */
    private boolean isPlaylistReady() {
        TraceLog.entryLog();
        boolean returnValue = false;
        if (mConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
            int currentSongIndex = INVALID_VALUE;
            int lastSongId = mLastSongId;
            TraceLog.log(Log.INFO, TAG, "lastSongId = " + lastSongId);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_LAST_SONG_ID,
                    new Integer[]{lastSongId, mUsbScannerInterface.isResumePlaybackNeeded() ? 1 : 0});
            if (mUsbScannerInterface.isResumePlaybackNeeded()
                    && lastSongId != INVALID_VALUE) {
                BrowseContext lastBrowseContext = mUsbScannerInterface.getLastBrowseContext();
                int lastCategoryType = Constants.BrowseCategory.BROWSE_FOLDER_SONG;
                if (lastBrowseContext != null) {
                    lastCategoryType = lastBrowseContext.getCategoryType();
                }
                int lastPlaylistType = mUsbScannerInterface.getPlayListType(lastCategoryType);
                if (lastPlaylistType == Constants.PlaylistType.CATEGORY) {
                    CategoryListItem.Id lastCategoryBrowseItemId
                            = mUsbScannerInterface.getLastCategoryFileListId();
                    mMediaList = mUsbScannerInterface.getCategoryPlaylist(lastCategoryBrowseItemId,
                            lastCategoryType);
                    currentSongIndex = getSongIndexFromId(lastSongId);
                    //Set last playing context attributes
                    BrowseContext activePlayingContext = mUsbScannerInterface.getActivePlayingContext();
                    if (ContentManager.CATEGORYLIST_ROOT_ID.equals(lastCategoryBrowseItemId)) {
                        activePlayingContext.setItemId(String.valueOf(INVALID_VALUE));
                    } else {
                        activePlayingContext.setItemId(String.valueOf(lastCategoryBrowseItemId.hashCode()));
                    }
                    activePlayingContext.setCategoryType(lastCategoryType);

                } else {
                    FolderFileListItem.Id lastFolderBrowseItemId
                            = mUsbScannerInterface.getLastFolderFileListId();
                    mMediaList = mUsbScannerInterface.getFolderPlaylist(lastFolderBrowseItemId,
                            lastCategoryType);
                    currentSongIndex = getSongIndexFromId(lastSongId);
                    //Set last playing context attributes
                    BrowseContext activePlayingContext = mUsbScannerInterface.getActivePlayingContext();
                    if (ContentManager.FOLDERFILELIST_ROOT_ID.equals(lastFolderBrowseItemId)) {
                        activePlayingContext.setItemId(String.valueOf(INVALID_VALUE));
                    } else {
                        activePlayingContext.setItemId(String.valueOf(lastFolderBrowseItemId.hashCode()));
                    }
                    activePlayingContext.setCategoryType(lastCategoryType);
                }
            } else {
                mMediaList = mUsbScannerInterface.getFolderPlaylist(
                        ContentManager.FOLDERFILELIST_ROOT_ID,
                        Constants.BrowseCategory.BROWSE_FOLDER_SONG);
                if (!mMediaList.isEmpty()) {
                    if (mLastSongId == INVALID_VALUE) {
                        currentSongIndex = DEFAULT_SONG_ID;
                    } else {
                        currentSongIndex = getSongIndexFromId(lastSongId);
                    }
                    //Set last playing context attributes
                    mLastTimePosition = 0;
                    BrowseContext activePlayingContext = mUsbScannerInterface.getActivePlayingContext();
                    activePlayingContext.setItemId(String.valueOf(INVALID_VALUE));
                    activePlayingContext.setCategoryType(Constants.BrowseCategory.BROWSE_FOLDER_SONG);
                    mUsbScannerInterface.updateResumePlayInfo(INVALID_VALUE,
                            PROGRESS_ZERO, EMPTY_STRING);
                } else {
                    mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_MGR_IS_PLAYLIST_READY_EMPTY_MEDIA_LIST);
                }
            }
            if (INVALID_VALUE != currentSongIndex) {
                mResumeSongIndex = currentSongIndex;
                returnValue = true;
            } else {
                TraceLog.log(Log.INFO, TAG, "lastSongId not found in the list!!!");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_IS_PLAYLIST_READY_LAST_SONG_ID_NOT_IN_LIST);
                if (mMediaIndexingStatus.getIndexingProgress() == Constants.IndexingStatus.COMPLETED) {
                    TraceLog.log(Log.INFO, TAG, "first song selected for play...");
                    mMediaList = mUsbScannerInterface.getFolderPlaylist(
                            ContentManager.FOLDERFILELIST_ROOT_ID,
                            Constants.BrowseCategory.BROWSE_FOLDER_SONG);
                    mResumeSongIndex = DEFAULT_SONG_ID;
                    //Set last playing context attributes
                    BrowseContext activePlayingContext = mUsbScannerInterface.getActivePlayingContext();
                    activePlayingContext.setItemId(String.valueOf(INVALID_VALUE));
                    activePlayingContext.setCategoryType(Constants.BrowseCategory.BROWSE_FOLDER_SONG);
                    mUsbScannerInterface.updateResumePlayInfo(INVALID_VALUE,
                            PROGRESS_ZERO, EMPTY_STRING);
                    returnValue = true;
                }
            }
        } else {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_MGR_IS_PLAYLIST_READY_USB_NOT_ATTACHED);
        }
        TraceLog.log(Log.INFO, TAG, "mResumeSongIndex = " + mResumeSongIndex);
        TraceLog.log(Log.INFO, TAG, "mCurrentSongIndex = " + mCurrentSongIndex);
        TraceLog.log(Log.INFO, TAG, "returnValue = " + returnValue);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PLAYLIST_READY_DET,
                new Integer[]{mResumeSongIndex, mCurrentSongIndex});
        TraceLog.exitLog();
        return returnValue;
    }

    /**
     * @brief Function to save resume playback information
     */
    private void saveResumePlaybackInfo() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SAVE_RESUME_PLAYBK_INFO_LAST_FILE_NAME,
                mLastFileName);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SAVE_RESUME_PLAYBK_INFO_LAST_SONG_INFO,
                new Integer[] {mLastSongId, mLastTimePosition});
        mUsbScannerInterface.updateResumePlayInfo(mLastSongId, mLastTimePosition, mLastFileName);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to handle the switching to content available partition
     */
    private void handleSwitchToNextPartition() {
        TraceLog.entryLog();
        List<StorageVolumeInfo> storageVolumeInfoList = mUsbScannerInterface.findMountedVolumes();
        if (storageVolumeInfoList.size() <= Constants.DEFAULT_INT_VALUE_ONE) {
            TraceLog.log(Log.INFO, TAG,
                    "scanning finished for single partitioned device and no media file found");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_NO_MEDIA_FILE);
            mSourceStateInfo.setSourceStatus(
                    Constants.SourceState.NO_MEDIA_FILES);
            if (mSourceNotifications != null) {
                mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
            }
        } else {
            mIsPlaybackStarted = false;
            mIsFastPlaylistReady = false;
            int nextVolumeIndex = Constants.DEFAULT_INT_VALUE_ZERO;
            for (int i = 0; i < storageVolumeInfoList.size(); i++) {
                int scanStatus = mUsbScannerInterface.getScanStatus(storageVolumeInfoList.get(i));
                TraceLog.log(Log.INFO, TAG, "scanStatus :" + scanStatus);
                if (scanStatus == ScanStatus.COMPLETE) {
                    boolean isMediaContentAvailable = mUsbScannerInterface
                            .isMediaContentAvailable(storageVolumeInfoList.get(i));
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_IS_MEDIA_AVAILABLE,
                            isMediaContentAvailable);
                    TraceLog.log(Log.INFO, TAG, "isMediaContentAvailable :"
                            + isMediaContentAvailable);
                    if (isMediaContentAvailable) {
                        break;
                    } else {
                        nextVolumeIndex++;
                    }
                } else {
                    break;
                }
            }
            TraceLog.log(Log.INFO, TAG, "nextVolumeIndex :" + nextVolumeIndex);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_NO_FILE_PARTITION_NEXT_VOLUME, nextVolumeIndex);
            if (nextVolumeIndex < storageVolumeInfoList.size()) {
                mUsbScannerInterface.setActiveStorageVolume(
                        storageVolumeInfoList.get(nextVolumeIndex));
                if (ScanStatus.COMPLETE == mUsbScannerInterface.getScanStatus(
                        storageVolumeInfoList.get(nextVolumeIndex))) {
                    mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.COMPLETED);
                    AsyncTask.execute(() -> preparePlayList());
                } else {
                    mSourceStateInfo.setSourceStatus(Constants.SourceState.READING);
                    mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.IN_PROGRESS);
                    mMediaIndexingStatus.setCount(mMediaList.size());
                    if (mSourceNotifications != null) {
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_INDEXING_STATUS,
                                mMediaIndexingStatus.getIndexingProgress());
                        mSourceNotifications.notifyIndexingStatus(mMediaIndexingStatus);
                        mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG,
                        "scanning finished for multi-partitioned "
                                + "device and no media file found");
                mLogUtility.info(
                        MediaServiceLogIds.MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_NO_MEDIA_FILE);
                mSourceStateInfo.setSourceStatus(Constants.SourceState.NO_MEDIA_FILES);
                if (mSourceNotifications != null) {
                    mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
                }
            }
        }
        showIpcInfo(Constants.IpcNotificationType.IPC_DEFAULT, null);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start connection wait timer
     */
    private void startConnectionWaitTimer() {
        TraceLog.entryLog();
        mConnectionWaitTimerStarted = true;
        mConnectionWaitTimeoutHandler.removeCallbacks(mConnectionWaitTimeoutAction);
        mConnectionWaitTimeoutHandler.postDelayed(mConnectionWaitTimeoutAction, CONNECTION_WAIT_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called  to start the pop_up timer
     */
    private void popUpTimer() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_POP_UP_THREAD_START);
        mReadyDelayHandler.removeCallbacks(mReadyDelayAction);
        mReadyDelayHandler.postDelayed(mReadyDelayAction, POP_UP_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called  at the end of delay timer
     */
    private void notifyReady() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "notify_Ready");
        mUsbSourceReady = true;
        playOnStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to set a song to {@link UsbMusicPlayer} player
     */

    private void setSongToPlayer(Message msg) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SET_SONG_TO_PLAYER);
        synchronized (mUsbConnectSyncObject) {
            int songChangeTrigger = msg.arg1;
            TraceLog.log(Log.INFO, TAG, "songChangeTrigger : " + songChangeTrigger);
            if (!mMediaList.isEmpty()) {
                if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                    MediaIpcSrvManager.getInstance().setSeekStatus(Constants.SeekStatus.SEEK_STOP);
                }
                mUsbMusicPlayer.releasePlayer();
                mUsbMusicPlayer.setPlayer();
                int currentSongIndex = mCurrentSongIndex;
                int shuffledSongIndex = mShuffledSongIndex;
                boolean isLastSong = isLastSong();
                TraceLog.log(Log.INFO, TAG, "mCurrentSongIndex : " + currentSongIndex
                        + "mShuffledSongIndex" + shuffledSongIndex + "isLastSong" + isLastSong);
                int songId = mMediaList.get(currentSongIndex).getId();
                String url = mMediaList.get(currentSongIndex).getFilePath();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SET_SONG_TO_PLAYER_SONG_ID, songId);
                if (TextUtils.isEmpty(url)) {
                    int categoryType = mUsbScannerInterface.getActivePlayingContext()
                            .getCategoryType();
                    int playlistType = mUsbScannerInterface.getPlayListType(categoryType);
                    url = mUsbScannerInterface.findFilePath(songId, playlistType);
                    mMediaList.get(currentSongIndex).setFilePath(url);
                }
                boolean isFilePathValid = mUsbScannerInterface.validateFilePath(url);
                TraceLog.log(Log.INFO, TAG, "index : " + currentSongIndex);
                TraceLog.log(Log.INFO, TAG, "songID : " + songId + "URL : " + url);
                TraceLog.log(Log.INFO, TAG, "isFilePathValid : " + isFilePathValid);
                if (isFilePathValid) {
                    mLastSongId = songId;
                    mLastFileName = url;
                    mMediaMetaData = extractMetadata(currentSongIndex, url, songId);
                }
                if (mSourceNotifications != null) {
                    if (mMediaMetaData != null && isFilePathValid) {
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SET_SONG_TO_PLAYER_METADATA,
                                "metadata : " + mMediaMetaData.toString());
                        mErrorStatus = findErrorStatus(url);
                        TraceLog.log(Log.INFO, TAG, "mErrorStatus " + mErrorStatus);
                    } else {
                        mErrorStatus = Constants.ErrorStatus.FILE_ERROR;
                        TraceLog.log(Log.WARN, TAG, "Unsupported file");
                    }
                    if (mErrorStatus == Constants.ErrorStatus.NO_ERROR) {
                        if (mSourceNotifications != null) {
                            mSourceNotifications.notifyError(mErrorStatus);
                            TrackInfo trackInfo;
                            if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_OFF) {
                                trackInfo = getCurrentPlayingTrackInfo(currentSongIndex);
                            } else {
                                trackInfo = getCurrentPlayingTrackInfo(shuffledSongIndex);
                            }
                            if (trackInfo != null) {
                                mSourceNotifications.notifyTrackChange(trackInfo);
                                TraceLog.log(Log.INFO, TAG, "notifyTrackChange: "
                                        + trackInfo.getCurrentTrack() + " of "
                                        + trackInfo.getTotalTrack());
                                mSourceNotifications.notifyArtWorkChange(mCoverArtPath);
                                //IPC service integration
                                showIpcInfo(Constants.IpcNotificationType.IPC_TRACK, trackInfo);
                            }
                        } else {
                            TraceLog.log(Log.WARN, TAG,
                                    "setSongToPlayer: mSourceNotifications is null ");
                        }
                    } else if (mErrorStatus == Constants.ErrorStatus.FILE_ERROR) {
                        //Reset unsupported file num when un supported song selected from browse list
                        if (songChangeTrigger == Constants.SongChangeTrigger.FILE_SELECTION) {
                            mUnsupportedFileNum = 0;
                        }
                        mUnsupportedFileNum++;
                        if (mUnsupportedFileNum >= mMediaList.size()) {
                            mSourceNotifications.notifyError(mErrorStatus);
                            MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_ON,
                                    VOLUME_GROUP_ENTERTAINMENT);
                            MediaAudioManager.getInstance().requestChangeMuteState(MUTE_ON);
                            TrackInfo trackInfo;
                            if (mShuffleStatus == Constants.ShuffleStatus.SHUFFLE_OFF) {
                                trackInfo = getCurrentPlayingTrackInfo(currentSongIndex);
                            } else {
                                trackInfo = getCurrentPlayingTrackInfo(shuffledSongIndex);
                            }
                            if (trackInfo != null) {
                                mSourceNotifications.notifyTrackChange(trackInfo);
                            }
                            clearIpcAudioOnError();
                        } else {
                            if (songChangeTrigger == Constants.SongChangeTrigger.FILE_END) {
                                if (isLastSong && mRepeatStatus == Constants.RepeatStatus.REPEAT_OFF) {
                                    mUsbMusicPlayer.releasePlayer();
                                    mUsbMusicPlayer.setPlayer();
                                    mUsbMusicPlayer.setCurrentProgress(PROGRESS_ZERO);
                                    mCurrentPlayStatus = Constants.PlayStatus.STOP;
                                    mSourceNotifications.notifyPlayStatus(mCurrentPlayStatus);
                                } else {
                                    skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ONE);
                                }
                            } else {
                                if (songChangeTrigger == Constants.SongChangeTrigger.FILE_SKIP_PREV) {
                                    skip(Constants.SkipDirection.PREV, Constants.DEFAULT_INT_VALUE_ONE);
                                } else {
                                    skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ONE);
                                }
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "setSongToPlayer invalid error status");
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG,
                            "setSongToPlayer: mSourceNotifications is null ");
                }
                //Set Elapsed time in DB
                setElapsedTime();
            } else {
                TraceLog.log(Log.WARN, TAG,
                        "setSongToPlayer: mediaList is empty");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize a MediaList and start Playback
     */
    private void startResumePlayBack() {
        TraceLog.entryLog();
        mMediaList = new ArrayList<>();
        String lastSongIdLogMsg = "UsbManager startResumePlayBack lastSongId: " + mLastSongId;
        TraceLog.log(Log.INFO, TAG, lastSongIdLogMsg);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_LAST_SONG_ID, lastSongIdLogMsg);
        TraceLog.log(Log.INFO, TAG, "FastPlayList not ready, creating with : mLastSongId :"
                + mLastSongId);
        mMediaList.add(new MediaListItem(mLastSongId, mLastFileName));
        mResumeSongIndex = 0;
        onPrepareFastPlayList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle fast playlist ready
     */
    private void onPrepareFastPlayList() {
        TraceLog.entryLog();
        if (!mMediaList.isEmpty() && mConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
            if (!mIsFastPlaylistReady) {
                TraceLog.log(Log.INFO, TAG, "Fast playlist ready!!!");
                mIsFastPlaylistReady = true;
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_SWTCH_TO_USB,
                        "mConnectionWaitTimerStarted  : " + mConnectionWaitTimerStarted
                                + "   isResumePlaybackNeeded : "
                                + mUsbScannerInterface.isResumePlaybackNeeded());
                if (!mConnectionWaitTimerStarted || !mUsbScannerInterface.isResumePlaybackNeeded()) {
                    MediaServiceManager.getMediaServiceManager().onUsbDeviceReady(mServiceType, mUsbPortId);
                } else {
                    TraceLog.log(Log.INFO, TAG, "waiting for Media is initialization !!!");
                    mLogUtility.info(MediaServiceLogIds
                            .MEDIA_SRV_USB_MGR_PREPARE_PLAYLIST_MEDIA_INIT_WAITING);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Fast Playlist already created!!!");
            }
            if (mSourceStateInfo.getSourceStatus() == Constants.SourceState.NO_MEDIA_FILES) {
                mUsbSourceReady = false;
            }
            playOnStatus();
        } else {
            if (mConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
                handleSwitchToNextPartition();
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
            if (trackName == null
                    || trackName.equals(DEFAULT_METADATA_VALUE)
                    || trackName.equals(EMPTY_STRING)) {
                String songUrl = trackInfo.getMediaMetaData().getSongUrl();
                if (songUrl != null) {
                    trackName = MediaUtils.getFileNameFromUrl(songUrl);
                }
            }
        }
        TraceLog.log(Log.INFO, TAG, " AFTER  trackName :" + trackName);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_TRACK_NAME, trackName);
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
        }
        TraceLog.log(Log.INFO, TAG, "artistName BEFORE  : " + artistName);
        if (artistName == null
                || artistName.equals(DEFAULT_METADATA_VALUE)
                || artistName.equals(EMPTY_STRING)) {
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                artistName = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.cluster_unknown_text);
                TraceLog.log(Log.INFO, TAG, "metadataValue" + artistName);
            } else {
                artistName = DEFAULT_METADATA_VALUE;
            }
        }
        TraceLog.log(Log.INFO, TAG, " AFTER  artistName :" + artistName);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_ARTIST_NAME, artistName);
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_ALBUM_NAME, albumName);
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
     * @brief Method to start the thread which handles song playback
     */
    private void startPlaybackHandlerThread() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_START_PLBK_HNDLR_THREAD, "Start");
        if (mPlaybackHandlerThread == null) {
            mPlaybackHandlerThread = new HandlerThread("PlaybackHandlerThread");
            mPlaybackHandlerThread.start();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_START_PLBK_HNDLR_THREAD, "Creating Thread");
            TraceLog.log(Log.INFO, TAG, "Creating Thread!");
        } else if (mPlaybackHandlerThread.getState() == Thread.State.NEW) {
            mPlaybackHandlerThread.start();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_START_PLBK_HNDLR_THREAD, "Thread.State.NEW");
            TraceLog.log(Log.INFO, TAG, "Thread State = NEW");
        } else if (mPlaybackHandlerThread.getState() == Thread.State.WAITING) {
            TraceLog.log(Log.INFO, TAG, "Thread State = WAITING");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_START_PLBK_HNDLR_THREAD, "Thread.State.WAITING");
        } else if (mPlaybackHandlerThread.getState() == Thread.State.TERMINATED) {
            mPlaybackHandlerThread = null;
            mPlaybackHandlerThread = new HandlerThread("PlaybackHandlerThread");
            mPlaybackHandlerThread.start();
            TraceLog.log(Log.INFO, TAG, "Thread State = TERMINATED");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_START_PLBK_HNDLR_THREAD, "Thread.State.TERMINATED");
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid Thread State");
        }
        mPlaybackHandler = new Handler(mPlaybackHandlerThread.getLooper()) {
            @Override
            public void handleMessage(Message msg) {
                if (msg.what == Constants.SET_SONG_TO_PLAYER) {
                    setSongToPlayer(msg);
                } else if (msg.what ==  Constants.SKIP_ON_COMPLETION) {
                    //check is there is any error
                    if ((mCurrentPlayStatus == Constants.PlayStatus.STOP
                            || mCurrentPlayStatus == Constants.PlayStatus.INTERRUPTED)
                            &&  (mIsPlaybackStarted)
                            && (!isLastSong()) && (mRepeatStatus == Constants.RepeatStatus.REPEAT_OFF)
                            && (mSourceNotifications != null)) {
                            TraceLog.log(Log.INFO, TAG, "PlayStatus : " + mCurrentPlayStatus);
                            skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ONE);
                    }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Invalid message");
                    }
                }
            };
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_START_PLBK_HNDLR_THREAD, "End");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop the thread which handles song playback
     */
    private void stopPlaybackHandlerThread() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_STOP_PLBK_HNDLR_THREAD, "Start");
        if (mPlaybackHandler != null) {
            mPlaybackHandler.removeCallbacksAndMessages(null);
            mPlaybackHandler = null;
        }

        if (mPlaybackHandlerThread != null) {
            mPlaybackHandlerThread.quit();
            mPlaybackHandlerThread.interrupt();
            mPlaybackHandlerThread = null;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_STOP_PLBK_HNDLR_THREAD, "End");
        TraceLog.exitLog();
    }

    /**
     * @brief Function to show Ipc information
     * @param notificationType : notification type
     * @param trackInfo : track info
     */
    private void showIpcInfo(int notificationType, TrackInfo trackInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SHOW_IPC_INFO_CALLED);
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
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SHOW_IPC_INFO,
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_SND_IPC_TRACK_INFO);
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
     * Method to clear ipc audio in error state
     */
    private void clearIpcAudioOnError() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_CLR_IPC_AUDIO);
        if (mMediaConfigManager != null && mSourceNotifications != null
                && mMediaConfigManager.validateVehicleModel(Constants.getMcaBaseModels()) && mESystemState != null
                && mESystemState == ESystemState.FULL) {
            MediaIpcSrvManager.getInstance().notifyClearAudio();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current playing track info.
     * @param index : song index
     * @return TrackInfo : current playing track info
     */
    private TrackInfo getCurrentPlayingTrackInfo(int index) {
        TraceLog.entryLog();
        TrackInfo currentTrackInfo = null;
        if (!mMediaList.isEmpty()) {
            int songCount = index;
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_CUR_TRK_INFO,
                    "songCount : " + songCount + "total track:" + mMediaList.size());
            TraceLog.log(Log.INFO, TAG, "songCount: " + songCount + "total track: :" + mMediaList.size());
            currentTrackInfo = new TrackInfo(mMediaMetaData, songCount + 1, mMediaList.size());
        } else {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_USB_MGR_GET_CRNT_TRK_EMPTY_MEDIA_LIST);
        }
        TraceLog.exitLog();
        return currentTrackInfo;
    }


}