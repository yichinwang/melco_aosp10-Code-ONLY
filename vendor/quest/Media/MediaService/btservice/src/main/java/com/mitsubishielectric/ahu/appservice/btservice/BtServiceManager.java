/**
 * @file        BtServiceManager.java
 * @brief       Media Service manager is common gateway between all
 *              BT sources and BT Service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anandhu Vijayan
 */

package com.mitsubishielectric.ahu.appservice.btservice;

import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_A2DP;
import static com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants.PROFILE_AVRCP;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothAvrcpController;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.media.MediaMetadata;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaBrowserCompat.MediaItem;
import android.support.v4.media.session.MediaControllerCompat;
import android.support.v4.media.session.PlaybackStateCompat;

import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.btserviceinterface.BtDeviceStatus;
import com.mitsubishielectric.ahu.lib.btserviceinterface.IBtServiceListener;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.ITbmDeviceManagerCallBacks;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief BT Service Manager class contains the implementations for the BT media functionalities
 */
public class BtServiceManager  {

    /**
     * Service package name used for binding with service.
     */
    private static final String DEVICE_SERVICE_PACKAGE = "com.mitsubishielectric.ahu.appservice."
            + "devicemanagerservice";

    /**
     * Service class name used for binding with service.
     */
    private static final String DEVICE_SERVICE_CLASS = "com.mitsubishielectric.ahu.appservice."
            + "devicemanagerservice.DeviceManagerService";

    /**
     * Constant for keeping bluetooth package name.
     */
    private static final String BLUETOOTH_PACKAGE_NAME = "com.android.bluetooth";

    /**
     * Constant for keeping bluetooth A2dp package name.
     */
    private static final String BLUETOOTH_AVRCP_BRW_SERVICE_CLASS_NAME =
            "com.android.bluetooth.avrcpcontroller.BluetoothMediaBrowserService";

    /**
     * Constant for keeping CUSTOM_ACTION_SEND_PASS_THRU_CMD.
     */
    private static final String CUSTOM_ACTION_SEND_PASS_THRU_CMD =
            "com.android.bluetooth.avrcpcontroller.CUSTOM_ACTION_SEND_PASS_THRU_CMD";

    /**
     * Constant for keeping key command
     */
    private static final String KEY_CMD = "cmd";

    /**
     * Constant for keeping key state.
     */
    private static final String KEY_STATE = "state";

    /**
     * Constant for keeping search key
     */
    private static final String KEY_SEARCH = "search";

    /**
     * Constant for keeping result success
     */
    private static final int RESULT_SUCCESS = 0;

    /**
     * Constant for keeping state key pressed.
     */
    private static final int KEY_STATE_PRESSED = 0;

    /**
     * Constant for keeping state key released.
     */
    private static final int KEY_STATE_RELEASED = 1;

    /**
     * Constant for keeping fast forward pressed.
     */
    private static final int FASTFORWARD_PRESSED = 0;

    /**
     * Constant for keeping Rewind pressed.
     */
    private static final int REWIND_PRESSED = 1;

    /**
     * Constant for keeping Time out value.
     */
    private static final int TIMEOUT_IN_MS = 1000;

    /**
     * Constant for keeping send pass through command of fast forward.
     */
    private static final int PASS_THRU_CMD_ID_FF = 0x49;

    /**
     * Constant for keeping send pass through command of rewind.
     */
    private static final int PASS_THRU_CMD_ID_REWIND = 0x48;

    /**
     * Member variable for keeping browse list delay in milliseconds
     */
    private static final int MEDIA_BROWSE_CALLBACK_DELAY_MILLIS = 500;

    /**
     * Member variable for keeping all items received delay in milliseconds
     */
    private static final int MEDIA_BROWSE_ITEMS_RECEIVED_DELAY_MILLIS = 900;

    /**
     * Member variable for keeping browse list timeout in milliseconds
     */
    private static final int MEDIA_BROWSE_CALLBACK_TIMEOUT_MILLIS = 5000;

    /**
     * Constant for keeping connect to media browser id.
     */
    private static final int CONNECT_MEDIA_BROWSER = 2;

    /**
     * Member variable for keeping the constant of Feat browse.
     */
    private static final int FEAT_BROWSE = 4;

    /**
     * Member variable for keeping the instance of BtServiceManager
     */
    private static final BtServiceManager BT_SERVICE_MANAGER = new BtServiceManager();

    /**
     * Member variable for keeping settings callback listeners
     */
    private final RemoteCallbackList<IBtServiceListener> mBtServiceCallback =
            new RemoteCallbackList<>();

    /**
     * Member variable for keeping the instance of BtServiceListener
     */
    private  BtServiceListener mBtServiceListener;

    /**
     * Member variable for keeping the instance of BtBrowseLanguageSupport
     */
    private  BtBrowseLanguageSupport mBtBrowseLanguageSupport;

    /**
     * Member variable for keeping the broadcast connection status
     */
    private boolean mBroadCastConnection;

    /**
     * Member variable for keeping the instance of BtServiceNotification
     */
    private BtServiceNotification mBtServiceNotification;

    /**
     * Member variable for keeping the broadcast count
     */
    private int mBroadCastCount;

    /**
     * Member variable to keep the instance of bluetooth avrcp controller.
     */
    private  BluetoothAvrcpController mAvrcpController;

    /**
     * Member variable to keep the instance of Bluetooth Device.
     */
    private  BluetoothDevice mA2dpDevice;

    /**
     * Member variable to keep base category status.
     */
    private boolean mCategoryFound = false;

    /**
     * Member variable to keep default browse status
     */
    private boolean mDefaultBrowse = false;

    /**
     * Member variable to keep category browse status
     */
    private boolean mCategoryBrowse = false;

    /**
     * Member variable to keep connection status.
     */
    private int mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;

    /**
     * Member variable to keep selected base category name.
     */
    @Nullable
    private String mSelectedCategoryName;

    /**
     * Member variable to keep selected mCategoryType.
     */
    private int mCategoryType;

    /**
     * Member variable to keep browse list size
     */
    private int mBrowseListSize;

    /**
     * Member variable to keep exitBrowse Status
     */
    private boolean mExitBrowse = false;

    /**
     * Member variable to keep handler object
     */
    private Handler mHandler;

    /**
     * Member variable to keep timer handler object
     */
    private Handler mTimerHandler;

    /**
     * Member variable to keep browse timeout handler object
     */
    private Handler mBrowseTimeoutHandler;

    /**
     * Member variable to keep browse noitem handler object
     */
    private Handler mBrowseNoItemHandler;

    /**
     * Member variable to keep browse list received handler object
     */
    private Handler mBrowseListReceivedHandler;

    /**
     * Member variable to keep browse Parcelable list
     */
    private CopyOnWriteArrayList<MediaBrowserCompat.MediaItem> mBtBrowseList;

    /**
     * Member variable to keep the instance of bluetooth adapter.
     */
    private BluetoothAdapter mBtAdapter;

    /**
     * Member variable to keep the status of DeviceManager connection
     */
    private boolean mDeviceManagerReady = false;

    /**
     * Member variable of keep the instance of context.
     */
    private Context mContext;

    /**
     *Member variable to keep the status of Bluetooth profile connection.
     */
    private boolean mMediaBrowserConnectionReady = false;

    /**
     * Member variable to keep the status of search
     */
    private boolean mIsSearch = false;

    /**
     * Member variable to keep the status of now playing
     */
    private boolean mIsNowPlaying = false;

    /**
     * Member variable to keep the status of resubscribe browse list
     */
    private boolean mIsResubscribeList = false;

    /**
     * Member variable to keep the selected item position
     */
    private int mSelectedItemPosition = Constants.INVALID_VALUE;

    /**
     * Member variable to keep the max browse items limit
     */
    private int mMaxBrowseItemsLimit = 100;

    /**
     * Member variable to keep the status of all browselist received
     */
    private boolean mIsBrowseCallbackFinished = false;

    /**
     * Member variable to keep the browse callback minimum range
     */
    private int mBrowseCallbackMinRange = 4;

    /**
     * Member variable to store selected parent browse ids list
     */
    private List<String> mBackStackId = new ArrayList<>();

    /**
     * Member variable to store selected browse list position
     */
    private List<Integer> mSelectedBrowseItemPositionList = new ArrayList<>();

    /**
     * Member variable to store browse start folders
     */
    private ArrayList<MediaItem> mBrowseStartFolder = new ArrayList<>();

    /**
     * Member variable to store browse in initial list
     */
    private ArrayList<MediaItem> mBrowseInitialList = new ArrayList<>();

    /**
     * Member variable to store current browse depth
     */
    private int mBrowseCurrentDepth = 0;

    /**
     * Member variable to store backward browse count
     */
    private int mBackwardBrowseCount = 0;

    /**
     * Member variable to store forward browse count
     */
    private int mForwardBrowseCount = 0;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store root id
     */
    @Nullable
    private String mRootParentId;

    /**
     * Member variable to store subscribed parent id
     */
    @Nullable
    private String mSubscribedParentId;

    /**
     * Member variable to store resubscribe parent id
     */
    @Nullable
    private String mResubscribeParentId;

    /**
     * Member variable to store received parent id
     */
    @Nullable
    private String mReceivedParentId;

    /**
     * Member variable to store search string
     */
    @Nullable
    private String mSearchString;

    /**
     * Instance of IDeviceService to handle Device service manager
     */
    @Nullable
    private IDeviceManagerService mDeviceManagerService = null;

    /**
     * Member variable is used for Browses media content offered by a link MediaBrowserService.
     */
    @Nullable
    private MediaBrowserCompat mMediaBrowser;

    /**
     * Member variable is used for the instance of mediaController for an app to interact with an
     * ongoing media session.
     */
    @Nullable
    private MediaControllerCompat mMediaController;

    /**
     * Member variable to store device id
     */
    private String mDeviceId;

    /**
     * Member variable to store current active device id.
     */
    private  String mActiveDeviceId;

    /**
     * IDeviceNotifyHMi class instance to manage callbacks
     */
    private DeviceMangerEventListener mDeviceServiceEventListener;

    /**
     * Member variable to keep seek info.
     */
    private SeekInfo mSeekInfo = new SeekInfo(Constants.DEFAULT_INT_VALUE_ZERO,
            Constants.DEFAULT_INT_VALUE_ZERO);

    /**
     * Member variable to keep the status of ign off signal reception
     */
    private boolean mIsIgnOffSignalReceived = false;

    /**
     * Member variable to keep seek start/stop state.
     */
    private boolean mSeekState = false;

    /**
     * Member variable to lock exit browse operation synchronization.
     */
    private final Object mExitBrowseLock = new Object();

