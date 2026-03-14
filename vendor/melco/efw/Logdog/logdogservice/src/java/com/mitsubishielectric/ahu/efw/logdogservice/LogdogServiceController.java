/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.logdogservice;

import android.content.Context;
import android.content.Intent;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.net.LinkProperties;
import android.net.Network;
import android.os.Build;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.os.DropBoxManager;
import android.util.Log;
import android.os.FileUtils;
import android.util.SparseArray;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.FileSystems;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import java.nio.file.attribute.GroupPrincipal;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.UserPrincipalLookupService;
import java.nio.file.InvalidPathException;
import java.util.HashSet;
import java.util.Set;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import java.util.concurrent.locks.Lock;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogDiagNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogFileCollectionNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogDiagConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogFileCollectionManager;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogFileCollectionStateList;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogFileCollectionThread;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData;

public class LogdogServiceController {

    public static final int CLIENTID_INVALID = -1;

    private static final String INFO_COLLECTION_ROOT_PATH = "/dev/cycliclog/collectinfotmp/";
    private static final String SUBDIR_NAME_FOR_RESOURCE  = "/resource/";
    private static final String SUBDIR_NAME_FOR_BLUETOOTH  = "/bluetooth_logs/";
    private static final String SUBDIR_NAME_FOR_WIFI  = "/wifi_logs/";
    private static final String SUBDIR_NAME_FOR_DROPBOX  = "/dropbox/";

    private static final String LOGDOGD_GRP  = "shell";

    private static final String EXTLOGGER_LINKNAME = "usb_link";

    // 64KB read buffer size (65536 = 2^16)
    private static final int READ_DATA_SIZE               = 65536;

    private static final int RETRY_TIME_INTERVAL_FOR_REQUESTING_PIN_RULESET     = 5000; // (msec)
    private static final int RETRY_MAX_COUNT_FOR_REQUESTING_PIN_RULESET         = 60;

    private static final int RETRY_TIME_INTERVAL_FOR_ACQUIRING_FWS_MANAGER      = 5000; // (msec)
    private static final int RETRY_MAX_COUNT_FOR_ACQUIRING_FWS_MANAGER          = 60;

    private static final int RETRY_TIME_INTERVAL_FOR_ACQUIRING_ENS_MANAGER      = 5000; // (msec)
    private static final int RETRY_MAX_COUNT_FOR_ACQUIRING_ENS_MANAGER          = 60;

    private static final int RETRY_TIME_INTERVAL_FOR_ACQUIRING_EXTSRV_MANAGER   = 5000; // (msec)
    private static final int RETRY_MAX_COUNT_FOR_ACQUIRING_EXTSRV_MANAGER       = 60;

    private static final int COLLECT_FILES_TIMEOUT                              = 2000; // (msec)

    /**
     * Context
     */
    private Context mContext;

    /**
     * List of listeners for ILogdogNotificationListener (corresponding to LogdogManager)
     */
    private RemoteCallbackList<ILogdogNotificationListener> mListeners;

    /**
     * List of listeners for ILogdogDiagNotificationListener (corresponding to LogdogDiagManager)
     */
    private RemoteCallbackList<ILogdogDiagNotificationListener> mDiagListeners;

    /**
     * List of listeners for ILogdogFileCollectionNotificationListener (corresponding to LogdogFileCollectionManager)
     */
    private RemoteCallbackList<ILogdogFileCollectionNotificationListener> mFileCollectionListeners
            = new RemoteCallbackList<>();


    private int mFinishedFileCollectionNum = 0;
    SparseArray<LogdogFileCollectionThread> mFileCollectionThreadList = new SparseArray<>();

    /**
     * Collection state list of file with app directory name as key
     */
    private LogdogFileCollectionStateList mFileCollectionStateList
            = new LogdogFileCollectionStateList(LogdogFileCollectionManager.LOG_COLLECTION_PATH, INFO_COLLECTION_ROOT_PATH);

    /**
     * Client ID.
     */
    private static int mClientID = 0;

    /**
     * Lock object of FileCollectionStateList, FileCollectionListeners and ClientID
     */
    private final Object mLockUpdate = new Object();

    /**
     * Collecting files flag
     */
    boolean mRunningFileCollection = false;

    /**
     * ID identifying each backup execution
     */
    int mBackupid = 0;

    /**
     * Indicates whether LogdogService is called on System reset
     */
    private static boolean mIsSystemReset = false;

    /**
     * Thread for the infinite loop for watching Logdog daemon state
     */
    private Thread mWatchingDaemonStateThread = null;

    /**
     * Loading JNI library
     */
    static {
        System.loadLibrary("logdogservicejni");
    }

    /**
     * Singleton instance of the class
     */
    private static LogdogServiceController sInstance = null;

    /**
     * Gets an instance of the LogdogServiceController class.
     *
     * @return Instance of the class
     */
    public static LogdogServiceController getInstance() {
        if (sInstance == null) {
            sInstance = new LogdogServiceController();
        }
        return sInstance;
    }

    /**
     * Constructor
     */
    private LogdogServiceController() {}

    /**
     * Check whether PRODUCT_ENABLED build time parameter was set.
     * This could be checked in runtime using Android property ro.vendor.build.product
     *
     * @return <code>true</code> if ro.vendor.product.enabled = true
     */
    public static boolean isProductEnabled() {
        return SystemProperties.getBoolean("ro.vendor.build.product", false);
    }

