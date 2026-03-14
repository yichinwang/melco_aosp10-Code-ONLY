/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.logdogservice;

import java.io.File;
import java.util.List;
import java.util.ArrayList;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogDiagNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogDiagService;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogFileCollection;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogFileCollectionNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogLogRequest;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogService;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogFileCollectionManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

/**
 * Background service controlling communication between Diag application and Logdog daemon
 */
public class LogdogService extends Service {

    /**
     * Context
     */
    private Context mContext;

    /**
     * List of callbacks for ILogdogService
     */
    private RemoteCallbackList<ILogdogNotificationListener> mListeners
            = new RemoteCallbackList<>();

    /**
     * List of callbacks for ILogdogDiagService
     */
    private RemoteCallbackList<ILogdogDiagNotificationListener> mDiagListeners
            = new RemoteCallbackList<>();

    /**
     * List of remember subdirectories under LOG_COLLECTION_PATH.
     */
    private List<String> mFileCollectionDirList = new ArrayList<>();

    private Handler mHandler;
    private IBinder mExtSrvBinder;
    private ServiceConnection mExtSrvConnection;
    private IBinder mVehiclePowerBinder;

    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            initExtSrvManager(esmBinder);
        }
    };

    /**
     * Receives notifications from vehicle power service.
     * Called on a background thread.
     */
    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
        new IVehiclePowerServiceListener.Stub() {
            @Override
            public void onAppStart() {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPSTART_START)
                        .make(), LogConstants.LOG_LEVEL_INFO);
                try {
                    VehiclePowerServiceManager.getInstance().startComplete(
                        LogdogService.class.getCanonicalName());
                } catch (IllegalStateException | RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPSTART_EXCEPTION)
                            .make(), LogConstants.LOG_LEVEL_WARN);
                }
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPSTART_FINISH)
                        .make(), LogConstants.LOG_LEVEL_INFO);
            }

            @Override
            public void onAppRestart() {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPRESTART_START)
                        .make(), LogConstants.LOG_LEVEL_INFO);
                try {
                    VehiclePowerServiceManager.getInstance().restartCompleteEfw(
                        LogdogService.class.getCanonicalName());
                } catch (IllegalStateException | RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPRESTART_EXCEPTION)
                            .make(), LogConstants.LOG_LEVEL_WARN);
                }
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPRESTART_FINISH)
                        .make(), LogConstants.LOG_LEVEL_INFO);
            }

            @Override
            public void onAppStop() {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPSTOP_START)
                        .make(), LogConstants.LOG_LEVEL_INFO);
                try {
                    VehiclePowerServiceManager.getInstance().stopCompleteEfw(LogdogService.class.getCanonicalName());
                } catch (IllegalStateException | RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPSTOP_EXCEPTION)
                            .make(), LogConstants.LOG_LEVEL_WARN);
                }
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPSTOP_FINISH)
                        .make(), LogConstants.LOG_LEVEL_INFO);
            }

            @Override
            public void onAppResume() {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPRESUME_START)
                        .make(), LogConstants.LOG_LEVEL_INFO);
                try {
                    VehiclePowerServiceManager.getInstance().resumeCompleteEfw(
                        LogdogService.class.getCanonicalName());
                } catch (IllegalStateException | RemoteException e) {
                    LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPRESUME_EXCEPTION)
                            .make(), LogConstants.LOG_LEVEL_WARN);
                }
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSV_ONAPPRESUME_FINISH)
                        .make(), LogConstants.LOG_LEVEL_INFO);
            }
        };

    public void initVehiclePowerManager() {
        if (mVehiclePowerBinder != null) {
            // nothing todo
            return;
        }

        try {
            mVehiclePowerBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
        } catch (IllegalStateException e) {
            // wait setBinder() first
        }
        if (mVehiclePowerBinder != null) {
            try {
                mVehiclePowerBinder.linkToDeath(new IBinder.DeathRecipient() {
                    @Override
                    public void binderDied() {
                        mVehiclePowerBinder.unlinkToDeath(this, 0);
                        mVehiclePowerBinder = null;
                        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                                new LogdogCyclicData(LogConstants.LOGID_LSV_ONBINDERVPSDIED),
                                LogConstants.LOG_LEVEL_INFO);
                        initVehiclePowerManager();
                    }
                }, 0);
            } catch (RemoteException e) {
                mVehiclePowerBinder = null;
            }
        }

        if (mVehiclePowerBinder == null) {
            try {
                mHandler.postDelayed(new Runnable() {
                    public void run() {
                        initVehiclePowerManager();
                    }
                }, 1000);
            } catch (Exception e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSV_ONBINDERVPSEXCEPTIONPOSTDELAYED),
                        LogConstants.LOG_LEVEL_ERROR);
            }
        } else {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSV_ONBINDERVPSSET),
                    LogConstants.LOG_LEVEL_INFO);
            VehiclePowerServiceManager.setBinder(mVehiclePowerBinder);
            try {
                VehiclePowerServiceManager.getInstance().subscribeFWService(mVehiclePowerServiceListener,
                        LogdogService.class.getCanonicalName());
            } catch (IllegalStateException | RemoteException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSV_ON_START_COMMAND_EXCEPTION),
                                LogConstants.LOG_LEVEL_WARN);

                e.printStackTrace();
            }
        }
    }

    public void initExtSrvManager(IBinder esmBinder) {
        if (mExtSrvBinder != null) {
            // nothing todo
            return;
        }

        mExtSrvBinder = esmBinder;
        if (mExtSrvBinder != null) {
            try {
                mExtSrvBinder.linkToDeath(new IBinder.DeathRecipient() {
                    @Override
                    public void binderDied() {
                        mExtSrvBinder.unlinkToDeath(this, 0);
                        mExtSrvBinder = null;
                        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                                new LogdogCyclicData(LogConstants.LOGID_LSV_ONBINDERESMDIED),
                                LogConstants.LOG_LEVEL_INFO);
                        connectExtSrvManager();
                    }
                }, 0);
            } catch (RemoteException e) {
                mExtSrvBinder = null;
            }
        }

        if (mExtSrvBinder == null) {
            try {
                mHandler.postDelayed(new Runnable() {
                    public void run() {
                        connectExtSrvManager();
                    }
                }, 1000);
            } catch (Exception e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSV_ONBINDERESMEXCEPTIONPOSTDELAYED),
                        LogConstants.LOG_LEVEL_ERROR);
            }
        } else {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSV_ONBINDERESMSET),
                    LogConstants.LOG_LEVEL_INFO);
            ExtSrvManager.setBinder(mExtSrvBinder);
            try {
                // Registration in ESM
                ExtSrvManager.getInstance().addService(Const.LOGDOG_SERVICE, mBinder);
                // Registration of ILogdogDiagService implementation in ESM
                ExtSrvManager.getInstance().addService(Const.LOGDOG_DIAG_SERVICE, mDiagBinder);
                // Registration of LogdogLogRequestBinder in ESM
                ExtSrvManager.getInstance().addService(Const.LOGDOG_LOG_REQUEST_SERVICE, mLogRequestBinder);
                // Registration of LogdogFileCollectionBinder in ESM
                ExtSrvManager.getInstance().addService(Const.LOGDOG_FILE_COLLECTION_SERVICE, mFileCollectionBinder);
            } catch (IllegalStateException | IllegalArgumentException e) {
                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LSV_ONBINDERESMEXCEPTIONILLEGALSTATE),
                        LogConstants.LOG_LEVEL_ERROR);
            }

            LogdogServicePopup.getInstance().initPopupManager();
            initVehiclePowerManager();
        }
    }

    public void connectExtSrvManager() {
        if (mExtSrvConnection != null) {
            unbindService(mExtSrvConnection);
            mExtSrvConnection = null;
        }

        ServiceConnection connection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder esmBinder) {
                initExtSrvManager(esmBinder);
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
            }
        };
        Intent esmIntent = new Intent();
        esmIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        if (bindService(esmIntent, connection, BIND_AUTO_CREATE)) {
            mExtSrvConnection = connection;
        }
    }

    /**
     * Called when the service is started.<br/>
     * Vehicle Power Service calls startService() after receiving LOCKED_BOOT_COMPLETED.<br/>
     * Register own VehiclePowerServiceListener with VehiclePowerService.<br/>
     * If the service restarts after killed by the system, intent can be null which poses no problem.
     *
     * @param intent [in] intent
     * @param flags [in] flags
     * @param startId [in] start ID
     * @return behavior on restart
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String strIntent = String.valueOf(intent);

        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSV_ON_START_COMMAND)
                        .put(LogConstants.LOG_STRING_MAX_LENGTH, strIntent)
                        .put(flags)
                        .put(startId)
                        .make(), LogConstants.LOG_LEVEL_INFO);

        if ((intent != null) && (intent.getExtras() != null)) {
            // Sets FirstTimeInitialized flag of ServiceController true
            LogdogServiceController.getInstance().setIsSystemReset();

            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            initExtSrvManager(esmBinder);
        }

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }


    @Override
    public void onCreate() {
        super.onCreate();
        mHandler = new Handler();

        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES,
                null);

        connectExtSrvManager();
    }


    @Override
    public void onDestroy() {
        unregisterReceiver(mExtSrvMgnBroadcastReceiver);
        super.onDestroy();
    }

    /**
     * Called when the service is bound.
     *
     * @param intent [in] intent
     */
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /**
     * Constructor<br/>
     * 1. Saves the current context.<br/>
     * 2. Starts and initializes the LogdogServiceController.<br/>
     * 3. Notifies Logdog daemon of the time update.<br/>
     */
    public LogdogService() {
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).initialize();
        LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                new LogdogCyclicData(LogConstants.LOGID_LSV_CONSTRUCTOR),
                LogConstants.LOG_LEVEL_INFO);

        mContext = this;
        LogdogServiceController.getInstance().initLogdogServiceController(mContext);
        LogdogServiceController.getInstance().notifyTimeUpdate();

        initFileCollectionDirList();
    }

    /**
     * Remember subdirectories under LOG_COLLECTION_PATH.
     */
    private void initFileCollectionDirList() {
        String collectionPath = LogdogFileCollectionManager.LOG_COLLECTION_PATH;
        File f = new File(collectionPath);
        File[] files = f.listFiles();

        if (files == null) {
            LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                    new LogdogCyclicData(LogConstants.LOGID_LSV_CONSTRUCTOR_WARN)
                            .make(), LogConstants.LOG_LEVEL_WARN);
            return;
        }

        for (File inFile : files) {
            if (inFile.isDirectory()) {
                mFileCollectionDirList.add(inFile.getName());

                LogdogCyclic.getInstance(LogConstants.LOGDOG_FID).write(
                        new LogdogCyclicData(LogConstants.LOGID_LFCM_CONSTRUCTOR_TRACE)
                                .put(LogConstants.LOG_STRING_MAX_LENGTH, inFile.getName())
                                .make(), LogConstants.LOG_LEVEL_DEBUG);
            }
        }
    }

    /**
     * Binder implementing ILogdogService
     */
    private final ILogdogService.Stub mBinder = new ILogdogService.Stub() {

        /**
         * Requests for registering the listener.
         *
         * @param listener [in] callback
         * @return true on success, false on failure
         * @throws RemoteException on AIDL error
         */
        @Override
        public boolean registerListener(ILogdogNotificationListener listener) throws RemoteException {
            LogdogServiceController.getInstance().setListener(mListeners);
            return mListeners.register(listener);
        }

        /**
         * Requests for unregistering the listener.
         *
         * @param listener [in] callback
         * @return true on success, false on failure
         * @throws RemoteException on AIDL error
         */
        @Override
        public boolean unregisterListener(ILogdogNotificationListener listener) throws RemoteException {
            return mListeners.unregister(listener);
        }

        /**
         * Requests for log backup [I/F for Diag]
         *
         * @param outputKind [in] Output media type for backup request
         * @throws RemoteException Service connection error
         */
        @Override
        public void requestBackup(int outputKind) throws RemoteException {
            LogdogServiceController.getInstance().requestBackup(outputKind);
        }

        /**
         * Requests for capturing screenshot [I/F for Diag]
         *
         * @param outputKind [in] Output media type for screenshot
         * @throws RemoteException Service connection error
         */
        @Override
        public void requestScreenshot(int outputKind) throws RemoteException {
            LogdogServiceController.getInstance().requestScreenshot(outputKind);
        }

        /**
         * Notifies the service of configuration change [I/F for Diag]
         *
         * @param configKind [in] Logdog configuration type
         * @throws RemoteException Service connection error
         * @deprecated This feature has been deprecated
         */
        @Override
        @Deprecated
        public void notifyConfigChange(String configKind) throws RemoteException {
            // Deprecated: no operation
        }

        /**
         * Sets External Logging enabled [I/F for Diag]
         *
         * @param enabled [in] External Logging enabled
         */
        @Override
        public void setExtLoggingEnabled(boolean enabled) throws RemoteException {
            LogdogServiceController.getInstance().setExtLoggingEnabled(enabled);
        }

        /**
         * Gets External Logging enabled value [I/F for Diag]
         */
        @Override
        public void getExtLoggingEnabled() throws RemoteException {
            LogdogServiceController.getInstance().getExtLoggingEnabled();
        }
    };

    /**
     * Binder implementing ILogdogDiagService
     */
    private final ILogdogDiagService.Stub mDiagBinder = new ILogdogDiagService.Stub() {

        /**
         * Requests for registering the listener.
         *
         * @param listener [in] callback
         * @return true on success, false on failure
         * @throws RemoteException on AIDL error
         */
        @Override
        public boolean registerListener(ILogdogDiagNotificationListener listener) throws RemoteException {
            LogdogServiceController.getInstance().setDiagListener(mDiagListeners);
            return mDiagListeners.register(listener);
        }

        /**
         * Requests for unregistering the listener.
         *
         * @param listener [in] callback
         * @return true on success, false on failure
         * @throws RemoteException on AIDL error
         */
        @Override
        public boolean unregisterListener(ILogdogDiagNotificationListener listener) throws RemoteException {
            return mDiagListeners.unregister(listener);
        }

        /**
         * Requests for dumping snapshot log [I/F for Diag]
         *
         * @param outputKind [in] Output media type for snapshot log request
         * @throws RemoteException Service connection error
         */
        @Override
        public void requestSnapshotLog(int outputKind, int priority, boolean isInterrupt, String tag) throws RemoteException {
            LogdogServiceController.getInstance().requestSnapshotLog(outputKind, priority, isInterrupt, tag);
        }

        /**
         * Requests for capturing screen image [I/F for Diag]
         *
         * @param outputKind [in] Output media type for screen capture
         * @throws RemoteException Service connection error
         */
        @Override
        public void requestScreenCapture(int outputKind) throws RemoteException {
            LogdogServiceController.getInstance().requestScreenCapture(outputKind);
        }

        /**
         * Sets External Logging enabled [I/F for Diag]
         *
         * @param enabled [in] External Logging enabled
         */
        @Override
        public void setExtLoggingEnabled(boolean enabled) throws RemoteException {
            LogdogServiceController.getInstance().setExtLoggingEnabled(enabled);
        }

        /**
         * Gets External Logging enabled value [I/F for Diag]
         */
        @Override
        public void getExtLoggingEnabled() throws RemoteException {
            LogdogServiceController.getInstance().getExtLoggingEnabled();
        }
    };

    /**
     * Binder implementing ILogdogFileCollection
     */
    private ILogdogFileCollection.Stub mFileCollectionBinder = new ILogdogFileCollection.Stub() {

        /**
         * Requests for registering the listener.<br>
         *     Other than management directory names, the registerListener() request is discarded.
         *
         * @param listener [in] callback
         * @param appDirName [in] file collection directory name of client
         * @return id of client (value >= 0) is success, CLIENTID_INVALID on failure
         * @throws RemoteException on AIDL error
         */
        @Override
        public synchronized int registerListener(ILogdogFileCollectionNotificationListener listener, String appDirName) throws RemoteException {
            if (!mFileCollectionDirList.contains(appDirName)) {
                return LogdogServiceController.CLIENTID_INVALID;
            }

            return LogdogServiceController.getInstance().addFileCollectionListener(listener, appDirName);
        }

        /**
         * Requests for unregistering the listener.
         *
         * @param listener [in] callback
         * @param clientid [in] id of client
         * @return true on success, false on failure
         * @throws RemoteException on AIDL error
         */
        @Override
        public boolean unregisterListener(ILogdogFileCollectionNotificationListener listener, int clientid) throws RemoteException {
            return LogdogServiceController.getInstance().removeFileCollectionListener(listener, clientid);
        }

        /**
         * Notification that logging is complete by Client [I/F for ILogdogFileCollection]
         *
         * @param clientid [in] id of client
         * @param backupid [in] ID identifying each backup execution
         */
        @Override
        public void notifyLoggingComplete(int clientid, int backupid) throws RemoteException {
            LogdogServiceController.getInstance().notifyLoggingComplete(clientid, backupid);
        }
    };

    /**
     * Binder implementing ILogdogLogRequest
     */
    private ILogdogLogRequest.Stub mLogRequestBinder = new ILogdogLogRequest.Stub() {

        /**
         * Requests for Snapshot Log [I/F for ISM]
         *
         * @param outputSink [in] Output media type for saving snapshot log
         * @param priority [in] priority in which log acquisition will be processed (PRIORITY_RESET, PRIORITY_HIGH, PRIORITY_LOW)
         * @param isInterrupt [in] true: current log processing will be interrupted with this request (only effective if priority = RESET)
         * @param tag [in] System Reset Factor to be used as a postfix of the Snapshot Log file name
         */
        @Override
        public void requestSnapshotLog(int outputSink, int priority, boolean isInterrupt, String tag) throws RemoteException {
            LogdogServiceController.getInstance().requestSnapshotLog(outputSink, priority, isInterrupt, tag);
        }

        /**
         * Request for store EventLog to eMMC [I/F for ISM]
         */
        @Override
        public void backupEventLog() throws RemoteException {
            LogdogServiceController.getInstance().backupEventLog();
        }
    };
}
