/**
 * @file        ProjectionManager.java
 * @brief       ProjectionManager contains methods which carryout projection handling logic.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.projection;

import static android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION;
import static com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaFileProvider.getUriForFile;
import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.TAG_IPOD_SERVICE_CLASS_NAME;
import static com.mitsubishielectric.ahu.lib.ipodserviceinterface.constants.IpodServiceConstants.TAG_IPOD_SERVICE_PACKAGE_NAME;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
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
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ISourceBase;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ISourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.MediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorMediaDataListener;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IProjectionDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodProjectionServiceListener;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceCallBacks;
import com.mitsubishielectric.ahu.lib.ipodserviceinterface.IipodServiceInterface;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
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
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

/**
 * @brief ProjectionManager contains methods for projection handling logic
 */
public class ProjectionManager implements IProjectionInterface, ISourceBase.ISourceBrowse {

    /**
     * String constant for package name of Device Mirror Manager
     */
    private static final String DEVICE_MIRROR_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.smartprojection";

    /**
     * String constant holding DeviceMirrorManager package name
     */
    private static final String DEVICE_MIRROR_SERVICE_NAME =
            "com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkService";

    /**
     * Service class name used for binding with service
     */
    private static final String DEVICE_SERVICE_CLASS = "com.mitsubishielectric.ahu.appservice."
            + "devicemanagerservice.DeviceManagerService";

    /**
     * Service package name used for binding with service
     */
    private static final String DEVICE_SERVICE_PACKAGE =
            "com.mitsubishielectric.ahu.appservice.devicemanagerservice";

    /**
     * Constant used for converting time to milli seconds
     */
    private static final int TIME_TO_MILLI_SEC = 1000;

    /**
     * Constant for CONNECTION_WAIT_TIMEOUT
     */
    private static final int CONNECTION_WAIT_TIMEOUT = 15000;

    /**
     * Member variable to keep projection source active status
     */
    private static boolean sIsProjectionSourceActive;

    /**
     * Member variable for keeping the instance of ISourceNotifications.
     */
    @Nullable
    private ISourceNotifications mSourceNotifications;

    /**
     * Instance of IDeviceManagerService to handle Device service manager
     */
    @Nullable
    private IDeviceManagerService mDeviceManagerService;

    /**
     * IProjectionDeviceManagerServiceCallbacks class instance to manage callbacks
     */
    private IProjectionDeviceManagerCallbacks mProjectionDeviceManagerCallbacks;

    /**
     * Member variable for keeping the instance of ProjectionListener.
     */
    private ProjectionListener mProjectionListener;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of IServiceConnection.
     */
    private IServiceConnection mServiceConnection;

    /**
     * Member variable for keeping the Connection status.
     */
    private int mConnectionStatus = Constants.ConnectionStatus.NOT_AVAILABLE;

    /**
     * Member variable is used to represent the device state information.
     */
    private SourceStateInfo mSourceStateInfo;

    /**
     * Member variable for keeping the device connection info.
     */
    private DeviceConnectionInfo mDeviceConnectionInfo;

    /**
     * Member variable for keeping the current source type.
     */
    private int mSourceType;

    /**
     * Member variable to store service type
     */
    private String mServiceType;

    /**
     * Member variable to store service type
     */
    private Context mContext;

    /**
     * Instance of DeviceMirrorManager
     */
    private DeviceMirrorManager mDeviceMirrorManager;

    /**
     * Member variable for keeping the total duration.
     */
    private int mTotalDuration;

    /**
     * Variable to store current album art path.
     */
    @Nullable
    private String mAlbumArtPath;

    /**
     * Member variable for keeping the shuffle status.
     */
    private int mShuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;

    /**
     * Variable to store the current song id.
     */
    @Nullable
    private MediaMetadata mMediaMetadata = null;

    /**
     * Member variable for keeping the repeat status.
     */
    private int mRepeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;

    /**
     * Member variable for keeping the singleton instance of MediaConnectionManager
     */
    private MediaConnectionManager mMediaConnectionManager =  MediaConnectionManager.getInstance();

    /**
     * Member variable to store current track progress time.
     */
    private int mElapsedTimeInMilliSec;

    /**
     * Variable to keep the connection wait timer started state
     */
    private boolean mConnectionWaitTimerStarted = false;

    /**
     * Variable to keep the object of connection wait timeout handler
     */
    private Handler mConnectionWaitTimeoutHandler = new Handler();

    /**
     * Variable to store current play status.
     */
    private int mPlayStatus = Constants.PlayStatus.PAUSE;

    /**
     * Variable to store current play status.
     */
    private int mAlbumId = INVALID_VALUE;

    /**
     * Variable to store current device id.
     */
    @Nullable
    private String mDeviceId;

    /**
     * Variable to store current cms device id.
     */
    private int mCmsDeviceId = INVALID_VALUE;

    /**
     * Variable to store progress value.
     */
    private int mProgress = Constants.DEFAULT_INT_VALUE_ZERO;

    /**
     * Member variable for keeping the instance of IipodServiceInterface.
     */
    private IipodServiceInterface mIpodProjectionServiceInterface = null;

    /**
     * Member variable for keeping the instance of IipodServiceCallBacks.
     */
    private IipodServiceCallBacks mIpodProjectionServiceCallBacks;

    /**
     * Member variable for keeping the instance of IipodProjectionServiceListener.
     */
    private IipodProjectionServiceListener mProjectionServiceListener = null;

    /**
     * Member variable to set the ipod service bind status
     */
    private boolean mIsIpodServiceBinded = false;

    /**
     * Member variable for keeping the media indexing status.
     */
    private MediaIndexingStatus mMediaIndexingStatus = new MediaIndexingStatus(Constants.IndexingStatus.NOT_AVAILABLE,
            Constants.DEFAULT_INT_VALUE_ZERO);

    /**
     * Runnable to define the object of connection wait timeout action
     */
    private Runnable mConnectionWaitTimeoutAction = () -> {
        mConnectionWaitTimerStarted = false;
        serviceConnectionInitialize();
    };