    /**
     * Member variable to store instance of ITbmDeviceManagerCallBacks Listener.
     */
    private ITbmDeviceManagerCallBacks mITbmDeviceManagerCallBacks = new ITbmDeviceManagerCallBacks.Stub() {
        @Override
        public void notifyTbmCallStateChanged(int eCallStatus) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(BtServiceLogIds
                    .BT_SRV_MGR_TBM_CALL_STATE_CHANGED_NOTIFY_ECALL_STATUS, eCallStatus);
            TraceLog.log(Log.INFO, TAG, "notifyEmergencyCallStatus " + eCallStatus);
            mBtServiceNotification.notifyEmergencyCallStatus(eCallStatus);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief An interface for notifying BluetoothProfile IPC clients when they have been connected
     *        or disconnected to the service.
     */
    private BluetoothProfile.ServiceListener mServiceListener =  new BluetoothProfile.ServiceListener() {
        /**
         * @brief Called to notify the client when the proxy object has been connected to the service.
         * @param profile : profile of the connected bluetooth device
         * @param proxy : profile of the connected bluetooth device
         */
        @Override
        public void onServiceConnected(int profile, BluetoothProfile proxy) {
            TraceLog.entryLog();
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_BT_PROF_ON_SRV_CONNECTED);
            if (proxy instanceof BluetoothAvrcpController) {
                TraceLog.log(Log.INFO, TAG, "onServiceConnected profile " + profile);
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_BT_PROF_ON_SRV_CONNECTED_PROF, profile);
                mAvrcpController = (BluetoothAvrcpController) proxy;
                TraceLog.log(Log.INFO, TAG, "onServiceConnected proxy " + proxy);
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_BT_PROF_ON_SRV_CONNECTED_PROXY, proxy.toString());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Called to notify the client that this proxy object has been disconnected from the service.
         * @param profile : profile of the connected bluetooth device
         */
        @Override
        public void onServiceDisconnected(int profile) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onServiceDisconnected profile " + profile);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_BT_PROF_ON_SRV_DISCONNECTED_PROF, profile);
            if (mMediaController != null) {
                mMediaController.unregisterCallback(mBtServiceListener);
            } else {
                TraceLog.log(Log.WARN, TAG, "onServiceDisconnected -mediacontroller null!!");
            }
            mAvrcpController = null;
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable is used for Media Controller Callbacks connection related events in BT.
     */
    private MediaBrowserCompat.ConnectionCallback mMediaBrowserConnectionCallback = new MediaBrowserCompat
            .ConnectionCallback() {

        /**
         * @brief Invoked after connect. when the request has successfully completed.
         */
        @Override
        public void onConnected() {
            TraceLog.entryLog();
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_MEDIA_BROWSER_CONNECTED);
            if (mMediaBrowser != null) {
                if (mMediaBrowser.isConnected()) {
                    mRootParentId = mMediaBrowser.getRoot();
                    try {
                        mMediaController = new MediaControllerCompat(mContext,
                                mMediaBrowser.getSessionToken());
                        mMediaController.registerCallback(mBtServiceListener);
                        mMediaBrowserConnectionReady = true;
                        mIsIgnOffSignalReceived = false;
                        if (mDeviceManagerReady) {
                            mBtServiceNotification.notifyBtServiceReady();
                        } else {
                            TraceLog.log(Log.WARN, TAG, "DeviceManager Not Ready ");
                            mLogUtility.warn(BtServiceLogIds
                                    .BT_SRV_MGR_MEDIA_BROWSER_ON_CONNECTED_MEDIA_BROWSER_NOT_READY);
                        }
                    } catch (IllegalStateException e) {
                        mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_CONNECT_MEDIA_BROWSER_ILLEGAL_STATE_EXCEPN,
                                e.getMessage());
                    } catch (RemoteException e) {
                        mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_MEDIA_BROWSER_CONNECTION_FAILED,
                                e.getMessage());
                        TraceLog.exceptionLog("MediaBrowserCompat.ConnectionCallback MediaController", e);
                    }
                }
            } else {
                TraceLog.log(Log.WARN, Constants.TAG, "Browse object null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BtServiceManager onConnected mMediaBrowser");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when the client is disconnected from the media browser
         */
        @Override
        public void onConnectionSuspended() {
            TraceLog.entryLog();
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_MEDIA_BROWSER_SUSPENDED);
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when the connection to the media browser failed.
         */
        @Override
        public void onConnectionFailed() {
            TraceLog.entryLog();
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_MEDIA_BROWSER_CONNECTION_FAILED);
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable is used to keep the instance of ServiceConnection.
     */
    private ServiceConnection mDeviceManagerConnection = new ServiceConnection() {
        /**
         * @brief This function is called when a connection to the Service has been established,
         *        with the of the communication channel to the Service.
         * @param name : The concrete component name of the service that has been connected
         * @param service : The IBinder of the Service's communication channel,
         *                 which you can now make calls on.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mDeviceManagerService = IDeviceManagerService.Stub.asInterface(service);
            TraceLog.log(Log.INFO, TAG, "onServiceConnected -"
                    + " DeviceManagerServiceConnection");
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_DEV_MGR_SRV_CONNECTION_ON_CONNECTED);
            try {
                mDeviceServiceEventListener = new DeviceMangerEventListener(
                        mBtServiceNotification, mDeviceManagerService);
                mDeviceManagerService.registerMediaCallbacks(mDeviceServiceEventListener);
                mDeviceManagerService.registerTbmDeviceManagerCallbacks(mITbmDeviceManagerCallBacks);
                findConnectionFromDeviceManager();
                mDeviceManagerReady = true;
                if (mMediaBrowserConnectionReady) {
                    mBtServiceNotification.notifyBtServiceReady();
                } else {
                    TraceLog.log(Log.WARN, TAG, "MediaBrowser Not Ready ");
                    mLogUtility.warn(BtServiceLogIds
                            .BT_SRV_MGR_DEV_MGR_SRV_CONNECTION_ON_CONNECTED_PROF_CONNECTION_NOT_READY);
                }
                int emergencyCallStatus = getEmergencyCallStatus();
                mBtServiceNotification.notifyEmergencyCallStatus(emergencyCallStatus);
            } catch (RemoteException e) {
                TraceLog.log(Log.ERROR, TAG, "Remote Exception " + e);
                mLogUtility.warn(BtServiceLogIds
                        .BT_SRV_MGR_DEV_MGR_SRV_CONNECTION_ON_CONNECTED_REMOTE_EXCEPN, e.getMessage());
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This function is called when a connection to the Service has been lost.
         * @param name : The concrete component name of the service
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onServiceDisconnected");
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_DEV_MGR_SRV_CONNECTION_ON_DISCONNECTED);
            try {
                mDeviceManagerService.unregisterTbmDeviceManagerCallbacks(mITbmDeviceManagerCallBacks);
            } catch (RemoteException e) {
                TraceLog.log(Log.ERROR, TAG, "Remote Exception " + e);
                mLogUtility.warn(BtServiceLogIds
                        .BT_SRV_MGR_DEV_MGR_SRV_DISCONNECTION_ON_DISCONNECTED_REMOTE_EXCEPN, e.getMessage());
            }
            mDeviceManagerService = null;
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable is used to keep the instance of Mediabrowse subscription callback.
     */
    private MediaBrowserCompat.SubscriptionCallback mSubscriptionBrowseCallback = new MediaBrowserCompat
            .SubscriptionCallback() {

        /**
         * This function is to get the browse list
         *
         * @param parentId : Id of the browse category
         * @param children : List of items in the browse category
         */
        @Override
        public void onChildrenLoaded(@NonNull String parentId, @NonNull List<MediaItem> children) {
            TraceLog.entryLog();
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_ON_CHILDREN_LOADED,
                    "onChildrenLoaded mForwardBrowseCount " + mForwardBrowseCount
                            + "onChildrenLoaded mBackwardBrowseCount" + mBackwardBrowseCount);
            TraceLog.log(Log.INFO, TAG, "mForwardBrowseCount " + mForwardBrowseCount
                    + "mBackwardBrowseCount" + mBackwardBrowseCount);
            mBrowseTimeoutHandler.removeCallbacks(mBrowseTimeoutRunnable);
            if (mForwardBrowseCount > Constants.DEFAULT_INT_VALUE_ZERO
                    && mBackwardBrowseCount > Constants.DEFAULT_INT_VALUE_ZERO) {
                mBackwardBrowseCount--;
                mForwardBrowseCount--;
                exitList();
                initiateBackwardBrowse();
            } else {
                if (mBackwardBrowseCount > Constants.DEFAULT_INT_VALUE_ZERO) {
                    mBackwardBrowseCount--;
                }
                if (mForwardBrowseCount > Constants.DEFAULT_INT_VALUE_ZERO) {
                    mForwardBrowseCount--;
                }
                if (mBackwardBrowseCount > Constants.DEFAULT_INT_VALUE_ZERO) {
                    exitList();
                    initiateBackwardBrowse();
                } else {
                    processBrowseList(parentId, children);
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable is used for the instance of Handler.
     */
    private Handler mMediaControlsHandler = new Handler() {
        @Override
        public void handleMessage(Message message) {
            TraceLog.entryLog();
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_HANDLE_MSG_SEEK_STATE, mSeekState);
            switch (message.what) {
                case FASTFORWARD_PRESSED:
                    if (mSeekState) {
                        fastForward(true);
                        sendEmptyMessageDelayed(FASTFORWARD_PRESSED, TIMEOUT_IN_MS);
                    }
                    break;
                case REWIND_PRESSED:
                    if (mSeekState) {
                        rewind(true);
                        sendEmptyMessageDelayed(REWIND_PRESSED, TIMEOUT_IN_MS);
                    }
                    break;
                case CONNECT_MEDIA_BROWSER:
                    connectMediaBrowser();
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "Unknown msg: " + message.what);
                    mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_MEDIA_CTRL_HANDLER_UNKNOWN_MSG, message.what);
                    break;
            }
            TraceLog.exitLog();
        }
    };

    /**
     *  Member variable to run play status handler runnable
     */
    private Runnable mPlayStatusRunnable = new Runnable() {
        @Override
        public void run() {
            TraceLog.entryLog();
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_RUNNABLE_SEEK_STATE, mSeekState);
            if (mSeekState) {
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_PLAY_STATUS_RUNNABLE);
                TraceLog.log(Log.INFO, TAG, "Seek runnable getPlayback Position : "
                        + Objects.requireNonNull(
                        mMediaController.getPlaybackState()).getPosition());
                Bundle extras = new Bundle();
                sendCustomAction(Constants.A2dpActionCommands.CUSTOM_ACTION_GET_PLAY_STATUS_NATIVE, extras);
                mTimerHandler.removeCallbacksAndMessages(null);
                mTimerHandler.postDelayed(this, Constants.CONVERT_TO_SECOND);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable to run browse handler runnable
     */
    private Runnable mBrowseRunnable = new Runnable() {

        /**
         * @brief starting the thread causes this run method to be called in that separately
         *        executing thread.
         */
        @Override
        public void run() {
            synchronized (this) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "messaging to HMI");
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_BROWSE_RUNNABLE_MESSAGING_TO_HMI);
                List<BrowseItem> browseItemList = new ArrayList<>();
                if (mReceivedParentId != null && mSubscribedParentId != null) {
                    if (mSubscribedParentId.equalsIgnoreCase(mReceivedParentId) && !mExitBrowse) {
                        if (mBtBrowseList != null && mBrowseListSize <= Constants.DEFAULT_INT_VALUE_ZERO
                                && mBtBrowseList.size() <= Constants.DEFAULT_INT_VALUE_ZERO) {
                            checkAndNotifyBrowseItem(browseItemList);
                        } else if (mBtBrowseList != null && mBtBrowseList.size() > mBrowseListSize) {
                            int startIndex = mBrowseListSize;
                            int endIndex = mBtBrowseList.size();
                            int totalItemsNotified = mBtBrowseList.size() - mBrowseListSize;
                            TraceLog.log(Log.INFO, TAG, "startIndex-->" + startIndex + "endIndex-->"
                                    + endIndex + "mBrowseListSize--->" + mBrowseListSize
                                    + "totalItemsNotified-->" + totalItemsNotified
                                    + "mBtBrowseList.size()" + mBtBrowseList.size());
                            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_BROWSE_RUNNABLE_BT_PARCELABLE_LIST_SIZE,
                                    "ASYNC---> startIndex-->" + startIndex + "ASYNC---> endIndex-->"
                                            + endIndex + "ASYNC---> mBrowseListSize--->" + mBrowseListSize
                                            + "ASYNC---> totalItemsNotified-->" + totalItemsNotified
                                            + "Async --->mBtBrowseList.size()" + mBtBrowseList.size());
                            if (totalItemsNotified > mMaxBrowseItemsLimit) {
                                TraceLog.log(Log.INFO, TAG, "lomit checking started--->>");
                                endIndex = mBrowseListSize + mMaxBrowseItemsLimit;
                                mHandler.postDelayed(mBrowseRunnable, MEDIA_BROWSE_CALLBACK_DELAY_MILLIS);
                            }
                            mBrowseListSize = endIndex;
                            List<MediaItem> subBrowseList = mBtBrowseList.subList(
                                    startIndex, endIndex);
                            for (MediaItem mediaItem : subBrowseList) {
                                if ((mIsSearch || mIsNowPlaying)
                                        || (mediaItem.getMediaId() != null && !mediaItem.getMediaId()
                                        .startsWith(Constants.SEARCH_PREFIX) && !mediaItem.getMediaId()
                                        .startsWith(Constants.NOW_PLAYING_PREFIX))) {
                                    int itemType = setItemType(mediaItem);
                                    browseItemList.add(new BrowseItem(mediaItem.getMediaId(), String
                                            .valueOf(mediaItem.getDescription().getTitle()), itemType));
                                } else {
                                    TraceLog.log(Log.WARN, TAG, "media id async:" + mediaItem.getMediaId());
                                    mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_BROWSE_RUNNABLE_MEDIA_ID_ASYNC,
                                            mBtBrowseList.size());
                                }
                            }
                            checkAndNotifyBrowseItem(browseItemList);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "mBrowseRunnable mBrowseListSize: " + mBtBrowseList.size());
                        }
                    } else {
                        TraceLog.log(Log.WARN, TAG, "mBrowseBaseCategoryId async: "
                                + mSubscribedParentId + "mReceivedParentId async: " + mReceivedParentId);
                        mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_BROWSE_RUNNABLE_BROWSE_BASE_CAT_ID_ASYNC,
                                mSubscribedParentId);
                        mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_BROWSE_RUNNABLE_RECEIVED_PARENT_ID_ASYNC,
                                mReceivedParentId);

                    }
                }
                TraceLog.exitLog();
            }
        }
    };


    /**
     * Member variable to run browse timeout handler runnable
     */
    private Runnable mBrowseTimeoutRunnable = new Runnable() {

        /**
         * @brief starting the thread causes this run method to be called in that separately
         *        executing thread.
         */
        @Override
        public void run() {
            synchronized (this) {
                TraceLog.log(Log.INFO, TAG, "browsecallback timeout");
                mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_BROWSE_TIMEOUT);
                if (mBtServiceNotification != null) {
                    notifyNoBrowseitemsFound(false);
                }
            }
        }
    };

    /**
     * Member variable to run category browse noitem handler runnable
     */
    private Runnable mBrowseNoItemRunnable = new Runnable() {

        /**
         * @brief starting the thread causes this run method to be called in that separately
         *        executing thread.
         */
        @Override
        public void run() {
            synchronized (this) {
                TraceLog.log(Log.INFO, TAG, "browsecallback noitem");
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_BROWSE_NOITEM);
                if (mBtServiceNotification != null && !mExitBrowse && !mIsNowPlaying) {
                    mBtServiceNotification.notifyCategoryListItems(new BrowseList(Constants.BrowseListType
                            .BROWSE_ORDER_SORTED, mCategoryType, new ArrayList<BrowseItem>()));
                }
            }
        }
    };

    /**
     * Member variable to run browse list received timeout handler runnable
     */
    private Runnable mBrowseListReceivedRunnable = new Runnable() {

        /**
         * @brief starting the thread causes this run method to be called in that separately
         *        executing thread.
         */
        @Override
        public void run() {
            synchronized (this) {
                if (mReceivedParentId != null && mSubscribedParentId != null
                        && mSubscribedParentId.equals(mReceivedParentId)) {
                    TraceLog.log(Log.INFO, TAG, "browse resubscribe runnable");
                    mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_BROWSE_RESUBSCRIBE_RUNNABLE);
                    mIsBrowseCallbackFinished = true;
                }
            }
        }
    };


    /**
     * @brief Default constructor.
     */
    private BtServiceManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }



    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static BtServiceManager getBtServiceManager() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return BT_SERVICE_MANAGER;
    }

    /**
     * @brief Method for initialization.
     * @param context : Application context.
     */
    public void init(Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "init");
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_INIT);
        mContext = context;
        mHandler = new Handler();
        mBrowseTimeoutHandler = new Handler();
        mTimerHandler = new Handler();
        mBrowseListReceivedHandler = new Handler();
        mBrowseNoItemHandler = new Handler();
        bindService(context);
        mBtBrowseLanguageSupport = BtBrowseLanguageSupport.getBtBrowseLanguageSupport();
        mBtBrowseLanguageSupport.init(context);
        mBtServiceNotification = new BtServiceNotification();
        mBtServiceListener = BtServiceListener.getBtServiceListener();
        mBtServiceListener.init(mBtServiceNotification);
        initBtServiceCallBacks();
        mBtAdapter = BluetoothAdapter.getDefaultAdapter();
        mBtAdapter.getProfileProxy(context, mServiceListener, Constants.AVRCP_CONTROLLER);
        TraceLog.exitLog();
    }

    /**
     * @brief Method which is used to init BtService callbacks on App restart/Resume
     */
    public void initBtServiceCallBacks() {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_INIT_BTSERVICE);
        if (mDeviceManagerService == null) {
            bindService(mContext);
        }
        mMediaControlsHandler.sendEmptyMessage(CONNECT_MEDIA_BROWSER);
        mBtServiceListener.registerForBroadcastEvents(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to bind media service
     * @param context : context
     */
    public void bindService(Context context) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_BIND_SERVICE);
        //Intent is created and then bind to the Media service.
        Intent intentMedia = new Intent(DEVICE_SERVICE_PACKAGE);
        intentMedia.setClassName(DEVICE_SERVICE_PACKAGE, DEVICE_SERVICE_CLASS);
        context.bindService(intentMedia, mDeviceManagerConnection, Context.BIND_AUTO_CREATE);
        TraceLog.exitLog();
    }

    /**
     * @brief Register the client objects to notify BT  related events from player
     * @param btServiceListener : HMI AIDL object
     */
    public void registerAsyncConnection(IBtServiceListener btServiceListener) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_REGISTER_ASYNC_CONNECTION);
        mBtServiceCallback.register(btServiceListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Unregister the registered client objects to notify BT related events from player
     * @param btServiceListener : HMI AIDL object
     */
    public void unRegisterAsyncConnection(IBtServiceListener btServiceListener) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_UN_REGISTER_ASYNC_CONNECTION);
        if (btServiceListener != null) {
            mBtServiceCallback.unregister(btServiceListener);
        } else {
            mBtServiceCallback.kill();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to  be called on begin broadcast
     * @return int : Registered broad cast count
     */
    protected int beginBroadcast() {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_BEGIN_BROADCAST, mBroadCastConnection);
        if (!mBroadCastConnection) {
            mBroadCastConnection = true;
            mBroadCastCount = mBtServiceCallback.beginBroadcast();
        }
        TraceLog.exitLog();
        return mBroadCastCount;
    }

    /**
     * @brief Function to  be called on finish broadcast.
     */
    protected void finishBroadcast() {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FINISH_BROADCAST, mBroadCastConnection);
        if (mBroadCastConnection) {
            mBtServiceCallback.finishBroadcast();
            mBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function returns Media Service callback list
     * @return RemoteCallbackList : callback list of AIDL subscribers
     */
    protected RemoteCallbackList<IBtServiceListener> getCallbackList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceCallback;
    }

    /**
     * @brief Method used to control the connected BTSA device.
     */
    private void connectMediaBrowser() {
        TraceLog.entryLog();
        if ((mContext != null) && (mMediaBrowserConnectionCallback != null)) {
            if (mMediaBrowser == null) {
                mMediaBrowser = new MediaBrowserCompat(mContext, new ComponentName(BLUETOOTH_PACKAGE_NAME,
                        BLUETOOTH_AVRCP_BRW_SERVICE_CLASS_NAME), mMediaBrowserConnectionCallback,
                        null);
            }
            if (mMediaBrowser.isConnected()) {
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_MEDIA_BROWSER_ALREADY_CONNECTED);
                mMediaBrowser.disconnect();
            }
            try {
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_MEDIA_BROWSER_CONNECT);
                mMediaBrowser.connect();
            } catch (IllegalStateException e) {
                TraceLog.log(Log.WARN, Constants.TAG, "connectMediaBrowser exception:" + e);
                mLogUtility.warn(BtServiceLogIds
                        .BT_SRV_MGR_CONNECT_MEDIA_BROWSER_ILLEGAL_STATE_EXCEPN, e.getMessage());
            }
        } else {
            TraceLog.log(Log.WARN, Constants.TAG, "required objects are null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager connectMediaBrowser context or mMediaBrowserConnectionCallback");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get category list size.
     * @param browseContext : Browse context
     * @returns int : Number of songs.
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_CAT_LIST_SIZE);
        mIsSearch = false;
        mIsNowPlaying = false;
        TraceLog.exitLog();
        return Constants.DEFAULT_INT_VALUE_ZERO;
    }

    /**
     * @brief Function to get category list item
     * @param browseFilter : Filter for browse list
     */
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_CAT_LIST_ITMS);
        setBrowseDefaultFlags();
        mIsBrowseCallbackFinished = false;
        if (mIsSearch) {
            unSubscribeLastItem();
            mDefaultBrowse = true;
            mBrowseCurrentDepth = Constants.DEFAULT_INT_VALUE_ZERO;
            search();
            return;
        }
        mBrowseListSize = Constants.DEFAULT_INT_VALUE_ZERO;
        if (browseFilter != null) {
            BrowseContext browseContext = browseFilter.getBrowseContext();
            if (browseContext != null) {
                mCategoryType = browseContext.getCategoryType();
                String itemId = browseContext.getItemId();
                int selectedItemPosition = browseContext.getMediaItemPosition();
                int browseingType = browseContext.getBrowsingType();
                TraceLog.log(Log.INFO, TAG, "getCat:BrowsingType :"
                        + browseingType + "getCat:ItemPosition" + selectedItemPosition
                        + "getcat:resub" + mIsResubscribeList + "getCat:itemId: " + itemId
                        + "getCat:backid" + mBackStackId.toString());
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_CAT_LIST_ITMS_ITM_ID, "BrowsingType :"
                        + browseingType + "ItemPosition" + selectedItemPosition + "itemId: "
                        + itemId + "resub" + mIsResubscribeList);
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_CAT_LIST_ITMS_BK_ID, mBackStackId.toString());
                if (browseingType == Constants.BrowsingType.FORWARD_BROWSING) {
                    startForwardBrowse(itemId, selectedItemPosition);
                } else if (browseingType == Constants.BrowsingType.BACKWARD_BROWSING) {
                    startBackwardBrowse();
                } else if (browseingType == Constants.BrowsingType.RESUBSCRIBE_BROWSE) {
                    startResubscribeBrowse();
                } else {
                    TraceLog.log(Log.WARN, TAG, "getcatlist:else category items case");
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getCat:BrowsingType : browsefilter is null");
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_CAT_LIST_ITMS_BRW_FLR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get search items size
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : item size
     */
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        mIsSearch = true;
        mIsNowPlaying = false;
        mSearchString = searchString;
        TraceLog.log(Log.INFO, TAG, "searchString" + searchString);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_SEARCH_ITM_SIZE_SEARCH_STRING, searchString);
        TraceLog.exitLog();
        return Constants.DEFAULT_INT_VALUE_ZERO;
    }

    /**
     * @brief Function to get current track list item
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        exitBrowse();
        mIsSearch = false;
        mIsNowPlaying = true;
        mDefaultBrowse = true;
        mExitBrowse = false;
        mIsBrowseCallbackFinished = false;
        mIsResubscribeList = false;
        mBrowseListSize = Constants.DEFAULT_INT_VALUE_ZERO;
        initiateBaseCategoryBrowse();
        TraceLog.exitLog();
    }

    /**
     * @brief function to forcestop Sources.
     */
    public void forceStopService() {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FORCE_STOP);
        stopSeekActions();
        mIsIgnOffSignalReceived = true;
        if ((mMediaController != null && mMediaBrowser != null) && (mMediaBrowser.isConnected())) {
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FORCE_STOP_MEDIA_BROWSE_DISCONNECTED);
            mMediaBrowser.disconnect();
            mMediaController.unregisterCallback(mBtServiceListener);
            mMediaBrowserConnectionReady = false;
        }
        mBtServiceListener.unRegisterBroadCastEvents();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play browse item.
     * @param itemContext : Browse context.
     */
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_PLAY_USING_CONTEXT);
        if (mMediaBrowser != null && mMediaBrowser.isConnected()
                && mSubscribedParentId != null && !mIsNowPlaying && !mIsSearch) {
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_PLY_USNG_CNXT_UNSUB, mSubscribedParentId);
            TraceLog.log(Log.WARN, TAG, " playUsingContext:mMediaBrowser.unsubscribe: "
                    + mSubscribedParentId);
            mMediaBrowser.unsubscribe(mSubscribedParentId);
        } else {
            TraceLog.log(Log.WARN, TAG, "mMediaBrowser or mSubscribedParentId is null");
        }
        mBrowseListReceivedHandler.removeCallbacks(mBrowseListReceivedRunnable);
        playFromMediaId(itemContext.getItemId());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get browse list completion status
     * @return boolean : browse list completion status
     */
    public boolean getBtBrowseListCompletionStatus() {
        TraceLog.entryLog();
        if (!mIsBrowseCallbackFinished && !mIsSearch && !mIsNowPlaying) {
            mReceivedParentId = null;
            mHandler.removeCallbacks(mBrowseRunnable);
        } else if (mIsNowPlaying || mIsSearch) {
            mIsBrowseCallbackFinished = true;
        } else {
            TraceLog.log(Log.WARN, TAG, "else case not handled");
        }
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GT_BT_BRW_LT_COMP_STS, mIsBrowseCallbackFinished);
        TraceLog.log(Log.WARN, TAG, "listCompletionStatus: " + mIsBrowseCallbackFinished);
        TraceLog.exitLog();
        return mIsBrowseCallbackFinished;
    }


    /**
     * @brief Function to handle custom action broadcast result
     * @param intent : Intent containing custom action result
     */
    public void handleActionCustomActionResult(Intent intent) {
        TraceLog.entryLog();
        String cmd = intent.getStringExtra(Constants.A2dpActionCommands.EXTRA_CUSTOM_ACTION);
        int result = intent.getIntExtra(Constants.A2dpActionCommands.EXTRA_CUSTOM_ACTION_RESULT,
                Constants.DEFAULT_INT_VALUE_ZERO);
        TraceLog.log(Log.INFO, TAG,  "handleActionCustomActionResult cmd: " + cmd + ", result: " + result);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_HANDLE_CUSTM_ACT_RESULT_CMD, cmd);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_HANDLE_CUSTM_ACT_RESULT, result);
        if (cmd != null) {
            if (result == RESULT_SUCCESS) {
                if (cmd.equals(Constants.A2dpActionCommands.CUSTOM_ACTION_SEARCH)) {
                    mBrowseTimeoutHandler.removeCallbacks(mBrowseTimeoutRunnable);
                    exitList();
                    unSubscribeLastItem();
                    handleSearchResp(intent);
                }
            } else {
                mBrowseTimeoutHandler.removeCallbacks(mBrowseTimeoutRunnable);
                exitList();
                unSubscribeLastItem();
                notifyNoBrowseitemsFound(false);
                TraceLog.log(Log.INFO, TAG,  "ACTION_CUSTOM_ACTION_RESULT-cmd" + cmd);
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_HANDLE_CUSTM_ACT_RESULT_FAILED_CMD, cmd);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to handle bluetooth connection status
     * @param newState : Bluetooth state
     */
    public void bluetoothStateChanged(int newState) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_BLUETOOTH_STATE_CHANGED, newState);
        if (isBtServiceReady()) {
            if (newState == BluetoothAdapter.STATE_ON) {
                mMediaControlsHandler.sendEmptyMessage(CONNECT_MEDIA_BROWSER);
            } else {
                if (mMediaController != null) {
                    mMediaController.unregisterCallback(mBtServiceListener);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to handle search success response
     * @param intent : Intent containing custom action result
     */
    private void handleSearchResp(Intent intent) {
        TraceLog.entryLog();
        int items = intent.getIntExtra(Constants.A2dpActionCommands.EXTRA_NUM_OF_ITEMS,
                Constants.DEFAULT_INT_VALUE_ZERO);
        TraceLog.log(Log.INFO, TAG, "searchItemsSize" + items);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_HANDLE_SEARCH_RESP_SEARCH_ITMS_SIZE, items);
        if (items == Constants.DEFAULT_INT_VALUE_ZERO) {
            notifyNoBrowseitemsFound(false);
            return;
        }
        if (mIsSearch) {
            initiateBaseCategoryBrowse();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function to play media files from BT
     */
    public void play() {
        TraceLog.entryLog();
        if (mConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
            if (mMediaController != null) {
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_PLAY);
                mMediaController.getTransportControls().play();
            } else {
                TraceLog.log(Log.WARN, TAG, "play mMediaController is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BtServiceManager play mMediaController");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "Disconnected");
            mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_PL_DISCONNECTED,
                    "DeviceId: " + mDeviceId + "ActiveDeviceId: " + mActiveDeviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to pause currently playing media
     */
    public void pause() {
        TraceLog.entryLog();
        if (mTimerHandler != null) {
            mTimerHandler.removeCallbacksAndMessages(null);
        }
        if (mConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
            if (mMediaController != null) {
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_PAUSE);
                mMediaController.getTransportControls().pause();
            } else {
                TraceLog.log(Log.WARN, TAG, "pause mMediaController is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BtServiceManager pause mMediaController");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "Disconnected");
            mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_PAUSE_DISCONNECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to skip media
     * @param skipDirection : Direction to skip
     */
    public void skip(int skipDirection) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_SKIP_DIRECTION, skipDirection);
        mTimerHandler.removeCallbacks(mPlayStatusRunnable);
        if (skipDirection == Constants.SkipDirection.NEXT) {
            if (mMediaController != null) {
                mMediaController.getTransportControls().skipToNext();
            } else {
                TraceLog.log(Log.WARN, TAG, "SkipDirection.NEXT mMediaController is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BtServiceManager skip_next mMediaController");
            }
        } else if (skipDirection == Constants.SkipDirection.PREV) {
            if (mMediaController != null) {
                mMediaController.getTransportControls().skipToPrevious();
            } else {
                TraceLog.log(Log.WARN, TAG, "SkipDirection.PREV mMediaController is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BtServiceManager skip_prev mMediaController");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "skip invalid direction");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function that provides seek info
     * @param  seekInfo : the seek info
     */
    public void seek(SeekInfo seekInfo) {
        TraceLog.entryLog();
        if (seekInfo != null && !mIsIgnOffSignalReceived) {
            mSeekInfo = seekInfo;
            int seekStatus = seekInfo.getSeekStatus();
            int seekDirection = seekInfo.getSeekDirection();
            TraceLog.log(Log.INFO, TAG, "BT Seek status" + seekStatus);
            TraceLog.log(Log.INFO, TAG, "BT Seek direction" + seekDirection);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_SEEK_STATUS_AND_SEEK_DIRECTION,
                    new Integer[]{seekStatus, seekDirection});
            if (seekStatus == Constants.SeekStatus.SEEK_START) {
                mSeekState = true;
                TraceLog.log(Log.INFO, TAG, "BT Seek runnable start :" + seekStatus);
                //mTimerHandler.post(mPlayStatusRunnable);
                if (seekDirection == Constants.SeekDirection.FAST_REWIND) {
                    mMediaControlsHandler.sendEmptyMessageDelayed(REWIND_PRESSED, TIMEOUT_IN_MS);
                } else {
                    mMediaControlsHandler.sendEmptyMessageDelayed(FASTFORWARD_PRESSED,
                            TIMEOUT_IN_MS);
                }
            } else {
                mSeekState = false;
                if (seekDirection == Constants.SeekDirection.FAST_REWIND) {
                    mMediaControlsHandler.removeCallbacksAndMessages(REWIND_PRESSED);
                    mMediaControlsHandler.removeMessages(REWIND_PRESSED);
                    rewind(false);
                } else {
                    mMediaControlsHandler.removeCallbacksAndMessages(FASTFORWARD_PRESSED);
                    mMediaControlsHandler.removeMessages(FASTFORWARD_PRESSED);
                    fastForward(false);
                }
                TraceLog.log(Log.INFO, TAG, "BT Seek runnable stop :" + seekStatus);
                mTimerHandler.removeCallbacks(mPlayStatusRunnable);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used create bundle and send to send custom action.
     * @param state : state of the action to be taken.
     * @param pressed : status of key.
     */
    private void sendPassThruCmd(int state, boolean pressed) {
        TraceLog.entryLog();
        Bundle extras = new Bundle();
        extras.putInt(KEY_CMD, state);
        extras.putInt(KEY_STATE, pressed ? KEY_STATE_PRESSED : KEY_STATE_RELEASED);
        sendCustomAction(CUSTOM_ACTION_SEND_PASS_THRU_CMD, extras);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to handle fast forward.
     * @param pressed : Key state of fast forward.
     */
    private void fastForward(boolean pressed) {
        TraceLog.entryLog();
        sendPassThruCmd(PASS_THRU_CMD_ID_FF, pressed);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to handle rewind.
     * @param pressed : Key state of rewind.
     */
    private void rewind(boolean pressed) {
        TraceLog.entryLog();
        sendPassThruCmd(PASS_THRU_CMD_ID_REWIND, pressed);
        TraceLog.exitLog();
    }

    /**
     *  @brief Method to stop seek on ign-off
     */
    public void stopSeekActions() {
        TraceLog.entryLog();
        if (mSeekInfo != null) {
            int seekDirection = mSeekInfo.getSeekDirection();
            int seekStatus = mSeekInfo.getSeekStatus();
            mSeekState = false;
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_SEEK_STOP_ON_IGN_OFF,
                    new Integer[]{seekStatus, seekDirection});
            TraceLog.log(Log.INFO, TAG, "stopSeekActions: "
                    + "seekStatus: " + seekStatus
                    + "seekDirection: " + seekDirection);
            if (seekStatus == Constants.SeekStatus.SEEK_START) {
                mSeekInfo.setSeekStatus(Constants.SeekStatus.SEEK_STOP);
                if (seekDirection == Constants.SeekDirection.FAST_FORWARD) {
                    mMediaControlsHandler.removeCallbacksAndMessages(FASTFORWARD_PRESSED);
                    fastForward(false);
                } else {
                    mMediaControlsHandler.removeCallbacksAndMessages(REWIND_PRESSED);
                    rewind(false);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "stopSeekActions mSeekInfo is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mSeekInfo is null on ign-off");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to send custom action to media browser.
     * @param action : Action to be taken.
     * @param extras : Bundle extras.
     */
    private void sendCustomAction(String action, Bundle extras) {
        TraceLog.entryLog();
        if (mMediaController != null) {
            mMediaController.getTransportControls().sendCustomAction(action, extras);
        } else {
            TraceLog.log(Log.WARN, TAG, "sendCustomAction mMediaController is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager sendCustomAction mMediaController");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset track speed on Track change.
     */
    public void reSetTrackSpeed() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "reSet Track speed");
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_RESET_TRK_SPEED);
        if (mSeekInfo != null) {
            if (mSeekInfo.getSeekStatus() == Constants.SeekStatus.SEEK_START) {
                SeekInfo seekInfo = new SeekInfo(Constants.SeekStatus.SEEK_STOP,
                        mSeekInfo.getSeekDirection());
                seek(seekInfo);
                play();
            } else {
                TraceLog.log(Log.WARN, TAG, "seek stop");
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_RESET_TRACK_SPEED_ALREADY_IN_SEEK_STOP);
            }

        } else {
            TraceLog.log(Log.WARN, TAG, "mSeekinfo null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager reSetTrackSpeed mSeekInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set shuffle status
     * @param shuffleStatus : Shuffle status
     */
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setShuffleStatus " + shuffleStatus);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_SET_SHUFFLE_STATUS, shuffleStatus);
        if (mMediaController != null) {
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_SET_SHUFFLE_STATUS_CALLED);
            mMediaController.getTransportControls().setShuffleMode(shuffleStatus);
        } else {
            TraceLog.log(Log.WARN, TAG, "setShuffleStatus  avrcp null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager setShuffleStatus mMediaController");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get repeat status
     * @return int : Repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        int repeatStatus = Constants.RepeatStatus.NOT_SUPPORTED;
        if (mMediaController != null) {
            repeatStatus = mMediaController.getRepeatMode();
        } else {
            TraceLog.log(Log.WARN, TAG, "getRepeatStatus  avrcp or  a2dp null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager getRepeatStatus mMediaController or mA2dpDevice");
        }
        TraceLog.log(Log.WARN, TAG, "getRepeatStatus:" + repeatStatus);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_REPEAT_STATUS, repeatStatus);
        TraceLog.exitLog();
        return repeatStatus;
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setRepeatStatus " + repeatStatus);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_SET_REPEAT_STATUS, repeatStatus);
        if (mMediaController != null) {
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_SET_REPEAT_STATUS_CALLED);
            mMediaController.getTransportControls().setRepeatMode(repeatStatus);
        } else {
            TraceLog.log(Log.WARN, TAG, "setRepeatStatus  Avrcp null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager mMediaController mAvrcpController");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get shuffle status
     * @return int : shuffle status
     */
    public int getShuffleStatus() {
        TraceLog.entryLog();
        int shuffleStatus = Constants.ShuffleStatus.NOT_SUPPORTED;
        if (mMediaController != null) {
            shuffleStatus = mMediaController.getShuffleMode();
            if (shuffleStatus == PlaybackStateCompat.SHUFFLE_MODE_GROUP) {
                shuffleStatus = PlaybackStateCompat.SHUFFLE_MODE_ALL;
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "getShuffleStatus  avrcp or  a2dp null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager getShuffleStatus mMediaController or mA2dpDevice");
        }
        TraceLog.log(Log.WARN, TAG, "getShuffleStatus:" + shuffleStatus);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_SHUFFLE_STATUS, shuffleStatus);
        TraceLog.exitLog();
        return shuffleStatus;
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : Required seek time
     */
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        //jumpToPosition API is not implemented for BT.
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current playing track info.
     * @return BtTrackInfo : current playing track info
     */
    public TrackInfo getCurrentTrackData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceListener.getCurrentTrackData();
    }

    /**
     * @brief API to get Bt device status.
     * @return BtDeviceStatus : BT device status.
     */
    public BtDeviceStatus getBtDeviceStatus() {
        TraceLog.entryLog();
        //getBtDeviceStatus API is not implemented for BT.
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Method to set the A2DP device when connection status changed.
     * @param connection : Bluetooth connection status.
     * @param device : Bluetooth device object.
     * @param deviceId : Bluetooth device id.
     */
    public void setConnectionStatus(int connection, BluetoothDevice device, String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setConnectionStatus: connection" + connection
                + "\tdevice id : " + device);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_SET_CONNECTN_STATUS_CONNECTN, connection);
        if (connection == Constants.ConnectionStatus.DISCONNECTED) {
            mBtServiceListener.resetValues();
            setActiveDeviceId(null);
        }
        mDeviceId = deviceId;
        mConnectionStatus = connection;
        mA2dpDevice = device;
        TraceLog.exitLog();
    }

    /**
     * @brief API to get current play status
     * @return boolean : current play status
     */
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceListener.getPlayStatus();
    }

    /**
     * @brief Method returns the current playback stop status.
     * @return boolean : playback stop status.
     */
    public boolean getPlaybackStopStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceListener.getPlaybackStopStatus();
    }

    /**
     * @brief Function to get device connection status
     * @return int : Current connection status of this device
     * @exception RemoteException : Handles remote exception.
     */
    public int getConnectionStatus() throws RemoteException {
        TraceLog.entryLog();
        if (mDeviceManagerService != null) {
            List<DeviceData> avrcpList = mDeviceManagerService
                    .getConnectedDeviceList(PROFILE_AVRCP);
            List<DeviceData> a2dpList = mDeviceManagerService
                    .getConnectedDeviceList(PROFILE_A2DP);
            if (avrcpList != null && a2dpList != null
                    && !avrcpList.isEmpty() && !a2dpList.isEmpty()) {
                mConnectionStatus = Constants.ConnectionStatus.CONNECTED;
            } else {
                mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;
                TraceLog.log(Log.WARN, TAG, "BTservice getconnection status: dev manager list empty ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BtServiceManager getConnectionStatus deviceDataList null or empty");
            }
        }
        TraceLog.log(Log.INFO, TAG, "BTservice getconnection status: " + mConnectionStatus);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_CONNECTN_STATUS, mConnectionStatus);
        TraceLog.exitLog();
        return mConnectionStatus;
    }

    /**
     * @brief Function to get current conncection state
     * @return int : Current connection status of this device
     */

    public int  getCurrentConnectState() {
        TraceLog.log(Log.INFO, TAG, "BTservice getCurrentConnection status: " + mConnectionStatus);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_CURRENT_CONNECTN_STATUS, mConnectionStatus);
        return mConnectionStatus;
    }

    /**
     * @brief Function to get album art path
     * @return String : Album art path
     */
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        //getCurrentAlbumArt API is not implemented for BT.
        TraceLog.log(Log.INFO, TAG, "BtServiceManager getCurrentAlbumArt not implemented");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Function to get current indexing status
     * @return IndexingStatus : Indexing status
     */
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        MediaIndexingStatus mediaIndexingStatus = new MediaIndexingStatus(getBrowseSupportedStatus(), 0);
        TraceLog.exitLog();
        return mediaIndexingStatus;
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mBtServiceListener.getErrorStatus();
    }

    /**
     * @brief This method will invoked when the service is being stopped or killed.
     */
    public void onDestroy() {
        TraceLog.entryLog();
        if (mMediaController != null && mMediaBrowser != null) {
            mMediaBrowser.disconnect();
            mMediaController.unregisterCallback(mBtServiceListener);
            mConnectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        }
        mBtServiceListener.unRegisterBroadCastEvents();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get emergency call status using Device Manager Service.
     * @return int : emergency call status.
     */
    public int getEmergencyCallStatus() {
        TraceLog.entryLog();
        int eCallStatus = DeviceConstants.EPhoneCallStatus.TERMINATED;
        try {
            if (mDeviceManagerService != null) {
                eCallStatus = mDeviceManagerService.getECallStatus();
            } else {
                TraceLog.log(Log.INFO, TAG, "mDeviceManagerService is null ");
                mLogUtility.info(BtServiceLogIds
                        .BT_SRV_MGR_GET_ECALL_DEVICE_MANAGER_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("getECallStatus:Device Manager Service - "
                    + "getECallStatus remoteException", remoteException);
            mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_GET_ECALL_EXCEPTION,
                    remoteException.getMessage());
        }
        mLogUtility.info(BtServiceLogIds
                .BT_SRV_MGR_GET_ECALL_STATUS, eCallStatus);
        TraceLog.log(Log.INFO, TAG, "getECallStatus " + eCallStatus);
        TraceLog.exitLog();
        return eCallStatus;
    }

    /**
     * @brief Method to show function not available popup during emergency call.
     * @param moduleType : moduleType
     */
    public void showEmergencyCallActivePopup(int moduleType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "showEmergencyCallActivePopup" + moduleType);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_HLR_SHW_EMERGENCY_CALL_STATUS, moduleType);
        try {
            if (mDeviceManagerService != null && moduleType == Constants.ECallModuleType.MEDIA) {
                mDeviceManagerService.showFunctionNotAvailablePopup(moduleType);
            } else {
                TraceLog.log(Log.INFO, TAG, "mDeviceManagerService is null");
                mLogUtility.info(BtServiceLogIds
                        .BT_SRV_MGR_GET_POPUP_DEVICE_MANAGER_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Device Manager Service - "
                    + "Show Not Available Popup remoteException", remoteException);
            mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_SHOW_NA_POPUP_EXCEPTION,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
    }



    /**
     * @brief Function to process browse list based on available category status
     * @param parentId     : Id of the browse category
     * @param btBrowseList : List of items in the browse category
     */
    public void processBrowseList(@NonNull String parentId, @NonNull List<MediaItem> btBrowseList) {
        TraceLog.entryLog();
        mReceivedParentId = parentId;
        TraceLog.log(Log.INFO, TAG, "MediaBrowser.Subscribe children mSubscribedParentId " + mSubscribedParentId);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_PROCESS_BRW_LIST_SUBSCRBD_PARENT_ID, mSubscribedParentId);
        TraceLog.log(Log.INFO, TAG, "MediaBrowser.Subscribe children mReceivedParentId " + mReceivedParentId);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_PROCESS_BRW_LIST_RECEIVED_PARENT_ID, mReceivedParentId);
        TraceLog.log(Log.INFO, TAG, "MediaBrowser.Subscribe children_SIZE " + btBrowseList.size());
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_PRC_BRW_LIST_CHILDREN_SIZE, btBrowseList.size());
        TraceLog.log(Log.INFO, TAG, "MediaBrowser.Subscribe mCategoryFound " + mCategoryFound);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_PRC_BRW_LIST_CATEGORY_FOUND, mCategoryFound);
        if (mSubscribedParentId != null && mReceivedParentId != null && mSubscribedParentId.equals(mReceivedParentId)) {
            if (mIsSearch || mIsNowPlaying) {
                fetchCategoryItems(btBrowseList);
            } else if (mDefaultBrowse) {
                fetchAvailableBaseFolder(mReceivedParentId, btBrowseList);
            } else {
                fetchCategoryItems(btBrowseList);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to fetch available base category present in the bt device
     * @param btBrowseList : list of browse item
     */
    private void fetchAvailableBaseCategory(@NonNull List<MediaItem> btBrowseList) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FETCH_AVL_BASE_CATEGORY);
        MediaItem browseItem = checkItemFound(btBrowseList, Constants.BtBrowseLevel.BROWSE_BT_CATEGORY);
        if (mCategoryFound) {
            storeBackwardBrowseId(browseItem.getMediaId());
            subscribeBaseCategory(browseItem);
        } else {
            browseItem = checkItemFound(btBrowseList, Constants.BtBrowseLevel.BROWSE_APP);
            if (mBrowseCurrentDepth < Constants.MAX_BT_BROWSE_DEPTH && browseItem.isBrowsable()) {
                mBrowseCurrentDepth++;
                storeBackwardBrowseId(browseItem.getMediaId());
                subscribeBaseCategory(browseItem);
            } else {
                notifyNoBrowseitemsFound(true);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check if the browse item is found
     * @param btBrowseList : list of browse item
     */
    private MediaBrowserCompat.MediaItem checkItemFound(@NonNull List<MediaItem> btBrowseList, int status) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_CHK_ITM_FOUND, status);
        MediaItem browseItem = btBrowseList.get(Constants.DEFAULT_INT_VALUE_ZERO);
        for (MediaItem mediaItem : btBrowseList) {
            if (mediaItem.isBrowsable()) {
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_CHK_ITM_FOUND_BROWSABLE);
                String itemName = String.valueOf(mediaItem.getDescription().getTitle());
                if (itemName != null && mSelectedCategoryName != null) {
                    switch (status) {
                        case Constants.BtBrowseLevel.BROWSE_BT_CATEGORY:
                            if (mBtBrowseLanguageSupport.searchSelectedCategory(mSelectedCategoryName, itemName)) {
                                mCategoryFound = true;
                                browseItem = mediaItem;
                                break;
                            }
                            break;
                        case Constants.BtBrowseLevel.BROWSE_APP:
                            if (mBtBrowseLanguageSupport.searchDefaultBtApp(itemName)) {
                                browseItem = mediaItem;
                            }
                            break;
                        default:
                            TraceLog.log(Log.INFO, TAG, "default not handled");
                            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_CHECK_ITM_FOUND_DEFAULT_STATUS);
                            break;
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "itemName or mSelectedCategoryName is null");
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "BtServiceManager checkItemFound itemName or mSelectedCategoryName");
                }
            }
        }
        TraceLog.exitLog();
        return browseItem;
    }

    /**
     * @brief Function to fetch available base folder present in the bt device
     * @param receivedParentId : Parent id of the browse folder
     * @param btBrowseList : list of browse item
     */
    private void fetchAvailableBaseFolder(@NonNull String receivedParentId,
                                          @NonNull List<MediaItem> btBrowseList) {
        TraceLog.entryLog();
        mBrowseInitialList = new ArrayList<>(btBrowseList);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FETCH_AVAIL_BASE_FOLDER);
        if (btBrowseList.size() > Constants.DEFAULT_INT_VALUE_THREE) {
            if (!mIsSearch || !mIsNowPlaying) {
                mDefaultBrowse = false;
                storeBackwardBrowseId(mSubscribedParentId);
                fetchCategoryItems(btBrowseList);
            }
        } else if (btBrowseList.size() > Constants.DEFAULT_INT_VALUE_ONE) {
            int nonPrefixMediaItemCount = Constants.DEFAULT_INT_VALUE_ZERO;
            MediaItem subscribeBrowseItem = null;
            for (int startIndex = Constants.DEFAULT_INT_VALUE_ZERO; startIndex < btBrowseList.size(); startIndex++) {
                MediaItem browseItem = btBrowseList.get(startIndex);
                String browseMediaId = browseItem.getMediaId();
                if (!mIsSearch && !mIsNowPlaying && browseMediaId != null
                        && !browseMediaId.startsWith(Constants.SEARCH_PREFIX)
                        && !browseMediaId.startsWith(Constants.NOW_PLAYING_PREFIX)) {
                    subscribeBrowseItem = browseItem;
                    nonPrefixMediaItemCount++;
                } else {
                    TraceLog.log(Log.INFO, TAG, "fetchAvailableBaseFolder invalid browseMediaId");
                }
            }
            if (!mIsSearch && !mIsNowPlaying && nonPrefixMediaItemCount > Constants.DEFAULT_INT_VALUE_ONE) {
                mDefaultBrowse = false;
                storeBackwardBrowseId(mSubscribedParentId);
                fetchCategoryItems(btBrowseList);
            } else {
                if (!mIsSearch && !mIsNowPlaying && subscribeBrowseItem != null) {
                    mDefaultBrowse = false;
                    if (!calculateBrowseDepthReached()) {
                        storeBackwardBrowseId(subscribeBrowseItem.getMediaId());
                        subscribeBaseCategory(subscribeBrowseItem);
                    }
                    TraceLog.log(Log.INFO, TAG, "subscribeBrowseItem" + subscribeBrowseItem);
                    mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FETCH_AVAIL_SRC_SUBSCRIBE_BROWSE_ITM,
                            subscribeBrowseItem.getMediaId());
                } else {
                    TraceLog.log(Log.INFO, TAG, "BtServiceManager subscribeBrowseItem is null");
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "BtServiceManager subscribeBrowseItem");
                }
            }
        } else if (!btBrowseList.isEmpty()) {
            MediaItem browseItem = btBrowseList.get(Constants.DEFAULT_INT_VALUE_ZERO);
            if (!calculateBrowseDepthReached()) {
                if (!receivedParentId.equals(mRootParentId)) {
                    mDefaultBrowse = false;
                    storeBackwardBrowseId(browseItem.getMediaId());
                    subscribeBaseCategory(browseItem);
                } else {
                    subscribeBaseCategory(browseItem);
                }
            }
        } else {
            notifyNoBrowseitemsFound(true);
        }
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FETCH_AVAIL_BASE_FOLDER_DEFAULT_BROWSE, mDefaultBrowse);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to fetch category items in the bt device
     * @param btBrowseList : List of browse items
     */
    private void fetchCategoryItems(@NonNull List<MediaItem> btBrowseList) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FETCH_CAT_ITMS);
        if (!mExitBrowse) {
            if (mCategoryBrowse && !mCategoryFound && !mIsSearch && !mIsNowPlaying && mSelectedCategoryName != null) {
                mBrowseInitialList = new ArrayList<>(btBrowseList);
                setBrowseBaseFolder(btBrowseList);
                return;
            }
            mBtBrowseList =  new CopyOnWriteArrayList<>(btBrowseList);
            TraceLog.log(Log.INFO, TAG, "item details:" + mBtBrowseList.toString());
            TraceLog.log(Log.INFO, TAG, "item mBtBrowseList.size():" + mBtBrowseList.size());
            TraceLog.log(Log.INFO, TAG, "item mBrowseListSize:" + mBrowseListSize);
            TraceLog.log(Log.INFO, TAG, "mSelectedItemPosition:" + mSelectedItemPosition);
            TraceLog.log(Log.INFO, TAG, "fetchcat:mIsResubscribeList:" + mIsResubscribeList);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FETCH_CAT_ITMS_ITEM_DETAILS, mBtBrowseList.toString());
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FETCH_CAT_ITMS_BROSWE_LIST_SIZE, mBtBrowseList.size());
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FETCH_CAT_ITMS_RESUB_LST, mIsResubscribeList);
            if (mBtBrowseList.size() <= Constants.DEFAULT_INT_VALUE_ZERO
                    || mBtBrowseList.size() > mBrowseListSize) {
                if (mIsResubscribeList) {
                    handleResubscribeList();
                } else {
                    TraceLog.log(Log.INFO, TAG, "notresubscribe");
                    handleBrowseList(btBrowseList);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "user browse request changed");
            mLogUtility.warn(BtServiceLogIds.BT_SRV_MGR_FETCH_CAT_ITMS_USER_BRW_REQ_CHNGD);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Function to handle resubscribe list
     */
    private void handleResubscribeList() {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_HNL_RESUB_LST);
        if (mBtBrowseList.size() <= Constants.INDEX_ZERO) {
            notifyNoBrowseitemsFound(true);
        } else if (mSelectedItemPosition > Constants.INVALID_VALUE
                && mBtBrowseList.size() >= mSelectedItemPosition) {
            mIsResubscribeList = false;
            MediaItem mediaItem = mBtBrowseList.get(mSelectedItemPosition);
            TraceLog.log(Log.INFO, TAG, "Resubscribeitemfound>> mediaid:" + mediaItem.getMediaId()
                    + "itemName: " + mediaItem.getDescription().getTitle());
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_HNL_RESUB_LST_FND, ""
                    +   "Resubscribeitemfound--->>> mediaid:" + mediaItem.getMediaId()
                    + "mediaitemName: " + mediaItem.getDescription().getTitle());
            mForwardBrowseCount++;
            exitList();
            initiateCategoryItemBrowse(mediaItem.getMediaId(), mSelectedItemPosition);
        } else {
            TraceLog.log(Log.INFO, TAG, "else case not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Function to handle browse list
     * @param btBrowseList : browse list
     */
    private void handleBrowseList(@NonNull List<MediaItem> btBrowseList) {
        TraceLog.entryLog();
        if (btBrowseList.size() > mBrowseCallbackMinRange && !mIsSearch && !mIsNowPlaying) {
            mBrowseListReceivedHandler.removeCallbacks(mBrowseListReceivedRunnable);
            mBrowseListReceivedHandler.postDelayed(mBrowseListReceivedRunnable,
                    MEDIA_BROWSE_ITEMS_RECEIVED_DELAY_MILLIS);
        } else {
            mBrowseListReceivedHandler.removeCallbacks(mBrowseListReceivedRunnable);
            mIsBrowseCallbackFinished = true;
        }
        mHandler.postDelayed(mBrowseRunnable, MEDIA_BROWSE_CALLBACK_DELAY_MILLIS);
        TraceLog.exitLog();
    }


    /**
     * @brief Function to start forward browsing
     * @param itemId : selected browse item id
     * @param selectedItemPosition : selected browse item position
     */
    private void startForwardBrowse(String itemId, int selectedItemPosition) {
        TraceLog.entryLog();
        if (String.valueOf(Constants.BrowseCategory.BROWSE_DEFAULT).equals(itemId)) {
            mSelectedCategoryName = getMappedBaseCagtegoryName(mCategoryType);
            calculateBrowseDepthReached();
            initiateBaseCategoryBrowse();
        } else {
            initiateCategoryItemBrowse(itemId, selectedItemPosition);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Function to start backward browsing
     */
    private void startBackwardBrowse() {
        TraceLog.entryLog();
        if (mIsResubscribeList && mResubscribeParentId != null && mSubscribedParentId != null
                &&  mResubscribeParentId.equals(mSubscribedParentId)) {
            mIsResubscribeList = false;
        } else {
            mBackwardBrowseCount++;
            if (mForwardBrowseCount == Constants.INDEX_ZERO
                    && mBackwardBrowseCount == Constants.DEFAULT_INT_VALUE_ONE) {
                initiateBackwardBrowse();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Function to start resubscribe browse
     */
    private void startResubscribeBrowse() {
        TraceLog.entryLog();
        if (mBackStackId.size() >= Constants.DEFAULT_INT_VALUE_ONE) {
            mIsResubscribeList = true;
            int current = mBackStackId.size() - Constants.DEFAULT_INT_VALUE_ONE;
            int parent = current - Constants.DEFAULT_INT_VALUE_ONE;
            mResubscribeParentId = mBackStackId.get(parent);
            mBackwardBrowseCount++;
            initiateBackwardBrowse();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function to get the mapped Browse base category Name
     * @param categoryId : Id of base category
     * @return String : Name of the category
     */
    private String getMappedBaseCagtegoryName(int categoryId) {
        TraceLog.entryLog();
        String categoryName = mRootParentId;
        mDefaultBrowse = true;
        mCategoryBrowse = true;
        switch (categoryId) {
            case Constants.BrowseCategory.BROWSE_ARTIST:
                categoryName = Constants.BrowseCategoryName.BROWSE_ARTIST;
                break;
            case Constants.BrowseCategory.BROWSE_ALBUM:
                categoryName = Constants.BrowseCategoryName.BROWSE_ALBUM;
                break;
            case Constants.BrowseCategory.BROWSE_GENRE:
                categoryName = Constants.BrowseCategoryName.BROWSE_GENRE;
                break;
            case Constants.BrowseCategory.BROWSE_PLAYLIST:
                categoryName = Constants.BrowseCategoryName.BROWSE_PLAYLIST;
                break;
            case Constants.BrowseCategory.BROWSE_SONGS:
                categoryName = Constants.BrowseCategoryName.BROWSE_SONGS;
                break;
            case Constants.BrowseCategory.BROWSE_BTA_FOLDER:
                mCategoryBrowse = false;
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "default not handled");
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_MAPPED_BASE_CAT_NAME_DEFAULT_CASE);
                break;
        }
        TraceLog.log(Log.INFO, TAG, "mapped Category name" + categoryName);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_MAPPED_BASE_CAT_NAME_MAPPED_CAT_NAME, categoryName);
        TraceLog.exitLog();
        return categoryName;
    }

    /**
     * @brief Function to subscribe the base category
     * @param mediaItem : Browse item
     */
    private void subscribeBaseCategory(MediaItem mediaItem) {
        TraceLog.entryLog();
        if (!mExitBrowse && mMediaBrowser != null && mMediaBrowser.isConnected() && mediaItem != null
                && mediaItem.getMediaId() != null && mediaItem.isBrowsable()
                && mSubscribedParentId != null) {
            String mediaId = mediaItem.getMediaId();
            TraceLog.log(Log.INFO, TAG, "subscribeBaseCateg: mediaId" + mediaId);
            mMediaBrowser.unsubscribe(mSubscribedParentId);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_UN_SUBSCRB_BASE_PARENT_ID, mSubscribedParentId);
            TraceLog.log(Log.INFO, TAG, "subscribeBaseCateg: UnSubscribedParentId" + mSubscribedParentId);
            mSubscribedParentId = mediaId;
            mMediaBrowser.unsubscribe(mediaId);
            TraceLog.log(Log.INFO, TAG, "subscribeBaseCategory: mSubscribedParentId" + mSubscribedParentId);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_SUBSCRB_BASE_PARENT_ID, "mSubscribedParentId"
                    + mSubscribedParentId + "mediaId" + mediaId);
            mBrowseTimeoutHandler.removeCallbacks(mBrowseTimeoutRunnable);
            storeSelectedBaseItemPosition(mediaItem);
            mMediaBrowser.subscribe(mediaId, mSubscriptionBrowseCallback);
            mBrowseTimeoutHandler.postDelayed(mBrowseTimeoutRunnable, MEDIA_BROWSE_CALLBACK_TIMEOUT_MILLIS);
        } else if (mediaItem != null && !mediaItem.isBrowsable()) {
            notifyNoBrowseitemsFound(true);
        } else {
            TraceLog.log(Log.WARN, TAG, "mMediaBrowse or mediaItem is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager subscribeBaseCategory media browser or mediaItem");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify no browse item found
     * @param isWithDelay : status to represent delay required to execute noitem
     */
    private void notifyNoBrowseitemsFound(boolean isWithDelay) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_NTFY_NO_BRW_ITM_FOUND_TYPE, mIsNowPlaying);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_NTFY_NO_BRW_ITM_FOUND_BROWSE_EXITED, mExitBrowse);
        TraceLog.log(Log.WARN, TAG, "mIsResubscribeList--->" + mIsResubscribeList);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_NTFY_NO_BRW_ITM_FOUND_RESUB, mIsResubscribeList);

        if (!mExitBrowse) {
            if (mIsResubscribeList && !mIsNowPlaying && !mIsSearch) {
                exitBrowse();
                mBtServiceNotification.notifyLoadInitialBrowseScreen();
            } else if (!mIsNowPlaying) {
                exitList();
                unSubscribeLastItem();
                if (isWithDelay) {
                    mBrowseNoItemHandler.removeCallbacks(mBrowseNoItemRunnable);
                    mBrowseNoItemHandler.postDelayed(mBrowseNoItemRunnable, MEDIA_BROWSE_CALLBACK_DELAY_MILLIS);
                } else {
                    mBtServiceNotification.notifyCategoryListItems(new BrowseList(Constants.BrowseListType
                            .BROWSE_ORDER_SORTED, mCategoryType, new ArrayList<BrowseItem>()));
                }
            } else {
                exitList();
                unSubscribeLastItem();
                mBtServiceNotification.notifyCurrentTrackListItems(new BrowseList(Constants.BrowseListType
                        .BROWSE_ORDER_SORTED, mCategoryType, new ArrayList<BrowseItem>()));
            }
        } else {
            unSubscribeLastItem();
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Function to store backward browse id
     */
    private void storeBackwardBrowseId(String mediaId) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_STR_BWD_BRW_ID);
        if (mMediaBrowser != null && mMediaBrowser.isConnected()) {
            if (mediaId != null) {
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_STR_BWD_BRW_ID_MEDIA_ID, mediaId);
                mBackStackId.add(mediaId);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BtServiceManager storeBackwardBrowseId mediaId is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get selected browse item position
     */
    private void getCurrentSelectedBrowseItemPosition() {
        TraceLog.entryLog();
        if (!mSelectedBrowseItemPositionList.isEmpty()) {
            int currentSelectedItemPosition = mSelectedBrowseItemPositionList.size() - Constants.DEFAULT_INT_VALUE_ONE;
            mSelectedItemPosition = mSelectedBrowseItemPositionList.get(currentSelectedItemPosition);
            mSelectedBrowseItemPositionList.remove(currentSelectedItemPosition);
        }
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GT_CRT_SLT_ITM_PSN, "mSelectedItemPosition" + mSelectedItemPosition
                + "mSelectedBrowseItemPositionList" + mSelectedBrowseItemPositionList.toString());
        TraceLog.log(Log.INFO, TAG, "getCurrent:mSelectedItemPosition" + mSelectedItemPosition
                + "getCurrent:mSelectedBrowseItemPositionList" + mSelectedBrowseItemPositionList.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Function to store selected item position
     */
    private void storeSelectedItemPosition(int itemPosition) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_STR_BWD_BRW_ID);
        if (mMediaBrowser != null && mMediaBrowser.isConnected()
                && itemPosition >= Constants.INDEX_ZERO) {
            mSelectedBrowseItemPositionList.add(itemPosition);
        }
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_STR_SLT_ITM_PSN, itemPosition);
        TraceLog.log(Log.INFO, TAG, "storeSelectedItemPositio : n"
                + itemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to store backward browse id
     */
    private void storeSelectedBaseItemPosition(MediaItem mediaItem) {
        TraceLog.entryLog();
        if (mMediaBrowser != null && mMediaBrowser.isConnected()) {
            int selectedItemPosition = mBrowseInitialList.indexOf(mediaItem);
            if (selectedItemPosition >= Constants.INDEX_ZERO) {
                mSelectedBrowseItemPositionList.add(selectedItemPosition);
            }
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_STR_SLT_BSE_ITM_PSN,
                    "storeSelectedBase :storeSelectedBaseItemPosition n"
                    + selectedItemPosition + "storeSelectedBasemBrowseInitialList : "
                    + mBrowseInitialList.toString());
            TraceLog.log(Log.INFO, TAG, "selectedItemPositio :storeSelectedBaseItemPosition n"
                    + selectedItemPosition + "mBrowseInitialList : "
                    + mBrowseInitialList.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to calculate browse depth reached
     */
    private boolean calculateBrowseDepthReached() {
        TraceLog.entryLog();
        boolean isBrowseDepth = false;
        if (mCategoryBrowse && mBrowseCurrentDepth >= Constants.MAX_BT_BROWSE_DEPTH) {
            isBrowseDepth = true;
            notifyNoBrowseitemsFound(true);
        }
        if (mCategoryBrowse && !mCategoryFound) {
            mBrowseCurrentDepth++;
        }
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_CALCULATE_BRW_DPTH_RECHD, isBrowseDepth);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_CALCULATE_BRW_DPTH_RECHD_CRT_DPTH, mBrowseCurrentDepth);
        TraceLog.exitLog();
        return isBrowseDepth;
    }

    /**
     * @brief Function to set browse start folder
     * @param btBrowseList : browse item list
     */
    private void setBrowseBaseFolder(List<MediaItem> btBrowseList) {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_SET_BASE_FOLDER);
        mBrowseStartFolder.clear();
        mBrowseStartFolder = mBtBrowseLanguageSupport.filterBrowseList(btBrowseList, mSelectedCategoryName);
        if (mBrowseStartFolder.size() > Constants.DEFAULT_INT_VALUE_ONE) {
            fetchAvailableBaseCategory(mBrowseStartFolder);
        } else if (!mBrowseStartFolder.isEmpty()) {
            if (!calculateBrowseDepthReached()) {
                MediaItem browseItem = mBrowseStartFolder.get(Constants.DEFAULT_INT_VALUE_ZERO);
                storeBackwardBrowseId(browseItem.getMediaId());
                subscribeBaseCategory(browseItem);
            }
        } else {
            notifyNoBrowseitemsFound(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to check and notify browse items
     * @param browseItemList : Browse item list
     */
    private void checkAndNotifyBrowseItem(List<BrowseItem> browseItemList) {
        TraceLog.entryLog();
        if ((mSubscribedParentId != null && mReceivedParentId != null)
                && (mSubscribedParentId.equalsIgnoreCase(mReceivedParentId) && !mExitBrowse)) {
            if (!mIsNowPlaying) {
                mBtServiceNotification.notifyCategoryListItems(new BrowseList(
                        Constants.BrowseListType.BROWSE_ORDER_SORTED, mCategoryType, browseItemList));
            } else {
                mBtServiceNotification.notifyCurrentTrackListItems(new BrowseList(
                        Constants.BrowseListType
                                .BROWSE_ORDER_SORTED, mCategoryType, browseItemList));
            }
        }
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_CHK_NOTIFY_BRW_ITM_SUBSCRBD_PARENT_ID,
                mSubscribedParentId);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_CHK_NOTIFY_BRW_ITM_RECEIVED_PARENT_ID,
                mReceivedParentId);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to play the song
     * @param mediaId : Id of the track to be played
     */
    private void playFromMediaId(String mediaId) {
        TraceLog.entryLog();
        if (mMediaController != null) {
            TraceLog.log(Log.INFO, TAG, "play media id: " + mediaId);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_PL_FROM_MEDIA_ID, mediaId);
            Bundle extras = new Bundle();
            extras.putString(MediaMetadata.METADATA_KEY_MEDIA_ID, mediaId);
            mMediaController.getTransportControls().playFromMediaId(mediaId, extras);
        } else {
            TraceLog.log(Log.INFO, TAG, "playFromMediaId mMediaController is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager playFromMediaId mMediaController");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set item type
     * @param mediaItem : browse item
     * @return int : item type
     */
    private int setItemType(MediaItem mediaItem) {
        int itemType = mCategoryType;
        if (mCategoryType == Constants.BrowseCategory.BROWSE_BTA_FOLDER) {
            if (mediaItem.isBrowsable()) {
                itemType = Constants.FolderKind.FOLDERKIND_FOLDER;
            } else if (mediaItem.isPlayable()) {
                itemType = Constants.FolderKind.FOLDERKIND_FILE;
            } else {
                TraceLog.log(Log.INFO, TAG, "setItemType invalid mediaitem");
            }
        } else {
            if (mediaItem.isPlayable()) {
                itemType = Constants.BrowseCategory.BROWSE_SONGS;
            }
        }
        return itemType;
    }

    /**
     * @brief Function to search browse list
     */
    private void search() {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_SEARCH);
        if (mSearchString != null) {
            mBrowseTimeoutHandler.removeCallbacks(mBrowseTimeoutRunnable);
            Bundle extras = new Bundle();
            extras.putString(KEY_SEARCH, mSearchString);
            sendCustomAction(Constants.A2dpActionCommands.CUSTOM_ACTION_SEARCH, extras);
            mBrowseTimeoutHandler.postDelayed(mBrowseTimeoutRunnable, MEDIA_BROWSE_CALLBACK_TIMEOUT_MILLIS);
        } else {
            notifyNoBrowseitemsFound(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to initiate backward browse
     */
    private void initiateBackwardBrowse() {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_INITIATE_BKWARD_BROWSE);
        TraceLog.log(Log.INFO, TAG, "backstackids " + mBackStackId.toString());
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_INITIATE_BKWARD_BRW_BK_STACK_IDS, mBackStackId.toString());
        unSubscribeLastItem();
        if (mBackStackId.size() > Constants.DEFAULT_INT_VALUE_ONE) {
            int current = mBackStackId.size() - Constants.DEFAULT_INT_VALUE_ONE;
            int parent = current - Constants.DEFAULT_INT_VALUE_ONE;
            String currentId = mBackStackId.get(current);
            mSubscribedParentId = mBackStackId.get(parent);
            mBackStackId.remove(current);
            getCurrentSelectedBrowseItemPosition();
            if (mMediaBrowser != null && mMediaBrowser.isConnected() && mSubscribedParentId != null) {
                mBrowseTimeoutHandler.removeCallbacks(mBrowseTimeoutRunnable);
                mMediaBrowser.unsubscribe(currentId);
                mMediaBrowser.subscribe(mSubscribedParentId, mSubscriptionBrowseCallback);
                mBrowseTimeoutHandler.postDelayed(mBrowseTimeoutRunnable, MEDIA_BROWSE_CALLBACK_TIMEOUT_MILLIS);
                TraceLog.log(Log.WARN, TAG, "mBackStackId unsubId"
                        + currentId + "mSubscribedSubId" + mSubscribedParentId);
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_INITIATE_BKWARD_BRW_BK_SUB_IDS,
                        "initBack:unSubId"
                                + currentId + "initBack:subId" + mSubscribedParentId);
            } else {
                TraceLog.log(Log.WARN, TAG, "mMediaBrowser null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BtServiceManager initiateBackwardBrowse mMediaBrowser or not connected");
            }
            TraceLog.log(Log.INFO, TAG, "mSubscribedParentId: " + mSubscribedParentId);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_INITIATE_BKWARD_BRW_ID, mSubscribedParentId);
        } else {
            TraceLog.log(Log.WARN, TAG, "initiateBackwardBrowse else case not handled");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function to initiate base category browse
     */
    private void initiateBaseCategoryBrowse() {
        TraceLog.entryLog();
        mCategoryFound = false;
        if (mMediaBrowser != null && mMediaBrowser.isConnected()) {
            mRootParentId = mMediaBrowser.getRoot();
            if (mIsNowPlaying) {
                mSubscribedParentId = Constants.NOW_PLAYING_PREFIX;
            } else if (mIsSearch) {
                mSubscribedParentId = Constants.SEARCH_PREFIX;
            } else {
                mSubscribedParentId = mRootParentId;
            }
            TraceLog.log(Log.INFO, TAG, "mSubscribedParentId" + mSubscribedParentId);
            mBrowseTimeoutHandler.removeCallbacks(mBrowseTimeoutRunnable);
            storeBackwardBrowseId(mSubscribedParentId);
            storeSelectedItemPosition(Constants.INDEX_ZERO);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_INITIATE_BASE_CAT_BRW_SUBSCRB_ID, mSubscribedParentId);
            if (mSubscribedParentId != null) {
                mMediaBrowser.unsubscribe(mSubscribedParentId);
                mMediaBrowser.subscribe(mSubscribedParentId, mSubscriptionBrowseCallback);
            } else {
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_INITIATE_BASE_CAT_BRW_SUBSCRB_ID_NULL,
                        "Parent id is null");
            }
            mBrowseTimeoutHandler.postDelayed(mBrowseTimeoutRunnable, MEDIA_BROWSE_CALLBACK_TIMEOUT_MILLIS);
        } else {
            TraceLog.log(Log.WARN, TAG, "initiateBaseCategoryBrowse mMediaBrowser is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager initiateBaseCategoryBrowse mMediaBrowser or not connected");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to initiate category item browse
     * @param itemId : Id of the selected browse item
     */
    private void initiateCategoryItemBrowse(String itemId, int itemPosition) {
        TraceLog.entryLog();
        mCategoryFound = true;
        if (mMediaBrowser != null) {
            unSubscribeLastItem();
            storeBackwardBrowseId(itemId);
            storeSelectedItemPosition(itemPosition);
            mSubscribedParentId = itemId;
            TraceLog.log(Log.INFO, TAG, "subscribe id" + mSubscribedParentId);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_INITIATE_CAT_ITM_BRW_SUBSCRB_ID,
                    itemId);
            mBrowseTimeoutHandler.removeCallbacks(mBrowseTimeoutRunnable);
            mMediaBrowser.subscribe(mSubscribedParentId, mSubscriptionBrowseCallback);
            mBrowseTimeoutHandler.postDelayed(mBrowseTimeoutRunnable, MEDIA_BROWSE_CALLBACK_TIMEOUT_MILLIS);
        } else {
            TraceLog.log(Log.WARN, TAG, "initiateCategoryItemBrowse mMediaBrowser is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager initiateCategoryItemBrowse mMediaBrowser");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set browse default flags
     */
    private void setBrowseDefaultFlags() {
        TraceLog.entryLog();
        mExitBrowse = false;
        mSelectedCategoryName = null;
        mReceivedParentId = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Function which informs service the list has exited
     */
    public void exitList() {
        TraceLog.entryLog();
        if (!mIsResubscribeList) {
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_EXIT_LIST);
            mExitBrowse = false;
            mIsBrowseCallbackFinished = false;
            mSubscribedParentId = null;
            mReceivedParentId = null;
            mBrowseListSize = Constants.DEFAULT_INT_VALUE_ZERO;
            mIsResubscribeList = false;
        }
        TraceLog.exitLog();
    }

    /**
     * Function to unSubscribeLat item
     */
    public void unSubscribeLastItem() {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_UN_SUB_UN_SUB_BACK_STACK_IDS, mBackStackId.toString());
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_UN_SUB_RESUB_LST, mIsResubscribeList);
        TraceLog.log(Log.INFO, TAG, "unSubscribeLastItem:backstackids "
                + mBackStackId.toString() + "unSubscribeLastItem: mIsResubscribeList" + mIsResubscribeList);
        if (!mIsResubscribeList && mBackStackId.size() > Constants.DEFAULT_INT_VALUE_ZERO) {
            int current = mBackStackId.size() - Constants.DEFAULT_INT_VALUE_ONE;
            String currentId = mBackStackId.get(current);
            if (mMediaBrowser != null && mMediaBrowser.isConnected()) {
                TraceLog.log(Log.INFO, TAG, "unSubscribeLastItemunsubscribe id: " + currentId);
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_EXT_LIST_UN_SUBSCRIBE_ID, currentId);
                mMediaBrowser.unsubscribe(currentId);
                mBrowseListReceivedHandler.removeCallbacks(mBrowseListReceivedRunnable);
                mHandler.removeCallbacks(mBrowseRunnable);
            } else {
                TraceLog.log(Log.WARN, TAG, "unSubscribeLastItemexitList mMediaBrowser is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "unSubscribeLastItem BtServiceManager exitList mMediaBrowser or not connected");
            }
            if (mBtBrowseList != null) {
                mBtBrowseList.clear();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function which informs service the browse has exited
     */
    public void exitBrowse() {
        TraceLog.entryLog();
        synchronized (mExitBrowseLock) {
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_EXIT_BROWSE);
            mExitBrowse = true;
            mIsBrowseCallbackFinished = false;
            mIsResubscribeList = false;
            mResubscribeParentId = null;
            if (mMediaBrowser != null && mMediaBrowser.isConnected() && mSubscribedParentId != null) {
                TraceLog.log(Log.INFO, TAG, "unsubscribeExitBrowse id: " + mSubscribedParentId);
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_EXIT_BROWSE_UN_SUBSCRIBE_ID, mSubscribedParentId);
                mMediaBrowser.unsubscribe(mSubscribedParentId);
                mSubscribedParentId = null;
                mBrowseListReceivedHandler.removeCallbacks(mBrowseListReceivedRunnable);
                mHandler.removeCallbacks(mBrowseRunnable);
                mBrowseNoItemHandler.removeCallbacks(mBrowseNoItemRunnable);
            }
            mBackwardBrowseCount = Constants.DEFAULT_INT_VALUE_ZERO;
            mForwardBrowseCount = Constants.DEFAULT_INT_VALUE_ZERO;
            mIsSearch = false;
            mIsNowPlaying = false;
            mDefaultBrowse = false;
            mBrowseCurrentDepth = Constants.DEFAULT_INT_VALUE_ZERO;
            mBackStackId.clear();
            mSelectedBrowseItemPositionList.clear();
            mSubscribedParentId = null;
            mReceivedParentId = null;
            mSelectedCategoryName = null;
            mSelectedItemPosition = Constants.INVALID_VALUE;
            mBtBrowseLanguageSupport.clearFilterStatus();
            if (mBtBrowseList != null) {
                mBtBrowseList.clear();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function which informs service ready status.
     */
    public boolean isBtServiceReady() {
        TraceLog.entryLog();
        boolean btServiceStatus = (mDeviceManagerReady && mMediaBrowserConnectionReady);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_BT_SRV_STATUS, btServiceStatus);
        TraceLog.exitLog();
        return btServiceStatus;
    }

    /**
     * @brief method to verify the profile connection.
     * @param btaDevices : btaDevices
     * @param profileType : profile Type
     */
    public void verifyProfileConnection(List<DeviceData> btaDevices, int profileType) {

        TraceLog.log(Log.INFO, TAG, "listDeviceData " + btaDevices);
        String deviceId = null;
        if (btaDevices != null && !btaDevices.isEmpty()) {
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FIND_CONNECTION_FROM_DEV_MGR_BTA_DEVS,
                    btaDevices.toString());
            deviceId = btaDevices.get(0).getDeviceId();
            TraceLog.log(Log.INFO, TAG, "deviceId : " + deviceId);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FIND_CONNECTION_FROM_DEV_MGR_DEV_ID,
                    btaDevices.toString());
            if (mBtAdapter != null && deviceId != null) {
                mA2dpDevice = mBtAdapter.getRemoteDevice(deviceId);
            }
            TraceLog.log(Log.INFO, TAG, "device obj : " + mA2dpDevice);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_FIND_CONNECTION_FROM_DEV_MGR_DEV_OBJ,
                    mA2dpDevice.toString());
            mDeviceServiceEventListener.notifyProfileStatusChanged(deviceId, profileType,
                    BluetoothProfile.STATE_CONNECTED);
        } else {
            TraceLog.log(Log.WARN, TAG, "mDeviceManagerService null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager verifyProfileConnection mDeviceManagerService");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to check if btsa supported devices present
     * @return boolean: true if btsa supported devices present else false
     */
    public boolean isBtPairedDeviceAvailable() {
        TraceLog.entryLog();
        boolean btsaSupport = Constants.CONST_FALSE;
        if (mDeviceManagerService != null) {
            try {
                btsaSupport = mDeviceManagerService.getBtsaSupport();
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_IS_BT_PAIRED_DEVICE_AVAILABLE, btsaSupport);
                TraceLog.log(Log.INFO, TAG, "isBtPairedDeviceAvailable status" + btsaSupport);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("isBtPairedDeviceAvailable ", e);
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_IS_BT_PAIRED_DEVICE_AVAILABLE_EXCP, e.getMessage());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "isBtPairedDeviceAvailable : mDeviceManagerService null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager isBtPairedDeviceAvailable mDeviceManagerService");
        }
        TraceLog.exitLog();
        return btsaSupport;
    }

    /**
     * @brief Function which returns the browsing status of the connected device
     * @return int : browse supported status
     */
    private int getBrowseSupportedStatus() {
        TraceLog.entryLog();
        int indexingStatus = Constants.IndexingStatus.NOT_AVAILABLE;
        if (mA2dpDevice != null && mAvrcpController != null) {
            int supportedFeatures = mAvrcpController.getSupportedFeatures(mA2dpDevice);
            TraceLog.log(Log.INFO, TAG, "getBrowseSupportedStatus value :" + supportedFeatures);
            mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_BRW_SUP_STATUS_VALUE, supportedFeatures);
            if ((supportedFeatures & FEAT_BROWSE) != Constants.DEFAULT_INT_VALUE_ZERO) {
                TraceLog.log(Log.INFO, TAG, "getBrowseSupportedStatus  supported");
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_BRW_SUP_STATUS_NOT);
                indexingStatus = Constants.IndexingStatus.COMPLETED;
            } else {
                indexingStatus = Constants.IndexingStatus.NOT_AVAILABLE;
                TraceLog.log(Log.WARN, TAG, "getBrowseSupportedStatus not supported");
                mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_BRW_SUP_STATUS_SUPP);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "getBrowseSupportedStatus  avrcp or  a2dp null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtServiceManager getBrowseSupportedStatus mAvrcpController or mA2dpDevice");
        }
        TraceLog.log(Log.INFO, TAG, "getBrowseSupportedStatus indexing status" + indexingStatus);
        mLogUtility.info(BtServiceLogIds.BT_SRV_MGR_GET_BRW_SUP_STATUS_INDEXING_STATUS, indexingStatus);
        TraceLog.exitLog();
        return indexingStatus;
    }

    /**
     * @brief Method to notify AVRCP connection status to HMI
     * @exception RemoteException : Handles remote exception.
     */
    private void findConnectionFromDeviceManager() throws RemoteException {
        TraceLog.entryLog();
        if (mDeviceManagerService != null) {
            List<DeviceData> avrcpDevices = mDeviceManagerService
                    .getConnectedDeviceList(PROFILE_AVRCP);
            verifyProfileConnection(avrcpDevices, PROFILE_AVRCP);
            List<DeviceData> a2dpDevices = mDeviceManagerService
                    .getConnectedDeviceList(PROFILE_A2DP);
            verifyProfileConnection(a2dpDevices, PROFILE_A2DP);

        }
    }

    /**
     * @brief method to set active device id.
     * @param activeDeviceId : active device id
     */
    public void setActiveDeviceId(String activeDeviceId) {
        TraceLog.entryLog();
        mActiveDeviceId = activeDeviceId;
        TraceLog.exitLog();
    }

    /**
     * @brief method to get active device id.
     * @return String : active device id
     */
    public String getActiveDeviceId() {
        TraceLog.entryLog();
        mLogUtility.info(BtServiceLogIds.BT_SRV_DEV_MGR_GET_ACTV_DEV_ID,
                "mActiveDeviceId" + mActiveDeviceId);
        TraceLog.exitLog();
        return mActiveDeviceId;
    }

    /**
     * @brief Method to launch device manager.
     */
    public void launchDeviceManager(String packagename) {
        TraceLog.entryLog();
        try {
            if (mDeviceManagerService != null) {
                mLogUtility.info(BtServiceLogIds.BT_SRV_NOTIFY_ACTIVE_DEVICE_CHANGE,
                        "launchDeviceManager MEDIABTINTERFACE");
                mDeviceManagerService.launchDeviceManager(packagename);
            } else {
                mLogUtility.info(BtServiceLogIds
                        .BT_SRV_MGR_GET_ECALL_DEVICE_MANAGER_SERVICE_NULL);
                TraceLog.log(Log.INFO, "DeviceControlmanager", "mDeviceManagerService is null ");
            }
        } catch (RemoteException remoteException) {
            TraceLog.log(Log.INFO, "Deviceontrolmanager",
                    "DEVICE_CONTROL_LAUNCH_DEVICE_NULL_EXCEPTION " + remoteException.getMessage());
        } catch (NullPointerException remoteException) {
            TraceLog.log(Log.INFO, "Deviceontrolmanager",
                    "DEVICE_CONTROL_LAUNCH_DEVICE_NULL_EXCEPTION " + remoteException.getMessage());
        }
        TraceLog.exitLog();
    }
}