/**
 * @file       SystemSettingService.java
 * @brief      SystemSettingService contains functionality to provide the data for System Setting service.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.appmanager.AppManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.audio.AudioControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.audio.IAudioControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cms.CmsManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cms.ICmsManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.IVehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ddcontrols.IDdControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.popup.IPopupControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.power.IVehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.sam.SamManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.theme.ThemeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.List;

/**
 *  SystemSettingService contains functionality to provide the data for System Setting service.
 */
public class SystemSettingService extends Service {

    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Variable contains reference of FeatureSetServiceManager.
     */
    private FeatureSetServiceManager mFeatureSetServiceManager = null;

    /**
     * Variable contains reference of VehicleCpuComManager
     */
    private IVehicleCpuComManager mVehicleCpuComManager = null;

    /**
     * Variable contains reference of VehicleCfgManager
     */
    private VehicleCfgManager mVehicleCfgManager = null;

    /**
     * Variable contains reference of System Setting Manager
     */
    private SystemSettingManager mSysManager = null;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable contains reference of Popup.
     */
    private IPopupControlManager mPopupControlManager = null;

    /**
     * Variable contains reference of Audio Control.
     */
    private IAudioControlManager mAudioControlManager = null;

    /**
     * Variable contains reference of DDService.
     */
    private IDdControlManager mDdControlManager = null;

    /**
     * Variable contains reference of CMService.
     */
    private ICmsManager mCmsManager = null;

    /**
     * Variable contains reference of VehiclePwrManager.
     */
    private IVehiclePwrManager mVehiclePwrManager = null;

    /**
     * Variable contains reference of PersonalAccountSettingManager.
     */
    private PersonalAccountManager mPersonalAccountManager = null;

    /**
     * Variable contains reference of PersonalAccountSettingManager.
     */
    private AppManager mAppManager = null;


    /**
     * Member variable to keep ESM registered status.
     */
    private boolean mEsmRegisteredStatus = false;

    /**
     * Member variable to hold ESM binder.
     */
    private IBinder mExrSrvMngServiceBinder;

