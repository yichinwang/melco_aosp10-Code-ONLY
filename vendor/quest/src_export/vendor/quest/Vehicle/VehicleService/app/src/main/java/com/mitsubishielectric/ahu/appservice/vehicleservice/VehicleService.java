/**
 * @file VehicleService.java
 * @brief VehicleService contains functionality to provide the data for vehicle.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Susmita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.DEFAULT_BUNDLE_INT_VALUE;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.os.Binder;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatService;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.audio.AudioControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.audio.IAudioControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.IVehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.IVehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols.IDdControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.infotainment.InfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.IPopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.IVehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.EtService;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.EtServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacService;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.ScreenManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.menubar.ComfortMenuBarSupport;
import com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice.TripService;
import com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice.TripServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlService;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmService;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;


/**
 * @brief VehicleService.java:
 *        VehicleService contains functionality to provide the data for vehicle
 */
public class VehicleService extends Service {

    /**
     * Variable contains reference of VehicleCpuComManager
     */
    private IVehicleCpuComManager mVehicleCpuComManager = null;

    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable contains reference of VehicleCfgManager
     */
    private IVehicleCfgManager mVehicleCfgManager = null;

    /**
     * Variable contains reference of DDService.
     */
    private IDdControlManager mDdControlManager = null;

    /**
     * Variable contains reference of VehiclePwrManager.
     */
    private IVehiclePwrManager mVehiclePwrManager = null;

    /**
     * Variable contains reference of EtServiceManager.
     */
    private EtServiceManager mEtServiceManager = null;

    /**
     * Variable contains reference of TripServiceManager.
     */
    private TripServiceManager mTripServiceManager = null;

    /**
     * Variable contains reference of EtServiceManager.
     */
    private VsmServiceManager mVsmServiceManager = null;

    /**
     * Variable contains reference of HvacServiceManager.
     */
    private HvacServiceManager mHvacServiceManager = null;

    /**
     * Variable contains reference of ComfortSeatServiceManager.
     */
    private ComfortSeatServiceManager mComfortSeatServiceManager = null;

    /**
     * Variable contains reference of VehicleControlServiceManager.
     */
    private VehicleControlServiceManager mVehicleControlServiceManager = null;

    /**
     * Variable contains reference of FeatureSetServiceManager.
     */
    private FeatureSetServiceManager mFeatureSetServiceManager = null;

    /**
     * Variable contains reference of InfotainmentStateManager.
     */
    private InfotainmentStateManager mInfotainmentStateServiceManager = null;

    /**
     * Variable contains reference of Popup.
     */
    private IPopupControlManager mPopupControlManager = null;

    /**
     * Variable contains reference of Audio Control.
     */
    private IAudioControlManager mAudioControlManager = null;

    /**
     * Variable contains reference of PersonalAccountSettingsManager.
     */
    private PersonalAccountSettingsManager mPersonalAccountSettingsManager = null;

    /**
     * Member variable to hold the instance on ControlShortCutUpdateReceiver.
     */
    private ControlShortCutUpdateReceiver mControlShortCutUpdateReceiver;

    /**
     * Variable contains reference of IsmManager.
     */
    private IsmManager mIsmManager = null;

    /**
     * Variable contains reference of extended service IBinder
     */
    private IBinder mExtendedServiceBinder = null;

    /**
     * Member variable to keep ESM registered status.
     */
    private boolean mEsmRegisteredStatus = false;

    /**
     * Variable to hold the instance of VehicleServiceBinder.
     */
    private IBinder mVehicleServiceBinder = new VehicleServiceBinder();


