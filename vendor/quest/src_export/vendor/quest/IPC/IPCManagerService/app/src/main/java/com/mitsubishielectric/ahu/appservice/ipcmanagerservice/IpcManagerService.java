/**
 * @file       IpcManagerService.java
 * @brief      IpcManagerService contains functionality to provide the data for V-cpu.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice;

import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.audiomanager.IpcAudioModeManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.comfortseat.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcManangerBinder;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcServiceCpuComManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.ismmanager.IpcIsmManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.normalrvc.NormalRvcServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.permission.PermissionChecker;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.personalaccount.PersonalAccountServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.IVehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.setting.SystemSettingManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.tbm.TbmServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest.IpcTelematicReqManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.vehiclecontrol.VehicleControlManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.vsm.VsmServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class implements the communication between different module.
 */
public class IpcManagerService extends Service {

    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Variable contains reference of IpcServiceCpuComManager.
     */
    private IpcServiceCpuComManager mIpcServiceCpuComManager;

    /**
     * Variable contains reference of VehicleCfgManager
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Variable contains reference of VehiclePwrManager.
     */
    private IVehiclePwrManager mVehiclePwrManager;

    /**
     * Variable contains reference of SystemSettingManager.
     */
    private SystemSettingManager mSystemSettings;

    /**
     * Instance of VsmServiceManager
     */
    private VsmServiceManager mVsmServiceManager;

    /**
     * Instance of VehicleControlManager
     */
    private VehicleControlManager mVehicleControlManager;

    /**
     * Instance of ComfortSeatServiceManager
     */
    private ComfortSeatServiceManager mComfortSeatServiceManager;

    /**
     * Instance of PersonalAccountServiceManager
     */
    private PersonalAccountServiceManager mPersonalAccountServiceManager;

    /**
     * Instance of IpcAudioModeManager initialization.
     */
    private IpcAudioModeManager mIpcAudioModeManager;

    /**
     * Instance of IpcIsmManager initialization.
     */
    private IpcIsmManager mIpcIsmManager;

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of NormalRvcServiceManager.
     */
    private NormalRvcServiceManager mNormalRvcServiceManager;

    /**
     * Instance of TbmServiceManager.
     */
    private TbmServiceManager mTbmServiceManager;

    /**
     * Instance of FeatureSetServiceManager
     */
    private FeatureSetServiceManager mFeatureSetServiceManager;

    /**
     * @brief BroadcastReceiver to listen framework service reboot.
     */
    private final BroadcastReceiver mFwRebootBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.log(Log.INFO, TAG, "onReceive() : " + intent.toString());
            mLogUtility.debug(IpcServiceManagerConstants.FRAMEWORK_SRV_REBOOT_RECEIVED,
                    "onReceive() mFwRebootBroadcastReceiver ");
            Bundle bundle;
            IBinder binder;

