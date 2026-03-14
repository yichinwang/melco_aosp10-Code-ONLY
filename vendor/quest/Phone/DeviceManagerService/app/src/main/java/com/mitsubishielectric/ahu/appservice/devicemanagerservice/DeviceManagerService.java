/**
 * @file        DeviceManagerService.java
 * @brief       This file connects HMI to service and vice versa.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerData;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceImpl;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.LastModeTimer;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DevicePowerManager;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;

/**
 * @brief This class performs Service to HMI communication and vice versa.
 */
public class DeviceManagerService extends Service {

    /**
     * A reboot action intent for Extended Service Manager. Should be used for
     * registration broadcast receiver of Extended Service Manager reboot event
     */
    public static final String ESM_REBOOT_ACTION_INTENT =
            "com.mitsubishielectric.ahu.fw.ExtSrvMngService.ExtSrvMngServiceReboot";

    /**
     * A permission that a receiver must hold in order to be able to receive specific Melco intents
     */
    public static final String ACCESS_MELCO_SERVICES
            = "com.mitsubishielectric.ahu.fw.ACCESS_MELCO_SERVICES";

    /**
     * Use this package for binding to {@link ESM_SERVICE}
     *
     * @see com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager
     */
    public static final String ESM_PACKAGE = "com.mitsubishielectric.ahu.efw.lib.extendedservicemanager";

    /**
     * Use with extendedservicemanager.setBinder
     * to retrieve a IBinder object of the Extended Service Manager from incoming intent
     * @see com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager
     */
    public static final String ESM_SERVICE = ESM_PACKAGE + ".ExtSrvMngService";

    /**
     * @brief Class name of Device Manager Service
     */
    public static final String DEVICE_MANAGER_SERVICE
            = "com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService";

    /**
     * Integer constants to identify OnStartCommand
     */
    public static final int ON_START_COMMAND = 0;

    /**
     * Key for storing OnStartCommand code value
     */
    public static final String KEY_CODE_START_COMMAND = "KEY_CODE_START_COMMAND";

    /**
     * Flag used in displayApkVersion method.
     * used as a parameter for getPackageInfo() method.
     */
    private static final int PACKAGE_INFO_DEFAULT_FLAG = 0;

    /**
     * Integer constant to specify default flag
     */
    private static final int DEFAULT_FLAG = 0;

    /**
     * Integer constant to specify default start id
     */
    private static final int DEFAULT_START_ID = 0;

    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnStartCommandHandler mOnStartCommandHandler;

    /**
     * This object interacts with HMI.
     */
    private DeviceManagerServiceImpl mDmsInterfaceImpl;

    /**
     * Object declaration to handle vehicle power manager related functions
     */
    private DevicePowerManager mDevicePowerManager;

    /**
     * Object declaration for logdog service log
     */
    private ServiceLog mServiceLog;

    /**
     * Flag to check service already bounded/started or not Instance.
     */
    private boolean mIsAlreadyBind = false;

    /**
     * Object declaration for logdog log
     */
    private LogUtility mLogUtility;

    /**
     * Instance of context
     */
    private Context mContext;

    /**
     * Boolean to denote popup intent status.
     */
    private boolean mHasIntent = true;

    /**
     * Object declaration to handle last mode timer related functions
     */
    private LastModeTimer mLastModeTimer;

    /**
     * Handler system last mode timer
     */
    private Handler mLastModeTimerHandler = new Handler();

    /**
     * Runnable instance for last mode timer
     */
    private Runnable mLastModeTimerRunnable;