    /**
     * Timer used for getting binder from ExtSrvMngService as retry mechanism.
     */
    private Timer mExtServiceManagerRetryTimer = new Timer(VehicleServiceConstants.ONE_SEC_TIMEOUT_IN_MILLISECOND) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mExtServiceManagerRetryTimer.stop();
            initializeFrameworkService(mExtendedServiceBinder);
            exitLog();
        }
    };

    /**
     * @brief Interface implementation for registerCallback,
     *        unRegisterCallback and registerSyncConnection
     */
    private ServiceConnection mSyncConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            entryLog();
            if (service != null) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_COMPONENT_NAME,
                    "component name" + name);
                mExtendedServiceBinder = service;
                initializeFrameworkService(mExtendedServiceBinder);
            } else {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_IS_NULL);
                TraceLog.log(Log.INFO, "VehicleService:", "Vehicle service is null");
            }
            exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ONSERVICEDISCONNECTED);
            mExtSrvManager = null;
            exitLog();
        }
    };

    /**
     * @brief BroadcastReceiver to listen framework service reboot.
     */
    private final BroadcastReceiver mFwRebootBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            entryLog();
            Bundle bundle;
            IBinder binder;

            if (intent.hasExtra(Const.CPU_COM_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.CPU_COM_SERVICE) != null) {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CPU_COM_BROADCAST);
                    binder = bundle.getBinder(Const.CPU_COM_SERVICE);
                    mVehicleCpuComManager.setCpuComBinder(binder);
                }
            }

            if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE) != null) {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VEHICLE_CONFIG_BROADCAST);
                    binder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                    mVehicleCfgManager.setVehicleConfigBinder(binder);
                }
            }

            if (intent.hasExtra(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.DRIVER_DISTRACTION_CONTROL_SERVICE) != null) {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DD_BROADCAST);
                    binder = bundle.getBinder(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                    mDdControlManager.setDdBinder(binder);
                }
            }

            if (intent.hasExtra(Const.VEHICLE_POWER_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.VEHICLE_POWER_SERVICE) != null) {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VPS_BROADCAST);
                    binder = bundle.getBinder(Const.VEHICLE_POWER_SERVICE);
                    mVehiclePwrManager.setVehiclePowerServiceBinder(binder);
                }
            }

            if (intent.hasExtra(Const.POPUP_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.POPUP_SERVICE) != null) {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_POP_UP_BROADCAST);
                    binder = bundle.getBinder(Const.POPUP_SERVICE);
                    mPopupControlManager.setPopupBinder(binder);
                }
            }

            if (intent.hasExtra(Const.AUDIO_MODE_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.AUDIO_MODE_SERVICE) != null) {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_AUDIO_MODE_BROADCAST);
                    binder = bundle.getBinder(Const.AUDIO_MODE_SERVICE);
                    mAudioControlManager.setAudioBinder(binder);
                }
            }
            exitLog();
        }
    };


    /**
     * @brief BroadcastReceiver to listen extended service reboot.
     */
    private final BroadcastReceiver mEsmBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Bundle bundle;
            if (intent.hasExtra(Const.ESM_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.ESM_SERVICE) != null) {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ESM_BROADCAST);
                    mExtendedServiceBinder = bundle.getBinder(Const.ESM_SERVICE);
                    initializeFrameworkService(mExtendedServiceBinder);
                }
            }
        }
    };

    /**
     * @brief BroadcastReceiver to listen language change.
     */
    private final BroadcastReceiver mLanguageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.log(Log.INFO, TAG, "Language changed " + intent.getExtras());
            if (null != mHvacServiceManager) {
                mHvacServiceManager.updateTempFromLanguageChange();
            }
        }
    };

    /**
     * @brief Initializing vehicle managers like trip, setting, control etc=-
     */
    @Override
    public void onCreate() {
        entryLog();
        super.onCreate();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        Log.d("VSM VehicleService", "onCreate START");
        mVehicleCpuComManager = VehicleCpuComManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mDdControlManager = DdControlManager.getInstance();
        mVehiclePwrManager = VehiclePwrManager.getInstance();
        mEtServiceManager = EtServiceManager.getInstance();
        mVsmServiceManager = VsmServiceManager.getInstance();
        mHvacServiceManager = HvacServiceManager.getInstance();
        mComfortSeatServiceManager = ComfortSeatServiceManager.getInstance();
        mTripServiceManager = TripServiceManager.getInstance();
        mPopupControlManager = PopupControlManager.getInstance();
        mPersonalAccountSettingsManager = PersonalAccountSettingsManager.getInstance();
        mVehicleControlServiceManager = VehicleControlServiceManager.getInstance();
        mInfotainmentStateServiceManager = InfotainmentStateManager.getInstance();
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        mIsmManager = IsmManager.getInstance();

        //Register intent to  listen broadcast of framework service reboot
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwRebootBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES, null);

        //Register intent to  listen broadcast of framework service reboot of extended service
        IntentFilter extendedSrvIntent = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, extendedSrvIntent, Const.ACCESS_MELCO_SERVICES, null);

        IntentFilter langIntent = new IntentFilter(Intent.ACTION_LOCALE_CHANGED);
        registerReceiver(mLanguageReceiver, langIntent);

        registerControlShortcutReceiver();

        setContextforServices();
        bindManagerservices();
        startAllSubServices();
        exitLog();
    }

    /**
     * @brief This method is called bind few other services.
     */
    private void bindManagerservices() {
        mIsmManager.bindService(getApplicationContext());
        mInfotainmentStateServiceManager.bindInfotainmentStateManagerService(getApplicationContext());
    }

    /**
     * @brief This method is called to set Context for manager  services.
     */
    private void setContextforServices() {
        mAudioControlManager = AudioControlManager.getInstance();
        mVsmServiceManager.setContext(getApplicationContext());
        mEtServiceManager.setContext(getApplicationContext());
        mHvacServiceManager.setContext(getApplicationContext());
        mComfortSeatServiceManager.setContext(getApplicationContext());
        mTripServiceManager.setContext(getApplicationContext());
        mVehicleControlServiceManager.setContext(getApplicationContext());
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        ComfortMenuBarSupport.getInstance().updateResources();
    }

    /**
     * @brief This method is called when other application bind with the vehicle service.
     * @param  intent : Intent passed while calling bind service.
     * @return IBinder : Return the binder object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ONBIND,
            "onBind returning service binder");
        registerOrBindEsm(null);
        return mVehicleServiceBinder;
    }

    /**
     * @brief This function is called when service starts.
     * @param intent : The Intent supplied to startService(Intent)
     * @param flags : Additional data about this start request
     * @param startId : A unique integer representing this specific request to start
     * @return int : The return value indicates what semantics the system should use for the
     *              service's
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ON_START_COMMAND);
        registerOrBindEsm(intent);
        exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        entryLog();
        if (mExtSrvManager == null) {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            extSrvMngIntent.putExtra(VehicleServiceConstants.VEHICLE_BINDER_TYPE,
                DEFAULT_BUNDLE_INT_VALUE);

            if (getApplicationContext().bindService(extSrvMngIntent, mSyncConnection, Context
                .BIND_AUTO_CREATE)) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_BINDEXTENDEDSERVICE);
            } else {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_EXT_SRV_BIND_FAILED);
            }
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_EXT_SRV_MNGR_NULL);
        }
        exitLog();
    }

    /**
     * @brief Binder class of VehicleService.
     */
    public class VehicleServiceBinder extends Binder {
        VehicleService getService() {
            return VehicleService.this;
        }
    }

    /**
     * @brief Method to start all sub services in VehicleService
     */
    private void startAllSubServices() {
        entryLog();
        //start EtService
        Intent etServiceIntent = new Intent(getApplicationContext(), EtService.class);
        startService(etServiceIntent);

        Intent tripServiceIntent = new Intent(getApplicationContext(), TripService.class);
        startService(tripServiceIntent);

        Intent vsmServiceIntent = new Intent(getApplicationContext(), VsmService.class);
        startService(vsmServiceIntent);

        Intent hvacServiceIntent = new Intent(getApplicationContext(), HvacService.class);
        startService(hvacServiceIntent);

        Intent comfortSeatServiceIntent = new Intent(getApplicationContext(), ComfortSeatService.class);
        startService(comfortSeatServiceIntent);

        Intent vehiclecontrolsServiceIntent = new Intent(getApplicationContext(), VehicleControlService.class);
        startService(vehiclecontrolsServiceIntent);
        exitLog();
    }

    /**
     * @brief Method to initialize frame work service
     * @param service : IBinder for Extended Service Manager
     */
    private void initializeFrameworkService(IBinder service) {
        entryLog();
        mFeatureSetServiceManager.bindFeatureSetService(getApplicationContext());

        ExtSrvManager.setBinder(service);
        mExtSrvManager = ExtSrvManager.getInstance();

        if (null != mExtSrvManager && isEsmReadyToProvideBinder()) {
            final IBinder vehiclePowerServiceBinder = mExtSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
            mVehiclePwrManager.setVehiclePowerServiceBinder(vehiclePowerServiceBinder);
            IBinder vehicleConfigReaderBinder = mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
            IBinder cpuComServiceBinder = mExtSrvManager.getService(Const.CPU_COM_SERVICE);
            IBinder ddServiceBinder = mExtSrvManager.getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);

            mVehicleCfgManager.setVehicleConfigBinder(vehicleConfigReaderBinder);
            mVehicleCpuComManager.setCpuComBinder(cpuComServiceBinder);
            mDdControlManager.setDdBinder(ddServiceBinder);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ALL_BINDER);

            IBinder popupServiceBinder = mExtSrvManager.getService(Const
                    .POPUP_SERVICE);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_POPUPSERVICEBINDER_BINDER,
                    "popupServiceBinder Binder"
                            + popupServiceBinder);

            mPersonalAccountSettingsManager.bindPersonalAccountService(getApplicationContext());
            mPopupControlManager.setPopupBinder(popupServiceBinder);

            IBinder audioBinder = mExtSrvManager.getService(Const
                    .AUDIO_MODE_SERVICE);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_AUDIOBINDER_BINDER,
                    "audioBinder Binder"
                            + audioBinder);
            mAudioControlManager.setAudioBinder(audioBinder);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.ESM_SERVICE_IS_NOT_CONNECTED);
            TraceLog.log(Log.INFO, "VehicleService:", "Extended service is not connected");
            if (null == mExtSrvManager) {
                bindExtendedService();
            }
            mExtServiceManagerRetryTimer.start();
        }

        exitLog();
    }

    /**
     * @brief Method called on onDestroy of Service.
     */
    @Override
    public void onDestroy() {
        entryLog();
        super.onDestroy();
        unregisterReceiver(mControlShortCutUpdateReceiver);
        unregisterReceiver(mFwRebootBroadcastReceiver);
        unregisterReceiver(mEsmBroadcastReceiver);
        unregisterReceiver(mLanguageReceiver);
        ScreenManager.getInstance().unregisterListeners();
        exitLog();
    }

    /**
     * @brief : This method is used to check whether ESM providing valid Binder or not.
     * @return : boolean value
     */
    private boolean isEsmReadyToProvideBinder() {
        entryLog();
        exitLog();
        return (null != mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE)
                && null != mExtSrvManager.getService(Const.CPU_COM_SERVICE)
                && null != mExtSrvManager.getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)
                && null != mExtSrvManager.getService(Const.VEHICLE_POWER_SERVICE))
                ? VehicleServiceConstants.DEFAULT_BOOLEAN_TRUE : VehicleServiceConstants.DEFAULT_BOOLEAN_FALSE;
    }

    /**
     * @brief method to register or bind extended service manager
     * @param intent : intent
     */
    private void registerOrBindEsm(Intent intent) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_REG_OR_BIND_ESM);
        if (!mEsmRegisteredStatus) {
            //register to extended service manager
            mEsmRegisteredStatus = true;
            if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                mExtendedServiceBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
                initializeFrameworkService(mExtendedServiceBinder);
            } else {
                bindExtendedService();
            }
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_REG_OR_BIND_ESM_REG_STATUS, mEsmRegisteredStatus);
        }
        exitLog();
    }

    /**
     * @brief Method to register the Shortcut update handling receiver
     */
    private void registerControlShortcutReceiver() {
        entryLog();
        TraceLog.log(TAG, " registerControlShortcutReceiver ");
        mControlShortCutUpdateReceiver = new ControlShortCutUpdateReceiver();
        IntentFilter intentFilter = new IntentFilter(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE);
        registerReceiver(mControlShortCutUpdateReceiver, intentFilter);
        exitLog();
    }

}
