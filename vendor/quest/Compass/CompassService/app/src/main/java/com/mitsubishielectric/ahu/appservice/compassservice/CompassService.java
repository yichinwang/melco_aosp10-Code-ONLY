/**
 * @file       CompassService.java
 * @brief      CompassService contains functionality to provide the direction with respect to the
 *             vehicle movement.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.compassservice;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.compassservice.data.compass.CompassManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceLogIds;
import com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom.CompassCpuComManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.power.IVehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.CompassDetailsItem;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceCallback;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.Locale;



/**
 * @brief CompassService contains functionality to provide the direction with respect to the
 *        vehicle movement.
 */
public class CompassService extends Service {

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable contains reference of CompassManager
     */
    private CompassManager mCompassManager = null;

    /**
     * Variable contains reference of ExtSrvManager.
     */
    private ExtSrvManager mExtSrvManager = null;

    /**
     * Variable contains reference of VehiclePwrManager.
     */
    private IVehiclePwrManager mVehiclePwrManager = null;

    /**
     * Variable contains reference of VehicleCfgManager.
     */
    private VehicleCfgManager mVehicleCfgManager = null;

    /**
     * Variable contains reference of CompassCpuComManager
     */
    private CompassCpuComManager mCompassCpuComManager = null;

    /**
     * Variable contains reference of FeatureSetServiceManager
     */
    private FeatureSetServiceManager mFeatureSetServiceManager = null;

    /**
     * Variable contains reference of Locale
     */
    private Locale mCurrentLocale;

    /**
     * Variable contains reference of IActivityManager.
     */
    private IActivityManager mIActivityManager = null;