            if (intent.hasExtra(Const.CPU_COM_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.CPU_COM_SERVICE) != null) {
                    binder = bundle.getBinder(Const.CPU_COM_SERVICE);
                    initiateCpuComSrv(binder);
                }
            }

            if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE) != null) {
                    binder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                    initiateVehicleCfgSrv(binder);
                }
            }

            if (intent.hasExtra(Const.POPUP_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.POPUP_SERVICE) != null) {
                    binder = bundle.getBinder(Const.POPUP_SERVICE);
                    initiatePopupSrv(binder);
                }
            }

            if (intent.hasExtra(Const.AUDIO_MODE_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.AUDIO_MODE_SERVICE) != null) {
                    binder = bundle.getBinder(Const.AUDIO_MODE_SERVICE);
                    initiateAudioModeMgrSrv(binder);
                }
            }

        }
    };

    /**
     * @brief BroadcastReceiver to listen extended service reboot.
     */
    private final BroadcastReceiver mEsmBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Bundle bundle;
            IBinder binder;
            mLogUtility.debug(IpcServiceManagerConstants.FRAMEWORK_SRV_REBOOT_RECEIVED,
                    "onReceive() mEsmBroadcastReceiver");
            if (intent.hasExtra(Const.ESM_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.ESM_SERVICE) != null) {
                    binder = bundle.getBinder(Const.ESM_SERVICE);
                    registerToExtendedServiceManager(binder);
                }
            }
        }
    };

    /**
     * @brief Interface implementation for registerCallback,
     *        unRegisterCallback and registerSyncConnection.
     */
    private ServiceConnection mSyncConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            entryLog();
            if (service != null) {
                mLogUtility.debug(IpcServiceManagerConstants.CONNECTED_SERVICE_COMPONENT_DATA,
                        name.getPackageName());
                initiateExtSrv(service);

            } else {
                mLogUtility.debug(IpcServiceManagerConstants.EXTENDED_SERVICE_CONNECTION_FAILED,
                        "Extended Service connection failed.");
            }
            exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            entryLog();

            mLogUtility.debug(IpcServiceManagerConstants.EXTENDED_SERVICE_DISCONNECTED,
                    "Extended service disconnected.");

            mExtSrvManager = null;
            exitLog();
        }
    };

    /**
     * @brief Method to initiate all framework service.
     * @param service Ibinder of ExtendedServiceManager service.
     */
    private void initiateExtSrv(IBinder service) {

        mLogUtility.debug(IpcServiceManagerConstants.EXTENDED_SERVICE_CONNECTED);
        registerToExtendedServiceManager(service);

        mExtSrvManager = ExtSrvManager.getInstance();

        IBinder vehicleConfigReaderBinder = mExtSrvManager.getService(Const
                .VEHICLE_CONFIG_READER_SERVICE);
        initiateVehicleCfgSrv(vehicleConfigReaderBinder);

        IBinder cpuComServiceBinder  = mExtSrvManager.getService(Const.CPU_COM_SERVICE);
        initiateCpuComSrv(cpuComServiceBinder);

        IBinder vehiclePowerServiceBinder = mExtSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
        mVehiclePwrManager.setVehiclePowerServiceBinder(vehiclePowerServiceBinder);

        IBinder popupServiceBinder = mExtSrvManager.getService(Const.POPUP_SERVICE);
        initiatePopupSrv(popupServiceBinder);

        IBinder audioModeManagerBinder  = mExtSrvManager.getService(Const.AUDIO_MODE_SERVICE);
        initiateAudioModeMgrSrv(audioModeManagerBinder);
    }

    /**
     * @brief Method to initiate AudioManager service.
     * @param audioModeManagerBinder Ibinder of AudioModeManager service.
     */
    private void initiateAudioModeMgrSrv(IBinder audioModeManagerBinder) {
        mIpcAudioModeManager.setAudioManagerBinder(audioModeManagerBinder);
        mLogUtility.debug(IpcServiceManagerConstants.AUDIO_MODE_SERVICE_CONNECTED,
                "Ipc Audio mode manager connected");
    }

    /**
     * @brief Method to initiate popup service.
     * @param popupServiceBinder Ibinder of Popup service.
     */
    private void initiatePopupSrv(IBinder popupServiceBinder) {
        mLogUtility.debug(IpcServiceManagerConstants.POPUP_SERVICE_CONNECTED,
                "Ipc Popup service connected");
    }

    /**
     * @brief Method to initiate VehicleConfig service.
     * @param vehicleConfigReaderBinder Ibinder of VehicleConfigService service.
     */
    private void initiateVehicleCfgSrv(IBinder vehicleConfigReaderBinder) {
        mVehicleCfgManager.setVehicleConfigBinder(vehicleConfigReaderBinder);
        mLogUtility.debug(IpcServiceManagerConstants.VEHICLE_CONFIG_SERVICE_CONNECTED,
                "VehicleConfigService Connected");
    }

    /**
     * @brief Method to initiate CpuCom service.
     * @param cpuComServiceBinder Ibinder of CpuCom service.
     */
    private void initiateCpuComSrv(IBinder cpuComServiceBinder) {
        mIpcServiceCpuComManager.setCpuComBinder(cpuComServiceBinder);
        mLogUtility.debug(IpcServiceManagerConstants.CPU_COM_SERVICE_CONNECTED,
                "CpuComService connected");
    }

    /**
     * @brief  Method called on onCreate of Service.
     */
    @Override
    public void onCreate() {
        entryLog();
        super.onCreate();

        mLogUtility = LogUtility
                .getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);

        mLogUtility.debug(IpcServiceManagerConstants.LOG_DOG_INITIALIZATION,
                "LogDog initialized successfully.");

        //Register intent to  listen broadcast of framework service reboot
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwRebootBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES, null);

        //Register intent to  listen broadcast of framework service reboot of extended service
        IntentFilter extendedSrvIntent = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, extendedSrvIntent, Const.ACCESS_MELCO_SERVICES, null);

        Util.getInstance().setContext(this);
        mIpcServiceCpuComManager = IpcServiceCpuComManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mVehiclePwrManager = VehiclePwrManager.getInstance();
        mSystemSettings = SystemSettingManager.getInstance();
        mVsmServiceManager = VsmServiceManager.getInstance();
        mVehicleControlManager = VehicleControlManager.getInstance();
        mComfortSeatServiceManager = ComfortSeatServiceManager.getInstance();
        mPersonalAccountServiceManager = PersonalAccountServiceManager.getInstance();
        mNormalRvcServiceManager = NormalRvcServiceManager.getInstance();
        mTbmServiceManager = TbmServiceManager.getInstance();
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        mIpcAudioModeManager = IpcAudioModeManager.getInstance();
        mIpcIsmManager = IpcIsmManager.getInstance();
        IpcTelematicReqManager.getInstance().setContext(getApplicationContext());

        PermissionChecker.getInstance().setContext(getApplicationContext());
        PermissionChecker.getInstance().setApplication(getApplication());

        exitLog();
    }

    /**
     * @brief  This method is called when other application bind with the IpcManagerService service.
     * @param  intent Intent passed while calling bind service.
     * @return IBinder Return the binder object.
     */
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        mLogUtility.debug(IpcServiceManagerConstants.ON_SERVICE_BIND_REQUESTED,
                "Getting request for binding.");
        return IpcManangerBinder.getBinder();
    }

    /**
     * @brief This function is called when service starts.
     * @param intent The Intent supplied to startService(Intent).
     * @param flags Additional data about this start request.
     * @param startId A unique integer representing this specific request to start.
     * @return int The return value indicates what semantics the system should use for the
     *              service's.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        entryLog();
        if (intent != null) {
            Log.d("IPCManagerService", "onStartCommand() " + intent.getPackage());
        }
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            initiateExtSrv(intent.getExtras().getBinder(Const.ESM_SERVICE));
        } else {
            bindExtendedService();
        }
        bindAllAppServices();
        exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief Method to add binder of IpcService to ExtsrvManaget.
     * @param binder binder passed while calling bind service.
     */
    private void registerToExtendedServiceManager(IBinder binder) {
        entryLog();
        mLogUtility.debug(IpcServiceManagerConstants.EXTENDED_SERVICE_CONNECTED);
        ExtSrvManager.setBinder(binder);
        exitLog();
    }

    /**
     * @brief  Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        entryLog();

        mLogUtility.debug(IpcServiceManagerConstants.BIND_EXTENDED_SERVICE_METHOD_ENTRY);

        if (mExtSrvManager == null) {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            extSrvMngIntent.putExtra(IpcServiceManagerConstants.IPC_SERVICE_MANAGER_BINDER_TYPE,
                    IpcServiceManagerConstants.DEFAULT_BUNDLE_INT_VALUE);
            if (getApplicationContext().bindService(extSrvMngIntent, mSyncConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.debug(IpcServiceManagerConstants.EXTENDED_SERVICE_BOUND_SUCCESSFULLY,
                        "ExtendedService service bounded successfully.");
            } else {

                mLogUtility.debug(IpcServiceManagerConstants.EXTENDED_SERVICE_BINDING_FAILED,
                        "ExtendedService service binding failed.");
            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.EXTENDED_SERVICE_ALREADY_BOUNDED,
                    "ExtendedService is already initialized");
        }
        exitLog();
    }

    /**
     * @brief Method to bind the All Service.
     */
    private void bindAllAppServices() {
        mLogUtility.debug(IpcServiceManagerConstants.BINDING_ALL_SERVICES_ENTRY);
        if (mSystemSettings != null) {
            mSystemSettings.bindSystemSettingsService(this);
        } else {
            TraceLog.log(Log.INFO, TAG,
                    "SystemSetting Service manager is not yet initialized.");
        }
        if (mVehicleControlManager != null) {
            mVehicleControlManager.bindService(this);
        } else {
            TraceLog.log(Log.INFO, TAG,
                    "VehicleControlManager is not yet initialized.");
        }
        if (mVsmServiceManager != null) {
            mVsmServiceManager.bindService(this);
        } else {
            TraceLog.log(Log.INFO, TAG,
                    "VSM Service Manager is not yet initialized.");
        }
        if (mComfortSeatServiceManager != null) {
            mComfortSeatServiceManager.bindService(this);
        } else {
            TraceLog.log(Log.INFO, TAG,
                    "ComfortSeatServiceManager is not yet initialized.");
        }
        if (mPersonalAccountServiceManager != null) {
            mPersonalAccountServiceManager.bindService(this);
        } else {
            TraceLog.log(Log.INFO, TAG,
                    "PersonalAccountServiceManager is not yet initialized.");
        }
        if (mNormalRvcServiceManager != null) {
            mNormalRvcServiceManager.bindNormalRvcService(this);
        } else {
            TraceLog.log(Log.INFO, TAG,
                    "NormalRvcServiceManager is not yet initialized.");
        }
        if (mTbmServiceManager != null) {
            mTbmServiceManager.bindService(this);
        } else {
            TraceLog.log(Log.INFO, TAG,
                    "TBM Services is not yet initialized.");
        }
        if (mFeatureSetServiceManager != null) {
            mFeatureSetServiceManager.bindService(this);
        } else {
            TraceLog.log(Log.INFO, TAG,
                    "FeatureSetServiceManager is not yet initialized.");
        }
        if (mIpcIsmManager != null) {
            mIpcIsmManager.bindIsmService(this);
        } else {
            TraceLog.log(Log.INFO, TAG,
                    "mIpcIsmManager is not yet initialized.");
        }

    }


    /**
     * @brief Method called on onDestroy of Service.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d("IPCManagerService", "onDestroy()");
        mLogUtility.debug(IpcServiceManagerConstants.IPC_SERVICE_DESTROYED,
                "Service destroyed");
        unregisterReceiver(mFwRebootBroadcastReceiver);
        unregisterReceiver(mEsmBroadcastReceiver);
        mLogUtility.terminate();
    }
}