    /**
     * Member variable is used to keep the instance of ServiceConnection for DeviceManager
     */
    private ServiceConnection mDeviceManagerConnection = new ServiceConnection() {
        /**
         * @brief This function is called when a connection to the Service has been established,
         *        with the of the communication channel to the Service.
         * @param name    : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel,
         *                which you can now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mDeviceManagerService = IDeviceManagerService.Stub.asInterface(service);
            mProjectionDeviceManagerCallbacks = mProjectionListener.getProjectionListener();
            TraceLog.log(Log.INFO, TAG, "onServiceConnected -"
                    + " ProjectionDeviceManagerServiceConnection");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SRV_CONNECTED);
            try {
                if (mDeviceManagerService != null) {
                    mDeviceManagerService.registerProjectionCallbacks(
                            mProjectionDeviceManagerCallbacks);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "onServiceConnected mDeviceManagerConnection mDeviceManagerService is null");
                }
                if (mSourceType == Constants.SourceType.CP_PROJECTION
                    || mSourceType == Constants.SourceType.AA_PROJECTION
                    || mSourceType == Constants.SourceType.CL_PROJECTION) {
                    getWirelessProjectionDeviceConnectionInfo();
                }
                getWiredProjectionDeviceConnectionInfo();
                notifyServiceInitialized();
            } catch (RemoteException e) {
                TraceLog.log(Log.ERROR, TAG, "Remote Exception" + e);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Call back method onServiceDisconnected
         * @param name : component name
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onServiceDisconnected -"
                    + " ProjectionDeviceManagerServiceConnection");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SRV_DISCONN);
            try {
                mDeviceManagerService.unregisterProjectionCallbacks(
                        mProjectionDeviceManagerCallbacks);
                mDeviceManagerService = null;
            } catch (RemoteException e) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SRV_DISCONN_EXCEPTN, e.getMessage());
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable is used to keep the instance of ServiceConnection for DeviceMirrorManager
     */
    private ServiceConnection mDeviceMirrorConnection = new ServiceConnection() {

        /**
         * @brief This function is called when a connection to the Service has been established.
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel, which you can
         *                 now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            DeviceMirrorManager.setBinder(service);
            mDeviceMirrorManager = DeviceMirrorManager.getInstance();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_DEV_MIRROR_MGR_SRV_CONNECTED);
            TraceLog.log(Log.INFO, TAG, "DeviceMirrorManager : onServiceConnected");
            notifyServiceInitialized();
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mDeviceMirrorManager = null;
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_DEV_MIRROR_MGR_SRV_DISCONNECTED);
            TraceLog.log(Log.INFO, TAG, "DeviceMirrorManager : onServiceDisconnected");
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable for keeping the instance of ipod ServiceConnection.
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
            mIpodProjectionServiceCallBacks = IipodServiceCallBacks.Stub.asInterface(service);
            try {
                mIpodProjectionServiceInterface = mIpodProjectionServiceCallBacks.getSyncConnection();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_IPOD_SRV_CONNECTED);
                notifyServiceInitialized();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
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
            mIpodProjectionServiceInterface = null;
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_IPOD_SRV_DIS_CONNECTED);
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable is used to keep the callback instance of DeviceMirrorMediaDataListener
     */
    private DeviceMirrorMediaDataListener mDeviceMirrorMediaDataListener = new DeviceMirrorMediaDataListener() {
        /**
         * @brief Music status change callback
         * @param status : music status
         */
        @Override
        public void onMusicStatusChanged(DeviceMirrorConst.MusicStatus status) {
            TraceLog.entryLog();
            if (mSourceNotifications != null && status != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_MUSIC_STATUS_CHANGED, status.toString());
                final int currentStatus = (status == DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING)
                        ? Constants.PlayStatus.PLAY : Constants.PlayStatus.PAUSE;
                final int previousStatus = mPlayStatus;
                setPlayStatus(status);
                TraceLog.log(TAG, "music status :" + status);
                if (currentStatus != previousStatus) {
                    if (mPlayStatus == Constants.PlayStatus.PLAY
                            && MediaServiceManager.getMediaServiceManager().isKeySenseEntertainmentMuted()) {
                        mPlayStatus = Constants.PlayStatus.PAUSE;
                        pause();
                    }
                    mSourceNotifications.notifyPlayStatus(mPlayStatus);
                }
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SRC_NTFCN_AND_STATUS,
                        "mSourceNotifications is null " + " ,music status : " + status);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Metadata change callback
         * @param metadata : metadata
         */
        @Override
        public void onMediaMetadataChange(MediaMetadata metadata) {
            TraceLog.entryLog();
            boolean isMetadataChanged  = isMetaDataChanged(metadata);
            if (isMetadataChanged) {
                mMediaMetadata = metadata;
            }
            if (mSourceNotifications != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_MEDIA_METADATA_CHANGE);
                if (metadata != null) {
                    int deviceType = mDeviceConnectionInfo.getDeviceType();
                    if (isMetadataChanged) {
                        mProgress = Constants.DEFAULT_INT_VALUE_ZERO;
                        TrackInfo trackInfo = getTrackInfo(metadata);
                        mAlbumArtPath = getAlbumArtPath(metadata);
                        mSourceNotifications.notifyTrackChange(trackInfo);
                        int totalTimeInMilliSec = mTotalDuration * TIME_TO_MILLI_SEC;
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_METADATA_PROGRESS_VAL,
                                new Integer[]{mProgress, totalTimeInMilliSec});
                        mSourceNotifications.notifyProgressUpdate(mProgress, totalTimeInMilliSec);
                    }
                    if (deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                            || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP) {
                        if (!isMetadataChanged) {
                            mAlbumArtPath = getAlbumArtPath(metadata);
                            TraceLog.log(Log.INFO, TAG, "Album Art path" + mAlbumArtPath);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SAVE_IMG_ALBUM_ART_PATH,
                                    mAlbumArtPath);
                            mSourceNotifications.notifyArtWorkChange(mAlbumArtPath);
                        }
                        int shuffleMode = metadata.getShuffleMode();
                        int repeatMode = metadata.getRepeatMode();
                        TraceLog.log(TAG, "shuffleMode old :" + mShuffleStatus
                                + " newShuffleMode " + shuffleMode);
                        TraceLog.log(TAG, "getRepeatMode old :" + mRepeatStatus
                                + " newRepeatMode : " + repeatMode);
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_MEDIA_SHUFFLE_STATUS,
                                "oldShuffleMode : " + mShuffleStatus + " newShuffleMode : " + shuffleMode);
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_MEDIA_REPEAT_STATUS,
                                "oldRepeatMode : " + mRepeatStatus + " newRepeatMode : " + repeatMode);
                        mShuffleStatus = shuffleMode;
                        mSourceNotifications.notifyShuffleStatus(mShuffleStatus);
                        mRepeatStatus = repeatMode;
                        mSourceNotifications.notifyRepeatStatus(mRepeatStatus);
                    } else if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
                        mAlbumArtPath = getAlbumArtPath(metadata);
                        mSourceNotifications.notifyArtWorkChange(mAlbumArtPath);
                    } else {
                        TraceLog.log(TAG, "onMediaMetadataChange not a carplay devicetype");
                    }
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Progress change callback
         * @param progress : progress
         */
        @Override
        public void onMediaProgressChange(int progress) {
            TraceLog.entryLog();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PROGRESS_CHANGED,
                    progress);
            if (mSourceNotifications != null) {
                mProgress = progress;
                mElapsedTimeInMilliSec = mProgress * TIME_TO_MILLI_SEC;
                int totalTimeInMilliSec = mTotalDuration * TIME_TO_MILLI_SEC;
                TraceLog.log(TAG, " progress : " + mProgress);
                TraceLog.log(TAG, " totalDuration : " + mTotalDuration);
                mSourceNotifications.notifyProgressUpdate(mElapsedTimeInMilliSec, totalTimeInMilliSec);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief UsbManager constructor
     * @param sourceType : source type
     * @param serviceType : service type
     */
    public ProjectionManager(int sourceType, String serviceType) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        mProjectionListener = new ProjectionListener(this);
        mSourceType = sourceType;
        mSourceStateInfo = new SourceStateInfo(mSourceType);
        mDeviceConnectionInfo = new DeviceConnectionInfo(mSourceType);
        mDeviceConnectionInfo.setServiceType(serviceType);
        mServiceType = serviceType;
    }