    /**
     * Member variable for retry mechanism to get correct binder from ExtSrvMngService.
     */
    private Timer mExtSrvMngRetryTimer = new Timer(SystemSettingServiceConstant.SEC_TO_MILLI_SEC) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mExtSrvMngRetryTimer.stop();
            initializeFrameworkService(mExrSrvMngServiceBinder);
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
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CPU_COM_BROADCAST);
                    binder = bundle.getBinder(Const.CPU_COM_SERVICE);
                    mVehicleCpuComManager.setCpuComBinder(binder);
                }
            }

            if (intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE) != null) {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_VEHICLE_CONFIG_BROADCAST);
                    binder = bundle.getBinder(Const.VEHICLE_CONFIG_READER_SERVICE);
                    mVehicleCfgManager.setVehicleConfigBinder(binder);
                }
            }

            if (intent.hasExtra(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.DRIVER_DISTRACTION_CONTROL_SERVICE) != null) {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_DD_BROADCAST);
                    binder = bundle.getBinder(Const.DRIVER_DISTRACTION_CONTROL_SERVICE);
                    mDdControlManager.setDdBinder(binder);
                }
            }

            if (intent.hasExtra(Const.VEHICLE_POWER_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.VEHICLE_POWER_SERVICE) != null) {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_VPS_BROADCAST);
                    binder = bundle.getBinder(Const.VEHICLE_POWER_SERVICE);
                    mVehiclePwrManager.setVehiclePowerServiceBinder(binder);
                }
            }

            if (intent.hasExtra(Const.POPUP_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.POPUP_SERVICE) != null) {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_POP_UP_BROADCAST);
                    binder = bundle.getBinder(Const.POPUP_SERVICE);
                    mPopupControlManager.setPopupBinder(binder);
                }
            }

            if (intent.hasExtra(Const.AUDIO_MODE_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.AUDIO_MODE_SERVICE) != null) {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_AUDIO_MODE_BROADCAST);
                    binder = bundle.getBinder(Const.AUDIO_MODE_SERVICE);
                    mAudioControlManager.setAudioBinder(binder);
                }
            }

            if (intent.hasExtra(Const.CMS_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.CMS_SERVICE) != null) {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CMS_BROADCAST);
                    binder = bundle.getBinder(Const.CMS_SERVICE);
                    mCmsManager.setCmsBinder(binder);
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
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_ESM_BROADCAST);
                    mExrSrvMngServiceBinder = bundle.getBinder(Const.ESM_SERVICE);
                    initializeFrameworkService(mExrSrvMngServiceBinder);
                }
            }
        }
    };

    /**
     * Member variable to hold the instance of System Setting Service binder.
     */
    private ISystemSettingServiceInterface.Stub mCallBack = new ISystemSettingServiceInterface
            .Stub() {

        /**
         * @brief Get setting status
         * @param kind : setting type
         * @return int : setting value
         */
        @Override
        public int getStatus(int kind) throws RemoteException {
            entryLog();
            int value = mSysManager.getStatus(kind);
            if (kind == VsmServiceInterfaceConstants.Kind.GEOLOCATION) {
                TraceLog.log(Log.INFO, "SystemSettingService:",
                        "sss getStatus call : kind " + kind + " value " + value);
            }

            exitLog();
            return value;
        }

        /**
         * @brief Method to request volume level.
         */
        public void getAllVolumeLevel() throws RemoteException {
            entryLog();
            mSysManager.getAllVolumeLevel();
            exitLog();
        }

        /**
         * @brief set setting property
         * @param kind : Setting Id.
         * @param value : Setting value.
         */
        @Override
        public void setStatus(int kind, int value) throws RemoteException {
            entryLog();
            mSysManager.setStatus(kind, value);
            exitLog();
        }

        /**
         * @brief Method to subscribe the callbacks related to Setting functions.
         * @param listener : Instance of System Setting Service listener.
         */
        @Override
        public void subscribe(ISystemSettingServiceListener listener) throws RemoteException {
            entryLog();
            mSysManager.subscribeListener(listener);
            exitLog();
        }

        /**
         * @brief Method to unsubscribe the callbacks related to setting functions.
         * @param listener : Instance of vsm service listener.
         */
        @Override
        public void unsubscribe(ISystemSettingServiceListener listener) throws RemoteException {
            entryLog();
            mSysManager.unsubscribeListener(listener);
            exitLog();
        }

        /**
         * @brief Method to subscribe the callbacks related to Setting functions.
         * @param propertyKind : Instance of propertyKind.
         * @param listener : Instance of System Setting Service listener.
         */
        @Override
        public void subscribeSystemSettingsListener(int propertyKind,
                                                     ISystemSettingServiceListener listener) throws RemoteException {
            entryLog();
            mSysManager.subscribeSystemSettingsListener(propertyKind, listener);
            exitLog();
        }

        /**
         * @brief Method to unsubscribe the callbacks related to setting functions.
         * @param propertyKind : Instance of propertyKind.
         * @param listener : Instance of vsm service listener.
         */
        @Override
        public void unsubscribeSystemSettingsListener(int propertyKind,
                                                       ISystemSettingServiceListener listener) throws RemoteException {
            entryLog();
            mSysManager.unsubscribeSystemSettingsListener(propertyKind, listener);
            exitLog();
        }

        /**
         * @brief Method to get available settings list based on property id.
         * @param propertyKind : Instance of propertyKind.
         * @return List : settings list.
         */
        @Override
        public List<SettingsListItem> getAvailableSettings(int propertyKind) throws RemoteException {
            entryLog();
            exitLog();
            return mSysManager.getSettingsList(propertyKind);
        }

        /**
         * @brief  This interface is used to set the time zone offset.
         * @param  offset : time offset value
         * @param timezoneId : settings list.
         * @return int : return value
         */
        @Override
        public int setTimeZoneOffset(int offset, String timezoneId) throws RemoteException {
            entryLog();
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_TIME_ZONE_ID, timezoneId);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_TIME_ZONE_OFFSET, offset);
            exitLog();
            return 0;
        }

        /**
         * @brief  This interface is used to set the day light saving offset.
         * @param  offset : Offset value
         * @return int : return value
         */
        @Override
        public int setDayLightSavingsOffset(int offset) throws RemoteException {
            entryLog();
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_DAYLIGHT_OFFSET, offset);
            exitLog();
            return 0;
        }

        /**
         * @param kind : Setting type
         * @return byte[] : Setting value
         * @brief : Method to get setting status
         */
        @Override
        public byte[] getStatusInByteArray(int kind) throws RemoteException {
            entryLog();
            mLoggerInstance.info(SystemSettingServiceLogId.SSS_GET_STATUS_IN_BYTE_ARRAY, kind);
            byte[] value = mSysManager.getStatusInByteArray(kind);
            exitLog();
            return value;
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
                mLoggerInstance.info(SystemSettingServiceLogId
                                .SYSTEM_SETTING_SERVICE_EXT_SERVICE_CONNECTED_COMPONENT_NAME, name.toString());
                mExrSrvMngServiceBinder = service;
                initializeFrameworkService(service);

            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CONNECTION_ERROR_STATUS);
            }
            exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            entryLog();
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_EX_SERVICE_DISCONNECTION_STATUS);
            mExtSrvManager = null;
            exitLog();
        }
    };


    /**
     * @brief  This method is called when other application bind with the vehicle service.
     * @param  intent : Intent passed while calling bind service.
     * @return IBinder : Return the binder object.
     */
    @Override
    public IBinder onBind(Intent intent) {
        entryLog();
        log(Log.INFO, SystemSettingServiceConstant.TAG, "onBind");
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_ON_BIND);
        registerOrBindEsm(null);
        exitLog();
        return mCallBack;
    }

    /**
     * @brief  Initializing the  managers
     */
    @Override
    public void onCreate() {
        entryLog();
        super.onCreate();
        log(Log.INFO, SystemSettingServiceConstant.TAG, "onCreate");
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_ON_CREATE);
        mVehicleCpuComManager = VehicleCpuComManager.getInstance();
        mPopupControlManager = PopupControlManager.getInstance();
        mAudioControlManager = AudioControlManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mSysManager = SystemSettingManager.getInstance();
        mSysManager.setContext(getApplicationContext());
        mDdControlManager = DdControlManager.getInstance();
        mCmsManager = CmsManager.getInstance();
        mVehiclePwrManager = VehiclePwrManager.getInstance();
        mPersonalAccountManager = PersonalAccountManager.getInstance();
        mAppManager = AppManager.getInstance();
        mAppManager.setContext(getApplicationContext());
        Log.d("SYS_APP", "setContext call");
        SamManager samManager = null;
        samManager = SamManager.getInstance();
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        mSysManager.registerVehiclePwrManagerBinderReceiver();
        mSysManager.registerIsmBinderReceiver();
        samManager.registerSamListener();

        //Register intent to  listen broadcast of framework service reboot
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwRebootBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES, null);

        //Register intent to  listen broadcast of framework service reboot of extended service
        IntentFilter extendedSrvIntent = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, extendedSrvIntent, Const.ACCESS_MELCO_SERVICES, null);

        ThemeManager.getInstance().init(getApplicationContext());

        Settings.Global.putInt(getContentResolver(), Settings.Global.AUTO_TIME_ZONE,
                SystemSettingServiceConstant.AOSP_ENABLE);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_ON_CREATE_END);
        exitLog();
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
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_ON_START_COMMAND);
        mSysManager.registerGnss();
        registerOrBindEsm(intent);
        exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief  Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        entryLog();
        if (mExtSrvManager == null) {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            extSrvMngIntent.putExtra(SystemSettingServiceConstant.BINDER_TYPE,
                    SystemSettingServiceConstant.DEFAULT_BUNDLE_INT_VALUE);

            if (getApplicationContext().bindService(extSrvMngIntent, mSyncConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_EXTENDED_BIND_SUCCESS);

            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_EXTENDED_BIND_FAILED);

            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_EXT_MNGR_ALREADY_INITIALIZED);

        }
        exitLog();
    }

    /**
     * @brief : This method is used to get the notification when a configuration changes occurs.
     * @param newConfig : Instance of Configuration.
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        TraceLog.log(Log.INFO, "SystemSettingService:", "onConfigurationChanged()");
        int prevThemeValue = SystemSettingManager.getInstance()
                .getStatus(SysInterfaceConstant.Kind.LAST_THEME_MODE_VALUE);
        int currentThemeValue = SystemSettingManager.getInstance()
                .getStatus(VsmServiceInterfaceConstants.Kind.THEME_MODE);
        TraceLog.log(Log.INFO, "SystemSettingService:", "onConfigurationChanged(): Old theme: "
                + prevThemeValue + "current Theme: )" + currentThemeValue);
        new Handler().postDelayed(() -> {
            sendThemeModeChangedStatus(prevThemeValue, currentThemeValue);
        }, 235);
        sendThemeModeChangedStatus(prevThemeValue, currentThemeValue);
    }

    /**
     * @brief : This method is used to send theme mode chnaged notification if valid.
     * @param prevThemeValue : Integer value.
     * @param currentThemeValue : Integer Value.
     */
    private void sendThemeModeChangedStatus(int prevThemeValue, int currentThemeValue) {
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_THEME_MODE_STATUS,
                new Integer[]{prevThemeValue, currentThemeValue});

        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_PROFILE_CHANGED_STATUS,
                "SSS sendThemeModeChangedStatus() mIsProfileChangedStatus: "
                        + mPersonalAccountManager.getProfileChangedStatus());

        if (!mPersonalAccountManager.getProfileChangedStatus()) {

            if (prevThemeValue != currentThemeValue) {
                SystemSettingManager.getInstance().notifyStatus(SysInterfaceConstant.Kind
                        .THEME_MODE_CHANGE_REQUEST, 0);
            } else if (currentThemeValue == 0) {
                SystemSettingManager.getInstance().notifyStatus(SysInterfaceConstant.Kind
                        .THEME_MODE_CHANGE_REQUEST, 0);
            } else {
                TraceLog.log(Log.INFO, "SystemSettingService:", "else in ThemeMode check");
            }
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_PROFILE_CHANGED_STATUS_IS_TRUE);
        }
    }

    /**
     * @brief Method to initialize frame work service
     * @param service : IBinder for Extended Service Manager
     */
    private void initializeFrameworkService(IBinder service) {
        entryLog();
        if (service != null) {
            ExtSrvManager.setBinder(service);
            mExtSrvManager = ExtSrvManager.getInstance();

            if (checkEsmBinder()) {
                IBinder cpuComServiceBinder  = mExtSrvManager.getService(Const.CPU_COM_SERVICE);
                IBinder vehicleConfigReaderBinder = mExtSrvManager.getService(Const
                        .VEHICLE_CONFIG_READER_SERVICE);
                mVehicleCfgManager.setVehicleConfigBinder(vehicleConfigReaderBinder);

                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CPUCOM_SERVICE_BINDER,
                        cpuComServiceBinder.toString());

                mVehicleCpuComManager.setCpuComBinder(cpuComServiceBinder);

                IBinder popupServiceBinder = mExtSrvManager.getService(Const
                        .POPUP_SERVICE);
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_POPUP_SERVICE_BINDER,
                        popupServiceBinder.toString());
                mPopupControlManager.setPopupBinder(popupServiceBinder);

                IBinder audioBinder = mExtSrvManager.getService(Const
                        .AUDIO_MODE_SERVICE);
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_AUDIO_SERVICE_BINDER,
                        audioBinder.toString());
                mAudioControlManager.setAudioBinder(audioBinder);

                IBinder ddServiceBinder = mExtSrvManager.getService(Const
                        .DRIVER_DISTRACTION_CONTROL_SERVICE);
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_DD_SERVICE_BINDER,
                        ddServiceBinder.toString());
                mDdControlManager.setDdBinder(ddServiceBinder);

                IBinder cmsBinder = mExtSrvManager.getService(Const
                        .CMS_SERVICE);
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CMS_BINDER, cmsBinder.toString());
                mCmsManager.setCmsBinder(cmsBinder);

                IBinder vehiclePowerServiceBinder = mExtSrvManager.getService(Const
                        .VEHICLE_POWER_SERVICE);
                mVehiclePwrManager.setVehiclePowerServiceBinder(vehiclePowerServiceBinder);

                mFeatureSetServiceManager.bindFeatureSetService(getApplicationContext());
                mPersonalAccountManager.bindPersonalAccountService(getApplicationContext());
                mAppManager.bindAppManagerService(getApplicationContext());
                Log.d("SYS_APP", "bindAppManagerService call");
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_ESM_RETURNING_NULL);
                if (null == mExtSrvManager) {
                    bindExtendedService();
                }
                mExtSrvMngRetryTimer.start();
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_ESM_BINDER_IS_NULL);
        }
        exitLog();
    }

    /**
     * @brief method to register or bind extended service manager
     * @param intent : intent
     */
    private void registerOrBindEsm(Intent intent) {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SRV_REG_OR_BIND_ESM);
        if (!mEsmRegisteredStatus) {
            //register to extended service manager
            mEsmRegisteredStatus = true;
            if (intent != null && intent.getExtras() != null
                    && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
                mExrSrvMngServiceBinder = intent.getExtras().getBinder(Const.ESM_SERVICE);
                initializeFrameworkService(mExrSrvMngServiceBinder);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_INTENT_RECEIVED_NULL);
                bindExtendedService();
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SRV_REG_OR_BIND_ESM_REG_STATUS,
                    mEsmRegisteredStatus);
        }
        exitLog();

    }

    /**
     * @brief This method check ESM is providing valid binder.
     */
    private boolean checkEsmBinder() {
        entryLog();
        boolean check = false;
        if (mExtSrvManager.getService(Const.CPU_COM_SERVICE) != null && mExtSrvManager.getService(Const
                .VEHICLE_CONFIG_READER_SERVICE) != null && mExtSrvManager.getService(Const.POPUP_SERVICE)
                != null && mExtSrvManager.getService(Const.AUDIO_MODE_SERVICE) != null && mExtSrvManager
                .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE) != null && mExtSrvManager.getService(Const
                .CMS_SERVICE) != null && mExtSrvManager.getService(Const.VEHICLE_POWER_SERVICE) != null) {
            check = true;
        }
        exitLog();
        return check;
    }

    /**
     * @brief This method is invoked just before service is destroyed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();

        unregisterReceiver(mFwRebootBroadcastReceiver);
        unregisterReceiver(mEsmBroadcastReceiver);
        SamManager.getInstance().terminateSamListener();
    }
}
