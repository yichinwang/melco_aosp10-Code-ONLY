/**
 * @file        PersonalAccountService.java
 * @brief       This class provides interface service for account.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CLEAR_MAP_FAILURE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CloudDataErrorTypes.SET_PROFILE_LOCKED;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.CloudDataErrorTypes.SET_PROFILE_UNLOCKED;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_FALSE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.OPERATION_TRUE;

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
import android.os.Looper;
import android.os.RemoteException;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.appmanager.PersonalAccountAppManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.cpucomm.PersonalAccountCpuCommManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountDatabase;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.database.PersonalAccountProviderManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ddcontrols.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.featuresetservice.PersonalAccountFssManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.ipcmanager.PersonalAccountIpcManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountPowerManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub.PersonalAccountListenerInterface;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub.PersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;


/**
 * @brief PersonalAccountService provides interface service for account.
 */
public class PersonalAccountService extends Service {

    /**
     * Flag used in displayApkVersion method.Used as a parameter for getPackageInfo() method.
     */
    private static final int PACKAGE_INFO_DEFAULT_FLAG = 0;

    /**
     * Delay to bind to other services even if VPS event are not triggered
     */
    private static final int DELAY_MILLIS = 5000;

    /**
     * VPS event call
     */
    private boolean mIsVpsCalled = false;