    /**
     * @brief Initializer function to initialize ProjectionManager
     * @param context : Application context
     * @param serviceConnection : interface to interface to notify Media Service Manager
     */
    @Override
    public void init(Context context, IServiceConnection serviceConnection) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGT_INIT);
        mServiceConnection = serviceConnection;
        mContext = context;
        mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
        mDeviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
        mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        mDeviceConnectionInfo.setDeviceName(null);
        mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.NONE);
        mDeviceConnectionInfo.setSerialNumber(null);
        mDeviceId = null;
        resetProjectionData();
        if (mDeviceManagerService == null || mDeviceMirrorManager == null
                || (mIpodProjectionServiceInterface == null && isProjectionCp())) {
            if (mDeviceManagerService == null) {
                bindDeviceManagerService(context);
            } else {
                TraceLog.log(Log.INFO, TAG, "DVM service already binded");
            }
            if (mDeviceMirrorManager == null) {
                bindDeviceMirrorService();
            } else {
                TraceLog.log(Log.INFO, TAG, "DMM service already binded");
            }
            if (mIpodProjectionServiceInterface == null && isProjectionCp()) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_BINDING);
                if (mProjectionServiceListener == null) {
                    mProjectionServiceListener = new IpodProjectionListener(this);
                } else {
                    TraceLog.log(Log.INFO, TAG, "mProjectionServiceListener is already created");
                }
                bindIpodService();
            } else {
                TraceLog.log(Log.INFO, TAG, "ipod service already binded");
            }
        } else {
            startConnectionWaitTimer();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Source start logic will be handled here
     * @param sourceNotifications : interface to notify HMI about service updates.
     */
    @Override
    public void start(ISourceNotifications sourceNotifications) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGT_START);
        if (mSourceNotifications == null) {
            mSourceNotifications = sourceNotifications;
            MediaCommonData.getMediaCommonData().setCurrentSource(mSourceType);
            notifySourceState();
            setProjectionActiveStatus(true);
            int deviceType = mDeviceConnectionInfo.getDeviceType();
            if (deviceType != Constants.DeviceType.NONE) {
                initiateProjectionStart(deviceType);
                registerProjectionListener();
                requestIndexingStatus(Constants.IndexingRequest.REQ_INDEX_GET);
            } else {
                if (mSourceNotifications != null) {
                    mSourceNotifications.notifyDeviceConnection(mDeviceConnectionInfo);
                }  else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "mSourceNotifications is null on notifyDeviceConnection");
                }
                TraceLog.log(Log.WARN, TAG, "DeviceType NONE!!!");
            }
        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_START_NOTIF_ALREADY_EXISTS);
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGT_START_END);
        TraceLog.exitLog();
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
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    @Override
    public boolean isCurrentPlayingList(BrowseContext browseContext) {
        //isCurrentPlayingList API is not supported for CP.
        return true;
    }

    /**
     * @brief Method for starting projection start events.
     * @param deviceType : current device type.
     */
    private void initiateProjectionStart(int deviceType) {
        TraceLog.entryLog();
        if (mDeviceMirrorManager != null) {
            mDeviceMirrorManager.registerMediaDataListener(mDeviceMirrorMediaDataListener);
            setPlayStatus(mDeviceMirrorManager.getMusicStatus());
            if (mPlayStatus == Constants.PlayStatus.PLAY
                    && MediaServiceManager.getMediaServiceManager().isKeySenseEntertainmentMuted()) {
                mPlayStatus = Constants.PlayStatus.PAUSE;
                pause();
            }
            if (mSourceNotifications != null) {
                mSourceNotifications.notifyPlayStatus(mPlayStatus);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mSourceNotifications is null on notifyPlayStatus");
            }
            mMediaMetadata = mDeviceMirrorManager.getMediaMetadata();
            if (mIpodProjectionServiceInterface != null && isProjectionCp()) {
                try {
                    MediaMetaData mediaMetaData = mIpodProjectionServiceInterface.getCurrentMetadata();
                    if (mediaMetaData != null) {
                        mAlbumId = mediaMetaData.getAlbumId();
                    } else {
                        TraceLog.log(Log.WARN, TAG, "initiateProjectionStart mAlbumId" + mAlbumId);
                    }
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_ALBUM_ID,
                            "initiateProjectionStart mAlbumId " + mAlbumId);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("getCurrentMetadata RemoteException: ", e);
                }
            }
            TrackInfo trackInfo = getTrackInfo(mMediaMetadata);
            mAlbumArtPath = getAlbumArtPath(mMediaMetadata);
            if (mSourceNotifications != null) {
                mSourceNotifications.notifyTrackChange(trackInfo);
                initShuffleAndRepeatStatus(deviceType);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mSourceNotifications is null on notifyTrackChange");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked on projection stops
     */
    @Override
    public void stop() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            setProjectionActiveStatus(false);
            mSourceNotifications = null;
            resetProjectionData();
            if (mDeviceMirrorManager != null) {
                mDeviceMirrorManager.unregisterMediaDataListener(mDeviceMirrorMediaDataListener);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "ProjectionManager stop() mDeviceMirrorManager");
            }
            unRegisterProjectionListener();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGT_STOP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to show EIS State Change
     * @param state : EIS State
     */
    @Override
    public void onEisStateChange(EISState state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "EIS State : " + state);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_EIS_STATE_CHANGE, state.name());
        if (state == EISState.Abnormal) {
            mSourceStateInfo.setSourceStatus(Constants.SourceState.EIS_STATE_ABNORMAL);
            notifySourceState();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify projection source state change event.
     */
    private void notifySourceState() {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifySourceStateInfo(mSourceStateInfo);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mSourceNotifications is null on notifySourceStateInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the device type attached to projection source
     * @return int : device type
     */
    @Override
    public int getDeviceType() {
        TraceLog.entryLog();
        int deviceType = mDeviceConnectionInfo.getDeviceType();
        TraceLog.log(TAG, " deviceType : " + deviceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_DEVICE_TYPE, deviceType);
        TraceLog.exitLog();
        return deviceType;
    }

    /**
     * @brief Notification for projection device status changed
     * @param deviceData : projection device data
     * @param connectionStatus : projection connection status
     */
    public void onProjectionDeviceUpdate(DeviceData deviceData, int connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "connectionStatus : " + connectionStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PROJ_DEV_UPDATE_CONN_STATUS, connectionStatus);
        if (deviceData !=  null) {
            if (mSourceType == getReceivedSourceType(deviceData)) {
                if (connectionStatus == DeviceConstants.ConnectionState.CONNECTED
                        || connectionStatus == DeviceConstants.ConnectionState.DISCONNECTED) {
                    int deviceConnectionStatus = (connectionStatus == DeviceConstants.ConnectionState.CONNECTED)
                            ? Constants.ConnectionStatus.CONNECTED : Constants.ConnectionStatus.DISCONNECTED;
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_LISTNR_DEV_STATUS_DATA,
                            deviceData.toString());
                    updateMediaProjectionDevice(deviceData, deviceConnectionStatus);

                }
            } else {
                TraceLog.log(Log.INFO, TAG, "connection event not handled for source : " + mSourceType);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ProjectionManager onProjectionDeviceUpdate deviceData");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notification for projection device status changed
     * @param addedDeviceData : added projection device data
     * @param removedDeviceData : removed projection device data
     */
    public void onProjectionDeviceChanged(DeviceData addedDeviceData, DeviceData removedDeviceData) {
        TraceLog.entryLog();
        if (addedDeviceData != null && removedDeviceData != null) {
            TraceLog.log(Log.INFO, TAG, "mDeviceId " + mDeviceId);
            TraceLog.log(Log.INFO, TAG, "addedDeviceData " + addedDeviceData.toString());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_LISTNR_DEV_CHANGE_ADDED_DATA,
                    addedDeviceData.toString());
            TraceLog.log(Log.INFO, TAG, "removedDeviceData " + removedDeviceData.toString());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_LISTNR_DEV_CHANGE_REMOVED_DATA,
                    removedDeviceData.toString());
            if (mSourceType == getReceivedSourceType(addedDeviceData)) {
                boolean isNewDeviceActive = isProjectionActive(addedDeviceData.getDeviceId());
                boolean isOldDeviceActive = isProjectionActive(removedDeviceData.getDeviceId());
                TraceLog.log(Log.INFO, TAG, "isNewDeviceActive : " + isNewDeviceActive
                        + " isOldDeviceActive : " + isOldDeviceActive);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_DEVICE_STATUS_CHANGED_IS_ACTIVE,
                        "isNewDeviceActive : " + isNewDeviceActive
                                + " isOldDeviceActive : " + isOldDeviceActive);
                if (mDeviceId != null && (isNewDeviceActive || isOldDeviceActive)) {
                    mDeviceId = addedDeviceData.getDeviceId();
                    mDeviceConnectionInfo.setDeviceName(addedDeviceData.getDeviceName());
                    mDeviceConnectionInfo.setSerialNumber(addedDeviceData.getUsbSerialNumber());
                    int deviceType = getProjectionDeviceType(addedDeviceData);
                    mDeviceConnectionInfo.setDeviceType(deviceType);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_DEVICE_STATUS_CHANGED, deviceType);
                } else {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_DEVICE_MERGE_EVENT_NOT_HANDLED);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "connection event not handled for source : " + mSourceType);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current active source
     * @return int : current active source
     */
    @Override
    public int getCurrentSource() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceType;
    }

    /**
     * @brief Method to get the connection status
     * @param context : application context
     * @return int : connection status
     */
    @Override
    public int getConnectionStatus(Context context) {
        TraceLog.entryLog();
        int connectionStatus = mDeviceConnectionInfo.getConnectionStatus();
        TraceLog.log(TAG, "connection status : " + connectionStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_CONNECTION_STATUS, connectionStatus);
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Method to get the device name
     * @return device name.
     */
    @Override
    public String getDeviceName() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDeviceConnectionInfo.getDeviceName();
    }

    /**
     * @brief This function will be called when service stop
     */
    @Override
    public void destroy() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_DESTROY,
                "destroy bind status:" + mIsIpodServiceBinded);
        if (mContext != null && mIsIpodServiceBinded) {
            mContext.unbindService(mIpodServiceConnection);
            mIsIpodServiceBinded = false;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "IpodManager destroy mContext");
        }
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
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SKIP_DETAILS, new Integer[]{skipCount,
            skipDirection});
        if (mDeviceMirrorManager != null) {
            if (skipDirection == Constants.SkipDirection.NEXT) {
                AsyncTask.execute(() -> {
                    for (int i = 0; i < skipCount; i++) {
                        mDeviceMirrorManager.next();
                    }
                });
            } else if (skipDirection == Constants.SkipDirection.PREV) {
                AsyncTask.execute(() -> {
                    for (int i = 0; i < skipCount; i++) {
                        mDeviceMirrorManager.previous();
                    }
                });
            } else {
                TraceLog.log(TAG, "Invalid skip direction" + skipDirection);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ProjectionManager skip mDeviceMirrorManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set shuffle status
     * @param shuffleStatus : status of shuffle
     * @param pressStatus : status of key press/ release
     */
    @Override
    public void setShuffleStatus(int shuffleStatus, int pressStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRESS_STATUS, pressStatus);
        int deviceType = mDeviceConnectionInfo.getDeviceType();
        if (mDeviceMirrorManager != null
                && (deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP)) {
            TraceLog.log(TAG, "shuffleStatus :" + shuffleStatus);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SET_SHUFFLE_STATUS, shuffleStatus);
            mDeviceMirrorManager.changeShuffleCarPlay(pressStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : status of repeat
     * @param pressStatus : status of key press/ release
     */
    @Override
    public void setRepeatStatus(int repeatStatus, int pressStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRESS_STATUS, pressStatus);
        int deviceType = mDeviceConnectionInfo.getDeviceType();
        if (mDeviceMirrorManager != null
                && (deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP)) {
            TraceLog.log(TAG, "repeatStatus :" + repeatStatus);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SET_REPEAT_STATUS, repeatStatus);
            mDeviceMirrorManager.changeRepeatCarPlay(pressStatus);
        }
        TraceLog.exitLog();
    }

    @Override
    public int getRepeatStatus() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_REPEAT_STATUS, mRepeatStatus);
        TraceLog.log(TAG, " mRepeatStatus " + mRepeatStatus);
        TraceLog.exitLog();
        return mRepeatStatus;
    }

    @Override
    public int getShuffleStatus() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_SHUFFLE_STATUS, mShuffleStatus);
        TraceLog.log(TAG, " mShuffleStatus " + mShuffleStatus);
        TraceLog.exitLog();
        return mShuffleStatus;
    }

    /**
     * @brief Method to
     * @return boolean : current playing status
     */
    @Override
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.log(TAG, "mPlayStatus " + mPlayStatus);
        boolean playStatus = mPlayStatus == Constants.PlayStatus.PLAY;
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_PLAY_STATUS, playStatus);
        TraceLog.exitLog();
        return playStatus;
    }

    /**
     * @brief Method to get Media Metadata
     * @return TrackInfo : Media track info
     */
    @Override
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_CURRENT_TRACK_INFO);
        TrackInfo trackInfo = getTrackInfo(mMediaMetadata);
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
     * @brief Function to get projection source active status
     * @return boolean : projection source active status
     */
    public static boolean isIsProjectionSourceActive() {
        return sIsProjectionSourceActive;
    }

    /**
     * @brief Function to set projection active status
     * @param isProjectionSourceActive : projection active status
     */
    public void setProjectionActiveStatus(boolean isProjectionSourceActive) {
        TraceLog.entryLog();
        sIsProjectionSourceActive = isProjectionSourceActive;
        TraceLog.log(Log.INFO, TAG, "sIsProjectionSourceActive: " + sIsProjectionSourceActive);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SET_PROJ_SRC_ACTIVE_STATUS, sIsProjectionSourceActive);
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyProjectionSourceActivated(sIsProjectionSourceActive);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to the list of active wired projection devices
     * @param deviceId : device id
     * @return  boolean : is projection active
     */
    private boolean isProjectionActive(String deviceId) {
        TraceLog.entryLog();
        boolean isActive = false;
        try {
            if (mDeviceManagerService != null) {
                isActive = mDeviceManagerService.isProjectionActive(deviceId);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "ProjectionManager getAvailableWiredProjectionDevices mDeviceManagerService");
            }
            TraceLog.log(Log.INFO, TAG, "isActive status: " + isActive);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PROJ_ACTIVE, isActive);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("isProjectionActive  : ", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PROJ_ACTIVE_EXCEPTN,  e.getMessage());
        }
        return isActive;
    }

    /**
     * @brief Function that provides seek info
     * @param  seekInfo : the seek info
     */
    @Override
    public void seek(SeekInfo seekInfo) {
        TraceLog.entryLog();
        int deviceType = mDeviceConnectionInfo.getDeviceType();
        if (seekInfo != null && mDeviceMirrorManager != null
                && (deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
            || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP)) {
            if (seekInfo.getSeekStatus() == Constants.SeekStatus.SEEK_START) {
                if (seekInfo.getSeekDirection() == Constants.SeekDirection.FAST_REWIND) {
                    mDeviceMirrorManager.fastRewind();
                    TraceLog.log(TAG, "fastRewind called");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_FAST_REWIND);
                } else if (seekInfo.getSeekDirection() == Constants.SeekDirection.FAST_FORWARD) {
                    mDeviceMirrorManager.fastForward();
                    TraceLog.log(TAG, "fastForward called");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_FAST_FORWARD);
                } else {
                    TraceLog.log(TAG, "seek Invalid seek direction");
                }
            } else {
                mDeviceMirrorManager.stopFastForwardOrRewind();
                TraceLog.log(TAG, "stopFastForwardOrRewind called");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_STOP_FAST_FORWARD_OR_REWIND);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "DeviceMirrorManager seek seekInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle resume action from AMM
     */
    @Override
    public void resume() {
        TraceLog.log(Log.INFO, TAG, "resume not implemented");
    }

    /**
     * @brief Function to get the list of wireless projection devices
     */
    private void getWirelessProjectionDeviceConnectionInfo() {
        TraceLog.entryLog();
        List<DeviceData> wirelessDevices = getAvailableWirelessProjectionDevices();

        if (wirelessDevices != null && !wirelessDevices.isEmpty()) {
            TraceLog.log(Log.INFO, TAG, "wirelessDevices.size : " + wirelessDevices.size());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_WIRELESS_SIZE, wirelessDevices.size());
            boolean isActive;
            for (DeviceData projectionDevice : wirelessDevices) {
                isActive = isProjectionActive(projectionDevice.getDeviceId());
                if (isActive) {
                    if (mSourceType == getReceivedSourceType(projectionDevice)) {
                        updateMediaProjectionDevice(projectionDevice, Constants.ConnectionStatus.CONNECTED);
                    }
                    break;
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Empty list");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_WIRELESS_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the list of wired projection devices
     */
    private void getWiredProjectionDeviceConnectionInfo() {
        TraceLog.entryLog();
        List<DeviceData> wiredDevices = getAvailableWiredProjectionDevices();
        if (wiredDevices != null && !wiredDevices.isEmpty()) {
            boolean isActive;
            for (DeviceData projectionDevice : wiredDevices) {
                isActive = isProjectionActive(projectionDevice.getDeviceId());
                if (isActive) {
                    if (mSourceType == getReceivedSourceType(projectionDevice)) {
                        updateMediaProjectionDevice(projectionDevice, Constants.ConnectionStatus.CONNECTED);
                    }
                    break;
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Empty list");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_WIRED_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get list of available wired projection devices
     * @return List<DeviceData/>  : list of device data
     * @exception RemoteException  : remote exception
     */
    @Nullable
    private List<DeviceData> getAvailableWiredProjectionDevices() {
        TraceLog.entryLog();
        List<DeviceData> wiredDevices = null;
        try {
            if (mDeviceManagerService != null) {
                wiredDevices = mDeviceManagerService.getAvailableWiredProjectionDevices();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "ProjectionManager getAvailableWiredProjectionDevices mDeviceManagerService");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getAvailableWiredProjectionDevices  : ", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_AVAIL_WIRED_PROJ_DEV_EXCEPTN, e.getMessage());
        }
        TraceLog.log(Log.INFO, TAG, "wiredDevices  :" + wiredDevices);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_WIRED_DEVICES,
                "wiredDevices  :" + wiredDevices);
        TraceLog.exitLog();
        return wiredDevices;
    }

    /**
     * @brief Method to get list of available wireless projection devices
     * @return List<DeviceData/>  : list of device data
     * @exception RemoteException  : remote exception
     */
    @Nullable
    private List<DeviceData> getAvailableWirelessProjectionDevices() {
        TraceLog.entryLog();
        List<DeviceData> wirelessDevices = null;
        try {
            if (mDeviceManagerService != null) {
                wirelessDevices = mDeviceManagerService.getAvailableWirelessProjectionDevices();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mDeviceManagerService is null in getAvailableWirelessProjectionDevices");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getAvailableWirelessProjectionDevices  : ", e);
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_AVAIL_WIRELESS_PROJ_DEV_EXCEPTN,
                    e.getMessage());
        }
        TraceLog.log(Log.INFO, TAG, "wirelessDevices :" + wirelessDevices);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_WIRELESS_DEVICES,
                "wirelessDevices :" + wirelessDevices);
        TraceLog.exitLog();
        return wirelessDevices;
    }

    /**
     * @brief Method to update the projection device list
     * @param  projectionDevice : projection device info
     * @param  deviceConnectionStatus : device connection status
     */
    private void updateMediaProjectionDevice(DeviceData projectionDevice, int deviceConnectionStatus) {
        TraceLog.entryLog();
        // Projection device connected update
        int previousConnectionStatus = mDeviceConnectionInfo.getConnectionStatus();
        TraceLog.log(TAG, "deviceConnectionStatus :" + previousConnectionStatus
                + "newDeviceConnectionStatus :" + deviceConnectionStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PROJ_CONN_STATUS,
                "previousConnectionStatus :" + previousConnectionStatus
                + "deviceConnectionStatus :" + deviceConnectionStatus);
        @Nullable
        final String disconnectedDeviceId = projectionDevice.getDeviceId();
        TraceLog.log(TAG, "newDeviceId :" + disconnectedDeviceId + "currentDeviceId :" + mDeviceId);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_DEVICE_ID_INFO,
                "newDeviceId :" + disconnectedDeviceId + " currentDeviceId :" + mDeviceId);
        if (previousConnectionStatus != deviceConnectionStatus
                && (mDeviceId == null || mDeviceId.equals(disconnectedDeviceId))) {
            mDeviceConnectionInfo.setSerialNumber(projectionDevice.getUsbSerialNumber());
            mDeviceConnectionInfo.setDeviceName(projectionDevice.getDeviceName());
            mDeviceConnectionInfo.setConnectionStatus(deviceConnectionStatus);
            if (deviceConnectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                requestIndexingStatus(Constants.IndexingRequest.REQ_INDEX_SET);
                mDeviceId = null;
                mCmsDeviceId = INVALID_VALUE;
                mDeviceConnectionInfo.setDeviceType(Constants.DeviceType.NONE);
                mSourceStateInfo.setSourceStatus(Constants.SourceState.DEVICE_DISCONNECTED);
                resetProjectionData();
                mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;
                MediaServiceManager.getMediaServiceManager().projectionDeviceDetached(mDeviceConnectionInfo);
            } else {
                mConnectionStatus = Constants.ConnectionStatus.CONNECTED;
                mDeviceId = projectionDevice.getDeviceId();
                mCmsDeviceId = projectionDevice.getConnectionManagerDevId();
                TraceLog.log(Log.INFO, TAG, "mCmsDeviceId :" + mCmsDeviceId);
                mSourceStateInfo.setSourceStatus(Constants.SourceState.READY);
                int deviceType = getProjectionDeviceType(projectionDevice);
                mDeviceConnectionInfo.setDeviceType(deviceType);
                String usbPortNum = getPortNumber(projectionDevice);
                mDeviceConnectionInfo.setPortId(usbPortNum);
                MediaServiceManager.getMediaServiceManager().projectionDeviceAttached(mDeviceConnectionInfo);
                if (mConnectionWaitTimerStarted) {
                    mConnectionWaitTimeoutHandler.removeCallbacks(mConnectionWaitTimeoutAction);
                    mConnectionWaitTimeoutHandler.post(mConnectionWaitTimeoutAction);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind media service
     * @param context : context
     */
    private void bindDeviceManagerService(Context context) {
        TraceLog.entryLog();
        if (context != null) {
            //Intent is created and then bind to the Media service.
            Intent intentMedia = new Intent(DEVICE_SERVICE_PACKAGE);
            intentMedia.setClassName(DEVICE_SERVICE_PACKAGE, DEVICE_SERVICE_CLASS);
            TraceLog.log(Log.INFO, TAG, "Request device manager bind");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SRV_BIND);
            context.bindService(intentMedia, mDeviceManagerConnection, Context.BIND_AUTO_CREATE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind device mirror service
     */
    private void bindDeviceMirrorService() {
        TraceLog.entryLog();
        if (mContext != null) {
            Intent intent = new Intent();
            intent.setClassName(DEVICE_MIRROR_PACKAGE_NAME, DEVICE_MIRROR_SERVICE_NAME);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_DEV_MIRROR_SRV_MGR_BIND);
            boolean bindServiceStatus = mContext.bindService(intent, mDeviceMirrorConnection, Context.BIND_AUTO_CREATE);
            TraceLog.log(Log.INFO, TAG, "bindServiceStatus = " + bindServiceStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind ipod service
     */
    private void bindIpodService() {
        TraceLog.entryLog();
        if (mContext != null) {
            Intent intent = new Intent(TAG_IPOD_SERVICE_PACKAGE_NAME);
            intent.setClassName(TAG_IPOD_SERVICE_PACKAGE_NAME, TAG_IPOD_SERVICE_CLASS_NAME);
            mContext.startService(intent);
            mIsIpodServiceBinded = mContext.bindService(intent, mIpodServiceConnection, Context.BIND_AUTO_CREATE);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_BIND_IPOD_SRV,
                    "bindIpodService status:" + mIsIpodServiceBinded);
        } else {
            TraceLog.log(Log.WARN, TAG, "bindIpodService mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify service initialized status
     */
    private void notifyServiceInitialized() {
        TraceLog.entryLog();
        if (mDeviceMirrorManager != null && mDeviceManagerService != null
                && (mIpodProjectionServiceInterface != null || !isProjectionCp())) {
            startConnectionWaitTimer();
        } else {
            TraceLog.log(Log.WARN, TAG, "projection manager is not ready");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to extract metadata
     * @param projectionMetadata : projection metadata
     */
    private MediaMetaData extractMetadata(final MediaMetadata projectionMetadata) {
        TraceLog.entryLog();
        MediaMetaData mediaMetaData = new MediaMetaData();
        if (projectionMetadata != null) {
            mediaMetaData.setAlbumName(projectionMetadata.getAlbum());
            mediaMetaData.setArtist(projectionMetadata.getArtist());
            mediaMetaData.setAlbumSongName(projectionMetadata.getSong());
            mediaMetaData.setAlbumSongDuration(String.valueOf(projectionMetadata.getDurationSeconds()));
            mediaMetaData.setYear(projectionMetadata.getYear());
            mediaMetaData.setGenre(projectionMetadata.getGenrel());
            mediaMetaData.setComposer(projectionMetadata.getComposer());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_ALBUM_ID,
                    "extractMetadata mAlbumId " + mAlbumId);
            mediaMetaData.setAlbumId(mAlbumId);
            TraceLog.log(TAG, "getTotalTracks : " + projectionMetadata.getTotalTracks());
            TraceLog.log(TAG, "getTrackNumber : " + projectionMetadata.getTrackNumber());
            TraceLog.log(TAG, "getDurationSeconds" + projectionMetadata.getDurationSeconds());
            //Code to extract metadata.
            mTotalDuration = projectionMetadata.getDurationSeconds();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_METADATA_INFO,
                    new Integer[]{projectionMetadata.getTotalTracks(),
                    projectionMetadata.getTrackNumber(),
                    projectionMetadata.getDurationSeconds()}, "totalTracks > TrackNumber >DurationSeconds");
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ProjectionManager extractMetadata projectionMetadata");
        }
        TraceLog.exitLog();
        return mediaMetaData;
    }

    /**
     * @brief Method to extract current album art from the metadata.
     * @param projectionMetadata : metadata for the projection.
     * @return album art path of the current song.
     */
    private String getAlbumArtPath(MediaMetadata projectionMetadata) {
        TraceLog.entryLog();
        String coverArtPath = null;
        if (mDeviceConnectionInfo != null && projectionMetadata != null) {
            if (Constants.SourceType.CP_PROJECTION == mSourceType) {
                String artworkPath = projectionMetadata.getArtworkPath();
                if (artworkPath != null) {
                    Bitmap bitmap = BitmapFactory.decodeFile(artworkPath);
                    coverArtPath = saveImage(bitmap);
                }
            } else if ((mSourceType == Constants.SourceType.AA_PROJECTION
                    || mSourceType == Constants.SourceType.CL_PROJECTION)
                    && projectionMetadata.getAlbumArt() != null) {
                byte[] data = projectionMetadata.getAlbumArt();
                int dataSize = data.length;
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_ALBUM_ART_IMAGE_SIZE,
                        "album art data size : " + dataSize);
                if (data.length <= Constants.MAX_ALBUM_ART_SIZE) {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
                    if (bitmap != null) {
                        TraceLog.log(Log.INFO, TAG, "Writing Album Art");
                        coverArtPath = saveImage(bitmap);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Album art decode failed");
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "UsbManager getAlbumArtPath bitmap");
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "getAlbumArtPath not a projection device ");
            }
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_ALBUM_ART_PATH_SAVE_IMAGE, coverArtPath);

        TraceLog.log(TAG, "albumArt : " + coverArtPath);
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
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SAVE_IMG_NEW_DIR);
                directory.mkdirs();
            }
            File tempMediaFile = new File(directory, Constants.MEDIA_COVER_ART_TEMP);
            File mediaFile = new File(directory, Constants.MEDIA_COVER_ART);
            try (FileOutputStream stream = new FileOutputStream(tempMediaFile)) {
                lowBitmap.compress(Bitmap.CompressFormat.PNG, Constants.ALBUM_ART_QUALITY,
                        stream);
            } catch (IOException e) {
                TraceLog.exceptionLog("FileNotFoundException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_SAVE_IMG_FILE_NOT_FOUND_EXCEPTN, e.getMessage());
            }
            try {
                Files.move(tempMediaFile.toPath(), mediaFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                TraceLog.exceptionLog("IOException", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_REPLACE_IMG_EXCEPTION, e.getMessage());
            }
            Uri contentUri = getUriForFile(mContext, Constants.MEDIA_AUTHORITY_FILE_PROVIDER, mediaFile);
            coverArtPath = getAlbumArtUriPath(mContext, contentUri);
            TraceLog.log(Log.INFO, TAG, "Album Art path" + coverArtPath);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_SAVE_IMG_ALBUM_ART_PATH, coverArtPath);
        } else {
            TraceLog.log(Log.INFO, TAG, "Error creating bitmap");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "UsbManager saveImage bitmap");
        }
        TraceLog.exitLog();
        return coverArtPath;
    }

    @Override
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.log(TAG, "albumArt : " + mAlbumArtPath);
        TraceLog.exitLog();
        return mAlbumArtPath;
    }

    /**
     * @brief Method to get device type of projection
     * @param deviceData : device data
     * @return int : device type
     */
    private int getProjectionDeviceType(DeviceData deviceData) {
        TraceLog.entryLog();
        int deviceType = Constants.DeviceType.NONE;
        if (deviceData != null) {
            int projectionType = getProjectionProfileType(deviceData);
            TraceLog.log(Log.INFO, TAG, "projectionType : " + projectionType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PROJ_TYPE, projectionType);

            if (deviceData.getLastConnectionType() == Constants.ProjectionConnectionType.WIRED) {

                if (projectionType == Constants.ProjectionType.ANDROID_AUTO) {
                    deviceType = Constants.DeviceType.PROJECTION_WIRED_AA;
                } else if (projectionType == Constants.ProjectionType.APPLE_CARPLAY) {
                    deviceType = Constants.DeviceType.PROJECTION_WIRED_CP;
                } else if (projectionType == Constants.ProjectionType.BAIDU_CARLIFE) {
                    deviceType = Constants.DeviceType.PROJECTION_WIRED_CL;
                } else {
                    TraceLog.log(Log.INFO, TAG, "getProjectionDeviceType Invalid wired projection device ");
                }
            } else {
                deviceType = (projectionType == Constants.ProjectionType.ANDROID_AUTO)
                        ? Constants.DeviceType.PROJECTION_WIRELESS_AA
                        : Constants.DeviceType.PROJECTION_WIRELESS_CP;
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ProjectionManager getProjectionDeviceType deviceData");
        }
        TraceLog.log(Log.INFO, TAG, "deviceType : " + deviceType);
        TraceLog.exitLog();
        return deviceType;
    }

    /**
     * @brief Method to get source type of projection
     * @param deviceData : device data
     * @return int ; received source type
     */
    private int getReceivedSourceType(DeviceData deviceData) {
        TraceLog.entryLog();
        int receivedSourceType = Constants.SourceType.NONE;
        if (deviceData != null) {
            int connectionType = deviceData.getLastConnectionType();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_CONNECTED_DEV_TYPE, connectionType);
            if (connectionType == Constants.ProjectionConnectionType.WIRED) {
                //Handle the device connection for USB1/USB2 projection source
                String usbPortNum = getPortNumber(deviceData);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_WIRED_DEV_CONNECTED_PORT_NUMBER,
                        usbPortNum);
                receivedSourceType = mMediaConnectionManager.getSourceType(String.valueOf(usbPortNum));
            } else if (connectionType == Constants.ProjectionConnectionType.WIRELESS) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_WIRELESS_DEV_CONNECTED);
            } else {
                TraceLog.log(Log.INFO, TAG, "getReceivedSourceType Invalid projection connection type");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ProjectionManager getReceivedSourceType deviceData");
        }
        receivedSourceType = getDedicatedProjectionSourceType(deviceData, receivedSourceType);
        TraceLog.log(Log.INFO, TAG, "receivedSourceType = " + receivedSourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_RECEIVED_SOURCE_TYPE, receivedSourceType);
        TraceLog.exitLog();
        return receivedSourceType;
    }

    /**
     * @brief Method to get dedicated projection source type.
     * @param deviceData : device data.
     * @param receivedSourceType : source type.
     * @return received source Type.
     */
    private int getDedicatedProjectionSourceType(DeviceData deviceData, int receivedSourceType) {
        TraceLog.entryLog();
        if (mSourceType == Constants.SourceType.CL_PROJECTION
            || mSourceType == Constants.SourceType.AA_PROJECTION
            || mSourceType == Constants.SourceType.CP_PROJECTION) {
            int deviceType = mDeviceConnectionInfo.getDeviceType();
            if (deviceType == Constants.DeviceType.NONE) {
                deviceType = getProjectionDeviceType(deviceData);
            }
            if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
                receivedSourceType = Constants.SourceType.CL_PROJECTION;
            } else if (deviceType == Constants.DeviceType.PROJECTION_WIRED_AA
                    || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_AA) {
                receivedSourceType = Constants.SourceType.AA_PROJECTION;
            } else if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                    || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP) {
                receivedSourceType = Constants.SourceType.CP_PROJECTION;
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid device type");
            }
        }
        TraceLog.exitLog();
        return receivedSourceType;
    }

    /**
     * @brief Method to init current repeat and shuffle status.
     * @param deviceType : device type for the current projection.
     */
    private void initShuffleAndRepeatStatus(int deviceType) {
        TraceLog.entryLog();
        if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP) {
            mShuffleStatus = mDeviceMirrorManager.getShuffleMode();
            mRepeatStatus = mDeviceMirrorManager.getRepeatMode();
            if (mSourceNotifications != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_MEDIA_SHUFFLE_STATUS,
                        "shuffleStatus : " + mShuffleStatus);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_MEDIA_REPEAT_STATUS,
                        "shuffleStatus : " + mRepeatStatus);
                mSourceNotifications.notifyShuffleStatus(mShuffleStatus);
                mSourceNotifications.notifyRepeatStatus(mRepeatStatus);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset all local variable in the projection manager.
     */
    private void resetProjectionData() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_RESET_DATA);
        mShuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
        mRepeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        mTotalDuration = Constants.INVALID_VALUE;
        mElapsedTimeInMilliSec = Constants.INVALID_VALUE;
        mPlayStatus = Constants.PlayStatus.PAUSE;
        mAlbumArtPath = null;
        mMediaMetadata = null;
        mMediaIndexingStatus.setCount(Constants.DEFAULT_INT_VALUE_ZERO);
        mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.NOT_AVAILABLE);
        mAlbumId = INVALID_VALUE;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if metadata is changed.
     * @param newMetadata metadata updated from the system.
     * @return true if metadata is updated otherwise false.
     */
    private boolean isMetaDataChanged(MediaMetadata newMetadata) {
        TraceLog.entryLog();
        boolean isMetaDataChanged = false;
        if (mMediaMetadata != null) {
            if (!Objects.equals(mMediaMetadata.getSong(), newMetadata.getSong())
                    || !Objects.equals(mMediaMetadata.getAlbum(), newMetadata.getAlbum())
                    || !Objects.equals(mMediaMetadata.getArtist(), newMetadata.getArtist())
                    || !Objects.equals(mMediaMetadata.getArtworkPath(), newMetadata.getArtworkPath())
                    || !Objects.equals(mMediaMetadata.getComposer(), newMetadata.getComposer())
                    || !Objects.equals(mMediaMetadata.getGenrel(), newMetadata.getGenrel())
                    || !Objects.equals(mMediaMetadata.getYear(), newMetadata.getYear())
                    || mMediaMetadata.getDurationSeconds() != newMetadata.getDurationSeconds()
                    || mMediaMetadata.getAlbumArt() != newMetadata.getAlbumArt()
                    || mMediaMetadata.getTrackNumber() != newMetadata.getTrackNumber()
                    || mMediaMetadata.getTotalTracks() != newMetadata.getTotalTracks()) {
                isMetaDataChanged = true;
            }
        } else {
            isMetaDataChanged = true;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_IS_METADATA_CHANGED, isMetaDataChanged);
        TraceLog.exitLog();
        return isMetaDataChanged;
    }

    /**
     * @brief Method to check if metadata is changed.
     * @param mediaMetaData metadata updated from the system.
     * @return true if metadata is updated otherwise false.
     */
    private boolean isCpMetaDataChanged(MediaMetaData mediaMetaData) {
        TraceLog.entryLog();
        boolean isMetaDataChanged = false;
        if (mMediaMetadata != null) {
            if (!Objects.equals(mMediaMetadata.getSong(), mediaMetaData.getAlbumSongName())
                    || !Objects.equals(mMediaMetadata.getAlbum(), mediaMetaData.getAlbumName())
                    || !Objects.equals(mMediaMetadata.getArtist(), mediaMetaData.getArtist())
                    || !Objects.equals(mMediaMetadata.getComposer(), mediaMetaData.getComposer())
                    || !Objects.equals(mMediaMetadata.getGenrel(), mediaMetaData.getGenre())) {
                isMetaDataChanged = true;
            }
        } else {
            isMetaDataChanged = true;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_IS_CP_METADATA_CHANGED, isMetaDataChanged);
        TraceLog.exitLog();
        return isMetaDataChanged;
    }

    /**
     * @brief Method to set play status.
     * @param status : music status
     */
    private void setPlayStatus(DeviceMirrorConst.MusicStatus status) {
        TraceLog.entryLog();
        if (status == DeviceMirrorConst.MusicStatus.MUSIC_STATUS_PLAYING) {
            mPlayStatus = Constants.PlayStatus.PLAY;
        } else {
            mPlayStatus = Constants.PlayStatus.PAUSE;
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
            serviceConnectionInitialize();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize service connection
     */
    private void serviceConnectionInitialize() {
        if (mServiceConnection != null) {
            mServiceConnection.onServiceInitialized(mServiceType);
        }
    }

    /**
     * @brief Method to get profile type of projection
     * @param deviceData : device data
     * @return int : projection type
     */
    private int getProjectionProfileType(DeviceData deviceData) {
        TraceLog.entryLog();
        int projectionType = Constants.ProjectionType.NONE;
        if (deviceData != null) {
            HashMap<Integer, Integer> profileMap = deviceData.getProfileMap();
            if (profileMap.get(DeviceConstants.PROFILE_CAR_PLAY)
                    == DeviceConstants.ConnectionState.CONNECTED) {
                projectionType = Constants.ProjectionType.APPLE_CARPLAY;
            } else if (profileMap.get(DeviceConstants.PROFILE_CAR_LIFE)
                    == DeviceConstants.ConnectionState.CONNECTED) {
                projectionType = Constants.ProjectionType.BAIDU_CARLIFE;
            } else {
                projectionType = Constants.ProjectionType.ANDROID_AUTO;
            }
            TraceLog.log(Log.INFO, TAG, "projectionType : " + projectionType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PROJ_TYPE, projectionType);
        }
        TraceLog.exitLog();
        return projectionType;
    }

    /**
     * @brief Method to create a track info.
     * @param projectionMetadata : metadata received from the DMM.
     * @return TrackInfo : for displaying the track in HMI.
     */
    @NonNull
    private TrackInfo getTrackInfo(MediaMetadata projectionMetadata) {
        TraceLog.entryLog();
        int trackNumber = Constants.DEFAULT_INT_VALUE_ZERO;
        int totalTrackNumber = Constants.DEFAULT_INT_VALUE_ZERO;
        if (projectionMetadata != null) {
            trackNumber = projectionMetadata.getTrackNumber();
            totalTrackNumber = projectionMetadata.getTotalTracks();
        }
        int deviceType = mDeviceConnectionInfo.getDeviceType();
        if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP) {
            trackNumber++;
        }
        TraceLog.exitLog();
        MediaMetaData mediaMetaData = extractMetadata(projectionMetadata);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_METADATA, mediaMetaData.toString());
        return new TrackInfo(mediaMetaData,
                trackNumber, totalTrackNumber);
    }

    /**
     * @brief Method to show projection for device mirroring screen.
     */
    @Override
    public void showProjection() {
        TraceLog.entryLog();
        int deviceType = mDeviceConnectionInfo.getDeviceType();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_APP_DRAWER_SRC_SWITCH,
                "showProjection deviceType" + deviceType);
        if (mDeviceMirrorManager != null) {
            if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
                mDeviceMirrorManager.showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT);
            } else {
                mDeviceMirrorManager.showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_MEDIA);
            }
        } else {
            TraceLog.log(TAG, "showProjection mDeviceMirrorManager is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "showProjection mDeviceMirrorManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call next song with key state.
     * @param pressStatus : status from HMI notifying press/release
     */
    @Override
    public void next(int pressStatus) {
        TraceLog.entryLog();
        if (mDeviceMirrorManager != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRESS_STATUS, pressStatus);
            mDeviceMirrorManager.nextCarPlay(pressStatus);
        } else {
            TraceLog.log(TAG, "next mDeviceMirrorManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call previous song with key state.
     * @param pressStatus : status from HMI notifying press/release
     */
    @Override
    public void previous(int pressStatus) {
        TraceLog.entryLog();
        if (mDeviceMirrorManager != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRESS_STATUS, pressStatus);
            mDeviceMirrorManager.previousCarPlay(pressStatus);
        } else {
            TraceLog.log(TAG, "previous mDeviceMirrorManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pause
     */
    @Override
    public void pause() {
        TraceLog.entryLog();
        if (mDeviceMirrorManager != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PAUSE);
            mDeviceMirrorManager.pause();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "pause ProjectionManager pause mDeviceMirrorManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pause with key state
     * @param pressState : status from HMI notifying press/release
     */
    @Override
    public void pause(int pressState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRESS_STATUS, pressState);
        if (mDeviceMirrorManager != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PAUSE);
            mDeviceMirrorManager.pauseCarPlay(pressState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ProjectionManager pause(pressState) mDeviceMirrorManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play
     */
    @Override
    public void play() {
        TraceLog.entryLog();
        if (mDeviceMirrorManager != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PLAY);
            mDeviceMirrorManager.play();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ProjectionManager play mDeviceMirrorManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play with key state
     *  @param pressState : status from HMI notifying press/release
     */
    @Override
    public void play(int pressState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRESS_STATUS, pressState);
        if (mDeviceMirrorManager != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PAUSE);
            mDeviceMirrorManager.playCarPlay(pressState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "play ProjectionManager pause mDeviceMirrorManager");
        }
        TraceLog.exitLog();
    }


    /**
     * Method to invoke hidPlay of DeviceMirrorManager.
     */
    @Override
    public void hidPlay() {
        TraceLog.entryLog();
        if (mDeviceMirrorManager != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_HIDPLAY);
            mDeviceMirrorManager.hidPlay();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "ProjectionManager hidPlay mDeviceMirrorManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change source to projection device is not connected.
     */
    @Override
    public void changeAudioSource() {
        TraceLog.entryLog();
        DeviceMirrorConst.DeviceMirrorMode audioMode = null;
        switch (mSourceType) {
            case Constants.SourceType.CP_PROJECTION:
                audioMode = DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY;
                break;
            case Constants.SourceType.AA_PROJECTION:
                audioMode = DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO;
                break;
            case Constants.SourceType.CL_PROJECTION:
                audioMode = DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE;
                break;
            default:
                TraceLog.log(Log.WARN, TAG, "changeAudioSource Event not handled");
                break;
        }
        if (mDeviceMirrorManager != null && audioMode != null) {
            int mode = audioMode.toNumber();
            int status = mDeviceMirrorManager.changeAudioSourceTo(mode);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_CHANGE_AUDIO_SOURCE,
                    new Integer[] {status, mode});
            TraceLog.log(TAG, "status : " + status + " mode: " + mode);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mDeviceMirrorManager changeAudioSource");
        }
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
     * @brief Function to get current track list size
     * @return int : Size of current track list
     */
    @Override
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        int trackListSize = 0;
        if (mIpodProjectionServiceInterface != null) {
            try {
                trackListSize = mIpodProjectionServiceInterface.getCurrentTrackListSize();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_TRK_LIST_SIZE,
                        "getCurrentTrackListSize " + trackListSize);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentTrackListSize RemoteException: ", e);

            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Projectionmanager getCurrentTrackListSize mIpodProjectionServiceInterface");
        }
        TraceLog.log(Log.INFO, Constants.TAG, "getCurrentTrackListSize " + trackListSize);
        TraceLog.exitLog();
        return trackListSize;
    }

    /**
     * @brief Function to get current track list size
     * @return int : Size of current track list
     */
    @Override
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        int categoryListSize = 0;
        if (mIpodProjectionServiceInterface != null) {
            try {
                categoryListSize = mIpodProjectionServiceInterface.getCategoryListSize(browseContext);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentTrackListSize RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Projectionmanager getCategoryListSize mIpodProjectionServiceInterface");
        }
        TraceLog.log(Log.INFO, Constants.TAG, "getCategoryListSize " + categoryListSize);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_CAT_LIST_SIZE,
                "getCategoryListSize " + categoryListSize);
        TraceLog.exitLog();
        return categoryListSize;
    }

    /**
     * @brief Function is to get category list item
     * @param browseFilter : Filter for browse list
     */
    @Override
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        if (mIpodProjectionServiceInterface != null) {
            try {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_CAT_LIST_ITEMS);
                mIpodProjectionServiceInterface.getCategoryList(browseFilter);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCategoryListItems RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_EXCE_STOP_PL_SEQ_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Projectionmanager getCategoryListItems mIpodProjectionServiceInterface");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get current track list
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    @Override
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        if (mIpodProjectionServiceInterface != null) {
            try {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_TRK_LIST_ITEMS,
                        "getCurrentTrackListItems " + startIndex + ":" + count);
                mIpodProjectionServiceInterface.getCurrentTrackListItems(startIndex, count);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getCurrentTrackListItems RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_EXCE_STOP_PL_SEQ_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Projectionmanager getCurrentTrackListItems mIpodProjectionServiceInterface");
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
        if (mIpodProjectionServiceInterface != null) {
            try {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_PLAY_USING_CNTXT);
                mIpodProjectionServiceInterface.playCurrentSelection(itemContext);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("playCurrentSelection RemoteException: ", e);
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_IPOD_INTERFACE_PL_CRNT_SELECTION_EXCEPTN,
                        e.getMessage());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "projectionmanager playCurrentSelection mIpodProjectionServiceInterface");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get search items
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : Number elements in search result list
     */
    @Override
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        int searchItemSize = 0;
        if (mIpodProjectionServiceInterface != null) {
            try {
                searchItemSize = mIpodProjectionServiceInterface.searchDbRecord(searchString, categoryType);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getSearchItemSize RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "projectionmanager getSearchItemSize mIpodProjectionServiceInterface");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_SERCH_LIST_SIZE,
                "getSearchItemSize " + searchItemSize);
        TraceLog.exitLog();
        return searchItemSize;
    }

    /**
     * @brief This function is to get search character candidates
     * @return char array : character array of search character candidates
     */
    @Override
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        String characterCandidates = Constants.CHARACTERS;
        if (mIpodProjectionServiceInterface != null) {
            try {
                characterCandidates = mIpodProjectionServiceInterface.getSearchCharacterCandidates();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getSearchCharacterCandidates RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "projectionmanager getSearchCharacterCandidates mIpodProjectionServiceInterface");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_SERCH_CANDIDATES_LIST_SIZE,
                "characterCandidates " + characterCandidates);
        TraceLog.exitLog();
        return characterCandidates;
    }

    /**
     * @brief Function to get ABC index
     * @return List : List of ABC index
     */
    @Override
    public List<AbcSectionIndex> getAbcIndexTable() {
        TraceLog.entryLog();
        List<AbcSectionIndex> abcSectionIndexList = null;
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_GET_ABC_TABLE);
        if (mIpodProjectionServiceInterface != null) {
            try {
                abcSectionIndexList = mIpodProjectionServiceInterface.getAbcIndexTable();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getAbcIndexTable RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "projectionmanager getAbcIndexTable mIpodProjectionServiceInterface");
        }

        return abcSectionIndexList;
    }

    /**
     * @brief Function which informs service the browse has exited
     */
    @Override
    public void exitBrowse() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_EXIT_BRWS);
        if (mIpodProjectionServiceInterface != null) {
            try {
                mIpodProjectionServiceInterface.exitBrowse();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getAbcIndexTable RemoteException: ", e);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "projectionmanager exitBrowse mIpodProjectionServiceInterface");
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
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_TRK_LIST_HMI);
        } else {
            TraceLog.log(Log.WARN, TAG, "notifyCurrentTrackListItems mSourceNotifications is null");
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
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_CUR_PL_LIST_HMI);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "notifyCurrentPlayListChanged SourceNotifications is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the current track list items
     * @param browseList : Browse list
     */
    public void notifyonGettingListSuccess(BrowseList browseList) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyCategoryListItems(browseList);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_CAT_SER_LIST_HMI);
        } else {
            TraceLog.log(Log.WARN, TAG, "notifyCurrentTrackListItems mSourceNotifications is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify ipod indexing status
     * @param status : indexing status.
     */
    public void notifyIndexingStatus(MediaIndexingStatus status) {
        TraceLog.entryLog();
        if (status != null) {
            String portInfo = String.valueOf(status.getPort());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_IDX_STATUS,
                    "notifyIndexingStatus portInfo" + portInfo);
            if (isProjectionCp() && TextUtils.equals(portInfo, getCpPortInfo())) {
                mMediaIndexingStatus = status;
                notifyIndexingStatusToHmi(status);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "notifyIndexingStatus status is null");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_IDX_STATUS,
                "mConnectionStatus" + mMediaIndexingStatus.getIndexingProgress());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify ipod indexing status to hmi application
     * @param status : indexing status.
     */
    private void notifyIndexingStatusToHmi(MediaIndexingStatus status) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyIndexingStatus(status);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_IDX_STATUS_HMI);
        } else {
            TraceLog.log(Log.WARN, TAG, "notifyIndexingStatusToHmi mSourceNotifications is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get port number
     * @param deviceData : device data
     * @return String : port number
     */
    private String getPortNumber(DeviceData deviceData) {
        TraceLog.entryLog();
        int portNum = Constants.INVALID_VALUE;
        if (deviceData != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_PORT,
                    "getPortNumber cmsDevId" + deviceData.getConnectionManagerDevId());
            int connectionType = deviceData.getLastConnectionType();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_CONNECTED_DEV_TYPE, connectionType);
            if (connectionType == Constants.ProjectionConnectionType.WIRED) {
                try {
                    if (mDeviceManagerService != null) {
                        portNum = mDeviceManagerService.getDevicePortNumber(
                                deviceData.getConnectionManagerDevId());
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mDeviceManagerService is null");
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("getPortNumber  : ", e);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "getPortNumber connectionType is not WIRED");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "deviceData is null");
        }

        String usbPortNum = Constants.EMPTY_STRING;
        if (portNum != Constants.INVALID_VALUE) {
            usbPortNum = String.valueOf(portNum);
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_PORT,
                "getPortNumber usbPortNum" + usbPortNum);
        TraceLog.exitLog();
        return usbPortNum;
    }

    /**
     * @brief Method to check the projection type
     */
    private boolean isProjectionCp() {
        TraceLog.entryLog();
        boolean status = false;
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_IS_PRO_TYPE, "source:" + mSourceType);
        if (mSourceType == Constants.SourceType.CP_PROJECTION) {
            status = true;
        } else {
            TraceLog.log(Log.WARN, TAG, "isProjectionCp source type is not CP");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to register projection listener
     */
    private void registerProjectionListener() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_RGSTR_LISTR_START,
                "registerProjectionListener registered" + mSourceType);
        if (isProjectionCp() && mIpodProjectionServiceCallBacks != null
                && mProjectionServiceListener != null) {
            try {
                mIpodProjectionServiceCallBacks.registerProjectionListener(mProjectionServiceListener);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "registerProjectionListener not registered");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_RGSTR_LISTR_END);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to unregister projection listener
     */
    private void unRegisterProjectionListener() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_UN_RGSTR_LISTR,
                "unRegisterProjectionListener unregistered" + mSourceType);
        if (isProjectionCp() && mIpodProjectionServiceCallBacks != null
                && mProjectionServiceListener != null) {
            try {
                mIpodProjectionServiceCallBacks.unRegisterProjectionListener(mProjectionServiceListener);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "unRgisterProjectionListener not unregister");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to notify MediaMetaData
     * @param metadata : MediaMetaData.
     */
    public void notifyMetadataChange(MediaMetaData metadata) {
        TraceLog.entryLog();
        if (metadata != null && mSourceNotifications != null) {
            mAlbumId = metadata.getAlbumId();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_METADTA,
                    "notifyMetadataChange metadata" + metadata.toString());
            if (mMediaMetadata != null && !isCpMetaDataChanged(metadata)) {
                TrackInfo trackInfo = getTrackInfo(mMediaMetadata);
                mSourceNotifications.notifyTrackChange(trackInfo);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_PRO_IPOD_NTFY_TRK_HMI);
            } else {
                TraceLog.log(Log.INFO, TAG, "notifyMetadataChange metadata is same");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "notifyMetadataChange mSourceNotifications is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get port id from Cms device Id
     * @return int : port id
     */
    private String getCpPortInfo() {
        TraceLog.entryLog();
        int deviceType = mDeviceConnectionInfo.getDeviceType();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_PORT_INFO,
                "getCpPort devicetype " + deviceType + "mCmsDeviceId" + mCmsDeviceId);
        String portId = Constants.EMPTY_STRING;
        if (deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP) {
            if (mCmsDeviceId != INVALID_VALUE) {
                int portNo = mCmsDeviceId << 4;
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_PORT_INFO,
                        " WLCP protInfo" + portNo);
                portId = String.valueOf(portNo);
            }
        } else if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CP) {
            portId = mDeviceConnectionInfo.getPortId();
        } else {
            TraceLog.log(Log.WARN, TAG, "getCpPort device is not CP");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_GET_PORT_INFO, "getCpPort portId" + portId);
        TraceLog.exitLog();
        return portId;
    }

    /**
     * @brief Method request indexing status
     * @param requestType : get or set indexing status
     */
    private void requestIndexingStatus(int requestType) {
        TraceLog.entryLog();
        if (mIpodProjectionServiceInterface != null && isProjectionCp()) {
            String portNo = getCpPortInfo();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_PROJ_MGR_INDEX_STATUS,
                    "requestIndexingStatus portNo" + portNo + "requestType" + requestType);
            if (!TextUtils.isEmpty(portNo)) {
                try {
                    mIpodProjectionServiceInterface.requestIndexingStatus(portNo, requestType);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("requestIndexingStatus RemoteException: ", e);
                }
            } else {
                if (requestType != Constants.IndexingRequest.REQ_INDEX_SET) {
                    mMediaIndexingStatus.setCount(Constants.DEFAULT_INT_VALUE_ZERO);
                    mMediaIndexingStatus.setIndexingProgress(Constants.IndexingStatus.NOT_AVAILABLE);
                    notifyIndexingStatusToHmi(mMediaIndexingStatus);
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "projectionmanager requestIndexingStatus mIpodProjectionServiceInterface");
        }
        TraceLog.exitLog();
    }
}
