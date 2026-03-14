/**
 * @file        PhoneService.java
 * @brief       This file connects HMI to service and vice versa.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Keerthy. S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.cpucom.CanSignalCpuComManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhonePowerManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceData;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioSignalProcessingManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.HashMap;


/**
 * @brief This class performs Service to HMI communication and vice versa.
 */
public class PhoneService extends Service {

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
     *     used as a parameter for getPackageInfo() method.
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
     * instance of Cyclic Log
     */
    private static LogUtility sLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnStartCommandHandler mOnStartCommandHandler;

    /**
     * This object interacts with HMI.
     */
    private PhoneServiceManager mPhoneServiceManager;

    /**
     * Object declaration of PhonePowerManager to communicate with ignition sequence
     */
    private PhonePowerManager mPhonePowerManager;

    /**
     * Object declaration of PhonePowerManager to communicate with ignition sequence
     */
    private PhonePowerServiceManager mPhonePowerServiceManager;

    /**
     * Instance of Service log
     */
    private ServiceLog mServiceLog;

    /**
     * Flag to check service already bounded/started or not Instance.
     */
    private boolean mIsAlreadyBind = false;

    /**
     * Instance of Context
     */
    private  Context mContext;

    /**
     * @brief Receiver class used to handle broadcasts from extended service manager.
     */
    private BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {

        /**
         * @brief Method receives ExtSrvMngServiceReboot event.
         * @param context : The Context in which the receiver is running.
         * @param intent : The Intent being received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            sLogerInstance.info(PhoneServiceLogIds.PS_EXT_SRV_MGR_RECEIVER);
            connectToExtendedServiceManager(intent);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Receiver class used to handle broadcasts from esm service.
     */
    private BroadcastReceiver mEsmBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            fwServiceCrashReceiver(intent);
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
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "PhoneService mExtSrvMgrConnection onServiceConnected");
            sLogerInstance.info(PhoneServiceLogIds.PS_SRV_BIND_ESM_SRV_MNGR_SRV_CONNECTED);
            ExtSrvManager.setBinder(service);
            mPhoneServiceManager = PhoneServiceManager.getInstance(mContext);
            initialisePhonePowerManager();
            onAppStartOperations();
            TraceLog.exitLog();

        }

        /**
         * @brief This method is called when the external input key service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "PhoneService mExtSrvMgrConnection onServiceDisconnected");
            sLogerInstance.info(PhoneServiceLogIds.PS_SRV_BIND_ESM_SRV_MNGR_SRV_DISCONNECTED);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Constructor.
     */
    public PhoneService() {
        TraceLog.entryLog();
        mOnStartCommandHandler = new OnStartCommandHandler(this);
        TraceLog.exitLog();
    }

    /**
     * @brief This is used to listen language/theme changes.
     * @param newConfig : New system configuration.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PS onConfigurationChanged");
        if (mPhoneServiceManager != null) {
            mPhoneServiceManager.broadcastConfigChanges();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method initialises BTConnection manager for performing BT connectivity.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        TraceLog.entryLog();
        mContext = getApplicationContext();
        mServiceLog = new ServiceLog(LogUtility.PHONE_SRV_FUNCTION_ID, PhoneService.class.getSimpleName());
        mServiceLog.logOnCreate();
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES,
                null);
        registerEsmFwReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief This method returns the binder object for HMI to service communication.
     * @param   intent : intent with bind request.
     * @return service object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PhoneService - onBind" + mIsAlreadyBind);
        mPhoneServiceManager = PhoneServiceManager.getInstance(mContext);
        initPhoneServiceStartup(null);
        TraceLog.exitLog();
        return mPhoneServiceManager;
    }

    /**
     * @brief Intent filters are unregistered when not needed.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        super.onDestroy();
        mServiceLog.logOnDestroy();
        unRegisterEsmFwReceiver();
    }

    /**
     * @brief The method is called when service is started.
     * @param   intent : intent
     * @param   flags : Additional data about this start request
     * @param   startId : A unique integer representing this specific request to start.
     * @return The return value indicates what semantics the system should use for
     *         the service's current started state.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        TraceLog.entryLog();
        displayApkVersion();

        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PhoneService - onStartCommand" + mIsAlreadyBind);
        initPhoneServiceStartup(intent);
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
        mContext.registerReceiver(mEsmBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES,
                null);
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
                if (intent.hasExtra(Const.AUDIO_MODE_SERVICE)) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "@@intent has AUDIO_MODE_MANAGER");
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.AUDIO_MODE_SERVICE);
                    binder = bundle.getBinder(Const.AUDIO_MODE_SERVICE);
                    AudioMicManager.setBinder(binder);
                    connectToAudioModBinder();
                }

                if (intent.hasExtra(Const.AUDIO_SIGNAL_PROCESSING_SERVICE)) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "@@intent has AUDIO_SIGNAL_PROCESSING_SERVICE");
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
                    binder = bundle.getBinder(Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
                    AudioSignalProcessingService.setBinder(binder);
                    connectToAudioSignalManager();
                }

                if (intent.hasExtra(Const.CPU_COM_SERVICE)) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "@@intent has CPU_COM_SERVICE");
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.CPU_COM_SERVICE);
                    binder = bundle.getBinder(Const.CPU_COM_SERVICE);
                    CpuComManager.setBinder(binder);
                    connectToCanSignalCpuManager();
                }

                if (intent.hasExtra(Const.ESM_SERVICE)) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "@@intent has ESM_SERVICE");
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.ESM_SERVICE);
                    binder = bundle.getBinder(Const.ESM_SERVICE);
                    ExtSrvManager.setBinder(binder);
                }

                if (intent.hasExtra(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                            "@@intent has DRIVER_DISTRACTION_CONTROL_SERVICE");
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                    binder = bundle.getBinder(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                    DdControlServiceManager.setBinder(binder);
                    connectToDdControlServiceManager();
                }

                if (intent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "@@intent has EXTERNAL_INPUT_KEY_SERVICE");
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.EXTERNAL_INPUT_KEY_SERVICE);
                    binder = bundle.getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE);
                    ExternalInputKeyManager.setBinder(binder);
                    connectToExternalInputKeyManager();
                }

                if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "@@intent has VEHICLE_CONFIG_READER_SERVICE");
                    sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_FW_SRV_CRASH_RCVD_INTENT_EXTRA,
                            Const.VEHICLE_CONFIG_READER_SERVICE);
                    binder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                    VehicleConfigManager.setReaderBinder(binder);
                    connectToVehicleConfigManager();
                }

            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "@@bundle created : null");
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SRV_FW_SRV_CRASH_RCVD_BUNDLE_NULL);
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "@@Intent received: null");
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SRV_FW_SRV_CRASH_RCVD_INTENT_NULL);
        }
        TraceLog.exitLog();
    }



    /**
     * @brief This method to unregister ESM FwService Receiver.
     */
    public void unRegisterEsmFwReceiver() {
        TraceLog.entryLog();
        if (mContext != null && mEsmBroadcastReceiver != null) {
            mContext.unregisterReceiver(mEsmBroadcastReceiver);
        } else {
            TraceLog.log(PhoneServiceConstants.TAG, "mEsmBroadcastReceiver object or context is null");
        }
        TraceLog.exitLog();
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
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VERSION, packageName,
                    "Version - " + packageName + " : "
                    + versionName);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Version - " + packageName + " : "
                    + versionName);
        } catch (PackageManager.NameNotFoundException exception) {
            TraceLog.exceptionLog("Exception in displayApkVersion", exception);
            sLogerInstance.warn(PhoneServiceLogIds.PS_DISPLAY_APK_VERSION_NAME_NOT_FOUND_EXCEPTION,
                    "Exception in displayApkVersion" + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called during startup initialization.
     * @param   intent : intent
     */
    private synchronized void initPhoneServiceStartup(Intent intent) {
        TraceLog.entryLog();
        try {
            if (intent != null) {
                mServiceLog.logOnStartCommand();
                sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ONSTART_COMMAND);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onStartCommand()");
                // Handler for onStartCommand - Start
                HashMap<String, PhoneServiceData> hashMap = new HashMap<>();
                PhoneServiceData phoneServiceData = new PhoneServiceData();
                phoneServiceData.setStartCommandValues(intent, DEFAULT_FLAG, DEFAULT_START_ID);
                hashMap.put(KEY_CODE_START_COMMAND, phoneServiceData);
                mOnStartCommandHandler.sendMessage(
                        mOnStartCommandHandler.obtainMessage(ON_START_COMMAND, hashMap));
            }

            if (!mIsAlreadyBind) {
                mIsAlreadyBind = true;
                bindExtendedService();
            }
        } catch (RuntimeException runtimeException) {
            TraceLog.exceptionLog("Exception in initPhoneServiceStartup ", runtimeException);
            sLogerInstance.error(PhoneServiceLogIds.PHONE_SERVICE_ONSTART_COMMAND_EXCEPTION,
                    "Exception : " + runtimeException.getMessage(),
                    "Runtime Exception : " + runtimeException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to initialize the extended service manager
     */
    private void connectToExtendedServiceManager(Intent intent) {
        TraceLog.entryLog();
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "@@intent has ESM_SERVICE--");
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CON_EXT_SRV_MGR_HAS_ESM);
            IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
            ExtSrvManager.setBinder(esmBinder);
            mPhoneServiceManager = PhoneServiceManager.getInstance(mContext);
            initialisePhonePowerManager();
            onAppStartOperations();
        } else {
            bindExtendedService();
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_EXTENDED_SERVICE_MANAGER_BINDED_FAILED);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Extended Service Mananger binder failed");

            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "calling bindExtendedService ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        TraceLog.entryLog();
        sLogerInstance.info(PhoneServiceLogIds.PS_SRV_BIND_ESM_SRV_MNGR);
        Intent intentExtService = new Intent(Const.ESM_PACKAGE);
        intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        if (getApplicationContext().bindService(intentExtService, mExtSrvMgrConnection,
                Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Extended service binding success");
        } else {
            TraceLog.log(Log.ERROR, PhoneServiceConstants.TAG, "Extended service binding failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Startup operations for onAppStart callback
     */
    private void onAppStartOperations() {
        mPhoneServiceManager.onAppStopStatus(false);
        connectToAudioModBinder();
        connectToVehicleConfigManager();
        connectToFeatureSetService();
        connectToExternalInputKeyManager();
        connectToDdControlServiceManager();
        connectToAudioSignalManager();
        connectToIsmManager();
        connectToSystemSettings();
        connectToServicesAfterExtSrvConnection();

        //To connect to CanSignalCpuManager.java
        connectToCanSignalCpuManager();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onAppStartOperations");
        connectToAppSrvConnection();
    }

    /**
     * Method to register with Alexa Services after ExtSrv Connection
     */
    private void connectToAppSrvConnection() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "connectToAppSrvConnection");
        mPhoneServiceManager.registerAppRestoreCallback();
        TraceLog.exitLog();
    }

    /**
     * Method to connect with Services after ExtSrv Connection
     */
    private void connectToServicesAfterExtSrvConnection() {
        TraceLog.entryLog();
        mPhoneServiceManager.connectToServicesAfterExtSrvConnection();
        TraceLog.exitLog();
    }

    /**
     * Method to connect with FeatureSetService
     */
    private void connectToFeatureSetService() {
        TraceLog.entryLog();
        if (mPhoneServiceManager != null) {
            mPhoneServiceManager.initialiseFeatureSetServiceManager();
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_CONNECT_FEATURE_SET_SERVICE);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connecting to featuresetservice");
        TraceLog.exitLog();
    }


    /**
     * Connect to System Settings Service.
     */
    private void connectToSystemSettings() {
        TraceLog.entryLog();
        SystemSettingsInterfaceManager systemSettingsInterfaceManager = SystemSettingsInterfaceManager.getInstance();
        systemSettingsInterfaceManager.bindSystemSettingsService(mContext);
        TraceLog.exitLog();
    }

    /**
     * Connect to Audio signal Processing binder.
     */
    private void connectToAudioSignalManager() {
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTING_TO_THE_AUDIO_SIGNAL_BINDER);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connecting to the  AudioSignalBinder");
        IBinder audioSignalBinder = ExtSrvManager.getInstance().getService(
                Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
        if (audioSignalBinder != null) {
            AudioSignalProcessingService.setBinder(audioSignalBinder);
            //Create instance for conecting to Audio Signal Manager
            PhoneAudioSignalProcessingManager.createInstance();
            if (mPhoneServiceManager != null) {
                mPhoneServiceManager.setListenerForMicMuteStateChange();
            } else {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        "mPhoneServiceManager is null");
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_AUDIO_SIGNAL_BINDER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "AudioSignalBinder is null");
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_PS_CONNECT_TO_AUDIO_SIGNAL_MANANGER_SIGNAL_BINDER);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connected to the  AudioSignalBinder");
    }


    /**
     * @brief Connect to ISM manager.
     */
    private void connectToIsmManager() {
        if (mPhoneServiceManager != null) {
            mPhoneServiceManager.initialiseIsmManager();
        }
        sLogerInstance.info(PhoneServiceLogIds.PS_CONNECT_ISM_MANAGER);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connected ti  ISM manager");
    }

    /**
     * @brief Connect to  AudioModBinder
     */
    private void connectToAudioModBinder() {
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTING_TO_THE_AUDIO_MODE_BINDER);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connecting to the  AudioModBinder");
        IBinder audioModBinder = ExtSrvManager.getInstance().getService(
                Const.AUDIO_MODE_SERVICE);
        // CACDF-6332 - Get binder of AudioMicManager
        IBinder audioMicBinder = ExtSrvManager.getInstance().getService(
                Const.AUDIO_MIC_SERVICE);
        if (audioMicBinder != null) {
            AudioMicManager.setBinder(audioMicBinder);
        }

        // CACDF-6332 - Get binder of AudioSignalProcessingService
        IBinder audioSignalProcessingBinder = ExtSrvManager.getInstance().getService(
                Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
        if (audioSignalProcessingBinder != null) {
            AudioSignalProcessingService.setBinder(audioSignalProcessingBinder);
        }

        if (audioModBinder != null) {
            AudioModeManager.setBinder(audioModBinder);
            PhoneAudioManager.getInstance(audioModBinder);
            if (mPhoneServiceManager != null) {
                mPhoneServiceManager.setAudioManagerInterfaceListener();
            }

        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_AUDIO_MODE_BINDER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "audioModBinder is null");
        }


        sLogerInstance.info(PhoneServiceLogIds.PS_PHONE_SERVICE_CONNECTING_TO_THE_AUDIO_MODE_BINDER);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connected to the  AudioModBinder");
    }

    /**
     * @brief Connect to VehicleConfigManager
     */
    private void connectToVehicleConfigManager() {
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTING_TO_THE_VEHICLE_CONFIG_MANAGER);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connecting to the VehicleConfigManager");
        IBinder vehicleConfigReaderService = ExtSrvManager.getInstance().getService(
                Const.VEHICLE_CONFIG_READER_SERVICE);
        if (vehicleConfigReaderService == null) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_COULD_NOT_CONNECT_TO_THE_VEHICLE_CONFIG_MANAGER);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Could not connect to VehicleConfigManager");
            return;
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTED_TO_THE_VEHICLE_CONFIG_MANAGER);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connected to the VehicleConfigManager");
        }
        VehicleConfigManager.setReaderBinder(vehicleConfigReaderService);
        if (mPhoneServiceManager != null) {
            mPhoneServiceManager.setVehicleConfigReaderService(vehicleConfigReaderService);
            mPhoneServiceManager.initializePhoneRepetitionStatus();
            mPhoneServiceManager.getMarketArea();
            mPhoneServiceManager.getCountryCode();
            mPhoneServiceManager.notifyVehicleInfo();
            mPhoneServiceManager.getUniqueCoreSwc();
        }
    }

    /**
     * @brief Connect to ExternalInputKeyManager
     */
    private void connectToExternalInputKeyManager() {
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTING_TO_THE_EXTERNAL_INPUT_KEY_MANAGER);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connecting to the ExternalInputKeyManager");
        IBinder externalInputKeyBinder = ExtSrvManager.getInstance().getService(
                Const.EXTERNAL_INPUT_KEY_SERVICE);
        if (externalInputKeyBinder != null) {
            ExternalInputKeyManager.setBinder(externalInputKeyBinder);
            if (mPhoneServiceManager != null) {
                mPhoneServiceManager.initialiseExternalInputKeyManager();
                mPhoneServiceManager.getUniqueCoreSwc();
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_EXTERNAL_INPUT_KEY_MANAGER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "externalInputKeyBinder is null");
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTED_TO_THE_EXTERNAL_INPUT_KEY_MANAGER);
        TraceLog.qLog(Log.INFO, PhoneServiceConstants.TAG, "Connected to the ExternalInputKeyManager");
    }

    /**
     * @brief Connect to DdControlServiceManager
     */
    private void connectToDdControlServiceManager() {
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTING_TO_THE_DD_CONTROL_SERVICE_MANAGER);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connecting to the DdControlServiceManager");
        IBinder ddServiceManagerBinder = ExtSrvManager.getInstance()
                .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
        if (ddServiceManagerBinder != null) {
            DdControlServiceManager.setBinder(ddServiceManagerBinder);
            if (mPhoneServiceManager != null) {
                mPhoneServiceManager.initialiseDriverDistractionManager();
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DD_SERVICE_MANAGER_BINDER_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "ddServiceManagerBinder is null");
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTED_TO_THE_DD_CONTROL_SERVICE_MANAGER);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connected to the DdControlServiceManager");
    }

    /**
     * @brief Connect to PhonePowerManager
     */
    private synchronized void initialisePhonePowerManager() {
        TraceLog.entryLog();
        mPhonePowerManager = PhonePowerManager.getInstance();
        mPhonePowerManager.init();
        if (mPhonePowerServiceManager == null) {
            mPhonePowerServiceManager = new PhonePowerServiceManager();
            //CACDF-165231: To subscribe to vehicle power mode change once.
            mPhonePowerManager.subscribe(mPhonePowerServiceManager);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class for handling vehicle power callbacks
     */
    private class PhonePowerServiceManager extends IVehiclePowerServiceListener.Stub {

        /**
         * @brief Callback called when the application starts
         * @throws RemoteException remote exception
         */
        @Override
        public void onAppStart() throws RemoteException {
            TraceLog.entryLog();
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ONAPPSTART_INVOKED);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onAppStart() invoked");
            if (mPhonePowerManager != null) {
                mPhonePowerManager.handleNotifyStartComplete();
            }
            // CACDF 7911 - Service binding is changed to onStartCommand().
            if (mPhoneServiceManager != null) {
                mPhoneServiceManager.onAppStopStatus(false);
                mPhoneServiceManager.notifyVehiclePowerStatus(PhoneServiceConstants.VehiclePowerStatus.ON_APP_START);
                mPhoneServiceManager.reSubscribeIsm();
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
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ONAPPRESTART_INVOKED);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onAppRestart() invoked");
            if (mPhonePowerManager != null) {
                mPhonePowerManager.restartCompleteApp(PhoneService.class.getCanonicalName());
            }
            if (mPhoneServiceManager != null) {
                mPhoneServiceManager.onAppStopStatus(false);
                mPhoneServiceManager.notifyVehiclePowerStatus(PhoneServiceConstants.VehiclePowerStatus.ON_APP_RESTART);
                mPhoneServiceManager.reSubscribeIsm();
            }
            // handle events whenever vehicle power service returns onAppRestart callback
            TraceLog.exitLog();
        }

        /**
         * @brief Callback called when the application stop
         * @throws RemoteException remote exception
         */
        @Override
        public void onAppStop() throws RemoteException {
            TraceLog.entryLog();
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ONAPPSTOP_INVOKED);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onAppStop() invoked");
            // handle events whenever vehicle power service returns onAppStop callback
            // should call VehiclePowerServiceManager.getInstance().stopProcessingComplete() in finally block;
            if (mPhoneServiceManager != null) {
                mPhoneServiceManager.onAppStopStatus(true);
                mPhoneServiceManager.notifyVehiclePowerStatus(PhoneServiceConstants.VehiclePowerStatus.ON_APP_STOP);
            }
            if (mPhonePowerManager != null) {
                mPhonePowerManager.handleNotifyStopComplete();
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mPhonePowerManager is null");
                sLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_PHONE_POWER_MANAGER_IS_NULL,
                        "mPhonePowerManager is null");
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
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ONAPPRESUME_INVOKED);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onAppResume() invoked");
            if (mPhonePowerManager != null) {
                mPhonePowerManager.resumeCompleteApp(PhoneService.class.getCanonicalName());
            }
            if (mPhoneServiceManager != null) {
                mPhoneServiceManager.onAppStopStatus(false);
                mPhoneServiceManager.notifyVehiclePowerStatus(PhoneServiceConstants.VehiclePowerStatus.ON_APP_RESUME);
                mPhoneServiceManager.reSubscribeIsm();
            }
            // handle events whenever vehicle power service returns onAppResume callback
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Handler class to handle events from OnStartCommandHandler
     */
    private static class OnStartCommandHandler extends Handler {

        /**
         * WeakReference for PhoneService instance
         */
        private final WeakReference<PhoneService> mPhoneService;

        /**
         * @brief Constructor
         * @param phoneService : PhoneService instance
         */
        public OnStartCommandHandler(PhoneService phoneService) {
            mPhoneService = new WeakReference<>(phoneService);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            PhoneService phoneServiceInstance = mPhoneService.get();
            if (phoneServiceInstance == null) {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "phoneServiceInstance instance is null");
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "type = " + type);
            HashMap hashMap = (HashMap) msg.obj;
            if (type == ON_START_COMMAND) {
                phoneServiceInstance.handleOnStartCommandHandler(hashMap);
            } else {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        "OnStartCommandHandler:Unhandled type");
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
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SRV_ONSTART_COMMAND_HANDLER);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "onStartCommand()");
        // Add our IBinder instance to Extended Service Manager
        if (hashMap != null) {
            try {
                PhoneServiceData phoneServiceData
                        = (PhoneServiceData) hashMap.get(KEY_CODE_START_COMMAND);
                if (phoneServiceData != null) {
                    connectToExtendedServiceManager(phoneServiceData.getIntent());
                } else {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                            "phoneServiceData is null");
                    sLogerInstance.warn(PhoneServiceLogIds.PS_HOSCH_PHN_SRVC_DATA_NULL);
                }
            } catch (RuntimeException runtimeException) {
                TraceLog.exceptionLog("Exception in handleOnStartCommandHandler ", runtimeException);
                sLogerInstance.error(PhoneServiceLogIds.PHONE_SERVICE_ONSTART_COMMAND_EXCEPTION,
                        "Exception : " + runtimeException.getMessage(),
                        "Runtime Exception : " + runtimeException.getMessage());
            }
        } else {
            sLogerInstance.warn(PhoneServiceLogIds.PS_ON_START_COMMAND_HANDLER_HASHMAP_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                    "PhoneService handleOnStartCommandHandler hashMap is null");
        }


        TraceLog.exitLog();
    }

    /*
    *
    * @brief class for connecting to CanSignalCpuComManager
    * */
    private void connectToCanSignalCpuManager() {
        TraceLog.entryLog();
        if (mPhoneServiceManager != null) {
            mPhoneServiceManager.setInitialCallVrState();
        }
        sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTING_TO_THE_CAN_SIGNAL_BINDER);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Connecting to the CpuComBinder");
        IBinder cpuComServiceBinder = ExtSrvManager.getInstance().getService(
                    Const.CPU_COM_SERVICE);
        if (cpuComServiceBinder != null) {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTING_TO_THE_CAN_SIGNAL_MGR_NOT_NULL);
            CanSignalCpuComManager canSignalCpuComManager = CanSignalCpuComManager.getInstance();
            canSignalCpuComManager.setCpuComBinder(cpuComServiceBinder);
        } else {
            sLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_CONNECTING_TO_THE_CAN_SIGNAL_MGR_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "cpuComServiceBinder is null");
        }
        TraceLog.exitLog();
    }

}