    /**
     * @brief BroadcastReceiver to listen framework service reboot.
     */
    private final BroadcastReceiver mFwRebootBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            mLogUtility.debug(CompassServiceLogIds.FRAMEWORK_SRV_REBOOT_RECEIVED,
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

            if (intent.hasExtra(Const.VEHICLE_POWER_SERVICE)) {
                bundle = intent.getExtras();
                if (bundle.getBinder(Const.VEHICLE_POWER_SERVICE) != null) {
                    binder = bundle.getBinder(Const.VEHICLE_POWER_SERVICE);
                    initiateVehiclePowerServiceBinder(binder);
                }
            }

            TraceLog.exitLog();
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
            mLogUtility.debug(CompassServiceLogIds.FRAMEWORK_SRV_REBOOT_RECEIVED,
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
     * @brief Implementation of android.app.ITaskStackListener to listen task stack changes from
     *        ActivityManagerService.
     */
    private android.app.TaskStackListener mTaskStackListener = new android.app.TaskStackListener() {

        @Override
        public void onTaskStackChanged() throws RemoteException {
            List<ActivityManager.StackInfo> mAllStackInfo = mIActivityManager.getAllStackInfos();
            String mPackageName = mAllStackInfo.get(CompassServiceConstants.RUNNING_TASK_BASE_INDEX)
                    .topActivity.getPackageName();
            mLogUtility.debug(CompassServiceLogIds.COMPASS_SERVICE_ONSTACKCHANGE,
                    "onTaskStackChanged() is called" + mPackageName);
            mCompassManager.updateMenuBarIcon(mPackageName);
        }

    };


    /**
     * @brief Interface implementation for registerCallback and unRegisterCallback
     */
    private final ICompassServiceCallback.Stub mCallbackBinder = new ICompassServiceCallback
            .Stub() {

        /**
         * @brief Register the listener for CompassManager
         * @param compassServiceListener Compass Service subscribe Listener
         */
        @Override
        public void subscribe(ICompassServiceListener compassServiceListener) throws
                RemoteException {

            entryLog();
            mCompassManager.subscribe(compassServiceListener);
            exitLog();
        }

        /**
         * @brief UnRegister the listener for CompassManager
         * @param compassServiceListener Compass Service unSubscribe Listener
         */
        @Override
        public void unsubscribe(ICompassServiceListener compassServiceListener) throws
                RemoteException {

            entryLog();
            mCompassManager.unsubscribe(compassServiceListener);
            exitLog();

        }

        /**
         * @brief get Compass details
         * @return CompassDetailsItem : Compass detail items
         */
        @Override
        public CompassDetailsItem getCompassDetails() throws RemoteException {
            return mCompassManager.getCompassDetails();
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
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_SERVICE_CONNECTED,
                        "onServiceConnected");
                initiateExtSrv(service);
            } else {
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_SERVICE_CONNECTED_BINDER_NULL,
                        "Binder is null");
            }
            exitLog();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            entryLog();
            mLogUtility.debug(CompassServiceLogIds.COMPASS_SRV_SERVICE_DISCONNECTED,
                    "onServiceDisconnected");
            mExtSrvManager = null;
            exitLog();
        }
    };

    /**
     * @brief Method to initiate all framework service.
     * @param service Ibinder of ExtendedServiceManager service.
     */
    private void initiateExtSrv(IBinder service) {

        registerToExtendedServiceManager(service);
        mExtSrvManager = ExtSrvManager.getInstance();

        mCompassManager.bindIpcServiceTimer();
        mFeatureSetServiceManager.bindFeatureSetService(getApplicationContext());

        final IBinder vehiclePowerServiceBinder = mExtSrvManager.getService(Const.VEHICLE_POWER_SERVICE);
        initiateVehiclePowerServiceBinder(vehiclePowerServiceBinder);

        IBinder vehicleConfigReaderBinder = mExtSrvManager.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
        initiateVehicleCfgSrv(vehicleConfigReaderBinder);

        IBinder cpuComServiceBinder = mExtSrvManager.getService(Const.CPU_COM_SERVICE);
        initiateCpuComSrv(cpuComServiceBinder);
    }


    /**
     * @brief Method to initiate VehiclePowerService.
     * @param vehiclePowerServiceBinder Ibinder of VehiclePowerService.
     */
    private void initiateVehiclePowerServiceBinder(IBinder vehiclePowerServiceBinder) {
        mLogUtility.debug(CompassServiceLogIds.COMPASS_SERVICE_VEHICLE_POWER_SERVICE_BINDED,
                "Vehicle Power Service Binded");
        mVehiclePwrManager.setVehiclePowerServiceBinder(vehiclePowerServiceBinder);

    }

    /**
     * @brief Method to initiate VehicleConfig service.
     * @param vehicleConfigReaderBinder Ibinder of VehicleConfigService service.
     */
    private void initiateVehicleCfgSrv(IBinder vehicleConfigReaderBinder) {
        mLogUtility.debug(CompassServiceLogIds.COMPASS_SERVICE_VEHICLE_CONFIG_READER_BINDED,
                "Vehicle Config Reader Service Binded");
        mVehicleCfgManager.setVehicleConfigBinder(vehicleConfigReaderBinder);
    }

    /**
     * @brief Method to initiate CpuCom service.
     * @param cpuComServiceBinder Ibinder of CpuCom service.
     */
    private void initiateCpuComSrv(IBinder cpuComServiceBinder) {
        mLogUtility.debug(CompassServiceLogIds.COMPASS_SERVICE_CPUCOMSERVICE_BINDED,
                "CpuComService Binded");
        mCompassCpuComManager.setCpuComBinder(cpuComServiceBinder);
    }

    /**
     * @brief  This method is called when CompassHmi will bind with the Compass service.
     * @param  intent Intent passed while calling bind service.
     * @return IBinder Return the binder object.
     */
    @Override
    public IBinder onBind(Intent intent) {

        entryLog();
        exitLog();
        return mCallbackBinder;
    }

    /**
     * @brief  This method is called by the system when the service is first created.
     */
    @Override
    public void onCreate() {

        entryLog();
        super.onCreate();

        //Register intent to  listen broadcast of framework service reboot
        IntentFilter intent = new IntentFilter(Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        registerReceiver(mFwRebootBroadcastReceiver, intent, Const.ACCESS_MELCO_SERVICES, null);

        //Register intent to  listen broadcast of framework service reboot of extended service
        IntentFilter extendedSrvIntent = new IntentFilter(Const.ESM_REBOOT_ACTION_INTENT);
        registerReceiver(mEsmBroadcastReceiver, extendedSrvIntent, Const.ACCESS_MELCO_SERVICES, null);

        mIActivityManager = ActivityManager.getService();
        try {
            mIActivityManager.registerTaskStackListener(mTaskStackListener);
        } catch (RemoteException e) {
            mLogUtility.debug(CompassServiceLogIds.COMPASS_SERVICE_ONCREATE,
                    "registerTaskStackListener FAILED : RemoteException");
        }

        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.COMPASS_SRV_FUNCTION_ID);
        mCompassManager = CompassManager.getInstance();
        mVehiclePwrManager = VehiclePwrManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mCompassCpuComManager = CompassCpuComManager.getInstance();
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        mCompassManager.setContext(getApplicationContext());
        mCompassManager.registerVehiclePwrManagerBinderReceiver();
        mCurrentLocale = getApplicationContext().getResources().getConfiguration().getLocales().get(0);
        exitLog();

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
        if (intent != null && intent.getExtras() != null
                && intent.getExtras().getBinder(Const.ESM_SERVICE) != null) {
            initiateExtSrv(intent.getExtras().getBinder(Const.ESM_SERVICE));
        } else {
            bindExtendedService();
        }
        exitLog();
        return Service.START_STICKY;
    }

    /**
     * @brief Method to add binder of IpcService to ExtsrvManaget.
     * @param binder binder passed while calling bind service.
     */
    private void registerToExtendedServiceManager(IBinder binder) {
        entryLog();
        mLogUtility.debug(CompassServiceLogIds.EXTENDED_SERVICE_CONNECTED);
        ExtSrvManager.setBinder(binder);
        exitLog();
    }

    /**
     * @brief  Method to bind ExtSrvMngService.
     */
    private void bindExtendedService() {
        entryLog();
        if (mExtSrvManager == null) {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
            extSrvMngIntent.putExtra(CompassServiceConstants.VEHICLE_BINDER_TYPE,
                    CompassServiceConstants.DEFAULT_BUNDLE_INT_VALUE);

            if (getApplicationContext().bindService(extSrvMngIntent, mSyncConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_BIND_EXT_SRV_SUCCESS,
                        "Binding to extended service manager successful");
            } else {
                mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_BIND_EXT_SRV_FAIL,
                        "Binding to extended service manager unsuccessful");
            }
        } else {
            mLogUtility.info(CompassServiceLogIds.COMPASS_SRV_BIND_EXT_SRV_INSTANCE_NULL,
                    "Already binded to ExtSrvMngService");
        }
        exitLog();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mCompassManager != null) {
            mCompassManager.unRegisterLocationListener();
            mCompassManager.unBindIpcService();
        } else {
            mLogUtility.warn(CompassServiceLogIds
                            .COMPASS_SRV_MANAGER_REMOVELISTENER_NULL,
                    "CompassService onDestroy() mCompassManager is null");
        }
        mLogUtility.terminate();
    }

    /**
     * @param newConfig : current configuration
     * @brief Method called when configuration change
     */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        entryLog();
        mLogUtility.warn(CompassServiceLogIds.COMPASS_SRV_MANAGER_ONCONFIGURATIONCHANGED,
                mCurrentLocale.toString() + ", " + newConfig.getLocales().get(0).toString() + ", "
                        + "uiMode" + ", " + String.valueOf(newConfig.uiMode));
        if (mCompassManager != null) {
            mCompassManager.postDelayOnResetDirection();
        } else {
            mLogUtility.warn(CompassServiceLogIds.COMPASS_SRV_MANAGER_ONCONFIGURATIONCHANGED_NULL,
                    "mCompassManager is null");
        }
        exitLog();
    }
}