    /**
     * onAppStop event call
     */
    private boolean mOnAppStopStatus = false;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility
            .PA_SRV_FUNCTION_ID);
    /**
     * Instance of PersonalAccountPowerManager
     */
    private PersonalAccountPowerManager mPersonalAccountPowerManagerInstance = PersonalAccountPowerManager
            .getInstance();

    /**

     * Instance of PopupServiceConnection.
     */
    private EsmServiceConnection mEsmServiceConnection = new EsmServiceConnection();

    /**
     * Instance of PersonalAccountServiceCallback
     */
    private PersonalAccountServiceCallback mPersonalAccountServiceCallback;

    /**
     * Instance of PersonalAccountListenerInterface
     */
    private PersonalAccountListenerInterface mPersonalAccountListenerInterface;

    /**
     * Member variable to hold the instance of Power Service
     */
    private IVehiclePowerServiceListener mVehiclePowerServiceListener = new IVehiclePowerServiceListener.Stub() {
        @Override
        public void onAppStart() {
            PersonalAccountManager.setOnAppStopStatus(false);
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_APP_START);
            mIsVpsCalled = true;
            //PersonalAccountManager.getAccountManagerInstance().checkPackageAvailability();
            onRegisteredToExtendedServiceManager();
            try {
                VehiclePowerServiceManager.getInstance().startComplete(
                        PersonalAccountServiceConstants.CLASS_NAME);
            } catch (RemoteException ignored) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_APP_START_REMOTE_EXCEPTION);
            }
        }

        @Override
        public void onAppRestart() {
            PersonalAccountManager.setOnAppStopStatus(false);
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_APP_RESTART);
            mIsVpsCalled = true;
            //PersonalAccountManager.getAccountManagerInstance().checkPackageAvailability();
            onRegisteredToExtendedServiceManager();
            try {
                VehiclePowerServiceManager.getInstance().restartCompleteApp(
                        PersonalAccountServiceConstants.CLASS_NAME);
            } catch (RemoteException ignored) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_APP_RESTART_REMOTE_EXCEPTION);
            }
        }

        @Override
        public void onAppStop() {
            PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_TRUE);
            PersonalAccountManager.getAccountManagerInstance().processNotifyErrorStatusToCloud(SET_PROFILE_LOCKED);
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_APP_STOP);
            PersonalAccountManager.setOnAppStopStatus(true);

            if (!mOnAppStopStatus) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    mOnAppStopStatus = true;
                    //eMMC
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SERVICE_ON_APP_STOP_SAVING_DB_STARTED);
                    PersonalAccountManager accountManager = PersonalAccountManager.getAccountManagerInstance();
                    accountManager.cancelAccountTimerHandler();
                    accountManager.setPersonalAccountInitialised(false);
                    PersonalAccountProviderManager providerManager = PersonalAccountProviderManager.getInstance();
                    providerManager.setCanUpdate(true);
                    providerManager.updateAllModuleSettingsUsingTransactions(CLEAR_MAP_FAILURE,
                                    PersonalAccountService.this);
                    if (accountManager.isValidConnectedProfileModel()) {
                        providerManager.updateAllSecondPartyAppModuleSettingsUsingTransactions(CLEAR_MAP_FAILURE,
                                        PersonalAccountService.this);
                    }
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SERVICE_ON_APP_STOP_SAVING_DB_END);
                    PersonalAccountServiceConstants.setProfileLockedStatus(OPERATION_FALSE);
                    PersonalAccountManager.getAccountManagerInstance()
                            .processNotifyErrorStatusToCloud(SET_PROFILE_UNLOCKED);
                    try {
                        VehiclePowerServiceManager.getInstance().stopCompleteApp(
                                PersonalAccountServiceConstants.CLASS_NAME);
                    } catch (RemoteException e) {
                        mLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_SERVICE_VPS_STOP_COMPLETE_EXCEPTION);
                    }
                    accountManager.notifyProfilePropertyChange(
                            PersonalAccountConstants.Property.FINISH_PROFILE_HMI,
                            PersonalAccountConstants.DEFAULT_ACCOUNT,
                            PersonalAccountServiceConstants.INVALID_VALUE);
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SERVICE_VEHICLE_STOP_PROCESS_COMPLETED);
                    PersonalAccountCpuCommManager.getInstance().clearVehicleCpuComListener();
                    mOnAppStopStatus = false;
                });
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_SERVICE_ON_APP_STOP_DB_UPDATE_STATUS_TRUE);
            }
        }

        @Override
        public void onAppResume() {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_APP_RESUME);
            mIsVpsCalled = true;
            //PersonalAccountManager.getAccountManagerInstance().checkPackageAvailability();
            PersonalAccountManager.getAccountManagerInstance().processAccountLoadingOnAppResume();
            PersonalAccountManager.setOnAppStopStatus(false);
            try {
                VehiclePowerServiceManager.getInstance().resumeCompleteApp(
                        PersonalAccountServiceConstants.CLASS_NAME);
            } catch (RemoteException ignored) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_APP_RESUME_REMOTE_EXCEPTION);
            }
        }
    };

    /**
     * Instance of BroadcastReceiver for extended service
     */
    private final BroadcastReceiver mExtSrvMgnBroadcastReceiver = new BroadcastReceiver() {

        /**
         * @brief Invoked when a broadcast is received.
         * @param   context : context of the calling application.
         * @param   intent : intent received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_RECEIVER_ON_RESUME_INTENT,
                    intent.getAction());
            connectToExtendedServiceManager(intent);
        }
    };

    /**
     * Instance of BroadcastReceiver for Framework service restart event
     */
    private final BroadcastReceiver mFwServicesRestartBroadcastReceiver = new BroadcastReceiver() {

        /**
         * @brief Invoked when a broadcast is received.
         * @param   context : context of the calling application.
         * @param   intent : intent received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_RECEIVER_ON_FW_RESTART_INTENT,
                    intent.getAction());
            rebindRestartedFwService(intent);
        }
    };

    /**
     * Method for rebind restarted Fw Service
     * @param intent instance of intent
     */
    private void rebindRestartedFwService(Intent intent) {
        if (intent != null) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                IBinder vehiclePowerServiceManager = bundle.getBinder(Const.VEHICLE_POWER_SERVICE);
                if (vehiclePowerServiceManager != null) {
                    try {
                        VehiclePowerServiceManager.setBinder(vehiclePowerServiceManager);
                        VehiclePowerServiceManager.getInstance().subscribeApp(mVehiclePowerServiceListener,
                                PersonalAccountServiceConstants.CLASS_NAME);
                        mLogUtility.info(PersonalAccountLogUtilityConstants
                                .PA_SERVICE_VEHICLE_POWER_SERVICE_MNGR_BINDER_SET);
                    } catch (RemoteException remoteException) {
                        mLogUtility.warn(PersonalAccountLogUtilityConstants
                                .PA_SERVICE_VEHICLE_POWER_SERVICE_MNGR_REMOTE_EXCEPTION, remoteException.getMessage());
                    }
                }
                IBinder cpuComManagerBinder = bundle.getBinder(Const.CPU_COM_SERVICE);
                if (cpuComManagerBinder != null) {
                    CpuComManager.setBinder(cpuComManagerBinder);
                    PersonalAccountCpuCommManager.getInstance().startSubcription(cpuComManagerBinder);
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_CPU_COM_BINDING_SUCCESS);
                }
                IBinder vehicleConfigBinder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                if (vehicleConfigBinder != null) {
                    VehicleConfigManager.setReaderBinder(vehicleConfigBinder);
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_VEHICLE_CONFIG_BINDING_SUCCESS);

                }
                IBinder audioModBinder = bundle.getBinder(Const.AUDIO_MODE_SERVICE);
                if (audioModBinder != null) {
                    AudioModeManager.setBinder(audioModBinder);

                }
                IBinder externalInputKeyBinder = bundle.getBinder(Const.EXTERNAL_INPUT_KEY_SERVICE);
                if (externalInputKeyBinder != null) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_EXT_INPUT_KEY_MNGR_NOT_NULL);
                    ExternalInputKeyManager.setBinder(externalInputKeyBinder);
                    PersonalAccountManager.getAccountManagerInstance().initialiseExternalInputKeyManager();
                }
                IBinder ddServiceManagerBinder = bundle.getBinder(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                if (ddServiceManagerBinder != null) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_DD_SRV_MNGR_NOT_NULL);
                    DdControlServiceManager.setBinder(ddServiceManagerBinder);
                    PersonalAccountManager.getAccountManagerInstance().initialiseDriverDistractionManager();
                }

            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_REBIND_RESTARTED_FW_SERVICE_BUNDLE_NULL);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_REBIND_RESTARTED_FW_SERVICE_INTENT_NULL);
        }
    }

    /**
     * @brief Called by the system when the service is first created. Do not call this method directly.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_CREATE);
        IntentFilter intentFilter = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mExtSrvMgnBroadcastReceiver, intentFilter, Const.ACCESS_MELCO_SERVICES,
                null);
        initFwServiceRestartBroadcastReceiver();
        Context directBootContext = createDeviceProtectedStorageContext();
        PersonalAccountManager.getAccountManagerInstance().setOnCreate(directBootContext);
        mPersonalAccountServiceCallback = new PersonalAccountServiceCallback();
        mPersonalAccountListenerInterface = new PersonalAccountListenerInterface();
    }

    /**
     * @brief onBind will bind the server with client and returns the binder object.
     * @param intent : The Intent supplied to obBind.
     * @return IBinder : IBinder object with AIDL object.
     */
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        mLogUtility.info(PersonalAccountLogUtilityConstants.PERSONAL_ACCOUNT_SERVICE_ONBIND_ENTRY);
        IBinder binder = null;
        if (intent != null && intent.getExtras() != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_ONBIND_INTENT_ACTION, intent.getAction());
            int binderType = intent.getIntExtra(PersonalAccountListenerConstants.BINDER_TYPE,
                    PersonalAccountListenerConstants.BINDER_DEFAULT_TYPE);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_ONBIND_BINDER_TYPE, binderType);
            if (binderType == PersonalAccountListenerConstants.BINDER_PERSONAL_ACCOUNT_HMI_TYPE) {
                binder = mPersonalAccountServiceCallback;
            } else {
                binder = mPersonalAccountListenerInterface;
            }
        }
        return binder;
    }

    /**
     * @brief This function is called when service starts.
     * @param intent : The Intent supplied to startService(Intent),
     * @param flags : Additional data about this start request.
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *         service's current started state. It may be one of the constants associated with the
     *         START_CONTINUATION_MASK bits.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        displayApkVersion();
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_START_COMMAND_START_ID, startId);
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_START_COMMAND_FLAG, flags);
        mIsVpsCalled = false;
        // Add our IBinder instance to Extended Service Manager
        connectToExtendedServiceManager(null);
        //As VSP events are not received within 5000ms,register other services
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_VPS_EVENT_CALL, mIsVpsCalled);
            if (!mIsVpsCalled) {
                onRegisteredToExtendedServiceManager();
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_SERVICE_ON_START_COMMAND_REGISTER_OTHER_SERVICES);
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_START_COMMAND_IGNORE_REGISTERING);
            }

        }, DELAY_MILLIS);

        return START_STICKY;
    }

    /**
     * @brief This function is called when service destroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_DESTROY);
        PersonalAccountDatabase personalAccountDatabase = PersonalAccountDatabase.getDatabaseInstance(this);
        personalAccountDatabase.closeDatabase();
        DriverDistractionManager.getInstance().unsubscribe();
        unregisterReceiver(mExtSrvMgnBroadcastReceiver);
        unregisterReceiver(mFwServicesRestartBroadcastReceiver);
    }

    /**
     * @brief This method reads the apk version name and writes it to Logcat.
     */
    private void displayApkVersion() {
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_DISPLAY_APK_VERSION_ENTRY);
        try {
            PackageInfo packageInfo = this.getPackageManager().getPackageInfo(getPackageName(),
                    PACKAGE_INFO_DEFAULT_FLAG);
            String versionName = packageInfo.versionName;
            String packageName = packageInfo.packageName;
            String logInfo = "Version - " + packageName + " : " + versionName;
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_DISPLAY_APK_VERSION_NAME, logInfo);
        } catch (PackageManager.NameNotFoundException exception) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_DISPLAY_APK_NAME_NOT_FOUND_EXCEPTION,
                    exception.getMessage());
        }
    }

    /**
     * @brief Function to initialize the extended service manager
     *
     */
    private void connectToExtendedServiceManager(Intent intent) {
        mLogUtility.info(PersonalAccountLogUtilityConstants
                .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_EXTENDED_SERVICE_ENTRY);
        if (intent != null) {
            if (intent.getExtras() != null && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                IBinder esmBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
                ExtSrvManager.setBinder(esmBinder);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_EXTENDED_SERVICE_BINDING_SUCCESS);
                connectToVehiclePowerManager();
            } else {
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_EXTENDED_SERVICE_BINDING_FAILED);
            }
        } else {
            try {
                Intent intentExtService = new Intent(Const.ESM_PACKAGE);
                intentExtService.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
                if (getApplicationContext().bindService(intentExtService, mEsmServiceConnection, Context
                        .BIND_AUTO_CREATE)) {
                    mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_EXTENDED_SRV_MNGR_BINDING_SUCCESS);
                } else {
                    mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_EXTENDED_SRV_MNGR_BINDING_FAILED);
                }
            } catch (SecurityException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_EXTENDED_SRV_MNGR_SECURITY_EXCEPTION);
            }
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_EXTENDED_SRV_MNGR_INTENT_NULL);
        }
    }

    /**
     * @brief Continue startup after registration to Extended ServiceManager
     */
    private void onRegisteredToExtendedServiceManager() {
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_ON_RGR_TO_EXTENDED_SERVICE_MNGR);
        connectToVehicleConfigManager();
        connectToAudioModeBinder();
        connectToExternalInputKeyManager();
        connectToDdControlServiceManager();
        connectToVehicleSettingConfigManager();
    }

    /**
     * @brief Connect to Vehicle power manager
     */
    private void connectToVehiclePowerManager() {
        IBinder vehiclePowerServiceManager = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
        if (vehiclePowerServiceManager != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_VEHICLE_POWER_SERVICE_MNGR_NOT_NULL);
            try {
                VehiclePowerServiceManager.setBinder(vehiclePowerServiceManager);
                VehiclePowerServiceManager.getInstance().subscribeApp(mVehiclePowerServiceListener,
                        PersonalAccountServiceConstants.CLASS_NAME);
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_VEHICLE_POWER_SERVICE_MNGR_BINDER_SET);
                mPersonalAccountPowerManagerInstance.notifyStartComplete();
            } catch (IllegalStateException illegalStateException) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SERVICE_VEHICLE_POWER_SERVICE_MNGR_ILLEGAL_EXCEPTION, illegalStateException.getMessage());
            } catch (RemoteException remoteException) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SERVICE_VEHICLE_POWER_SERVICE_MNGR_REMOTE_EXCEPTION, remoteException.getMessage());
            } catch (RuntimeException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_CNCT_TO_PWR_SRV_MNGR_RUNTIME_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "vehiclePowerServiceManager is null");
        }
    }


    /**
     * @brief Connect to AudioModeBinder
     */
    private void connectToAudioModeBinder() {
        IBinder audioModBinder = ExtSrvManager.getInstance().getService(Const.AUDIO_MODE_SERVICE);
        if (audioModBinder != null) {
            AudioModeManager.setBinder(audioModBinder);
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_AUDIO_MODE_BINDING_SUCCESS);
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_AUDIO_MODE_BINDING_FAILED);
        }
    }

    /**
     * @brief Connect to ExternalInputKeyManager
     */
    private void connectToExternalInputKeyManager() {
        IBinder externalInputKeyBinder = ExtSrvManager.getInstance().getService(Const.EXTERNAL_INPUT_KEY_SERVICE);
        if (externalInputKeyBinder != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_EXT_INPUT_KEY_MNGR_NOT_NULL);
            try {
                ExternalInputKeyManager.setBinder(externalInputKeyBinder);
                PersonalAccountManager.getAccountManagerInstance().initialiseExternalInputKeyManager();
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_EXTERNAL_INPUT_BINDING_SUCCESS);
            } catch (IllegalStateException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_EXT_INPUT_KEY_MNGR_ILLEGAL_EXCEPTION,
                        exception.getMessage());
            } catch (RuntimeException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_EXT_INPUT_KEY_MNGR_RUNTIME_EXCEPTION,
                        exception.getMessage());
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_EXT_INPUT_KEY_MNGR_NULL);
        }
    }

    /**
     * @brief Connect to DdControlServiceManager
     */
    private void connectToDdControlServiceManager() {
        IBinder ddServiceManagerBinder = ExtSrvManager.getInstance()
                .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
        if (ddServiceManagerBinder != null) {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_DD_SRV_MNGR_NOT_NULL);
            try {
                DdControlServiceManager.setBinder(ddServiceManagerBinder);
                PersonalAccountManager.getAccountManagerInstance().initialiseDriverDistractionManager();
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_DRIVER_DISTRACTION_BINDING_SUCCESS);
            } catch (IllegalStateException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_DD_SRV_MNGR_ILLEGAL_EXCEPTION,
                        exception.getMessage());
            } catch (RuntimeException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_DD_SRV_MNGR_RUNTIME_EXCEPTION,
                        exception.getMessage());
            }

        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SERVICE_DD_SRV_MNGR_NULL);
        }
    }

    /**
     * @brief Connect to vehicle config manager
     */
    private void connectToVehicleConfigManager() {
        IBinder vehicleConfigBinder = ExtSrvManager.getInstance()
                .getService(Const.VEHICLE_CONFIG_READER_SERVICE);
        if (vehicleConfigBinder != null) {
            try {
                VehicleConfigManager.setReaderBinder(vehicleConfigBinder);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_VEHICLE_CONFIG_BINDING_SUCCESS);
                PersonalAccountManager.getAccountManagerInstance().init(this);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PA_SERVICE_CONNECT_TO_VEHICLE_CONFIG_INIT_SUCESS);
                connectToCpuComManager();

            } catch (IllegalStateException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_VEHICLE_CONFIG_MNGR_ILLEGAL_EXCEPTION,
                        exception.getMessage());
            } catch (RuntimeException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_VEHICLE_CONFIG_MNGR_RUNTIME_EXCEPTION,
                        exception.getMessage());
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_VEHICLE_CONFIG_BINDING_FAILED);
        }
    }

    /**
     * @brief Connect to CpuComManager
     */
    private void connectToCpuComManager() {
        IBinder cpuComManagerBinder = ExtSrvManager.getInstance()
                .getService(Const.CPU_COM_SERVICE);
        if (cpuComManagerBinder != null) {
            try {
                CpuComManager.setBinder(cpuComManagerBinder);
                PersonalAccountCpuCommManager.getInstance().startSubcription(cpuComManagerBinder);
                mLogUtility.info(PersonalAccountLogUtilityConstants
                        .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_CPU_COM_BINDING_SUCCESS);
                PersonalAccountManager.getAccountManagerInstance().createAccountForWlVehicles();
                PersonalAccountCpuCommManager.getInstance().sendBatteryResetReq();
                PersonalAccountFssManager.getInstance().bindFeatureSetService(this);
                PersonalAccountAppManager.getInstance().bindAppManagerService(this);
                PersonalAccountIpcManager.getInstance().bindIpcManagerService(this);
            } catch (IllegalStateException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants
                        .PA_SERVICE_CNCT_TO_CPUCOMM_MNGR_ILLEGAL_STATE_EXCEPTION);
            } catch (RuntimeException exception) {
                mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SERVICE_CNCT_TO_CPUCOMM_MNGR_RUNTIME_EXCEPTION);
            }
        } else {
            mLogUtility.info(PersonalAccountLogUtilityConstants
                    .PERSONAL_ACCOUNT_SERVICE_CONNECT_TO_CPU_COM_BINDING_FAILED);
        }
    }

    /**
     * @brief Method to connect with vehicle setting manager.
     */
    private void connectToVehicleSettingConfigManager() {
        try {
            VehicleFuncServiceManager serviceManager = VehicleFuncServiceManager.getInstance();
            serviceManager.init(this);
        } catch (IllegalStateException exception) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_SERVICE_CNCT_TO_VEHICLE_SETTNG_MNGR_ILLEGAL_STATE_EXCEPTION);
        } catch (RuntimeException exception) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants
                    .PA_SERVICE_CNCT_TO_VEHICLE_SETTNG_MNGR_RUNTIME_EXCEPTION);
        }
    }

    /**
     * Method to register BroadcastReceiver for Framework service restart event.
     */
    public void initFwServiceRestartBroadcastReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwServicesRestartBroadcastReceiver, filter, Const.ACCESS_MELCO_SERVICES,
                null);
    }

    /**
     * @brief PopupServiceConnection class used to handle service connection events.
     */
    class EsmServiceConnection implements ServiceConnection {

        /**
         * @brief Method used to handle when the service has been connected.
         * @param name : Instance of Component name.
         * @param service : Instance of IBinder.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ExtSrvManager.setBinder(service);
            connectToVehiclePowerManager();
        }

        /**
         * @brief Method used to handle when the service has been disconnected.
         * @param name : Instance of Component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {

        }
    }
}