    /**
     * @brief Receiver class used to handle broadcasts from external service.
     */
    private BroadcastReceiver  mEsmCrashBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            fwServiceCrashReceiver(intent);
            TraceLog.exitLog();
        }
    };


    /**
     * @brief Receives the broadcast requests for register extended service manager.
     */
    private final BroadcastReceiver mEsmBroadcastReceiver = new BroadcastReceiver() {
        /**
         * @brief Method receives ExtSrvMngServiceReboot event.
         * @param context : The Context in which the receiver is running.
         * @param intent : The Intent being received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "receiving mExtSrvMgnBroadcastReceiver");
            mLogUtility = LogUtility.getLogUtilityInstance(DeviceManagerServiceLogIds
                    .DEV_MGR_SRV_BROADCAST_RECEIVER_ON_RECEIVE);
            registerToExtendedServiceManager(intent);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Member variable for the instance of external input key service connection.
     */
    private ServiceConnection mExtSrvMgrConnection = new ServiceConnection() {

        /**
         * @brief This method is called when the the external input key service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "DeviceManagerService mExtSrvMgrConnection onServiceConnected");
            mLogUtility.info(DeviceManagerServiceLogIds.DM_SRV_BIND_ESM_SRV_MNGR_SRV_CONNECTED);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "extended service Connected");
            ExtSrvManager.setBinder(service);
            initialiseDevicePowerManager();
            if (!mHasIntent) { // boolean is used to check and reconnect device after killing device manager service
                mDmsInterfaceImpl.initializeOnExtServiceConnection();
                mHasIntent = true;
            }
            connectToVehicleConfigManager();
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the external input key service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "DeviceManagerService mExtSrvMgrConnection onServiceDisconnected");
            mLogUtility.info(DeviceManagerServiceLogIds.DM_SRV_BIND_ESM_SRV_MNGR_SRV_DISCONNECTED);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Constructor.
     */
    public DeviceManagerService() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID);
        mOnStartCommandHandler = new OnStartCommandHandler(this);
        TraceLog.exitLog();
    }

    /**
     * @breif Method to register ExtendedServiceManager.
     * @param intent : Intent being received
     */
    public void registerToExtendedServiceManager(Intent intent) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "registerToExtendedServiceManager");
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_REGISTER_TO_EXT_SRV_MGR,
                "registerToExtendedServiceManager");
        if (intent != null && intent.getExtras() != null) {
            mHasIntent = true;
            IBinder esmBinder = intent.getExtras().getBinder(ESM_SERVICE);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "intent has ESM_SERVICE");
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "registerToExtendedServiceManager > getExtras not null");
            if (esmBinder != null) {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "registerToExtendedServiceManager > esmBinder not null");
                ExtSrvManager.setBinder(esmBinder);
                initialiseDevicePowerManager();
                connectToVehicleConfigManager();
                mDmsInterfaceImpl.initializeOnExtServiceConnection();
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "esmBinder is null");
                mLogUtility.warn(DeviceManagerServiceLogIds.DMS_RTESM_ESM_BINDER_NULL);
            }
        } else {
            mHasIntent = false;
            bindExtendedService();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Intent is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.DMS_RTESM_INTENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.DM_SRV_BIND_ESM_SRV_MNGR);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Binding Exteneded service");
        Intent intentExtService = new Intent(Const.ESM_PACKAGE);
        intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        if (getApplicationContext().bindService(intentExtService, mExtSrvMgrConnection,
                Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "Extended service binding success");
        } else {
            TraceLog.log(Log.ERROR, DeviceServiceConstants.TAG,
                    "Extended service binding failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method initialises ConnectionPolicyManager object
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.entryLog();
        mContext = getApplicationContext();
        mDmsInterfaceImpl = new DeviceManagerServiceImpl(mContext);
        mServiceLog = new ServiceLog(LogUtility.DEV_MGR_SRV_FUNCTION_ID, DeviceManagerService.class.getSimpleName());
        mServiceLog.logOnCreate();
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES, null);
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_ON_CREATE,
                "DeviceManager service onCreate");
        registerEsmFwReceiver();
        mLastModeTimer = LastModeTimer.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to initialise DevicePowermanager and subscribes its callbacks
     */
    private void initialiseDevicePowerManager() {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_INIT_DEVICE_POWER_MGR,
                "DeviceManager initialiseDevicePowerManager");
        mDevicePowerManager = DevicePowerManager.getInstance();
        mDevicePowerManager.init();
        mDevicePowerManager.subscribe(new DevicePowerServiceManager());
        mDevicePowerManager.notifyStartComplete();
        TraceLog.exitLog();
    }

    /**
     * @brief This method returns the binder object for HMI to service communication.
     * @param intent : intent with bind request.
     * @return binder : service object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_ON_BIND,
                "DeviceManager onBind");
        initDeviceManagerServiceStartup(null);
        TraceLog.exitLog();
        return mDmsInterfaceImpl;
    }

    /**
     * @brief Intent filters are unregistered when not needed.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        mServiceLog.logOnDestroy();
        if (mDmsInterfaceImpl != null) {
            mDmsInterfaceImpl.releaseResources();
            mDmsInterfaceImpl.onDestroy();
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_ON_DESTROY,
                    "DeviceManager onDestroy");
        }
        unRegisterEsmFwReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief The method is called when service is started.
     * @param   intent intent
     * @param   flags Additional data about this start request
     * @param   startId A unique integer representing this specific request to start.
     * @return The return value indicates what semantics the system should use for
     *          the service's current started state.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        TraceLog.entryLog();
        displayApkVersion();

        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                "mIsAlreadyBind - onStartCommand" + mIsAlreadyBind);
        initDeviceManagerServiceStartup(intent);
        super.onStartCommand(intent, flags, startId);
        TraceLog.exitLog();
        return START_STICKY;
    }


    /**
     * @brief This method to register ESM FwService Receiver.
     */
    private void registerEsmFwReceiver() {
        TraceLog.entryLog();

        IntentFilter intent = new IntentFilter();
        intent.addAction(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        mContext.registerReceiver(mEsmCrashBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES,
                null);
        TraceLog.exitLog();
    }

    /**
     * @brief This method to unregister ESM FwService Receiver.
     */
    private void unRegisterEsmFwReceiver() {
        TraceLog.entryLog();
        if (mEsmCrashBroadcastReceiver != null) {
            mContext.unregisterReceiver(mEsmCrashBroadcastReceiver);
        } else {
            TraceLog.log(DeviceServiceConstants.TAG, "mEsmCrashBroadcastReceiver object is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to receives FW app crash intent
     * @param intent : intent
     */
    private void fwServiceCrashReceiver(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            Bundle bundle = intent.getExtras();
            IBinder binder;
            if (bundle != null) {
                if (intent.hasExtra(Const.ESM_SERVICE)) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "intent has ESM_SERVICE");
                    mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.ESM_SERVICE);
                    binder = bundle.getBinder(Const.ESM_SERVICE);
                    ExtSrvManager.setBinder(binder);
                    initialiseDevicePowerManager();
                    mDmsInterfaceImpl.initializeOnExtServiceConnection();
                }

                if (intent.hasExtra(Const.VEHICLE_POWER_SERVICE)) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "intent has VEHICLE_POWER_SERVICE");
                    mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.VEHICLE_POWER_SERVICE);
                    binder = bundle.getBinder(Const.VEHICLE_POWER_SERVICE);
                    DevicePowerManager.getInstance().setVehicleBinder(binder);
                    initialiseDevicePowerManager();
                }

                if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                    TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "@@intent has VEHICLE_CONFIG_READER_SERVICE");
                    mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.VEHICLE_CONFIG_READER_SERVICE);
                    binder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                    VehicleConfigManager.setReaderBinder(binder);
                    connectToVehicleConfigManager();
                }

            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "bundle created : null");
                mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_FW_SRV_CRASH_RCVD_BUNDLE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Intent received: null");
            mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_FW_SRV_CRASH_RCVD_INTENT_NULL);
        }

    }

    /**
     * @brief This method reads the apk version name and writes it to Logcat.
     */
    private void displayApkVersion() {
        TraceLog.entryLog();
        try {
            PackageInfo packageInfo = this.getPackageManager().getPackageInfo(getPackageName(),
                    PACKAGE_INFO_DEFAULT_FLAG);
            String versionName = packageInfo.versionName;
            String packageName = packageInfo.packageName;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Version - " + packageName + " : "
                    + versionName);
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRVC_DISPLAY_APK_VERSION,
                    "DevMgrService displayApkVersion : " + packageName + " - " + versionName,
                    "DevMgrService displayApkVersion : " + packageName + " - " + versionName);
        } catch (PackageManager.NameNotFoundException e) {
            TraceLog.exceptionLog("Exception in displayApkVersion ", e);
            mLogUtility.error(DeviceManagerServiceLogIds.DEV_MGR_SRVC_DISPLAY_APK_VERSION_PKG_NOT_FOUND_EXCEPTION,
                    "DevMgrService displayApkVersion package not found exception : " + e.getMessage(),
                    "DevMgrService displayApkVersion package not found exception : " + e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called during startup initialization.
     * @param   intent intent
     */
    private synchronized void initDeviceManagerServiceStartup(Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            mServiceLog.logOnStartCommand();
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_ON_START_COMMAND,
                    "DeviceManager onStartCommand");

            // Handler for onStartCommand - Start
            HashMap<String, DeviceManagerData> hashMap = new HashMap<>();
            DeviceManagerData deviceManagerData = new DeviceManagerData();
            deviceManagerData.setStartCommandValues(intent, DEFAULT_FLAG, DEFAULT_START_ID);
            hashMap.put(KEY_CODE_START_COMMAND, deviceManagerData);
            mOnStartCommandHandler.sendMessage(
                    mOnStartCommandHandler.obtainMessage(ON_START_COMMAND, hashMap));
            // Handler for onStartCommand - End
        }
        if (!mIsAlreadyBind) {
            mIsAlreadyBind = true;
            //Rebind service after killing device manager service
            registerToExtendedServiceManager(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Connect to VehicleConfigManager
     */
    private void connectToVehicleConfigManager() {
        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRVC_CONNECTING_TO_VEHICLE_CONFIG);
        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connecting to the VehicleConfigManager");
        IBinder vehicleConfigReaderService = ExtSrvManager.getInstance().getService(
                Const.VEHICLE_CONFIG_READER_SERVICE);
        if (vehicleConfigReaderService == null) {
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRVC_COULD_NOT_CONNECT_TO_VEHICLE_CONFIG);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Could not connect to VehicleConfigManager");
            return;
        } else {
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRVC_CONNECTED_TO_VEHICLE_CONFIG);
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "Connected to the VehicleConfigManager");
        }
        VehicleConfigManager.setReaderBinder(vehicleConfigReaderService);
    }

    /**
     * @brief Class for handling vehicle power callbacks
     */
    private class DevicePowerServiceManager extends IVehiclePowerServiceListener.Stub {

        /**
         * @brief Callback called when the application starts
         * @throws RemoteException remote exception
         */
        @Override
        public void onAppStart() throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onAppStart() invoked");
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRVC_DEV_PWR_SRVC_MGR_ON_APP_START_INVOKED);
            //Start last mode timer with 5 sec
            startLastModeTimer(DeviceServiceConstants.FIVE_SECOND_DELAY);
            if (mDmsInterfaceImpl != null) {
                mDmsInterfaceImpl.setIgnitionStatus(DeviceConstants.TRUE);
                mDmsInterfaceImpl.handleOnAppEvents(true);
                //CACDF-7494 function called from onAppStart
                mDmsInterfaceImpl.insertDisconnectionsCountTable();
            } else {
                mLogUtility.warn(DeviceManagerServiceLogIds.DMS_OAS_MDMS_INTERFACE_IMPL_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Callback called when the application restarts
         * @throws RemoteException remote exception
         */
        @Override
        public void onAppRestart() throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onAppRestart() invoked");
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRVC_DEV_PWR_SRVC_MGR_ON_APP_RESTART_INVOKED);
            //Start last mode timer with 7.5 sec
            startLastModeTimer(DeviceServiceConstants.SEVEN_HALF_SECOND_DELAY);
            if (mDmsInterfaceImpl != null) {
                mDevicePowerManager.restartCompleteApp(DeviceManagerService.class.getCanonicalName());
                mDmsInterfaceImpl.setIgnitionStatus(DeviceConstants.TRUE);
                mDmsInterfaceImpl.handleOnAppEvents(true);
                //CACDF-7494 function called from onAppRestart
                mDmsInterfaceImpl.insertDisconnectionsCountTable();
            } else {
                mLogUtility.warn(DeviceManagerServiceLogIds.DMS_OAR_MDMS_INTERFACE_IMPL_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Callback called when the application stop
         * @throws RemoteException remote exception
         */
        @Override
        public void onAppStop() throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onAppStop() invoked");
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRVC_DEV_PWR_SRVC_MGR_ON_APP_STOP_INVOKED);
            try {
                if (mDmsInterfaceImpl != null) {
                    mDmsInterfaceImpl.setIgnitionStatus(DeviceConstants.FALSE);
                    mDmsInterfaceImpl.handleOnAppEvents(false);
                    mDmsInterfaceImpl.resetDisconnectionCount();
                }
            } catch (Exception e) {
                TraceLog.exceptionLog("Exception in onAppstop ", e);
                mLogUtility.error(DeviceManagerServiceLogIds
                        .DEV_MGR_SRV_ON_APP_STOP_EXCEPTION, e.getMessage());
            } finally {
                mDevicePowerManager.stopProcessingComplete();
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Callback called when the application resumes
         * @throws RemoteException remote exception
         */
        @Override
        public void onAppResume() throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "onAppResume() invoked");
            mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRVC_DEV_PWR_SRVC_MGR_ON_APP_RESUME_INVOKED,
                    "DevMgrService DevicePowerServiceManager onAppResume() invoked",
                    "DevMgrService DevicePowerServiceManager onAppResume() invoked");
            //Start last mode timer with 7.5 sec
            startLastModeTimer(DeviceServiceConstants.SEVEN_HALF_SECOND_DELAY);
            if (mDmsInterfaceImpl != null) {
                mDevicePowerManager.resumeCompleteApp(DeviceManagerService.class.getCanonicalName());
                mDmsInterfaceImpl.setIgnitionStatus(DeviceConstants.TRUE);
                mDmsInterfaceImpl.handleOnAppEvents(true);
                //CACDF-7494 function called from onAppRestart
                mDmsInterfaceImpl.insertDisconnectionsCountTable();
            } else {
                mLogUtility.warn(DeviceManagerServiceLogIds.DMS_OARE_MCONNECTION_POLICY_MANAGER_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Handler class to handle events from OnStartCommandHandler
     */
    private static class OnStartCommandHandler extends Handler {

        /**
         * WeakReference for DeviceManagerService instance
         */
        private final WeakReference<DeviceManagerService> mDeviceManagerService;

        /**
         * @brief Constructor
         * @param deviceManagerService : DeviceManagerService instance
         */
        public OnStartCommandHandler(DeviceManagerService deviceManagerService) {
            mDeviceManagerService = new WeakReference<>(deviceManagerService);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            DeviceManagerService deviceManagerServiceInstance = mDeviceManagerService.get();
            if (deviceManagerServiceInstance == null) {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG,
                        "deviceManagerService instance is null");
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "type = " + type);
            HashMap hashMap = (HashMap) msg.obj;
            if (type == ON_START_COMMAND) {
                deviceManagerServiceInstance.handleOnStartCommandHandler(hashMap);
            } else {
                TraceLog.log(Log.WARN, DeviceServiceConstants.TAG, "Unhandled type");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Function used to handle OnStartCommandHandler
     * @param hashMap : Collection of object contains status
     */
    private void handleOnStartCommandHandler(HashMap hashMap) {
        TraceLog.entryLog();

        mLogUtility.info(DeviceManagerServiceLogIds.DEV_MGR_SRV_ON_START_COMMAND_HANDLER);
        // Add our IBinder instance to Extended Service Manager
        if (hashMap != null) {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG, "hashMap not null");
            DeviceManagerData deviceManagerData
                    = (DeviceManagerData) hashMap.get(KEY_CODE_START_COMMAND);
            if (deviceManagerData != null) {
                try {
                    Intent intent = deviceManagerData.getIntent();
                    if (intent != null && intent.getExtras() != null
                                && intent.getExtras().getBinder(ESM_SERVICE) != null) {
                        // Add our IBinder instance to Extended Service Manag
                        registerToExtendedServiceManager(intent);
                    } else {
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    "calling  registerToExtendedServiceManager with null");
                        registerToExtendedServiceManager(null);
                        TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                                    "Extended Service Mananger binder failed");
                        mLogUtility.warn(DeviceManagerServiceLogIds
                                            .DEV_MGR_SRVC_ONSTARTCMD_ESM_BINDER_FAILED,
                                    "DevMgrService handleOnStartCommandHandler Extended "
                                            + "Service Manager binder failed");
                        mLogUtility.warn(DeviceManagerServiceLogIds.HOSCH_INTENT_NULL);
                    }
                } catch (RuntimeException runtimeException) {
                    TraceLog.exceptionLog("Exception in displayApkVersion ", runtimeException);
                    mLogUtility.error(DeviceManagerServiceLogIds.DEV_MGR_SRV_ON_START_COMMAND_EXCEPTION,
                            "Exception : " + runtimeException.getMessage(),
                            "Runtime Exception : " + runtimeException.getMessage());
                }
            } else {
                TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                        "DeviceManagerService is null");
                mLogUtility.warn(DeviceManagerServiceLogIds.HOSCH_DEVICE_MANAGER_DATA_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, DeviceServiceConstants.TAG,
                    "DeviceManagerService handleOnStartCommandHandler hashMap is null");
            mLogUtility.warn(DeviceManagerServiceLogIds.DEV_MGR_SRV_HOSCH_HASHMAP_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function to start last mode timer
     * @param delay : Timer delay
     */
    public void startLastModeTimer(long delay) {
        if (mLastModeTimer != null) {
            if (mLastModeTimer.getLastModeTimerHandler() == null) {
                // Removes all pending post runnables and messages, if any.
                mLastModeTimerHandler.removeCallbacksAndMessages(null);
                mLastModeTimerRunnable = new DeviceManagerService.LastModeTimerRunnable();
                mLastModeTimer.setLastModeTimerHandler(mLastModeTimerHandler);
                mLastModeTimerHandler.postDelayed(mLastModeTimerRunnable, delay);
            } else {
                mLogUtility.info(DeviceManagerServiceLogIds.DMS_LAST_MODE_TIMER_HANDLER_NULL);
            }
        } else {
            mLogUtility.info(DeviceManagerServiceLogIds.DMS_LAST_MODE_TIMER_NULL);
        }
    }

    /**
     * Runnable class for executing last mode timer
     */
    private class LastModeTimerRunnable implements Runnable {

        /**
         * @brief Constructor for {@link DeviceManagerService.LastModeTimerRunnable}
         */
        public LastModeTimerRunnable() {
            TraceLog.entryLog();
            mLogUtility.info(DeviceManagerServiceLogIds.DMS_LAST_MODE_TIMER_RUNNABLE);
            TraceLog.exitLog();
        }

        /**
         * @brief Function executed when last mode timer expired
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            mLogUtility.info(DeviceManagerServiceLogIds.DISM_LAST_MODE_TIMER_EXPIRED);
            mLastModeTimer.cancelTimer();
            if (mDmsInterfaceImpl != null && !mLastModeTimer.isIsLastModeAlreadyTriggered()) {
                if (!mDmsInterfaceImpl.isSystemSleepOrStandby()) {
                    mDmsInterfaceImpl.checkUsbConnectionStatusProjection();
                } else {
                    mLogUtility.info(DeviceManagerServiceLogIds.DMS_LAST_MODE_SLEEP_STANDBY);
                }
            } else {
                mLogUtility.warn(DeviceManagerServiceLogIds.DMS_OAS_MDMS_INTERFACE_IMPL_NULL);
            }
            TraceLog.exitLog();
        }
    }
}