    /**
     * Initializes LogdogServiceController
     *
     * @param context [in] context of LogdogService
     */
    synchronized void initLogdogServiceController(Context context) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).initialize();
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_INIT_CONTROLLER)
                        .put(mIsSystemReset)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        if (context != null) {
            this.mContext = context;
        }

        LogdogServicePopup.getInstance().init(context);

        // Initializes JNI service and establishes connection between Logdog daemon
        nativeInitNativeService(mIsSystemReset, true);
        mIsSystemReset = false;

        // Creates a thread for the infinite loop for watching Logdog daemon state
        if (mWatchingDaemonStateThread == null) {
            mWatchingDaemonStateThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    // Starts the infinite loop
                    nativeStartWatchingDaemonState();
                }
            });
            mWatchingDaemonStateThread.start();
        }
    }

    /**
     * Sets mFirstTimeInitialized flag true when LogdogService is first started (on LOCKED_BOOT_COMPLETED)
     */
    public void setIsSystemReset() {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_SET_IS_SYSTEM_RESET),
                        LogConstants.LOG_LEVEL_INFO);

        mIsSystemReset = true;
    }

    /**
     * Sets LogdogNotificationListener
     *
     * @param listener [in] registered notification listeners
     */
    synchronized public void setListener(RemoteCallbackList<ILogdogNotificationListener> listener) {
        boolean needsCallback = (listener != null);

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_SET_LISTENER)
                        .put(mIsSystemReset)
                        .put(needsCallback)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        nativeInitNativeService(mIsSystemReset, needsCallback);
        mIsSystemReset = false;
        if (listener != null) {
            this.mListeners = listener;
        }
    }

    /**
     * Sets LogdogDiagNotificationListener
     *
     * @param listener [in] registered notification listeners
     */
    synchronized public void setDiagListener(RemoteCallbackList<ILogdogDiagNotificationListener> listener) {
        boolean needsCallback = (listener != null);

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_SET_DIAG_LISTENER)
                        .put(mIsSystemReset)
                        .put(needsCallback)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        nativeInitNativeService(mIsSystemReset, needsCallback);
        mIsSystemReset = false;
        if (listener != null) {
            this.mDiagListeners = listener;
        }
    }

    /**
     * Add LogdogFileCollectionNotificationListener
     *
     * @param listener [in] notification listener
     * @param appDirName [in] file collection directory name of client
     * @return id of client (value >= 0) is success, CLIENTID_INVALID on failure
     */
    synchronized public int addFileCollectionListener(ILogdogFileCollectionNotificationListener listener,
                                                      String appDirName) {
        int result = CLIENTID_INVALID;

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_SET_FILECOLLECTION_LISTENER)
                        .put(-1)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_SET_FILECOLLECTION_LISTENER_TRACE)
                        .put(-1)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, appDirName)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, "synchronized (mLockUpdate) start.")
                        .make(), LogConstants.LOG_LEVEL_DEBUG);

        synchronized (mLockUpdate) {
            // TODO: need investigate this message (2sec)
            // ??? mFileCollectionStateList is locked for up to 2 seconds, so only listener registration is performed and returned
            if (mFileCollectionListeners.register(listener)) {
                mFileCollectionStateList.put(appDirName, mClientID, false);
                result = mClientID;
                // for next
                mClientID++;
                if (mClientID < 0) {
                    mClientID = 0;
                }
            }
        }

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_SET_FILECOLLECTION_LISTENER_TRACE)
                        .put(result)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, appDirName)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, "synchronized (mLockUpdate) end. [client id="+result+"]")
                        .make(), LogConstants.LOG_LEVEL_DEBUG);

        return result;
    }

    /**
     * Removes from collection state list of file with process id as key
     *
     * @param listener [in] notification listener
     * @param clientid [in] id of client
     * @return true on listener is unregistered success, false on failure
     */
    synchronized public boolean removeFileCollectionListener(ILogdogFileCollectionNotificationListener listener,
                                                             int clientid) {
        boolean result = false;

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_REMOVE_FILECOLLECTION_STATE)
                        .put(clientid)
                        .make(), LogConstants.LOG_LEVEL_INFO);


        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_REMOVE_FILECOLLECTION_STATE_TRACE)
                        .put(clientid)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, "synchronized (mLockUpdate) start.")
                        .make(), LogConstants.LOG_LEVEL_DEBUG);

        synchronized (mLockUpdate) {
            // Remove target Client ID and listener
            result = mFileCollectionListeners.unregister(listener);
            mFileCollectionStateList.removeAtClientid(clientid);
        }

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_REMOVE_FILECOLLECTION_STATE_TRACE)
                        .put(clientid)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, "synchronized (mLockUpdate) end. [client id="+clientid+"]")
                        .make(), LogConstants.LOG_LEVEL_DEBUG);

        return result;
    }

    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Requests to Logdog daemon
    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * Requests for log backup. [I/F for Diag]
     *
     * @param outputKind [in] Output media type for backup request
     */
    synchronized public void requestBackup(int outputKind) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_REQ_BACKUP)
                        .put(outputKind)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        int triggerKind = LogdogConstants.TRIGGER_TYPE_DIAG;
        int priority = LogdogDiagConstants.PRIORITY_LOW;
        boolean isInterrupt = false;
        String tagString = "";

        int result = nativeRequestBackup(triggerKind, outputKind, priority, isInterrupt, tagString);
        if (result < 0) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_REQ_BACKUP_ERROR)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_WARN);
            // Notify the caller of the error in Logdog daemon
            notifyBackupStartCtrl(false, LogdogDiagConstants.RESULT_FAILURE_OTHER, outputKind, LogdogConstants.EXT_KIND_NONE, LogdogConstants.TRIGGER_TYPE_NONE, false);
        }
    }

    /**
     * Requests for capturing screenshot. [I/F for Diag]
     *
     * @param outputKind [in] Output media type for screenshot
     */
    synchronized public void requestScreenshot(int outputKind) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_REQ_SCREENSHOT)
                        .put(outputKind)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        int result = nativeRequestScreenshot(outputKind);
        if (result < 0) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_REQ_SCREENSHOT_ERROR)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_WARN);
            // Notify the caller of the error in Logdog daemon
            notifyGetScreenshotResultCtrl(false, LogdogDiagConstants.RESULT_FAILURE_OTHER, outputKind, "", false);
        }
    }

    /**
     * Notifies Logdog daemon of time update. [I/F for Diag]
     *
     */
    synchronized public void notifyTimeUpdate() {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_TIME_UPDATE), LogConstants.LOG_LEVEL_INFO);

        int result = nativeNotifyTimeUpdate();
        if (result < 0) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_TIME_UPDATE_ERROR)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_WARN);
        }
    }

    /**
     * Notifies Logdog daemon of the result of opening/closing the port
     *
     * @param open [in] true: open the port, false: close the port
     * @param result [in] Result of opening/closing ruleset
     */
    synchronized public void notifyPinRulesetResult(boolean open, boolean result) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_PIN_RULESET_RESULT)
                        .put(open)
                        .put(result)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        int res = nativeNotifyPinRulesetResult(open, result);
        if (res < 0) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_PIN_RULESET_RESULT_ERROR)
                            .put(res)
                            .make(), LogConstants.LOG_LEVEL_WARN);
        }
    }

    /**
     * Requests for Snapshot Log. [I/F for LogRequest]
     *
     * @param outputSink [in] output media type
     * @param priority [in] priority of collecting snapshot log process
     * @param isInterrupt [in] true: current snapshot task will be abandoned
     * @param tag [in] postfix string to attach the result file name
     */
    synchronized public void requestSnapshotLog(int outputSink, int priority, boolean isInterrupt, String tag) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_REQ_SNAPSHOT_LOG)
                        .put(outputSink)
                        .put(priority)
                        .put(isInterrupt)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, tag)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        int triggerKind = LogdogConstants.TRIGGER_TYPE_OTHER;
        if (priority == LogdogConstants.PRIORITY_RESET) {
            triggerKind = LogdogConstants.TRIGGER_TYPE_RESET;
        }
        int result = nativeRequestBackup(triggerKind, outputSink, priority, isInterrupt, tag);
        if (result < 0) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_REQ_SNAPSHOT_LOG_ERROR)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_WARN);
        }
    }

    /**
     * Request for store EventLog to eMMC
     */
    synchronized public void backupEventLog() {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_BACKUP_EVENT_LOG),
                LogConstants.LOG_LEVEL_INFO);

        int result = nativeBackupEventLog();
        if (result < 0) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_BACKUP_EVENT_LOG_ERROR)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_WARN);
        }
    }

    /**
     * Requests for capturing screen image [I/F for Diag]
     *
     * @param outputKind [in] Output media type for screen capture
     */
    synchronized public void requestScreenCapture(int outputKind) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_REQ_SCREENSHOT)
                        .put(outputKind)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        int result = nativeRequestScreenshot(outputKind);
        if (result < 0) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_REQ_SCREENSHOT_ERROR)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_WARN);
            // Notify the caller of the error in Logdog daemon
            notifyGetScreenshotResultCtrl(false, LogdogDiagConstants.RESULT_FAILURE_OTHER, outputKind, "", false);
        }
    }

    /**
     * Sets External Logging enabled [I/F for Diag]
     *
     * @param enabled [in] External Logging enabled
     */
    synchronized public void setExtLoggingEnabled(boolean enabled) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_SET_EXTLOGGING_ENABLED)
                        .put(enabled)
                        .make(), LogConstants.LOG_LEVEL_INFO);
        int result = nativeSetExtLoggingEnabled(enabled);
        if (result < 0) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_SET_EXTLOGGING_ENABLED_ERROR)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_WARN);
            throw new RuntimeException("failed to setExtLoggingEnabled in JNI");
        }
    }

    /**
     * Gets External Logging enabled value [I/F for Diag]
     */
    synchronized public void getExtLoggingEnabled() {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_GET_EXTLOGGING_ENABLED),
                LogConstants.LOG_LEVEL_INFO);
        int result = nativeGetExtLoggingEnabled();
        if (result < 0) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_GET_EXTLOGGING_ENABLED_ERROR)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_WARN);
            throw new RuntimeException("failed to getExtLoggingEnabled in JNI");
        }
    }

    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Callback functions from Logdog daemon
    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * Notifies the client of the start of backup request
     *
     * @param isStarted [in] Specifies whether backup started successfully (true) or unsuccessfully (false).  In the latter case, subsequent backup processing will not be executed.
     * @param enabledExtraInfo [in] Additional info to backup enabled
     * @param outputKind [in] Output media type for backup request
     * @param kindExtraInfo [in] Additional info to backup type
     * @param triggerKind [in] Backup trigger type
     * @param isShowPopup [in] Specify whether to display the popup (true) or not (false).
     */
    public void notifyBackupStartCtrl(boolean isStarted, int enabledExtraInfo, int outputKind, int kindExtraInfo, int triggerKind, boolean isShowPopup) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_BACKUP_START)
                        .put(isStarted)
                        .put(enabledExtraInfo)
                        .put(outputKind)
                        .put(kindExtraInfo)
                        .put(triggerKind)
                        .put(isShowPopup)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        LogdogServicePopup.getInstance().notifyBackupStart(isStarted, enabledExtraInfo, outputKind, kindExtraInfo, triggerKind, isShowPopup);

        if (mListeners != null) {
            int numListeners = mListeners.beginBroadcast();
            for (int i = 0; i < numListeners; i++) {
                try {
                    mListeners.getBroadcastItem(i).notifyBackupStart(isStarted, enabledExtraInfo, outputKind, kindExtraInfo, triggerKind, isShowPopup);
                } catch(RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_BACKUP_START_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                    e.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        }
    }

    public void notifyBackupStartCtrlDiag(boolean isStarted, int kindExtraInfo, boolean isShowPopup) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_BACKUP_START_DIAG)
                        .put(isStarted)
                        .put(kindExtraInfo)
                        .put(isShowPopup)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        LogdogServicePopup.getInstance().notifyBackupStartDiag(isStarted, kindExtraInfo, isShowPopup);

        if (mDiagListeners != null) {
            int numListeners = mDiagListeners.beginBroadcast();
            for (int i = 0; i < numListeners; i++) {
                try {
                    mDiagListeners.getBroadcastItem(i).notifyLogStartResult(isStarted, kindExtraInfo, isShowPopup);
                } catch(RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_BACKUP_START_DIAG_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                    e.printStackTrace();
                }
            }
            mDiagListeners.finishBroadcast();
        }
    }

    /**
     * Notifies the client of the result of backup request
     *
     * @param isSuccess [in] Specifies whether backup is completed successfully (true) or unsuccessfully (false).
     * @param enabledExtraInfo [in] Additional info to backup enabled
     * @param outputKind [in] Output media type for backup request
     * @param kindExtraInfo [in] Additional info to backup type
     * @param triggerKind [in] Backup trigger type
     * @param directoryName [in] Directory name of the acquired log
     * @param isShowPopup [in] Specify whether to display the popup (true) or not (false).
     */
    public void notifyBackupResultCtrl(boolean isSuccess, int enabledExtraInfo, int outputKind, int kindExtraInfo, int triggerKind, String directoryName, boolean isShowPopup) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_BACKUP_RESULT)
                        .put(isSuccess)
                        .put(enabledExtraInfo)
                        .put(outputKind)
                        .put(kindExtraInfo)
                        .put(triggerKind)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, directoryName)
                        .put(isShowPopup)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        LogdogServicePopup.getInstance().notifyBackupResult(isSuccess, enabledExtraInfo, outputKind, kindExtraInfo, triggerKind, directoryName, isShowPopup);

        if (mListeners != null) {
            int numListeners = mListeners.beginBroadcast();
            for (int i = 0; i < numListeners; i++) {
                try {
                    mListeners.getBroadcastItem(i).notifyBackupResult(isSuccess, enabledExtraInfo, outputKind, kindExtraInfo, triggerKind, directoryName, isShowPopup);
                } catch(RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_BACKUP_RESULT_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                    e.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        }
    }

    public void notifyBackupResultCtrlDiag(boolean isSuccess, boolean moveResult, int outputKind, int kindExtraInfo, String directoryName, boolean isShowPopup, boolean isBackupSkipped) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_BACKUP_RESULT_DIAG)
                        .put(isSuccess)
                        .put(moveResult)
                        .put(outputKind)
                        .put(kindExtraInfo)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, directoryName)
                        .put(isShowPopup)
                        .put(isBackupSkipped)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        LogdogServicePopup.getInstance().notifyBackupResultDiag(isSuccess, moveResult, outputKind, kindExtraInfo, directoryName, isShowPopup, isBackupSkipped);

        if (mDiagListeners != null) {
            int numListeners = mDiagListeners.beginBroadcast();
            for (int i = 0; i < numListeners; i++) {
                try {
                    mDiagListeners.getBroadcastItem(i).notifyLogEndResult(isSuccess, moveResult, outputKind, kindExtraInfo, directoryName, isShowPopup);
                } catch(RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_BACKUP_RESULT_DIAG_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                    e.printStackTrace();
                }
            }
            mDiagListeners.finishBroadcast();
        }
    }

    /**
     * Notifies the client of the result of screenshot request
     *
     * @param isSuccess [in] Capturing screenshot completed successfully (true), unsuccessfully (false)
     * @param enabledExtraInfo [in] Additional info to backup enabled
     * @param outputKind [in] Output media type for screenshot
     * @param directoryName [in] Directory name of the captured screenshot
     * @param isShowPopup [in] Specify whether to display the popup (true) or not (false).
     */
    public void notifyGetScreenshotResultCtrl(boolean isSuccess, int enabledExtraInfo, int outputKind, String directoryName, boolean isShowPopup) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_SCREENSHOT_RESULT)
                        .put(isSuccess)
                        .put(enabledExtraInfo)
                        .put(outputKind)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, directoryName)
                        .put(isShowPopup)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        LogdogServicePopup.getInstance().notifyGetScreenshotResult(isSuccess, enabledExtraInfo, outputKind, directoryName, isShowPopup);

        if (mListeners != null) {
            int numListeners = mListeners.beginBroadcast();
            for (int i = 0; i < numListeners; i++) {
                try {
                    mListeners.getBroadcastItem(i).notifyGetScreenshotResult(isSuccess, enabledExtraInfo, outputKind, directoryName, isShowPopup);
                } catch(RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_SCREENSHOT_RESULT_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                    e.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        }
    }

    public void notifyGetScreenshotResultCtrlDiag(boolean isSuccess, int outputKind, String directoryName, boolean isShowPopup) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_SCREENSHOT_RESULT_DIAG)
                        .put(isSuccess)
                        .put(outputKind)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, directoryName)
                        .put(isShowPopup)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        LogdogServicePopup.getInstance().notifyGetScreenshotResultDiag(isSuccess, outputKind, directoryName, isShowPopup);

        if (mDiagListeners != null) {
            int numListeners = mDiagListeners.beginBroadcast();
            for (int i = 0; i < numListeners; i++) {
                try {
                    mDiagListeners.getBroadcastItem(i).notifyScreenCaptureEndResult(isSuccess, outputKind, directoryName, isShowPopup);
                } catch(RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_SCREENSHOT_RESULT_DIAG_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                    e.printStackTrace();
                }
            }
            mDiagListeners.finishBroadcast();
        }
    }

    /**
     * Notifies the client of the result of setExtLoggingEnabled and getExtLoggingEnabled
     *
     * @param enabled [in] External Logging enabled
     */
    public void notifyExtLoggingEnabledCtrl(boolean enabled) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_EXTLOGGING_ENABLED)
                        .put(enabled)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        if (mListeners != null) {
            int numListeners = mListeners.beginBroadcast();
            for (int i = 0; i < numListeners; i++) {
                try {
                    mListeners.getBroadcastItem(i).notifyExtLoggingEnabled(enabled);
                } catch(RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_EXTLOGGING_ENABLED_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                    e.printStackTrace();
                }
            }
            mListeners.finishBroadcast();
        }
        if (mDiagListeners != null) {
            int numListeners = mDiagListeners.beginBroadcast();
            for (int i = 0; i < numListeners; i++) {
                try {
                    mDiagListeners.getBroadcastItem(i).notifyExtLoggingEnabled(enabled);
                } catch(RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_EXTLOGGING_ENABLED_ERROR),
                            LogConstants.LOG_LEVEL_WARN);
                    e.printStackTrace();
                }
            }
            mDiagListeners.finishBroadcast();
        }
    }

    public void notifyPeriodicLoggingTimeoutDiag(int periodicTimeout) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSN_NOTIFY_PERIODIC_LOGGING_DIAG)
                        .put(periodicTimeout)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        LogdogServicePopup.getInstance().setPeriodicLoggingTimeout(periodicTimeout);
    }

    /**
     * Requests FirewallService to open/close the ruleset.
     *
     * @param open [in] true: open the pin, false: close the pin
     */
    public void requestPinRulesetCtrl(boolean open) {
        if (isProductEnabled()) {
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                requestPinRulesetThread(open);
            }
        }).start();
    }

    private void requestPinRulesetThread(final boolean open) {
        // acquiring interface name
        String interfaceName = "";
        if (open) {
            interfaceName = getInterfaceName();
        }

        // requesting Firewall Service to pin ruleset
        int result = FirewallServiceManager.PIN_RET_FAIL;
        if (!(open && interfaceName.equals(""))) {
            result = pinRuleset(open, interfaceName);
        }
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_RESULT_PIN_RULESET)
                        .put(open)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, interfaceName)
                        .put(result)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        // converting pinRuleset result from int to boolean
        boolean bResult;
        switch (result) {
            case FirewallServiceManager.PIN_RET_OK:
            case FirewallServiceManager.PIN_RET_NOTHINGTODO:
                bResult = true;
                break;
            case FirewallServiceManager.PIN_RET_FAIL:
            default:
                bResult = false;
                break;
        }

        // notifying daemon the result
        notifyPinRulesetResult(open, bResult);
    }

    private int pinRuleset(boolean open, String interfaceName) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_REQUEST_PIN_RULESET)
                        .put(open)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, interfaceName)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        // If pinRuleset fails, retry it every second for at most 5 minutes until it succeeds.
        int result = FirewallServiceManager.PIN_RET_FAIL;
        for (int retry = 0; retry < RETRY_MAX_COUNT_FOR_REQUESTING_PIN_RULESET; retry++) {
            result = pinRulesetCore(open, interfaceName);
            if (result != FirewallServiceManager.PIN_RET_FAIL) {
                break;
            }
            try {
                Thread.sleep(RETRY_TIME_INTERVAL_FOR_REQUESTING_PIN_RULESET);
            } catch(InterruptedException e){
                Thread.currentThread().interrupt();
                return result;
            }
        }
        return result;
    }

    private int pinRulesetCore(boolean open, String interfaceName) {
        String ruleName = FirewallServiceManager.RULE_EXTERNAL_LOGGING;
        int result = FirewallServiceManager.PIN_RET_FAIL;

        // acquiring Firewall Service Manager
        FirewallServiceManager fwServiceManager = getFirewallServiceManager();
        if (fwServiceManager != null) {
            try {
                if (!open) {
                    // closing the port
                    result = fwServiceManager.unpinRuleset(ruleName);
                } else if(!interfaceName.equals("")) {
                    // opening the port if interfaceName is not empty
                    Map<Integer, String> fwParams = new HashMap<>();
                    fwParams.put(FirewallServiceManager.PARAM_IN_INTERFACE, interfaceName);
                    result = fwServiceManager.pinRuleset(ruleName, fwParams);
                } else {
                    // cannot open the port because interfaceName is empty
                }
            } catch (RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSC_REQUEST_PIN_RULESET_ERROR),
                        LogConstants.LOG_LEVEL_WARN);
            }
        }
        return result;
    }

    private String getInterfaceName() {
        ExtNetworkManager extNetworkManager = getExtNetworkManager();
        if (extNetworkManager != null) {
            EntityQuery ethLinkQuery = new EntityQuery().eqName(EXTLOGGER_LINKNAME);
            List<Entity> links = extNetworkManager.getEntitiesByQuery(ethLinkQuery);
            for (Entity link : links) {
                // get first
                String ifname = link.getExtraData(ExtraData.IFNAME);
                return ifname;
            }
        }

        return "";
    }

    private FirewallServiceManager getFirewallServiceManager() {
        FirewallServiceManager fwsMgr = null;
        IBinder fwsBinder = null;

        // Binding FirewallServiceManager
        for (int retry = 0; retry < RETRY_MAX_COUNT_FOR_ACQUIRING_FWS_MANAGER; retry++) {
            try {
                fwsBinder = ExtSrvManager.getInstance().getService(Const.FIREWALL_SERVICE);
            } catch (IllegalStateException e) {
                // wait setBinder() first
            }
            if (fwsBinder != null) {
                FirewallServiceManager.setBinder(fwsBinder);
                fwsMgr = FirewallServiceManager.getInstance();
                break;
            }
            try {
                Thread.sleep(RETRY_TIME_INTERVAL_FOR_ACQUIRING_FWS_MANAGER);
            } catch(InterruptedException e){
                Thread.currentThread().interrupt();
                return fwsMgr;
            }
        }
        return fwsMgr;
    }

    private ExtNetworkManager getExtNetworkManager() {
        ExtNetworkManager enmMgr = null;
        IBinder enmBinder = null;

        // Binding ExtNetworkManager
        for (int retry = 0; retry < RETRY_MAX_COUNT_FOR_ACQUIRING_ENS_MANAGER; retry++) {
            try {
                enmBinder = ExtSrvManager.getInstance().getService(Const.EXTNETWORK_SERVICE);
            } catch (IllegalStateException e) {
                // wait setBinder() first
            }
            if (enmBinder != null) {
                ExtNetworkManager.setBinder(enmBinder);
                enmMgr = ExtNetworkManager.getInstance();
                break;
            }
            try {
                Thread.sleep(RETRY_TIME_INTERVAL_FOR_ACQUIRING_ENS_MANAGER);
            } catch(InterruptedException e){
                Thread.currentThread().interrupt();
                return enmMgr;
            }
        }
        return enmMgr;
    }

    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Callback functions from ILogdogFileCollection
    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * Collects files with specified process id
     *
     * @param clientid [in] id of client
     */
    public void notifyLoggingComplete(int clientid, int backupid) {
        // If the current ID is different, discard the request
        if (mBackupid != backupid) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_LOGGING_COMPLETE_ERROR)
                            .put(clientid)
                            .put(backupid)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, "Discard because of invalid request.mBackupid:"+mBackupid)
                            .make(), LogConstants.LOG_LEVEL_WARN);
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_LOGGING_COMPLETE)
                                .put(clientid)
                                .put(backupid)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, "notifyLoggingComplete start.")
                                .make(), LogConstants.LOG_LEVEL_INFO);

                int copyRet = mFileCollectionStateList.copyFilesAtClientid(clientid);

                // Check if it is registered in the app directory name list
                if (copyRet != LogdogFileCollectionStateList.COPY_CLIENTID_NOT_FOUND) {
                    // When copying is complete, delete it from the list. (If copying is not successful, try copying again when timeout occurs.)
                    if (copyRet == LogdogFileCollectionStateList.COPY_SUCCESS) {
                        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_LOGGING_COMPLETE)
                                        .put(clientid)
                                        .put(backupid)
                                        .put(LogConstants.LOG_STRING_MAX_LENGTH, "Copy collect files success.")
                                        .make(), LogConstants.LOG_LEVEL_INFO);
                    } else {
                        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_LOGGING_COMPLETE_ERROR)
                                        .put(clientid)
                                        .put(backupid)
                                        .put(LogConstants.LOG_STRING_MAX_LENGTH, "Copy collect files failed.")
                                        .make(), LogConstants.LOG_LEVEL_ERROR);
                    }

                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_LOGGING_COMPLETE_TRACE)
                                    .put(clientid)
                                    .put(backupid)
                                    .put(LogConstants.LOG_STRING_MAX_LENGTH, "incrementFinishedNum.")
                                    .make(), LogConstants.LOG_LEVEL_DEBUG);
                    // Increment collection finished num
                    mFileCollectionStateList.incrementFinishedNum();

                    // Check if all collections are complete here, and if so, stop the thread
                    LogdogFileCollectionThread tmpThread = mFileCollectionThreadList.get(backupid);
                    if ((tmpThread != null) && (mFileCollectionStateList.getFinishedNum() == tmpThread.getNumListeners())) {
                        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_LOGGING_COMPLETE_TRACE)
                                        .put(clientid)
                                        .put(backupid)
                                        .put(LogConstants.LOG_STRING_MAX_LENGTH, ":call fileCollectionThread.notifyComplete().")
                                        .make(), LogConstants.LOG_LEVEL_DEBUG);
                        tmpThread.notifyComplete();
                        mFileCollectionThreadList.remove(backupid);
                    }

                } else {
                    // Not registered in collection file list but will was notified (Only write logs)
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_LOGGING_COMPLETE_ERROR)
                                    .put(clientid)
                                    .put(backupid)
                                    .put(LogConstants.LOG_STRING_MAX_LENGTH, "Process ID does not exist in list.")
                                    .make(), LogConstants.LOG_LEVEL_ERROR);
                }

                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_LOGGING_COMPLETE)
                                .put(clientid)
                                .put(backupid)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, "notifyLoggingComplete end.")
                                .make(), LogConstants.LOG_LEVEL_INFO);
            }
        }).start();

    }

    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Capturing Screen image, collecting system resource, and collectiong the specified files info handling functions
    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    /**
     * [Request function from Logdog daemon] <br>
     * Requests Logdog service to collect screencapture and/or system resource info, and the specified files
     *
     * @param requestNo [in] request number
     * @param needsScreenCapture [in] indicates whether screen capture is needed
     * @param needsSystemResource [in] indicates whether system resource is needed
     * @param isShipment [in] indicates whether build image is shipment status or not
     */
    public void daemonReqCollectInfoCtrl(int requestNo, boolean needsScreenCapture, boolean needsSystemResource, boolean isShipment) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_DMN_REQ_FOR_COLLECTING_SYSTEM_INFO)
                        .put(requestNo)
                        .put(needsScreenCapture)
                        .put(needsSystemResource)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        // creating directory to save screen capture and system resource info.
        String infoDirName = mkInfoDir(needsSystemResource);

        // if creating directory fails, no result will be returned.
        if (infoDirName.equals("")) {
            needsScreenCapture = false;
            needsSystemResource = false;
        }

        boolean resultScreencapture = true;
        boolean resultSystemResource = true;
        boolean resultSerialNo = true;
        boolean resultFileCollection = true;
        boolean resultDropbox = true;
        boolean resultBTLogs = true;
        boolean resultWFLogs = true;

        // if collecting system resource info is needed
        LogdogFileCollectionThread fileCollectionThread = null;
        if (needsSystemResource) {
            synchronized (mLockUpdate) {
                mFileCollectionStateList.setInfoDirName(infoDirName);
                mRunningFileCollection = true;  // set running flag

                if (mFileCollectionStateList.backup() > 0) {
                    fileCollectionThread = new LogdogFileCollectionThread(mFileCollectionListeners, mBackupid);
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_DMN_REQ_FOR_COLLECTING_SYSTEM_INFO)
                                    .put(requestNo)
                                    .put(needsScreenCapture)
                                    .put(needsSystemResource)
                                    .put(LogConstants.LOG_STRING_MAX_LENGTH, "fileCollectionThread.start()")
                                    .make(), LogConstants.LOG_LEVEL_DEBUG);
                    fileCollectionThread.start();

                    mFileCollectionThreadList.put(mBackupid, fileCollectionThread);
                }
            }

            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_DMN_REQ_FOR_COLLECTING_SYSTEM_INFO)
                            .put(requestNo)
                            .put(needsScreenCapture)
                            .put(needsSystemResource)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, "call collectSystemResourceInfo()")
                            .make(), LogConstants.LOG_LEVEL_DEBUG);
            resultSystemResource = collectSystemResourceInfo(infoDirName, isShipment);

            // It can not be acquired by Logdogdaemon, so it is acquired by Logdogservice
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_DMN_REQ_FOR_COLLECTING_SYSTEM_INFO)
                            .put(requestNo)
                            .put(needsScreenCapture)
                            .put(needsSystemResource)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, "call getSerialNo()")
                            .make(), LogConstants.LOG_LEVEL_DEBUG);
            resultSerialNo = getSerialNo(infoDirName);

            // Dropbox
            resultDropbox = getDropbox(infoDirName);

            // Bluetooth logs
            resultBTLogs = getBTLogs(infoDirName);

            // Wifi logs
            if (!isShipment) {
                resultWFLogs = getWFLogs(infoDirName);
            }
        }

        // if capturing screen image is needed
        if (needsScreenCapture) {
            resultScreencapture = captureScreenImage(infoDirName);
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_DMN_REQ_FOR_COLLECTING_SYSTEM_INFO)
                            .put(requestNo)
                            .put(needsScreenCapture)
                            .put(needsSystemResource)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, "call captureScreenImage()")
                            .make(), LogConstants.LOG_LEVEL_DEBUG);
        }

        if (fileCollectionThread != null) {
            // True if successful even once
            resultFileCollection = collectFiles(fileCollectionThread, infoDirName);
            mFileCollectionStateList.setInfoDirName("");

            try {
                // Wait until processing is complete
                fileCollectionThread.join();
            } catch (InterruptedException e) {
                fileCollectionThread = null;
                mFileCollectionThreadList.remove(mBackupid);
                notifyCollectedInfo(requestNo, "");
                Thread.currentThread().interrupt();
            }
            // fileCollectionThread delete
            fileCollectionThread = null;
            mFileCollectionThreadList.remove(mBackupid);
        }

        // if no file is collected, no result "" will be notified
        if (!resultScreencapture && !resultSystemResource && !resultSerialNo && !resultFileCollection && !resultDropbox && !resultBTLogs && !resultWFLogs) {
            infoDirName = "";
        }

        // the result of collection is notified
        notifyCollectedInfo(requestNo, infoDirName);
    }

    /**
     * File collection thread
     * @param fileCollectionThread LogdogFileCollectionThread
     * @param infoDirName directory name to save the info files
     * @return true: success, false: failure
     */
    private boolean collectFiles(LogdogFileCollectionThread fileCollectionThread, String infoDirName) {
        boolean result = true;
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_COLLECT_FILES)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, infoDirName)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, "collectFiles() start.")
                        .make(), LogConstants.LOG_LEVEL_INFO);

        if (fileCollectionThread != null) {
            try {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSC_COLLECT_FILES_TRACE)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, infoDirName)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, "call fileCollectionThread.join(" + COLLECT_FILES_TIMEOUT + ") start.")
                                .make(), LogConstants.LOG_LEVEL_DEBUG);

                fileCollectionThread.join(COLLECT_FILES_TIMEOUT); // Join of collect files thread

                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSC_COLLECT_FILES_TRACE)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, infoDirName)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, "call fileCollectionThread.join(" + COLLECT_FILES_TIMEOUT + ") end.")
                                .make(), LogConstants.LOG_LEVEL_DEBUG);

                fileCollectionThread.notifyStop(); // Stops thread

                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSC_COLLECT_FILES_TRACE)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, infoDirName)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, "call fileCollectionThread.notifyStop().")
                                .make(), LogConstants.LOG_LEVEL_DEBUG);

                mFileCollectionThreadList.remove(mBackupid);

                mBackupid++;

                if (!fileCollectionThread.isCompleted()) {
                    mFileCollectionStateList.copyFilesAll();    // Regardless of success or failure
                }

            } catch (Exception e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSC_COLLECT_FILES_EXCEPTION)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, infoDirName)
                                .make(), LogConstants.LOG_LEVEL_WARN);

                e.getStackTrace();

            } finally {
                result = (mFileCollectionStateList.getFinishedNum() > 0);

                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSC_COLLECT_FILES_TRACE)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, infoDirName)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, "clear mFileCollectionStateList.")
                                .make(), LogConstants.LOG_LEVEL_DEBUG);
                // Clear mFileCollectionStateList
                mFileCollectionStateList.reset();
                mRunningFileCollection = false;

            }
        }

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_COLLECT_FILES)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, infoDirName)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, "collectFiles() end.")
                        .make(), LogConstants.LOG_LEVEL_INFO);

        return result;
    }

    /**
     * Notifies Logdog daemon of the result of collected information
     *
     * @param requestNo [in] request number
     * @param infoDirName [in] directory name to save the image files
     */
    synchronized private void notifyCollectedInfo(int requestNo, String infoDirName) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_COLLECTED_INFO)
                        .put(requestNo)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, infoDirName)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        int result = nativeNotifyCollectedInfo(requestNo, infoDirName);
        if (result < 0) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_NOTIFY_COLLECTED_INFO_ERROR)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_WARN);
            throw new RuntimeException("failed to notifyCollectedInfo in JNI");
        }
    }

    private void setPermissions(String pathToSet, String permDAC) {
        if (permDAC.length() != 9) {
            return;
        }
        Set<PosixFilePermission> perms = new HashSet<PosixFilePermission>();
        try {
            //add owners permission
            if (permDAC.charAt(0) == 'r') {
                perms.add(PosixFilePermission.OWNER_READ);
            }
            if (permDAC.charAt(1) == 'w') {
                perms.add(PosixFilePermission.OWNER_WRITE);
            }
            if (permDAC.charAt(2) == 'x') {
                perms.add(PosixFilePermission.OWNER_EXECUTE);
            }
            //add group permissions
            if (permDAC.charAt(3) == 'r') {
                perms.add(PosixFilePermission.GROUP_READ);
            }
            if (permDAC.charAt(4) == 'w') {
                perms.add(PosixFilePermission.GROUP_WRITE);
            }
            if (permDAC.charAt(5) == 'x') {
                perms.add(PosixFilePermission.GROUP_EXECUTE);
            }
            //add others permissions
            if (permDAC.charAt(6) == 'r') {
                perms.add(PosixFilePermission.OTHERS_READ);
            }
            if (permDAC.charAt(7) == 'w') {
                perms.add(PosixFilePermission.OTHERS_WRITE);
            }
            if (permDAC.charAt(8) == 'x') {
                perms.add(PosixFilePermission.OTHERS_EXECUTE);
            }

            Files.setPosixFilePermissions(Paths.get(pathToSet), perms);

        } catch (IOException | SecurityException e1) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_SET_PERMISSION_ERROR)
                            .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, pathToSet)
                            .make(), LogConstants.LOG_LEVEL_ERROR);
        }
    }

    private void setGroupOwner(String pathToSet, String groupOwner) {
        try {
            UserPrincipalLookupService lookupService = FileSystems.getDefault().getUserPrincipalLookupService();
            GroupPrincipal group = lookupService.lookupPrincipalByGroupName(groupOwner);

            Files.getFileAttributeView(Paths.get(pathToSet),
                    PosixFileAttributeView.class, LinkOption.NOFOLLOW_LINKS).setGroup(group);
        } catch (InvalidPathException | UnsupportedOperationException | ClassCastException |
                IOException | SecurityException e1) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_SET_OWNER_GROUP_ERROR)
                            .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, pathToSet)
                            .make(), LogConstants.LOG_LEVEL_ERROR);
        }
    }

    /**
     * Create a new directory to save the screen capture and/or system resource info.
     *
     * @param needsSystemResource [in] indicates whether system resource info is needed
     * @return directory name (if the directory creation fails, empty string is returned)
     */
    private String mkInfoDir(boolean needsSystemResource) {
        String infoDirName = "";
        String infoDirPath;
        File fileObject;
        Calendar cal = Calendar.getInstance();
        String pat = "yyyyMMdd-HHmmss-SSS";
        String dirStem = new SimpleDateFormat(pat, Locale.getDefault()).format(cal.getTime());

        int seqNum = 0;
        while (true) {
            infoDirName = String.format("%s.%03d", dirStem, seqNum);
            infoDirPath = INFO_COLLECTION_ROOT_PATH + infoDirName;
            fileObject = new File(infoDirPath);
            if (!fileObject.exists()) {
                break;
            }
            seqNum++;
            if (seqNum >= 1000) {
                seqNum = 0;
            }
        }
        if (!fileObject.mkdir()) {
            return "";
        }
        // setGroupOwner(infoDirPath, LOGDOGD_GRP);
        // setPermissions(infoDirPath, "rwxrwx---");

        if (needsSystemResource) {
            infoDirPath += SUBDIR_NAME_FOR_RESOURCE;
            fileObject = new File(infoDirPath);
            if (!fileObject.mkdir()) {
                return "";
            }
            // setGroupOwner(infoDirPath, LOGDOGD_GRP);
            // setPermissions(infoDirPath, "rwxrwx---");
        }

        return infoDirName;
    }

    /**
     * Captures screen image by system command and saves the image file to volatile memory.
     *
     * @param infoDirName directory name to save the image files
     * @return true: success, false: failure
     */
    private boolean captureScreenImage(String infoDirName) {
        boolean result = false;
        String imagePath = INFO_COLLECTION_ROOT_PATH + infoDirName;
        String pat = "yyyyMMdd_HHmmss";
        Calendar cal = Calendar.getInstance();
        String fileStem = new SimpleDateFormat(pat, Locale.getDefault()).format(cal.getTime());
        String imageFile = imagePath + "/screencapture_" + fileStem + ".png";

        try (FileOutputStream buffer = new FileOutputStream(imageFile)) {
            String command = "/system/bin/screencap -p";
            Runtime runtime = Runtime.getRuntime();
            Process process = runtime.exec(command);
            InputStream is = process.getInputStream();

            int nRead;
            int totalSize = 0;
            byte[] data = new byte[READ_DATA_SIZE];
            while ((nRead = is.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
                totalSize += nRead;
            }
            result = true;

            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_CAPTURE_SCREEN_IMAGE)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, infoDirName)
                            .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, imageFile)
                            .put(totalSize)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_INFO);

            process.destroy();
        } catch(IOException e1) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_CAPTURE_SCREEN_IMAGE_ERROR)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, infoDirName)
                            .make(), LogConstants.LOG_LEVEL_WARN);
        }

        setPermissions(imageFile, "rw-rw-r--");
        return result;
    }

    /**
     * Collects system resource info by system command and saves the info file to volatile memory.
     *
     * @param infoDirName directory name to save the info files
     * @return true: success, false: failure
     */
    private boolean collectSystemResourceInfo(String infoDirName, boolean isShipment) {
        String dataPath = INFO_COLLECTION_ROOT_PATH + infoDirName + SUBDIR_NAME_FOR_RESOURCE;

        boolean result = false;
        result |= getSystemInfo("/system/bin/dumpsys SurfaceFlinger", dataPath + "surface_flinger.txt");
        result |= getSystemInfo("/system/bin/dumpsys activity activities", dataPath + "activities.txt");
        result |= getSystemInfo("/system/bin/dumpsys activity top", dataPath + "activity_top.txt");
        if (!isShipment) {
            result |= getSystemInfo("/system/bin/dumpsys wifi", dataPath + "wifi.txt");
        }
        result |= getSystemInfo("/system/bin/cat /proc/zoneinfo", dataPath + "proc_zoneinfo.txt");
        result |= getSystemInfo("/system/bin/cat /proc/modules", dataPath + "proc_modules.txt");
        result |= getSystemInfo("/system/bin/cat /proc/iomem", dataPath + "proc_iomem.txt");
        result |= getSystemInfo("/system/bin/cat /proc/meminfo", dataPath + "proc_meminfo.txt");
        result |= getSystemInfo("/system/bin/cat /proc/pagetypeinfo", dataPath + "proc_pagetypeinfo.txt");
        result |= getSystemInfo("/system/bin/cat /proc/wakeup_sources", dataPath + "proc_wakeupsources.txt");
        result |= getSystemInfo("/system/bin/cat /proc/interrupts", dataPath + "proc_interrupts.txt");
        result |= getSystemInfo("/system/bin/df -ah", dataPath + "df.txt");

        return result;
    }

    /**
     * Collects dropbox entrys and saves to volatile memory.
     *
     * @param infoDirName directory name to save files
     * @return true: success, false: failure
     */
    private boolean getDropbox(String infoDirName) {
        boolean result = true;
        long time = 0;
        String dir = INFO_COLLECTION_ROOT_PATH + infoDirName + SUBDIR_NAME_FOR_DROPBOX;
        DropBoxManager dropBox = mContext.getSystemService(DropBoxManager.class);
        File infoDir = new File(dir);
        if (!infoDir.exists()) {
            infoDir.mkdir();
        }
        int num = 0;
        byte[] buffer = new byte[4096];
        DropBoxManager.Entry entry;
        while ((entry = dropBox.getNextEntry(null, time)) != null) {
            time = entry.getTimeMillis();
            String str = entry.getTag() + "_" + entry.getTimeMillis();
            File file = new File(infoDir, str);
            try (FileOutputStream foutput = new FileOutputStream(file);
                    OutputStream output = new BufferedOutputStream(foutput);
                    InputStream input = entry.getInputStream()) {
                if (input != null) {
                    int read = 0;

                    long lastTrim = System.currentTimeMillis();
                    while (read < buffer.length) {
                        int n = input.read(buffer, read, buffer.length - read);
                        if (n <= 0) {
                            break;
                        }
                        read += n;
                    }

                    do {
                        output.write(buffer, 0, read);
                        long now = System.currentTimeMillis();
                        if (now - lastTrim > 30 * 1000) {
                            lastTrim = now;
                        }

                        read = input.read(buffer);
                        if (read <= 0) {
                            FileUtils.sync(foutput);
                            output.close();  // Get a final size measurement
                        } else {
                            output.flush();  // So the size measurement is pseudo-reasonable
                        }
                    } while (read > 0);
                }
            } catch (IOException e) {
                result = false;
            }
            entry.close();
        }
        return result;
    }

    /**
     * Collects bluetooth (BTSnoop, ...) logs and saves to volatile memory.
     *
     * @param infoDirName directory name to save files
     * @return true: success, false: failure
     */
    private boolean getBTLogs(String infoDirName) {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_GET_BT_LOG)
                        .make(), LogConstants.LOG_LEVEL_INFO);
        String dir = INFO_COLLECTION_ROOT_PATH + infoDirName + SUBDIR_NAME_FOR_BLUETOOTH;

        try {
            File dstPath = new File(dir);
            if (!dstPath.exists()) {
                dstPath.mkdir();
            }

            if (!dstPath.exists()) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSC_GET_BT_LOG_DSTDIR_ERROR)
                                .make(), LogConstants.LOG_LEVEL_ERROR);
                return false;
            }

            File srcPath = new File("/data/misc/bluetooth/logs");
            if (srcPath.exists()) {
                /// INFO: copy if exist
                ProcessBuilder processBuilder = new ProcessBuilder();
                processBuilder.command("/system/bin/cp", "-prf", srcPath.toString(), dstPath.toString());
                Process process = processBuilder.start();
                StringBuilder output = new StringBuilder();
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line + "\n");
                }

                int exitVal = process.waitFor();
                if (exitVal != 0) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                            new LogdogCyclicData(LogConstants.LOGID_LSC_GET_BT_LOG_CP_ERROR)
                                    .make(), LogConstants.LOG_LEVEL_ERROR);
                    return false;
                }
            }
        }
        catch (InterruptedException e) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_GET_BT_LOG_EXC_ERROR)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, e.toString())
                            .make(), LogConstants.LOG_LEVEL_ERROR);
            Thread.currentThread().interrupt();
            return false;
        }
        catch (IOException|SecurityException e) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_GET_BT_LOG_EXC_ERROR)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, e.toString())
                            .make(), LogConstants.LOG_LEVEL_ERROR);
            return false;
        }

        return true;
    }

    private boolean getWFLogs(String infoDirName) {
        String dir = INFO_COLLECTION_ROOT_PATH + infoDirName + SUBDIR_NAME_FOR_WIFI;

        try {
            File dstPath = new File(dir);
            if (!dstPath.exists()) {
                dstPath.mkdir();
            }
            if (!dstPath.exists()) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_DST_PATH_NOT_FOUND_ERR)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, dir)
                        .make(), LogConstants.LOG_LEVEL_ERROR);
                return false;
            }
            File srcPath = new File("/data/misc/wifi/WifiConfigStore.xml");
            if (srcPath.exists()) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_SRC_PATH_EXISTS)
                        .make(), LogConstants.LOG_LEVEL_DEBUG);
                ProcessBuilder processBuilder = new ProcessBuilder();
                processBuilder.command("/system/bin/cp", "-prf", srcPath.toString(), dstPath.toString());
                Process process = processBuilder.start();
                StringBuilder output = new StringBuilder();
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line + "\n");
                }
                int exitVal = process.waitFor();
                if (exitVal != 0) {
                    return false;
                }
            }
        }
        catch (InterruptedException e) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_WIFI_LOG_EXCEPTION)
                    .put(LogConstants.LOG_STRING_MAX_LENGTH, e.toString())
                    .make(), LogConstants.LOG_LEVEL_ERROR);
            Thread.currentThread().interrupt();
            return false;
        }
        catch (IOException|SecurityException e) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSC_WIFI_LOG_EXCEPTION)
                    .put(LogConstants.LOG_STRING_MAX_LENGTH, e.toString())
                    .make(), LogConstants.LOG_LEVEL_ERROR);
            return false;
        }

        return true;
    }

    /**
     * Save build serial number saves the result to the file
     *
     * @param infoDirName directory name to save the info files
     * @return true: success, false: failure
     */
    private boolean getSerialNo(String infoDirName) {
        boolean result = false;
        String serialNo = Build.getSerial();
        String filePath = INFO_COLLECTION_ROOT_PATH + infoDirName + "/serialno";

        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            byte[] mybytes = serialNo.getBytes();
            fos.write(mybytes);
            result = true;
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_GET_SERIALNO)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, serialNo)
                            .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, filePath)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_INFO);
        } catch(IOException e1) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_GET_SERIALNO_ERROR)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, serialNo)
                            .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, filePath)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_ERROR);
        }
        setPermissions(filePath, "rw-rw-r--");
        return result;
    }

    /**
     * Executes a system command and saves the result to the file
     *
     * @param command
     * @param filePath
     * @return true: success, false: failure
     */
    private boolean getSystemInfo(String command, String filePath) {
        boolean result = false;
        try (FileOutputStream buffer = new FileOutputStream(filePath)) {
            Runtime runtime = Runtime.getRuntime();
            Process process = runtime.exec(command);
            InputStream is = process.getInputStream();

            int nRead;
            byte[] data = new byte[READ_DATA_SIZE];
            int totalSize = 0;
            while ((nRead = is.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
                totalSize += nRead;
            }
            result = true;

            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_GET_SYSTEM_INFO)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, command)
                            .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, filePath)
                            .put(totalSize)
                            .put(result)
                            .make(), LogConstants.LOG_LEVEL_INFO);
            process.destroy();
        } catch(IOException e1) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSC_GET_SYSTEM_INFO_ERROR)
                            .put(LogConstants.LOG_STRING_MAX_LENGTH, command)
                            .put(LogConstants.LOG_PATH_STRING_MAX_LENGTH, filePath)
                            .make(), LogConstants.LOG_LEVEL_ERROR);
        }

        setPermissions(filePath, "rw-rw-r--");
        return result;
    }

    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    // Definition of native methods
    /////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    private native int nativeInitNativeService(boolean isSystemReset, boolean needsCallback);
    private native int nativeRequestBackup(int triggerKind, int outputKind, int priority, boolean isInterrupt, String tagString);
    private native int nativeBackupEventLog();
    private native int nativeRequestScreenshot(int outputKind);
    private native int nativeNotifyTimeUpdate();
    private native int nativeNotifyCollectedInfo(int requestNo, String infoDirName);
    private native int nativeNotifyPinRulesetResult(boolean open, boolean result);
    private native int nativeSetExtLoggingEnabled(boolean enabled);
    private native int nativeGetExtLoggingEnabled();
    private native int nativeStartWatchingDaemonState();
}
